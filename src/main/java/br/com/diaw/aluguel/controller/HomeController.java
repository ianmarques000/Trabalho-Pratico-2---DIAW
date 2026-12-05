package br.com.diaw.aluguel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("titulo", "Início");
        return "home";
    }

    @GetMapping("/acesso-negado")
    public String acessoNegado(Model model, jakarta.servlet.http.HttpServletResponse response) {
        response.setStatus(403);
        model.addAttribute("titulo", "Acesso negado");
        model.addAttribute("mensagens", java.util.List.of("Seu perfil não tem permissão para esta operação."));
        return "erro";
    }
}
