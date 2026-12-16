package es.vereda.allpoket.models;

import java.util.List;

/** Un ataque de una carta (los nombres de los campos coinciden con el JSON de TCGdex). */
public class Attack {
    private List<String> cost;   // energías necesarias, p. ej. ["Planta", "Incolora"]
    private String name;
    private String damage;       // puede ser "40", "50+", "30x"...
    private String effect;

    public List<String> getCost() { return cost == null ? List.of() : cost; }
    public String getName() { return name; }
    public String getDamage() { return damage; }
    public String getEffect() { return effect; }
}
