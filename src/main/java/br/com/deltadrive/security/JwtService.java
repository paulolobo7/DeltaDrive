package br.com.deltadrive.security;

import br.com.deltadrive.entity.Usuario;
import io.jsonwebtoken.Jwts;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey chave;
    private final long minutos;

    public JwtService(@Value("${jwt.secret}") String segredo, @Value("${jwt.expires-min}") long minutos) {
        if (segredo.isBlank() || segredo.length() < 32 || segredo.startsWith("troque-por-")) {
            throw new IllegalArgumentException("Configure JWT_SECRET com uma chave própria de 32 ou mais caracteres");
        }
        if (minutos <= 0) {
            throw new IllegalArgumentException("JWT_EXPIRES_MIN deve ser positivo");
        }
        this.chave = new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.minutos = minutos;
    }

    public record Token(String token, String tipo, Instant expiraEm) {}

    public Token emitir(Usuario usuario) {
        Instant fim = Instant.now().plus(minutos, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.SECONDS);
        String jwt = Jwts.builder().subject(usuario.getEmail()).claim("perfil", usuario.getPerfil())
                .expiration(Date.from(fim)).signWith(chave, Jwts.SIG.HS256).compact();
        return new Token(jwt, "Bearer", fim);
    }

    public String email(String token) {
        var dados = Jwts.parser().verifyWith(chave).build().parseSignedClaims(token).getPayload();
        if (dados.getExpiration() == null || dados.getSubject() == null) {
            throw new IllegalArgumentException("Token incompleto");
        }
        return dados.getSubject();
    }
}
