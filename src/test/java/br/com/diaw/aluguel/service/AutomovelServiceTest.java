package br.com.diaw.aluguel.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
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
import br.com.diaw.aluguel.dto.AutomovelForm;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Automovel;
import br.com.diaw.aluguel.model.Empresa;
import br.com.diaw.aluguel.model.Perfil;
import br.com.diaw.aluguel.repository.AutomovelRepository;
import br.com.diaw.aluguel.repository.PedidoRepository;
import br.com.diaw.aluguel.repository.UsuarioRepository;
import br.com.diaw.aluguel.security.UsuarioAutenticado;

@ExtendWith(MockitoExtension.class)
class AutomovelServiceTest {

    @Mock AutomovelRepository automovelRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock PedidoRepository pedidoRepository;

    AutomovelService service;

    @BeforeEach
    void setUp() {
        service = new AutomovelService(automovelRepository, usuarioRepository, pedidoRepository);
    }

    private UsuarioAutenticado cliente(String id) {
        return new UsuarioAutenticado(id, "Cliente", id + "@x.com", null, "Cliente", Perfil.CLIENTE);
    }

    private UsuarioAutenticado agente() {
        return new UsuarioAutenticado("e1", "Empresa", "e@x.com", null, "Empresa", Perfil.AGENTE);
    }

    private AutomovelForm formValido() {
        AutomovelForm f = new AutomovelForm();
        f.setMarca("Honda");
        f.setModelo("Civic");
        f.setAno("2022");
        f.setPlaca("abc-1d23");
        f.setMatricula("MAT-1");
        return f;
    }

    @Test
    void clienteCadastraAutomovelComoProprietario() {
        when(automovelRepository.save(any(Automovel.class))).thenAnswer(i -> i.getArgument(0));

        Automovel a = service.cadastrar(cliente("c1"), formValido());

        assertEquals("c1", a.getProprietarioId());
        assertEquals("ABC1D23", a.getPlaca());
    }

    @Test
    void agenteExigeProprietario() {
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cadastrar(agente(), formValido()));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        verify(automovelRepository, never()).save(any());
    }

    @Test
    void agenteInformaProprietarioExistente() {
        AutomovelForm f = formValido();
        f.setProprietarioId("c9");
        when(usuarioRepository.findById("c9")).thenReturn(Optional.of(new Empresa()));
        when(automovelRepository.save(any(Automovel.class))).thenAnswer(i -> i.getArgument(0));

        Automovel a = service.cadastrar(agente(), f);

        assertEquals("c9", a.getProprietarioId());
    }

    @Test
    void recusaPlacaRepetida() {
        Automovel existente = new Automovel();
        existente.setId("outro");
        when(automovelRepository.findByPlaca("ABC1D23")).thenReturn(Optional.of(existente));

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cadastrar(cliente("c1"), formValido()));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void recusaPlacaEAnoInvalidos() {
        AutomovelForm f = formValido();
        f.setPlaca("");
        f.setAno("abc");
        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.cadastrar(cliente("c1"), f));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        assertEquals(2, e.getMensagens().size());
    }

    @Test
    void clienteNaoEditaAutomovelDeOutro() {
        Automovel a = new Automovel();
        a.setId("a1");
        a.setProprietarioId("c1");
        when(automovelRepository.findById("a1")).thenReturn(Optional.of(a));

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class,
            () -> service.atualizar(cliente("c2"), "a1", formValido()));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void naoExcluiAutomovelComPedidoEmAndamento() {
        Automovel a = new Automovel();
        a.setId("a1");
        a.setProprietarioId("c1");
        when(automovelRepository.findById("a1")).thenReturn(Optional.of(a));
        when(pedidoRepository.existsByAutomovelIdAndStatusIn(eq("a1"), anyCollection())).thenReturn(true);

        ErroDeNegocio e = assertThrows(ErroDeNegocio.class, () -> service.excluir(cliente("c1"), "a1"));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(automovelRepository, never()).delete(any());
    }

    @Test
    void donoExcluiAutomovelSemPedidos() {
        Automovel a = new Automovel();
        a.setId("a1");
        a.setProprietarioId("c1");
        when(automovelRepository.findById("a1")).thenReturn(Optional.of(a));
        when(pedidoRepository.existsByAutomovelIdAndStatusIn(eq("a1"), anyCollection())).thenReturn(false);

        service.excluir(cliente("c1"), "a1");

        verify(automovelRepository).delete(a);
    }
}
