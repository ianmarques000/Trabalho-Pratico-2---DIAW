package br.com.diaw.aluguel.dto;

import br.com.diaw.aluguel.model.Automovel;

public class AutomovelForm {

    private String marca;
    private String modelo;
    private String ano;
    private String placa;
    private String matricula;
    private String proprietarioId;

    public static AutomovelForm de(Automovel a) {
        AutomovelForm f = new AutomovelForm();
        f.marca = a.getMarca();
        f.modelo = a.getModelo();
        f.ano = String.valueOf(a.getAno());
        f.placa = a.getPlaca();
        f.matricula = a.getMatricula();
        f.proprietarioId = a.getProprietarioId();
        return f;
    }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getAno() { return ano; }
    public void setAno(String ano) { this.ano = ano; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getProprietarioId() { return proprietarioId; }
    public void setProprietarioId(String proprietarioId) { this.proprietarioId = proprietarioId; }
}
