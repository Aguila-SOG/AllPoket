package es.vereda.allpoket.viewModels;

import es.vereda.allpoket.models.Card;
import es.vereda.allpoket.models.Deck;
import es.vereda.allpoket.models.DeckRegistry;
import es.vereda.allpoket.repositories.CardRepository;
import es.vereda.allpoket.repositories.DeckRepository;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.concurrent.Task;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.ToIntFunction;
import java.util.List;
import java.util.function.Predicate;

/**
 * ViewModel compartido por las pantallas Cartas y Mazos.
 * <p>
 * <b>Regla de oro:</b> aquí no se importa nada de {@code javafx.scene} (ni
 * Button, ni Label, ni ListView...). Esta clase no sabe cómo se dibuja nada.
 * <ul>
 *   <li>Las reglas de los mazos viven en el MODELO ({@link Deck}, {@link DeckRegistry}).</li>
 *   <li>Hablar con la API y con el disco lo hacen los REPOSITORIOS
 *       ({@link CardRepository}, {@link DeckRepository}).</li>
 *   <li>Esta clase los coordina, guarda el <b>estado</b> de las pantallas en
 *       propiedades observables y ofrece las <b>acciones</b> (métodos) que
 *       invocan las vistas.</li>
 * </ul>
 * Las vistas se enlazan a sus propiedades con bindings, así que cuando una
 * propiedad cambia, la interfaz se actualiza sola.
 * <p>
 * El estado se reparte en cuatro grupos:
 * <ul>
 *   <li><b>Cartas</b>: lista completa, búsqueda, ordenación y carta seleccionada.</li>
 *   <li><b>Lista de mazos</b>: los mazos y el modo borrar.</li>
 *   <li><b>Editor de mazos</b>: un borrador (nombre y cartas) que no toca el
 *       mazo de verdad hasta pulsar Guardar.</li>
 *   <li><b>Avisos</b>: el mensaje amarillo de la cabecera.</li>
 * </ul>
 *
 * @author Sergi
 * @version 1.0
 * @see es.vereda.allpoket.controllers.CardsController
 * @see es.vereda.allpoket.controllers.DeckListController
 * @see es.vereda.allpoket.controllers.DecksController
 */
public class AllPoketViewModel {

    /** Lista de mazos con sus reglas (modelo). */
    private final DeckRegistry registry;
    /** De dónde salen las cartas (API + caché en disco). */
    private final CardRepository cardRepository;
    /** Dónde se guardan los mazos. */
    private final DeckRepository deckRepository;

    // ---- Cartas (usadas por las dos pantallas) ----
    /** Todas las cartas, en el orden de la colección. */
    private final ObservableList<Card> cards = FXCollections.observableArrayList();
    /** Las cartas que pasan la búsqueda por nombre. */
    private final FilteredList<Card> filteredCards = new FilteredList<>(cards);
    /** Las cartas filtradas, ordenadas por el criterio elegido. */
    private final SortedList<Card> sortedCards = new SortedList<>(filteredCards);
    /** Criterios del desplegable "Ordenar por". */
    private final ObservableList<String> sortOptions =
            FXCollections.observableArrayList(SORT_COLLECTION, SORT_POKEDEX, SORT_RARITY, SORT_TYPE);

    // Texto escrito en el buscador.
    private final StringProperty searchField = new SimpleStringProperty("");
    // Criterio de orden elegido en el desplegable.
    private final StringProperty sortOption = new SimpleStringProperty(SORT_COLLECTION);
    /** true = de menor a mayor (flecha hacia arriba), false = de mayor a menor (flecha hacia abajo). */
    private final BooleanProperty sortAscending = new SimpleBooleanProperty(true);
    /** Posición de cada carta en la colección (por id): sirve para el orden "Colección" y para desempatar. */
    private final Map<String, Integer> collectionIndex = new HashMap<>();
    /** Carta pulsada en la pantalla Cartas. */
    private final ObjectProperty<Card> selectedCard = new SimpleObjectProperty<>();
    // Texto del panel de detalle mientras no hay ficha: "Selecciona una carta", "Cargando datos…" o un error.
    private final StringProperty cardDetail = new SimpleStringProperty("Selecciona una carta");
    // La carta completa seleccionada (null mientras se carga o si hubo un error: entonces se ve cardDetail).
    private final ObjectProperty<Card> detailCard = new SimpleObjectProperty<>();
    // URL de la imagen grande de la carta seleccionada.
    private final StringProperty cardImageUrl = new SimpleStringProperty();

