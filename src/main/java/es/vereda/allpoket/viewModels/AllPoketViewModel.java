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
 * VIEWMODEL compartido por las dos pantallas (Cartas y Mazos).
 * REGLA DE ORO: aquí no se importa nada de javafx.scene (ni Button, ni Label, ni ListView...).
 *
 *   - Las reglas de los mazos viven en el MODELO (Deck, DeckRegistry).
 *   - Hablar con la API y con el disco lo hacen los REPOSITORIOS.
 *   - Esta clase los coordina y expone propiedades a las que se enlazan las vistas.
 */
public class AllPoketViewModel {

    private final DeckRegistry registry;
    private final CardRepository cardRepository;
    private final DeckRepository deckRepository;

    // ---- Cartas (usadas por las dos pantallas) ----
    private final ObservableList<Card> cards = FXCollections.observableArrayList();
    private final FilteredList<Card> filteredCards = new FilteredList<>(cards);
    private final SortedList<Card> sortedCards = new SortedList<>(filteredCards);
    /** Criterios del desplegable "Ordenar por". */
    private final ObservableList<String> sortOptions =
            FXCollections.observableArrayList(SORT_COLLECTION, SORT_POKEDEX, SORT_RARITY, SORT_TYPE);

    private final StringProperty searchField = new SimpleStringProperty("");
    private final StringProperty sortOption = new SimpleStringProperty(SORT_COLLECTION);
    /** true = de menor a mayor (flecha hacia arriba), false = de mayor a menor (flecha hacia abajo). */
    private final BooleanProperty sortAscending = new SimpleBooleanProperty(true);
    /** Posición de cada carta en la colección (por id): sirve para el orden "Colección" y para desempatar. */
    private final Map<String, Integer> collectionIndex = new HashMap<>();
    private final ObjectProperty<Card> selectedCard = new SimpleObjectProperty<>();
    private final StringProperty cardDetail = new SimpleStringProperty("Selecciona una carta");
    /** La carta completa seleccionada (null mientras se carga o si hubo un error: entonces se ve cardDetail). */
    private final ObjectProperty<Card> detailCard = new SimpleObjectProperty<>();
    private final StringProperty cardImageUrl = new SimpleStringProperty();

    // ---- Mazos: pantalla de lista ----
    private final ObservableList<Deck> decks = FXCollections.observableArrayList();
    /** Papelera activada: pulsar un mazo lo borra (tras confirmar) en vez de abrirlo. */
    private final BooleanProperty deleteMode = new SimpleBooleanProperty(false);

    // ---- Mazos: pantalla de edición / creación ----
    /** true = se ve el editor; false = se ve la lista de mazos. */
    private final BooleanProperty editing = new SimpleBooleanProperty(false);
    /** El mazo que se está editando, o null si se está creando uno nuevo. */
    private final ObjectProperty<Deck> editingDeck = new SimpleObjectProperty<>();
    /** Borrador: los cambios no tocan el mazo de verdad hasta pulsar Guardar. */
    private final StringProperty draftName = new SimpleStringProperty("");
    private final ObservableList<Card> draftCards = FXCollections.observableArrayList();

    // ---- Avisos (se muestran en amarillo en la cabecera) ----
    private final StringProperty message = new SimpleStringProperty("");

    // ---- Estado calculado: se recalcula solo cuando cambian sus dependencias ----
    private final StringBinding deckCountText;
    private final StringBinding sortArrow;
    private final StringBinding sortDirectionText;

    // ---- Ordenación ----
    public static final String SORT_COLLECTION = "Colección";
    public static final String SORT_POKEDEX = "Pokédex";
    public static final String SORT_RARITY = "Rareza";
    public static final String SORT_TYPE = "Tipo";

    /** Rarezas de TCG Pocket de menor a mayor (tal y como las devuelve TCGdex en español). */
    private static final List<String> RARITY_ORDER = List.of(
            "Ninguno", "Un Diamante", "Dos Diamantes", "Tres Diamantes", "Cuatro Diamantes",
            "Una Estrella", "Dos Estrellas", "Tres Estrellas", "One Shiny", "Two Shiny", "Corona");
    /** Orden habitual de los tipos de energía. Las cartas sin tipo (entrenadores) van al final. */
    private static final List<String> TYPE_ORDER = List.of(
            "Planta", "Fuego", "Agua", "Rayo", "Psíquico", "Lucha", "Oscura", "Metálica", "Dragón", "Incolora");
    private static final int NO_VALUE = Integer.MAX_VALUE;

