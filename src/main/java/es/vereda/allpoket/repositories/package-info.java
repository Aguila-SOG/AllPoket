/**
 * Acceso a datos: de dónde salen las cartas y dónde se guardan los mazos.
 * <p>
 * El ViewModel solo conoce las interfaces
 * {@link es.vereda.allpoket.repositories.CardRepository} y
 * {@link es.vereda.allpoket.repositories.DeckRepository}; las implementaciones
 * se eligen en {@link es.vereda.allpoket.App}:
 * <ul>
 *   <li>{@link es.vereda.allpoket.repositories.TcgdexCardRepository}: descarga las cartas de la API.</li>
 *   <li>{@link es.vereda.allpoket.repositories.CachedCardRepository}: guarda una copia en
 *       {@code ~/.allpoket/cache} para no descargarlas cada vez.</li>
 *   <li>{@link es.vereda.allpoket.repositories.JsonDeckRepository}: guarda los mazos en
 *       {@code ~/.allpoket/mazos.json}.</li>
 * </ul>
 */
package es.vereda.allpoket.repositories;
