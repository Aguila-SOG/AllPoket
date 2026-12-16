package es.vereda.allpoket.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Un mazo de cartas y sus reglas.
 * <p>
 * Las reglas del juego viven aquí, en el modelo, y no en la interfaz:
 * <ul>
 *   <li>Como máximo {@value #MAX_CARDS} cartas.</li>
 *   <li>Como máximo {@value #MAX_COPIES} cartas con el mismo nombre.</li>
 * </ul>
 * Si se intenta romper una regla, {@link #add(Card)} lanza una excepción con
 * un mensaje pensado para mostrárselo al usuario.
 * <p>
 * El nombre solo se puede cambiar desde {@link DeckRegistry}, que es quien
 * comprueba que no se repite.
 *
 * @author Sergi
 * @version 1.0
 * @see DeckRegistry
 */
public class Deck {

    /** Número máximo de cartas de un mazo. */
    public static final int MAX_CARDS = 20;

    /** Número máximo de cartas con el mismo nombre en un mazo. */
    public static final int MAX_COPIES = 2;

    /** Nombre del mazo. */
    private String name;

    /** Cartas del mazo, en el orden en que se añadieron. */
    private List<Card> cards = new ArrayList<>();

    /**
     * Crea un mazo vacío.
     *
     * @param name nombre del mazo; no se comprueba aquí, lo hace {@link DeckRegistry}
     */
    public Deck(String name) {
        this.name = name;
    }

    /**
     * Devuelve el nombre del mazo.
     *
     * @return el nombre
     */
    public String getName() {
        return name;
    }

    /**
     * Devuelve las cartas del mazo.
     *
     * @return una copia no modificable de las cartas; para añadir usa {@link #add(Card)}
     */
    public List<Card> getCards() {
        return List.copyOf(cards);
    }

    /**
     * Añade una carta al mazo si cumple las reglas.
     *
     * @param card carta que se quiere añadir
     * @throws IllegalStateException si el mazo ya tiene {@value #MAX_CARDS} cartas
     *                               o ya tiene {@value #MAX_COPIES} cartas con ese nombre
     */
    public void add(Card card) {
        if (cards.size() >= MAX_CARDS) {
            throw new IllegalStateException("El mazo ya tiene " + MAX_CARDS + " cartas.");
        }
        long copies = cards.stream().filter(c -> c.getName().equals(card.getName())).count();
        if (copies >= MAX_COPIES) {
            throw new IllegalStateException("Solo puedes tener " + MAX_COPIES + " copias de " + card.getName() + ".");
        }
        cards.add(card);
    }

    /**
     * Cambia el nombre del mazo.
     * <p>
     * Solo {@link DeckRegistry} puede renombrar: es quien comprueba que el
     * nombre no se repite. Por eso el método no es público.
     *
     * @param newName nuevo nombre, ya comprobado
     */
    void rename(String newName) {
        this.name = newName;
    }

    /**
     * Sustituye las cartas de este mazo por las de otro.
     * <p>
     * El otro mazo ya ha pasado las reglas al irle añadiendo las cartas, así
     * que no se vuelven a comprobar.
     *
     * @param other mazo del que se copian las cartas
     */
    void replaceCardsWith(Deck other) {
        cards = new ArrayList<>(other.cards);
    }

    /**
     * Texto que muestran las listas.
     *
     * @return el nombre del mazo
     */
    @Override
    public String toString() {
        return name;
    }
}
