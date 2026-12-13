package duckkitchen.ui.art;

import duckkitchen.logic.game.GameClock;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.HashMap;
import java.util.Map;

/** Sea turtles that swim to and fro. They are scenery: the hook goes straight past them. */
public final class TurtleSwim {

    /** For each turtle: the middle of its beat and its depth in the sea, then how far and how fast. */
    private static final double[][] BEATS = {{110, 318, 90, 0.17}, {210, 678, 130, 0.12}, {160, 938, 110, 0.14}};
    private static final Map<String, Image> LIT = new HashMap<>();

    private TurtleSwim() {
    }

    /**
     * Draws the turtles of the coral reef, in the pixels of the whole sea.
     *
     * @param g where to draw, already moved by the camera
     * @param time seconds passed, which moves them
     * @param phase time of day, which colours them like the sea
     */
    public static void reef(GraphicsContext g, double time, GameClock.Phase phase) {
        for (int i = 0; i < BEATS.length; i++) {
            double[] beat = BEATS[i];
            double turn = time * beat[3] + i * 2.1;
            double middle = (beat[0] + Math.sin(turn) * beat[2]) * MapArt.CELL;
            double depth = beat[1] * MapArt.CELL + Math.sin(time * 0.9 + i) * 12;
            one(g, i % 2, phase, middle, depth, MapArt.CELL, Math.cos(turn) > 0, Math.sin(time * 2.2 + i) * 4);
        }
    }

    /**
     * One turtle with its middle at (x, y).
     *
     * @param cell screen pixels to one cell of its picture
     * @param right true while it swims to the right
     * @param tilt degrees it rocks as it paddles
     */
    static void one(GraphicsContext g, int look, GameClock.Phase phase, double x, double y, double cell,
            boolean right, double tilt) {
        Image image = LIT.computeIfAbsent(look + ":" + phase, key -> {
            int light = switch (phase) {
                case MORNING -> 0;
                case NOON -> 1;
                case EVENING -> 2;
                case NIGHT -> 3;
            };
            return ReefMap.light(TurtleArt.side(look), light, false).image();
        });
        g.save();
        g.setImageSmoothing(false);
        g.translate(x, y);
        // the picture looks to the left
        g.scale(right ? -1 : 1, 1);
        g.rotate(tilt);
        double wide = image.getWidth() * cell;
        double high = image.getHeight() * cell;
        g.drawImage(image, -wide / 2, -high / 2, wide, high);
        g.restore();
    }
}
