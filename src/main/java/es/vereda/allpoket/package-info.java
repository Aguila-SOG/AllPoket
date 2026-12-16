/**
 * Paquete principal de All Poket: contiene las clases que arrancan la aplicación.
 * <p>
 * La aplicación sigue el patrón MVVM y se reparte en estos paquetes:
 * <ul>
 *   <li>{@link es.vereda.allpoket.models}: los datos y las reglas de los mazos (modelo).</li>
 *   <li>{@link es.vereda.allpoket.repositories}: descarga de cartas de la API de
 *       TCGdex, caché en disco y fichero JSON de los mazos.</li>
 *   <li>{@link es.vereda.allpoket.viewModels}: estado y lógica de las pantallas.</li>
 *   <li>{@link es.vereda.allpoket.controllers}: las vistas (controladores de los FXML).</li>
 *   <li>{@link es.vereda.allpoket.views}: piezas de interfaz que se dibujan por código
 *       (cartas, ficha de detalle) y caché de imágenes.</li>
 * </ul>
 */
package es.vereda.allpoket;
