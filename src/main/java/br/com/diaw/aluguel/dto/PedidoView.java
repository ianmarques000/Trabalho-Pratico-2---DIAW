package br.com.diaw.aluguel.dto;

import java.math.BigDecimal;
import br.com.diaw.aluguel.model.Automovel;
import br.com.diaw.aluguel.model.Cliente;
import br.com.diaw.aluguel.model.PedidoAluguel;

public class PedidoView {

    private final PedidoAluguel pedido;
    private final Cliente cliente;
    private final Automovel automovel;

    public PedidoView(PedidoAluguel pedido, Cliente cliente, Automovel automovel) {
        this.pedido = pedido;
        this.cliente = cliente;
        this.automovel = automovel;
    }

    public PedidoAluguel getPedido() { return pedido; }
    public Cliente getCliente() { return cliente; }
    public Automovel getAutomovel() { return automovel; }

    public String getClienteNome() {
        return cliente == null ? "(cliente removido)" : cliente.getNome();
    }

    public String getAutomovelDescricao() {
        return automovel == null ? "(automóvel removido)" : automovel.getDescricao();
    }

    public BigDecimal getRendaTotal() {
        return cliente == null ? null : cliente.getRendaTotal();
    }
}
