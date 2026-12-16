package es.vereda.allpoket.repositories;

import es.vereda.allpoket.models.Deck;

import java.util.List;

/**
 * Lugar donde se guardan los mazos del usuario entre una ejecución y otra.
 * <p>
 * La implementación de la aplicación es {@link JsonDeckRepository}, que los
 * guarda en un fichero JSON.
 *
 * @author Sergi
 * @version 1.0
 */
public interface DeckRepository {

    /**
     * Lee los mazos guardados.
     *
     * @return los mazos; una lista vacía si todavía no hay ninguno guardado
     * @throws java.io.UncheckedIOException si existen pero no se pueden leer
     */
    List<Deck> load();

    /**
     * Guarda todos los mazos, sustituyendo los que hubiera.
     *
     * @param decks mazos que se guardan
     * @throws java.io.UncheckedIOException si no se pueden guardar
     */
    void save(List<Deck> decks);
}
