package br.com.diaw.aluguel.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import br.com.diaw.aluguel.util.CnpjUtil;

@Document(collection = "usuarios")
public abstract class Agente extends Usuario {

    @Indexed(unique = true, sparse = true)
    private String cnpj;

    private String endereco;

    @Override
    public Perfil getPerfil() { return Perfil.AGENTE; }

    public String getCnpjFormatado() { return CnpjUtil.formatar(cnpj); }

    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
}
