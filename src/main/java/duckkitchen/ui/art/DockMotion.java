package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * What moves on the dock over the painted scene: the rolling water, wave crests, fish and bubbles
 * below, rings round the posts of the pier and a gull. All drawn in screen coordinates.
 */
public final class DockMotion {

    /** Where the water begins on screen. */
    private static final int SHORE = 330;

    private DockMotion() {
    }

    /**
     * @param front what stands before the guests, as painted by {@link DockArt}
     * @return the middle of every post of the pier, from the left edge of the scene on screen
     */
    public static List<Double> posts(CellGrid front) {
        List<Double> posts = new ArrayList<>();
        // a row just above the water line crosses nothing but posts and the odd plank
        int row = 166;
        int from = -1;
        for (int x = 0; x <= front.wide; x++) {
            boolean solid = x < front.wide && front.get(x, row) != 0;
            if (solid && from < 0) {
                from = x;
            } else if (!solid && from >= 0) {
                if (x - from >= 3 && x - from <= 14) {
                    posts.add((from + x) * 1.5);
                }
                from = -1;
            }
        }
        return posts;
    }

    /**
     * The sea, each strip of it sliding to and fro, more the nearer it is.
     *
     * @param g where to draw
     * @param sea the softened sea, drawn at {@code size} screen pixels to one of its own
     * @param x left edge on screen
     * @param size side of one of its pixels on screen
     * @param t seconds
     */
    public static void water(GraphicsContext g, Image sea, double x, double size, double t) {
        double w = sea.getWidth();
        CellGrid.stamp(g, sea, x, 0, size);
        // glints from the horizon down: small, faint and slow far off, longer and livelier close to
        for (int i = 0; i < 90; i++) {
            double near = i / 90.0;
            double y = Math.floor((306 + near * near * 110) / 3) * 3;
            double on = Math.sin(t * (0.8 + near * 1.6) + i * 2.3);
            if (on > 0.2) {
                double swing = Math.sin(t * (0.5 + near) + i) * (2 + near * 14);
                double across = (i * 397 % 960 + swing + 960) % 960;
                g.setFill(Color.web("#f4fcff", (on - 0.2) * (0.3 + near * 0.35)));
                g.fillRect(Math.floor(across / 3) * 3, y, 6 + Math.floor(near * 6) * 3, 3);
            }
        }
        for (int row = (int) (SHORE / size); row < sea.getHeight(); row++) {
            double y = row * size;
            double deep = (y - SHORE) / 210;
            double slide = Math.sin(row * 0.23 - t * 3.9) * (1.5 + deep * 7)
                    + Math.sin(row * 0.07 + t * 2.4) * deep * 5;
            g.drawImage(sea, 0, row, w, 1, x + Math.round(slide / size) * size, y, w * size, size);
        }
    }

