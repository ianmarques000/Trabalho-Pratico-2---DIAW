package br.com.diaw.aluguel.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import jakarta.servlet.http.HttpServletResponse;
import br.com.diaw.aluguel.exception.ErroDeNegocio;
import br.com.diaw.aluguel.security.UsuarioAutenticado;

@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute("usuario")
    public UsuarioAutenticado usuario(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return usuario;
    }

    @ExceptionHandler(ErroDeNegocio.class)
    public String tratarErroDeNegocio(ErroDeNegocio e,
                                      @AuthenticationPrincipal UsuarioAutenticado usuario,
                                      Model model,
                                      HttpServletResponse response) {
        if (e.getStatus() == HttpStatus.UNAUTHORIZED) {
            return "redirect:/login";
        }
        response.setStatus(e.getStatus().value());
        model.addAttribute("usuario", usuario);
        model.addAttribute("titulo", "Não foi possível concluir");
        model.addAttribute("mensagens", e.getMensagens());
        return "erro";
    }
}
