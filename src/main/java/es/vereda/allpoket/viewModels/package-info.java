/**
 * ViewModel: estado y lógica de las pantallas.
 * <p>
 * Hay un solo ViewModel, {@link es.vereda.allpoket.viewModels.AllPoketViewModel},
 * compartido por todas las pantallas, porque Cartas y el editor de mazos
 * comparten la búsqueda y el orden. Expone propiedades observables a las que
 * se enlazan las vistas y no importa nada de {@code javafx.scene}.
 */
package es.vereda.allpoket.viewModels;
