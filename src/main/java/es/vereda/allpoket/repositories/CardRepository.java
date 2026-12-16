package es.vereda.allpoket.repositories;

import es.vereda.allpoket.models.Card;

import java.util.List;

/**
 * Origen de las cartas de Pokémon TCG Pocket.
 * <p>
 * El ViewModel solo conoce esta interfaz, no de dónde salen las cartas. Hay
 * dos implementaciones que se encadenan en {@link es.vereda.allpoket.App}:
 * <ul>
 *   <li>{@link TcgdexCardRepository}: las descarga de la API de TCGdex.</li>
 *   <li>{@link CachedCardRepository}: guarda una copia en disco y solo llama
 *       a la API la primera vez.</li>
 * </ul>
 * Los métodos pueden tardar (red, disco), así que se llaman desde un hilo en
 * segundo plano.
 *
 * @author Sergi
 * @version 1.0
 */
public interface CardRepository {

    /**
     * Devuelve todas las cartas de Pocket, completas (con rareza, tipos, ataques...),
     * en el orden de la colección.
     *
     * @return todas las cartas
     * @throws java.io.UncheckedIOException si no se pueden obtener (sin conexión, error de la API...)
     */
    List<Card> loadAll();

    /**
     * Devuelve una carta completa.
     *
     * @param id identificador de la carta, por ejemplo {@code "A1-001"}
     * @return la carta completa
     * @throws java.io.UncheckedIOException si no se puede obtener
     */
    Card loadDetail(String id);
}
