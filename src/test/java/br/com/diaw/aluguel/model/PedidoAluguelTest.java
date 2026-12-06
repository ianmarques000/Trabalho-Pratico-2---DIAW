package br.com.diaw.aluguel.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PedidoAluguelTest {

    @Test
    void pedidoNasceEmAnalise() {
        PedidoAluguel p = new PedidoAluguel();
        assertEquals(StatusPedido.EM_ANALISE, p.getStatus());
        assertTrue(p.isEditavel());
        assertTrue(p.isAvaliavel());
        assertTrue(p.isCancelavel());
    }

    @Test
    void emAnalisePodeSerAprovadoReprovadoOuCancelado() {
        for (StatusPedido destino : new StatusPedido[] {
                StatusPedido.APROVADO, StatusPedido.REPROVADO, StatusPedido.CANCELADO }) {
            PedidoAluguel p = new PedidoAluguel();
            p.alterarStatus(destino);
            assertEquals(destino, p.getStatus());
        }
    }

    @Test
    void emAnaliseNaoVaiDiretoParaExecucao() {
        PedidoAluguel p = new PedidoAluguel();
        assertThrows(IllegalStateException.class, () -> p.alterarStatus(StatusPedido.CONTRATO_EM_EXECUCAO));
    }

    @Test
    void pedidoCanceladoNaoPodeSerAprovadoNemExecutado() {
        PedidoAluguel p = new PedidoAluguel();
        p.alterarStatus(StatusPedido.CANCELADO);
        assertThrows(IllegalStateException.class, () -> p.alterarStatus(StatusPedido.APROVADO));
        assertThrows(IllegalStateException.class, () -> p.alterarStatus(StatusPedido.CONTRATO_EM_EXECUCAO));
        assertFalse(p.isExecutavel());
        assertFalse(p.isAvaliavel());
        assertFalse(p.isAceitaContrato());
    }

    @Test
    void aprovadoPodeIrParaExecucaoOuSerCancelado() {
        PedidoAluguel p = new PedidoAluguel();
        p.alterarStatus(StatusPedido.APROVADO);
        assertTrue(p.isExecutavel());
        assertTrue(p.isCancelavel());
        assertFalse(p.isEditavel());
        p.alterarStatus(StatusPedido.CONTRATO_EM_EXECUCAO);
        assertFalse(p.isCancelavel());
    }

    @Test
    void reprovadoNaoAvancaENaoAceitaContrato() {
        PedidoAluguel p = new PedidoAluguel();
        p.alterarStatus(StatusPedido.REPROVADO);
        assertThrows(IllegalStateException.class, () -> p.alterarStatus(StatusPedido.APROVADO));
        assertFalse(p.isAceitaContrato());
    }
}
