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
 * Lee la API de TCGdex. Todas las cartas de Pocket están en la serie "tcgp":
 *   /v2/es/series/tcgp   -> lista de sets (A1, A1a, A2...)
 *   /v2/es/sets/A1       -> cartas de un set
 *   /v2/es/cards/A1-001  -> una carta completa
 */
public class TcgdexCardRepository implements CardRepository {

    private static final String BASE = "https://api.tcgdex.net/v2";
    private static final Gson GSON = new Gson();
    private static final int MAX_ATTEMPTS = 5;
    private static final int PARALLEL_REQUESTS = 12;   // peticiones a la vez: rápido sin saturar la API

    // Clases pequeñas que solo describen la forma del JSON que leemos.
    private static class SeriesJson { List<SetJson> sets; }
    private static class SetJson { String id; List<Card> cards; }

    private final String language;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public TcgdexCardRepository(String language) {
        this.language = language;
    }

    /**
     * Descarga TODAS las cartas completas de golpe:
     *   1) la lista de sets, 2) las cartas de cada set (en paralelo), 3) el detalle de cada carta (en paralelo).
     * El detalle hace falta para poder ordenar por Pokédex, rareza y tipo.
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

    @Override
    public Card loadDetail(String id) {
        return fromJson(get("cards/" + id), Card.class);
    }

    /** GET con reintentos: con tantas peticiones a veces la API responde 429/5xx o se corta la conexión. */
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

    private static <T> T fromJson(String json, Class<T> type) {
        try {
            return GSON.fromJson(json, type);
        } catch (JsonParseException e) {
            throw new UncheckedIOException(new IOException("JSON no válido: " + e.getMessage(), e));
        }
    }
}
