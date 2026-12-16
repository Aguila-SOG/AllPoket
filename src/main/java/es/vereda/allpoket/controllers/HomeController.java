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
 * VISTA de la pantalla de inicio (home-view.fxml). Solo ajusta tamaños:
 *   - el logo, el título y la descripción de bienvenida crecen o encogen con el ancho de la ventana;
 *   - las imágenes de las noticias ocupan todo el ancho de su noticia.
 */
public class HomeController {

    @FXML private VBox welcomeBox;
    @FXML private ImageView logo;
    @FXML private TextFlow welcomeTitle;
    @FXML private Label welcomeText;
    @FXML private ScrollPane newsScroll;
    @FXML private VBox newsList;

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

    /** El valor, pero nunca por debajo de min ni por encima de max. */
    private static DoubleBinding clamp(DoubleBinding value, double min, double max) {
        return Bindings.createDoubleBinding(() -> Math.max(min, Math.min(max, value.get())), value);
    }
}
