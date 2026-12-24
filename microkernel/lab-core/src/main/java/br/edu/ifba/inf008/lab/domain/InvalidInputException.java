package br.edu.ifba.inf008.lab.domain;

/** O usuário informou um dado inválido ou pediu uma operação não permitida. */
public class InvalidInputException extends DomainException {
    public InvalidInputException(String message) {
        super(message);
    }
}
