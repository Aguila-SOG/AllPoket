package es.vereda.allpoket.models;

import java.util.List;

/**
 * Una carta de Pokémon TCG Pocket: un Pokémon o una carta de entrenador.
 * <p>
 * Es una clase del modelo: solo guarda datos y no sabe nada de la interfaz ni
 * de cómo se descarga. Los nombres de los atributos son los del JSON de la API
 * de TCGdex, así que Gson los rellena automáticamente por reflexión.
 * <p>
 * Una carta puede estar <b>resumida</b> o <b>completa</b>:
 * <ul>
 *   <li>La lista de cartas de una expansión solo trae el id, el nombre y la imagen.</li>
 *   <li>Al pedir la carta en sí ({@code /cards/A1-001}) llega completa: rareza,
 *       tipos, ataques, Pokédex... Se comprueba con {@link #isComplete()}.</li>
 * </ul>
 * Los getters de listas nunca devuelven {@code null}: si el dato falta,
 * devuelven una lista vacía.
 *
 * @author Sergi
 * @version 1.0
 * @see es.vereda.allpoket.repositories.CardRepository
 */
public class Card {

    /** Identificador único de la carta: expansión + número, por ejemplo {@code "A1-001"}. */
    private String id;        // p. ej. "A1-001"

    /** Nombre de la carta, por ejemplo {@code "Bulbasaur"}. */
    private String name;

    /** URL base de la imagen, sin calidad ni extensión. Ver {@link #imageUrl()}. */
    private String image;     // URL base, sin extensión

    /** Puntos de salud (PS). {@code null} en las cartas de entrenador. */
    private Integer hp;

    /** Número de energías que cuesta retirarse. {@code null} en las cartas de entrenador. */
    private Integer retreat;

    /** Rareza tal y como la devuelve TCGdex, por ejemplo {@code "Dos Diamantes"} o {@code "Corona"}. */
    private String rarity;

    /** Fase de evolución, por ejemplo {@code "Básico"} o {@code "Fase 2"}. */
    private String stage;

    /** Nombre del ilustrador de la carta. */
    private String illustrator;

    /** Texto del efecto. Solo lo tienen las cartas de entrenador. */
    private String effect;    // cartas de entrenador

    /** Categoría: {@code "Pokémon"} o {@code "Entrenador"}. Solo viene en la carta completa. */
    private String category;  // "Pokémon", "Entrenador"... (solo viene en la carta completa)

    /** Número o números de la Pokédex nacional. */
    private List<Integer> dexId;  // número(s) de la Pokédex nacional

    /** Tipos de energía del Pokémon, por ejemplo {@code ["Planta"]}. */
    private List<String> types;

    /** Ataques del Pokémon. */
    private List<Attack> attacks;

    /** Habilidades del Pokémon. */
    private List<Ability> abilities;

    /** Nombre del Pokémon del que evoluciona, por ejemplo {@code "Vibrava"}. */
    private String evolveFrom;    // p. ej. "Vibrava"

    /** Tipo de carta de entrenador, por ejemplo {@code "Objeto"} o {@code "Partidario"}. */
    private String trainerType;   // p. ej. "Objeto", "Partidario"

    /** Expansión a la que pertenece, por ejemplo A1 "Genes Formidables". */
    private CardSet set;          // expansión, p. ej. A1 "Genes Formidables"

    /**
     * Devuelve el identificador de la carta.
     *
     * @return el identificador, por ejemplo {@code "A1-001"}
     */
    public String getId() { return id; }

    /**
     * Devuelve el nombre de la carta.
     *
     * @return el nombre, o una cadena vacía si no se conoce (nunca {@code null})
     */
    public String getName() { return name == null ? "" : name; }

    /**
     * Devuelve los puntos de salud.
     *
     * @return los PS, o {@code null} si la carta no es un Pokémon
     */
    public Integer getHp() { return hp; }

    /**
     * Devuelve el coste de retirada.
     *
     * @return número de energías incoloras para retirarse, o {@code null} si no aplica
     */
    public Integer getRetreat() { return retreat; }

    /**
     * Devuelve la rareza.
     *
     * @return la rareza, por ejemplo {@code "Una Estrella"}, o {@code null} si la carta está resumida
     */
    public String getRarity() { return rarity; }

    /**
     * Devuelve la fase de evolución.
     *
     * @return la fase, por ejemplo {@code "Fase 1"}, o {@code null} si no aplica
     */
    public String getStage() { return stage; }

    /**
     * Devuelve el ilustrador.
     *
     * @return el nombre del ilustrador, o {@code null} si no se conoce
     */
    public String getIllustrator() { return illustrator; }

    /**
     * Devuelve el efecto de una carta de entrenador.
     *
     * @return el texto del efecto, o {@code null} si la carta es un Pokémon
     */
    public String getEffect() { return effect; }

    /**
     * Devuelve los tipos de energía del Pokémon.
     *
     * @return los tipos; vacía si es una carta de entrenador o está resumida
     */
    public List<String> getTypes() { return types == null ? List.of() : types; }

    /**
     * Devuelve los ataques.
     *
     * @return los ataques; vacía si no tiene
     */
    public List<Attack> getAttacks() { return attacks == null ? List.of() : attacks; }

    /**
     * Devuelve las habilidades.
     *
     * @return las habilidades; vacía si no tiene
     */
    public List<Ability> getAbilities() { return abilities == null ? List.of() : abilities; }

    /**
     * Devuelve el Pokémon del que evoluciona.
     *
     * @return el nombre del Pokémon anterior, o {@code null} si es básico
     */
    public String getEvolveFrom() { return evolveFrom; }

    /**
     * Devuelve el tipo de carta de entrenador.
     *
     * @return por ejemplo {@code "Objeto"}, o {@code null} si es un Pokémon
     */
    public String getTrainerType() { return trainerType; }

    /**
     * Devuelve la expansión.
     *
     * @return la expansión, o {@code null} si la carta está resumida
     */
    public CardSet getSet() { return set; }

    /**
     * Devuelve la categoría.
     *
     * @return {@code "Pokémon"}, {@code "Entrenador"}..., o {@code null} si la carta está resumida
     */
    public String getCategory() { return category; }

    /**
     * Devuelve los números de la Pokédex nacional.
     *
     * @return los números; vacía si es una carta de entrenador o está resumida
     */
    public List<Integer> getDexId() { return dexId == null ? List.of() : dexId; }

    /**
     * Indica si la carta está completa (con rareza, tipos, ataques...) o solo
     * es la versión resumida que viene en la lista de una expansión.
     *
     * @return {@code true} si la carta está completa
     */
    public boolean isComplete() { return category != null; }

    /**
     * URL de la imagen en alta calidad.
     * <p>
     * Se pide en PNG porque JavaFX no puede leer imágenes WebP.
     *
     * @return la URL de la imagen grande, o {@code null} si la carta no tiene imagen
     */
    public String imageUrl() {
        return image == null ? null : image + "/high.png";
    }

    /**
     * URL de la imagen en baja calidad, para las rejillas de cartas.
     *
     * @return la URL de la miniatura, o {@code null} si la carta no tiene imagen
     */
    public String thumbnailUrl() {
        return image == null ? null : image + "/low.png";
    }

    /**
     * Texto que muestran las listas.
     *
     * @return el identificador y el nombre, por ejemplo {@code "A1-001  Bulbasaur"}
     */
    @Override
    public String toString() {
        return id + "  " + getName();
    }
}
