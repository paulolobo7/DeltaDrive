package br.com.deltadrive.dto.response;

public record Delta(MelhorVolta a, MelhorVolta b, int deltaSetor1Ms, int deltaSetor2Ms,
                    int deltaSetor3Ms, int deltaTotalMs) {}
