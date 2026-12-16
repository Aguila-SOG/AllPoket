package es.vereda.allpoket.controllers;

import es.vereda.allpoket.viewModels.AllPoketViewModel;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Callback;
import javafx.util.Duration;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * VISTA: el marco de la ventana (botones de la cabecera + avisos) y la zona donde se
 * muestra la pantalla actual (inicio / cartas / mazos). Cada pantalla se carga solo una vez.
 */
public class MainController {

    @FXML private Button homeButton;
    @FXML private Button cardsButton;
    @FXML private Button decksButton;
    @FXML private StackPane content;
    @FXML private Label messageLabel;

    /** Tiempo que se ve un aviso antes de desaparecer. */
    private static final Duration NOTICE_TIME = Duration.seconds(4);
    private final PauseTransition hideNotice = new PauseTransition(NOTICE_TIME);

    private final AllPoketViewModel vm;
    private final Callback<Class<?>, Object> controllerFactory;

    private Node homeView;
    private Node cardsView;
    private Node deckListView;
    private Node deckEditorView;

    public MainController(AllPoketViewModel vm, Callback<Class<?>, Object> controllerFactory) {
        this.vm = vm;
        this.controllerFactory = controllerFactory;
    }

    @FXML
    private void initialize() {
        // El aviso solo ocupa sitio cuando hay algo que decir; se borra solo pasados unos segundos.
        messageLabel.textProperty().bind(vm.messageProperty());
        messageLabel.visibleProperty().bind(vm.messageProperty().isNotEmpty());
        messageLabel.managedProperty().bind(messageLabel.visibleProperty());
        hideNotice.setOnFinished(e -> vm.clearMessage());
        vm.messageProperty().addListener((obs, old, text) -> {
            if (text != null && !text.isEmpty()) {
                hideNotice.playFromStart();
            }
        });
        // Abrir / cerrar el editor de mazos cambia de vista dentro de "Mazos".
        vm.editingProperty().addListener((obs, old, editing) -> onDecks());
        onHome();
    }

    @FXML
    private void onHome() {
        if (homeView == null) {
            homeView = load("home-view");
        }
        show(homeView, homeButton);
    }

    @FXML
    private void onCards() {
        if (cardsView == null) {
            cardsView = load("cards-view");
        }
        show(cardsView, cardsButton);
    }

    /** "Mazos" tiene dos vistas: la lista de mazos y el editor. Cuál se ve lo decide el ViewModel. */
    @FXML
    private void onDecks() {
        if (vm.editingProperty().get()) {
            if (deckEditorView == null) {
                deckEditorView = load("decks-view");
            }
            show(deckEditorView, decksButton);
        } else {
            if (deckListView == null) {
                deckListView = load("deck-list-view");
            }
            show(deckListView, decksButton);
        }
    }

    private void show(Node view, Button activeButton) {
        content.getChildren().setAll(view);
        for (Button b : new Button[]{homeButton, cardsButton, decksButton}) {
            b.getStyleClass().remove("active-tab");
        }
        activeButton.getStyleClass().add("active-tab");
    }

    private Node load(String viewName) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/es/vereda/allpoket/views/" + viewName + ".fxml"));
        loader.setControllerFactory(controllerFactory);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar la vista " + viewName, e);
        }
    }
}
