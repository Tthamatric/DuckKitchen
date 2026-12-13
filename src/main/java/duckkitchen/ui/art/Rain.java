package duckkitchen.ui.art;

import duckkitchen.ui.core.BaseScreen;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Weather in square pixels: sheets of rain over the dock with splashes and drips, rings on the water
 * seen while fishing, and falling snow. Rain takes how hard it falls, from 0 to 1, and draws nothing
 * on a dry day.
 */
public final class Rain {

    private static final double PIXEL = 3;
    /** How solid falling rain and snow are, so that the dock stays easy to read through them. */
    private static final double FAINT = 0.7;

    private Rain() {
    }

    private static double time() {
        return System.currentTimeMillis() % 100_000_000L / 1000.0;
    }

    /** A number from 0 to 1 that stays the same for this drop. */
    private static double fixed(int drop, int salt) {
        double v = Math.sin(drop * 12.9898 + salt * 78.233) * 43758.5453;
        return v - Math.floor(v);
    }

    private static void pixels(GraphicsContext g, double x, double y, double w, double h) {
        g.fillRect(Math.floor(x / PIXEL) * PIXEL, Math.floor(y / PIXEL) * PIXEL, w, h);
    }

    /** Count, length in cells, width, strength and speed of the far, middle and near sheets. */
    private static final double[][] SHEETS = {
        {600, 3, 1, 0.20, 70}, {220, 8, 1, 0.38, 130}, {46, 19, 2, 0.58, 220}};
    /** Roofs, counter, deck and planks of the dock that drops break on: from, row, to, in cells. */
    private static final int[][] HITS = {
        {300, 40, 466}, {24, 88, 66}, {288, 116, 476}, {160, 137, 478}, {14, 120, 140},
        {244, 93, 284}};
    /** Eaves that drip: from, row, to, in cells. */
    private static final int[][] EAVES = {{282, 72, 478}, {163, 101, 234}, {244, 106, 286}};

    /**
     * Three sheets of rain over the dock, drops breaking where they land and drips off the eaves.
     *
     * @param strength how hard it rains, 0 to 1
     * @param left screen position of the dock picture's first column
     * @param more cells the counter is longer than usual
     * @param dark true at night
     */
    public static void dock(GraphicsContext g, double strength, double left, int more,
            boolean dark) {
        if (strength <= 0) {
            return;
        }
        g.save();
        g.setGlobalAlpha(strength * FAINT);
        double now = time();
        String tint = dark ? "#9cb8e8" : "#e4f0ff";
        // where drops hit and drip, fixed to the dock
        g.translate(left, 0);
        for (int i = 0; i < HITS.length; i++) {
            int[] hit = HITS[i];
            int to = hit[2] + (hit[2] > 460 ? more : 0);
            int beat = (int) (now * 7);
            g.setFill(Color.web(tint, 0.9));
            for (int at = hit[0], n = 0; at < to; n++) {
                at += 7 + (int) (fixed(beat * 31 + n, i) * 15);
                dot(g, at, hit[1] - 1);
                dot(g, at - 2, hit[1] - 2);
                dot(g, at + 2, hit[1] - 2);
                dot(g, at - 3, hit[1]);
                dot(g, at + 3, hit[1]);
            }
        }
        for (int i = 0; i < EAVES.length; i++) {
            int[] eave = EAVES[i];
            int to = eave[2] + (eave[2] > 460 ? more : 0);
            g.setFill(Color.web(tint, 0.9));
            for (int at = eave[0] + 3, n = 0; at < to; at += 13, n++) {
                double fallen = (now * 18 + fixed(n, i + 9) * 14) % 14;
                dot(g, at, eave[1]);
                dot(g, at, eave[1] + 1);
                dot(g, at, eave[1] + 3 + fallen);
                dot(g, at, eave[1] + 4 + fallen);
            }
        }
        g.translate(-left, 0);
        int cells = (int) (BaseScreen.WIDTH / PIXEL);
        int rows = (int) (BaseScreen.HEIGHT / PIXEL);
        for (int sheet = 0; sheet < SHEETS.length; sheet++) {
            double[] k = SHEETS[sheet];
            int length = (int) k[1];
            // a streak fades towards its tail
            Color[] fade = new Color[length];
            for (int j = 0; j < length; j++) {
                fade[j] = Color.web(tint, k[3] * (0.25 + 0.75 * (j + 1) / length));
            }
            for (int i = 0; i < k[0]; i++) {
                double gone = now * k[4] + fixed(i, sheet) * (rows + length);
                double row = gone % (rows + length) - length;
                double column = Math.floorMod((long) (fixed(i, sheet + 3) * 4000 - gone * 0.34),
                        (long) cells + 20) - 10;
                for (int j = 0; j < length; j++) {
                    g.setFill(fade[j]);
                    g.fillRect((int) (column - j * 0.34) * PIXEL, (int) (row + j) * PIXEL,
                            k[2] * PIXEL, PIXEL);
                }
            }
        }
        g.restore();
    }

