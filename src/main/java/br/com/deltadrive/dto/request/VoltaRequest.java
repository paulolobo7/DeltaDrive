package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record VoltaRequest(@NotNull @Positive Short numeroVolta,
                           @NotNull @Positive Integer setor1Ms,
                           @NotNull @Positive Integer setor2Ms,
                           @NotNull @Positive Integer setor3Ms,
                           @Positive @Digits(integer = 4, fraction = 1) BigDecimal velMaxKmh,
                           boolean pitOut, Boolean valida) {
    @AssertTrue(message = "A soma dos setores excede o limite da view em milissegundos")
    public boolean isTempoRepresentavel() {
        return setor1Ms == null || setor2Ms == null || setor3Ms == null
                || (long) setor1Ms + setor2Ms + setor3Ms <= Integer.MAX_VALUE;
    }
}
