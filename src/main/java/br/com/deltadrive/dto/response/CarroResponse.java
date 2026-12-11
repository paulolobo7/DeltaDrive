package br.com.deltadrive.dto.response;

public record CarroResponse(
        Long id,
        Long equipeId,
        String codigoChassi,
        Short temporada) implements CadastroResponse {
}
