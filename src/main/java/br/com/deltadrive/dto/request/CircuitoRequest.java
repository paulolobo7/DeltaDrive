package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CircuitoRequest(
        @NotBlank String nome,
        @NotBlank String pais,
        @NotBlank String cidade,
        @NotNull @Positive Integer extensaoM,
        @NotNull @Positive Short numeroCurvas) {
}
