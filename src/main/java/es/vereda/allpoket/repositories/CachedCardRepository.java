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
 * Caché en disco de las cartas: envuelve a otro {@link CardRepository} (la API)
 * y guarda una copia de lo que descarga.
 * <ul>
 *   <li>Todas las cartas COMPLETAS (con rareza, tipos, Pokédex...) se descargan
 *       UNA vez y después se cargan siempre desde disco ({@code cartas-v3.json}).
 *       El detalle de una carta sale de esa misma lista.</li>
 *   <li>Si una carta no está en la lista, su detalle se guarda aparte en la
 *       carpeta {@code detalle-v3}.</li>
 *   <li>Las imágenes no las guarda esta clase, sino
 *       {@link es.vereda.allpoket.views.ImageCache} en {@code ~/.allpoket/cache/imagenes}.</li>
 * </ul>
 * Para forzar una actualización (por ejemplo, cuando salga una expansión
 * nueva), hay que borrar la carpeta {@code ~/.allpoket/cache}.
 * <p>
 * No poder escribir la caché no es un error: la aplicación sigue funcionando,
 * solo que volverá a descargar las cartas la próxima vez.
 *
 * @author Sergi
 * @version 1.0
 * @see TcgdexCardRepository
 */
public class CachedCardRepository implements CardRepository {

    /** Conversor JSON compartido. */
    private static final Gson GSON = new Gson();
    /** Si cambian los datos que se guardan de cada carta, se cambia el nombre y todo se descarga de nuevo. */
    private static final String LIST_FILE = "cartas-v3.json";

    /** Repositorio del que se descargan las cartas cuando no están en disco (la API). */
    private final CardRepository source;
    /** Carpeta de la caché, normalmente {@link #defaultFolder()}. */
    private final Path folder;
    /** Las cartas ya cargadas, por id, para que loadDetail no tenga que ir ni al disco ni a la API. */
    private final Map<String, Card> byId = new ConcurrentHashMap<>();

    /**
     * Crea la caché.
     *
     * @param source repositorio que se usa cuando una carta no está en disco,
     *               normalmente un {@link TcgdexCardRepository}
     * @param folder carpeta donde se guarda la caché; se crea si no existe
     */
    public CachedCardRepository(CardRepository source, Path folder) {
        this.source = source;
        this.folder = folder;
    }

    /**
     * Carpeta de caché que usa la aplicación.
     *
     * @return la ruta {@code ~/.allpoket/cache}
     */
    public static Path defaultFolder() {
        return Path.of(System.getProperty("user.home"), ".allpoket", "cache");
    }

    /**
     * {@inheritDoc}
     * <p>
     * La primera vez (o si la caché se ha borrado, está dañada o es de una
     * versión anterior) las descarga todas de {@code source} y las guarda en
     * {@code cartas-v3.json}. Las demás veces las lee del disco. Además borra
     * los ficheros de caché de versiones antiguas.
     */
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

    /**
     * {@inheritDoc}
     * <p>
     * Busca la carta, por este orden: en memoria (cartas cargadas con
     * {@link #loadAll()}), en la carpeta {@code detalle-v3} y, por último, en
     * {@code source}. Lo que descarga lo guarda en disco.
     */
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

    /**
     * Lee una lista de cartas guardada en disco.
     *
     * @param file fichero JSON
     * @return las cartas, o una lista vacía si el fichero no existe o está dañado
     */
    private List<Card> readList(Path file) {
        try {
            Card[] data = GSON.fromJson(Files.readString(file), Card[].class);
            return data == null ? List.of() : List.of(data);
        } catch (IOException | RuntimeException e) {
            return List.of();
        }
    }

    /**
     * Borra un fichero si existe, sin avisar si falla.
     *
     * @param file fichero que se borra
     */
    private static void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
        }
    }

    /**
     * Escribe un fichero de la caché. No poder escribir la caché no es un
     * error: solo significa que no se reutilizará.
     *
     * @param file fichero de destino
     * @param json contenido
     */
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
