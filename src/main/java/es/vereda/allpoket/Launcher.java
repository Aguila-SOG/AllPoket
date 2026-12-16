package es.vereda.allpoket;

/**
 * Lanzador que NO extiende {@link javafx.application.Application}: esta es la
 * clase que se ejecuta desde IntelliJ.
 * <p>
 * El proyecto no tiene {@code module-info.java}. En ese caso Java no deja
 * arrancar directamente una clase que extiende {@code Application} (avisa de
 * que faltan los componentes de JavaFX), pero sí una clase normal que después
 * llama a {@link App#main(String[])}.
 *
 * @author Sergi
 * @version 1.0
 */
public class Launcher {

    /**
     * Arranca la aplicación.
     *
     * @param args argumentos de la línea de comandos; se pasan a {@link App}
     */
    public static void main(String[] args) {
        App.main(args);
    }
}
