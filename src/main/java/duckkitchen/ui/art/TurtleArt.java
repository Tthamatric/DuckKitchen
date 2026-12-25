package duckkitchen.ui.art;

import static duckkitchen.ui.art.GearParts.DARK;
import static duckkitchen.ui.art.GearParts.bez;
import static duckkitchen.ui.art.GearParts.c;
import static duckkitchen.ui.art.GearParts.lit;
import static duckkitchen.ui.art.GearParts.mark;
import static duckkitchen.ui.art.GearArt.rod3;
import static duckkitchen.ui.art.PlaceProps.egg;
import static duckkitchen.ui.art.PlaceProps.gloss;
import static duckkitchen.ui.art.GearArt.slab3;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;

/** A sea turtle with a simple, true shape. */
final class TurtleArt {

    private TurtleArt() {
    }


    // shell, shell patch, skin, far skin, belly, seam
    private static final String[][] LOOKS = {
        {"#5c8c4c", "#7cac5c", "#58b080", "#3c8860", "#e8dca0", "#2c4c30"},
        {"#b47434", "#e0a848", "#b0a070", "#7c7050", "#f0dca4", "#5c3414"},
        {"#3c8478", "#58a890", "#88bc9c", "#548474", "#e4e0b0", "#1c4c48"}};

    private static final double[][] SIDE = {{-0.48, -0.5}, {0.02, -0.66}, {0.52, -0.5},
        {-0.72, 0.02}, {-0.24, -0.06}, {0.27, -0.06}, {0.74, 0.02}};
    private static final double[][] ABOVE = {{-0.58, 0}, {-0.19, 0}, {0.21, 0}, {0.6, 0},
        {-0.38, -0.56}, {0.02, -0.6}, {0.42, -0.55}, {-0.38, 0.56}, {0.02, 0.6}, {0.42, 0.55}};
    private static final double[][] PLATES = {{0.2, 0.18, 3.4, 2.6}, {0.38, 0.4, 3.6, 2.8},
        {0.38, -0.02, 3, 2.4}, {0.56, 0.3, 3.4, 2.6}, {0.56, -0.04, 2.4, 1.8}, {0.73, 0.24, 2.8, 2},
        {0.87, 0.08, 2.2, 1.3}};
    private static final double[][] EDGE = {{0.3, 0.55, 2, 0.7}, {0.48, 0.66, 2.4, 0.7},
        {0.66, 0.58, 2.4, 0.7}, {0.82, 0.38, 2, 0.6}};
    private static final double[][] HEEL = {{0.35, 0.15, 2.4, 2}, {0.65, 0.18, 2.4, 2},
        {0.65, -0.2, 2, 1.6}};
    private static final Map<Integer, Image> FRAMES = new HashMap<>();

    /**
     * @param look which of the three turtles
     * @param t seconds into its stroke, which repeats every two
     * @return the turtle from the side, head to the left, one pixel for each cell
     */
    static CellGrid side(int look, double t) {
        String[] h = LOOKS[look];
        int skin = c(h[2]);
        int far = c(h[3]);
        int dark = CellGrid.mix(skin, c(h[5]), 0.55);
        int pale = CellGrid.mix(skin, c("#ffffff"), 0.45);
        CellGrid g = new CellGrid(116, 92);
        // a quick stroke down and a slow one back, as a turtle flies through water
        double a = 0.75 + Math.sin(t * Math.PI + 0.6 * Math.sin(t * Math.PI)) * 0.55;
        double kick = Math.sin(t * Math.PI * 2);
        // far flippers first, in shade
        slab3(g, h[3], limb(46, 47, a - 0.35, 36, 13, WING));
        slab3(g, h[3], limb(91, 46, 0.1 - kick * 0.4, 16, 10, RUDDER));
        slab3(g, h[2], 90, 42, 101, 45, 90, 49);
        rod3(g, h[2], false, bez(8, 9, 24, 40, 28, 42, 34, 44, 42, 44));
        egg(g, h[2], 19, 38, 15, 12);
        egg(g, h[4], 62, 50, 31, 8);
        shell(g, h, 63, 41, 34, 21, 0.45);
        // hind flipper: a short rounded rudder
        double hind = 0.45 + kick * 0.55;
        slab3(g, h[2], limb(84, 52, hind, 23, 13, RUDDER));
        // fore flipper: a thick shoulder that widens into a swept blade
        egg(g, h[2], 40, 49, 7, 6);
        slab3(g, h[2], limb(39, 49, a, 46, 16, WING));
        scales(g, dark, 39, 49, a, 46, 16, PLATES);
        scales(g, pale, 39, 49, a, 46, 16, EDGE);
        scales(g, dark, 84, 52, hind, 23, 13, HEEL);
        // the same plates on the head, so limbs and face are one animal
        for (int[] at : new int[][] {{19, 29}, {25, 31}, {24, 37}, {29, 36}, {31, 42}}) {
            g.oval(at[0], at[1], 1.8, 1.3, CellGrid.mix(skin, dark, 0.7));
        }
        face(g, 13, 36);
        g.outline(c("#16241c"));
        bigEye(g, 14, 35);
        return g;
    }

