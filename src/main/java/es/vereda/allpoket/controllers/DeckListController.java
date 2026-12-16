package es.vereda.allpoket.controllers;

import es.vereda.allpoket.models.Deck;
import es.vereda.allpoket.viewModels.AllPoketViewModel;
import es.vereda.allpoket.views.CardGraphics;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

/**
 * Vista de la lista de mazos ({@code deck-list-view.fxml}): SOLO conecta los
 * controles con el ViewModel.
 * <p>
 * Muestra una ficha por mazo, 3 por fila, con sus dos primeras cartas y su
 * nombre. Pulsar un mazo lo abre en el editor; la ficha "+" crea uno nuevo;
 * la papelera activa el modo borrar, en el que pulsar un mazo lo borra tras
 * pedir confirmación.
 *
 * @author Sergi
 * @version 1.0
 * @see AllPoketViewModel
 * @see DecksController
 */
public class DeckListController {

    /** Columnas de la lista (deben coincidir con las ColumnConstraints del FXML) y ancho de las cartas de la portada. */
    private static final int COLUMNS = 3;
    /** Ancho de cada carta de la portada de un mazo. */
    private static final double COVER_CARD_WIDTH = 110;
    /** Alto de la franja con el nombre del mazo. */
    private static final double NAME_BAR_HEIGHT = 40;
    /** Alto de una ficha: portada (alto de una carta + margen) + franja del nombre. */
    private static final double TILE_HEIGHT = CardGraphics.heightFor(COVER_CARD_WIDTH) + 20 + NAME_BAR_HEIGHT;

    /** Rejilla de fichas de mazos. */
    @FXML private GridPane decksGrid;
    /** Botón de la papelera (modo borrar). */
    @FXML private Button deleteModeButton;

    /** ViewModel compartido. */
    private final AllPoketViewModel vm;

    /**
     * Crea el controlador. Lo llama la fábrica de controladores de
     * {@link es.vereda.allpoket.App} al cargar el FXML.
     *
     * @param vm ViewModel compartido
     */
    public DeckListController(AllPoketViewModel vm) {
        this.vm = vm;
    }

    /**
     * Dibuja los mazos y prepara la papelera. Los mazos se vuelven a dibujar
     * cada vez que cambia la lista o el modo borrar. FXML lo llama al cargar la vista.
     */
    @FXML
    private void initialize() {
        vm.getDecks().addListener((ListChangeListener<Deck>) change -> drawDecks());
        vm.deleteModeProperty().addListener((obs, old, on) -> drawDecks());
        drawDecks();

        Tooltip trashTip = new Tooltip();
        trashTip.textProperty().bind(Bindings.when(vm.deleteModeProperty())
                .then("Modo borrar activado: pulsa un mazo para borrarlo (pulsa aquí para salir)")
                .otherwise("Borrar mazos"));
        deleteModeButton.setTooltip(trashTip);
        deleteModeButton.accessibleTextProperty().bind(trashTip.textProperty());
        deleteModeButton.disableProperty().bind(Bindings.isEmpty(vm.getDecks()));
        vm.deleteModeProperty().addListener((obs, old, on) -> {
            if (on) deleteModeButton.getStyleClass().add("active");
            else deleteModeButton.getStyleClass().remove("active");
        });
    }

    /** Una ficha por mazo (sus dos primeras cartas distintas + nombre) y, al final, la ficha "+". */
    private void drawDecks() {
        decksGrid.getChildren().clear();
        boolean deleting = vm.deleteModeProperty().get();
        for (Deck deck : vm.getDecks()) {
            Label name = new Label(deck.getName());
            name.getStyleClass().add("deck-tile-name");
            name.setMaxWidth(Double.MAX_VALUE);
            name.setMinHeight(NAME_BAR_HEIGHT);
            name.setPrefHeight(NAME_BAR_HEIGHT);

            Button tile = new Button();
            tile.setGraphic(new VBox(CardGraphics.deckCover(deck.getCards(), COVER_CARD_WIDTH), name));
            tile.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            tile.getStyleClass().add("deck-tile");
            if (deleting) {
                tile.getStyleClass().add("deleting");
            }
            tile.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            tile.setAccessibleText((deleting ? "Borrar mazo " : "Abrir mazo ") + deck.getName()
                    + ", " + deck.getCards().size() + " cartas");
            tile.setTooltip(new Tooltip(deleting ? "Borrar " + deck.getName()
                    : deck.getName() + " (" + deck.getCards().size() + "/" + Deck.MAX_CARDS + ")"));
            tile.setOnAction(e -> onDeckClicked(deck));
            addToGrid(tile);
        }

        Button add = new Button();
        SVGPath plus = new SVGPath();
        plus.setContent("M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z");
        plus.setScaleX(5);
        plus.setScaleY(5);
        plus.getStyleClass().add("icon");
        add.setGraphic(plus);
        add.getStyleClass().add("new-deck-tile");
        add.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        add.setAccessibleText("Crear mazo nuevo");
        add.setTooltip(new Tooltip("Crear mazo nuevo"));
        add.setDisable(deleting);
        add.setOnAction(e -> vm.newDeck());
        addToGrid(add);
    }

    /**
     * Coloca la ficha en la siguiente casilla libre: de izquierda a derecha, 3 por fila.
     *
     * @param tile ficha que se coloca
     */
    private void addToGrid(Node tile) {
        int i = decksGrid.getChildren().size();
        GridPane.setConstraints(tile, i % COLUMNS, i / COLUMNS);
        if (tile instanceof Control control) {
            control.setMinHeight(TILE_HEIGHT);
            control.setPrefHeight(TILE_HEIGHT);
        }
        decksGrid.getChildren().add(tile);
    }

    /**
     * Pulsar un mazo: lo abre en el editor o, en modo borrar, lo borra tras confirmar.
     *
     * @param deck mazo pulsado
     */
    private void onDeckClicked(Deck deck) {
        if (!vm.deleteModeProperty().get()) {
            vm.editDeck(deck);
        } else if (confirm("Se borrará el mazo " + deck.getName() + ". ¿Continuar?")) {
            vm.deleteDeck(deck);
        }
    }

    /** Botón de la papelera. */
    @FXML private void onToggleDeleteMode() { vm.toggleDeleteMode(); }

    /**
     * Pide confirmación con un aviso. El botón por defecto es Cancelar, para
     * que pulsar Intro por error no borre nada.
     *
     * @param text pregunta que se muestra
     * @return {@code true} si el usuario pulsa Borrar
     */
    private boolean confirm(String text) {
        ButtonType yes = new ButtonType("Borrar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, yes, cancel);
        alert.setTitle("Borrar mazo");
        alert.setHeaderText(null);
        ((Button) alert.getDialogPane().lookupButton(yes)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(cancel)).setDefaultButton(true);
        return alert.showAndWait().filter(b -> b == yes).isPresent();
    }
}
