package br.com.diaw.aluguel.service;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import br.com.diaw.aluguel.dto.AutomovelForm;
import br.com.diaw.aluguel.dto.AutomovelView;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Automovel;
import br.com.diaw.aluguel.model.StatusPedido;
import br.com.diaw.aluguel.model.Usuario;
import br.com.diaw.aluguel.repository.AutomovelRepository;
import br.com.diaw.aluguel.repository.PedidoRepository;
import br.com.diaw.aluguel.repository.UsuarioRepository;
import br.com.diaw.aluguel.security.UsuarioAutenticado;

@Service
public class AutomovelService {

    private final AutomovelRepository automovelRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;

    public AutomovelService(AutomovelRepository automovelRepository,
                            UsuarioRepository usuarioRepository,
                            PedidoRepository pedidoRepository) {
        this.automovelRepository = automovelRepository;
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
    }

    public List<AutomovelView> listar(UsuarioAutenticado solicitante) {
        exigirAutenticado(solicitante);
        List<AutomovelView> lista = new ArrayList<>();
        for (Automovel a : automovelRepository.findAll(Sort.by("marca", "modelo"))) {
            lista.add(visao(solicitante, a));
        }
        return lista;
    }

    public AutomovelView buscar(UsuarioAutenticado solicitante, String id) {
        exigirAutenticado(solicitante);
        return visao(solicitante, buscarOuFalhar(id));
    }

    public List<Usuario> proprietariosPossiveis(UsuarioAutenticado solicitante) {
        exigirAutenticado(solicitante);
        if (solicitante.isAgente()) {
            return usuarioRepository.findAll(Sort.by("nome"));
        }
        Optional<Usuario> eu = usuarioRepository.findById(solicitante.getId());
        List<Usuario> lista = new ArrayList<>();
        eu.ifPresent(lista::add);
        return lista;
    }

    public Automovel cadastrar(UsuarioAutenticado solicitante, AutomovelForm form) {
        exigirAutenticado(solicitante);
        Automovel a = new Automovel();
        preencher(solicitante, a, form);
        return automovelRepository.save(a);
    }

    public Automovel atualizar(UsuarioAutenticado solicitante, String id, AutomovelForm form) {
        exigirAutenticado(solicitante);
        Automovel a = buscarOuFalhar(id);
        exigirPermissao(solicitante, a);
        preencher(solicitante, a, form);
        return automovelRepository.save(a);
    }

    public void excluir(UsuarioAutenticado solicitante, String id) {
        exigirAutenticado(solicitante);
        Automovel a = buscarOuFalhar(id);
        exigirPermissao(solicitante, a);
        boolean emUso = pedidoRepository.existsByAutomovelIdAndStatusIn(id, EnumSet.of(
            StatusPedido.EM_ANALISE, StatusPedido.APROVADO, StatusPedido.CONTRATO_EM_EXECUCAO));
        if (emUso) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Este automóvel tem pedidos em andamento e não pode ser excluído.");
        }
        automovelRepository.delete(a);
    }

    public boolean podeEditar(UsuarioAutenticado solicitante, Automovel a) {
        return solicitante != null
            && (solicitante.isAgente() || Objects.equals(solicitante.getId(), a.getProprietarioId()));
    }

    private void preencher(UsuarioAutenticado solicitante, Automovel a, AutomovelForm f) {
        List<String> erros = new ArrayList<>();
        String marca = limpar(f.getMarca());
        String modelo = limpar(f.getModelo());
        String placa = limpar(f.getPlaca()).toUpperCase().replace("-", "").replace(" ", "");
        String matricula = limpar(f.getMatricula());

        if (marca.isEmpty()) erros.add("A marca é obrigatória.");
        if (modelo.isEmpty()) erros.add("O modelo é obrigatório.");
        if (matricula.isEmpty()) erros.add("A matrícula/identificador é obrigatória.");
        if (placa.isEmpty()) erros.add("A placa é obrigatória.");

        int ano = 0;
        try {
            ano = Integer.parseInt(limpar(f.getAno()));
            if (ano <= 0) {
                erros.add("Informe um ano válido.");
            }
        } catch (NumberFormatException e) {
            erros.add("Informe um ano válido.");
        }

        String proprietarioId;
        if (solicitante.isCliente()) {
            proprietarioId = solicitante.getId();
        } else {
            proprietarioId = limpar(f.getProprietarioId());
            if (proprietarioId.isEmpty()) {
                erros.add("O proprietário é obrigatório (cliente, empresa ou banco).");
            } else if (usuarioRepository.findById(proprietarioId).isEmpty()) {
                erros.add("Proprietário não encontrado.");
            }
        }

        if (!erros.isEmpty()) {
            throw new ErroDeNegocio(HttpStatus.BAD_REQUEST, erros);
        }

        List<String> conflitos = new ArrayList<>();
        Optional<Automovel> porPlaca = automovelRepository.findByPlaca(placa);
        if (porPlaca.isPresent() && !Objects.equals(porPlaca.get().getId(), a.getId())) {
            conflitos.add("Já existe um automóvel cadastrado com esta placa.");
        }
        Optional<Automovel> porMatricula = automovelRepository.findByMatricula(matricula);
        if (porMatricula.isPresent() && !Objects.equals(porMatricula.get().getId(), a.getId())) {
            conflitos.add("Já existe um automóvel cadastrado com esta matrícula.");
        }
        if (!conflitos.isEmpty()) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT, conflitos);
        }

        a.setMarca(marca);
        a.setModelo(modelo);
        a.setAno(ano);
        a.setPlaca(placa);
        a.setMatricula(matricula);
        a.setProprietarioId(proprietarioId);
    }

    private AutomovelView visao(UsuarioAutenticado solicitante, Automovel a) {
        Usuario dono = a.getProprietarioId() == null ? null
            : usuarioRepository.findById(a.getProprietarioId()).orElse(null);
        return new AutomovelView(a, dono, podeEditar(solicitante, a));
    }

    private void exigirPermissao(UsuarioAutenticado solicitante, Automovel a) {
        if (!podeEditar(solicitante, a)) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Você só pode alterar os seus próprios automóveis.");
        }
    }

    private void exigirAutenticado(UsuarioAutenticado solicitante) {
        if (solicitante == null) {
            throw new ErroDeNegocio(HttpStatus.UNAUTHORIZED, "É necessário estar autenticado.");
        }
    }

    private Automovel buscarOuFalhar(String id) {
        return automovelRepository.findById(id)
            .orElseThrow(() -> new ErroDeNegocio(HttpStatus.NOT_FOUND, "Automóvel não encontrado."));
    }

    private static String limpar(String s) {
        return s == null ? "" : s.trim();
    }
}
