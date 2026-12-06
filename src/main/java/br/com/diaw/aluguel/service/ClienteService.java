package br.com.diaw.aluguel.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import br.com.diaw.aluguel.dto.ClienteForm;
import br.com.diaw.aluguel.dto.RendimentoForm;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Cliente;
import br.com.diaw.aluguel.model.Rendimento;
import br.com.diaw.aluguel.model.StatusPedido;
import br.com.diaw.aluguel.repository.AutomovelRepository;
import br.com.diaw.aluguel.repository.PedidoRepository;
import br.com.diaw.aluguel.repository.ClienteRepository;
import br.com.diaw.aluguel.repository.UsuarioRepository;
import br.com.diaw.aluguel.security.UsuarioAutenticado;
import br.com.diaw.aluguel.util.CpfUtil;

@Service
public class ClienteService {

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final AutomovelRepository automovelRepository;
    private final PedidoRepository pedidoRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(ClienteRepository clienteRepository,
                          UsuarioRepository usuarioRepository,
                          AutomovelRepository automovelRepository,
                          PedidoRepository pedidoRepository,
                          PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.automovelRepository = automovelRepository;
        this.pedidoRepository = pedidoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Cliente cadastrar(ClienteForm form) {
        Dados d = validar(form, true);
        garantirUnicidade(d.cpf(), d.email(), null);

        Cliente c = new Cliente();
        c.setNome(d.nome());
        c.setEmail(d.email());
        c.setCpf(d.cpf());
        c.setRg(d.rg());
        c.setEndereco(d.endereco());
        c.setProfissao(d.profissao());
        c.setRendimentos(d.rendimentos());
        c.setSenha(passwordEncoder.encode(d.senha()));
        return clienteRepository.save(c);
    }

    public List<Cliente> listar(UsuarioAutenticado solicitante) {
        if (solicitante == null || !solicitante.isAgente()) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Apenas agentes podem listar clientes.");
        }
        return clienteRepository.listarTodos(Sort.by("nome"));
    }

    public Cliente buscar(UsuarioAutenticado solicitante, String id) {
        if (solicitante == null) {
            throw new ErroDeNegocio(HttpStatus.UNAUTHORIZED, "É necessário estar autenticado.");
        }
        if (solicitante.isCliente()) {
            exigirAcessoProprio(solicitante, id);
        }
        return buscarOuFalhar(id);
    }

    public Cliente atualizar(UsuarioAutenticado solicitante, String id, ClienteForm form) {
        exigirAcessoProprio(solicitante, id);
        Cliente c = buscarOuFalhar(id);
        Dados d = validar(form, false);
        garantirUnicidade(d.cpf(), d.email(), id);

        c.setNome(d.nome());
        c.setEmail(d.email());
        c.setCpf(d.cpf());
        c.setRg(d.rg());
        c.setEndereco(d.endereco());
        c.setProfissao(d.profissao());
        c.setRendimentos(d.rendimentos());
        if (!d.senha().isEmpty()) {
            c.setSenha(passwordEncoder.encode(d.senha()));
        }
        return clienteRepository.save(c);
    }

