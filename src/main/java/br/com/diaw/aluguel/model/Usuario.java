package br.com.diaw.aluguel.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.crypto.password.PasswordEncoder;

@Document(collection = "usuarios")
public abstract class Usuario {

    @Id
    private String id;

    private String nome;

    @Indexed(unique = true)
    private String email;

    private String senha;

    public abstract Perfil getPerfil();

    public boolean autenticar(String senhaInformada, PasswordEncoder encoder) {
        return senhaInformada != null && senha != null && encoder.matches(senhaInformada, senha);
    }

    public String getTipo() { return getClass().getSimpleName(); }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
}