package es.vereda.allpoket.controllers;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextFlow;

/**
 * Vista de la pantalla de Inicio ({@code home-view.fxml}): bienvenida y noticias.
 * <p>
 * No usa el ViewModel porque no tiene datos ni acciones. Solo ajusta tamaños:
 * <ul>
 *   <li>el logo, el título y la descripción de bienvenida crecen o encogen con
 *       el ancho de la ventana;</li>
 *   <li>las imágenes de las noticias ocupan todo el ancho de su noticia.</li>
 * </ul>
 *
 * @author Sergi
 * @version 1.0
 */
public class HomeController {

    /** Zona de bienvenida (izquierda). */
    @FXML private VBox welcomeBox;
    /** Logotipo de All Poket. */
    @FXML private ImageView logo;
    /** Título "¡Bienvenido a All Poket!", en dos colores. */
    @FXML private TextFlow welcomeTitle;
    /** Texto de bienvenida. */
    @FXML private Label welcomeText;
    /** Barra de desplazamiento de las noticias. */
    @FXML private ScrollPane newsScroll;
    /** Lista de noticias (derecha). */
    @FXML private VBox newsList;

    /** Crea los bindings de tamaño. FXML lo llama al cargar la vista. */
    @FXML
    private void initialize() {
        // Tamaño proporcional al ancho de la zona de bienvenida, con un mínimo y un máximo para que nunca
        // quede ni diminuto ni exagerado.
        DoubleBinding titleSize = clamp(welcomeBox.widthProperty().divide(18), 28, 64);
        DoubleBinding textSize = clamp(welcomeBox.widthProperty().divide(42), 16, 30);

        // El título son varios Text (para tener dos colores): el tamaño se aplica a cada uno.
        for (Node part : welcomeTitle.getChildren()) {
            part.styleProperty().bind(Bindings.format("-fx-font-size: %.0fpx;", titleSize));
        }
        welcomeText.styleProperty().bind(Bindings.format("-fx-font-size: %.0fpx;", textSize));
        logo.fitHeightProperty().bind(clamp(welcomeBox.widthProperty().divide(4.5), 150, 320));

        // Noticias: cada imagen ocupa todo el ancho de su noticia. Se usa el ancho VISIBLE del ScrollPane
        // (lo fija el panel, no el contenido): si se usara el de la noticia, una imagen grande la ensancharía
        // y la noticia ensancharía la imagen otra vez. Mínimo 1 porque fitWidth = 0 significa "tamaño original".
        DoubleBinding newsWidth = Bindings.createDoubleBinding(
                () -> Math.max(1, newsScroll.getViewportBounds().getWidth()
                        - newsList.getPadding().getLeft() - newsList.getPadding().getRight()),
                newsScroll.viewportBoundsProperty(), newsList.paddingProperty());
        for (Node item : newsList.getChildren()) {
            if (item instanceof Region news) {
                for (Node child : news.getChildrenUnmodifiable()) {
                    if (child instanceof ImageView image) {
                        image.fitWidthProperty().bind(newsWidth);
                    }
                }
            }
        }
    }

    /**
     * El valor, pero nunca por debajo de min ni por encima de max.
     *
     * @param value valor que se limita
     * @param min   mínimo
     * @param max   máximo
     * @return un binding que se recalcula cuando cambia {@code value}
     */
    private static DoubleBinding clamp(DoubleBinding value, double min, double max) {
        return Bindings.createDoubleBinding(() -> Math.max(min, Math.min(max, value.get())), value);
    }
}
