package br.com.diaw.aluguel.security;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import br.com.diaw.aluguel.model.Perfil;
import br.com.diaw.aluguel.model.Usuario;

public class UsuarioAutenticado implements UserDetails, CredentialsContainer {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nome;
    private final String email;
    private final String tipo;
    private final Perfil perfil;
    private String senha;

    public UsuarioAutenticado(String id, String nome, String email, String senha, String tipo, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.tipo = tipo;
        this.perfil = perfil;
    }

    public static UsuarioAutenticado de(Usuario u) {
        return new UsuarioAutenticado(u.getId(), u.getNome(), u.getEmail(), u.getSenha(), u.getTipo(), u.getPerfil());
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getTipo() { return tipo; }
    public Perfil getPerfil() { return perfil; }
    public boolean isCliente() { return perfil == Perfil.CLIENTE; }
    public boolean isAgente() { return perfil == Perfil.AGENTE; }
    public boolean isBanco() { return isAgente() && "Banco".equals(tipo); }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
    }

    @Override public String getPassword() { return senha; }
    @Override public String getUsername() { return email; }
    @Override public void eraseCredentials() { this.senha = null; }
}
