package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SessaoRequest(
        @NotNull @Positive Long eventoId,
        @NotBlank @Pattern(regexp = "TL[123]|QUALI|SPRINT|CORRIDA") String tipo,
        @NotNull OffsetDateTime inicio,
        @Digits(integer = 3, fraction = 1) BigDecimal temperaturaArC,
        @Digits(integer = 3, fraction = 1) BigDecimal temperaturaPistaC,
        boolean chuva) {
}
