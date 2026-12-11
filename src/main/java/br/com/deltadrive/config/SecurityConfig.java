package br.com.deltadrive.config;

import br.com.deltadrive.exception.ErroResponse;
import br.com.deltadrive.repository.UsuarioRepository;
import br.com.deltadrive.security.JwtAuthFilter;
import br.com.deltadrive.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@SecurityScheme(name = "bearer", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class SecurityConfig {
    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwt, UsuarioRepository usuarios,
                                            ObjectMapper json) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new JwtAuthFilter(jwt, usuarios), UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(routes -> routes
                        .requestMatchers("/api/v1/auth/registro", "/api/v1/auth/login", "/actuator/health",
                                "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> escrever(json, res, new ErroResponse(
                                401, "NAO_AUTENTICADO", "Autenticação necessária", req.getRequestURI())))
                        .accessDeniedHandler((req, res, ex) -> escrever(json, res, new ErroResponse(
                                403, "ACESSO_NEGADO", "Perfil sem permissão", req.getRequestURI()))))
                .build();
    }

    private void escrever(ObjectMapper json, HttpServletResponse res, ErroResponse erro) throws IOException {
        res.setStatus(erro.status());
        res.setContentType("application/json");
        json.writeValue(res.getOutputStream(), erro);
    }
}
