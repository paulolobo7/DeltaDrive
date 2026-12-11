package br.com.deltadrive.dto.response;

public record MelhorVolta(String piloto, int numeroVolta, int tempoVoltaMs,
                          int setor1Ms, int setor2Ms, int setor3Ms) {}
