package br.com.deltadrive.dto.response;

public record CircuitoResponse(
        Long id,
        String nome,
        String pais,
        String cidade,
        Integer extensaoM,
        Short numeroCurvas) implements CadastroResponse {
}
