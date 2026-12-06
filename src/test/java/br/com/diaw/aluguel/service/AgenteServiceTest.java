package br.com.diaw.aluguel.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import br.com.diaw.aluguel.dto.AgenteForm;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Agente;
import br.com.diaw.aluguel.model.Banco;
import br.com.diaw.aluguel.model.Empresa;
import br.com.diaw.aluguel.model.Perfil;
import br.com.diaw.aluguel.repository.AutomovelRepository;
import br.com.diaw.aluguel.repository.UsuarioRepository;
import br.com.diaw.aluguel.security.UsuarioAutenticado;

@ExtendWith(MockitoExtension.class)
class AgenteServiceTest {

    @Mock UsuarioRepository usuarioRepository;
    @Mock AutomovelRepository automovelRepository;
    @Mock PasswordEncoder encoder;

    AgenteService service;

    @BeforeEach
    void setUp() {
        service = new AgenteService(usuarioRepository, automovelRepository, encoder);
    }

    private AgenteForm formValido(String tipo) {
        AgenteForm f = new AgenteForm();
        f.setTipo(tipo);
        f.setNome("Agente X");
        f.setEmail("Agente@X.com");
        f.setCnpj("11.222.333/0001-81");
        f.setEndereco("Rua A, 1");
        f.setSenha("123456");
        return f;
    }

    private UsuarioAutenticado agente(String id) {
        return new UsuarioAutenticado(id, "Agente", "a@x.com", null, "Banco", Perfil.AGENTE);
    }

    @Test
    void cadastraBancoOuEmpresaConformeOTipo() {
        when(encoder.encode("123456")).thenReturn("hash");
        when(usuarioRepository.save(any(Agente.class))).thenAnswer(i -> i.getArgument(0));

        assertInstanceOf(Banco.class, service.cadastrar(formValido("BANCO")));
        assertInstanceOf(Empresa.class, service.cadastrar(formValido("EMPRESA")));
    }

    @Test
    void normalizaEmailECnpj() {
        when(encoder.encode("123456")).thenReturn("hash");
        when(usuarioRepository.save(any(Agente.class))).thenAnswer(i -> i.getArgument(0));

        Agente a = service.cadastrar(formValido("BANCO"));

        assertEquals("agente@x.com", a.getEmail());
        assertEquals("11222333000181", a.getCnpj());
        assertEquals("hash", a.getSenha());
    }

    @Test
    void recusaTipoInvalidoECnpjInvalido() {
        AgenteForm f = formValido("OUTRO");
        f.setCnpj("123");
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cadastrar(f));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        assertEquals(2, e.getMensagens().size());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void recusaCnpjRepetido() {
        Empresa outra = new Empresa();
        outra.setId("x");
        when(usuarioRepository.buscarPorCnpj("11222333000181")).thenReturn(Optional.of(outra));

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cadastrar(formValido("EMPRESA")));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void agenteSoAlteraOsProprioDados() {
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class,
            () -> service.atualizar(agente("a1"), "a2", formValido("BANCO")));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void naoExcluiAgenteQueTemAutomoveis() {
        Banco b = new Banco();
        b.setId("a1");
        when(usuarioRepository.findById("a1")).thenReturn(Optional.of(b));
        when(automovelRepository.existsByProprietarioId("a1")).thenReturn(true);

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.excluir(agente("a1"), "a1"));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(usuarioRepository, never()).delete(any());
    }
}
