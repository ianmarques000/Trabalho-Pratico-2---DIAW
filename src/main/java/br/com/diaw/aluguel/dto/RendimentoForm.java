package br.com.diaw.aluguel.dto;

public class RendimentoForm {

    private String entidadeEmpregadora;
    private String valor;

    public RendimentoForm() { }

    public RendimentoForm(String entidadeEmpregadora, String valor) {
        this.entidadeEmpregadora = entidadeEmpregadora;
        this.valor = valor;
    }

    public String getEntidadeEmpregadora() { return entidadeEmpregadora; }
    public void setEntidadeEmpregadora(String entidadeEmpregadora) { this.entidadeEmpregadora = entidadeEmpregadora; }
    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }
}
