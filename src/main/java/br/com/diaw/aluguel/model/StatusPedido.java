package br.com.diaw.aluguel.model;

public enum StatusPedido {
    EM_ANALISE("Em análise"),
    APROVADO("Aprovado"),
    REPROVADO("Reprovado"),
    CANCELADO("Cancelado"),
    CONTRATO_EM_EXECUCAO("Contrato em execução");

    private final String rotulo;

    StatusPedido(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() { return rotulo; }

    public String getCss() { return name().toLowerCase().replace('_', '-'); }
}