    // ---- Mazos: pantalla de lista ----
    /** Los mazos que muestra la lista (copia observable de los de {@link #registry}). */
    private final ObservableList<Deck> decks = FXCollections.observableArrayList();
    // Papelera activada: pulsar un mazo lo borra (tras confirmar) en vez de abrirlo.
    private final BooleanProperty deleteMode = new SimpleBooleanProperty(false);

    // ---- Mazos: pantalla de edición / creación ----
    // true = se ve el editor; false = se ve la lista de mazos.
    private final BooleanProperty editing = new SimpleBooleanProperty(false);
    /** El mazo que se está editando, o null si se está creando uno nuevo. */
    private final ObjectProperty<Deck> editingDeck = new SimpleObjectProperty<>();
    // Borrador: los cambios no tocan el mazo de verdad hasta pulsar Guardar.
    private final StringProperty draftName = new SimpleStringProperty("");
    /** Cartas del borrador. */
    private final ObservableList<Card> draftCards = FXCollections.observableArrayList();

    // ---- Avisos (se muestran en amarillo en la cabecera) ----
    // Aviso para el usuario; vacío si no hay ninguno.
    private final StringProperty message = new SimpleStringProperty("");

    // ---- Estado calculado: se recalcula solo cuando cambian sus dependencias ----
    /** Contador de cartas del borrador, por ejemplo "12/20". */
    private final StringBinding deckCountText;
    /** Flecha del botón de orden: "↑" o "↓". */
    private final StringBinding sortArrow;
    /** Texto accesible y de ayuda del botón de orden. */
    private final StringBinding sortDirectionText;

    // ---- Ordenación ----
    /** Ordenar por el orden de la colección (expansión y número). */
    public static final String SORT_COLLECTION = "Colección";
    /** Ordenar por número de la Pokédex nacional. */
    public static final String SORT_POKEDEX = "Pokédex";
    /** Ordenar por rareza, de un diamante a corona. */
    public static final String SORT_RARITY = "Rareza";
    /** Ordenar por tipo de energía. */
    public static final String SORT_TYPE = "Tipo";

    /** Rarezas de TCG Pocket de menor a mayor (tal y como las devuelve TCGdex en español). */
    private static final List<String> RARITY_ORDER = List.of(
            "Ninguno", "Un Diamante", "Dos Diamantes", "Tres Diamantes", "Cuatro Diamantes",
            "Una Estrella", "Dos Estrellas", "Tres Estrellas", "One Shiny", "Two Shiny", "Corona");
    /** Orden habitual de los tipos de energía. Las cartas sin tipo (entrenadores) van al final. */
    private static final List<String> TYPE_ORDER = List.of(
            "Planta", "Fuego", "Agua", "Rayo", "Psíquico", "Lucha", "Oscura", "Metálica", "Dragón", "Incolora");
    /** Valor que reciben las cartas sin el dato por el que se ordena; así quedan al final. */
    private static final int NO_VALUE = Integer.MAX_VALUE;

    /** Las cartas que se están mostrando: todas las que pasan la búsqueda. */
    private final ObservableList<Card> shownCards = FXCollections.observableArrayList();

    /**
     * Crea el ViewModel, enlaza la búsqueda y la ordenación y carga los mazos guardados.
     * <p>
     * Las cartas no se cargan aquí, sino con {@link #loadCards()}, porque
     * tardan y hay que hacerlo en segundo plano. Si los mazos no se pueden
     * leer, se muestra un aviso y se empieza con la lista vacía.
     *
     * @param registry       lista de mazos (modelo)
     * @param cardRepository origen de las cartas
     * @param deckRepository almacenamiento de los mazos
     */
    public AllPoketViewModel(DeckRegistry registry, CardRepository cardRepository, DeckRepository deckRepository) {
        this.registry = registry;
        this.cardRepository = cardRepository;
        this.deckRepository = deckRepository;

        // El filtro depende del texto de búsqueda: cuando cambia, la lista se filtra de nuevo.
        filteredCards.predicateProperty().bind(Bindings.<Predicate<Card>>createObjectBinding(
                () -> card -> normalize(card.getName()).contains(normalize(searchField.get())),
                searchField));

        // El orden depende del criterio elegido y de la flecha (ascendente / descendente).
        sortedCards.comparatorProperty().bind(Bindings.createObjectBinding(
                () -> comparator(sortOption.get(), sortAscending.get()), sortOption, sortAscending));

        // Se muestran TODAS las cartas que pasan el filtro de una vez (sin ir cargando por tandas).
        sortedCards.addListener((ListChangeListener<Card>) change -> shownCards.setAll(new ArrayList<>(sortedCards)));

        sortArrow = Bindings.when(sortAscending).then("↑").otherwise("↓");
        sortDirectionText = Bindings.when(sortAscending)
                .then("Orden ascendente (pulsa para invertir)")
                .otherwise("Orden descendente (pulsa para invertir)");
        deckCountText = Bindings.createStringBinding(
                () -> draftCards.size() + "/" + Deck.MAX_CARDS, draftCards);

        try {
            registry.load(deckRepository.load());
        } catch (RuntimeException e) {
            showMessage("Error: no se pudieron leer los mazos (" + e.getMessage() + ")");
        }
        decks.setAll(registry.getAll());
    }

