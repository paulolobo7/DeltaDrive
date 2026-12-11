package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CarroRequest(
        @NotNull @Positive Long equipeId,
        @NotBlank String codigoChassi,
        @NotNull @Positive Short temporada) {
}
