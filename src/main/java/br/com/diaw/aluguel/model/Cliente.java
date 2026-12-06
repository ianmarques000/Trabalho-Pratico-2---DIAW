package br.com.diaw.aluguel.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import br.com.diaw.aluguel.util.CpfUtil;

@Document(collection = "usuarios")
@TypeAlias("Cliente")
public class Cliente extends Usuario {

    public static final int MAX_RENDIMENTOS = 3;

    @Indexed(unique = true, sparse = true)
    private String cpf;

    private String rg;
    private String endereco;
    private String profissao;
    private List<Rendimento> rendimentos = new ArrayList<>();

    @Override
    public Perfil getPerfil() { return Perfil.CLIENTE; }



    public void adicionarRendimento(Rendimento rendimento) {
        if (rendimentos.size() >= MAX_RENDIMENTOS) {
            throw new IllegalStateException("Limite de " + MAX_RENDIMENTOS + " vínculos atingido.");
        }
        rendimentos.add(rendimento);
    }

    public BigDecimal getRendaTotal() {
        return rendimentos.stream()
            .map(Rendimento::getValor)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getCpfFormatado() { return CpfUtil.formatar(cpf); }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getRg() { return rg; }
    public void setRg(String rg) { this.rg = rg; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getProfissao() { return profissao; }
    public void setProfissao(String profissao) { this.profissao = profissao; }
    public List<Rendimento> getRendimentos() { return rendimentos; }

    public void setRendimentos(List<Rendimento> novos) {
        if (novos != null && novos.size() > MAX_RENDIMENTOS) {
            throw new IllegalArgumentException(
                "O cliente pode ter no máximo " + MAX_RENDIMENTOS + " vínculos de rendimento.");
        }
        this.rendimentos = novos == null ? new ArrayList<>() : new ArrayList<>(novos);
    }
}
