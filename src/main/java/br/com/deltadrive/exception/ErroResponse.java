package br.com.deltadrive.exception;

import java.time.Instant;
import java.util.List;

public record ErroResponse(int status, String erro, String mensagem, String caminho,
                           Instant timestamp, List<Campo> campos) {
    public record Campo(String campo, String mensagem) {}

    public ErroResponse(int status, String erro, String mensagem, String caminho) {
        this(status, erro, mensagem, caminho, Instant.now(), List.of());
    }
}
