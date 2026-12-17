package es.vereda.allpoket.models;

import java.util.List;

/**
 * Un ataque de una carta de Pokémon: su coste en energías, su nombre, su daño
 * y su efecto.
 * <p>
 * Los nombres de los atributos coinciden con los del JSON de la API de TCGdex,
 * así que Gson los rellena automáticamente por reflexión.
 *
 * @author Sergi
 * @version 1.0
 * @see Card#getAttacks()
 */
public class Attack {

    /** Energías necesarias para usar el ataque, por ejemplo {@code ["Planta", "Incolora"]}. */
    private List<String> cost;   // energías necesarias, p. ej. ["Planta", "Incolora"]

    /** Nombre del ataque. */
    private String name;

    /** Daño como texto, porque puede llevar símbolos: {@code "40"}, {@code "50+"}, {@code "30x"}... */
    private String damage;       // puede ser "40", "50+", "30x"...

    /** Texto del efecto adicional del ataque, si lo tiene. */
    private String effect;

    /**
     * Devuelve el coste en energías del ataque.
     *
     * @return la lista de energías; vacía (nunca {@code null}) si el ataque no cuesta nada
     */
    public List<String> getCost() { return cost == null ? List.of() : cost; }

    /**
     * Devuelve el nombre del ataque.
     *
     * @return el nombre del ataque
     */
    public String getName() { return name; }

    /**
     * Devuelve el daño del ataque.
     *
     * @return el daño como texto, por ejemplo {@code "50+"}, o {@code null} si no hace daño
     */
    public String getDamage() { return damage; }

    /**
     * Devuelve el efecto adicional del ataque.
     *
     * @return el efecto, o {@code null} si no tiene
     */
    public String getEffect() { return effect; }
}
