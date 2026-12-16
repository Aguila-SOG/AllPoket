package es.vereda.allpoket.repositories;

import es.vereda.allpoket.models.Card;

import java.util.List;

public interface CardRepository {
    /** Todas las cartas de Pocket, completas (con rareza, tipos, ataques...). */
    List<Card> loadAll();

    /** Una carta completa, p. ej. "A1-001". */
    Card loadDetail(String id);
}
