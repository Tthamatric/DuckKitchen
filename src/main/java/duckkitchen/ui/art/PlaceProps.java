package duckkitchen.ui.art;

import static duckkitchen.ui.art.GearParts.*;
import static duckkitchen.ui.art.GearArt.*;

import java.util.Random;

/** The eight little places of the sunken duck town. */
final class PlaceProps {

    private PlaceProps() {
    }

    static final int WIDE = 104, HIGH = 84;
    /** Where the game stands each one: middle and bottom, in water pixels. */
    static final int[][] AT = {{260, 524}, {1760, 804}, {1295, 1014}, {1730, 1454}, {190, 2154}, {670, 2454},
        {210, 3104}, {1710, 3354}};

    // ---- brushes ----

    /** A rounded body lit from the upper left. */
    static void egg(CellGrid g, String hex, double cx, double cy, double rx, double ry) {
        int base = c(hex);
        int[][] layer = new int[g.wide][g.high];
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                double nx = (x + 0.5 - cx) / rx, ny = (y + 0.5 - cy) / ry, d = nx * nx + ny * ny;
                if (d <= 1) {
                    double light = -0.55 * nx - 0.7 * ny + 0.45 * Math.sqrt(1 - d) - 0.28;
                    layer[x][y] = lit(base, light, x, y);
                }
            }
        }
        commit(g, layer);
        last.set(layer);
    }

    /** An upright round tower or chimney, wider at the foot if the radii differ. */
    static void column(CellGrid g, String hex, double cx, double top, double low, double rTop, double rLow) {
        int base = c(hex);
        int[][] layer = new int[g.wide][g.high];
        for (int y = (int) top; y < low && y < g.high; y++) {
            double r = rTop + (rLow - rTop) * (y - top) / Math.max(1, low - top);
            for (int x = (int) (cx - r); x < cx + r; x++) {
                if (x >= 0 && x < g.wide && y >= 0) {
                    double nx = (x + 0.5 - cx) / r;
                    layer[x][y] = lit(base, 0.12 - nx * 0.75 - (nx > 0.75 ? 0.1 : 0), x, y);
                }
            }
        }
        commit(g, layer);
        last.set(layer);
    }

    static void cracks(CellGrid g, Random random, int many, int x0, int y0, int w, int h) {
        for (int i = 0; i < many; i++) {
            double x = x0 + random.nextInt(w), y = y0 + random.nextInt(h);
            for (int k = 0; k < 3; k++) {
                double nx = x + random.nextInt(5) - 2, ny = y + 1 + random.nextInt(3);
                mark(g, SHADOW, 0.5, x, y, nx, ny);
                x = nx;
                y = ny;
            }
        }
    }

    static void moss(CellGrid g, double x, double y, double r) {
        egg(g, "#5c8c54", x, y, r, r * 0.55);
        grit(g, 0.45, 0.22);
    }

    static void barnacle(CellGrid g, double x, double y, double r) {
        egg(g, "#c8c0ac", x, y, r, r * 0.85);
        g.put((int) x, (int) y, c("#3c3438"));
    }

    static void weed(CellGrid g, double x, double base, double high, String hex, double lean) {
        rod3(g, hex, false, bez(2.2, 0.7, x, base, x - 5 + lean, base - high * 0.35, x + 7 + lean,
                base - high * 0.65, x + lean, base - high));
    }

    static int[][] shrink(int[][] fish, int wide) {
        int high = Math.max(1, fish[0].length * wide / fish.length);
        int[][] out = new int[wide][high];
        for (int x = 0; x < wide; x++) {
            for (int y = 0; y < high; y++) {
                out[x][y] = fish[(int) ((x + 0.5) * fish.length / wide)][(int) ((y + 0.5) * fish[0].length / high)];
            }
        }
        return out;
    }

    /** Turns the colours of a sprite round: 0 as it is, 1 blue-green, 2 yellow. */
    static int[][] recolour(int[][] sprite, int turn) {
        if (turn == 0) {
            return sprite;
        }
        for (int[] column : sprite) {
            for (int y = 0; y < column.length; y++) {
                int v = column[y], r = v >> 16 & 255, gr = v >> 8 & 255, b = v & 255;
                if (v != 0) {
                    int nr = turn == 1 ? gr : r, ng = turn == 1 ? b : b, nb = turn == 1 ? r : gr;
                    column[y] = v & 0xff000000 | nr << 16 | ng << 8 | nb;
                }
            }
        }
        return sprite;
    }

    /** A warm lit window in a wooden or stone frame. */
    static void window(CellGrid g, double cx, double cy, double rx, double ry, String frame) {
        egg(g, frame, cx, cy, rx + 2.4, ry + 2.4);
        disc3(g, "#f0b850", cx, cy, rx, ry);
        egg(g, "#ffe0a0", cx - rx * 0.2, cy - ry * 0.2, rx * 0.55, ry * 0.55);
        g.box(cx - 0.5, cy - ry, 1, ry * 2, c("#4c3024"));
        g.box(cx - rx, cy - 0.5, rx * 2, 1, c("#4c3024"));
    }

    // ---- the eight places ----

    static void conch(CellGrid g) {
        Random random = new Random(3);
        double[][] whorls = {{27, 16, 6, 6}, {33, 25, 12, 10}, {40, 38, 21, 15}, {47, 60, 33, 24}};
        for (double[] w : whorls) {
            egg(g, "#e8a890", w[0], w[1], w[2], w[3]);
            grit(g, 0.3, 0.1);
            for (int k = -2; k <= 2; k++) {
                double x = w[0] + k * w[2] * 0.36;
                mark(g, c("#a85c5c"), 0.45, x - w[2] * 0.15, w[1] - w[3] * 0.7, x + w[2] * 0.2, w[1] + w[3] * 0.6);
            }
            for (int k = -2; k <= 2; k++) {
                double a = -Math.PI / 2 + k * 0.5;
                egg(g, "#f4dcc0", w[0] + Math.cos(a) * w[2] * 0.95, w[1] + Math.sin(a) * w[3] * 0.95,
                        1 + w[2] * 0.07, 1 + w[2] * 0.07);
            }
        }
        egg(g, "#f4c4b4", 63, 63, 18, 21);
        egg(g, "#c86c70", 64, 66, 14, 18);
        slab3(g, "#7c5438", 55, 84, 55, 63, 59, 56, 65, 54, 71, 56, 75, 63, 75, 84);
        grain3(g, false);
        for (int y : new int[] {64, 76}) {
            rod3(g, "#8c8c94", true, 55, y, 1, 68, y, 1);
        }
        ball(g, "#e0b440", 71, 71, 1.8);
        window(g, 32, 61, 7, 8, "#8c6440");
        egg(g, "#d8a070", 89, 74, 9, 8);
        grit(g, 0.35, 0.14);
        mark(g, SHADOW, 0.4, 84, 72, 94, 68);
        for (int k = 0; k < 3; k++) {
            rod3(g, "#c04838", false, bez(1.5, 0.6, 84 + k * 3, 79, 78 + k * 2, 76 + k, 76 + k * 3, 80, 76 + k * 4, 83));
        }
        egg(g, "#d85444", 81, 77, 6, 5);
        egg(g, "#e86050", 74, 74, 5, 4);
        mark(g, DARK, 0.8, 70, 74, 75, 75);
        for (int x : new int[] {79, 84}) {
            rod3(g, "#d85444", false, x, 73, 1, x - 1, 68, 1);
            ball(g, "#2c1c28", x - 1, 67, 1.6);
        }
        for (int i = 0; i < 4; i++) {
            barnacle(g, 20 + random.nextInt(30), 68 + random.nextInt(12), 2.2);
        }
        weed(g, 10, 83, 34, "#4c8c5c", -2);
        weed(g, 15, 83, 22, "#6c9c54", 4);
        moss(g, 22, 81, 9);
    }

    /** The shine of a glazed or wet round surface. */
    static void gloss(CellGrid g, double cx, double cy, double rx, double ry) {
        for (int x = (int) (cx - rx); x <= cx + rx; x++) {
            for (int y = (int) (cy - ry); y <= cy + ry; y++) {
                double d = Math.hypot((x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry);
                if (d < 1 && g.get(x, y) != 0 && g.get(x, y) != DARK) {
                    g.put(x, y, mix(g.get(x, y), c("#ffffff"), d < 0.55 ? 0.78 : (x + y) % 2 == 0 ? 0.45 : 0.25));
                }
            }
        }
    }

    static void idol(CellGrid g) {
        slab3(g, "#8890ac", 12, 70, 94, 70, 94, 84, 12, 84);
        slab3(g, "#b4bcd4", 8, 65, 98, 65, 96, 71, 10, 71);
        for (int x = 34; x < 80; x += 21) {
            mark(g, SHADOW, 0.45, x, 72, x, 83);
        }
        slab3(g, "#e8b848", 38, 74, 68, 74, 68, 81, 38, 81);
        for (int x = 42; x < 66; x += 6) {
            ball(g, "#fff0b0", x, 77.5, 1.3);
        }
        String body = "#ffd02c";
        slab3(g, body, 70, 48, 95, 27, 91, 56, 76, 62);
        egg(g, body, 58, 51, 33, 21);
        egg(g, body, 41, 41, 16, 14);
        egg(g, body, 40, 28, 22, 20);
        gloss(g, 31, 17, 7, 5);
        egg(g, "#ffbc20", 64, 52, 20, 12);
        gloss(g, 57, 46, 7, 3);
        for (int k = 0; k < 3; k++) {
            int x = 61 + k * 6, y = 55 - k * 2;
            mark(g, SHADOW, 0.4, x, y, x + 6, y + 4);
            mark(g, SHADOW, 0.4, x + 6, y + 4, x + 14, y - 1);
        }
        egg(g, "#e85c18", 20, 39, 10, 4);
        egg(g, "#ff8420", 18, 33, 15, 6);
        gloss(g, 14, 31, 6, 2);
        mark(g, SHADOW, 0.6, 6, 36, 28, 36);
        g.box(10, 31, 2, 2, c("#8c3c10"));
        for (int k = 0; k < 2; k++) {
            int x = 29 + k * 17;
            // Happy shut eyes: an arch with a lash at each end.
            for (int[] at : new int[][] {{0, 2}, {1, 1}, {2, 0}, {3, 0}, {4, 0}, {5, 1}, {6, 2}}) {
                g.box(x + at[0], 24 + at[1], 1, 2, c("#3c1c20"));
            }
            egg(g, "#ff8c78", x + (k == 0 ? -1 : 6), 33, 4, 2.4);
        }
        column(g, "#fbf8f0", 43, 11, 17, 13, 12);
        for (int[] puff : new int[][] {{32, 10, 8}, {55, 10, 8}, {43, 9, 11}}) {
            egg(g, "#fffdf6", puff[0], puff[1], puff[2], puff[2] * 0.75);
        }
        for (int x = 35; x < 53; x += 5) {
            mark(g, SHADOW, 0.18, x, 12, x, 16);
        }
        weed(g, 90, 66, 24, "#40a860", -3);
        weed(g, 96, 66, 15, "#78c058", 2);
        moss(g, 17, 70, 8);
        moss(g, 90, 82, 7);
        for (int[] at : new int[][] {{22, 78}, {27, 81}, {82, 76}}) {
            barnacle(g, at[0], at[1], 2);
        }
    }

    /** One anemone: a soft column and plump tentacles ending in round bulbs. */
    static void bulbs(CellGrid g, String hex, String tip, double x, double y, int[][] ends) {
        for (int[] e : ends) {
            double tx = x + e[0], ty = y - e[1];
            rod3(g, hex, false, bez(3.4, 2.4, x + e[0] * 0.2, y + 2, x + e[0] * 0.45, y - e[1] * 0.35,
                    tx - e[0] * 0.15, ty + 7, tx, ty));
            egg(g, tip, tx, ty, 4.2, 4.2);
            gloss(g, tx - 1.4, ty - 1.4, 1.8, 1.8);
        }
    }

    static void anemone(CellGrid g) {
        egg(g, "#9884a0", 52, 83, 45, 17);
        egg(g, "#847090", 20, 78, 17, 11);
        egg(g, "#847090", 87, 79, 15, 10);
        int[][] back = {{-17, 14}, {-12, 23}, {-4, 28}, {5, 28}, {13, 23}, {18, 14}};
        bulbs(g, "#8c5cd0", "#d8b4ff", 53, 56, back);
        column(g, "#8c5cd0", 53, 54, 76, 12, 14);
        // The clownfish sits down inside the middle one.
        swim(g, shrink(creature("Clownfish", false, false), 34), 36, 33);
        bulbs(g, "#8c5cd0", "#d8b4ff", 53, 60, new int[][] {{-15, 5}, {-7, 10}, {9, 9}, {16, 4}});
        int[][] side = {{-13, 9}, {-10, 18}, {-3, 22}, {6, 20}, {12, 12}};
        bulbs(g, "#e8508c", "#ffb8d0", 24, 66, side);
        column(g, "#e8508c", 24, 64, 79, 9, 11);
        bulbs(g, "#e8508c", "#ffb8d0", 24, 69, new int[][] {{-9, 4}, {1, 8}, {10, 3}});
        bulbs(g, "#f08430", "#ffd490", 82, 68, side);
        column(g, "#f08430", 82, 66, 80, 9, 11);
        bulbs(g, "#f08430", "#ffd490", 82, 71, new int[][] {{-9, 4}, {1, 8}, {10, 3}});
        for (int[] at : new int[][] {{24, 74}, {53, 68}, {82, 75}}) {
            gloss(g, at[0] - 5, at[1], 2.2, 3.5);
        }
        moss(g, 38, 80, 8);
        moss(g, 70, 81, 9);
        egg(g, "#ffa040", 40, 79, 4.5, 3.5);
        egg(g, "#ffd8a8", 64, 81, 4, 3);
        weed(g, 6, 83, 28, "#48b068", 3);
        weed(g, 100, 83, 20, "#78c058", -3);
    }

    static void valve(CellGrid g, double hx, double hy, double reach, double rise, String shell, String rib) {
        int ribs = 9;
        double[] edge = new double[(ribs * 2 + 1) * 2 + 2];
        edge[0] = hx;
        edge[1] = hy;
        for (int i = 0; i <= ribs * 2; i++) {
            double a = Math.PI + i * Math.PI / (ribs * 2);
            double r = i % 2 == 0 ? 1 : 0.88;
            edge[2 + i * 2] = hx + Math.cos(a) * reach * r;
            edge[3 + i * 2] = hy + Math.sin(a) * rise * r;
        }
        slab3(g, shell, edge);
        grit(g, 0.35, 0.14);
        for (int i = 0; i <= ribs; i++) {
            double a = Math.PI + i * Math.PI / ribs;
            rod3(g, rib, false, hx + Math.cos(a) * reach * 0.12, hy + Math.sin(a) * rise * 0.12, 1,
                    hx + Math.cos(a) * reach * 0.94, hy + Math.sin(a) * rise * 0.94, 3);
        }
        for (double r = 0.45; r < 0.9; r += 0.2) {
            for (int k = 0; k < 24; k++) {
                double a = Math.PI + k * Math.PI / 24, b = Math.PI + (k + 1) * Math.PI / 24;
                mark(g, SHADOW, 0.3, hx + Math.cos(a) * reach * r, hy + Math.sin(a) * rise * r,
                        hx + Math.cos(b) * reach * r, hy + Math.sin(b) * rise * r);
            }
        }
    }

    static void clam(CellGrid g) {
        Random random = new Random(12);
        valve(g, 52, 54, 46, 48, "#b8a0a8", "#d4c0bc");
        egg(g, "#6c4468", 52, 57, 42, 13);
        egg(g, "#3c88a0", 52, 56, 37, 9);
        for (int i = 0; i < 90; i++) {
            int x = 18 + random.nextInt(68), y = 49 + random.nextInt(15);
            if (g.get(x, y) != DARK && g.get(x, y) != 0) {
                g.put(x, y, c(i % 3 == 0 ? "#9cf0d8" : i % 3 == 1 ? "#385090" : "#d890d0"));
            }
        }
        egg(g, "#ece0e0", 52, 53, 12, 12);
        egg(g, "#fffaf4", 49, 49, 5, 4);
        mark(g, c("#d8a8c8"), 0.7, 56, 62, 62, 55);
        glint(g, 48, 48);
        int ribs = 8;
        slab3(g, "#bca4ac", 8, 60, 16, 66, 24, 60, 33, 67, 42, 61, 52, 68, 62, 61, 71, 67, 80, 60, 88, 66, 96, 60,
                82, 82, 22, 82);
        grit(g, 0.35, 0.14);
        for (int i = 0; i <= ribs; i++) {
            double x = 14 + i * 9.5;
            rod3(g, "#d4c0bc", false, 52 + (i - 4) * 5, 81, 1.6, x, 66, 3);
        }
        for (int y = 70; y < 80; y += 5) {
            mark(g, SHADOW, 0.35, 18 + y / 4, y, 86 - y / 4, y + 1);
        }
        moss(g, 26, 80, 10);
        moss(g, 82, 79, 8);
        for (int i = 0; i < 6; i++) {
            barnacle(g, 24 + random.nextInt(58), 70 + random.nextInt(10), 2);
        }
        weed(g, 7, 83, 26, "#4c8c5c", 2);
        weed(g, 98, 83, 32, "#6c9c54", -3);
    }

    static void vents(CellGrid g) {
        Random random = new Random(17);
        int[][] chimneys = {{24, 38, 8, 15}, {78, 46, 7, 14}, {50, 18, 10, 20}};
        for (int[] ch : chimneys) {
            column(g, "#5c5462", ch[0], ch[1], 84, ch[2], ch[3]);
            grit(g, 0.5, 0.24);
            for (int i = 0; i < 26; i++) {
                int y = ch[1] + 6 + random.nextInt(78 - ch[1]);
                double r = ch[2] + (ch[3] - ch[2]) * (y - ch[1]) / (84.0 - ch[1]);
                egg(g, new String[] {"#6c6270", "#54485c", "#746c6c"}[i % 3], ch[0] + (random.nextDouble() * 1.7
                        - 0.85) * r, y, 2 + random.nextInt(4), 2 + random.nextInt(3));
                grit(g, 0.3, 0.18);
            }
            egg(g, "#b89048", ch[0], ch[1] + 1, ch[2] + 2, 4);
            grit(g, 0.5, 0.25);
            disc3(g, "#241420", ch[0], ch[1], ch[2] - 1, 3);
            egg(g, "#f88c30", ch[0], ch[1] + 0.5, ch[2] - 4, 1.8);
            double x = ch[0] - 2;
            for (int y = ch[1] + 5; y < ch[1] + 22; y += 3) {
                double nx = x + random.nextInt(5) - 2;
                line3(g, y < ch[1] + 12 ? "#ffb040" : "#c8541c", x, y, nx, y + 3);
                x = nx;
            }
        }
        for (int i = 0; i < 9; i++) {
            double x = (i < 5 ? 4 + i * 3.5 : 88 + (i - 5) * 4), top = 60 + random.nextInt(14);
            rod3(g, "#d8d0c4", false, bez(1.8, 1.8, x, 83, x - 2, 76, x + 3, 70, x + random.nextInt(5) - 2, top));
            double tx = g.wide > x ? x : g.wide - 3;
            egg(g, "#c83c44", tx, top - 2, 2.6, 4);
            mark(g, SHINE, 0.4, tx - 1, top - 5, tx - 1, top - 1);
        }
        for (int[] puff : new int[][] {{48, 12, 3}, {55, 6, 2}, {51, 2, 1}, {22, 31, 2}, {27, 24, 3}, {80, 39, 3},
            {75, 31, 2}, {79, 25, 1}}) {
            for (int k = 0; k < 40; k++) {
                double a = k * Math.PI / 20;
                int x = (int) Math.round(puff[0] + Math.cos(a) * puff[2]);
                int y = (int) Math.round(puff[1] + Math.sin(a) * puff[2]);
                if (g.get(x, y) == 0) {
                    g.put(x, y, a > Math.PI ? 0xd0e8fcfc : 0x80b8dce8);
                }
            }
        }
    }

    static void bricks(CellGrid g, int x0, int x1, int y0, int y1) {
        for (int y = y0; y < y1; y += 5) {
            mark(g, SHADOW, 0.35, x0, y, x1, y);
            for (int x = x0 + (y / 5 % 2) * 4; x < x1; x += 8) {
                mark(g, SHADOW, 0.35, x, y, x, y + 4);
                mark(g, SHINE, 0.25, x + 1, y + 1, x + 4, y + 1);
            }
        }
    }

    static void cone(CellGrid g, double cx, double top, double low, double half) {
        face3(g, "#6c5498", 0.55, -0.6, cx, top, cx + half, low, cx - half, low);
        for (int y = (int) top + 5; y < low; y += 4) {
            double w = half * (y - top) / (low - top);
            for (double x = cx - w + (y / 4 % 2) * 2; x < cx + w - 2; x += 4) {
                mark(g, SHADOW, 0.4, x, y - 1, x + 2, y + 1);
                mark(g, SHADOW, 0.4, x + 2, y + 1, x + 4, y - 1);
            }
        }
        rod3(g, "#8c6440", false, cx, top + 1, 0.8, cx, top - 6, 0.8);
        slab3(g, "#d8584c", cx + 1, top - 7, cx + 10, top - 5, cx + 1, top - 2);
    }

    static void castle(CellGrid g) {
        Random random = new Random(31);
        String stone = "#c88478";
        column(g, stone, 52, 36, 84, 25, 25);
        grit(g, 0.3, 0.12);
        bricks(g, 28, 77, 40, 83);
        for (int x = 28; x < 76; x += 10) {
            column(g, stone, x + 3, 30, 37, 3.5, 3.5);
        }
        column(g, stone, 52, 18, 36, 11, 11);
        bricks(g, 42, 63, 20, 36);
        cone(g, 52, 7, 20, 15);
        for (int x : new int[] {20, 84}) {
            column(g, stone, x, 36, 84, 12, 13);
            grit(g, 0.3, 0.12);
            bricks(g, x - 12, x + 13, 40, 83);
            cone(g, x, 18, 38, 17);
            window(g, x, 52, 3.5, 5, "#8c7478");
        }
        window(g, 52, 28, 3.5, 4.5, "#8c7478");
        window(g, 40, 48, 3.5, 4.5, "#8c7478");
        window(g, 64, 48, 3.5, 4.5, "#8c7478");
        egg(g, "#a89498", 52, 68, 12, 13);
        slab3(g, "#6c4430", 43, 84, 43, 68, 46, 61, 52, 58, 58, 61, 61, 68, 61, 84);
        grain3(g, false);
        mark(g, SHADOW, 0.7, 52, 59, 52, 83);
        for (int y : new int[] {68, 78}) {
            rod3(g, "#8c8c94", true, 43, y, 0.9, 49, y, 0.9);
            rod3(g, "#8c8c94", true, 55, y, 0.9, 61, y, 0.9);
        }
        cracks(g, random, 10, 14, 44, 76, 30);
        for (int[] coral : new int[][] {{8, 80, 0}, {33, 82, 1}, {71, 81, 2}, {97, 80, 0}}) {
            String hue = new String[] {"#d86c84", "#e09450", "#58a894"}[coral[2]];
            for (int k = -2; k <= 2; k++) {
                double tx = coral[0] + k * 4 + random.nextInt(3), ty = coral[1] - 8 - random.nextInt(8);
                rod3(g, hue, false, bez(2.2, 1.2, coral[0] + k, 83, coral[0] + k, 78, tx, ty + 6, tx, ty));
            }
        }
        moss(g, 26, 39, 6);
        moss(g, 66, 37, 5);
        weed(g, 3, 83, 40, "#4c8c5c", 3);
    }

    static void jellyTree(CellGrid g) {
        Random random = new Random(41);
        String wood = "#7c5c74";
        rod3(g, wood, false, bez(10, 5, 52, 84, 48, 62, 58, 46, 50, 24));
        rod3(g, wood, false, bez(5, 2, 51, 50, 38, 44, 30, 28, 18, 26));
        rod3(g, wood, false, bez(5, 2, 54, 42, 66, 34, 72, 20, 88, 20));
        rod3(g, wood, false, bez(4, 1.5, 50, 28, 50, 16, 56, 12, 52, 4));
        for (int[] root : new int[][] {{26, 83}, {40, 84}, {68, 84}, {82, 83}}) {
            rod3(g, wood, false, bez(6, 1.5, 51, 70, 51, 80, root[0] + (51 - root[0]) / 3, 78, root[0], root[1]));
        }
        for (int i = 0; i < 70; i++) {
            double x = 30 + random.nextInt(46), y = 14 + random.nextInt(66);
            mark(g, random.nextInt(3) == 0 ? SHINE : SHADOW, 0.35, x, y, x + random.nextInt(3) - 1, y + 4);
        }
        egg(g, "#3c2c44", 52, 62, 4, 6);
        int[][] lamps = {{18, 44, 24, 1}, {52, 24, 22, 0}, {87, 40, 24, 2}};
        for (int[] lamp : lamps) {
            int[][] jelly = recolour(shrink(creature("Jellyfish", false, false), lamp[2]), lamp[3]);
            line3(g, "#b8d8c8", lamp[0], lamp[1] - jelly[0].length / 2 - 10, lamp[0], lamp[1] - jelly[0].length / 2);
            swim(g, jelly, lamp[0] - jelly.length / 2, lamp[1] - jelly[0].length / 2);
        }
        moss(g, 34, 82, 11);
        moss(g, 72, 82, 9);
        moss(g, 28, 29, 5);
        for (int i = 0; i < 6; i++) {
            barnacle(g, 40 + random.nextInt(26), 60 + random.nextInt(20), 1.8);
        }
    }

    static void coin(CellGrid g, double x, double y) {
        egg(g, "#d8a830", x, y, 4, 2.6);
        g.put((int) x - 1, (int) y - 1, c("#fff0a8"));
    }

    static void gem(CellGrid g, String hex, double x, double y, double r) {
        slab3(g, hex, x - r, y, x - r / 2, y - r, x + r / 2, y - r, x + r, y, x, y + r);
        mark(g, SHINE, 0.7, x - r / 2, y - r + 1, x - r + 1, y);
        mark(g, SHADOW, 0.35, x, y + r - 1, x + r / 2, y - r + 1);
    }

    static void chest(CellGrid g) {
        Random random = new Random(53);
        slab3(g, "#7c4c30", 20, 42, 17, 22, 26, 10, 78, 10, 88, 22, 85, 42);
        grain3(g, true);
        slab3(g, "#402430", 24, 42, 23, 24, 30, 16, 74, 16, 82, 24, 81, 42);
        for (int x : new int[] {28, 73}) {
            rod3(g, "#8c8c94", true, bez(2.4, 2.4, x, 42, x - 2, 28, x - 1, 14, x + 3, 11));
        }
        for (int i = 0; i < 80; i++) {
            double x = 24 + random.nextInt(58);
            double hump = 14 * Math.sin(Math.PI * (x - 20) / 66);
            coin(g, x, 47 - random.nextDouble() * Math.max(1, hump));
        }
        gem(g, "#48a8d0", 38, 36, 6);
        gem(g, "#d85070", 66, 38, 5);
        gem(g, "#58b878", 52, 33, 4.5);
        for (int i = 0; i < 15; i++) {
            ball(g, "#ece4e0", 55 + i * 2.2, 40 + Math.sin(i / 14.0 * Math.PI) * 16, 1.5);
        }
        slab3(g, "#9c6438", 18, 46, 88, 46, 86, 83, 20, 83);
        grain3(g, true);
        for (int y = 58; y < 82; y += 12) {
            mark(g, SHADOW, 0.6, 20, y, 86, y);
        }
        slab3(g, "#80808c", 16, 43, 90, 43, 90, 50, 16, 50);
        grit(g, 0.3, 0.12);
        for (int x : new int[] {18, 30, 74, 82}) {
            slab3(g, "#80808c", x, 48, x + 6, 48, x + 6, 84, x, 84);
            for (int y = 54; y < 82; y += 9) {
                ball(g, "#d8b050", x + 3, y, 1.4);
            }
        }
        for (int x = 40; x < 68; x += 8) {
            ball(g, "#d8b050", x, 46.5, 1.4);
        }
        egg(g, "#d8a830", 53, 58, 8, 9);
        disc3(g, "#2c1c1c", 53, 56, 2, 2);
        slab3(g, "#2c1c1c", 52, 57, 54, 57, 55, 63, 51, 63);
        for (int[] at : new int[][] {{8, 80}, {13, 82}, {95, 81}, {99, 79}, {41, 82}, {92, 83}}) {
            coin(g, at[0], at[1]);
        }
        gem(g, "#a874d0", 64, 79, 4);
        weed(g, 5, 83, 40, "#4c8c5c", 2);
        weed(g, 100, 83, 28, "#6c9c54", -3);
        moss(g, 84, 80, 7);
        for (int i = 0; i < 4; i++) {
            barnacle(g, 24 + random.nextInt(56), 70 + random.nextInt(10), 1.9);
        }
    }

    /** Makes a prop stand out: light along the upper left edge, shade on the lower right and at the foot. */
    static void depth(CellGrid g) {
        int[][] out = new int[g.wide][g.high];
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                int col = g.get(x, y);
                if (col != 0 && col != DARK && col >>> 24 == 255) {
                    if (g.get(x - 2, y - 2) == 0 || g.get(x, y - 2) == 0) {
                        col = mix(col, c("#fff4d0"), 0.42);
                    } else if (g.get(x + 4, y + 3) == 0) {
                        col = mix(col, SHADOW, (x + y) % 2 == 0 ? 0.42 : 0.3);
                    } else if (g.get(x + 7, y + 5) == 0) {
                        col = mix(col, SHADOW, 0.16);
                    }
                    double low = (y - (g.high - 20)) / 20.0;
                    if (low > 0) {
                        col = mix(col, SHADOW, low * 0.34);
                    }
                }
                out[x][y] = col;
            }
        }
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                g.put(x, y, out[x][y]);
            }
        }
    }

    static CellGrid art(int i) {
        CellGrid g = new CellGrid(WIDE, HIGH);
        switch (i) {
            case 0 -> conch(g);
            case 1 -> idol(g);
            case 2 -> anemone(g);
            case 3 -> clam(g);
            case 4 -> vents(g);
            case 5 -> castle(g);
            case 6 -> jellyTree(g);
            default -> chest(g);
        }
        depth(g);
        g.outline(c("#140c18"));
        return g;
    }
}
