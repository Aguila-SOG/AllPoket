package es.vereda.allpoket.models;

/**
 * La expansión a la que pertenece una carta, por ejemplo A1 "Genes Formidables".
 * <p>
 * Corresponde al campo {@code "set"} del JSON de TCGdex; Gson rellena sus
 * atributos por reflexión.
 *
 * @author Sergi
 * @version 1.0
 * @see Card#getSet()
 */
public class CardSet {

    /** Código corto de la expansión, por ejemplo {@code "A1"}. */
    private String id;      // p. ej. "A1"

    /** Nombre de la expansión en español, por ejemplo {@code "Genes Formidables"}. */
    private String name;    // p. ej. "Genes Formidables"

    /**
     * Devuelve el código de la expansión.
     *
     * @return el código, por ejemplo {@code "A1"}
     */
    public String getId() { return id; }

    /**
     * Devuelve el nombre de la expansión.
     *
     * @return el nombre, por ejemplo {@code "Genes Formidables"}
     */
    public String getName() { return name; }
}
