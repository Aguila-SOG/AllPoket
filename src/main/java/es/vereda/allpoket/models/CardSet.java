package es.vereda.allpoket.models;

/** La expansión a la que pertenece una carta (campo "set" del JSON de TCGdex), p. ej. A1 "Genes Formidables". */
public class CardSet {
    private String id;      // p. ej. "A1"
    private String name;    // p. ej. "Genes Formidables"

    public String getId() { return id; }
    public String getName() { return name; }
}
