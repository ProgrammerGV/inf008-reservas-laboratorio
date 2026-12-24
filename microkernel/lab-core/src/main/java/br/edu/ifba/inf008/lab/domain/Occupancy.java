package br.edu.ifba.inf008.lab.domain;

/** Contrato de tudo que pode ocupar uma unidade do laboratório. */
public interface Occupancy {
    boolean blocks(TimeInterval requestedPeriod);
}
