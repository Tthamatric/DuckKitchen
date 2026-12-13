package duckkitchen.ui.art;

import duckkitchen.ui.core.PixelText;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/** What the little places of the sunken town say when the hook comes near. */
public final class Landmarks {

    /** How near the hook has to come to be noticed. */
    private static final double NEAR = 250;
    /** About how tall a little place stands, in world pixels. */
    private static final double TALL = 150;

    private Landmarks() {
    }

    private enum Spot {
        /** A hermit crab keeps house in a conch. */
        CONCH(260, 524, "HI HI!"),
        /** The statue of the first duck chef. */
        IDOL(1760, 804, "QUACK!"),
        /** Little fish live among the anemones. */
        ANEMONE(1295, 1014, "PEEK!"),
        /** A clam that opens round its pearl. */
        CLAM(1730, 1454, "SHINY!"),
        /** Warm chimneys that never stop bubbling. */
        VENTS(190, 2154, "BLOOP!"),
        /** A castle grown out of coral. */
        CASTLE(670, 2454, "WELCOME!"),
        /** A tree hung with jellyfish lamps. */
        JELLY(210, 3104, "GLOW~"),
        /** Treasure from a wreck. */
        CHEST(1710, 3354, "TREASURE!");

        private final int x;
        private final int bottom;
        private final String words;

        Spot(int x, int bottom, String words) {
            this.x = x;
            this.bottom = bottom;
            this.words = words;
        }
    }

    /**
     * Draws the greetings in world coordinates.
     *
     * @param deep true in the Glowing Deep, where mushrooms stand in place of the conch
     * @param time seconds since the dive began
     * @param hookX where the hook is
     * @param hookY where the hook is
     */
    public static void draw(GraphicsContext g, boolean deep, double time, double hookX, double hookY) {
        for (Spot spot : Spot.values()) {
            if (!(deep && spot == Spot.CONCH) && Math.hypot(hookX - spot.x, hookY - (spot.bottom - TALL / 2)) < NEAR) {
                speech(g, spot.words, spot.x, spot.bottom - TALL - 16 + Math.round(Math.sin(time * 5)) * 4);
            }
        }
    }

    private static void speech(GraphicsContext g, String words, double x, double y) {
        double wide = PixelText.lineWidth(words, 2) + 20;
        g.setFill(Color.web("#241830"));
        g.fillRect(x - wide / 2 - 3, y - 19, wide + 6, 30);
        g.fillRect(x - 6, y + 11, 12, 8);
        g.setFill(Color.web("#fff8e8"));
        g.fillRect(x - wide / 2, y - 16, wide, 24);
        g.fillRect(x - 3, y + 8, 6, 7);
        g.setFill(Color.web("#241830"));
        PixelText.line(g, words, x, y + 3, 2, Color.web("#241830"), TextAlignment.CENTER);
    }
}
