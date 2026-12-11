package br.com.deltadrive.dto.response;

public record Degradacao(long stintId, String composto, long voltasValidas,
                         Double degradacaoMsPorVolta, Double tempoMedioMs) {}
