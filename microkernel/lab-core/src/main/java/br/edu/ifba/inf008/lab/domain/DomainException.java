package br.edu.ifba.inf008.lab.domain;

/** Erro causado por uma regra do laboratório. A mensagem é mostrada ao usuário. */
public abstract class DomainException extends RuntimeException {
    protected DomainException(String message) {
        super(message);
    }
}
