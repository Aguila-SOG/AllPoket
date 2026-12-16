package es.vereda.allpoket.repositories;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import es.vereda.allpoket.models.Deck;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Guarda los mazos en ~/.allpoket/mazos.json */
public class JsonDeckRepository implements DeckRepository {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;

    public JsonDeckRepository(Path file) {
        this.file = file;
    }

    public static Path defaultFile() {
        return Path.of(System.getProperty("user.home"), ".allpoket", "mazos.json");
    }

    @Override
    public List<Deck> load() {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            Deck[] data = GSON.fromJson(Files.readString(file), Deck[].class);
            return data == null ? List.of() : List.of(data);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (JsonParseException e) {
            throw new UncheckedIOException(new IOException("El fichero " + file + " no es un JSON válido", e));
        }
    }

    @Override
    public void save(List<Deck> decks) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, GSON.toJson(decks));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
