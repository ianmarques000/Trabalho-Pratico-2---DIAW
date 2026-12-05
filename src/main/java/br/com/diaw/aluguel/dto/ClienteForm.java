package br.com.diaw.aluguel.dto;

import java.util.ArrayList;
import java.util.List;
import br.com.diaw.aluguel.model.Cliente;
import br.com.diaw.aluguel.model.Rendimento;

public class ClienteForm {

    private String nome;
    private String email;
    private String cpf;
    private String rg;
    private String endereco;
    private String profissao;
    private String senha;
    private List<RendimentoForm> rendimentos = new ArrayList<>();

    public static ClienteForm de(Cliente c) {
        ClienteForm f = new ClienteForm();
        f.nome = c.getNome();
        f.email = c.getEmail();
        f.cpf = c.getCpf();
        f.rg = c.getRg();
        f.endereco = c.getEndereco();
        f.profissao = c.getProfissao();
        for (Rendimento r : c.getRendimentos()) {
            f.rendimentos.add(new RendimentoForm(r.getEntidadeEmpregadora(),
                r.getValor() == null ? "" : r.getValor().toPlainString()));
        }
        return f;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getRg() { return rg; }
    public void setRg(String rg) { this.rg = rg; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getProfissao() { return profissao; }
    public void setProfissao(String profissao) { this.profissao = profissao; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public List<RendimentoForm> getRendimentos() { return rendimentos; }
    public void setRendimentos(List<RendimentoForm> rendimentos) {
        this.rendimentos = rendimentos == null ? new ArrayList<>() : rendimentos;
    }
}
