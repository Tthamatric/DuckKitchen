package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.ui.art.DockArt.Look;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * The title screen's picture: the chosen place at its own hour (coral island at noon, shipwreck bay
 * in the evening, glowing deep at night) with the duck fishing off a short pier, and the wooden signs
 * the game's name and the buttons are written on.
 */
public final class TitleArt {

    /** Side of one cell on screen. */
    private static final int CELL = 3;
    /** How far below the top of the picture the signs hang, in pixels. */
    public static final double DROP = 24;
    private static final int NIGHT = 2;
    private static final int INK = DockArt.INK;

    private static final Map<Integer, Image[]> SCENES = new HashMap<>();
    private static final Map<String, Image> PIECES = new HashMap<>();

    private TitleArt() {
    }

    /**
     * @param t seconds
     * @return how far down the signs have swung, in screen pixels
     */
    public static double nod(double t) {
        return Math.sin(t * Math.PI / 2) > 0.7 ? CELL : 0;
    }

    /**
     * Draws the whole picture except the signs.
     *
     * @param g where to draw
     * @param map 0 Coral Island, 1 Shipwreck Bay, 2 Glowing Deep
     * @param t seconds
     */
    public static void scene(GraphicsContext g, int map, double t) {
        // each place is seen at the hour with the same number: noon, evening, night
        boolean night = map == NIGHT;
        Image[] layers = SCENES.computeIfAbsent(map, TitleArt::paint);
        g.setImageSmoothing(false);
        CellGrid.stamp(g, layers[0], 0, 0, CELL);
        double width = layers[1].getWidth() * CELL;
        double drift = Math.floor(t * 18 / CELL) * CELL % width;
        CellGrid.stamp(g, layers[1], drift - width, 42, CELL);
        CellGrid.stamp(g, layers[1], drift, 42, CELL);
        if (night) {
            stars(g, t);
        }
        CellGrid.stamp(g, layers[2], 0, 0, CELL);
        DockMotion.water(g, layers[3], 0, CELL, t);
        crests(g, t);
        double ride = Math.round(Math.sin(t * Math.PI / 2)) * (double) CELL;
        double shift = night ? 0 : 330;
        CellGrid.stamp(g, layers[4], shift - layers[4].getWidth() * CELL, ride, CELL);
        CellGrid.stamp(g, layers[4], shift, ride, CELL);
        if (!night) {
            DockMotion.bird(g, 40 + Math.floor(t * 30 / CELL) * CELL % 960,
                    170 + Math.round(Math.sin(t * Math.PI / 2) * 3) * 3, (int) (t * 4) % 2 == 0);
            DockMotion.bird(g, 700 + Math.floor(t * 18 / CELL) * CELL % 960,
                    205 + Math.round(Math.cos(t * Math.PI / 2) * 3) * 3, (int) (t * 4) % 2 == 1);
        }
        leap(g, t);
        postRings(g, t);
        CellGrid.stamp(g, PIECES.computeIfAbsent("pier " + night, key -> pier(night).image()), 0, 0, CELL);
        if (night) {
            g.setFill(Color.web("#ffd878", 0.10 + 0.05 * Math.sin(t * Math.PI * 2)));
            g.fillOval(-6, 258, 96, 96);
        }
        if (map == 0) {
            CoralTitleArt.behind(g, t);
        }
        fisher(g, t);
        if (map == 0) {
            CoralTitleArt.front(g, t);
        }
    }

    /**
     * Draws the board with the sleepy duck over it and the four button signs hanging below.
     *
     * @param g where to draw
     * @param chosen the button to light up, 0 to 3
     * @param t seconds
     */
    public static void signs(GraphicsContext g, int chosen, double t) {
        boolean blink = t % 3 > 2.75 && t % 3 < 2.92;
        Image signs = PIECES.computeIfAbsent("signs " + chosen + blink, key -> boards(chosen, blink).image());
        g.setImageSmoothing(false);
        CellGrid.stamp(g, signs, 0, DROP + nod(t), CELL);
    }

    private static Image[] paint(int map) {
        CellGrid[] dock = DockArt.scene(map, map, false, false, 0);
        return new Image[] {dock[0].image(), dock[1].image(), dock[2].image(), dock[3].image(),
                DockArt.farPlace(map, map).image()};
    }

