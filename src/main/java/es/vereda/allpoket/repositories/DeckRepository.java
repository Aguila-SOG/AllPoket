package es.vereda.allpoket.repositories;

import es.vereda.allpoket.models.Deck;

import java.util.List;

public interface DeckRepository {
    List<Deck> load();
    void save(List<Deck> decks);
}
