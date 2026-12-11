package br.com.deltadrive.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var campos = ex.getFieldErrors().stream()
                .map(e -> new ErroResponse.Campo(e.getField(), e.getDefaultMessage())).toList();
        return ResponseEntity.badRequest().body(new ErroResponse(400, "DADOS_INVALIDOS",
                "Verifique os campos informados", req.getRequestURI(), Instant.now(), campos));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            PropertyReferenceException.class})
    ResponseEntity<ErroResponse> invalido(HttpServletRequest req) {
        return erro(400, "DADOS_INVALIDOS", "Corpo ou parâmetros inválidos", req);
    }

    @ExceptionHandler({RecursoNaoEncontradoException.class, NoResourceFoundException.class})
    ResponseEntity<ErroResponse> ausente(Exception ex, HttpServletRequest req) {
        String mensagem = ex instanceof NoResourceFoundException ? "Rota inexistente" : ex.getMessage();
        return erro(404, "NAO_ENCONTRADO", mensagem, req);
    }

    @ExceptionHandler(RegraNegocioException.class)
    ResponseEntity<ErroResponse> regra(RegraNegocioException ex, HttpServletRequest req) {
        return erro(422, "REGRA_VIOLADA", ex.getMessage(), req);
    }

    @ExceptionHandler(ConflitoException.class)
    ResponseEntity<ErroResponse> conflitoDePista(ConflitoException ex, HttpServletRequest req) {
        return erro(409, "CONFLITO", ex.getMessage(), req);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErroResponse> conflito(HttpServletRequest req) {
        return erro(409, "CONFLITO", "Registro duplicado ou com dependentes", req);
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ErroResponse> login(HttpServletRequest req) {
        return erro(401, "NAO_AUTENTICADO", "E-mail ou senha inválidos", req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ErroResponse> proibido(HttpServletRequest req) {
        return erro(403, "ACESSO_NEGADO", "Perfil sem permissão", req);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErroResponse> inesperado(Exception ex, HttpServletRequest req) {
        if (ex instanceof ErrorResponse http) {
            return erro(http.getStatusCode().value(), "REQUISICAO_INVALIDA", "Requisição inválida", req);
        }
        log.error("Erro em {}", req.getRequestURI(), ex);
        return erro(500, "ERRO_INTERNO", "Erro interno", req);
    }

    private ResponseEntity<ErroResponse> erro(int status, String codigo, String mensagem, HttpServletRequest req) {
        return ResponseEntity.status(status).body(new ErroResponse(status, codigo, mensagem, req.getRequestURI()));
    }
}
