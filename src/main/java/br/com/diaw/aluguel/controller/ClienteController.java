package br.com.diaw.aluguel.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.com.diaw.aluguel.dto.ClienteForm;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Cliente;
import br.com.diaw.aluguel.security.UsuarioAutenticado;
import br.com.diaw.aluguel.service.ClienteService;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        List<Cliente> clientes = service.listar(usuario);
        model.addAttribute("titulo", "Clientes");
        model.addAttribute("clientes", clientes);
        return "clientes/index";
    }

    @GetMapping("/novo")
    public String formNovo(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        if (usuario != null) {
            return "redirect:/";
        }
        return formulario(model, new ClienteForm(), null, "Cadastro de cliente");
    }

    @PostMapping
    public String criar(@ModelAttribute("form") ClienteForm form, Model model,
                        RedirectAttributes redirect, HttpServletResponse response) {
        try {
            service.cadastrar(form);
            redirect.addFlashAttribute("sucesso", "Cadastro realizado! Faça login para continuar.");
            return "redirect:/login";
        } catch (ErroDeNegocio e) {
            return reexibirFormulario(e, model, response, form, null, "Cadastro de cliente");
        }
    }

    @GetMapping("/{id}")
    public String detalhar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                           @PathVariable String id, Model model) {
        Cliente cliente = service.buscar(usuario, id);
        model.addAttribute("titulo", "Cliente");
        model.addAttribute("cliente", cliente);
        return "clientes/show";
    }

    @GetMapping("/{id}/editar")
    public String formEditar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                             @PathVariable String id, Model model) {
        Cliente cliente = service.buscar(usuario, id);
        return formulario(model, ClienteForm.de(cliente), id, "Editar cadastro");
    }

    @PutMapping("/{id}")
    public String atualizar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                            @PathVariable String id,
                            @ModelAttribute("form") ClienteForm form,
                            Model model, RedirectAttributes redirect, HttpServletResponse response) {
        try {
            service.atualizar(usuario, id, form);
            redirect.addFlashAttribute("sucesso", "Cadastro atualizado com sucesso.");
            return "redirect:/clientes/" + id;
        } catch (ErroDeNegocio e) {
            return reexibirFormulario(e, model, response, form, id, "Editar cadastro");
        }
    }

    @DeleteMapping("/{id}")
    public String excluir(@AuthenticationPrincipal UsuarioAutenticado usuario,
                          @PathVariable String id,
                          Authentication authentication,
                          HttpServletRequest request, HttpServletResponse response,
                          RedirectAttributes redirect) {
        try {
            service.excluir(usuario, id);
        } catch (ErroDeNegocio e) {
            if (e.getStatus() != HttpStatus.CONFLICT) {
                throw e;
            }
            redirect.addFlashAttribute("erros", e.getMensagens());
            return "redirect:/clientes/" + id;
        }
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return "redirect:/login";
    }

    private String formulario(Model model, ClienteForm form, String clienteId, String titulo) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("form", form);
        model.addAttribute("clienteId", clienteId);
        model.addAttribute("editar", clienteId != null);
        model.addAttribute("max", Cliente.MAX_RENDIMENTOS);
        return "clientes/form";
    }

    private String reexibirFormulario(ErroDeNegocio e, Model model, HttpServletResponse response,
                                      ClienteForm form, String clienteId, String titulo) {
        if (e.getStatus() != HttpStatus.BAD_REQUEST && e.getStatus() != HttpStatus.CONFLICT) {
            throw e;
        }
        response.setStatus(e.getStatus().value());
        model.addAttribute("erros", e.getMensagens());
        return formulario(model, form, clienteId, titulo);
    }
}
