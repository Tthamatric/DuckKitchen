package duckkitchen.ui.art;

import static duckkitchen.ui.art.GearParts.*;

import duckkitchen.logic.fishing.Dive;
import java.util.Random;

/** The water, rock, sand and wreck of Shipwreck Bay, and the ledges every map is built from. */
final class BayMap {

    private BayMap() {
    }

    static final int CELL = 3;
    static final int W = (int) Dive.WIDTH / CELL;
    static final int H = (int) (Dive.DEPTH + 60) / CELL;

    static String[] STOPS = {"#80ccc4", "#439cae", "#2b7494", "#215a7c", "#183c5e", "#0e243e"};

    /** Colours and dressing that change from place to place: far rock, far rock edge, sand. */
    static String FAR_ROCK = "#163844", FAR_LIT = "#5c8c8c", FAR_DARK = "#10303e", SAND = "#b49c74";
    static String[] STONE = {"#6c6c78", "#5c5c6c", "#74707c"};
    static String[] MOSS = {"#9cb46c", "#6c8c50", "#48684c", "#4c8c5c", "#7cac6c"};
    static boolean KELP = true;
    static double LIGHT = 1;

    static int water(int y) {
        double at = Math.max(0, Math.min(0.999, y / (double) H)) * (STOPS.length - 1);
        int from = (int) at;
        return mix(c(STOPS[from]), c(STOPS[from + 1]), at - from);
    }

    static double dither(int x, int y) {
        return ShopArt.BAYER[y & 3][x & 3] / 16.0;
    }

    /** Lays a picture on the world, sinking it into the water colour by how deep and far it is. */
    static void sink(CellGrid world, CellGrid art, int left, int top, double haze, boolean shadow) {
        if (shadow) {
            for (int x = 0; x < art.wide; x++) {
                for (int y = 0; y < art.high; y++) {
                    if (art.get(x, y) != 0) {
                        int at = world.get(left + x + 4, top + y + 6);
                        if (at != 0) {
                            world.put(left + x + 4, top + y + 6, mix(at, 0xFF08101e, 0.16));
                        }
                    }
                }
            }
        }
        for (int x = 0; x < art.wide; x++) {
            for (int y = 0; y < art.high; y++) {
                int col = art.get(x, y);
                if (col != 0) {
                    int wy = top + y;
                    double deep = Math.max(0, wy) / (double) H;
                    double f = haze + 0.01 + 0.2 * deep;
                    f = Math.floor(f / 0.06 + dither(x, y)) * 0.06;
                    world.put(left + x, wy, mix(col, water(wy), Math.max(0, Math.min(0.9, f))));
                }
            }
        }
    }

    // ---- water and light ----

