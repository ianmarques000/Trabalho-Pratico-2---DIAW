package br.com.diaw.aluguel.model;

public enum SituacaoCredito {
    SOLICITADO("Solicitado"),
    ATIVO("Ativo"),
    QUITADO("Quitado");

    private final String rotulo;

    SituacaoCredito(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() { return rotulo; }
}
