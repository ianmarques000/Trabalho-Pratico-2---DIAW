package br.com.diaw.aluguel.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
import br.com.diaw.aluguel.dto.AgenteForm;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.model.Agente;
import br.com.diaw.aluguel.security.UsuarioAutenticado;
import br.com.diaw.aluguel.service.AgenteService;

@Controller
@RequestMapping("/agentes")
public class AgenteController {

    private final AgenteService service;

    public AgenteController(AgenteService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("titulo", "Agentes");
        model.addAttribute("agentes", service.listar(usuario));
        return "agentes/index";
    }

    @GetMapping("/novo")
    public String formNovo(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        if (usuario != null) {
            return "redirect:/";
        }
        return formulario(model, new AgenteForm(), null, "Cadastro de agente");
    }

    @PostMapping
    public String criar(@ModelAttribute("form") AgenteForm form, Model model,
                        RedirectAttributes redirect, HttpServletResponse response) {
        try {
            service.cadastrar(form);
            redirect.addFlashAttribute("sucesso", "Cadastro realizado! Faça login para continuar.");
            return "redirect:/login";
        } catch (ErroDeNegocio e) {
            return reexibir(e, model, response, form, null, "Cadastro de agente");
        }
    }

    @GetMapping("/{id}")
    public String detalhar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                           @PathVariable String id, Model model) {
        Agente agente = service.buscar(usuario, id);
        model.addAttribute("titulo", "Agente");
        model.addAttribute("agente", agente);
        return "agentes/show";
    }

    @GetMapping("/{id}/editar")
    public String formEditar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                             @PathVariable String id, Model model) {
        Agente agente = service.buscar(usuario, id);
        if (!id.equals(usuario.getId())) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Você só pode alterar os seus próprios dados.");
        }
        return formulario(model, AgenteForm.de(agente), id, "Editar cadastro");
    }

    @PutMapping("/{id}")
    public String atualizar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                            @PathVariable String id,
                            @ModelAttribute("form") AgenteForm form,
                            Model model, RedirectAttributes redirect, HttpServletResponse response) {
        try {
            service.atualizar(usuario, id, form);
            redirect.addFlashAttribute("sucesso", "Cadastro atualizado com sucesso.");
            return "redirect:/agentes/" + id;
        } catch (ErroDeNegocio e) {
            return reexibir(e, model, response, form, id, "Editar cadastro");
        }
    }

    @DeleteMapping("/{id}")
    public String excluir(@AuthenticationPrincipal UsuarioAutenticado usuario,
                          @PathVariable String id, Authentication authentication,
                          HttpServletRequest request, HttpServletResponse response,
                          RedirectAttributes redirect) {
        try {
            service.excluir(usuario, id);
        } catch (ErroDeNegocio e) {
            if (e.getStatus() != HttpStatus.CONFLICT) {
                throw e;
            }
            redirect.addFlashAttribute("erros", e.getMensagens());
            return "redirect:/agentes/" + id;
        }
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return "redirect:/login";
    }

    private String formulario(Model model, AgenteForm form, String agenteId, String titulo) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("form", form);
        model.addAttribute("agenteId", agenteId);
        model.addAttribute("editar", agenteId != null);
        return "agentes/form";
    }

    private String reexibir(ErroDeNegocio e, Model model, HttpServletResponse response,
                            AgenteForm form, String agenteId, String titulo) {
        if (e.getStatus() != HttpStatus.BAD_REQUEST && e.getStatus() != HttpStatus.CONFLICT) {
            throw e;
        }
        response.setStatus(e.getStatus().value());
        model.addAttribute("erros", e.getMensagens());
        return formulario(model, form, agenteId, titulo);
    }
}
