package duckkitchen.ui.art;

import static duckkitchen.ui.art.GearParts.DARK;
import static duckkitchen.ui.art.GearParts.bez;
import static duckkitchen.ui.art.GearParts.c;
import static duckkitchen.ui.art.GearParts.lit;
import static duckkitchen.ui.art.GearParts.mark;
import static duckkitchen.ui.art.GearArt.rod3;
import static duckkitchen.ui.art.PlaceProps.egg;
import static duckkitchen.ui.art.PlaceProps.gloss;

/** A sea turtle with a simple, true shape. */
final class TurtleArt {

    private TurtleArt() {
    }


    // shell, shell patch, skin, far skin, belly, seam
    static final String[][] LOOKS = {
        {"#5c8c4c", "#7cac5c", "#7cb48c", "#4c7c68", "#e8dca0", "#2c4c30"},
        {"#b47434", "#e0a848", "#b0a070", "#7c7050", "#f0dca4", "#5c3414"},
        {"#3c8478", "#58a890", "#88bc9c", "#548474", "#e4e0b0", "#1c4c48"}};

    private static final double[][] SIDE = {{-0.48, -0.5}, {0.02, -0.66}, {0.52, -0.5},
        {-0.72, 0.02}, {-0.24, -0.06}, {0.27, -0.06}, {0.74, 0.02}};
    private static final double[][] ABOVE = {{-0.58, 0}, {-0.19, 0}, {0.21, 0}, {0.6, 0},
        {-0.38, -0.56}, {0.02, -0.6}, {0.42, -0.55}, {-0.38, 0.56}, {0.02, 0.6}, {0.42, 0.55}};

    static CellGrid side(int look) {
        String[] h = LOOKS[look];
        CellGrid g = new CellGrid(108, 76);
        rod3(g, h[3], false, bez(6, 1.5, 40, 40, 38, 22, 52, 10, 74, 6));
        rod3(g, h[3], false, bez(4, 1.5, 84, 46, 92, 40, 98, 40, 104, 44));
        rod3(g, h[2], false, bez(3, 1, 90, 46, 94, 47, 98, 48, 101, 48));
        rod3(g, h[2], false, bez(8, 9, 24, 40, 28, 42, 34, 44, 42, 44));
        egg(g, h[2], 19, 38, 15, 12);
        egg(g, h[4], 62, 50, 31, 8);
        shell(g, h, 63, 41, 34, 21, 0.45);
        rod3(g, h[2], false, bez(8, 2, 40, 49, 34, 62, 46, 72, 68, 70));
        rod3(g, h[2], false, bez(5.5, 2.5, 84, 51, 90, 58, 94, 62, 101, 61));
        face(g, 13, 36);
        // a few soft spots of skin, no scales
        for (int[] at : new int[][] {{23, 31}, {27, 36}, {19, 29}, {43, 60}, {50, 67}, {93, 59}}) {
            g.oval(at[0], at[1], 1.6, 1.4, CellGrid.mix(g.get(at[0], at[1]), c(h[5]), 0.45));
        }
        g.outline(c("#16241c"));
        return g;
    }

    /** Seen from above, as it glides: head to the left, all four flippers out. */
    static CellGrid top(int look) {
        String[] h = LOOKS[look];
        CellGrid g = new CellGrid(108, 84);
        rod3(g, h[2], false, bez(6.5, 1.5, 44, 28, 32, 10, 48, 4, 70, 5));
        rod3(g, h[2], false, bez(6.5, 1.5, 44, 56, 32, 74, 48, 80, 70, 79));
        rod3(g, h[2], false, bez(5, 2.5, 78, 30, 86, 18, 92, 18, 98, 20));
        rod3(g, h[2], false, bez(5, 2.5, 78, 54, 86, 66, 92, 66, 98, 64));
        rod3(g, h[2], false, bez(3, 1, 90, 42, 94, 42, 98, 42, 101, 42));
        rod3(g, h[2], false, bez(7.5, 8.5, 22, 42, 26, 42, 32, 42, 40, 42));
        egg(g, h[2], 18, 42, 13, 11);
        shell(g, h, 62, 42, 31, 23, 9);
        face(g, 13, 37);
        eye(g, 13, 47);
        for (int[] at : new int[][] {{24, 40}, {28, 44}, {52, 9}, {62, 7}, {52, 75}, {62, 77}}) {
            g.oval(at[0], at[1], 1.6, 1.4, CellGrid.mix(g.get(at[0], at[1]), c(h[5]), 0.45));
        }
        g.outline(c("#16241c"));
        return g;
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

    static CellGrid of(int k) {
        return k == 2 ? top(2) : side(k);
    }
}
