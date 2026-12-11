package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.NotBlank;

public record EquipeRequest(
        @NotBlank String nome,
        @NotBlank String paisSede,
        @NotBlank String cidadeSede) {
}
