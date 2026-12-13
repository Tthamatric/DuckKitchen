package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.DockArt.part;
import static duckkitchen.ui.art.DockArt.piece;

import duckkitchen.logic.game.GameClock;
import duckkitchen.ui.art.DockArt.Look;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * The room where a fish is picked to be cooked: a tiled wall with a window on the sea, a shelf for
 * each way to cook, and an ice case with a tray for each fish. Everything except the words, the
 * fish and the customers' faces.
 */
public final class KitchenArt {

    /** Trays in the ice case. */
    public static final int SLOTS = 14;
    /** Size of the space one tray takes, on screen. */
    public static final double SLOT_W = 104;
    public static final double SLOT_H = 113;
    /** Trays in one row of the case. */
    private static final int COLUMNS = 7;
    /** Side of one cell on screen. */
    private static final int CELL = 3;

    /** Height of the shelf under each way to cook, on screen. */
    private static final double[] SHELVES = {174, 276, 378, 480};
    private static final String[] METHOD_NAMES = {"Sashimi", "Boil", "Grill", "Fry"};

    /** Painted when first shown. */
    private static Image wall;
    private static Image ice;
    private static Image full;
    private static Image dim;
    private static Image flag;
    private static Image bubble;
    private static Image lantern;
    private static final Map<Integer, Image> PLAQUES = new HashMap<>();

    private KitchenArt() {
    }

    /** @return middle of a tray, across the screen */
    public static double slotX(int slot) {
        return 208.5 + slot % COLUMNS * 108 + slot / COLUMNS * 9;
    }

    /** @return top of the space a tray takes */
    public static double slotY(int slot) {
        return 200 + slot / COLUMNS * 144;
    }

    /**
     * The kitchen itself, behind every screen that cooks: stone wall, shop curtain, lanterns,
     * counter, window and the shelf of each way to cook.
     *
     * @param g where to draw
     * @param chosen tab of the way to cook in use
     * @param phase time of day seen through the window
     * @param time seconds, for the sea in the window
     */
    public static void room(GraphicsContext g, int chosen, GameClock.Phase phase, double time) {
        if (wall == null) {
            wall = paintWall().image();
        }
        g.setImageSmoothing(false);
        CellGrid.stamp(g, wall, 0, 0, CELL);
        WindowArt.draw(g, phase, time);
        // one lantern by the window, one under the bottles
        lantern(g, 225, 0, time);
        lantern(g, 861, 282, time);
        SashimiArt.beam(g, 18, SHELVES[0] - 64);
        for (int i = 0; i < SHELVES.length; i++) {
            SashimiArt.shelfTab(g, SashimiArt.methodIcon(i), METHOD_NAMES[i], 18, SHELVES[i] - 64,
                    i == chosen, i != chosen);
        }
    }

    /** @return tab of the shelf under the point, or -1 */
    public static int tabAt(double x, double y) {
        for (int i = 0; i < SHELVES.length; i++) {
            if (x >= 15 && x <= 117 && y >= SHELVES[i] - 64 && y <= SHELVES[i] + 22) {
                return i;
            }
        }
        return -1;
    }

    /** The ice case with its trays. */
    public static void iceCase(GraphicsContext g) {
        if (ice == null) {
            ice = paintCase().image();
        }
        CellGrid.stamp(g, ice, 0, 0, CELL);
    }

    /** One tray in its place in the case; a faded one is greyed out. */
    public static void tray(GraphicsContext g, int slot, boolean faded) {
        if (full == null) {
            CellGrid c = new CellGrid(37, 38);
            tray(c, 1, 1, 35, 36);
            full = c.image();
            int grey = argb("#939bab");
            for (int y = 0; y < c.high; y++) {
                for (int x = 0; x < c.wide; x++) {
                    if (c.get(x, y) != 0) {
                        c.put(x, y, blend(c.get(x, y), grey, 0.7));
                    }
                }
            }
            dim = c.image();
        }
        CellGrid.stamp(g, faded ? dim : full, slotX(slot) - 55.5, slotY(slot) - 3, CELL);
    }

