package es.vereda.allpoket;

import es.vereda.allpoket.controllers.CardsController;
import es.vereda.allpoket.controllers.DeckListController;
import es.vereda.allpoket.controllers.DecksController;
import es.vereda.allpoket.controllers.HomeController;
import es.vereda.allpoket.controllers.MainController;
import es.vereda.allpoket.models.DeckRegistry;
import es.vereda.allpoket.repositories.*;
import es.vereda.allpoket.viewModels.AllPoketViewModel;
import es.vereda.allpoket.views.HelpBrowser;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import java.io.IOException;

/**
 * Punto de entrada de All Poket, una aplicación para consultar las cartas de
 * Pokémon TCG Pocket y crear mazos.
 * <p>
 * Construye las piezas del patrón MVVM y las conecta:
 * <ol>
 *   <li>Modelo ({@link DeckRegistry}): la lista de mazos y sus reglas.</li>
 *   <li>Repositorios: {@link TcgdexCardRepository} (API) envuelto en
 *       {@link CachedCardRepository} (caché en {@code ~/.allpoket/cache}) para las
 *       cartas, y {@link JsonDeckRepository} ({@code ~/.allpoket/mazos.json}) para los mazos.</li>
 *   <li>ViewModel ({@link AllPoketViewModel}): uno solo, compartido por todas las pantallas.</li>
 *   <li>Vistas ({@code main-view.fxml} + {@link MainController}): cada
 *       controlador recibe el ViewModel en su constructor, a través de
 *       {@link #createController(Class)}.</li>
 * </ol>
 * Se ejecuta con {@code mvn javafx:run} o, desde IntelliJ, con la clase {@link Launcher}.
 *
 * @author Sergi
 * @version 1.0
 */
public class App extends Application {

    /** ViewModel compartido; lo reciben todos los controladores. */
    private AllPoketViewModel vm;

    /** Abre la documentación en el navegador; lo usa el marco de la ventana. */
    private HelpBrowser help;

    /**
     * Construye las piezas, muestra la ventana principal y empieza a cargar
     * las cartas en segundo plano.
     * <p>
     * JavaFX llama a este método automáticamente después de {@link #main(String[])}.
     *
     * @param stage ventana principal que crea JavaFX
     * @throws IOException si no se puede cargar {@code main-view.fxml}
     */
    @Override
    public void start(Stage stage) throws IOException {
        DeckRegistry registry = new DeckRegistry();
        CardRepository cardRepository = new CachedCardRepository(
                new TcgdexCardRepository("es"), CachedCardRepository.defaultFolder());
        DeckRepository deckRepository = new JsonDeckRepository(JsonDeckRepository.defaultFile());
        vm = new AllPoketViewModel(registry, cardRepository, deckRepository);
        help = new HelpBrowser(getHostServices()::showDocument);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/es/vereda/allpoket/views/main-view.fxml"));
        loader.setControllerFactory(this::createController);

        stage.setTitle("All Poket");
        stage.getIcons().add(new Image(
                App.class.getResourceAsStream("/es/vereda/allpoket/Imgs/GarraLogo.png")));
        stage.setMinHeight(600);
        stage.setMinWidth(900);
        stage.setScene(new Scene(loader.load()));
        stage.show();

        vm.loadCards();   // descarga la lista de cartas en segundo plano
    }

    /**
     * Fábrica de controladores: cada FXML pide su controlador a este método y
     * cada controlador recibe el ViewModel en su constructor.
     *
     * @param type clase del controlador que indica el atributo {@code fx:controller} del FXML
     * @return el controlador creado
     * @throws IllegalArgumentException si la clase no es un controlador conocido
     */
    private Object createController(Class<?> type) {
        if (type == MainController.class) return new MainController(vm, this::createController, help);
        if (type == CardsController.class) return new CardsController(vm);
        if (type == DeckListController.class) return new DeckListController(vm);
        if (type == DecksController.class) return new DecksController(vm);
        if (type == HomeController.class) return new HomeController();
        throw new IllegalArgumentException("Controlador desconocido: " + type);
    }

    /**
     * Arranca la aplicación JavaFX.
     *
     * @param args argumentos de la línea de comandos; no se usan
     */
    public static void main(String[] args) {
        launch(args);
    }
}
