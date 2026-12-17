package es.vereda.allpoket.views;

import es.vereda.allpoket.models.Ability;
import es.vereda.allpoket.models.Attack;
import es.vereda.allpoket.models.Card;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ficha oscura con los datos de una carta, la que se ve a la derecha de la
 * pantalla Cartas.
 * <p>
 * De arriba abajo: nombre, PS y tipo; la rareza; la categoría y la fase;
 * habilidades y ataques en cajas con sus energías; el efecto (entrenadores);
 * y la retirada, la expansión y el ilustrador. Solo construye nodos a partir
 * de un {@link Card}: no tiene lógica. Es una clase de utilidades: no se crean
 * objetos de ella.
 *
 * @author Sergi
 * @version 1.0
 * @see es.vereda.allpoket.controllers.CardsController
 */
public final class CardDetailView {

    /** Carpeta de recursos con los iconos de energía y rareza. */
    private static final String ICONS = "/es/vereda/allpoket/Imgs/";
    /** Imágenes de energía ya cargadas (vacío = no hay imagen para ese tipo; así no se busca otra vez). */
    private static final Map<String, Optional<Image>> ENERGY = new ConcurrentHashMap<>();

    /** No se crean objetos: todos los métodos son estáticos. */
    private CardDetailView() {
    }

    /**
     * Construye la ficha de una carta. Las partes que la carta no tiene (por
     * ejemplo, PS o ataques en un entrenador) no se dibujan.
     *
     * @param card carta completa
     * @return el panel de la ficha
     */
    public static Node build(Card card) {
        VBox panel = new VBox(12);
        panel.getStyleClass().add("detail-panel");

        panel.getChildren().addAll(header(card), rarity(card.getRarity()), subtitle(card));

        for (Ability ability : card.getAbilities()) {
            panel.getChildren().add(abilityBox(ability));
        }
        for (Attack attack : card.getAttacks()) {
            panel.getChildren().add(attackBox(attack));
        }
        if (card.getEffect() != null) {                  // cartas de entrenador
            panel.getChildren().add(box(effect(card.getEffect())));
        }
        if (card.getRetreat() != null) {
            panel.getChildren().add(retreat(card.getRetreat()));
        }
        if (card.getSet() != null && card.getSet().getName() != null) {
            panel.getChildren().add(text("Expansión: " + card.getSet().getName()
                    + (card.getSet().getId() != null ? " (" + card.getSet().getId() + ")" : ""), "detail-muted"));
        }
        if (card.getIllustrator() != null) {
            panel.getChildren().add(text("Ilustrador: " + card.getIllustrator(), "detail-muted"));
        }
        return panel;
    }

    // ---- Partes de la ficha ----

    /**
     * Cabecera: nombre a la izquierda; "PS 180" y el icono del tipo a la derecha.
     *
     * @param card la carta
     * @return la fila de la cabecera
     */
    private static Node header(Card card) {
        Label name = text(card.getName(), "detail-name");
        HBox row = new HBox(6, name, spacer());
        row.setAlignment(Pos.CENTER_LEFT);
        if (card.getHp() != null) {
            Label ps = new Label("PS");
            ps.getStyleClass().add("detail-hp-label");
            Label hp = new Label(String.valueOf(card.getHp()));
            hp.getStyleClass().add("detail-hp");
            // los PS nunca se recortan: si el nombre es largo, es el nombre el que pasa a dos líneas
            ps.setMinWidth(Region.USE_PREF_SIZE);
            hp.setMinWidth(Region.USE_PREF_SIZE);
            row.getChildren().addAll(ps, hp);
        }
        for (String type : card.getTypes()) {
            row.getChildren().add(energy(type, 26));
        }
        return row;
    }

    /** Imagen de cada rareza (tal y como la devuelve TCGdex en español) dentro de Imgs/rarezas. */
    private static final Map<String, String> RARITY_IMAGES = Map.of(
            "Un Diamante", "rombo", "Dos Diamantes", "2rombos", "Tres Diamantes", "3rombos",
            "Cuatro Diamantes", "4rombos", "Una Estrella", "estrella", "Dos Estrellas", "2estrellas",
            "Tres Estrellas", "3estrellas", "One Shiny", "brillante", "Two Shiny", "2brillante", "Corona", "corona");

