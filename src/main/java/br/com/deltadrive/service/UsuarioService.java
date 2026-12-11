package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.Credenciais;
import br.com.deltadrive.dto.response.UsuarioResponse;
import br.com.deltadrive.entity.Usuario;
import br.com.deltadrive.exception.RecursoNaoEncontradoException;
import br.com.deltadrive.repository.UsuarioRepository;
import br.com.deltadrive.security.JwtService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwt;

    @Transactional
    public UsuarioResponse registrar(Credenciais dados) {
        var usuario = new Usuario();
        usuario.setEmail(dados.email().toLowerCase(Locale.ROOT));
        usuario.setSenhaHash(encoder.encode(dados.senha()));
        usuario.setPerfil("ANALISTA");
        usuarios.saveAndFlush(usuario);
        return resposta(usuario);
    }

    public JwtService.Token login(Credenciais dados) {
        var usuario = usuarios.findByEmail(dados.email().toLowerCase(Locale.ROOT))
                .filter(u -> encoder.matches(dados.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos"));
        return jwt.emitir(usuario);
    }

    @Transactional
    public UsuarioResponse alterarPerfil(Long id, String perfil) {
        var usuario = usuarios.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
        usuario.setPerfil(perfil);
        return resposta(usuario);
    }

    private UsuarioResponse resposta(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getEmail(), usuario.getPerfil());
    }
}
