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

/** VISTA de la pantalla "Cartas": SOLO conecta los controles con el ViewModel. Aquí no hay reglas de negocio. */
public class CardsController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> sortCombo;
    @FXML private Button sortDirectionButton;
    @FXML private ScrollPane cardsScroll;
    @FXML private TilePane cardsGrid;
    @FXML private ImageView cardImage;
    @FXML private Label cardDetailLabel;
    @FXML private VBox cardInfo;

    private final AllPoketViewModel vm;

    public CardsController(AllPoketViewModel vm) {
        this.vm = vm;
    }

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

    /** Si las cartas solo se AÑADIERON al final, dibujamos solo las nuevas; si no, empezamos de nuevo. */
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

    private Button tile(Card card) {
        Button button = new Button();
        button.getStyleClass().add("card-button");
        button.setAccessibleText(card.getName());
        button.setTooltip(new Tooltip(card.getName() + " (" + card.getId() + ")"));
        button.setGraphic(CardGraphics.card(card, 260, 145));
        button.setOnAction(e -> vm.selectCard(card));
        return button;
    }

    /** La ficha oscura con habilidades, ataques y energías (la dibuja CardDetailView). */
    private void showDetail(Card card) {
        cardInfo.getChildren().setAll(card == null ? List.of() : List.of(CardDetailView.build(card)));
    }

    private void showImage(String url) {
        ImageCache.load(cardImage, url, 490);
    }

    @FXML private void onClearSearch() { vm.clearSearch(); }
    @FXML private void onToggleSortDirection() { vm.toggleSortDirection(); }
}