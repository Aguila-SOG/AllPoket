package es.vereda.allpoket.views;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de la ayuda: que encuentra el sitio y que F1 conserva el ancla del apartado. */
class HelpBrowserTest {

    @Test
    @DisplayName("Una página sin ancla se abre directamente")
    void abrePaginaSinAncla() {
        List<String> opened = new ArrayList<>();
        new HelpBrowser(opened::add).open(HelpBrowser.FAQ);

        assertEquals(1, opened.size());
        assertTrue(opened.get(0).endsWith("/faq.html"), opened.get(0));
        assertTrue(Files.exists(Path.of(URI.create(opened.get(0)))));
    }

    @Test
    @DisplayName("Todas las páginas de ayuda existen en el sitio")
    void todasLasPaginasExisten() {
        HelpBrowser help = new HelpBrowser(url -> { });
        for (String page : List.of(HelpBrowser.HOME, HelpBrowser.QUICK_GUIDE, HelpBrowser.MANUAL,
                HelpBrowser.FAQ, HelpBrowser.INSTALLATION, HelpBrowser.API)) {
            assertDoesNotThrow(() -> help.open(page), page);
        }
    }

    @Test
    @DisplayName("F1 abre una página intermedia que redirige al apartado con su ancla")
    void anclaPorRedireccion() throws Exception {
        List<String> opened = new ArrayList<>();
        new HelpBrowser(opened::add).open(HelpBrowser.MANUAL_CARDS);

        Path redirect = Path.of(URI.create(opened.get(0)));
        String html = Files.readString(redirect);
        assertTrue(html.contains("manual-usuario.html#cartas"), html);
    }

    @Test
    @DisplayName("Las anclas de F1 existen en el manual generado")
    void anclasExisten() throws Exception {
        List<String> opened = new ArrayList<>();
        new HelpBrowser(opened::add).open(HelpBrowser.MANUAL);
        String manual = Files.readString(Path.of(URI.create(opened.get(0))));
        for (String page : List.of(HelpBrowser.MANUAL_HOME, HelpBrowser.MANUAL_CARDS,
                HelpBrowser.MANUAL_DECK_LIST, HelpBrowser.MANUAL_DECK_EDITOR)) {
            String anchor = page.substring(page.indexOf('#') + 1);
            assertTrue(manual.contains("id=\"" + anchor + "\""), anchor);
        }
    }

    @Test
    @DisplayName("Una página que no existe da un error claro")
    void paginaQueNoExiste() {
        HelpBrowser help = new HelpBrowser(url -> { });
        assertThrows(IllegalStateException.class, () -> help.open("no-existe.html"));
    }
}
