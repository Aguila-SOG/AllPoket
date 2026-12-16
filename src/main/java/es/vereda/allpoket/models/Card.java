package es.vereda.allpoket.models;

import java.util.List;

/**
 * Una carta de Pokémon TCG Pocket. Los nombres de los campos son los del JSON de TCGdex,
 * así que Gson los rellena automáticamente. La lista de un set solo trae id, nombre e imagen;
 * el resto se rellena cuando pedimos la carta en sí.
 */
public class Card {
    private String id;        // p. ej. "A1-001"
    private String name;
    private String image;     // URL base, sin extensión
    private Integer hp;
    private Integer retreat;
    private String rarity;
    private String stage;
    private String illustrator;
    private String effect;    // cartas de entrenador
    private String category;  // "Pokémon", "Entrenador"... (solo viene en la carta completa)
    private List<Integer> dexId;  // número(s) de la Pokédex nacional
    private List<String> types;
    private List<Attack> attacks;
    private List<Ability> abilities;
    private String evolveFrom;    // p. ej. "Vibrava"
    private String trainerType;   // p. ej. "Objeto", "Partidario"
    private CardSet set;          // expansión, p. ej. A1 "Genes Formidables"

    public String getId() { return id; }
    public String getName() { return name == null ? "" : name; }
    public Integer getHp() { return hp; }
    public Integer getRetreat() { return retreat; }
    public String getRarity() { return rarity; }
    public String getStage() { return stage; }
    public String getIllustrator() { return illustrator; }
    public String getEffect() { return effect; }
    public List<String> getTypes() { return types == null ? List.of() : types; }
    public List<Attack> getAttacks() { return attacks == null ? List.of() : attacks; }
    public List<Ability> getAbilities() { return abilities == null ? List.of() : abilities; }
    public String getEvolveFrom() { return evolveFrom; }
    public String getTrainerType() { return trainerType; }
    public CardSet getSet() { return set; }
    public String getCategory() { return category; }
    public List<Integer> getDexId() { return dexId == null ? List.of() : dexId; }

    /** true si tenemos la carta completa (con rareza, tipos...) y no solo la versión resumida de la lista. */
    public boolean isComplete() { return category != null; }

    /** JavaFX no puede leer webp, así que pedimos la versión png. */
    public String imageUrl() {
        return image == null ? null : image + "/high.png";
    }

    /** Versión pequeña de la imagen, para las rejillas. */
    public String thumbnailUrl() {
        return image == null ? null : image + "/low.png";
    }

    /** Lo que muestran las listas. */
    @Override
    public String toString() {
        return id + "  " + getName();
    }
}