    /**
     * "Rareza" y su imagen, con el mismo estilo que la fila de "Retirada" (sin
     * la línea de arriba). Si no hay imagen para esa rareza, se escribe con texto.
     *
     * @param rarity rareza tal y como la devuelve TCGdex
     * @return la fila de la rareza
     */
    private static Node rarity(String rarity) {
        HBox row = new HBox(5, text("Rareza", "detail-muted"));
        row.setAlignment(Pos.CENTER_LEFT);
        String file = rarity == null ? null : RARITY_IMAGES.get(rarity);
        InputStream in = file == null ? null : CardDetailView.class.getResourceAsStream(ICONS + "rarezas/" + file + ".png");
        if (in == null) {
            // sin imagen (p. ej. las promo, que en TCGdex tienen la rareza "Ninguno")
            row.getChildren().add(text(rarity == null || rarity.equals("Ninguno") ? "Sin rareza" : rarity, "detail-muted"));
            return row;
        }
        try (in) {
            ImageView image = new ImageView(withoutBackground(new Image(in)));
            image.setFitHeight(20);                  // mismo alto que los iconos de la retirada
            image.setPreserveRatio(true);
            image.setSmooth(true);
            image.setAccessibleText(rarity);
            row.getChildren().add(image);
        } catch (IOException e) {
            row.getChildren().add(text(rarity, "detail-muted"));
        }
        return row;
    }

