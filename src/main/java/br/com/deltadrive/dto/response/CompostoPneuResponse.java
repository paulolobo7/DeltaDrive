package br.com.deltadrive.dto.response;

public record CompostoPneuResponse(
        Long id,
        String codigo,
        String categoria) implements CadastroResponse {
}
