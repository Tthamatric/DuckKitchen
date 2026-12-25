package duckkitchen.ui.art;

import duckkitchen.logic.game.GameClock;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.HashMap;
import java.util.Map;

/** Sea turtles that swim to and fro. They are scenery: the hook goes straight past them. */
public final class TurtleSwim {

    /** For each turtle: middle of its beat, depth, reach and speed; all kept clear of the rocks. */
    private static final double[][] BEATS = {{191, 366, 130, 0.12}, {462, 732, 118, 0.12}, {178, 918, 118, 0.14}};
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
            // each keeps to a short stretch and faces one way; a stroke pushes it on
            boolean right = i % 2 == 0;
            double push = Math.sin((time + i * 0.7) * Math.PI) * 6 * (right ? 1 : -1);
            double middle = (beat[0] + Math.sin(turn) * Math.min(beat[2], 30)) * MapArt.CELL + push;
            double depth = beat[1] * MapArt.CELL + Math.sin(time * Math.PI / 2 + i) * 9;
            one(g, i % 2, phase, middle, depth, MapArt.CELL, right, Math.cos(time * Math.PI / 2 + i) * 5,
                    time + i * 0.7);
        }
    }

    /**
     * One turtle with its middle at (x, y).
     *
     * @param cell screen pixels to one cell of its picture
     * @param right true while it swims to the right
     * @param tilt degrees it rocks as it paddles
     * @param stroke seconds, which beats its flippers
     */
    static void one(GraphicsContext g, int look, GameClock.Phase phase, double x, double y, double cell,
            boolean right, double tilt, double stroke) {
        int step = (int) (stroke * 10) % 20;
        Image image = LIT.computeIfAbsent(look + ":" + phase + ":" + step, key -> {
            int light = switch (phase) {
                case MORNING -> 0;
                case NOON -> 1;
                case EVENING -> 2;
                case NIGHT -> 3;
            };
            return ReefMap.light(TurtleArt.side(look, step / 10.0), light, false).image();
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
