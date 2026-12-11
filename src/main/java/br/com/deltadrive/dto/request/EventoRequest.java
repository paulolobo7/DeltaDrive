package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record EventoRequest(
        @NotNull @Positive Long circuitoId,
        @NotBlank String nome,
        @NotNull @Positive Short temporada,
        @NotNull LocalDate dataCorrida) {
}
