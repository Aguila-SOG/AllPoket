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
 * Vista del marco de la ventana ({@code main-view.fxml}): la cabecera con los
 * botones Inicio, Cartas y Mazos, los avisos amarillos y la zona donde se
 * muestra la pantalla actual.
 * <p>
 * Cada pantalla se carga solo una vez, la primera vez que se abre, y después
 * se reutiliza. Así se conservan la búsqueda y la posición de la rejilla al
 * cambiar de pantalla.
 *
 * @author Sergi
 * @version 1.0
 * @see AllPoketViewModel
 */
public class MainController {

    /** Botón Inicio de la cabecera. */
    @FXML private Button homeButton;
    /** Botón Cartas de la cabecera. */
    @FXML private Button cardsButton;
    /** Botón Mazos de la cabecera. */
    @FXML private Button decksButton;
    /** Zona donde se coloca la pantalla actual. */
    @FXML private StackPane content;
    /** Aviso amarillo de la cabecera. */
    @FXML private Label messageLabel;

    /** Tiempo que se ve un aviso antes de desaparecer. */
    private static final Duration NOTICE_TIME = Duration.seconds(4);
    /** Temporizador que borra el aviso pasado {@link #NOTICE_TIME}. */
    private final PauseTransition hideNotice = new PauseTransition(NOTICE_TIME);

    /** ViewModel compartido. */
    private final AllPoketViewModel vm;
    /** Fábrica que crea los controladores de las pantallas que se cargan. */
    private final Callback<Class<?>, Object> controllerFactory;

    /** Pantalla de Inicio, o {@code null} si aún no se ha abierto. */
    private Node homeView;
    /** Pantalla de Cartas, o {@code null} si aún no se ha abierto. */
    private Node cardsView;
    /** Lista de mazos, o {@code null} si aún no se ha abierto. */
    private Node deckListView;
    /** Editor de mazos, o {@code null} si aún no se ha abierto. */
    private Node deckEditorView;

    /**
     * Crea el controlador.
     *
     * @param vm                ViewModel compartido
     * @param controllerFactory fábrica de controladores para las pantallas que carga
     */
    public MainController(AllPoketViewModel vm, Callback<Class<?>, Object> controllerFactory) {
        this.vm = vm;
        this.controllerFactory = controllerFactory;
    }

    /**
     * Enlaza los avisos con el ViewModel y muestra la pantalla de Inicio.
     * FXML lo llama al cargar la vista.
     */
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

    /** Botón Inicio. */
    @FXML
    private void onHome() {
        if (homeView == null) {
            homeView = load("home-view");
        }
        show(homeView, homeButton);
    }

    /** Botón Cartas. */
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

    /**
     * Muestra una pantalla y marca su botón de la cabecera como activo.
     *
     * @param view         pantalla que se muestra
     * @param activeButton botón que se marca
     */
    private void show(Node view, Button activeButton) {
        content.getChildren().setAll(view);
        for (Button b : new Button[]{homeButton, cardsButton, decksButton}) {
            b.getStyleClass().remove("active-tab");
        }
        activeButton.getStyleClass().add("active-tab");
    }

    /**
     * Carga un FXML de la carpeta {@code views}.
     *
     * @param viewName nombre del fichero sin extensión, por ejemplo {@code "cards-view"}
     * @return la raíz de la vista
     * @throws UncheckedIOException si no se puede cargar el FXML
     */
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
