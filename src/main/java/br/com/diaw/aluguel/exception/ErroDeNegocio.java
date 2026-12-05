package br.com.diaw.aluguel.exception;

import java.util.List;
import org.springframework.http.HttpStatus;

public class ErroDeNegocio extends RuntimeException {

    private final HttpStatus status;
    private final List<String> mensagens;

    public ErroDeNegocio(HttpStatus status, String mensagem) {
        this(status, List.of(mensagem));
    }

    public ErroDeNegocio(HttpStatus status, List<String> mensagens) {
        super(String.join(" | ", mensagens));
        this.status = status;
        this.mensagens = List.copyOf(mensagens);
    }

    public HttpStatus getStatus() { return status; }

    public List<String> getMensagens() { return mensagens; }
}
