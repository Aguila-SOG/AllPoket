package es.vereda.allpoket.views;

import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Caché de imágenes de cartas en disco ({@code ~/.allpoket/cache/imagenes}).
 * <ul>
 *   <li>Si la imagen ya está en disco, se carga desde el archivo (sin internet).</li>
 *   <li>Si no, se descarga UNA vez, se guarda en disco y se muestra.</li>
 * </ul>
 * Las descargas van en un grupo pequeño de hilos para no saturar la API ni
 * congelar la ventana. Es una clase de utilidades: no se crean objetos de ella.
 *
 * @author Sergi
 * @version 1.0
 * @see es.vereda.allpoket.repositories.CachedCardRepository
 */
public final class ImageCache {

    /** Carpeta donde se guardan las imágenes. */
    private static final Path FOLDER = Path.of(System.getProperty("user.home"), ".allpoket", "cache", "imagenes");
    /** Cliente HTTP compartido; sigue las redirecciones. */
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    /** Hilos de descarga: como mucho 8 imágenes a la vez. */
    private static final ExecutorService DOWNLOADS = Executors.newFixedThreadPool(8, r -> {
        Thread t = new Thread(r, "descarga-imagenes");
        t.setDaemon(true);
        return t;
    });
    /** Descargas en curso: si dos vistas piden la misma imagen, solo se descarga una vez. */
    private static final Map<String, Boolean> IN_PROGRESS = new ConcurrentHashMap<>();

    /** No se crean objetos: todos los métodos son estáticos. */
    private ImageCache() {
    }

    /**
     * Pone en el ImageView la imagen de esa URL, desde disco si ya está
     * guardada. Si hay que descargarla, el ImageView queda vacío hasta que
     * llega; si mientras tanto se le pide otra imagen, la primera se descarta.
     *
     * @param view  donde se muestra la imagen
     * @param url   dirección de la imagen; si es {@code null}, se vacía el ImageView
     * @param width ancho al que se decodifica la imagen (más grande = más nítida)
     */
    public static void load(ImageView view, String url, double width) {
        if (url == null) {
            view.setImage(null);
            return;
        }
        view.setUserData(url);   // para saber si la vista sigue esperando esta imagen al terminar la descarga
        Path file = fileFor(url);
        if (Files.exists(file)) {
            view.setImage(fromFile(file, width));
            return;
        }
        view.setImage(null);
        DOWNLOADS.submit(() -> {
            boolean ok = download(url, file);
            Platform.runLater(() -> {
                if (url.equals(view.getUserData())) {
                    // si no se pudo guardar en disco, al menos la mostramos desde internet
                    view.setImage(ok ? fromFile(file, width) : new Image(url, width, 0, true, true, true));
                }
            });
        });
    }

    /**
     * Crea un ImageView con la imagen (de disco o descargada).
     *
     * @param url            dirección de la imagen
     * @param requestedWidth ancho al que se decodifica la imagen
     * @param fitWidth       ancho con el que se muestra
     * @return el ImageView, que se rellena cuando la imagen está disponible
     */
    public static ImageView view(String url, double requestedWidth, double fitWidth) {
        ImageView view = new ImageView();
        view.setFitWidth(fitWidth);
        view.setPreserveRatio(true);
        load(view, url, requestedWidth);
        return view;
    }

    /**
     * Carga una imagen del disco en segundo plano.
     *
     * @param file  fichero de la imagen
     * @param width ancho al que se decodifica
     * @return la imagen
     */
    private static Image fromFile(Path file, double width) {
        return new Image(file.toUri().toString(), width, 0, true, true, true);
    }

    /**
     * Descarga una imagen a disco. Primero la escribe en un fichero temporal y
     * luego la mueve, para que nunca quede una imagen a medias. Si otro hilo ya
     * la está descargando, espera a que termine.
     *
     * @param url  dirección de la imagen
     * @param file fichero de destino
     * @return {@code true} si la imagen está en disco al terminar
     */
    private static boolean download(String url, Path file) {
        if (Files.exists(file)) {
            return true;
        }
        if (IN_PROGRESS.putIfAbsent(url, Boolean.TRUE) != null) {
            // otra petición ya la está descargando: esperamos a que termine
            while (IN_PROGRESS.containsKey(url)) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            return Files.exists(file);
        }
        try {
            Files.createDirectories(file.getParent());
            Path tmp = Files.createTempFile(file.getParent(), "img", ".part");
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30)).GET().build();
            HttpResponse<Path> response = HTTP.send(request, HttpResponse.BodyHandlers.ofFile(tmp));
            if (response.statusCode() != 200) {
                Files.deleteIfExists(tmp);
                return false;
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            IN_PROGRESS.remove(url);
        }
    }

    /**
     * Nombre del fichero en disco de una URL, por ejemplo
     * {@code ".../es/tcgp/A1/001/low.png"} pasa a {@code "es_tcgp_A1_001_low.png"}.
     *
     * @param url dirección de la imagen
     * @return la ruta del fichero dentro de {@link #FOLDER}
     */
    private static Path fileFor(String url) {
        String name = url.replaceFirst("^https?://[^/]+/", "").replaceAll("[^A-Za-z0-9._-]", "_");
        return FOLDER.resolve(name);
    }
}