    /** Las cartas que se están mostrando: todas las que pasan la búsqueda. */
    private final ObservableList<Card> shownCards = FXCollections.observableArrayList();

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
    /** Descarga la lista de cartas en un hilo en segundo plano para que la ventana no se congele. */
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

    public void clearSearch() {
        searchField.set("");
    }

    /** Pantalla Cartas: el usuario pulsó una carta; la mostramos y pedimos a la API sus datos completos. */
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

    /** Borra un mazo (la vista pide confirmación antes de llamar aquí). */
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

    /** Pulsar un mazo de la lista: se abre en el editor. */
    public void editDeck(Deck deck) {
        openEditor(deck);
    }

    // ---- Mazos: editor (trabaja sobre un borrador) ----

    /** Pulsar una carta del buscador: se añade al borrador si cumple las reglas del mazo. */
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

    /** Pulsar una carta del mazo: se quita del borrador. */
    public void removeFromDraft(Card card) {
        draftCards.remove(card);
    }

    /** Guardar: el borrador pasa al mazo de verdad (o se crea uno nuevo) y se vuelve a la lista. */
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

    private void openEditor(Deck deck) {
        deleteMode.set(false);
        editingDeck.set(deck);
        draftName.set(deck == null ? "" : deck.getName());
        draftCards.setAll(deck == null ? List.of() : deck.getCards());
        editing.set(true);
    }

    private void closeEditor() {
        editing.set(false);
        editingDeck.set(null);
        draftName.set("");
        draftCards.clear();
    }

    /**
     * Comparador para el criterio elegido. Las cartas sin ese dato (p. ej. entrenadores en "Tipo" o "Pokédex")
     * van siempre al final, y las que empatan quedan en el orden de la colección.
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

    private int collectionPosition(Card card) {
        return collectionIndex.getOrDefault(card.getId(), NO_VALUE - 1);
    }

    private static int rankIn(List<String> order, String value) {
        int i = value == null ? -1 : order.indexOf(value);
        return i < 0 ? NO_VALUE : i;
    }

    /**
     * Muestra un aviso. Se vacía antes para que un aviso repetido (p. ej. pulsar dos veces sin mazo)
     * también se vuelva a notar y reinicie el tiempo que se ve.
     */
    private void showMessage(String text) {
        message.set("");
        message.set(text);
    }

    /** Si falla la escritura en disco, el cambio se queda en memoria y se muestra un mensaje. */
    private void save(String successMessage) {
        try {
            deckRepository.save(registry.getAll());
            showMessage(successMessage);
        } catch (RuntimeException e) {
            showMessage("Error: no se pudo guardar (" + e.getMessage() + "). El cambio solo está en memoria.");
        }
    }

    private static void runInBackground(Task<?> task) {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private static String errorText(Throwable t) {
        if (t == null) {
            return "error desconocido";
        }
        Throwable root = t.getCause() != null ? t.getCause() : t;
        return String.valueOf(root.getMessage());
    }

    /** En minúsculas y sin tildes, para que "pikachu" encuentre "Pikáchu". */
    private static String normalize(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }

    // ---- Getters: lo único a lo que pueden acceder las vistas ----
    public ObservableList<String> getSortOptions() { return sortOptions; }
    public ObservableList<Deck> getDecks() { return decks; }
    public ObservableList<Card> getDraftCards() { return draftCards; }
    public ObservableList<Card> getShownCards() { return shownCards; }

    public StringProperty searchFieldProperty() { return searchField; }
    public StringProperty sortOptionProperty() { return sortOption; }
    public StringBinding sortArrowBinding() { return sortArrow; }
    public StringBinding sortDirectionTextBinding() { return sortDirectionText; }
    public StringProperty cardDetailProperty() { return cardDetail; }
    public ObjectProperty<Card> detailCardProperty() { return detailCard; }
    public StringProperty cardImageUrlProperty() { return cardImageUrl; }
    public BooleanProperty deleteModeProperty() { return deleteMode; }
    public BooleanProperty editingProperty() { return editing; }
    public StringProperty draftNameProperty() { return draftName; }
    public StringProperty messageProperty() { return message; }

    public StringBinding deckCountTextBinding() { return deckCountText; }
}
