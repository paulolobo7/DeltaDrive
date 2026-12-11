package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PitStopRequest(@NotNull @Positive Long stintAtualId, @NotNull @Positive Short numeroVolta,
                             @NotNull @Positive Long novoCompostoId, @Positive int duracaoParadoMs,
                             @Positive int duracaoPitlaneMs) {
    @AssertTrue(message = "O tempo no pit lane deve incluir o tempo parado")
    public boolean isDuracaoValida() {
        return duracaoPitlaneMs >= duracaoParadoMs;
    }
}
