package br.com.deltadrive.dto.response;

public record ResumoStint(long stintId, long voltasValidas, Double tempoMedioMs,
                          Double desvioPadraoMs, Integer melhorVoltaMs) {}
