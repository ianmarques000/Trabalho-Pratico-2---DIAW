package br.com.diaw.aluguel.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import br.com.diaw.aluguel.dto.AgenteForm;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Agente;
import br.com.diaw.aluguel.model.Banco;
import br.com.diaw.aluguel.model.Empresa;
import br.com.diaw.aluguel.model.Usuario;
import br.com.diaw.aluguel.repository.AutomovelRepository;
import br.com.diaw.aluguel.repository.UsuarioRepository;
import br.com.diaw.aluguel.security.UsuarioAutenticado;
import br.com.diaw.aluguel.util.CnpjUtil;

@Service
public class AgenteService {

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UsuarioRepository usuarioRepository;
    private final AutomovelRepository automovelRepository;
    private final PasswordEncoder passwordEncoder;

    public AgenteService(UsuarioRepository usuarioRepository,
                         AutomovelRepository automovelRepository,
                         PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.automovelRepository = automovelRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Agente cadastrar(AgenteForm form) {
        Dados d = validar(form, true);
        garantirUnicidade(d.cnpj(), d.email(), null);

        Agente a = d.banco() ? new Banco() : new Empresa();
        preencher(a, d);
        a.setSenha(passwordEncoder.encode(d.senha()));
        return (Agente) usuarioRepository.save(a);
    }

    public List<Agente> listar(UsuarioAutenticado solicitante) {
        exigirAgente(solicitante);
        List<Agente> lista = new ArrayList<>();
        for (Usuario u : usuarioRepository.listarAgentes(Sort.by("nome"))) {
            if (u instanceof Agente a) {
                lista.add(a);
            }
        }
        return lista;
    }

    public Agente buscar(UsuarioAutenticado solicitante, String id) {
        exigirAgente(solicitante);
        return buscarOuFalhar(id);
    }

    public Agente atualizar(UsuarioAutenticado solicitante, String id, AgenteForm form) {
        exigirProprio(solicitante, id);
        Agente a = buscarOuFalhar(id);

        form.setTipo(a instanceof Banco ? "BANCO" : "EMPRESA");
        Dados d = validar(form, false);
        garantirUnicidade(d.cnpj(), d.email(), id);

        preencher(a, d);
        if (!d.senha().isEmpty()) {
            a.setSenha(passwordEncoder.encode(d.senha()));
        }
        return (Agente) usuarioRepository.save(a);
    }

    public void excluir(UsuarioAutenticado solicitante, String id) {
        exigirProprio(solicitante, id);
        Agente a = buscarOuFalhar(id);
        if (automovelRepository.existsByProprietarioId(id)) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Este agente é proprietário de automóveis. Exclua ou transfira os automóveis antes.");
        }
        usuarioRepository.delete(a);
    }

    private record Dados(boolean banco, String nome, String email, String senha, String cnpj,
                         String endereco, String codigoBanco, String ramoAtividade) { }

    private Dados validar(AgenteForm f, boolean criacao) {
        List<String> erros = new ArrayList<>();
        String tipo = limpar(f.getTipo()).toUpperCase();
        String nome = limpar(f.getNome());
        String email = limpar(f.getEmail()).toLowerCase();
        String cnpj = CnpjUtil.somenteDigitos(f.getCnpj());
        String endereco = limpar(f.getEndereco());
        String senha = f.getSenha() == null ? "" : f.getSenha();

        if (!tipo.equals("BANCO") && !tipo.equals("EMPRESA")) erros.add("Escolha o tipo: Empresa ou Banco.");
        if (nome.isEmpty()) erros.add("O nome é obrigatório.");
        if (!EMAIL.matcher(email).matches()) erros.add("Informe um e-mail válido.");
        if (!CnpjUtil.valido(cnpj)) erros.add("Informe um CNPJ válido.");
        if (endereco.isEmpty()) erros.add("O endereço é obrigatório.");
        if (criacao && senha.length() < 6) erros.add("A senha deve ter ao menos 6 caracteres.");
        if (!criacao && !senha.isEmpty() && senha.length() < 6) erros.add("A nova senha deve ter ao menos 6 caracteres.");

        if (!erros.isEmpty()) {
            throw new ErroDeNegocio(HttpStatus.BAD_REQUEST, erros);
        }
        return new Dados(tipo.equals("BANCO"), nome, email, senha, cnpj, endereco,
            limpar(f.getCodigoBanco()), limpar(f.getRamoAtividade()));
    }

    private void preencher(Agente a, Dados d) {
        a.setNome(d.nome());
        a.setEmail(d.email());
        a.setCnpj(d.cnpj());
        a.setEndereco(d.endereco());
        if (a instanceof Banco b) {
            b.setCodigoBanco(d.codigoBanco());
        }
        if (a instanceof Empresa e) {
            e.setRamoAtividade(d.ramoAtividade());
        }
    }

    private void garantirUnicidade(String cnpj, String email, String idAtual) {
        List<String> erros = new ArrayList<>();
        Optional<Usuario> porCnpj = usuarioRepository.buscarPorCnpj(cnpj);
        if (porCnpj.isPresent() && !Objects.equals(porCnpj.get().getId(), idAtual)) {
            erros.add("Já existe um agente cadastrado com este CNPJ.");
        }
        Optional<Usuario> porEmail = usuarioRepository.findByEmail(email);
        if (porEmail.isPresent() && !Objects.equals(porEmail.get().getId(), idAtual)) {
            erros.add("Já existe um usuário cadastrado com este e-mail.");
        }
        if (!erros.isEmpty()) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT, erros);
        }
    }

    private void exigirAgente(UsuarioAutenticado s) {
        if (s == null) {
            throw new ErroDeNegocio(HttpStatus.UNAUTHORIZED, "É necessário estar autenticado.");
        }
        if (!s.isAgente()) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Apenas agentes podem acessar esta área.");
        }
    }

    private void exigirProprio(UsuarioAutenticado s, String id) {
        exigirAgente(s);
        if (!Objects.equals(s.getId(), id)) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Você só pode alterar os seus próprios dados.");
        }
    }

    private Agente buscarOuFalhar(String id) {
        return usuarioRepository.findById(id)
            .filter(u -> u instanceof Agente)
            .map(u -> (Agente) u)
            .orElseThrow(() -> new ErroDeNegocio(HttpStatus.NOT_FOUND, "Agente não encontrado."));
    }

    private static String limpar(String s) {
        return s == null ? "" : s.trim();
    }
}
