package es.vereda.allpoket.views;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Abre la documentación de la aplicación (el sitio MkDocs de la carpeta
 * {@code site/}) en el navegador del sistema.
 * <p>
 * Maven copia {@code site/} dentro de las clases compiladas, en la carpeta
 * {@code ayuda} (ver {@code pom.xml}), así que la ayuda va siempre con la
 * aplicación y funciona sin Internet. La carpeta se busca, por este orden:
 * <ol>
 *   <li>en el classpath, {@code /ayuda/index.html}. Si la aplicación se ejecuta
 *       desde un {@code .jar}, la ayuda se extrae antes a {@code ~/.allpoket/ayuda};</li>
 *   <li>en la carpeta {@code site/} del directorio desde el que se ejecuta.</li>
 * </ol>
 * <p>
 * Los navegadores pierden el ancla ({@code #seccion}) cuando el sistema
 * operativo les pasa una dirección {@code file:}. Para que F1 lleve al
 * apartado correcto, se abre un pequeño HTML intermedio
 * ({@code ~/.allpoket/abrir-ayuda.html}) que redirige a la página con su ancla.
 *
 * @author Sergi
 * @version 1.0
 * @see es.vereda.allpoket.controllers.MainController
 */
public final class HelpBrowser {

    /** Página de inicio de la documentación. */
    public static final String HOME = "index.html";
    /** Guía rápida. */
    public static final String QUICK_GUIDE = "guia-rapida.html";
    /** Manual de usuario completo. */
    public static final String MANUAL = "manual-usuario.html";
    /** Apartado del manual de la pantalla Inicio. */
    public static final String MANUAL_HOME = "manual-usuario.html#inicio";
    /** Apartado del manual de la pantalla Cartas. */
    public static final String MANUAL_CARDS = "manual-usuario.html#cartas";
    /** Apartado del manual de la lista de mazos. */
    public static final String MANUAL_DECK_LIST = "manual-usuario.html#mazos-lista-de-mazos";
    /** Apartado del manual del editor de mazos. */
    public static final String MANUAL_DECK_EDITOR = "manual-usuario.html#mazos-editor";
    /** Preguntas frecuentes. */
    public static final String FAQ = "faq.html";
    /** Instalación. */
    public static final String INSTALLATION = "instalacion.html";
    /** Referencia API (Javadoc). */
    public static final String API = "apidocs/index.html";

    /** Carpeta de la ayuda dentro del classpath. */
    private static final String RESOURCE = "/ayuda/index.html";
    /** Carpeta de datos de la aplicación. */
    private static final Path DATA_FOLDER = Path.of(System.getProperty("user.home"), ".allpoket");

    /** Abre una dirección en el navegador del sistema (en la aplicación, {@code HostServices::showDocument}). */
    private final Consumer<String> browser;
    /** Carpeta del sitio ya localizada, o {@code null} si todavía no se ha buscado. */
    private Path siteFolder;

    /**
     * Crea el lanzador de la ayuda.
     *
     * @param browser acción que abre una dirección en el navegador; en la
     *                aplicación es {@code getHostServices()::showDocument}, y en
     *                las pruebas puede ser cualquier otra cosa
     */
    public HelpBrowser(Consumer<String> browser) {
        this.browser = browser;
    }

    /**
     * Abre una página de la documentación en el navegador.
     *
     * @param page página relativa a la carpeta del sitio, con o sin ancla,
     *             por ejemplo {@link #MANUAL_CARDS}
     * @throws IllegalStateException si no se encuentra la documentación
     * @throws UncheckedIOException  si no se puede preparar la página
     */
    public void open(String page) {
        int hash = page.indexOf('#');
        String file = hash < 0 ? page : page.substring(0, hash);
        String anchor = hash < 0 ? "" : page.substring(hash);
        Path target = site().resolve(file);
        if (!Files.exists(target)) {
            throw new IllegalStateException("No se encuentra la página de ayuda " + file);
        }
        String url = target.toUri() + anchor;
        browser.accept(anchor.isEmpty() ? url : redirectTo(url).toUri().toString());
    }

    /**
     * HTML intermedio que redirige a la dirección indicada, conservando el ancla.
     *
     * @param url dirección {@code file:} con ancla
     * @return la ruta del HTML intermedio
     */
    private static Path redirectTo(String url) {
        String html = """
                <!DOCTYPE html>
                <html lang="es"><head><meta charset="utf-8">
                <meta http-equiv="refresh" content="0; url=%1$s">
                <title>Abriendo la ayuda…</title></head>
                <body><script>location.replace("%1$s");</script>
                <a href="%1$s">Abrir la ayuda de AllPoket</a></body></html>
                """.formatted(url.replace("\"", "%22"));
        try {
            Files.createDirectories(DATA_FOLDER);
            Path file = DATA_FOLDER.resolve("abrir-ayuda.html");
            Files.writeString(file, html);
            return file;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Localiza la carpeta del sitio la primera vez y la recuerda.
     *
     * @return la carpeta que contiene {@code index.html}
     * @throws IllegalStateException si no se encuentra la documentación
     */
    private Path site() {
        if (siteFolder == null) {
            siteFolder = findSite();
        }
        return siteFolder;
    }

    /**
     * Busca la documentación en el classpath y, si no está, en {@code ./site}.
     *
     * @return la carpeta que contiene {@code index.html}
     * @throws IllegalStateException si no se encuentra en ningún sitio
     */
    private static Path findSite() {
        URL resource = HelpBrowser.class.getResource(RESOURCE);
        try {
            if (resource != null && "file".equals(resource.getProtocol())) {
                return Path.of(resource.toURI()).getParent();   // ejecutando desde target/classes
            }
            if (resource != null && "jar".equals(resource.getProtocol())) {
                return extractFromJar(resource.toURI());
            }
        } catch (URISyntaxException | IOException e) {
            // se intenta con ./site
        }
        Path local = Path.of("site");
        if (Files.exists(local.resolve(HOME))) {
            return local.toAbsolutePath();
        }
        throw new IllegalStateException(
                "No se encuentra la documentación. Genera el sitio con \"mkdocs build\" y vuelve a compilar.");
    }

    /**
     * Copia la carpeta {@code ayuda} del {@code .jar} a {@code ~/.allpoket/ayuda},
     * porque el navegador no puede abrir páginas dentro de un {@code .jar}.
     *
     * @param indexUri dirección {@code jar:} del {@code index.html} de la ayuda
     * @return la carpeta extraída
     * @throws IOException si no se puede leer el {@code .jar} o escribir en disco
     */
    private static Path extractFromJar(URI indexUri) throws IOException {
        Path destination = DATA_FOLDER.resolve("ayuda");
        try (FileSystem jar = FileSystems.newFileSystem(indexUri, Map.of());
             Stream<Path> files = Files.walk(jar.getPath("/ayuda"))) {
            for (Path source : (Iterable<Path>) files::iterator) {
                Path target = destination.resolve(jar.getPath("/ayuda").relativize(source).toString());
                if (Files.isDirectory(source)) {
                    Files.createDirectories(target);
                } else {
                    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        return destination;
    }
}
