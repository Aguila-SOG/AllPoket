package es.vereda.allpoket.controllers;

import es.vereda.allpoket.models.Card;
import es.vereda.allpoket.viewModels.AllPoketViewModel;
import es.vereda.allpoket.views.CardGraphics;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.TilePane;

import java.util.List;

/**
 * VISTA del editor de mazos (decks-view.fxml): SOLO conecta los controles con el ViewModel.
 * Izquierda: nombre y cartas del mazo. Derecha: buscador de cartas (pulsar una la añade al mazo).
 * La lista de mazos es otra vista: deck-list-view.fxml (DeckListController).
 */
public class DecksController {

    /** Ancho de las cartas del mazo (4 por fila). */
    private static final double DECK_CARD_WIDTH = 66;

    @FXML private TextField deckNameField;
    @FXML private Label deckCountLabel;
    @FXML private TilePane deckCardsGrid;
    @FXML private Label emptyDeckLabel;

    // Buscador de cartas
    @FXML private TextField searchField;
    @FXML private ComboBox<String> sortCombo;
    @FXML private Button sortDirectionButton;
    @FXML private ScrollPane selectorScroll;
    @FXML private TilePane selectorGrid;

    private final AllPoketViewModel vm;

    public DecksController(AllPoketViewModel vm) {
        this.vm = vm;
    }

    @FXML
    private void initialize() {
        // --- Mazo que se está creando / editando ---
        deckNameField.textProperty().bindBidirectional(vm.draftNameProperty());
        deckCountLabel.textProperty().bind(vm.deckCountTextBinding());
        emptyDeckLabel.visibleProperty().bind(Bindings.isEmpty(vm.getDraftCards()));
        vm.getDraftCards().addListener((ListChangeListener<Card>) change -> drawDeckCards());
        drawDeckCards();

        // --- Buscador de cartas ---
        searchField.textProperty().bindBidirectional(vm.searchFieldProperty());
        sortCombo.setItems(vm.getSortOptions());
        sortCombo.valueProperty().bindBidirectional(vm.sortOptionProperty());
        sortDirectionButton.textProperty().bind(vm.sortArrowBinding());
        sortDirectionButton.accessibleTextProperty().bind(vm.sortDirectionTextBinding());
        Tooltip sortTip = new Tooltip();
        sortTip.textProperty().bind(vm.sortDirectionTextBinding());
        sortDirectionButton.setTooltip(sortTip);
        vm.getShownCards().addListener((ListChangeListener<Card>) this::onSelectorChanged);
        drawSelectorTiles();
    }

    /** Las cartas del mazo (pulsar una la quita). */
    private void drawDeckCards() {
        deckCardsGrid.getChildren().clear();
        List<Card> cards = vm.getDraftCards();
        for (Card card : cards) {
            Button button = new Button();
            button.getStyleClass().add("card-button");
            button.setAccessibleText("Quitar " + card.getName() + " del mazo");
            button.setTooltip(new Tooltip("Clic para quitar " + card.getName() + " del mazo"));
            button.setGraphic(CardGraphics.card(card, 160, DECK_CARD_WIDTH));
            button.setOnAction(e -> vm.removeFromDraft(card));
            deckCardsGrid.getChildren().add(button);
        }
    }

    private void onSelectorChanged(ListChangeListener.Change<? extends Card> change) {
        boolean onlyAppended = true;
        while (change.next()) {
            if (change.wasRemoved() || change.getFrom() == 0) {
                onlyAppended = false;
            }
        }
        if (!onlyAppended) {
            selectorGrid.getChildren().clear();
            selectorScroll.setVvalue(0);
        }
        drawSelectorTiles();
    }

    private void drawSelectorTiles() {
        List<Card> shown = vm.getShownCards();
        for (int i = selectorGrid.getChildren().size(); i < shown.size(); i++) {
            Card card = shown.get(i);
            Button button = new Button();
            button.getStyleClass().add("card-button");
            button.setAccessibleText("Añadir " + card.getName() + " al mazo");
            button.setTooltip(new Tooltip(card.getName() + " (" + card.getId() + ")"));
            button.setGraphic(CardGraphics.card(card, 260, 135));
            button.setOnAction(e -> vm.addToDraft(card));
            selectorGrid.getChildren().add(button);
        }
    }

    @FXML private void onSaveDeck() { vm.saveDeck(); }
    @FXML private void onCancelEdit() { vm.cancelEdit(); }
    @FXML private void onClearSearch() { vm.clearSearch(); }
    @FXML private void onToggleSortDirection() { vm.toggleSortDirection(); }
}
