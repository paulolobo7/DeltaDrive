package br.com.deltadrive.controller;

import br.com.deltadrive.dto.request.Credenciais;
import br.com.deltadrive.dto.response.UsuarioResponse;
import br.com.deltadrive.security.JwtService;
import br.com.deltadrive.service.UsuarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthController {
    private final UsuarioService usuarios;

    @PostMapping("/auth/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody Credenciais dados) {
        return usuarios.registrar(dados);
    }

    @PostMapping("/auth/login")
    public JwtService.Token login(@Valid @RequestBody Credenciais dados) {
        return usuarios.login(dados);
    }

    public record AlteracaoPerfil(@NotNull @Pattern(regexp = "ADMIN|ANALISTA|ENGENHEIRO") String perfil) {}

    @PatchMapping("/usuarios/{id}/perfil")
    @SecurityRequirement(name = "bearer")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse alterarPerfil(@PathVariable Long id, @Valid @RequestBody AlteracaoPerfil dados) {
        return usuarios.alterarPerfil(id, dados.perfil());
    }
}
