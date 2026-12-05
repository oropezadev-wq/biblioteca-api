package com.universidad.biblioteca.exception;

/** Refresh token vencido, alterado o de otro tipo (responde 401). */
public class TokenInvalidoException extends RuntimeException {
    public TokenInvalidoException(String message) { super(message); }
}
