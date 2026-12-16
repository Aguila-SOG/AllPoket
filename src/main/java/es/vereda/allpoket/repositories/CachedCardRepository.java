package es.vereda.allpoket.repositories;

import com.google.gson.Gson;
import es.vereda.allpoket.models.Card;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Envuelve a otro CardRepository (la API) y guarda una copia en disco:
 *   - todas las cartas COMPLETAS (con rareza, tipos, Pokédex...): se descargan UNA vez y después
 *     se cargan siempre desde disco (cartas-v3.json). El detalle de una carta sale de esa misma lista.
 *   - las imágenes las guarda ImageCache en ~/.allpoket/cache/imagenes
 * Para forzar una actualización (p. ej. cuando salga un set nuevo), borra la carpeta ~/.allpoket/cache
 */
public class CachedCardRepository implements CardRepository {

    private static final Gson GSON = new Gson();
    /** Si cambian los datos que se guardan de cada carta, se cambia el nombre y todo se descarga de nuevo. */
    private static final String LIST_FILE = "cartas-v3.json";

    private final CardRepository source;
    private final Path folder;
    /** Las cartas ya cargadas, por id, para que loadDetail no tenga que ir ni al disco ni a la API. */
    private final Map<String, Card> byId = new ConcurrentHashMap<>();

    public CachedCardRepository(CardRepository source, Path folder) {
        this.source = source;
        this.folder = folder;
    }

    public static Path defaultFolder() {
        return Path.of(System.getProperty("user.home"), ".allpoket", "cache");
    }

    @Override
    public List<Card> loadAll() {
        Path file = folder.resolve(LIST_FILE);
        deleteQuietly(folder.resolve("cartas.json"));      // cachés antiguas: sin habilidades ni costes...
        deleteQuietly(folder.resolve("cartas-v2.json"));   // ...o sin la expansión
        List<Card> cards = readList(file);
        // Una caché de la versión anterior solo tenía id, nombre e imagen: en ese caso se descarga otra vez.
        if (cards.isEmpty() || !cards.stream().allMatch(Card::isComplete)) {
            cards = source.loadAll();                // primera vez (o caché borrada/dañada): todas de golpe
            write(file, GSON.toJson(cards));
        }
        cards.forEach(card -> byId.put(card.getId(), card));
        return cards;
    }

    @Override
    public Card loadDetail(String id) {
        Card known = byId.get(id);
        if (known != null && known.isComplete()) {
            return known;                            // ya está en memoria (viene de cartas-v3.json)
        }
        Path file = folder.resolve("detalle-v3").resolve(id.replaceAll("[^A-Za-z0-9._-]", "_") + ".json");
        try {
            if (Files.exists(file)) {
                Card cached = GSON.fromJson(Files.readString(file), Card.class);
                if (cached != null) {
                    return cached;
                }
            }
        } catch (IOException | RuntimeException ignored) {
            // archivo de caché dañado: descargamos la carta otra vez
        }
        Card card = source.loadDetail(id);
        write(file, GSON.toJson(card));
        return card;
    }

    private List<Card> readList(Path file) {
        try {
            Card[] data = GSON.fromJson(Files.readString(file), Card[].class);
            return data == null ? List.of() : List.of(data);
        } catch (IOException | RuntimeException e) {
            return List.of();
        }
    }

    private static void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
        }
    }

    /** No poder escribir la caché no es un error: solo significa que no se reutilizará. */
    private void write(Path file, String json) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(tmp, json);            // escribimos aparte y movemos: así nunca queda un archivo a medias
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
        }
    }
}