    /** The duck on the pier with its rod; it breathes, and the float bobs in its rings. */
    private static void fisher(GraphicsContext g, double t) {
        int breathe = Math.sin(t * Math.PI) > 0.3 ? -1 : 0;
        int bob = (int) Math.round(Math.sin(t * Math.PI * 1.5) * 1.4);
        g.drawImage(Sprites.duckSide(), 84, 254 + breathe * CELL, 150, 150);
        g.setFill(Color.web("#e8fffa"));
        for (int ripple = 0; ripple < 2; ripple++) {
            double age = (t * 0.75 + ripple * 0.5) % 1;
            for (int k = 0; k < 48 && age < 0.85; k++) {
                g.fillRect((int) (121 + Math.cos(k * Math.PI / 24) * (5 + age * 13)) * CELL,
                        (int) (149 + Math.sin(k * Math.PI / 24) * (1.5 + age * 3.4)) * CELL, CELL, CELL);
            }
        }
        Image rod = PIECES.computeIfAbsent("rod " + breathe + bob, key -> rod(breathe, bob).image());
        CellGrid.stamp(g, rod, 0, 0, CELL);
    }

    private static void stars(GraphicsContext g, double t) {
        Random random = new Random(3);
        for (int i = 0; i < 26; i++) {
            double on = Math.sin(t * Math.PI + i * 1.7);
            double x = random.nextInt(318) * 3;
            double y = random.nextInt(75) * 3;
            if (on > 0.4) {
                g.setFill(Color.web("#fff8e0", on));
                g.fillRect(x, y, 3, 3);
                g.fillRect(x - 3, y, 9, 3);
                g.fillRect(x, y - 3, 3, 9);
            }
        }
    }

    /** Glints on the water that come and go. */
    private static void crests(GraphicsContext g, double t) {
        Random random = new Random(9);
        for (int i = 0; i < 28; i++) {
            double deep = random.nextDouble();
            double on = Math.sin(t * Math.PI / 2 + i);
            int length = 12 + (int) (deep * 8) * 3;
            double x = Math.floor((random.nextInt(960) + Math.sin(t * Math.PI / 4 + i) * 24) / 3) * 3;
            double y = Math.floor((318 + deep * 210) / 3) * 3;
            if (on > 0) {
                g.setFill(Color.web("#eafffb", on * 0.7));
                g.fillRect(x, y, length, 3);
                g.fillRect(x + 6, y - 3, Math.max(3, length - 15), 3);
            }
        }
    }

    /** A fish that leaps out of the water every four seconds. */
    private static void leap(GraphicsContext g, double t) {
        double age = (t % 4) / 1.1;
        if (age < 1) {
            Image fish = Sprites.swimming(FishSpecies.SALMON, 0, (int) (t * 8) % 8);
            double width = 66;
            double height = width * fish.getHeight() / fish.getWidth();
            g.save();
            g.translate(690 + age * 110, 440 - Math.sin(age * Math.PI) * 85);
            g.scale(-1, 1);
            g.rotate(35 - age * 70);
            g.drawImage(fish, -width / 2, -height / 2, width, height);
            g.restore();
        }
        splash(g, 690, age);
        splash(g, 800, age - 1);
    }

    private static void splash(GraphicsContext g, double x, double age) {
        if (age < 0 || age >= 0.5) {
            return;
        }
        double reach = 6 + age * 60;
        g.setFill(Color.web("#eafffb", 0.9 - age * 1.6));
        for (int k = 0; k < 6; k++) {
            double side = (k - 2.5) / 2.5;
            g.fillRect(Math.floor((x + side * reach) / 3) * 3,
                    Math.floor((440 - (1 - Math.abs(side)) * reach * 0.6) / 3) * 3, 6, 3);
        }
        g.fillRect(x - reach, 441, reach * 2, 3);
    }

    /** Rings round the posts of the short pier. */
    private static void postRings(GraphicsContext g, double t) {
        for (int i = 0; i < 3; i++) {
            double age = (t * 0.5 + i * 0.33) % 1;
            double middle = (14 + i * 32 + 3.5) * CELL;
            g.setFill(Color.web("#eafffb", 0.8 * (1 - age)));
            for (int k = 0; k < 60; k++) {
                double angle = k * Math.PI / 30;
                g.fillRect(Math.floor((middle + Math.cos(angle) * (15 + age * 24)) / 3) * 3,
                        Math.floor((522 + Math.sin(angle) * (3 + age * 7)) / 3) * 3, 3, 3);
            }
        }
    }

    private static void part(CellGrid g, String hex, Look look, Consumer<CellGrid> shape) {
        DockArt.part(g, hex, look, shape);
    }

    private static CellGrid blank() {
        return new CellGrid(320, 180);
    }

