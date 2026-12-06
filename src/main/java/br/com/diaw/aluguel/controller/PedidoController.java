package br.com.diaw.aluguel.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.com.diaw.aluguel.dto.AvaliacaoForm;
import br.com.diaw.aluguel.dto.ContratoForm;
import br.com.diaw.aluguel.dto.PedidoForm;
import br.com.diaw.aluguel.dto.PedidoView;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.SituacaoCredito;
import br.com.diaw.aluguel.security.UsuarioAutenticado;
import br.com.diaw.aluguel.service.PedidoService;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("titulo", usuario != null && usuario.isAgente() ? "Pedidos de aluguel" : "Meus pedidos");
        model.addAttribute("pedidos", service.listar(usuario));
        model.addAttribute("pendentes", false);
        return "pedidos/index";
    }

    @GetMapping("/pendentes")
    public String pendentes(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("titulo", "Pedidos pendentes");
        model.addAttribute("pedidos", service.listarPendentes(usuario));
        model.addAttribute("pendentes", true);
        return "pedidos/index";
    }

    @GetMapping("/novo")
    public String formNovo(Model model) {
        return formulario(model, new PedidoForm(), null, "Novo pedido de aluguel");
    }

    @PostMapping
    public String criar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                        @ModelAttribute("form") PedidoForm form, Model model,
                        RedirectAttributes redirect, HttpServletResponse response) {
        try {
            var p = service.criar(usuario, form);
            redirect.addFlashAttribute("sucesso", "Pedido criado com status Em análise.");
            return "redirect:/pedidos/" + p.getId();
        } catch (ErroDeNegocio e) {
            return reexibir(e, model, response, form, null, "Novo pedido de aluguel");
        }
    }

    @GetMapping("/{id}")
    public String detalhar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                           @PathVariable String id, Model model) {
        PedidoView v = service.buscar(usuario, id);
        model.addAttribute("titulo", "Pedido");
        model.addAttribute("v", v);
        model.addAttribute("avaliacaoForm", new AvaliacaoForm());
        model.addAttribute("contratoForm", new ContratoForm());
        model.addAttribute("situacoes", SituacaoCredito.values());
        return "pedidos/show";
    }

    @GetMapping("/{id}/editar")
    public String formEditar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                             @PathVariable String id, Model model) {
        PedidoView v = service.buscar(usuario, id);
        if (!v.getPedido().isEditavel()) {
            throw new ErroDeNegocio(HttpStatus.CONFLICT, "Só é possível editar pedidos com status Em análise.");
        }
        return formulario(model, PedidoForm.de(v.getPedido()), id, "Editar pedido");
    }

    @PutMapping("/{id}")
    public String atualizar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                            @PathVariable String id,
                            @ModelAttribute("form") PedidoForm form,
                            Model model, RedirectAttributes redirect, HttpServletResponse response) {
        try {
            service.editar(usuario, id, form);
            redirect.addFlashAttribute("sucesso", "Pedido atualizado.");
            return "redirect:/pedidos/" + id;
        } catch (ErroDeNegocio e) {
            return reexibir(e, model, response, form, id, "Editar pedido");
        }
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                           @PathVariable String id, RedirectAttributes redirect) {
        return acao(id, redirect, "Pedido cancelado.", () -> service.cancelar(usuario, id));
    }

    @PostMapping("/{id}/avaliacao")
    public String avaliar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                          @PathVariable String id,
                          @ModelAttribute AvaliacaoForm form, RedirectAttributes redirect) {
        return acao(id, redirect, "Avaliação registrada e status atualizado.",
            () -> service.avaliar(usuario, id, form));
    }

    @PostMapping("/{id}/execucao")
    public String executar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                           @PathVariable String id, RedirectAttributes redirect) {
        return acao(id, redirect, "Contrato colocado em execução.",
            () -> service.colocarEmExecucao(usuario, id));
    }

    @PostMapping("/{id}/contrato")
    public String contrato(@AuthenticationPrincipal UsuarioAutenticado usuario,
                           @PathVariable String id,
                           @ModelAttribute ContratoForm form, RedirectAttributes redirect) {
        return acao(id, redirect, "Contrato de crédito registrado.",
            () -> service.registrarContrato(usuario, id, form));
    }

    private String acao(String id, RedirectAttributes redirect, String sucesso, Runnable operacao) {
        try {
            operacao.run();
            redirect.addFlashAttribute("sucesso", sucesso);
        } catch (ErroDeNegocio e) {
            if (e.getStatus() != HttpStatus.BAD_REQUEST && e.getStatus() != HttpStatus.CONFLICT) {
                throw e;
            }
            redirect.addFlashAttribute("erros", e.getMensagens());
        }
        return "redirect:/pedidos/" + id;
    }

    private String formulario(Model model, PedidoForm form, String pedidoId, String titulo) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("form", form);
        model.addAttribute("pedidoId", pedidoId);
        model.addAttribute("editar", pedidoId != null);
        model.addAttribute("automoveis", service.automoveisParaAluguel());
        return "pedidos/form";
    }

    private String reexibir(ErroDeNegocio e, Model model, HttpServletResponse response,
                            PedidoForm form, String pedidoId, String titulo) {
        if (e.getStatus() != HttpStatus.BAD_REQUEST && e.getStatus() != HttpStatus.CONFLICT) {
            throw e;
        }
        response.setStatus(e.getStatus().value());
        model.addAttribute("erros", e.getMensagens());
        return formulario(model, form, pedidoId, titulo);
    }
}
