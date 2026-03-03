package br.com.fiap.energy_safe.exception;
/**
 * Excecao de dominio para cenarios em que um recurso nao e encontrado.
 * Utilizada para mapear retornos HTTP 404 por meio do handler global.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException() {
        super("Recurso não encontrado");
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public ResourceNotFoundException(Throwable cause) {
        super(cause);
    }
}

