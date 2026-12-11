package br.com.deltadrive.dto.response;

import java.time.LocalDate;

public record PilotoResponse(
        Long id,
        String nome,
        String sigla,
        Short numero,
        String nacionalidade,
        LocalDate dataNascimento) implements CadastroResponse {
}
