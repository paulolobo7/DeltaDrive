package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record PilotoRequest(
        @NotBlank String nome,
        @NotBlank @Pattern(regexp = "[A-Z]{3}", message = "deve ter três letras maiúsculas") String sigla,
        @NotNull @Positive @Max(99) Short numero,
        @NotBlank String nacionalidade,
        @NotNull LocalDate dataNascimento) {
}
