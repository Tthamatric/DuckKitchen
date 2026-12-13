package duckkitchen;

import javafx.application.Application;

/**
 * Entry point of the jar. It does not extend {@link Application} on purpose: the Java launcher
 * refuses to start an Application subclass when JavaFX is on the classpath instead of the module
 * path.
 */
public final class Launcher {

    private Launcher() {
    }

    /**
     * Starts the game.
     *
     * @param args command line arguments, passed on to JavaFX
     */
    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