    /** The turtle as one stroke goes, drawn ten times a second and kept. */
    static Image frame(int look, double t) {
        int step = (int) (t * 10) % 20;
        return FRAMES.computeIfAbsent(look * 100 + step, key -> side(look, step / 10.0).image());
    }

    /** The eye and blush the fish have, over the plain ones. */
    private static void bigEye(CellGrid g, int ex, int ey) {
        for (int x = -6; x <= 9; x++) {
            for (int y = -6; y <= 9; y++) {
                if (Math.hypot(x / 3.6, y / 4.2) <= 1) {
                    g.put(ex + x, ey + y, c("#181020"));
                }
                if (Math.hypot((x + 1) / 1.5, (y + 1.6) / 1.5) <= 1 || Math.hypot(x - 1.4, y - 2) <= 0.8) {
                    g.put(ex + x, ey + y, c("#ffffff"));
                }
                if (Math.hypot((x - 3) / 2.8, (y - 7) / 1.6) <= 1) {
                    g.put(ex + x, ey + y, c("#f08890"));
                }
            }
        }
    }

    /** Points along a limb: u runs shoulder to tip, v across it (positive is the leading edge). */
    private static double[] limb(double x, double y, double angle, double len, double wide, double[][] shape) {
        double[] p = new double[shape.length * 2];
        for (int i = 0; i < shape.length; i++) {
            double[] q = at(x, y, angle, shape[i][0] * len, shape[i][1] * wide);
            p[i * 2] = q[0];
            p[i * 2 + 1] = q[1];
        }
        return p;
    }

    private static double[] at(double x, double y, double angle, double u, double v) {
        return new double[] {x + u * Math.cos(angle) - v * Math.sin(angle), y + u * Math.sin(angle) + v * Math.cos(angle)};
    }

    private static final double[][] WING = {{0, 0.42}, {0.18, 0.5}, {0.4, 0.74}, {0.66, 0.66}, {0.88, 0.34}, {1, -0.08},
        {0.9, -0.2}, {0.68, -0.22}, {0.46, -0.3}, {0.28, -0.5}, {0, -0.46}};

    private static final double[][] RUDDER = {{0, 0.3}, {0.45, 0.62}, {0.82, 0.55}, {1, 0.1}, {0.85, -0.4}, {0.4, -0.5},
        {0, -0.3}};

    /** The plates on a flipper: u, v, radius along, radius across. */
    private static void scales(CellGrid g, int color, double x, double y, double angle, double len, double wide,
            double[][] plates) {
        for (double[] s : plates) {
            for (double du = -s[2]; du <= s[2]; du += 0.4) {
                double half = s[3] * Math.sqrt(Math.max(0, 1 - du * du / (s[2] * s[2])));
                for (double dv = -half; dv <= half; dv += 0.4) {
                    double[] q = at(x, y, angle, s[0] * len + du, s[1] * wide + dv);
                    if (g.get((int) Math.round(q[0]), (int) Math.round(q[1])) != 0) {
                        g.put((int) Math.round(q[0]), (int) Math.round(q[1]), color);
                    }
                }
            }
        }
    }

