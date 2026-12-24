package br.edu.ifba.inf008.lab.domain;

/** O que há em comum entre os cadastros: um id e um nome para mostrar na tela. */
public abstract class CatalogItem {
    private final long id;
    private final String name;

    protected CatalogItem(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    /** Texto exibido nas listas da tela. */
    @Override
    public String toString() {
        return name;
    }
}
