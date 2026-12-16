package es.vereda.allpoket.models;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeckTest {
    @Test
    @DisplayName("El mazo creado no tiene nombre")
    void cartaNoId(){
        Deck deck = new Deck("");
        assertNotEquals( 0,deck.getName().trim().length());
    }

    @Test
    @DisplayName("El mazo creado no se a guardado")
    void Guardar(){
        Deck deck = new Deck("");
        assertAll(
        );
    }
}