    private static void dot(GraphicsContext g, double column, double row) {
        g.fillRect((int) column * PIXEL, (int) row * PIXEL, PIXEL, PIXEL);
    }

    /** Flakes in three depths: dust far off, small squares, soft crosses close by. */
    public static void snow(GraphicsContext g) {
        double now = time();
        int cells = (int) (BaseScreen.WIDTH / PIXEL);
        int rows = (int) (BaseScreen.HEIGHT / PIXEL);
        int[] count = {600, 150, 36};
        int[] speed = {7, 12, 19};
        g.save();
        g.setGlobalAlpha(FAINT);
        for (int sheet = 0; sheet < count.length; sheet++) {
            g.setFill(Color.web("#ffffff", sheet == 0 ? 0.5 : sheet == 1 ? 0.85 : 0.96));
            for (int i = 0; i < count[sheet]; i++) {
                double row = (now * speed[sheet] + fixed(i, sheet) * rows) % rows;
                double column = Math.floorMod((long) (fixed(i, sheet + 3) * cells
                        + Math.sin(now * 0.8 + i) * (2 + sheet * 2)), (long) cells);
                if (sheet == 0) {
                    dot(g, column, row);
                } else if (sheet == 1) {
                    g.fillRect((int) column * PIXEL, (int) row * PIXEL, 2 * PIXEL, 2 * PIXEL);
                } else {
                    g.fillRect(((int) column - 1) * PIXEL, ((int) row - 1) * PIXEL, 3 * PIXEL,
                            3 * PIXEL);
                    dot(g, column - 2, row);
                    dot(g, column + 2, row);
                    dot(g, column, row - 2);
                    dot(g, column, row + 2);
                }
            }
        }
        g.restore();
    }

    private static void ring(GraphicsContext g, double x, double y, double part, double size) {
        double w = Math.floor(size * (0.3 + part) / PIXEL) * PIXEL;
        g.setFill(Color.color(0.85, 0.93, 1, Math.max(0, 0.8 * (1 - part))));
        pixels(g, x - w, y, 6, 3);
        pixels(g, x + w - 3, y, 6, 3);
        pixels(g, x - w / 2, y - 3, w, 3);
        pixels(g, x - w / 2, y + 3, w, 3);
    }

    /** Rings along the top of the water, as seen from under it while fishing. */
    public static void surface(GraphicsContext g, double width, double strength) {
        if (strength <= 0) {
            return;
        }
        g.save();
        g.setGlobalAlpha(strength);
        double now = time();
        for (int i = 0; i < (int) width / 14; i++) {
            double part = (now * 1.6 + fixed(i, 5)) % 1;
            ring(g, fixed(i, 6) * width, 3 + fixed(i, 7) * 12, part, 12);
        }
        g.restore();
    }
}
