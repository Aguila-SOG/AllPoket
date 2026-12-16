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
 * Vista del editor de mazos ({@code decks-view.fxml}): SOLO conecta los
 * controles con el ViewModel.
 * <p>
 * Izquierda: nombre y cartas del mazo (pulsar una la quita). Derecha: buscador
 * de cartas (pulsar una la añade al mazo). Los cambios se hacen sobre un
 * borrador del ViewModel y no se guardan hasta pulsar Guardar.
 * <p>
 * La lista de mazos es otra vista: {@code deck-list-view.fxml} ({@link DeckListController}).
 *
 * @author Sergi
 * @version 1.0
 * @see AllPoketViewModel
 */
public class DecksController {

    /** Ancho de las cartas del mazo (4 por fila). */
    private static final double DECK_CARD_WIDTH = 66;

    /** Campo del nombre del mazo. */
    @FXML private TextField deckNameField;
    /** Contador de cartas, por ejemplo "12/20". */
    @FXML private Label deckCountLabel;
    /** Rejilla con las cartas del mazo. */
    @FXML private TilePane deckCardsGrid;
    /** Texto de ayuda que se ve cuando el mazo está vacío. */
    @FXML private Label emptyDeckLabel;

    // Buscador de cartas
    /** Buscador de cartas por nombre. */
    @FXML private TextField searchField;
    /** Desplegable "Ordenar por". */
    @FXML private ComboBox<String> sortCombo;
    /** Botón de la flecha que invierte el orden. */
    @FXML private Button sortDirectionButton;
    /** Barra de desplazamiento del selector. */
    @FXML private ScrollPane selectorScroll;
    /** Rejilla del selector de cartas. */
    @FXML private TilePane selectorGrid;

    /** ViewModel compartido. */
    private final AllPoketViewModel vm;

    /**
     * Crea el controlador. Lo llama la fábrica de controladores de
     * {@link es.vereda.allpoket.App} al cargar el FXML.
     *
     * @param vm ViewModel compartido
     */
    public DecksController(AllPoketViewModel vm) {
        this.vm = vm;
    }

    /** Enlaza los controles con el ViewModel. FXML lo llama al cargar la vista. */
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

    /** Dibuja las cartas del mazo (pulsar una la quita). */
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

    /**
     * Si las cartas solo se añadieron al final, dibuja solo las nuevas; si no,
     * vacía el selector y vuelve arriba.
     *
     * @param change cambio de la lista de cartas visibles
     */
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

    /** Dibuja las cartas del selector que todavía no tienen botón (pulsar una la añade al mazo). */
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

    /** Botón Guardar. */
    @FXML private void onSaveDeck() { vm.saveDeck(); }

    /** Botón Cancelar. */
    @FXML private void onCancelEdit() { vm.cancelEdit(); }

    /** Botón de borrar la búsqueda. */
    @FXML private void onClearSearch() { vm.clearSearch(); }

    /** Botón de la flecha de orden. */
    @FXML private void onToggleSortDirection() { vm.toggleSortDirection(); }
}
