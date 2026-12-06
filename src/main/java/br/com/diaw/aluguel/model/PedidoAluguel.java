package br.com.diaw.aluguel.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pedidos")
public class PedidoAluguel {

    private static final Map<StatusPedido, Set<StatusPedido>> TRANSICOES = Map.of(
        StatusPedido.EM_ANALISE, EnumSet.of(StatusPedido.APROVADO, StatusPedido.REPROVADO, StatusPedido.CANCELADO),
        StatusPedido.APROVADO, EnumSet.of(StatusPedido.CONTRATO_EM_EXECUCAO, StatusPedido.CANCELADO),
        StatusPedido.REPROVADO, EnumSet.noneOf(StatusPedido.class),
        StatusPedido.CANCELADO, EnumSet.noneOf(StatusPedido.class),
        StatusPedido.CONTRATO_EM_EXECUCAO, EnumSet.noneOf(StatusPedido.class));

    @Id
    private String id;

    @Indexed
    private String clienteId;

    @Indexed
    private String automovelId;

    private LocalDateTime dataCriacao;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private StatusPedido status = StatusPedido.EM_ANALISE;

    private AvaliacaoFinanceira avaliacao;

    private ContratoCredito contrato;

    public boolean podeIrPara(StatusPedido novo) {
        return TRANSICOES.getOrDefault(status, Set.of()).contains(novo);
    }

    public void alterarStatus(StatusPedido novo) {
        if (!podeIrPara(novo)) {
            throw new IllegalStateException(
                "Transição inválida de " + status.getRotulo() + " para " + novo.getRotulo() + ".");
        }
        this.status = novo;
    }

    public boolean isEditavel() { return status == StatusPedido.EM_ANALISE; }
    public boolean isCancelavel() { return podeIrPara(StatusPedido.CANCELADO); }
    public boolean isAvaliavel() { return status == StatusPedido.EM_ANALISE; }
    public boolean isExecutavel() { return podeIrPara(StatusPedido.CONTRATO_EM_EXECUCAO); }
    public boolean isAceitaContrato() {
        return status != StatusPedido.CANCELADO && status != StatusPedido.REPROVADO;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getClienteId() { return clienteId; }
    public void setClienteId(String clienteId) { this.clienteId = clienteId; }
    public String getAutomovelId() { return automovelId; }
    public void setAutomovelId(String automovelId) { this.automovelId = automovelId; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public StatusPedido getStatus() { return status; }
    public AvaliacaoFinanceira getAvaliacao() { return avaliacao; }
    public void setAvaliacao(AvaliacaoFinanceira avaliacao) { this.avaliacao = avaliacao; }
    public ContratoCredito getContrato() { return contrato; }
    public void setContrato(ContratoCredito contrato) { this.contrato = contrato; }
}