    /** The pier with its posts and rope, and at night a lantern. */
    private static CellGrid pier(boolean night) {
        CellGrid a = blank();
        for (int x : new int[] {14, 46, 78}) {
            DockArt.piece(a, m -> part(m, "#9c6844", Look.ROUND, s -> s.box(x, 136, 7, 46, 1)));
            a.box(x, 164, 7, 10, argb("#4c7c5c"));
            a.box(x, 164, 2, 10, argb("#6ca07c"));
        }
        for (int x = 0; x < 84; x++) {
            int sag = (int) (Math.sin((x % 32) / 32.0 * Math.PI) * 5);
            a.box(18 + x, 148 + sag, 1, 2, argb("#e4cc94"));
        }
        for (int i = 0; i < 9; i++) {
            int x = -4 + i * 11;
            DockArt.piece(a, m -> part(m, x % 2 == 0 ? "#b4784c" : "#a86c40", Look.ROUND, s -> s.box(x, 130, 10, 6, 1)));
        }
        DockArt.piece(a, m -> part(m, "#c8905c", Look.DECK, s -> s.box(-2, 136, 100, 5, 1)));
        if (night) {
            DockArt.piece(a, m -> part(m, "#6c4430", Look.ROUND, s -> s.box(4, 92, 4, 40, 1)));
            DockArt.piece(a, m -> {
                part(m, "#ffd878", Look.ROUND, s -> s.oval(14, 100, 6, 7, 1));
                m.box(9, 92, 11, 2, INK);
                m.box(9, 107, 11, 2, INK);
            });
        }
        return a;
    }

    /** The rod, line and float, and the wing that holds the rod. */
    private static CellGrid rod(int lift, int bob) {
        CellGrid a = blank();
        DockArt.piece(a, m -> m.line(54, 122 + lift, 100, 86 + lift, 2, argb("#c98f5a")));
        a.line(101, 86 + lift, 121, 143 + bob, 1, argb("#fff3e0"));
        DockArt.piece(a, m -> {
            m.oval(121, 145 + bob, 3, 3, argb("#e8453a"));
            m.box(118, 142 + bob, 7, 2, argb("#fbf4e4"));
        });
        DockArt.piece(a, m -> m.oval(57, 120 + lift, 3, 2.6, argb("#fbf6ea")));
        return a;
    }

    private static void peekingDuck(CellGrid a, boolean blink) {
        DockArt.piece(a, m -> {
            part(m, "#fbf6ea", Look.ROUND, s -> {
                s.poly(1, 157, 8, 153, 1, 160, 5, 165, -1, 166, 8);
                s.oval(160, 22, 22, 18, 1);
            });
            for (int x : new int[] {151, 169}) {
                if (blink) {
                    m.box(x - 2, 16, 5, 1, INK);
                } else {
                    m.oval(x, 15, 2.6, 3.2, INK);
                    m.put(x - 1, 13, argb("#ffffff"));
                }
                m.oval(x + (x < 160 ? -5 : 5), 21, 3.4, 2, argb("#ffb0bc"));
            }
            part(m, "#f4a038", Look.ROUND, s -> s.oval(160, 21, 8, 3.6, 1));
        });
    }

    private static CellGrid boards(int chosen, boolean blink) {
        CellGrid a = blank();
        peekingDuck(a, blink);
        DockArt.piece(a, m -> part(m, "#a86c40", Look.DECK, s -> s.round(88, 24, 144, 30, 7, 1)));
        for (int x : new int[] {93, 224}) {
            for (int y : new int[] {29, 46}) {
                a.box(x, y, 3, 3, argb("#f4d080"));
            }
        }
        // the duck's wings hold on to the board
        for (int x : new int[] {140, 180}) {
            DockArt.piece(a, m -> part(m, "#fbf6ea", Look.ROUND, s -> s.oval(x, 26, 7, 4, 1)));
        }
        for (int x : new int[] {140, 178}) {
            for (int y = 87; y < 132; y++) {
                a.box(x, y, 2, 1, argb(y % 4 < 2 ? "#e4cc94" : "#8c744c"));
            }
        }
        for (int i = 0; i < 4; i++) {
            int y = 70 + i * 20;
            String wood = i == chosen ? "#e89c40" : "#b8844c";
            DockArt.piece(a, m -> part(m, wood, Look.DECK, s -> s.round(130, y, 60, 17, 5, 1)));
            for (int x : new int[] {134, 183}) {
                a.box(x, y + 7, 3, 3, argb("#f4d080"));
            }
        }
        return a;
    }
}
