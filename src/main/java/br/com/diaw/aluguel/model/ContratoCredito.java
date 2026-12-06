package br.com.diaw.aluguel.model;

import java.math.BigDecimal;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

public class ContratoCredito {

    private String bancoId;
    private String bancoNome;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal valorFinanciado;

    private int prazoMeses;
    private SituacaoCredito situacao;

    public ContratoCredito() { }

    public ContratoCredito(String bancoId, String bancoNome, BigDecimal valorFinanciado,
                           int prazoMeses, SituacaoCredito situacao) {
        this.bancoId = bancoId;
        this.bancoNome = bancoNome;
        this.valorFinanciado = valorFinanciado;
        this.prazoMeses = prazoMeses;
        this.situacao = situacao;
    }

    public String getBancoId() { return bancoId; }
    public void setBancoId(String bancoId) { this.bancoId = bancoId; }
    public String getBancoNome() { return bancoNome; }
    public void setBancoNome(String bancoNome) { this.bancoNome = bancoNome; }
    public BigDecimal getValorFinanciado() { return valorFinanciado; }
    public void setValorFinanciado(BigDecimal valorFinanciado) { this.valorFinanciado = valorFinanciado; }
    public int getPrazoMeses() { return prazoMeses; }
    public void setPrazoMeses(int prazoMeses) { this.prazoMeses = prazoMeses; }
    public SituacaoCredito getSituacao() { return situacao; }
    public void setSituacao(SituacaoCredito situacao) { this.situacao = situacao; }
}
