package br.com.diaw.aluguel.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
import br.com.diaw.aluguel.dto.AutomovelForm;
import br.com.diaw.aluguel.dto.AutomovelView;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.security.UsuarioAutenticado;
import br.com.diaw.aluguel.service.AutomovelService;

@Controller
@RequestMapping("/automoveis")
public class AutomovelController {

    private final AutomovelService service;

    public AutomovelController(AutomovelService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("titulo", "Automóveis");
        model.addAttribute("automoveis", service.listar(usuario));
        return "automoveis/index";
    }

    @GetMapping("/novo")
    public String formNovo(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        return formulario(usuario, model, new AutomovelForm(), null, "Novo automóvel");
    }

    @PostMapping
    public String criar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                        @ModelAttribute("form") AutomovelForm form, Model model,
                        RedirectAttributes redirect, HttpServletResponse response) {
        try {
            service.cadastrar(usuario, form);
            redirect.addFlashAttribute("sucesso", "Automóvel cadastrado.");
            return "redirect:/automoveis";
        } catch (ErroDeNegocio e) {
            return reexibir(e, usuario, model, response, form, null, "Novo automóvel");
        }
    }

    @GetMapping("/{id}")
    public String detalhar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                           @PathVariable String id, Model model) {
        AutomovelView v = service.buscar(usuario, id);
        model.addAttribute("titulo", "Automóvel");
        model.addAttribute("v", v);
        return "automoveis/show";
    }

    @GetMapping("/{id}/editar")
    public String formEditar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                             @PathVariable String id, Model model) {
        AutomovelView v = service.buscar(usuario, id);
        if (!v.isPodeEditar()) {
            throw new ErroDeNegocio(HttpStatus.FORBIDDEN, "Você só pode alterar os seus próprios automóveis.");
        }
        return formulario(usuario, model, AutomovelForm.de(v.getAutomovel()), id, "Editar automóvel");
    }

    @PutMapping("/{id}")
    public String atualizar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                            @PathVariable String id,
                            @ModelAttribute("form") AutomovelForm form,
                            Model model, RedirectAttributes redirect, HttpServletResponse response) {
        try {
            service.atualizar(usuario, id, form);
            redirect.addFlashAttribute("sucesso", "Automóvel atualizado.");
            return "redirect:/automoveis/" + id;
        } catch (ErroDeNegocio e) {
            return reexibir(e, usuario, model, response, form, id, "Editar automóvel");
        }
    }

    @DeleteMapping("/{id}")
    public String excluir(@AuthenticationPrincipal UsuarioAutenticado usuario,
                          @PathVariable String id, RedirectAttributes redirect) {
        try {
            service.excluir(usuario, id);
            redirect.addFlashAttribute("sucesso", "Automóvel excluído.");
        } catch (ErroDeNegocio e) {
            if (e.getStatus() != HttpStatus.CONFLICT) {
                throw e;
            }
            redirect.addFlashAttribute("erros", e.getMensagens());
        }
        return "redirect:/automoveis";
    }

    private String formulario(UsuarioAutenticado usuario, Model model, AutomovelForm form,
                              String automovelId, String titulo) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("form", form);
        model.addAttribute("automovelId", automovelId);
        model.addAttribute("editar", automovelId != null);
        model.addAttribute("proprietarios", service.proprietariosPossiveis(usuario));
        return "automoveis/form";
    }

    private String reexibir(ErroDeNegocio e, UsuarioAutenticado usuario, Model model,
                            HttpServletResponse response, AutomovelForm form,
                            String automovelId, String titulo) {
        if (e.getStatus() != HttpStatus.BAD_REQUEST && e.getStatus() != HttpStatus.CONFLICT) {
            throw e;
        }
        response.setStatus(e.getStatus().value());
        model.addAttribute("erros", e.getMensagens());
        return formulario(usuario, model, form, automovelId, titulo);
    }
}
