package es.vereda.allpoket.repositories;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import es.vereda.allpoket.models.Card;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Descarga las cartas de la API pública de
 * <a href="https://tcgdex.dev">TCGdex</a> ({@code https://api.tcgdex.net/v2}).
 * <p>
 * Todas las cartas de Pocket están en la serie {@code "tcgp"}:
 * <table>
 *   <caption>Direcciones de la API que se usan</caption>
 *   <tr><th>Ruta</th><th>Devuelve</th></tr>
 *   <tr><td>{@code /v2/es/series/tcgp}</td><td>lista de expansiones (A1, A1a, A2...)</td></tr>
 *   <tr><td>{@code /v2/es/sets/A1}</td><td>cartas resumidas de una expansión</td></tr>
 *   <tr><td>{@code /v2/es/cards/A1-001}</td><td>una carta completa</td></tr>
 * </table>
 * Las peticiones se hacen en paralelo (hasta {@value #PARALLEL_REQUESTS} a la
 * vez) y se reintentan si la API responde 429 o 5xx o se corta la conexión.
 *
 * @author Sergi
 * @version 1.0
 * @see CachedCardRepository
 */
public class TcgdexCardRepository implements CardRepository {

    /** Dirección base de la API. */
    private static final String BASE = "https://api.tcgdex.net/v2";
    /** Conversor JSON compartido. */
    private static final Gson GSON = new Gson();
    /** Número máximo de intentos de cada petición. */
    private static final int MAX_ATTEMPTS = 5;
    /** Número de peticiones que se hacen a la vez. */
    private static final int PARALLEL_REQUESTS = 12;   // peticiones a la vez: rápido sin saturar la API

    // Clases pequeñas que solo describen la forma del JSON que leemos.
    /** Forma del JSON de una serie: solo interesa su lista de expansiones. */
    private static class SeriesJson {
        /** Expansiones de la serie. */
        List<SetJson> sets;
    }

    /** Forma del JSON de una expansión: su código y sus cartas resumidas. */
    private static class SetJson {
        /** Código de la expansión, por ejemplo {@code "A1"}. */
        String id;
        /** Cartas resumidas (id, nombre e imagen). */
        List<Card> cards;
    }

    /** Idioma de los textos de las cartas, por ejemplo {@code "es"}. */
    private final String language;
    /** Cliente HTTP compartido por todas las peticiones. */
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    /**
     * Crea el repositorio.
     *
     * @param language código del idioma de los textos, por ejemplo {@code "es"}
     */
    public TcgdexCardRepository(String language) {
        this.language = language;
    }

    /**
     * Descarga TODAS las cartas completas de golpe:
     * <ol>
     *   <li>la lista de expansiones,</li>
     *   <li>las cartas de cada expansión (en paralelo),</li>
     *   <li>el detalle de cada carta (en paralelo).</li>
     * </ol>
     * El detalle hace falta para poder ordenar por Pokédex, rareza y tipo.
     * Tarda unos segundos, por eso la aplicación lo guarda en disco con
     * {@link CachedCardRepository}.
     *
     * @return todas las cartas completas, en el orden de la colección
     * @throws java.io.UncheckedIOException si falla alguna petición tras los reintentos
     */
    @Override
    public List<Card> loadAll() {
        SeriesJson series = fromJson(get("series/tcgp"), SeriesJson.class);
        ExecutorService pool = Executors.newFixedThreadPool(PARALLEL_REQUESTS, r -> {
            Thread t = new Thread(r, "tcgdex");
            t.setDaemon(true);
            return t;
        });
        try {
            List<Card> brief = new ArrayList<>();
            for (SetJson set : joinAll(series.sets.stream()
                    .map(set -> CompletableFuture.supplyAsync(
                            () -> fromJson(get("sets/" + set.id), SetJson.class), pool))
                    .toList())) {                    // en orden: así se respeta el de la colección
                if (set.cards != null) {
                    brief.addAll(set.cards);
                }
            }
            return joinAll(brief.stream()
                    .map(card -> CompletableFuture.supplyAsync(() -> loadDetail(card.getId()), pool))
                    .toList());
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Espera a que terminen todas las peticiones y devuelve sus resultados en
     * el mismo orden. Si una falla, cancela las demás.
     *
     * @param requests peticiones en curso
     * @param <T>      tipo del resultado de cada petición
     * @return los resultados, en el orden de {@code requests}
     */
    private static <T> List<T> joinAll(List<CompletableFuture<T>> requests) {
        List<T> results = new ArrayList<>(requests.size());
        try {
            for (CompletableFuture<T> request : requests) {
                results.add(request.join());
            }
        } catch (CompletionException e) {
            requests.forEach(r -> r.cancel(true));
            if (e.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            throw e;
        }
        return results;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Hace una petición a {@code /cards/{id}}.
     */
    @Override
    public Card loadDetail(String id) {
        return fromJson(get("cards/" + id), Card.class);
    }

    /**
     * Hace una petición GET con reintentos: con tantas peticiones, a veces la
     * API responde 429/5xx o se corta la conexión. Espera 1 s, 2 s, 4 s... entre
     * intentos. Los errores 4xx (salvo 429) no se reintentan.
     *
     * @param path ruta relativa al idioma, por ejemplo {@code "cards/A1-001"}
     * @return el cuerpo de la respuesta
     * @throws java.io.UncheckedIOException si no se consigue tras {@value #MAX_ATTEMPTS} intentos
     */
    private String get(String path) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + "/" + language + "/" + path))
                .timeout(Duration.ofSeconds(20)).GET().build();
        IOException last = null;
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            try {
                if (attempt > 0) {
                    Thread.sleep(500L * (1L << attempt));   // 1 s, 2 s, 4 s...
                }
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
                int code = response.statusCode();
                if (code == 200) {
                    return response.body();
                }
                last = new IOException("HTTP " + code + " en " + path);
                if (code != 429 && code < 500) {
                    break;                                  // 404 y similares: reintentar no sirve
                }
            } catch (IOException e) {
                last = e;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new UncheckedIOException(new IOException("Petición interrumpida", e));
            }
        }
        throw new UncheckedIOException(last);
    }

    /**
     * Convierte un texto JSON en un objeto.
     *
     * @param json texto JSON
     * @param type clase del objeto
     * @param <T>  tipo del objeto
     * @return el objeto
     * @throws java.io.UncheckedIOException si el JSON no es válido
     */
    private static <T> T fromJson(String json, Class<T> type) {
        try {
            return GSON.fromJson(json, type);
        } catch (JsonParseException e) {
            throw new UncheckedIOException(new IOException("JSON no válido: " + e.getMessage(), e));
        }
    }
}