    static CellGrid sea() {
        CellGrid w = new CellGrid(W, H);
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int band = (int) Math.floor(y / 14.0 + dither(x, y)) * 14;
                int col = water(band);
                double light = 0;
                for (int i = 0; i < 7; i++) {
                    double centre = i * 108 + 20 + y * 0.32;
                    double wide = 9 + i % 3 * 8 + y * 0.012;
                    double d = Math.abs(x - centre) / wide;
                    if (d < 1) {
                        light += 0.2 * (1 - d * d) * Math.max(0, 1 - y / (420.0 + i % 4 * 90));
                    }
                }
                if (y < 70) {
                    double net = Math.sin(x * 0.11 + Math.sin(y * 0.17) * 2) + Math.sin(y * 0.23 + Math.sin(x * 0.07) * 3);
                    if (Math.abs(net) < 0.22) {
                        light += 0.28 * (1 - y / 70.0);
                    }
                }
                light = Math.floor(light / 0.05 + dither(x, y)) * 0.05;
                w.put(x, y, mix(col, c("#e4fff4"), Math.max(0, Math.min(0.55, light * LIGHT))));
            }
        }
        return w;
    }

    /** Ragged cliffs far behind, down both sides of the bay, with shelves that catch the light. */
    static void far(CellGrid w, long seed, double haze, int reach) {
        Random random = new Random(seed);
        for (int side = 0; side < 2; side++) {
            CellGrid art = new CellGrid(reach, H - 90);
            double phase = random.nextDouble() * 6;
            for (int y = 0; y < art.high; y++) {
                double half = reach * (0.18 + 0.34 * y / art.high + 0.2 * Math.sin(y * 0.021 + phase)
                        + 0.12 * Math.sin(y * 0.067 + phase * 2)) + 5 * noise((int) seed + side, y / 5)
                        + (y % 90 < 8 ? 12 - y % 90 : 0);
                half *= Math.min(1, y / 60.0);
                for (int x = 0; x < half; x++) {
                    art.put(side == 0 ? x : reach - 1 - x, y, c(FAR_ROCK));
                }
            }
            for (int x = 0; x < reach; x++) {
                for (int y = 1; y < art.high; y++) {
                    if (art.get(x, y) != 0 && art.get(x, y - 1) == 0) {
                        art.put(x, y, c(FAR_LIT));
                    } else if (art.get(x, y) != 0 && noise(x / 4, y / 3) > 0.7) {
                        art.put(x, y, c(FAR_DARK));
                    }
                }
            }
            sink(w, art, side == 0 ? 0 : W - reach, 90, haze, false);
        }
    }

    /** Tall stacks of rock standing in the distance, ragged at the sides. */
    static void pillars(CellGrid w) {
        Random random = new Random(21);
        for (int i = 0; i < 7; i++) {
            int wide = 90 + random.nextInt(60), high = 180 + (i * 3 % 7) * 95 + random.nextInt(60);
            CellGrid art = new CellGrid(wide, high);
            double phase = random.nextDouble() * 6;
            for (int y = 3; y < high; y++) {
                double up = y / (double) high;
                double half = wide * (0.05 + 0.45 * up * up * up + 0.1 * up) * (1 + 0.2 * Math.sin(y * 0.07 + phase))
                        + 3 * noise(i, y / 3) + (y % 70 < 7 ? 7 - y % 70 : 0) + Math.min(0, y - 14) * 0.5;
                double mid = wide / 2.0 + 4 * Math.sin(y * 0.035 + phase);
                art.box(mid - half, y, half * 2, 1, c("#143440"));
            }
            for (int x = 0; x < wide; x++) {
                for (int y = 1; y < high; y++) {
                    if (art.get(x, y) != 0 && (art.get(x, y - 1) == 0 || art.get(x - 1, y) == 0)) {
                        art.put(x, y, c("#4c8488"));
                    } else if (art.get(x, y) != 0 && noise(x / 4, y / 3) > 0.7) {
                        art.put(x, y, c("#0e2834"));
                    }
                }
            }
            int x = 40 + i * 80 - wide / 2 + random.nextInt(30);
            int y = H - high - 12;
            sink(w, art, x, y, i % 2 == 0 ? 0.42 : 0.58, false);
        }
    }

    static void glow(CellGrid w, int cx, int cy, int r, int colour, double strength) {
        for (int x = cx - r; x <= cx + r; x++) {
            for (int y = cy - r; y <= cy + r; y++) {
                double d = Math.hypot(x - cx, y - cy) / r;
                if (d < 1 && x >= 0 && y >= 0 && x < W && y < H) {
                    double a = Math.floor((1 - d) * (1 - d) * strength / 0.04 + dither(x, y)) * 0.04;
                    w.put(x, y, mix(w.get(x, y), colour, Math.max(0, Math.min(0.7, a))));
                }
            }
        }
    }

    // ---- growing things ----

    static CellGrid branchCoral(String hex, int seed) {
        CellGrid g = new CellGrid(36, 34);
        Random random = new Random(seed);
        for (int i = 0; i < 6; i++) {
            double x = 18 + (i - 2.5) * 2;
            double tx = 18 + (i - 2.5) * 6 + random.nextInt(5) - 2;
            double ty = 5 + random.nextInt(10);
            GearArt.rod3(g, hex, false, bez(2.4, 1, x, 32, x, 24, tx, 22, tx, ty));
            GearArt.rod3(g, hex, false, (x + tx) / 2, 22, 1.3, tx + (i < 3 ? -5 : 5), 15 + random.nextInt(4), 0.7);
        }
        GearArt.grit(g, 0.45, 0.2);
        g.outline(c("#2a1c2c"));
        return g;
    }

    static CellGrid brainCoral(String hex) {
        CellGrid g = new CellGrid(32, 20);
        ball(g, hex, 16, 20, 15);
        for (int x = 0; x < 32; x++) {
            for (int y = 0; y < 20; y++) {
                if (g.get(x, y) != 0 && Math.abs(Math.sin(x * 0.8 + 2.2 * Math.sin(y * 0.6))
                        + Math.sin(y * 0.9 + x * 0.2)) < 0.35) {
                    g.put(x, y, mix(g.get(x, y), SHADOW, 0.4));
                }
            }
        }
        g.outline(c("#2a1c2c"));
        return g;
    }

    static CellGrid fanCoral(String hex) {
        CellGrid g = new CellGrid(34, 30);
        for (int i = -5; i <= 5; i++) {
            double a = -Math.PI / 2 + i * 0.24;
            double r = 26 - Math.abs(i) * 1.4;
            GearArt.rod3(g, hex, false, bez(0.9, 0.5, 17, 28, 17, 22, 17 + Math.cos(a) * r * 0.7,
                    28 + Math.sin(a) * r * 0.8, 17 + Math.cos(a) * r, 28 + Math.sin(a) * r));
        }
        for (double r = 7; r < 24; r += 4.5) {
            for (int k = 0; k < 90; k++) {
                double a = -Math.PI / 2 + (k - 45) * 0.028;
                g.put((int) (17 + Math.cos(a) * r), (int) (28 + Math.sin(a) * r), mix(c(hex), SHADOW, 0.25));
            }
        }
        g.outline(c("#2a1c2c"));
        return g;
    }

    static CellGrid sponges(String hex) {
        CellGrid g = new CellGrid(30, 30);
        int[][] tubes = {{7, 12, 4}, {16, 4, 5}, {24, 15, 4}};
        for (int[] t : tubes) {
            GearArt.rod3(g, hex, false, t[0], t[1] + 2, t[2], t[0] + (t[0] - 15) * -0.1, 29, t[2] - 1);
            GearArt.grit(g, 0.5, 0.22);
            disc(g, "#e0cc9c", t[0], t[1] + 1, t[2], t[2] * 0.5);
            disc(g, "#2c1c24", t[0], t[1] + 1.4, t[2] - 1.6, t[2] * 0.3);
        }
        g.outline(c("#2a1c2c"));
        return g;
    }

    static CellGrid kelp(int tall, int seed) {
        CellGrid g = new CellGrid(44, tall + 4);
        Random random = new Random(seed);
        String[] greens = {"#2c6444", "#3c7c48", "#548c4c"};
        for (int i = 0; i < 5; i++) {
            double root = 18 + i * 2;
            int high = (int) (tall * (0.55 + random.nextDouble() * 0.45));
            double lean = (i - 2) * 5;
            int base = c(greens[i % 3]);
            for (int k = 0; k < high; k++) {
                double up = k / (double) high;
                double mid = root + lean * up + Math.sin(k * 0.16 + i * 2) * 3.4 * up;
                double half = 0.6 + 2.8 * Math.sin(Math.PI * Math.min(0.96, up * 0.8 + 0.12))
                        + Math.sin(k * 0.7 + i) * 0.5;
                int y = tall + 3 - k;
                for (int x = (int) (mid - half); x <= mid + half; x++) {
                    double side = (x - mid) / Math.max(1, half);
                    int col = Math.abs(x - mid) < 0.7 ? mix(base, SHADOW, 0.35)
                            : lit(base, -side * 0.5 + (k % 7 < 2 ? -0.35 : 0.05), x, y);
                    g.put(x, y, col);
                }
            }
        }
        g.outline(c("#10241c"));
        return g;
    }

    static final String[] HUES = {"#b8686c", "#c0844c", "#8c6494", "#4c9484", "#b89c54", "#5c7cac"};

    static void reefLife(CellGrid w, int x, int floorY, int which, double haze) {
        String hue = HUES[Math.floorMod(which * 5 + 1, HUES.length)];
        CellGrid art = switch (Math.floorMod(which, 4)) {
            case 0 -> branchCoral(hue, which);
            case 1 -> brainCoral(hue);
            case 2 -> fanCoral(hue);
            default -> sponges(hue);
        };
        sink(w, art, x - art.wide / 2, floorY - art.high + 3, haze, false);
    }

    // ---- rock ledges ----

    /** A ledge of layered, cracked stone with weed on top and weed hanging under it. */
    static CellGrid ledge(int wide, int high, int seed) {
        CellGrid g = new CellGrid(wide + 12, high + 34);
        Random random = new Random(seed);
        CellGrid m = new CellGrid(g.wide, g.high);
        m.round(6, 8, wide, high - 2, 5, 1);
        for (int x = 10; x < wide + 2; x += 7) {
            m.oval(x, 9 + random.nextInt(3), 5 + random.nextInt(4), 3 + random.nextInt(2), 1);
            m.oval(x + 3, 6 + high - 2 + random.nextInt(3), 4 + random.nextInt(5), 3 + random.nextInt(5), 1);
        }
        int bottom = high + 20;
        for (int x = 0; x < g.wide; x++) {
            int top = -1, low = -1;
            for (int y = 0; y < bottom; y++) {
                if (m.get(x, y) != 0) {
                    low = y;
                    if (top < 0) {
                        top = y;
                    }
                }
            }
            for (int y = Math.max(0, top); top >= 0 && y <= low; y++) {
                if (m.get(x, y) == 0) {
                    continue;
                }
                double t = (y - top) / (double) Math.max(1, low - top);
                int layer = (int) ((y + 2.2 * Math.sin(x * 0.09) + noise(x / 9, 3) * 2) / 5);
                int col = c(STONE[layer % 3]);
                double light = 0.55 - t * 1.3 + (noise(x / 4, y / 3) - 0.5) * 0.5;
                col = lit(col, light, x, y);
                int next = (int) ((y + 1 + 2.2 * Math.sin(x * 0.09) + noise(x / 9, 3) * 2) / 5);
                if (next != layer) {
                    col = mix(col, SHADOW, 0.35);
                }
                double n = noise(x, y);
                if (n > 0.9) {
                    col = mix(col, SHINE, 0.2);
                } else if (n < 0.1) {
                    col = mix(col, SHADOW, 0.25);
                }
                g.put(x, y, col);
            }
        }
        for (int x = 11; x < wide; x += 9 + random.nextInt(8)) {
            int r = 4 + random.nextInt(Math.max(2, high / 2));
            int y = 9 + r / 2 + random.nextInt(Math.max(1, high - r));
            ball(g, STONE[random.nextInt(3)], x, y, r);
            for (int k = 0; k < r * r / 2; k++) {
                int sx = x + random.nextInt(r * 2) - r, sy = y + random.nextInt(r * 2) - r;
                if (g.get(sx, sy) != 0 && g.get(sx, sy) != DARK) {
                    g.put(sx, sy, mix(g.get(sx, sy), random.nextBoolean() ? SHINE : SHADOW, 0.22));
                }
            }
        }
        for (int i = 0; i < wide / 22; i++) {
            double x = 12 + random.nextInt(wide - 12), y = 11 + random.nextInt(Math.max(2, high - 10));
            for (int k = 0; k < 3; k++) {
                double nx = x + random.nextInt(5) - 2, ny = y + 2 + random.nextInt(3);
                mark(g, SHADOW, 0.55, x, y, nx, ny);
                x = nx;
                y = ny;
            }
        }
        for (int i = 0; i < wide / 18; i++) {
            int x = 10 + random.nextInt(wide - 8), y = 10 + random.nextInt(Math.max(2, high - 6));
            ball(g, "#c4bca8", x, y, 1.8);
            g.put(x, y, c("#4c4440"));
        }
        for (int x = 0; x < g.wide; x++) {
            int top = 0;
            while (top < g.high && g.get(x, top) == 0) {
                top++;
            }
            if (top >= g.high) {
                continue;
            }
            int deep = 2 + (int) (noise(x / 3, seed) * 4);
            for (int k = 0; k < deep; k++) {
                g.put(x, top + k, c(MOSS[Math.min(k, 2)]));
            }
            if (noise(x, 8) > 0.72) {
                g.put(x, top - 1, c(MOSS[0]));
            }
        }
        g.outline(c("#14101c"));
        for (int x = 14; x < wide; x += 16 + random.nextInt(18)) {
            int from = g.high - 1;
            while (from > 0 && g.get(x, from) == 0) {
                from--;
            }
            int len = 5 + random.nextInt(18);
            for (int k = 0; k < len; k++) {
                int at = x + (int) Math.round(Math.sin(k * 0.45 + x) * 1.6);
                g.put(at, from + k, c(MOSS[3]));
                if (k % 4 == 1) {
                    g.put(at + 1, from + k, c(MOSS[4]));
                    g.put(at + 2, from + k + 1, c(MOSS[4]));
                }
            }
        }
        return g;
    }

    // ---- the wreck ----

    static CellGrid wreck() {
        CellGrid g = new CellGrid(190, 250);
        // masts and spars
        GearArt.rod3(g, "#6c4c34", false, 92, 4, 3, 96, 190, 5);
        GearArt.grit(g, 0.4, 0.16);
        GearArt.rod3(g, "#6c4c34", false, 40, 40, 2, 148, 34, 2.4);
        GearArt.rod3(g, "#5c4030", false, 142, 110, 2, 160, 188, 3.4);
        // torn sail
        CellGrid m = new CellGrid(g.wide, g.high);
        m.poly(1, 48, 40, 142, 36, 134, 70, 138, 112, 122, 100, 116, 126, 100, 104, 80, 118, 68, 96, 54, 108, 58, 70);
        m.oval(78, 70, 5, 8, 0);
        m.oval(116, 84, 4, 6, 0);
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (m.get(x, y) != 0) {
                    double fold = Math.sin((x - 48) * 0.19 + Math.sin(y * 0.05) * 1.4);
                    int col = lit(c("#b8ac90"), fold * 0.62 - 0.08, x, y);
                    if (noise(x / 5, y / 6) > 0.8) {
                        col = mix(col, c("#6c7458"), 0.35);
                    }
                    if (m.get(x, y + 1) == 0 || m.get(x - 1, y) == 0 || m.get(x + 1, y) == 0) {
                        col = mix(col, SHADOW, 0.45);
                    }
                    g.put(x, y, col);
                }
            }
        }
        for (int[] rope : new int[][] {{92, 6, 8, 178}, {92, 6, 182, 172}, {40, 40, 14, 176}, {148, 34, 178, 174}}) {
            g.line(rope[0], rope[1], rope[2], rope[3], 1, c("#8c7c5c"));
        }
        // hull: curved planks, the stern broken open
        for (int x = 6; x < 184; x++) {
            double along = (x - 6) / 178.0;
            int top = 180 - (int) (16 * Math.pow(Math.abs(along - 0.45) * 2, 3));
            int low = 244 - (int) (34 * Math.pow(Math.max(0, 0.26 - along) / 0.26, 2)
                    + 48 * Math.pow(Math.max(0, along - 0.7) / 0.3, 2));
            for (int y = top; y < low; y++) {
                double curve = y - top - 7 * Math.sin(along * Math.PI);
                int row = Math.floorMod((int) curve, 8), board = Math.floorDiv((int) curve, 8);
                int base = c(board % 2 == 0 ? "#946848" : "#80563c");
                double light = 0.55 - (y - top) / (double) (low - top) * 1.1 + (row < 2 ? 0.25 : 0);
                int col = lit(base, light, x, y);
                if (row == 0) {
                    col = c("#2c1c1c");
                } else if (noise(x / 7 + board, y) > 0.75) {
                    col = mix(col, SHADOW, 0.22);
                }
                if ((x + board * 23) % 37 == 0) {
                    col = c("#2c1c1c");
                } else if ((x + board * 23) % 37 == 3 && row == 4) {
                    col = c("#9c9488");
                }
                if (noise(x / 4, y / 3) > 0.84 && y > low - 24) {
                    col = mix(col, c("#4c6c48"), 0.7);
                }
                g.put(x, y, col);
            }
            g.box(x, top - 3, 1, 3, c(x % 4 == 0 ? "#8c6448" : "#7c5640"));
            g.put(x, top - 3, c("#b08c68"));
            if (x % 13 == 6 && (x < 130 || x > 160)) {
                g.box(x, top - 13, 3, 10, c("#6c4a38"));
                g.box(x, top - 14, 3, 2, c("#a47c5c"));
            }
        }
        CellGrid hole = new CellGrid(g.wide, g.high);
        hole.poly(1, 146, 182, 180, 188, 166, 200, 176, 210, 158, 224, 162, 212, 142, 202, 152, 194);
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (hole.get(x, y) != 0) {
                    g.put(x, y, c(x % 9 < 3 && g.get(x, y) != 0 ? "#4c342c" : "#140c14"));
                }
            }
        }
        for (int x : new int[] {46, 80, 114}) {
            ball(g, "#8c6c38", x, 214, 9);
            disc(g, "#0c2430", x, 214, 6, 6);
            mark(g, SHINE, 0.55, x - 4, 212, x - 1, 209);
            for (int[] r : new int[][] {{0, -8}, {8, 0}, {0, 8}, {-8, 0}}) {
                g.put(x + r[0], 214 + r[1], c("#e0cc94"));
            }
        }
        // iron anchor against the hull, and an open chest
        GearArt.rod3(g, "#7c8490", true, circle(20, 196, 5, 5, 1.8));
        GearArt.rod3(g, "#7c8490", true, 20, 201, 2.6, 26, 236, 2.6);
        GearArt.rod3(g, "#7c8490", true, bez(2.4, 2.4, 10, 228, 16, 250, 40, 246, 42, 224));
        GearArt.rod3(g, "#8c6440", false, 12, 208, 2, 32, 204, 2);
        GearArt.slab3(g, "#8c5834", 150, 230, 184, 230, 182, 249, 152, 249);
        GearArt.grain3(g, true);
        GearArt.slab3(g, "#6c4028", 148, 214, 180, 210, 184, 230, 150, 230);
        for (int x = 153; x < 181; x += 4) {
            ball(g, "#e0b440", x, 230 + x % 3, 2.6);
        }
        for (int x : new int[] {157, 175}) {
            g.box(x, 230, 3, 19, c("#c89838"));
        }
        for (int x = 14; x < 170; x += 11) {
            for (int k = 0; k < 7 + x % 11; k++) {
                int at = x + (int) Math.round(Math.sin(k * 0.5 + x));
                g.put(at, 168 + k + Math.abs(x - 90) / 14, c(k % 4 == 0 ? "#7cac6c" : "#4c7c54"));
            }
        }
        g.outline(c("#100c14"));
        return g;
    }

    // ---- the floor ----

    static void floor(CellGrid w) {
        int base = H - 34;
        CellGrid g = new CellGrid(W, 46);
        for (int x = 0; x < W; x++) {
            int top = 10 + (int) Math.round(4 * Math.sin(x * 0.031) + 2 * Math.sin(x * 0.12));
            for (int y = top; y < g.high; y++) {
                int deep = y - top;
                double ripple = Math.sin(x * 0.16 + deep * 0.7 + Math.sin(x * 0.03) * 3);
                double light = ripple * 0.4 - deep * 0.018 + (deep == 0 ? 0.6 : 0);
                int col = lit(c(SAND), light, x, y);
                double n = noise(x, y);
                if (n > 0.93) {
                    col = mix(col, SHINE, 0.35);
                } else if (n < 0.08) {
                    col = mix(col, SHADOW, 0.3);
                }
                g.put(x, y, col);
            }
        }
        sink(w, g, 0, base - 10, -0.12, false);
        Random random = new Random(11);
        for (int i = 0; i < 34; i++) {
            CellGrid thing = new CellGrid(22, 14);
            int kind = i % 4;
            if (kind == 0) {
                ball(thing, "#7c7884", 8, 10, 5);
                ball(thing, "#8c8690", 15, 11, 3.5);
                GearArt.rod3(thing, "#6c6874", false, 3, 12, 2);
            } else if (kind == 1) {
                GearArt.disc3(thing, i % 8 == 1 ? "#d8b4a8" : "#d8ccb0", 11, 9, 7, 5);
                for (int k = -5; k <= 5; k += 2) {
                    mark(thing, SHADOW, 0.35, 11, 13, 11 + k, 5);
                }
            } else if (kind == 2) {
                double[] p = new double[20];
                for (int k = 0; k < 10; k++) {
                    double a = -Math.PI / 2 + k * Math.PI / 5;
                    double r = k % 2 == 0 ? 9 : 3.6;
                    p[k * 2] = 11 + Math.cos(a) * r;
                    p[k * 2 + 1] = 8 + Math.sin(a) * r * 0.6;
                }
                GearArt.slab3(thing, i % 8 == 2 ? "#b8644c" : "#a85c74", p);
                GearArt.grit(thing, 0.45, 0.2);
            } else {
                for (int k = 0; k < 3; k++) {
                    disc(thing, "#c0983c", 6 + k * 5, 9 + k % 2 * 2, 3, 2);
                    thing.put(5 + k * 5, 8 + k % 2 * 2, c("#fff0a8"));
                }
            }
            thing.outline(c("#241820"));
            sink(w, thing, 4 + i * 19 + random.nextInt(8), base + random.nextInt(14), -0.1, true);
        }
        for (int x = 24; KELP && x < W; x += 90) {
            CellGrid k = kelp(34 + x % 26, x);
            sink(w, k, x, base - k.high + 10, 0, false);
        }
    }

    // ---- the whole bay ----

    static String[] TOP = {"#c8c0a4", "#948c78", "#585464"};

    /** The flat top of a ledge, seen a little from above, with the shadow of what stands on it. */
    static void plateau(CellGrid w, int cx, int cy, int rx, int ry) {
        for (int x = cx - rx; x <= cx + rx + 4; x++) {
            for (int y = cy - ry - 2; y <= cy + ry + 3; y++) {
                if (x < 0 || y < 0 || x >= W || y >= H) {
                    continue;
                }
                double ragged = 1 + 0.22 * (noise((x - cx) / 5, cy) - 0.5);
                double d = Math.hypot((x - cx) / (double) rx, (y - cy) / (double) ry) * ragged;
                double under = Math.hypot((x - cx) / (double) rx, (y - cy - 3) / (double) ry) * ragged;
                if (d <= 1) {
                    int col = c(d > 0.9 && y < cy ? TOP[0] : y > cy + ry / 2 ? TOP[2] : TOP[1]);
                    col = lit(col, (cx - x) / (double) rx * 0.3 + (noise(x / 3, y / 2) - 0.5) * 0.7, x, y);
                    double shade = Math.hypot((x - cx - 5) / (rx * 0.78), (y - cy - 1) / (ry * 0.6));
                    if (shade < 1) {
                        col = mix(col, c("#0c1020"), shade < 0.7 ? 0.45 : 0.25);
                    }
                    if (noise(x / 4, y / 2 + 7) > 0.74) {
                        col = mix(col, c("#5c8450"), 0.7);
                    }
                    w.put(x, y, col);
                } else if (under <= 1) {
                    w.put(x, y, c("#1c1828"));
                }
            }
        }
    }

    static boolean landmarkOn(duckkitchen.logic.fishing.Solid rock) {
        for (int[] at : PlaceProps.AT) {
            if (at[0] > rock.x() && at[0] < rock.x() + rock.width() && Math.abs(at[1] - rock.y()) < 10) {
                return true;
            }
        }
        return false;
    }

    static CellGrid world() {
        CellGrid w = sea();
        far(w, 5, 0.42, 150);
        pillars(w);
        far(w, 9, 0.14, 92);
        floor(w);
        CellGrid ship = wreck();
        sink(w, ship, 940 / CELL - 8, H - 30 - ship.high + 4, -0.1, true);
        int sx = 940 / CELL - 8, sy = H - 30 - ship.high + 4;
        glow(w, sx + 96, sy + 150, 170, c("#7cc8c8"), 0.3);
        glow(w, sx + 80, sy + 214, 26, c("#ffcc70"), 0.75);
        for (int x = 60; x < W; x += 137) {
            glow(w, x, H - 30, 26, c(x % 2 == 0 ? "#5cf0d0" : "#a88cff"), 0.5);
        }
        for (int i = 0; i < Dive.SOLIDS.size(); i++) {
            var rock = Dive.SOLIDS.get(i);
            int x = (int) rock.x() / CELL, y = (int) rock.y() / CELL;
            int wide = (int) rock.width() / CELL, high = (int) rock.height() / CELL;
            if (i == 2 || i == 3) {
                CellGrid wood = new CellGrid(wide + 2, high + 2);
                GearArt.slab3(wood, "#7c583c", 1, 1, wide + 1, 1, wide + 1, high + 1, 1, high + 1);
                GearArt.grain3(wood, i == 3);
                wood.outline(c("#140c10"));
                sink(w, wood, x - 1, y - 1, 0, true);
                continue;
            }
            int moss = y;
            if (landmarkOn(rock)) {
                sink(w, ledge(wide, high, i * 17 + 3), x - 6, y - 8, 0, true);
                continue;
            }
            reefLife(w, x + wide / 5, moss, i * 3, 0.04);
            reefLife(w, x + wide * 3 / 5, moss, i * 3 + 1, 0.0);
            if (i % 2 == 0) {
                reefLife(w, x + wide / 2, moss, i + 2, 0.12);
            }
            sink(w, ledge(wide, high, i * 17 + 3), x - 6, y - 8, 0, true);
            CellGrid k = kelp(30 + i % 4 * 7, i);
            sink(w, k, x + wide - 10 - k.wide / 2, y - k.high + 6, 0, false);
        }
        for (int i = 0; i < 260; i++) {
            int x = 4 + (int) (noise(i, 5) * (W - 8)), y = 20 + (int) (noise(i, 6) * (H - 60));
            int r = 1 + i % 3;
            for (int k = 0; k < 24; k++) {
                int bx = x + (int) Math.round(Math.cos(k / 3.8) * r), by = y + (int) Math.round(Math.sin(k / 3.8) * r);
                w.put(bx, by, mix(w.get(bx, by), c("#d8fff8"), by < y ? 0.55 : 0.28));
            }
        }
        for (int i = 0; i < 900; i++) {
            int x = (int) (noise(i, 1) * W), y = (int) (noise(i, 2) * H);
            boolean glow = y > H * 0.55 && i % 9 == 0;
            w.put(x, y, mix(w.get(x, y), c(glow ? "#9cfce0" : "#e4f8f4"), glow ? 0.8 : 0.35));
        }
        for (int i = 0; i < PlaceProps.AT.length; i++) {
            int x = PlaceProps.AT[i][0] / CELL, y = PlaceProps.AT[i][1] / CELL;
            glow(w, x, y - 36, 62, c(i == 4 ? "#ffa860" : i == 6 ? "#b898ff" : "#ffe8a0"), 0.34);
            plateau(w, x, y + 1, 46, 7);
            sink(w, PlaceProps.art(i), x - PlaceProps.WIDE / 2, y - PlaceProps.HIGH + 5, -0.14, true);
        }
        return w;
    }

    /** Puts back the colours of the bay, which the other maps change. */
    static void resetColours() {
        STOPS = new String[] {"#80ccc4", "#439cae", "#2b7494", "#215a7c", "#183c5e", "#0e243e"};
        FAR_ROCK = "#163844";
        FAR_LIT = "#5c8c8c";
        FAR_DARK = "#10303e";
        SAND = "#b49c74";
        STONE = new String[] {"#6c6c78", "#5c5c6c", "#74707c"};
        MOSS = new String[] {"#9cb46c", "#6c8c50", "#48684c", "#4c8c5c", "#7cac6c"};
        KELP = true;
        LIGHT = 1;
        TOP = new String[] {"#c8c0a4", "#948c78", "#585464"};
    }
}
