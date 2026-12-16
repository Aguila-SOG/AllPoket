package es.vereda.allpoket.models;

import java.util.ArrayList;
import java.util.List;

/** Un mazo y sus reglas: como máximo 20 cartas y como máximo 2 cartas con el mismo nombre. */
public class Deck {
    public static final int MAX_CARDS = 20;
    public static final int MAX_COPIES = 2;

    private String name;
    private List<Card> cards = new ArrayList<>();

    public Deck(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Card> getCards() {
        return List.copyOf(cards);
    }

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

    /** Solo DeckRegistry puede renombrar: es quien comprueba que el nombre no se repite. */
    void rename(String newName) {
        this.name = newName;
    }

    /** Copia las cartas de otro mazo (que ya ha pasado las reglas al irlas añadiendo). */
    void replaceCardsWith(Deck other) {
        cards = new ArrayList<>(other.cards);
    }

    @Override
    public String toString() {
        return name;
    }
}
