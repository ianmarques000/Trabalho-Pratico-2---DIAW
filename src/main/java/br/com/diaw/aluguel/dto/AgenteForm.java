package br.com.diaw.aluguel.dto;

import br.com.diaw.aluguel.model.Agente;
import br.com.diaw.aluguel.model.Banco;
import br.com.diaw.aluguel.model.Empresa;

public class AgenteForm {

    private String tipo;
    private String nome;
    private String email;
    private String senha;
    private String cnpj;
    private String endereco;
    private String codigoBanco;
    private String ramoAtividade;

    public static AgenteForm de(Agente a) {
        AgenteForm f = new AgenteForm();
        f.tipo = a instanceof Banco ? "BANCO" : "EMPRESA";
        f.nome = a.getNome();
        f.email = a.getEmail();
        f.cnpj = a.getCnpj();
        f.endereco = a.getEndereco();
        if (a instanceof Banco b) {
            f.codigoBanco = b.getCodigoBanco();
        }
        if (a instanceof Empresa e) {
            f.ramoAtividade = e.getRamoAtividade();
        }
        return f;
    }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getCodigoBanco() { return codigoBanco; }
    public void setCodigoBanco(String codigoBanco) { this.codigoBanco = codigoBanco; }
    public String getRamoAtividade() { return ramoAtividade; }
    public void setRamoAtividade(String ramoAtividade) { this.ramoAtividade = ramoAtividade; }
}
