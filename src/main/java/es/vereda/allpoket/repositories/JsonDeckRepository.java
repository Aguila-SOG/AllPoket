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

/**
 * Guarda los mazos en un fichero JSON, por defecto {@code ~/.allpoket/mazos.json}.
 * <p>
 * Usa Gson con formato legible (con sangría), así que el fichero se puede
 * abrir con cualquier editor de texto. Cada mazo se guarda con su nombre y sus
 * cartas completas.
 *
 * @author Sergi
 * @version 1.0
 * @see DeckRepository
 */
public class JsonDeckRepository implements DeckRepository {

    /** Conversor JSON con sangría para que el fichero sea fácil de leer. */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Fichero donde se leen y guardan los mazos. */
    private final Path file;

    /**
     * Crea el repositorio.
     *
     * @param file fichero JSON de los mazos; no hace falta que exista
     */
    public JsonDeckRepository(Path file) {
        this.file = file;
    }

    /**
     * Fichero que usa la aplicación: {@code mazos.json} dentro de la carpeta
     * {@code .allpoket} del usuario.
     *
     * @return la ruta {@code ~/.allpoket/mazos.json}
     */
    public static Path defaultFile() {
        return Path.of(System.getProperty("user.home"), ".allpoket", "mazos.json");
    }

    /**
     * {@inheritDoc}
     * <p>
     * Si el fichero no existe (primera vez que se abre la aplicación),
     * devuelve una lista vacía.
     *
     * @throws java.io.UncheckedIOException si el fichero no se puede leer o no es un JSON válido
     */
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

    /**
     * {@inheritDoc}
     * <p>
     * Crea la carpeta {@code .allpoket} si no existe.
     *
     * @throws java.io.UncheckedIOException si no se puede escribir el fichero
     */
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
