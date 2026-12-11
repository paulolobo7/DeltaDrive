package br.com.deltadrive.dto.response;

public record EquipeResponse(
        Long id,
        String nome,
        String paisSede,
        String cidadeSede) implements CadastroResponse {
}
