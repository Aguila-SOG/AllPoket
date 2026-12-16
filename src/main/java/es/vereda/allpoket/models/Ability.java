package es.vereda.allpoket.models;

/** Una habilidad de una carta (los nombres de los campos coinciden con el JSON de TCGdex). */
public class Ability {
    private String type;     // p. ej. "Habilidad"
    private String name;
    private String effect;

    public String getType() { return type; }
    public String getName() { return name; }
    public String getEffect() { return effect; }
}