    /** Glowing Deep: jellyfish that drift straight up under the pier, fading in and out below it. */
    public static void jellies(GraphicsContext g, double camera, double t) {
        String[] glow = {"#7cf0e0", "#d49cff", "#ff9cdc"};
        g.setImageSmoothing(false);
        for (int i = 0; i < 6; i++) {
            double p = (t / (16 + i % 3 * 3) + i * 0.29) % 1;
            double size = 42 + i % 3 * 8;
            double x = Math.floorMod((int) (i * 283 + 90 - camera), 1500) - 250;
            // from below the screen up to just under the boards of the pier, which end at 450
            double top = 560 - p * (560 - 462);
            g.setGlobalAlpha(0.5 * Math.min(1, Math.min(p / 0.2, (1 - p) / 0.25)));
            // a soft light that follows the shape of the jellyfish and breathes a little
            g.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.web(glow[i % 3], 0.9), 12 + 5 * Math.sin(t * 2 + i), 0, 0, 0));
            g.drawImage(Sprites.swimming(FishSpecies.JELLYFISH, i % 3, (int) (t * 8 + i * 3)), x, top, size * 1.4, size);
        }
        g.setEffect(null);
        g.setGlobalAlpha(1);
        g.setImageSmoothing(true);
    }

    /**
     * Wave crests rolling along, fish going by below and bubbles rising.
     *
     * @param g where to draw
     * @param camera how far the view has moved along the dock from the scene's left end
     * @param t seconds
     */
    public static void life(GraphicsContext g, double camera, double t) {
        Random random = new Random(9);
        for (int i = 0; i < 45; i++) {
            double deep = random.nextDouble();
            double y = Math.floor((336 + deep * 200 + Math.sin(t * 2.2 + i) * 3) / 3) * 3;
            double speed = (i % 3 == 0 ? -1 : 1) * (14 + deep * 55);
            double x = Math.floorMod((int) (random.nextInt(1700) + t * speed - camera * (0.6 + deep * 0.4)),
                    1700) - 300;
            double on = Math.sin(t * 1.9 + i);
            if (on <= 0) {
                continue;
            }
            int length = 12 + (int) (deep * 10) * 3;
            x = Math.floor(x / 3) * 3;
            g.setFill(Color.web("#eafffb", Math.min(0.9, on * 1.1)));
            g.fillRect(x, y, length, 3);
            g.fillRect(x + 6, y - 3, Math.max(3, length - 15), 3);
            g.setFill(Color.web("#12304a", on * 0.35));
            g.fillRect(x + 3, y + 3, length, 3);
        }
        for (int i = 0; i < 2; i++) {
            shadow(g, i, camera, t);
        }
        for (int i = 0; i < 4; i++) {
            double up = (t * (0.18 + i % 4 * 0.05) + i * 0.173) % 1;
            double x = Math.floorMod((int) (i * 137 - camera), 960) + Math.sin(t * 3 + i) * 4;
            g.setFill(Color.web("#dffcff", 0.8 * (1 - up)));
            g.fillRect(Math.floor(x / 3) * 3, Math.floor((540 - up * 150) / 3) * 3, 6, 6);
        }
    }

    /** The dark shape of a fish going by under the surface. */
    private static void shadow(GraphicsContext g, int i, double camera, double t) {
        int way = i % 2 == 0 ? 1 : -1;
        double x = Math.floorMod((int) (i * 263 + way * t * (38 + i * 9) - camera), 1300) - 150;
        double y = 478 + i * 17 % 48 + Math.sin(t * 2 + i) * 5;
        double wag = Math.sin(t * 11 + i) * 4;
        double left = Math.floor(x / 3) * 3;
        double top = Math.floor(y / 3) * 3;
        g.setFill(Color.web("#06121f", 0.55));
        int[] body = {5, 9, 11, 11, 9, 5};
        for (int r = 0; r < body.length; r++) {
            g.fillRect(left - body[r] * 3 + way * (r < 1 || r > 4 ? 3 : 0), top - 9 + r * 3, body[r] * 6, 3);
        }
        for (int k = 1; k <= 4; k++) {
            double tail = left - way * (33 + k * 3) - (way < 0 ? 3 : 0);
            g.fillRect(tail, Math.floor((y + wag * k / 4) / 3) * 3 - k * 3, 3, k * 6);
        }
    }

    /**
     * Rings spreading round every other post of the pier.
     *
     * @param g where to draw
     * @param posts from {@link #posts}
     * @param camera how far the view has moved along the dock from the scene's left end
     * @param t seconds
     */
    public static void rings(GraphicsContext g, List<Double> posts, double camera, double t) {
        for (int i = 0; i < posts.size(); i += 2) {
            double middle = posts.get(i) - camera;
            double age = (t * 0.7 + i * 0.29) % 1;
            double wide = 14 + age * 26;
            double high = 3 + age * 7;
            g.setFill(Color.web("#e8fffa", 0.85 * (1 - age)));
            for (int a = 0; a < 72; a++) {
                double angle = a * Math.PI / 36;
                g.fillRect(Math.floor((middle + Math.cos(angle) * wide) / 3) * 3,
                        Math.floor((508 + Math.sin(angle) * high) / 3) * 3, 3, 3);
            }
        }
    }

    /**
     * A gull flapping across the sky.
     *
     * @param g where to draw
     * @param camera how far the view has moved along the dock from the scene's left end
     * @param t seconds
     */
    public static void gull(GraphicsContext g, double camera, double t) {
        double x = Math.floor(Math.floorMod((int) (420 + t * 18 - camera * 0.25), 1100) / 3.0) * 3 - 60;
        double y = Math.floor((96 + Math.sin(t * 1.4) * 8) / 3) * 3;
        bird(g, x, y, (int) (t * 5) % 2 == 0);
    }

    /** A small gull, its wings up or down; also seen on the title screen. */
    static void bird(GraphicsContext g, double x, double y, boolean up) {
        for (int k = 0; k < 6; k++) {
            int lift = up ? (k < 3 ? 2 - k : k - 3) : (k < 3 ? k : 5 - k);
            g.setFill(Color.web("#f4f4f0"));
            g.fillRect(x + k * 3, y - lift * 3, 3, 3);
            g.setFill(Color.web("#3c3c50"));
            g.fillRect(x + k * 3, y - lift * 3 + 3, 3, 3);
        }
    }
}