    public void excluir(UsuarioAutenticado solicitante, String id) {
        exigirAcessoProprio(solicitante, id);
        Cliente c = buscarOuFalhar(id);

        if (automovelRepository.existsByProprietarioId(id)) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Você é proprietário de automóveis. Exclua ou transfira os automóveis antes de excluir o cadastro.");
        }
        if (pedidoRepository.existsByClienteIdAndStatusIn(id, EnumSet.of(
                StatusPedido.EM_ANALISE, StatusPedido.APROVADO, StatusPedido.CONTRATO_EM_EXECUCAO))) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Você tem pedidos em andamento. Cancele-os ou aguarde a conclusão antes de excluir o cadastro.");
        }
        // restam apenas pedidos encerrados (cancelados/reprovados): saem junto, sem deixar órfãos
        pedidoRepository.deleteByClienteId(id);
        clienteRepository.delete(c);
    }

    private record Dados(String nome, String email, String cpf, String rg, String endereco,
                         String profissao, String senha, List<Rendimento> rendimentos) { }

    private Dados validar(ClienteForm f, boolean criacao) {
        List<String> erros = new ArrayList<>();
        String nome = limpar(f.getNome());
        String email = limpar(f.getEmail()).toLowerCase();
        String cpf = CpfUtil.somenteDigitos(f.getCpf());
        String rg = limpar(f.getRg());
        String endereco = limpar(f.getEndereco());
        String profissao = limpar(f.getProfissao());
        String senha = f.getSenha() == null ? "" : f.getSenha();

        if (nome.isEmpty()) erros.add("O nome é obrigatório.");
        if (!EMAIL.matcher(email).matches()) erros.add("Informe um e-mail válido.");
        if (!CpfUtil.valido(cpf)) erros.add("Informe um CPF válido.");
        if (rg.isEmpty()) erros.add("O RG é obrigatório.");
        if (endereco.isEmpty()) erros.add("O endereço é obrigatório.");
        if (profissao.isEmpty()) erros.add("A profissão é obrigatória.");
        if (criacao && senha.length() < 6) erros.add("A senha deve ter ao menos 6 caracteres.");
        if (!criacao && !senha.isEmpty() && senha.length() < 6) erros.add("A nova senha deve ter ao menos 6 caracteres.");

        List<Rendimento> rendimentos = normalizarRendimentos(f.getRendimentos(), erros);

        if (!erros.isEmpty()) {
            throw new ErroDeNegocio(HttpStatus.BAD_REQUEST, erros);
        }
        return new Dados(nome, email, cpf, rg, endereco, profissao, senha, rendimentos);
    }

    private List<Rendimento> normalizarRendimentos(List<RendimentoForm> brutos, List<String> erros) {
        List<Rendimento> lista = new ArrayList<>();
        if (brutos == null) {
            return lista;
        }
        for (int i = 0; i < brutos.size(); i++) {
            RendimentoForm r = brutos.get(i);
            if (r == null) continue;
            String entidade = limpar(r.getEntidadeEmpregadora());
            String valorTxt = limpar(r.getValor());
            if (entidade.isEmpty() && valorTxt.isEmpty()) continue;

            int n = i + 1;
            if (entidade.isEmpty()) erros.add("Vínculo " + n + ": informe a entidade empregadora.");
            BigDecimal valor = parseValor(valorTxt);
            if (valor == null || valor.signum() < 0) {
                erros.add("Vínculo " + n + ": informe um rendimento válido (maior ou igual a zero).");
            }
            lista.add(new Rendimento(entidade, valor));
        }
        if (lista.size() > Cliente.MAX_RENDIMENTOS) {
            erros.add("Um cliente pode ter no máximo " + Cliente.MAX_RENDIMENTOS
                + " vínculos empregatícios/rendimentos.");
        }
        return lista;
    }

    private BigDecimal parseValor(String txt) {
        if (txt.isEmpty()) return null;
        String normalizado = txt.contains(",") ? txt.replace(".", "").replace(",", ".") : txt;
        try {
            return new BigDecimal(normalizado);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void garantirUnicidade(String cpf, String email, String idAtual) {
        List<String> erros = new ArrayList<>();
        Optional<Cliente> porCpf = clienteRepository.findByCpf(cpf);
        if (porCpf.isPresent() && !Objects.equals(porCpf.get().getId(), idAtual)) {
            erros.add("Já existe um cliente cadastrado com este CPF.");
        }
        var porEmail = usuarioRepository.findByEmail(email);
        if (porEmail.isPresent() && !Objects.equals(porEmail.get().getId(), idAtual)) {
            erros.add("Já existe um usuário cadastrado com este e-mail.");
        }
        if (!erros.isEmpty()) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT, erros);
        }
    }

    private void exigirAcessoProprio(UsuarioAutenticado solicitante, String id) {
        if (solicitante == null) {
            throw new ErroDeNegocio(HttpStatus.UNAUTHORIZED, "É necessário estar autenticado.");
        }
        if (!solicitante.isCliente() || !Objects.equals(solicitante.getId(), id)) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Você só pode acessar e alterar os seus próprios dados.");
        }
    }

    private Cliente buscarOuFalhar(String id) {
        return clienteRepository.findById(id)
            .orElseThrow(() -> new ErroDeNegocio(HttpStatus.NOT_FOUND, "Cliente não encontrado."));
    }

    private static String limpar(String s) {
        return s == null ? "" : s.trim();
    }
}
