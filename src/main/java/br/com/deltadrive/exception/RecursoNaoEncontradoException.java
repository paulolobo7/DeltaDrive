package br.com.deltadrive.exception;

public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " de ID " + id + " não encontrado");
    }
}
