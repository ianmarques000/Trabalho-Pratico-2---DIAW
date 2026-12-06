package br.com.diaw.aluguel.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import br.com.diaw.aluguel.dto.ClienteForm;
import br.com.diaw.aluguel.dto.RendimentoForm;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Cliente;
import br.com.diaw.aluguel.model.Perfil;
import br.com.diaw.aluguel.repository.AutomovelRepository;
import br.com.diaw.aluguel.repository.ClienteRepository;
import br.com.diaw.aluguel.repository.PedidoRepository;
import br.com.diaw.aluguel.repository.UsuarioRepository;
import br.com.diaw.aluguel.security.UsuarioAutenticado;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    private static final String CPF_VALIDO = "529.982.247-25";

    @Mock ClienteRepository clienteRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock AutomovelRepository automovelRepository;
    @Mock PedidoRepository pedidoRepository;
    @Mock PasswordEncoder encoder;

    ClienteService service;

    @BeforeEach
    void setUp() {
        service = new ClienteService(clienteRepository, usuarioRepository, automovelRepository, pedidoRepository, encoder);
    }

    private ClienteForm formValido() {
        ClienteForm f = new ClienteForm();
        f.setNome("  Maria Silva ");
        f.setEmail("Maria@Email.com");
        f.setCpf(CPF_VALIDO);
        f.setRg("MG-12.345.678");
        f.setEndereco("Rua A, 10");
        f.setProfissao("Engenheira");
        f.setSenha("123456");
        return f;
    }

    private UsuarioAutenticado cliente(String id) {
        return new UsuarioAutenticado(id, "Fulano", "f@x.com", null, "Cliente", Perfil.CLIENTE);
    }

    private UsuarioAutenticado agente() {
        return new UsuarioAutenticado("99", "Banco", "b@x.com", null, "Banco", Perfil.AGENTE);
    }

    @Test
    void cadastraClienteNormalizandoDadosEGuardandoHashDaSenha() {
        ClienteForm f = formValido();
        f.getRendimentos().add(new RendimentoForm("Empresa X", "1.500,50"));
        f.getRendimentos().add(new RendimentoForm("", ""));
        when(encoder.encode("123456")).thenReturn("hash");
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));

        service.cadastrar(f);

        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepository).save(captor.capture());
        Cliente salvo = captor.getValue();
        assertEquals("Maria Silva", salvo.getNome());
        assertEquals("maria@email.com", salvo.getEmail());
        assertEquals("52998224725", salvo.getCpf());
        assertEquals("hash", salvo.getSenha());
        assertEquals(1, salvo.getRendimentos().size());
        assertEquals(0, new BigDecimal("1500.50").compareTo(salvo.getRendimentos().get(0).getValor()));
    }

    @Test
    void rejeitaCpfInvalido() {
        ClienteForm f = formValido();
        f.setCpf("111.111.111-11");

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cadastrar(f));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void bloqueiaQuartoVinculoDeRendimento() {
        ClienteForm f = formValido();
        for (int i = 1; i <= 4; i++) {
            f.getRendimentos().add(new RendimentoForm("Empresa " + i, "1000"));
        }

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cadastrar(f));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void rejeitaCpfDuplicado() {
        Cliente existente = new Cliente();
        existente.setId("outro");
        when(clienteRepository.findByCpf("52998224725")).thenReturn(Optional.of(existente));

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cadastrar(formValido()));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void clienteNaoAcessaCadastroDeOutroCliente() {
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.buscar(cliente("1"), "2"));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void clienteNaoListaClientes() {
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.listar(cliente("1")));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void agenteListaEConsultaClientes() {
        Cliente c = new Cliente();
        c.setId("1");
        when(clienteRepository.listarTodos(any())).thenReturn(List.of(c));
        when(clienteRepository.findById("1")).thenReturn(Optional.of(c));

        assertEquals(1, service.listar(agente()).size());
        assertEquals("1", service.buscar(agente(), "1").getId());
    }

    @Test
    void agenteNaoExcluiCliente() {
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.excluir(agente(), "1"));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
        verify(clienteRepository, never()).delete(any());
    }

    @Test
    void clienteExcluiOProprioCadastro() {
        Cliente c = new Cliente();
        c.setId("1");
        when(clienteRepository.findById("1")).thenReturn(Optional.of(c));

        service.excluir(cliente("1"), "1");

        verify(pedidoRepository).deleteByClienteId("1");
        verify(clienteRepository).delete(c);
    }

    @Test
    void naoExcluiClienteQueEProprietarioDeAutomoveis() {
        Cliente c = new Cliente();
        c.setId("1");
        when(clienteRepository.findById("1")).thenReturn(Optional.of(c));
        when(automovelRepository.existsByProprietarioId("1")).thenReturn(true);

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.excluir(cliente("1"), "1"));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(clienteRepository, never()).delete(any());
        verify(pedidoRepository, never()).deleteByClienteId(any());
    }

    @Test
    void naoExcluiClienteComPedidoEmAndamento() {
        Cliente c = new Cliente();
        c.setId("1");
        when(clienteRepository.findById("1")).thenReturn(Optional.of(c));
        when(pedidoRepository.existsByClienteIdAndStatusIn(eq("1"), anyCollection())).thenReturn(true);

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.excluir(cliente("1"), "1"));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(clienteRepository, never()).delete(any());
        verify(pedidoRepository, never()).deleteByClienteId(any());
    }

    @Test
    void atualizaMantendoSenhaQuandoEmBranco() {
        Cliente c = new Cliente();
        c.setId("1");
        c.setSenha("hash-antigo");
        when(clienteRepository.findById("1")).thenReturn(Optional.of(c));
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));
        ClienteForm f = formValido();
        f.setSenha("");

        Cliente atualizado = service.atualizar(cliente("1"), "1", f);

        assertEquals("hash-antigo", atualizado.getSenha());
        assertEquals("Maria Silva", atualizado.getNome());
    }

    @Test
    void naoPermiteMaisDeTresRendimentosNoModelo() {
        Cliente c = new Cliente();
        for (int i = 0; i < Cliente.MAX_RENDIMENTOS; i++) {
            c.adicionarRendimento(new br.com.diaw.aluguel.model.Rendimento("E" + i, BigDecimal.TEN));
        }
        assertThrows(IllegalStateException.class,
            () -> c.adicionarRendimento(new br.com.diaw.aluguel.model.Rendimento("E4", BigDecimal.TEN)));
    }
}
