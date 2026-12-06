package br.com.diaw.aluguel.dto;

public class ContratoForm {

    private String valorFinanciado;
    private String prazoMeses;

    private String situacao;

    public String getValorFinanciado() { return valorFinanciado; }
    public void setValorFinanciado(String valorFinanciado) { this.valorFinanciado = valorFinanciado; }
    public String getPrazoMeses() { return prazoMeses; }
    public void setPrazoMeses(String prazoMeses) { this.prazoMeses = prazoMeses; }
    public String getSituacao() { return situacao; }
    public void setSituacao(String situacao) { this.situacao = situacao; }
}
