package es.vereda.allpoket;

import es.vereda.allpoket.controllers.CardsController;
import es.vereda.allpoket.controllers.DeckListController;
import es.vereda.allpoket.controllers.DecksController;
import es.vereda.allpoket.controllers.HomeController;
import es.vereda.allpoket.controllers.MainController;
import es.vereda.allpoket.models.DeckRegistry;
import es.vereda.allpoket.repositories.*;
import es.vereda.allpoket.viewModels.AllPoketViewModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import java.io.IOException;

/** Construye las piezas (Modelo -> Repositorios -> ViewModel -> Vistas) y muestra la ventana. */
public class App extends Application {

    private AllPoketViewModel vm;

    @Override
    public void start(Stage stage) throws IOException {
        DeckRegistry registry = new DeckRegistry();
        CardRepository cardRepository = new CachedCardRepository(
                new TcgdexCardRepository("es"), CachedCardRepository.defaultFolder());
        DeckRepository deckRepository = new JsonDeckRepository(JsonDeckRepository.defaultFile());
        vm = new AllPoketViewModel(registry, cardRepository, deckRepository);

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

    /** Cada FXML pide su controlador a este método; cada controlador recibe el ViewModel. */
    private Object createController(Class<?> type) {
        if (type == MainController.class) return new MainController(vm, this::createController);
        if (type == CardsController.class) return new CardsController(vm);
        if (type == DeckListController.class) return new DeckListController(vm);
        if (type == DecksController.class) return new DecksController(vm);
        if (type == HomeController.class) return new HomeController();
        throw new IllegalArgumentException("Controlador desconocido: " + type);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
