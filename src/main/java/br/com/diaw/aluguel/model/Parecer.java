package br.com.diaw.aluguel.model;

public enum Parecer {
    APROVADO("Aprovado"),
    REPROVADO("Reprovado");

    private final String rotulo;

    Parecer(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() { return rotulo; }
}
