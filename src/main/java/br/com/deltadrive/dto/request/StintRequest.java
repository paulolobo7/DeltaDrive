package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record StintRequest(@NotNull @Positive Long sessaoId, @NotNull @Positive Long pilotoId,
                           @NotNull @Positive Long carroId, @NotNull @Positive Long compostoId,
                           @NotNull @Positive Short numeroStint, @PositiveOrZero short idadePneuSaida) {}
