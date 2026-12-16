package es.vereda.allpoket.models;

import java.util.ArrayList;
import java.util.List;

/** La lista de mazos y su regla: el nombre es obligatorio y no se puede repetir. */
public class DeckRegistry {

    private final List<Deck> decks = new ArrayList<>();

    public void load(List<Deck> initialList) {
        decks.clear();
        decks.addAll(initialList);
    }

    /**
     * Guarda el resultado del editor de mazos.
     * @param original el mazo que se estaba editando, o null si es un mazo nuevo
     * @return el mazo guardado (el mismo objeto que original si se estaba editando)
     * @throws IllegalArgumentException si el nombre está vacío o repetido
     * @throws IllegalStateException si las cartas no cumplen las reglas del mazo
     */
    public Deck save(Deck original, String name, List<Card> cards) {
        String clean = checkName(name, original);
        Deck checked = new Deck(clean);
        for (Card card : cards) {
            checked.add(card);                       // Deck.add comprueba máximo de cartas y de copias
        }
        if (original == null) {
            decks.add(checked);
            return checked;
        }
        original.rename(clean);
        original.replaceCardsWith(checked);
        return original;
    }

    /** El nombre es obligatorio y no puede coincidir con el de OTRO mazo (sin mirar mayúsculas). */
    private String checkName(String name, Deck ignore) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El mazo necesita un nombre.");
        }
        String clean = name.trim();
        boolean exists = decks.stream().anyMatch(d -> d != ignore && d.getName().equalsIgnoreCase(clean));
        if (exists) {
            throw new IllegalArgumentException("Ya existe un mazo llamado " + clean + ".");
        }
        return clean;
    }

    public boolean remove(Deck deck) {
        return decks.remove(deck);
    }

    public List<Deck> getAll() {
        return List.copyOf(decks);
    }
}
