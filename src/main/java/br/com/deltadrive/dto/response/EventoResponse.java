package br.com.deltadrive.dto.response;

import java.time.LocalDate;

public record EventoResponse(
        Long id,
        Long circuitoId,
        String nome,
        Short temporada,
        LocalDate dataCorrida) implements CadastroResponse {
}
