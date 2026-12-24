package br.edu.ifba.inf008.lab.domain;

/** A unidade já está ocupada no período pedido. */
public class ConflictException extends DomainException {
    public ConflictException(String message) {
        super(message);
    }
}
