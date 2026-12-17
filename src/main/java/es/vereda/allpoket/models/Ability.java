package es.vereda.allpoket.models;

/**
 * Una habilidad de una carta de Pokémon, por ejemplo una habilidad pasiva que
 * se activa durante la partida.
 * <p>
 * Los nombres de los atributos coinciden con los del JSON de la API de TCGdex,
 * así que Gson los rellena automáticamente por reflexión. Por eso la clase no
 * tiene constructor ni setters.
 *
 * @author Sergi
 * @version 1.0
 * @see Card#getAbilities()
 */
public class Ability {

    /** Tipo de habilidad tal y como lo devuelve TCGdex, por ejemplo {@code "Habilidad"}. */
    private String type;     // p. ej. "Habilidad"

    /** Nombre de la habilidad. */
    private String name;

    /** Texto del efecto. Puede contener códigos de energía como {@code {R}}. */
    private String effect;

    /**
     * Devuelve el tipo de habilidad.
     *
     * @return el tipo, por ejemplo {@code "Habilidad"}, o {@code null} si la API no lo indica
     */
    public String getType() { return type; }

    /**
     * Devuelve el nombre de la habilidad.
     *
     * @return el nombre de la habilidad
     */
    public String getName() { return name; }

    /**
     * Devuelve el texto del efecto.
     *
     * @return el efecto, o {@code null} si no tiene
     */
    public String getEffect() { return effect; }
}
