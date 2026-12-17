package es.vereda.allpoket.models;

import java.util.ArrayList;
import java.util.List;

/**
 * La lista de todos los mazos del usuario y su regla: el nombre de un mazo es
 * obligatorio y no se puede repetir (sin distinguir mayúsculas y minúsculas).
 * <p>
 * Es la única clase que puede renombrar un {@link Deck}. No sabe nada de
 * ficheros: cargar y guardar lo hace
 * {@link es.vereda.allpoket.repositories.DeckRepository}.
 *
 * @author Sergi
 * @version 1.0
 * @see Deck
 */
public class DeckRegistry {

    /** Los mazos, en el orden en que se crearon. */
    private final List<Deck> decks = new ArrayList<>();

    /**
     * Sustituye todos los mazos por los de la lista. Se usa al arrancar, con
     * los mazos leídos del disco.
     *
     * @param initialList mazos iniciales
     */
    public void load(List<Deck> initialList) {
        decks.clear();
        decks.addAll(initialList);
    }

    /**
     * Guarda el resultado del editor de mazos: crea un mazo nuevo o actualiza
     * el que se estaba editando.
     * <p>
     * Comprueba todas las reglas antes de tocar nada: si alguna falla, la
     * lista de mazos queda como estaba.
     *
     * @param original el mazo que se estaba editando, o {@code null} si es un mazo nuevo
     * @param name     nombre escrito por el usuario; se le quitan los espacios de los extremos
     * @param cards    cartas del borrador
     * @return el mazo guardado (el mismo objeto que {@code original} si se estaba editando)
     * @throws IllegalArgumentException si el nombre está vacío o repetido
     * @throws IllegalStateException    si las cartas no cumplen las reglas del mazo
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

    /**
     * Comprueba el nombre de un mazo. Es obligatorio y no puede coincidir con
     * el de OTRO mazo (sin mirar mayúsculas).
     *
     * @param name   nombre escrito por el usuario
     * @param ignore mazo que se está editando, que sí puede conservar su nombre; {@code null} si es nuevo
     * @return el nombre sin espacios en los extremos
     * @throws IllegalArgumentException si el nombre está vacío o ya existe
     */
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

    /**
     * Elimina un mazo.
     *
     * @param deck mazo que se quiere eliminar
     * @return {@code true} si estaba en la lista y se ha eliminado
     */
    public boolean remove(Deck deck) {
        return decks.remove(deck);
    }

    /**
     * Devuelve todos los mazos.
     *
     * @return una copia no modificable de la lista de mazos
     */
    public List<Deck> getAll() {
        return List.copyOf(decks);
    }
}
