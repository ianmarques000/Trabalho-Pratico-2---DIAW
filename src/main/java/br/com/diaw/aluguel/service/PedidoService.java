package br.com.diaw.aluguel.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import br.com.diaw.aluguel.dto.AvaliacaoForm;
import br.com.diaw.aluguel.dto.ContratoForm;
import br.com.diaw.aluguel.dto.PedidoForm;
import br.com.diaw.aluguel.dto.PedidoView;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Automovel;
import br.com.diaw.aluguel.model.AvaliacaoFinanceira;
import br.com.diaw.aluguel.model.ContratoCredito;
import br.com.diaw.aluguel.model.Parecer;
import br.com.diaw.aluguel.model.PedidoAluguel;
import br.com.diaw.aluguel.model.SituacaoCredito;
import br.com.diaw.aluguel.model.StatusPedido;
import br.com.diaw.aluguel.repository.AutomovelRepository;
import br.com.diaw.aluguel.repository.ClienteRepository;
import br.com.diaw.aluguel.repository.PedidoRepository;
import br.com.diaw.aluguel.security.UsuarioAutenticado;

@Service
public class PedidoService {

    private static final Sort MAIS_RECENTES = Sort.by(Sort.Direction.DESC, "dataCriacao");

    private final PedidoRepository pedidoRepository;
    private final AutomovelRepository automovelRepository;
    private final ClienteRepository clienteRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         AutomovelRepository automovelRepository,
                         ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.automovelRepository = automovelRepository;
        this.clienteRepository = clienteRepository;
    }

    public List<PedidoView> listar(UsuarioAutenticado solicitante) {
        exigirAutenticado(solicitante);
        List<PedidoAluguel> pedidos = solicitante.isCliente()
            ? pedidoRepository.findByClienteId(solicitante.getId(), MAIS_RECENTES)
            : pedidoRepository.findAll(MAIS_RECENTES);
        return visoes(pedidos);
    }

    public List<PedidoView> listarPendentes(UsuarioAutenticado solicitante) {
        exigirAgente(solicitante);
        return visoes(pedidoRepository.findByStatus(StatusPedido.EM_ANALISE, Sort.by("dataCriacao")));
    }

    public PedidoView buscar(UsuarioAutenticado solicitante, String id) {
        exigirAutenticado(solicitante);
        PedidoAluguel p = buscarOuFalhar(id);
        if (solicitante.isCliente()) {
            exigirDono(solicitante, p);
        }
        return visao(p);
    }

    public List<Automovel> automoveisParaAluguel() {
        return automovelRepository.findAll(Sort.by("marca", "modelo"));
    }

    public PedidoAluguel criar(UsuarioAutenticado solicitante, PedidoForm form) {
        exigirCliente(solicitante);
        PedidoAluguel p = new PedidoAluguel();
        p.setClienteId(solicitante.getId());
        p.setDataCriacao(LocalDateTime.now());
        aplicarForm(p, form);
        return pedidoRepository.save(p);
    }

    public PedidoAluguel editar(UsuarioAutenticado solicitante, String id, PedidoForm form) {
        exigirCliente(solicitante);
        PedidoAluguel p = buscarOuFalhar(id);
        exigirDono(solicitante, p);
        if (!p.isEditavel()) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Só é possível editar pedidos com status Em análise.");
        }
        aplicarForm(p, form);
        return pedidoRepository.save(p);
    }

    public PedidoAluguel cancelar(UsuarioAutenticado solicitante, String id) {
        exigirCliente(solicitante);
        PedidoAluguel p = buscarOuFalhar(id);
        exigirDono(solicitante, p);
        if (p.getStatus() == StatusPedido.CANCELADO) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT, "O pedido já está cancelado.");
        }
        if (!p.isCancelavel()) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Um pedido com status " + p.getStatus().getRotulo() + " não pode ser cancelado.");
        }
        p.alterarStatus(StatusPedido.CANCELADO);
        return pedidoRepository.save(p);
    }

    public PedidoAluguel avaliar(UsuarioAutenticado solicitante, String id, AvaliacaoForm form) {
        exigirAgente(solicitante);
        PedidoAluguel p = buscarOuFalhar(id);
        if (p.getStatus() == StatusPedido.CANCELADO) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT, "Um pedido cancelado não pode ser avaliado nem aprovado.");
        }
        if (!p.isAvaliavel()) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Só pedidos Em análise podem ser avaliados. Status atual: " + p.getStatus().getRotulo() + ".");
        }

        Parecer parecer = lerParecer(form.getParecer());
        String observacao = limpar(form.getObservacao());
        if (parecer == Parecer.REPROVADO && observacao.isEmpty()) {
            throw new ErroDeNegocio(HttpStatus.BAD_REQUEST, "Informe a justificativa da reprovação.");
        }

        p.setAvaliacao(new AvaliacaoFinanceira(
            solicitante.getId(), solicitante.getNome(), LocalDateTime.now(), parecer, observacao));
        p.alterarStatus(parecer == Parecer.APROVADO ? StatusPedido.APROVADO : StatusPedido.REPROVADO);
        return pedidoRepository.save(p);
    }

    public PedidoAluguel colocarEmExecucao(UsuarioAutenticado solicitante, String id) {
        exigirAgente(solicitante);
        PedidoAluguel p = buscarOuFalhar(id);
        if (p.getStatus() == StatusPedido.CANCELADO) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT, "Um pedido cancelado não pode ser colocado em execução.");
        }
        if (!p.isExecutavel()) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Só pedidos Aprovados podem ser colocados em execução. Status atual: "
                    + p.getStatus().getRotulo() + ".");
        }
        p.alterarStatus(StatusPedido.CONTRATO_EM_EXECUCAO);
        return pedidoRepository.save(p);
    }

    public PedidoAluguel registrarContrato(UsuarioAutenticado solicitante, String id, ContratoForm form) {
        exigirAgente(solicitante);
        if (!solicitante.isBanco()) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN,
                "Apenas agentes do tipo Banco podem conceder contrato de crédito.");
        }
        PedidoAluguel p = buscarOuFalhar(id);
        if (!p.isAceitaContrato()) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Um pedido com status " + p.getStatus().getRotulo() + " não aceita contrato de crédito.");
        }
        ContratoCredito existente = p.getContrato();
        if (existente != null && !Objects.equals(existente.getBancoId(), solicitante.getId())) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT,
                "Este pedido já tem contrato de crédito de outro banco.");
        }

        List<String> erros = new ArrayList<>();
        BigDecimal valor = parseValor(limpar(form.getValorFinanciado()));
        if (valor == null || valor.signum() <= 0) erros.add("Informe um valor financiado maior que zero.");
        int prazo = 0;
        try {
            prazo = Integer.parseInt(limpar(form.getPrazoMeses()));
            if (prazo <= 0) erros.add("O prazo deve ser de pelo menos 1 mês.");
        } catch (NumberFormatException e) {
            erros.add("Informe o prazo em meses (número inteiro).");
        }
        SituacaoCredito situacao = SituacaoCredito.SOLICITADO;
        String sit = limpar(form.getSituacao());
        if (!sit.isEmpty()) {
            try {
                situacao = SituacaoCredito.valueOf(sit.toUpperCase());
            } catch (IllegalArgumentException e) {
                erros.add("Situação do crédito inválida.");
            }
        }
        if (!erros.isEmpty()) {
            throw new ErroDeNegocio(HttpStatus.BAD_REQUEST, erros);
        }

        p.setContrato(new ContratoCredito(solicitante.getId(), solicitante.getNome(), valor, prazo, situacao));
        return pedidoRepository.save(p);
    }

    private void aplicarForm(PedidoAluguel p, PedidoForm f) {
        List<String> erros = new ArrayList<>();
        String automovelId = limpar(f.getAutomovelId());
        if (automovelId.isEmpty() || automovelRepository.findById(automovelId).isEmpty()) {
            erros.add("Escolha um automóvel válido.");
        }
        LocalDate inicio = parseData(limpar(f.getDataInicio()), "inicial", erros);
        LocalDate fim = parseData(limpar(f.getDataFim()), "final", erros);
        if (inicio != null && fim != null && !fim.isAfter(inicio)) {
            erros.add("A data final deve ser posterior à data inicial.");
        }
        if (!erros.isEmpty()) {
            throw new ErroDeNegocio(HttpStatus.BAD_REQUEST, erros);
        }
        p.setAutomovelId(automovelId);
        p.setDataInicio(inicio);
        p.setDataFim(fim);
    }

    private LocalDate parseData(String txt, String nome, List<String> erros) {
        if (txt.isEmpty()) {
            erros.add("Informe a data " + nome + ".");
            return null;
        }
        try {
            return LocalDate.parse(txt);
        } catch (DateTimeParseException e) {
            erros.add("Data " + nome + " inválida.");
            return null;
        }
    }

    private Parecer lerParecer(String txt) {
        try {
            return Parecer.valueOf(limpar(txt).toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ErroDeNegocio(HttpStatus.BAD_REQUEST, "Escolha o parecer: aprovado ou reprovado.");
        }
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

    private List<PedidoView> visoes(List<PedidoAluguel> pedidos) {
        List<PedidoView> lista = new ArrayList<>();
        for (PedidoAluguel p : pedidos) {
            lista.add(visao(p));
        }
        return lista;
    }

    private PedidoView visao(PedidoAluguel p) {
        var cliente = p.getClienteId() == null ? null : clienteRepository.findById(p.getClienteId()).orElse(null);
        var automovel = p.getAutomovelId() == null ? null : automovelRepository.findById(p.getAutomovelId()).orElse(null);
        return new PedidoView(p, cliente, automovel);
    }

    private PedidoAluguel buscarOuFalhar(String id) {
        return pedidoRepository.findById(id)
            .orElseThrow(() -> new ErroDeNegocio(HttpStatus.NOT_FOUND, "Pedido não encontrado."));
    }

    private void exigirAutenticado(UsuarioAutenticado s) {
        if (s == null) {
            throw new ErroDeNegocio(HttpStatus.UNAUTHORIZED, "É necessário estar autenticado.");
        }
    }

    private void exigirCliente(UsuarioAutenticado s) {
        exigirAutenticado(s);
        if (!s.isCliente()) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Apenas clientes podem fazer esta operação.");
        }
    }

    private void exigirAgente(UsuarioAutenticado s) {
        exigirAutenticado(s);
        if (!s.isAgente()) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Apenas agentes podem fazer esta operação.");
        }
    }

    private void exigirDono(UsuarioAutenticado s, PedidoAluguel p) {
        if (!Objects.equals(s.getId(), p.getClienteId())) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Você só pode acessar e alterar os seus próprios pedidos.");
        }
    }

    private static String limpar(String s) {
        return s == null ? "" : s.trim();
    }
}
