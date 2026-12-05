package br.com.diaw.aluguel.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import br.com.diaw.aluguel.security.UsuarioAutenticado;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String formLogin(@AuthenticationPrincipal UsuarioAutenticado usuario,
                            @RequestParam(required = false) String erro,
                            @RequestParam(required = false) String saiu,
                            Model model) {
        if (usuario != null) {
            return "redirect:/";
        }
        model.addAttribute("titulo", "Entrar");
        if (erro != null) {
            model.addAttribute("erros", java.util.List.of("E-mail ou senha inválidos."));
        }
        if (saiu != null) {
            model.addAttribute("sucesso", "Você saiu do sistema.");
        }
        return "auth/login";
    }
}
