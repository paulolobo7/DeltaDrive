package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.nio.charset.StandardCharsets;

public record Credenciais(@NotBlank @Email String email, @NotBlank String senha) {
    @AssertTrue(message = "A senha deve ter até 72 bytes para BCrypt")
    public boolean isTamanhoValido() {
        return senha == null || senha.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