    private static void eye(CellGrid g, int x, int y) {
        g.oval(x, y, 4.2, 4.2, c("#f4f0d4"));
        g.oval(x - 0.3, y, 3.2, 3.2, DARK);
        g.box(x - 2, y - 2, 2, 2, c("#ffffff"));
    }

    private static void face(CellGrid g, int x, int y) {
        eye(g, x, y);
        mark(g, DARK, 0.7, 5, y + 7, 14, y + 9);
        mark(g, DARK, 0.5, 6, y + 2, 7, y + 3);
    }

    /** A domed shell with a few wide plates, soft seams and a scalloped rim. */
    private static void shell(CellGrid g, String[] h, double cx, double cy, double rx, double ry,
            double flat) {
        boolean above = flat > 1;
        int ink = c("#1c2c1c"), seam = c(h[5]);
        int[][] plate = new int[g.wide][g.high];
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                plate[x][y] = -1;
                double nx = (x + 0.5 - cx) / rx, ny = (y + 0.5 - cy) / ry;
                if (nx * nx + ny * ny > 1 || !above && ny > flat - nx * nx * 0.2) {
                    continue;
                }
                double rim = above ? nx * nx + ny * ny : 0;
                boolean edge = above ? rim > 0.7 : ny > flat - 0.22 - nx * nx * 0.2;
                // each cell belongs to the nearest plate centre, which gives six-sided scutes
                double[][] seeds = above ? ABOVE : SIDE;
                int near = 0;
                double best = 9;
                for (int k = 0; k < seeds.length; k++) {
                    double d = Math.hypot((nx - seeds[k][0]) * rx, (ny - seeds[k][1]) * ry);
                    if (d < best) {
                        best = d;
                        near = k;
                    }
                }
                plate[x][y] = edge ? 20 + (int) Math.floor((nx + 1) * 5 + (above && ny > 0 ? 10 : 0)) : near;
                double light = -0.55 * nx - 0.75 * ny + 0.35 * Math.sqrt(Math.max(0, 1 - nx * nx - ny * ny)) - 0.3;
                int base = c(edge ? h[1] : h[0]);
                g.put(x, y, lit(base, light, x, y));
            }
        }
        // a warm patch in the middle of each big plate
        for (int k = 0; k < 20; k++) {
            double sx = 0, sy = 0;
            int count = 0;
            for (int x = 0; x < g.wide; x++) {
                for (int y = 0; y < g.high; y++) {
                    if (plate[x][y] == k) {
                        sx += x;
                        sy += y;
                        count++;
                    }
                }
            }
            for (int x = 0; x < g.wide && count > 30; x++) {
                for (int y = 0; y < g.high; y++) {
                    double d = Math.hypot((x - sx / count) / 1.3, y - sy / count);
                    if (plate[x][y] == k && d < Math.sqrt(count) * 0.27) {
                        g.put(x, y, CellGrid.mix(g.get(x, y), c(h[1]), d < Math.sqrt(count) * 0.17 ? 0.75 : 0.4));
                    }
                }
            }
        }
        for (int x = 1; x < g.wide - 1; x++) {
            for (int y = 1; y < g.high - 1; y++) {
                int p = plate[x][y];
                if (p < 0) {
                    continue;
                }
                if (plate[x + 1][y] < 0 || plate[x - 1][y] < 0 || plate[x][y + 1] < 0 || plate[x][y - 1] < 0) {
                    g.put(x, y, ink);
                } else if (plate[x + 1][y] != p || plate[x][y + 1] != p) {
                    g.put(x, y, seam);
                    if (plate[x - 1][y] == p && plate[x][y - 1] == p) {
                        g.put(x - 1, y - 1, CellGrid.mix(g.get(x - 1, y - 1), c("#fff4c0"), 0.4));
                    }
                }
            }
        }
        gloss(g, cx - rx * 0.4, cy - ry * 0.55, rx * 0.2, ry * 0.15);
    }
}
