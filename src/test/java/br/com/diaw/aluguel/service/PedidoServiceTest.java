package br.com.diaw.aluguel.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import br.com.diaw.aluguel.dto.AvaliacaoForm;
import br.com.diaw.aluguel.dto.ContratoForm;
import br.com.diaw.aluguel.dto.PedidoForm;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Automovel;
import br.com.diaw.aluguel.model.PedidoAluguel;
import br.com.diaw.aluguel.model.Perfil;
import br.com.diaw.aluguel.model.StatusPedido;
import br.com.diaw.aluguel.repository.AutomovelRepository;
import br.com.diaw.aluguel.repository.ClienteRepository;
import br.com.diaw.aluguel.repository.PedidoRepository;
import br.com.diaw.aluguel.security.UsuarioAutenticado;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock PedidoRepository pedidoRepository;
    @Mock AutomovelRepository automovelRepository;
    @Mock ClienteRepository clienteRepository;

    PedidoService service;

    @BeforeEach
    void setUp() {
        service = new PedidoService(pedidoRepository, automovelRepository, clienteRepository);
    }

    private UsuarioAutenticado cliente(String id) {
        return new UsuarioAutenticado(id, "Cliente " + id, id + "@x.com", null, "Cliente", Perfil.CLIENTE);
    }

    private UsuarioAutenticado banco() {
        return new UsuarioAutenticado("b1", "Banco X", "b@x.com", null, "Banco", Perfil.AGENTE);
    }

    private UsuarioAutenticado empresa() {
        return new UsuarioAutenticado("e1", "Empresa X", "e@x.com", null, "Empresa", Perfil.AGENTE);
    }

    private PedidoForm formValido() {
        PedidoForm f = new PedidoForm();
        f.setAutomovelId("a1");
        f.setDataInicio(LocalDate.now().plusDays(2).toString());
        f.setDataFim(LocalDate.now().plusDays(5).toString());
        return f;
    }

    private PedidoAluguel pedidoDe(String clienteId) {
        PedidoAluguel p = new PedidoAluguel();
        p.setId("p1");
        p.setClienteId(clienteId);
        p.setAutomovelId("a1");
        return p;
    }

    private AvaliacaoForm avaliacao(String parecer, String obs) {
        AvaliacaoForm f = new AvaliacaoForm();
        f.setParecer(parecer);
        f.setObservacao(obs);
        return f;
    }

    private ContratoForm contratoForm() {
        ContratoForm f = new ContratoForm();
        f.setValorFinanciado("12.000,50");
        f.setPrazoMeses("12");
        return f;
    }

    @Test
    void criaPedidoEmAnaliseComDataDeCriacao() {
        when(automovelRepository.findById("a1")).thenReturn(Optional.of(new Automovel()));
        when(pedidoRepository.save(any(PedidoAluguel.class))).thenAnswer(i -> i.getArgument(0));

        PedidoAluguel p = service.criar(cliente("c1"), formValido());

        assertEquals(StatusPedido.EM_ANALISE, p.getStatus());
        assertEquals("c1", p.getClienteId());
        assertNotNull(p.getDataCriacao());
    }

    @Test
    void recusaPeriodoComFimAntesDoInicio() {
        when(automovelRepository.findById("a1")).thenReturn(Optional.of(new Automovel()));
        PedidoForm f = formValido();
        f.setDataFim(LocalDate.now().plusDays(1).toString());

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.criar(cliente("c1"), f));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void recusaAutomovelInexistente() {
        when(automovelRepository.findById("a1")).thenReturn(Optional.empty());
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.criar(cliente("c1"), formValido()));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }

    @Test
    void agenteNaoCriaPedido() {
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.criar(banco(), formValido()));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void clienteNaoEditaPedidoDeOutro() {
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(pedidoDe("c1")));
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class,
            () -> service.editar(cliente("c2"), "p1", formValido()));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void clienteNaoEditaPedidoJaAvaliado() {
        PedidoAluguel p = pedidoDe("c1");
        p.alterarStatus(StatusPedido.APROVADO);
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class,
            () -> service.editar(cliente("c1"), "p1", formValido()));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void clienteCancelaProprioPedido() {
        PedidoAluguel p = pedidoDe("c1");
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));
        when(pedidoRepository.save(any(PedidoAluguel.class))).thenAnswer(i -> i.getArgument(0));

        service.cancelar(cliente("c1"), "p1");

        assertEquals(StatusPedido.CANCELADO, p.getStatus());
    }

    @Test
    void clienteNaoCancelaPedidoDeOutro() {
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(pedidoDe("c1")));
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cancelar(cliente("c2"), "p1"));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void naoCancelaDuasVezes() {
        PedidoAluguel p = pedidoDe("c1");
        p.alterarStatus(StatusPedido.CANCELADO);
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cancelar(cliente("c1"), "p1"));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void clienteSoVeOsProprios() {
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(pedidoDe("c1")));
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.buscar(cliente("c2"), "p1"));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void aprovarMudaStatusERegistraAvaliacao() {
        PedidoAluguel p = pedidoDe("c1");
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));
        when(pedidoRepository.save(any(PedidoAluguel.class))).thenAnswer(i -> i.getArgument(0));

        service.avaliar(empresa(), "p1", avaliacao("APROVADO", "ok"));

        assertEquals(StatusPedido.APROVADO, p.getStatus());
        assertNotNull(p.getAvaliacao());
        assertEquals("e1", p.getAvaliacao().getAgenteId());
        assertNotNull(p.getAvaliacao().getDataAnalise());
    }

    @Test
    void reprovarExigeJustificativa() {
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(pedidoDe("c1")));
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class,
            () -> service.avaliar(empresa(), "p1", avaliacao("REPROVADO", "  ")));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }

    @Test
    void reprovarMudaStatusParaReprovado() {
        PedidoAluguel p = pedidoDe("c1");
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));
        when(pedidoRepository.save(any(PedidoAluguel.class))).thenAnswer(i -> i.getArgument(0));

        service.avaliar(banco(), "p1", avaliacao("REPROVADO", "renda insuficiente"));

        assertEquals(StatusPedido.REPROVADO, p.getStatus());
    }

    @Test
    void pedidoCanceladoNaoPodeSerAprovado() {
        PedidoAluguel p = pedidoDe("c1");
        p.alterarStatus(StatusPedido.CANCELADO);
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class,
            () -> service.avaliar(empresa(), "p1", avaliacao("APROVADO", "")));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        assertEquals(StatusPedido.CANCELADO, p.getStatus());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void clienteNaoAvalia() {
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class,
            () -> service.avaliar(cliente("c1"), "p1", avaliacao("APROVADO", "")));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void pedidoAprovadoVaiParaExecucao() {
        PedidoAluguel p = pedidoDe("c1");
        p.alterarStatus(StatusPedido.APROVADO);
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));
        when(pedidoRepository.save(any(PedidoAluguel.class))).thenAnswer(i -> i.getArgument(0));

        service.colocarEmExecucao(empresa(), "p1");

        assertEquals(StatusPedido.CONTRATO_EM_EXECUCAO, p.getStatus());
    }

    @Test
    void pedidoCanceladoNaoVaiParaExecucao() {
        PedidoAluguel p = pedidoDe("c1");
        p.alterarStatus(StatusPedido.CANCELADO);
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.colocarEmExecucao(empresa(), "p1"));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        assertEquals(StatusPedido.CANCELADO, p.getStatus());
    }

    @Test
    void pedidoEmAnaliseNaoVaiParaExecucao() {
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(pedidoDe("c1")));
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.colocarEmExecucao(empresa(), "p1"));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void empresaNaoConcedeContrato() {
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class,
            () -> service.registrarContrato(empresa(), "p1", contratoForm()));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void bancoRegistraContratoOpcional() {
        PedidoAluguel p = pedidoDe("c1");
        p.alterarStatus(StatusPedido.APROVADO);
        assertNull(p.getContrato());
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));
        when(pedidoRepository.save(any(PedidoAluguel.class))).thenAnswer(i -> i.getArgument(0));

        service.registrarContrato(banco(), "p1", contratoForm());

        assertNotNull(p.getContrato());
        assertEquals("b1", p.getContrato().getBancoId());
        assertEquals(12, p.getContrato().getPrazoMeses());
        assertEquals("12000.50", p.getContrato().getValorFinanciado().toPlainString());
    }

    @Test
    void pedidoCanceladoNaoAceitaContrato() {
        PedidoAluguel p = pedidoDe("c1");
        p.alterarStatus(StatusPedido.CANCELADO);
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(p));
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class,
            () -> service.registrarContrato(banco(), "p1", contratoForm()));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void contratoExigeValorEPrazoValidos() {
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(pedidoDe("c1")));
        ContratoForm f = new ContratoForm();
        f.setValorFinanciado("0");
        f.setPrazoMeses("abc");
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.registrarContrato(banco(), "p1", f));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        assertEquals(2, e.getMensagens().size());
    }
}