    // ---- Acciones (los comandos que invocan las vistas) ----
    /**
     * Carga todas las cartas en un hilo en segundo plano para que la ventana
     * no se congele. Cuando terminan de llegar, las rejillas se rellenan solas.
     * Si falla, muestra un aviso en {@link #messageProperty()}.
     */
    public void loadCards() {
        Task<List<Card>> task = new Task<>() {
            @Override
            protected List<Card> call() {
                return cardRepository.loadAll();
            }
        };
        task.setOnSucceeded(e -> {
            collectionIndex.clear();
            List<Card> loaded = task.getValue();
            for (int i = 0; i < loaded.size(); i++) {
                collectionIndex.put(loaded.get(i).getId(), i);
            }
            cards.setAll(loaded);
        });
        task.setOnFailed(e -> showMessage(
                "Error: no se pudieron cargar las cartas (" + errorText(task.getException()) + ")"));
        runInBackground(task);
    }

    /** Borra el aviso (la vista lo llama cuando ha pasado el tiempo de mostrarlo). */
    public void clearMessage() {
        message.set("");
    }

    /** Pulsar la flecha invierte el orden. */
    public void toggleSortDirection() {
        sortAscending.set(!sortAscending.get());
    }

    /** Vacía el buscador: vuelven a verse todas las cartas. */
    public void clearSearch() {
        searchField.set("");
    }

    /**
     * Pantalla Cartas: el usuario pulsó una carta. Muestra su imagen al momento
     * y pide sus datos completos en segundo plano. Si mientras tanto el usuario
     * elige otra carta, la respuesta de la primera se ignora.
     *
     * @param card carta pulsada
     */
    public void selectCard(Card card) {
        selectedCard.set(card);
        cardImageUrl.set(card.imageUrl());
        detailCard.set(null);
        cardDetail.set(card.getName() + "\nCargando datos…");

        Task<Card> task = new Task<>() {
            @Override
            protected Card call() {
                return cardRepository.loadDetail(card.getId());
            }
        };
        task.setOnSucceeded(e -> {
            if (card == selectedCard.get()) {   // ignoramos la respuesta si el usuario ya eligió otra carta
                cardDetail.set("");
                detailCard.set(task.getValue());
            }
        });
        task.setOnFailed(e -> {
            if (card == selectedCard.get()) {
                cardDetail.set(card.getName() + "\nError: no se pudieron cargar los datos.");
            }
        });
        runInBackground(task);
    }

    // ---- Mazos: lista ----

    /** Pulsar la papelera activa o desactiva el modo borrar. */
    public void toggleDeleteMode() {
        deleteMode.set(!deleteMode.get());
    }

    /**
     * Borra un mazo y guarda el cambio. La vista pide confirmación antes de
     * llamar aquí. Si ya no quedan mazos, desactiva el modo borrar.
     *
     * @param deck mazo que se borra; si es {@code null} no hace nada
     */
    public void deleteDeck(Deck deck) {
        if (deck != null && registry.remove(deck)) {
            decks.remove(deck);
            if (decks.isEmpty()) {
                deleteMode.set(false);
            }
            save("Se ha borrado el mazo " + deck.getName() + ".");
        }
    }

    /** Ficha "+": abre el editor vacío para crear un mazo. */
    public void newDeck() {
        openEditor(null);
    }

    /**
     * Pulsar un mazo de la lista: se abre en el editor.
     *
     * @param deck mazo que se edita
     */
    public void editDeck(Deck deck) {
        openEditor(deck);
    }

    // ---- Mazos: editor (trabaja sobre un borrador) ----

    /**
     * Pulsar una carta del buscador: se añade al borrador si cumple las reglas
     * del mazo. Si no las cumple, no se añade y se muestra el motivo en
     * {@link #messageProperty()}.
     *
     * @param card carta que se quiere añadir
     */
    public void addToDraft(Card card) {
        Deck check = new Deck("borrador");
        try {
            for (Card c : draftCards) {
                check.add(c);
            }
            check.add(card);                         // el MODELO comprueba máximo de cartas y de copias
        } catch (IllegalStateException e) {
            showMessage(e.getMessage());
            return;
        }
        draftCards.add(card);
    }

