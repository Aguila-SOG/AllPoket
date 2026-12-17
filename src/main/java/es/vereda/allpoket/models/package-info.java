/**
 * Modelo: los datos de las cartas y los mazos, y las reglas de los mazos.
 * <p>
 * Las clases de cartas ({@link es.vereda.allpoket.models.Card},
 * {@link es.vereda.allpoket.models.Attack}, {@link es.vereda.allpoket.models.Ability},
 * {@link es.vereda.allpoket.models.CardSet}) tienen los mismos nombres de
 * atributos que el JSON de TCGdex, para que Gson las rellene solo.
 * <p>
 * Las reglas del juego están en {@link es.vereda.allpoket.models.Deck} (máximo de
 * cartas y de copias) y {@link es.vereda.allpoket.models.DeckRegistry} (nombres
 * obligatorios y sin repetir). Ninguna clase de este paquete sabe nada de
 * JavaFX ni de ficheros.
 */
package es.vereda.allpoket.models;
