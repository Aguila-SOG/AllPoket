package es.vereda.allpoket.controllers;

import es.vereda.allpoket.viewModels.AllPoketViewModel;
import es.vereda.allpoket.views.HelpBrowser;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.geometry.Side;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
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
 * <p>
 * También gestiona la <b>ayuda</b>: el botón circular "?" de abajo a la
 * derecha abre un menú con las páginas de la documentación, y la tecla F1
 * abre el apartado del manual de la pantalla que se está viendo.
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
    /** Botón circular de ayuda, abajo a la derecha. */
    @FXML private Button helpButton;

    /** Tiempo que se ve un aviso antes de desaparecer. */
    private static final Duration NOTICE_TIME = Duration.seconds(4);
    /** Temporizador que borra el aviso pasado {@link #NOTICE_TIME}. */
    private final PauseTransition hideNotice = new PauseTransition(NOTICE_TIME);

    /** ViewModel compartido. */
    private final AllPoketViewModel vm;
    /** Fábrica que crea los controladores de las pantallas que se cargan. */
    private final Callback<Class<?>, Object> controllerFactory;
    /** Abre la documentación en el navegador. */
    private final HelpBrowser help;
    /** Apartado del manual de la pantalla actual: lo que abre F1. */
    private String currentHelpPage = HelpBrowser.MANUAL_HOME;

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
     * @param help              lanzador de la documentación
     */
    public MainController(AllPoketViewModel vm, Callback<Class<?>, Object> controllerFactory, HelpBrowser help) {
        this.vm = vm;
        this.controllerFactory = controllerFactory;
        this.help = help;
    }

    /**
     * Enlaza los avisos con el ViewModel, prepara la ayuda (botón y F1) y
     * muestra la pantalla de Inicio. FXML lo llama al cargar la vista.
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
        setUpHelp();
        onHome();
    }

    // ---- Ayuda ----

    /**
     * Prepara el menú del botón de ayuda y la tecla F1. F1 se registra como
     * acelerador de la escena, así funciona aunque el foco esté en un campo de texto.
     */
    private void setUpHelp() {
        ContextMenu menu = new ContextMenu(
                helpItem("Ayuda de esta pantalla (F1)", null),
                new SeparatorMenuItem(),
                helpItem("Guía rápida", HelpBrowser.QUICK_GUIDE),
                helpItem("Manual de usuario", HelpBrowser.MANUAL),
                helpItem("Preguntas frecuentes", HelpBrowser.FAQ),
                helpItem("Instalación", HelpBrowser.INSTALLATION),
                new SeparatorMenuItem(),
                helpItem("Referencia API (Javadoc)", HelpBrowser.API),
                helpItem("Toda la documentación", HelpBrowser.HOME));
        menu.getStyleClass().add("help-menu");
        helpButton.setOnAction(e -> {
            if (menu.isShowing()) {
                menu.hide();
            } else {
                menu.show(helpButton, Side.TOP, 0, -6);
            }
        });
        helpButton.setTooltip(new Tooltip("Ayuda (F1)"));
        helpButton.setAccessibleText("Ayuda");

        KeyCodeCombination f1 = new KeyCodeCombination(KeyCode.F1);
        content.sceneProperty().addListener((obs, old, scene) -> {
            if (old != null) {
                old.getAccelerators().remove(f1);
            }
            if (scene != null) {
                scene.getAccelerators().put(f1, this::onContextHelp);
            }
        });
    }

    /**
     * Opción del menú de ayuda.
     *
     * @param text texto de la opción
     * @param page página que abre, o {@code null} para la ayuda de la pantalla actual
     * @return la opción
     */
    private MenuItem helpItem(String text, String page) {
        MenuItem item = new MenuItem(text);
        item.setOnAction(e -> openHelp(page == null ? currentHelpPage : page));
        return item;
    }

    /** Tecla F1: abre el apartado del manual de la pantalla que se está viendo. */
    private void onContextHelp() {
        openHelp(currentHelpPage);
    }

    /**
     * Abre una página de la ayuda. Si falla, lo explica con un aviso.
     *
     * @param page página de la documentación, por ejemplo {@link HelpBrowser#MANUAL_CARDS}
     */
    private void openHelp(String page) {
        try {
            help.open(page);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alert.setTitle("Ayuda");
            alert.setHeaderText("No se pudo abrir la ayuda");
            alert.showAndWait();
        }
    }

    /** Botón Inicio. */
    @FXML
    private void onHome() {
        if (homeView == null) {
            homeView = load("home-view");
        }
        show(homeView, homeButton, HelpBrowser.MANUAL_HOME);
    }

    /** Botón Cartas. */
    @FXML
    private void onCards() {
        if (cardsView == null) {
            cardsView = load("cards-view");
        }
        show(cardsView, cardsButton, HelpBrowser.MANUAL_CARDS);
    }

    /** "Mazos" tiene dos vistas: la lista de mazos y el editor. Cuál se ve lo decide el ViewModel. */
    @FXML
    private void onDecks() {
        if (vm.editingProperty().get()) {
            if (deckEditorView == null) {
                deckEditorView = load("decks-view");
            }
            show(deckEditorView, decksButton, HelpBrowser.MANUAL_DECK_EDITOR);
        } else {
            if (deckListView == null) {
                deckListView = load("deck-list-view");
            }
            show(deckListView, decksButton, HelpBrowser.MANUAL_DECK_LIST);
        }
    }

    /**
     * Muestra una pantalla, marca su botón de la cabecera como activo y
     * recuerda qué apartado del manual abre F1.
     *
     * @param view         pantalla que se muestra
     * @param activeButton botón que se marca
     * @param helpPage     apartado del manual de esa pantalla
     */
    private void show(Node view, Button activeButton, String helpPage) {
        content.getChildren().setAll(view);
        currentHelpPage = helpPage;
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