    /**
     * Las imágenes de rareza traen un fondo claro liso y mucho margen. Se quita el fondo (los píxeles
     * del mismo color que la esquina pasan a transparentes) y se recorta el margen sobrante.
     *
     * @param source imagen original
     * @return la imagen limpia, o la original si no se puede leer
     */
    private static Image withoutBackground(Image source) {
        int w = (int) source.getWidth(), h = (int) source.getHeight();
        PixelReader reader = source.getPixelReader();
        if (reader == null || w == 0 || h == 0) {
            return source;
        }
        int bg = reader.getArgb(0, 0);
        WritableImage clean = new WritableImage(w, h);
        PixelWriter writer = clean.getPixelWriter();
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = reader.getArgb(x, y);
                if (isNear(argb, bg)) {
                    writer.setArgb(x, y, 0);         // transparente
                } else {
                    writer.setArgb(x, y, argb);
                    minX = Math.min(minX, x); maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y); maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < 0) {
            return source;                           // imagen vacía: mejor dejarla como estaba
        }
        return new WritableImage(clean.getPixelReader(), minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    /**
     * Indica si dos colores son casi iguales, con un pequeño margen por la
     * compresión de la imagen.
     *
     * @param a color en formato ARGB
     * @param b color en formato ARGB
     * @return {@code true} si cada componente difiere como mucho 18
     */
    private static boolean isNear(int a, int b) {
        int tolerance = 18;
        return Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF)) <= tolerance
                && Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF)) <= tolerance
                && Math.abs((a & 0xFF) - (b & 0xFF)) <= tolerance;
    }

    /**
     * Subtítulo con la categoría y la fase, por ejemplo
     * "Pokémon · Fase 2 · Evoluciona de Vibrava" o "Entrenador · Objeto".
     *
     * @param card la carta
     * @return la etiqueta del subtítulo
     */
    private static Node subtitle(Card card) {
        List<String> parts = new ArrayList<>();
        if (card.getCategory() != null) parts.add(card.getCategory());
        if (card.getStage() != null) parts.add(card.getStage());
        if (card.getTrainerType() != null) parts.add(card.getTrainerType());
        if (card.getEvolveFrom() != null) parts.add("Evoluciona de " + card.getEvolveFrom());
        return text(String.join(" · ", parts), "detail-muted");
    }

    /**
     * Caja de una habilidad: etiqueta, nombre y efecto.
     *
     * @param ability la habilidad
     * @return la caja
     */
    private static Node abilityBox(Ability ability) {
        Label tag = new Label(ability.getType() == null ? "HABILIDAD" : ability.getType().toUpperCase());
        tag.getStyleClass().add("detail-tag");
        Label name = text(ability.getName(), "detail-title");
        HBox top = new HBox(8, tag, name);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox box = box(top);
        if (ability.getEffect() != null) {
            box.getChildren().add(effect(ability.getEffect()));
        }
        return box;
    }

    /**
     * Caja de un ataque: energías del coste + nombre a la izquierda, daño a la
     * derecha y el efecto debajo.
     *
     * @param attack el ataque
     * @return la caja
     */
    private static Node attackBox(Attack attack) {
        HBox top = new HBox(4);
        top.setAlignment(Pos.CENTER_LEFT);
        for (String cost : attack.getCost()) {
            top.getChildren().add(energy(cost, 22));
        }
        Label name = text(attack.getName(), "detail-title");
        HBox.setMargin(name, new Insets(0, 0, 0, 6));
        top.getChildren().addAll(name, spacer());
        if (attack.getDamage() != null && !attack.getDamage().isBlank()) {
            Label damage = new Label(attack.getDamage());
            damage.getStyleClass().add("detail-damage");
            damage.setMinWidth(Region.USE_PREF_SIZE);    // el daño nunca se corta
            top.getChildren().add(damage);
        }
        VBox box = box(top);
        if (attack.getEffect() != null) {
            box.getChildren().add(effect(attack.getEffect()));
        }
        return box;
    }

    /**
     * Línea separadora y "Retirada" con tantas energías incoloras como cueste.
     *
     * @param cost número de energías; 0 se muestra como "Gratis"
     * @return la fila de la retirada
     */
    private static Node retreat(int cost) {
        HBox row = new HBox(5, text("Retirada", "detail-muted"));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("detail-retreat");
        if (cost == 0) {
            row.getChildren().add(text("Gratis", "detail-muted"));
        }
        for (int i = 0; i < cost; i++) {
            row.getChildren().add(energy("Incolora", 20));
        }
        return row;
    }

    // ---- Piezas pequeñas ----

    /**
     * Caja con borde para una habilidad, un ataque o un efecto.
     *
     * @param first primer nodo de la caja
     * @return la caja
     */
    private static VBox box(Node first) {
        VBox box = new VBox(8, first);
        box.getStyleClass().add("detail-box");
        return box;
    }

    /**
     * Etiqueta de texto que se parte en varias líneas si no cabe.
     *
     * @param value      texto; {@code null} se muestra vacío
     * @param styleClass clase CSS de {@code main.css}
     * @return la etiqueta
     */
    private static Label text(String value, String styleClass) {
        Label label = new Label(value == null ? "" : value);
        label.setWrapText(true);
        label.getStyleClass().add(styleClass);
        return label;
    }

    /** Letras que usa TCGdex en los textos de efecto, p. ej. "Descarta 1 Energía {R}". */
    private static final Map<String, String> ENERGY_CODES = Map.of(
            "G", "Planta", "R", "Fuego", "W", "Agua", "L", "Rayo", "P", "Psíquico",
            "F", "Lucha", "D", "Oscura", "M", "Metálica", "C", "Incolora", "N", "Dragón");
    /** Expresión que encuentra los códigos de energía, por ejemplo {@code {R}}. */
    private static final Pattern ENERGY_CODE = Pattern.compile("\\{([A-Z])}");

    /**
     * Texto de un efecto, cambiando cada código de energía (como {@code {R}})
     * por el icono de esa energía dentro del propio texto.
     *
     * @param value texto del efecto
     * @return el texto con iconos
     */
    private static Node effect(String value) {
        TextFlow flow = new TextFlow();
        flow.getStyleClass().add("detail-effect");
        Matcher m = ENERGY_CODE.matcher(value);
        int last = 0;
        while (m.find()) {
            flow.getChildren().add(run(value.substring(last, m.start())));
            String type = ENERGY_CODES.get(m.group(1));
            flow.getChildren().add(type == null ? run(m.group()) : energy(type, 16));
            last = m.end();
        }
        flow.getChildren().add(run(value.substring(last)));
        return flow;
    }

    /**
     * Trozo de texto de un efecto.
     *
     * @param value texto
     * @return el nodo de texto
     */
    private static Text run(String value) {
        Text t = new Text(value);
        t.getStyleClass().add("detail-effect-text");
        return t;
    }

    /**
     * Hueco que crece para empujar lo siguiente a la derecha de una fila.
     *
     * @return el hueco
     */
    private static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    /**
     * Icono de una energía (Imgs/&lt;Tipo&gt;.png). Si no hay imagen para ese tipo,
     * se dibuja un círculo con la inicial para que el coste siga viéndose.
     *
     * @param type tipo de energía, por ejemplo {@code "Fuego"}
     * @param size ancho y alto del icono
     * @return el icono
     */
    private static Node energy(String type, double size) {
        Optional<Image> image = ENERGY.computeIfAbsent(type, CardDetailView::loadEnergy);
        if (image.isPresent()) {
            ImageView view = new ImageView(image.get());
            view.setFitWidth(size);
            view.setFitHeight(size);
            view.setSmooth(true);
            view.setAccessibleText(type);
            return view;
        }
        Label fallback = new Label(type.isEmpty() ? "?" : type.substring(0, 1));
        fallback.getStyleClass().add("detail-energy-fallback");
        fallback.setMinSize(size, size);
        fallback.setPrefSize(size, size);
        fallback.setMaxSize(size, size);
        fallback.setAlignment(Pos.CENTER);
        fallback.setAccessibleText(type);
        return fallback;
    }

    /**
     * Carga el icono de una energía de los recursos.
     *
     * @param type tipo de energía
     * @return la imagen, o vacío si no hay icono para ese tipo
     */
    private static Optional<Image> loadEnergy(String type) {
        try (InputStream in = CardDetailView.class.getResourceAsStream(ICONS + type + ".png")) {
            return in == null ? Optional.empty() : Optional.of(new Image(in, 64, 64, true, true));
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