    /**
     * Pulsar una carta del mazo: se quita del borrador.
     *
     * @param card carta que se quita
     */
    public void removeFromDraft(Card card) {
        draftCards.remove(card);
    }

    /**
     * Guardar: el borrador pasa al mazo de verdad (o se crea uno nuevo), se
     * guarda en disco y se vuelve a la lista. Si el nombre está vacío o
     * repetido, se queda en el editor y muestra el motivo en {@link #messageProperty()}.
     */
    public void saveDeck() {
        Deck original = editingDeck.get();
        try {
            Deck saved = registry.save(original, draftName.get(), List.copyOf(draftCards));
            if (original == null) {
                decks.add(saved);
            } else {
                decks.set(decks.indexOf(saved), saved);  // avisa a la lista para que redibuje la portada
            }
            closeEditor();
            save(original == null ? "Mazo " + saved.getName() + " creado."
                                  : "Cambios en " + saved.getName() + " guardados.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            showMessage(e.getMessage());
        }
    }

    /** Cancelar: se descartan los cambios del borrador. */
    public void cancelEdit() {
        closeEditor();
    }

    // ---- Métodos internos ----

    /**
     * Copia un mazo al borrador y muestra el editor.
     *
     * @param deck mazo que se edita, o {@code null} para crear uno nuevo
     */
    private void openEditor(Deck deck) {
        deleteMode.set(false);
        editingDeck.set(deck);
        draftName.set(deck == null ? "" : deck.getName());
        draftCards.setAll(deck == null ? List.of() : deck.getCards());
        editing.set(true);
    }

    /** Vacía el borrador y vuelve a la lista de mazos. */
    private void closeEditor() {
        editing.set(false);
        editingDeck.set(null);
        draftName.set("");
        draftCards.clear();
    }

    /**
     * Comparador para el criterio elegido. Las cartas sin ese dato (p. ej. entrenadores en "Tipo" o "Pokédex")
     * van siempre al final, y las que empatan quedan en el orden de la colección.
     *
     * @param option    criterio: {@link #SORT_COLLECTION}, {@link #SORT_POKEDEX}, {@link #SORT_RARITY} o {@link #SORT_TYPE}
     * @param ascending {@code true} de menor a mayor
     * @return el comparador
     */
    private Comparator<Card> comparator(String option, boolean ascending) {
        ToIntFunction<Card> rank = switch (option == null ? SORT_COLLECTION : option) {
            case SORT_POKEDEX -> c -> c.getDexId().isEmpty() ? NO_VALUE : c.getDexId().get(0);
            case SORT_RARITY -> c -> rankIn(RARITY_ORDER, c.getRarity());
            case SORT_TYPE -> c -> c.getTypes().isEmpty() ? NO_VALUE : rankIn(TYPE_ORDER, c.getTypes().get(0));
            default -> this::collectionPosition;
        };
        Comparator<Card> byValue = Comparator.comparingInt(rank);
        if (!ascending) {
            byValue = byValue.reversed();
        }
        Comparator<Card> byCollection = Comparator.comparingInt(this::collectionPosition);
        return Comparator.<Card, Boolean>comparing(c -> rank.applyAsInt(c) == NO_VALUE)   // sin dato: al final
                .thenComparing(byValue)
                .thenComparing(byCollection);
    }

    /**
     * Posición de una carta en la colección.
     *
     * @param card la carta
     * @return su posición, o un valor muy alto si no se conoce
     */
    private int collectionPosition(Card card) {
        return collectionIndex.getOrDefault(card.getId(), NO_VALUE - 1);
    }

    /**
     * Posición de un valor en una lista de orden.
     *
     * @param order lista con los valores ordenados
     * @param value valor que se busca
     * @return su posición, o {@link #NO_VALUE} si no está
     */
    private static int rankIn(List<String> order, String value) {
        int i = value == null ? -1 : order.indexOf(value);
        return i < 0 ? NO_VALUE : i;
    }

    /**
     * Muestra un aviso. Se vacía antes para que un aviso repetido (p. ej. pulsar dos veces sin mazo)
     * también se vuelva a notar y reinicie el tiempo que se ve.
     *
     * @param text texto del aviso
     */
    private void showMessage(String text) {
        message.set("");
        message.set(text);
    }

    /**
     * Guarda los mazos en disco y muestra un aviso. Si falla la escritura, el
     * cambio se queda en memoria y se muestra un mensaje de error.
     *
     * @param successMessage aviso que se muestra si se guarda bien
     */
    private void save(String successMessage) {
        try {
            deckRepository.save(registry.getAll());
            showMessage(successMessage);
        } catch (RuntimeException e) {
            showMessage("Error: no se pudo guardar (" + e.getMessage() + "). El cambio solo está en memoria.");
        }
    }

    /**
     * Ejecuta una tarea en un hilo demonio, que no impide cerrar la aplicación.
     *
     * @param task tarea que se ejecuta
     */
    private static void runInBackground(Task<?> task) {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Texto de un error para mostrárselo al usuario.
     *
     * @param t el error
     * @return el mensaje de la causa, o "error desconocido"
     */
    private static String errorText(Throwable t) {
        if (t == null) {
            return "error desconocido";
        }
        Throwable root = t.getCause() != null ? t.getCause() : t;
        return String.valueOf(root.getMessage());
    }

    /**
     * Pasa un texto a minúsculas y sin tildes, para que "pikachu" encuentre "Pikáchu".
     *
     * @param s texto original; puede ser {@code null}
     * @return el texto normalizado
     */
    private static String normalize(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }

    // ---- Getters: lo único a lo que pueden acceder las vistas ----

    /**
     * Criterios del desplegable "Ordenar por".
     *
     * @return la lista de criterios
     */
    public ObservableList<String> getSortOptions() { return sortOptions; }

    /**
     * Mazos que muestra la lista de mazos. Se actualiza sola al crear, editar o borrar.
     *
     * @return la lista de mazos; no se debe modificar desde la vista
     */
    public ObservableList<Deck> getDecks() { return decks; }

    /**
     * Cartas del borrador del editor de mazos.
     *
     * @return la lista de cartas; para cambiarla usa {@link #addToDraft(Card)} y {@link #removeFromDraft(Card)}
     */
    public ObservableList<Card> getDraftCards() { return draftCards; }

    /**
     * Cartas que deben verse en las rejillas: las que pasan la búsqueda, ya ordenadas.
     *
     * @return la lista de cartas visibles
     */
    public ObservableList<Card> getShownCards() { return shownCards; }

    /**
     * Texto del buscador. Las vistas lo enlazan en las dos direcciones.
     *
     * @return la propiedad
     */
    public StringProperty searchFieldProperty() { return searchField; }

    /**
     * Criterio de orden elegido. Las vistas lo enlazan en las dos direcciones.
     *
     * @return la propiedad
     */
    public StringProperty sortOptionProperty() { return sortOption; }

    /**
     * Flecha del botón de orden.
     *
     * @return el binding: "↑" ascendente o "↓" descendente
     */
    public StringBinding sortArrowBinding() { return sortArrow; }

    /**
     * Texto de ayuda y accesible del botón de orden.
     *
     * @return el binding
     */
    public StringBinding sortDirectionTextBinding() { return sortDirectionText; }

    /**
     * Texto del panel de detalle cuando no hay ficha que mostrar.
     *
     * @return la propiedad; vacía cuando se muestra la ficha
     */
    public StringProperty cardDetailProperty() { return cardDetail; }

    /**
     * Carta completa seleccionada, para dibujar su ficha.
     *
     * @return la propiedad; {@code null} mientras se carga o si hubo un error
     */
    public ObjectProperty<Card> detailCardProperty() { return detailCard; }

    /**
     * URL de la imagen grande de la carta seleccionada.
     *
     * @return la propiedad
     */
    public StringProperty cardImageUrlProperty() { return cardImageUrl; }

    /**
     * Modo borrar de la lista de mazos: si está activo, pulsar un mazo lo borra.
     *
     * @return la propiedad
     */
    public BooleanProperty deleteModeProperty() { return deleteMode; }

    /**
     * Indica si se está viendo el editor de mazos ({@code true}) o la lista ({@code false}).
     *
     * @return la propiedad
     */
    public BooleanProperty editingProperty() { return editing; }

    /**
     * Nombre del mazo en el borrador. Las vistas lo enlazan en las dos direcciones.
     *
     * @return la propiedad
     */
    public StringProperty draftNameProperty() { return draftName; }

    /**
     * Aviso para el usuario. La vista lo muestra unos segundos y luego llama a {@link #clearMessage()}.
     *
     * @return la propiedad; vacía si no hay aviso
     */
    public StringProperty messageProperty() { return message; }

    /**
     * Contador de cartas del borrador, por ejemplo "12/20".
     *
     * @return el binding
     */
    public StringBinding deckCountTextBinding() { return deckCountText; }
}
