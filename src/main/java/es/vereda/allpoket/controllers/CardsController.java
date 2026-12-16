package es.vereda.allpoket.controllers;

import es.vereda.allpoket.models.Card;
import es.vereda.allpoket.viewModels.AllPoketViewModel;
import es.vereda.allpoket.views.CardDetailView;
import es.vereda.allpoket.views.CardGraphics;
import es.vereda.allpoket.views.ImageCache;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Vista de la pantalla Cartas ({@code cards-view.fxml}).
 * <p>
 * Izquierda: buscador, desplegable de orden y rejilla con todas las cartas.
 * Derecha: imagen grande y ficha de la carta pulsada. SOLO conecta los
 * controles con el ViewModel: aquí no hay reglas de negocio.
 *
 * @author Sergi
 * @version 1.0
 * @see AllPoketViewModel
 */
public class CardsController {

    /** Buscador de cartas por nombre. */
    @FXML private TextField searchField;
    /** Desplegable "Ordenar por". */
    @FXML private ComboBox<String> sortCombo;
    /** Botón de la flecha que invierte el orden. */
    @FXML private Button sortDirectionButton;
    /** Barra de desplazamiento de la rejilla. */
    @FXML private ScrollPane cardsScroll;
    /** Rejilla con un botón por carta. */
    @FXML private TilePane cardsGrid;
    /** Imagen grande de la carta seleccionada. */
    @FXML private ImageView cardImage;
    /** Texto del detalle mientras no hay ficha ("Selecciona una carta", "Cargando datos…"). */
    @FXML private Label cardDetailLabel;
    /** Contenedor de la ficha de la carta. */
    @FXML private VBox cardInfo;

    /** ViewModel compartido. */
    private final AllPoketViewModel vm;

    /**
     * Crea el controlador. Lo llama la fábrica de controladores de
     * {@link es.vereda.allpoket.App} al cargar el FXML.
     *
     * @param vm ViewModel compartido
     */
    public CardsController(AllPoketViewModel vm) {
        this.vm = vm;
    }

    /** Enlaza los controles con el ViewModel. FXML lo llama al cargar la vista. */
    @FXML
    private void initialize() {
        searchField.textProperty().bindBidirectional(vm.searchFieldProperty());
        sortCombo.setItems(vm.getSortOptions());
        sortCombo.valueProperty().bindBidirectional(vm.sortOptionProperty());
        sortDirectionButton.textProperty().bind(vm.sortArrowBinding());
        sortDirectionButton.accessibleTextProperty().bind(vm.sortDirectionTextBinding());
        Tooltip sortTip = new Tooltip();
        sortTip.textProperty().bind(vm.sortDirectionTextBinding());
        sortDirectionButton.setTooltip(sortTip);

        // La rejilla muestra todas las cartas de golpe; las imágenes salen de la caché en disco.
        vm.getShownCards().addListener((ListChangeListener<Card>) this::onCardsChanged);
        drawNewTiles();

        cardDetailLabel.textProperty().bind(vm.cardDetailProperty());
        cardDetailLabel.visibleProperty().bind(vm.cardDetailProperty().isNotEmpty());
        cardDetailLabel.managedProperty().bind(cardDetailLabel.visibleProperty());
        vm.detailCardProperty().addListener((obs, old, card) -> showDetail(card));
        showDetail(vm.detailCardProperty().get());
        vm.cardImageUrlProperty().addListener((obs, old, url) -> showImage(url));
        showImage(vm.cardImageUrlProperty().get());
    }

    /**
     * Si las cartas solo se AÑADIERON al final, dibujamos solo las nuevas; si
     * no (nueva búsqueda u orden), empezamos de nuevo desde arriba.
     *
     * @param change cambio de la lista de cartas visibles
     */
    private void onCardsChanged(ListChangeListener.Change<? extends Card> change) {
        boolean onlyAppended = true;
        while (change.next()) {
            if (change.wasRemoved() || change.getFrom() == 0) {
                onlyAppended = false;
            }
        }
        if (!onlyAppended) {
            cardsGrid.getChildren().clear();
            cardsScroll.setVvalue(0);
        }
        drawNewTiles();
    }

    /** Dibuja las cartas que todavía no tienen botón. */
    private void drawNewTiles() {
        List<Card> shown = vm.getShownCards();
        for (int i = cardsGrid.getChildren().size(); i < shown.size(); i++) {
            cardsGrid.getChildren().add(tile(shown.get(i)));
        }
    }

    /**
     * Botón de una carta de la rejilla; al pulsarlo se selecciona la carta.
     *
     * @param card la carta
     * @return el botón
     */
    private Button tile(Card card) {
        Button button = new Button();
        button.getStyleClass().add("card-button");
        button.setAccessibleText(card.getName());
        button.setTooltip(new Tooltip(card.getName() + " (" + card.getId() + ")"));
        button.setGraphic(CardGraphics.card(card, 260, 145));
        button.setOnAction(e -> vm.selectCard(card));
        return button;
    }

    /**
     * Muestra la ficha oscura con habilidades, ataques y energías (la dibuja
     * {@link CardDetailView}).
     *
     * @param card carta completa, o {@code null} para vaciar la ficha
     */
    private void showDetail(Card card) {
        cardInfo.getChildren().setAll(card == null ? List.of() : List.of(CardDetailView.build(card)));
    }

    /**
     * Muestra la imagen grande de la carta.
     *
     * @param url dirección de la imagen
     */
    private void showImage(String url) {
        ImageCache.load(cardImage, url, 490);
    }

    /** Botón de borrar la búsqueda. */
    @FXML private void onClearSearch() { vm.clearSearch(); }

    /** Botón de la flecha de orden. */
    @FXML private void onToggleSortDirection() { vm.toggleSortDirection(); }
}