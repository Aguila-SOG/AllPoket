package es.vereda.allpoket.views;

import es.vereda.allpoket.models.Card;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dibujos reutilizables de cartas para las rejillas y las portadas de los mazos.
 * <p>
 * Todas las cartas ocupan SIEMPRE el mismo hueco (ancho x alto de una carta),
 * tengan imagen, la estén descargando todavía o no tengan imagen: así las
 * rejillas quedan alineadas. Es una clase de utilidades: no se crean objetos de ella.
 *
 * @author Sergi
 * @version 1.0
 * @see ImageCache
 */
public final class CardGraphics {

    /** Proporción de una carta de Pokémon: 63 x 88 mm. */
    public static final double CARD_RATIO = 88.0 / 63.0;

    /** No se crean objetos: todos los métodos son estáticos. */
    private CardGraphics() {
    }

    /**
     * Alto de una carta que mide {@code width} de ancho.
     *
     * @param width ancho de la carta
     * @return el alto, redondeado, según {@link #CARD_RATIO}
     */
    public static double heightFor(double width) {
        return Math.round(width * CARD_RATIO);
    }

    /**
     * Una carta de {@code width} de ancho con su miniatura. Si la carta no
     * tiene imagen, dibuja un hueco del mismo tamaño con su nombre.
     *
     * @param card           carta que se dibuja
     * @param requestedWidth ancho al que se decodifica la imagen (más grande = más nítida)
     * @param width          ancho con el que se muestra la carta
     * @return el nodo de la carta, de tamaño fijo
     */
    public static Node card(Card card, double requestedWidth, double width) {
        double height = heightFor(width);
        StackPane box = fixedBox(width, height);
        if (card.thumbnailUrl() != null) {
            ImageView view = ImageCache.view(card.thumbnailUrl(), requestedWidth, width);
            view.setFitHeight(height);
            box.getChildren().add(view);
        } else {
            // Sin imagen: un hueco del mismo tamaño con el nombre de la carta
            box.getStyleClass().add("card-placeholder");
            Label name = new Label(card.getName());
            name.setWrapText(true);
            name.setAlignment(Pos.CENTER);
            name.getStyleClass().add("card-placeholder-text");
            name.setMaxWidth(width - 8);
            box.getChildren().add(name);
        }
        return box;
    }

    /**
     * Portada de un mazo: sus dos primeras cartas DISTINTAS, enteras y una al lado de la otra.
     * Siempre tiene el mismo alto, aunque el mazo tenga una carta o esté vacío.
     *
     * @param cards     cartas del mazo
     * @param cardWidth ancho de cada carta de la portada
     * @return el nodo de la portada; con el texto "Mazo vacío" si no hay cartas
     */
    public static Node deckCover(List<Card> cards, double cardWidth) {
        Map<String, Card> distinct = new LinkedHashMap<>();
        for (Card card : cards) {
            distinct.putIfAbsent(card.getId(), card);
            if (distinct.size() == 2) {
                break;
            }
        }
        HBox cover = new HBox(8);
        cover.setAlignment(Pos.CENTER);
        cover.getStyleClass().add("deck-cover");
        double height = heightFor(cardWidth) + 20;   // alto de una carta + margen arriba y abajo
        cover.setMinHeight(height);
        cover.setPrefHeight(height);
        cover.setMaxHeight(height);
        for (Card card : distinct.values()) {
            cover.getChildren().add(card(card, cardWidth * 2, cardWidth));
        }
        if (distinct.isEmpty()) {
            Label empty = new Label("Mazo vacío");
            empty.getStyleClass().add("deck-empty-text");
            cover.getChildren().add(empty);
        }
        return cover;
    }

    /**
     * Caja de tamaño fijo con el contenido centrado.
     *
     * @param width  ancho
     * @param height alto
     * @return la caja
     */
    private static StackPane fixedBox(double width, double height) {
        StackPane box = new StackPane();
        box.setMinSize(width, height);
        box.setPrefSize(width, height);
        box.setMaxSize(width, height);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}