    private static int blend(int from, int to, double much) {
        int out = 0xff000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = from >> shift & 0xff;
            int b = to >> shift & 0xff;
            out |= (int) (a + (b - a) * much) << shift;
        }
        return out;
    }

    /** A wooden plaque for a title, centred on x with its top at y. */
    public static void plaque(GraphicsContext g, double x, double y, double width) {
        int cells = (int) Math.ceil(width / CELL);
        Image image = PLAQUES.computeIfAbsent(cells, key -> {
            CellGrid c = new CellGrid(cells + 2, 19);
            round(c, "#7d5230", Look.DECK, 1, 1, cells, 17, 4);
            return c.image();
        });
        CellGrid.stamp(g, image, x - (cells + 2) * CELL / 2.0, y - CELL, CELL);
    }

    /** A small speech bubble on a wooden frame, its tail pointing down at (tipX, tipY). */
    public static void bubble(GraphicsContext g, double tipX, double tipY) {
        if (bubble == null) {
            CellGrid c = new CellGrid(64, 23);
            piece(c, m -> {
                part(m, "#9c6844", Look.WALL, s -> s.round(1, 1, 62, 17, 6, 1));
                part(m, "#9c6844", Look.FLAT, s -> s.poly(1, 44, 17, 54, 17, 49, 22));
            });
            c.round(3, 3, 58, 13, 4, argb("#fff3dc"));
            bubble = c.image();
        }
        CellGrid.stamp(g, bubble, tipX - 49 * CELL, tipY - 22 * CELL, CELL);
    }

    /** A flag stuck in the ice behind a tray, for the face of whoever wants that fish. */
    public static void flag(GraphicsContext g, int slot) {
        if (flag == null) {
            CellGrid c = new CellGrid(20, 26);
            c.box(1, 1, 1, 24, argb("#7c5034"));
            piece(c, m -> part(m, "#e0585c", Look.CLOTH,
                    s -> s.poly(1, 2, 1, 18, 1, 14, 8, 18, 15, 2, 15)));
            flag = c.image();
        }
        CellGrid.stamp(g, flag, slotX(slot) - 43.5, slotY(slot) - 74, CELL);
    }

    /** A paper lantern with a fish on it, its warm light breathing a little. */
    private static void lantern(GraphicsContext g, double x, double y, double time) {
        if (lantern == null) {
            CellGrid c = new CellGrid(22, 34);
            c.box(10, 0, 2, 4, argb("#4a2416"));
            piece(c, m -> part(m, "#fff0cc", Look.ROUND, s -> s.oval(11, 15, 10, 11, 1)));
            for (int row : new int[] {9, 13, 18, 22}) {
                int half = (int) (10 * Math.sqrt(Math.max(0, 1 - Math.pow((row - 15) / 11.0, 2))));
                c.box(11 - half + 1, row, half * 2 - 2, 1, argb("#e8bc80"));
            }
            piece(c, m -> part(m, "#e0584c", Look.ROUND, s -> s.oval(10, 15.5, 4.5, 3, 1)));
            piece(c, m -> part(m, "#e0584c", Look.ROUND, s -> s.poly(1, 13, 15, 18, 12, 18, 19)));
            c.put(8, 14, argb("#2a1a18"));
            piece(c, m -> part(m, "#3c2c30", Look.ROUND, s -> s.round(5, 3, 12, 4, 1, 1)));
            piece(c, m -> part(m, "#3c2c30", Look.ROUND, s -> s.round(5, 24, 12, 4, 1, 1)));
            piece(c, m -> part(m, "#e0584c", Look.CLOTH, s -> s.poly(1, 9, 28, 13, 28, 15, 33, 7, 33)));
            c.box(9, 27, 4, 2, argb("#f8c848"));
            lantern = c.image();
        }
        double breath = 0.05 + 0.012 * Math.sin(time * 1.8 + x);
        g.setFill(Color.web("#ffc860", breath));
        for (int r = 66; r > 20; r -= 15) {
            g.fillOval(x + 33 - r, y + 45 - r, r * 2, r * 2);
        }
        CellGrid.stamp(g, lantern, x, y, CELL);
    }

    private static CellGrid paintWall() {
        CellGrid g = new CellGrid(320, 180);
        // stones of three tones over a counter with drawers
        for (int y = 0; y < 140; y += 14) {
            for (int x = (y / 14 % 2) * -14; x < 320; x += 28) {
                int pick = Math.floorMod(x * 7 + y * 3, 5);
                round(g, pick == 0 ? "#c4b4a0" : pick == 1 ? "#e0d4c0" : "#d4c6b0", Look.ROUND,
                        x + 1, y + 1, 26, 12, 4);
            }
        }
        // the shop curtain, a fish on every flap
        round(g, "#6c4430", Look.DECK, -4, -2, 328, 8, 1);
        for (int x = 4; x < 320; x += 40) {
            int left = x;
            piece(g, m -> part(m, "#33589c", Look.CLOTH,
                    s -> s.poly(1, left, 6, left + 36, 6, left + 36, 23, left + 18, 20, left, 23)));
            g.oval(x + 17, 13.5, 5, 3, argb("#fbf0d4"));
            g.poly(argb("#fbf0d4"), x + 20, 13.5, x + 26, 10, x + 26, 17);
            g.put(x + 14, 13, argb("#33589c"));
        }
        round(g, "#b87c48", Look.DECK, -4, 138, 328, 12, 2);
        g.box(0, 150, 320, 30, argb("#7c5034"));
        for (int x = 20; x < 320; x += 62) {
            g.box(x, 150, 1, 30, argb("#5f3d22"));
            // no knob where the scraps bin stands
            if (x + 30 < 280) {
                g.oval(x + 30, 161, 2, 2, argb("#e8c060"));
            }
        }
        // a shelf for each way to cook
        for (int y : new int[] {58, 92, 126, 160}) {
            round(g, "#9c6844", Look.WALL, 5, y, 34, 4, 1);
        }
        // behind the orders, so that their white letters read
        round(g, "#7d5230", Look.DECK, 254, 1, 64, 12, 3);
        return g;
    }

    private static CellGrid paintCase() {
        CellGrid g = new CellGrid(320, 180);
        round(g, "#9c6844", Look.WALL, 46, 54, 266, 112, 6);
        round(g, "#c4ccd4", Look.ROUND, 50, 58, 258, 102, 4);
        return g;
    }

    private static void round(CellGrid g, String hex, Look look, int x, int y, int w, int h,
            int radius) {
        piece(g, m -> part(m, hex, look, s -> s.round(x, y, w, h, radius, 1)));
    }

    /** A steel tray heaped with ice. */
    private static void tray(CellGrid g, int x, int y, int w, int h) {
        round(g, "#8c949c", Look.ROUND, x, y + h - 14, w, 14, 3);
        piece(g, m -> part(m, "#e4f6fc", Look.CLOTH, s -> s.round(x + 2, y, w - 4, h - 8, 7, 1)));
        for (int k = 0; k < w * h / 60; k++) {
            g.box(x + 5 + k * 17 % (w - 11), y + 3 + k * 7 % (h - 15), 2, 2,
                    argb(k % 2 == 0 ? "#ffffff" : "#b8e0f0"));
        }
    }
}
