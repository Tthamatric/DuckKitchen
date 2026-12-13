package duckkitchen.ui.art;

import static duckkitchen.ui.art.GearParts.*;
import static duckkitchen.ui.art.GearArt.*;
import static duckkitchen.ui.art.PlaceProps.egg;
import static duckkitchen.ui.art.PlaceProps.gloss;
import static duckkitchen.ui.art.BayMap.*;

import duckkitchen.logic.fishing.Dive;
import java.util.Random;

/** The Glowing Deep: giant mushrooms, crystals and a whale lying on the sand. */
final class DeepMap {

    private DeepMap() {
    }

    static final int WW = BayMap.W, HH = BayMap.H;
    static final String[] VIVID = {"#ff4c78", "#ff8c1c", "#a858f0", "#10b8ac", "#ffc81c", "#3c80f8"};

    static void finish(CellGrid g, String ink) {
        PlaceProps.depth(g);
        g.outline(c(ink));
    }

    static void full(CellGrid w, CellGrid art, int x, int y) {
        sink(w, art, x, y, -0.4, true);
    }

    // ---- corals ----

    static CellGrid staghorn(String hex, int seed, int s) {
        CellGrid g = new CellGrid(s, s);
        Random r = new Random(seed);
        double mid = s / 2.0, foot = s - 2;
        for (int i = 0; i < 5; i++) {
            double tx = mid + (i - 2) * s * 0.2 + r.nextInt(5) - 2, ty = 5 + r.nextInt(s / 4) + Math.abs(i - 2) * 3;
            rod3(g, hex, false, bez(s * 0.07, s * 0.04, mid + (i - 2) * 2, foot, mid + (i - 2) * s * 0.08, s * 0.65,
                    tx, s * 0.55, tx, ty));
            double bx = tx + (i < 2 ? -s * 0.13 : s * 0.13);
            rod3(g, hex, false, (tx + mid) / 2, s * 0.58, s * 0.045, bx, s * 0.3 + r.nextInt(6), s * 0.03);
            egg(g, "#fff4e0", tx, ty, s * 0.045, s * 0.045);
            egg(g, "#fff4e0", bx, s * 0.3 + 2, s * 0.035, s * 0.035);
        }
        grit(g, 0.3, 0.12);
        finish(g, "#34182c");
        return g;
    }

    static CellGrid table(String hex, int s) {
        CellGrid g = new CellGrid(s, s * 3 / 4);
        double mid = s / 2.0, high = s * 3 / 4.0;
        rod3(g, hex, false, mid, high - 2, s * 0.1, mid, high * 0.45, s * 0.06);
        for (double[] plate : new double[][] {{0.62, 0.58, 0.28}, {0.42, 0.4, 0.34}, {0.55, 0.22, 0.4}}) {
            double x = s * plate[0], y = high * plate[1], rx = s * plate[2];
            egg(g, hex, x, y, rx, rx * 0.28);
            grit(g, 0.45, 0.22);
            for (double k = -rx + 2; k < rx - 1; k += 4) {
                egg(g, "#fff0d8", x + k, y - rx * 0.22 + Math.abs(k) / rx * rx * 0.16, 1.6, 1.6);
            }
        }
        finish(g, "#34182c");
        return g;
    }

    static CellGrid fan(String hex, int s) {
        CellGrid g = new CellGrid(s, s);
        double mid = s / 2.0, foot = s - 3;
        egg(g, hex, mid, s * 0.44, s * 0.44, s * 0.4);
        for (int x = 0; x < s; x++) {
            for (int y = 0; y < s; y++) {
                if (g.get(x, y) != 0 && g.get(x, y) != DARK) {
                    double a = Math.atan2(foot - y, x - mid), d = Math.hypot(x - mid, foot - y);
                    if (Math.floorMod((int) (a * 16), 3) == 0 && Math.floorMod((int) (d / 3), 3) != 0) {
                        g.put(x, y, 0);
                    }
                }
            }
        }
        for (int i = -3; i <= 3; i++) {
            double a = -Math.PI / 2 + i * 0.32;
            rod3(g, hex, false, bez(s * 0.045, 0.8, mid, foot, mid, s * 0.7, mid + Math.cos(a) * s * 0.3,
                    foot + Math.sin(a) * s * 0.5, mid + Math.cos(a) * s * 0.46, foot + Math.sin(a) * s * 0.84));
        }
        finish(g, "#34182c");
        return g;
    }

    static CellGrid brain(String hex, int s) {
        CellGrid g = new CellGrid(s, s * 2 / 3);
        egg(g, hex, s / 2.0, s * 2 / 3.0, s / 2.0 - 2, s * 0.58);
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (g.get(x, y) != 0 && g.get(x, y) != DARK && Math.abs(Math.sin(x * 0.75 + 2.2 * Math.sin(y * 0.55))
                        + Math.sin(y * 0.85 + x * 0.2)) < 0.4) {
                    g.put(x, y, mix(g.get(x, y), SHADOW, 0.36));
                }
            }
        }
        finish(g, "#34182c");
        return g;
    }

    static CellGrid tubes(String hex, int s) {
        CellGrid g = new CellGrid(s, s);
        for (double[] t : new double[][] {{0.24, 0.42, 0.1}, {0.52, 0.12, 0.13}, {0.77, 0.34, 0.11}}) {
            double x = s * t[0], y = s * t[1], r = s * t[2];
            rod3(g, hex, false, bez(r, r * 0.75, x, y, x - 2, y + s * 0.2, s / 2.0 + (x - s / 2.0) * 0.5, s * 0.75,
                    s / 2.0 + (x - s / 2.0) * 0.3, s - 3));
            grit(g, 0.4, 0.18);
            egg(g, "#fff0c0", x, y, r, r * 0.55);
            egg(g, "#4c2034", x, y + 0.5, r * 0.6, r * 0.32);
        }
        finish(g, "#34182c");
        return g;
    }

    static CellGrid star(String hex, int s) {
        CellGrid g = new CellGrid(s, s);
        double mid = s / 2.0;
        for (int i = 0; i < 5; i++) {
            double a = -Math.PI / 2 + i * Math.PI * 2 / 5;
            rod3(g, hex, false, mid, mid + 1, s * 0.13, mid + Math.cos(a) * s * 0.44, mid + 1 + Math.sin(a) * s * 0.4,
                    s * 0.05);
        }
        for (int i = 0; i < 5; i++) {
            double a = -Math.PI / 2 + i * Math.PI * 2 / 5;
            for (double k = 0.1; k < 0.38; k += 0.12) {
                g.put((int) (mid + Math.cos(a) * s * k), (int) (mid + 1 + Math.sin(a) * s * k), c("#fff0d0"));
            }
        }
        finish(g, "#34182c");
        return g;
    }

    static CellGrid coral(int kind, int hue, int seed, int size) {
        String hex = VIVID[Math.floorMod(hue, VIVID.length)];
        return switch (Math.floorMod(kind, 5)) {
            case 0 -> staghorn(hex, seed, size);
            case 1 -> table(hex, size + 8);
            case 2 -> fan(hex, size);
            case 3 -> brain(hex, size - 6);
            default -> tubes(hex, size - 8);
        };
    }

    // ---- coral island ----

    static CellGrid reefArch() {
        CellGrid g = new CellGrid(250, 170);
        Random r = new Random(5);
        CellGrid m = new CellGrid(250, 170);
        for (int i = 0; i <= 120; i++) {
            double a = Math.PI + i / 120.0 * Math.PI;
            double side = Math.abs(Math.cos(a));
            double size = 13 + 11 * side * side + 6 * noise(i / 5, 3) + r.nextInt(3);
            m.oval(125 + Math.cos(a) * 90, 160 + Math.sin(a) * 108, size, size * 0.92, 1);
        }
        for (int x = 0; x < 250; x++) {
            for (int y = 0; y < 170; y++) {
                if (m.get(x, y) != 0) {
                    double a = Math.atan2(y - 160, x - 125);
                    double across = (Math.hypot((x - 125) / 90.0, (y - 160) / 108.0) - 1) * 5;
                    double light = across * 0.4 * (-Math.sin(a) - Math.cos(a) * 0.6)
                            + (noise(x / 5, y / 4) - 0.5) * 0.7 + (noise(x / 2, y / 2) - 0.5) * 0.35;
                    g.put(x, y, lit(c(noise(x / 11, y / 9) > 0.55 ? "#c8808c" : "#dc9c80"), light, x, y));
                }
            }
        }
        for (int i = 0; i < 90; i++) {
            double a = Math.PI + r.nextDouble() * Math.PI, d = 1 + (r.nextDouble() - 0.5) * 0.22;
            double x = 125 + Math.cos(a) * 90 * d, y = 160 + Math.sin(a) * 108 * d;
            egg(g, i % 3 == 0 ? "#f0b494" : "#a86478", x, y, 1.5 + r.nextInt(3), 1.5 + r.nextInt(2));
        }
        finish(g, "#34182c");
        return g;
    }

    // ---- glowing deep ----

    /** A humpback's bones lying on the sand, head to the left. */
    static CellGrid whale() {
        CellGrid g = new CellGrid(470, 170);
        String bone = "#d8d2c0", behind = "#8c88a4";
        // far side first: lower jaw and ribs
        for (int i = 0; i < 11; i++) {
            double x = 168 + i * 14, y = 66 + i * 1.6;
            rod3(g, behind, false, bez(3, 1.2, x, y, x + 30, y + 14, x + 34, y + 60, x + 12, 156 - i * 2));
        }
        // skull: braincase, the long arched snout and the huge bowed jaw
        egg(g, bone, 122, 80, 30, 24);
        rod3(g, bone, false, bez(13, 2.5, 122, 70, 86, 50, 40, 78, 5, 126));
        rod3(g, bone, false, bez(6, 1.5, 120, 86, 90, 74, 50, 92, 14, 128));
        egg(g, bone, 136, 96, 13, 9);
        egg(g, "#1c1834", 128, 91, 8, 6);
        rod3(g, bone, false, bez(7.5, 3.5, 140, 102, 112, 152, 52, 164, 4, 134));
        for (int x = 40; x < 104; x += 12) {
            mark(g, SHADOW, 0.4, x, 66 + (104 - x) / 3, x + 8, 64 + (104 - x) / 3);
        }
        // spine: every bone with its spine standing up
        for (int i = 0; i < 28; i++) {
            double t = i / 27.0;
            double x = 150 + i * 11.4, y = 68 - 14 * Math.sin(Math.PI * Math.min(1, t * 1.5)) + 78 * t * t;
            double r = 7.5 - 5.2 * t;
            double tall = i < 3 ? 10 : 30 * Math.sin(Math.PI * Math.min(1, 0.12 + t * 0.95));
            rod3(g, bone, false, x, y - r + 2, r * 0.45, x + tall * 0.35, y - r - tall * 0.8, r * 0.25);
            egg(g, bone, x, y, r * 0.95, r * 1.15);
            if (i > 15 && i < 25) {
                rod3(g, bone, false, x + 3, y + r - 1, r * 0.35, x + 9, y + r + 12 - i % 3, r * 0.2);
            }
        }
        // near ribs
        for (int i = 0; i < 12; i++) {
            double x = 160 + i * 13.5, y = 62 - 8 * Math.sin(i / 11.0 * Math.PI) + i * 0.7;
            double low = 160 - Math.abs(i - 4) * 4 - (i > 8 ? (i - 8) * 8 : 0);
            rod3(g, bone, false, bez(4.6, 1.6, x, y, x + 26, y + 10, x + 30, low - 30, x - 2, low));
        }
        // shoulder blade and flipper with its finger bones
        slab3(g, bone, 150, 98, 176, 90, 192, 108, 182, 126, 166, 120);
        rod3(g, bone, false, 174, 122, 7, 188, 138, 6);
        rod3(g, bone, false, 188, 138, 4.5, 212, 150, 3.5);
        rod3(g, bone, false, 184, 144, 4, 204, 160, 3);
        for (int f = 0; f < 4; f++) {
            for (int k = 0; k < 7 - Math.abs(f - 1); k++) {
                egg(g, bone, 214 + k * 9 + (f > 1 ? -4 : 0), 148 + f * 5 + k * (f - 1) * 1.1, 4.6 - k * 0.35,
                        3 - k * 0.2);
            }
        }
        grit(g, 0.15, 0.08);
        for (int[] at : new int[][] {{110, 60, 8}, {200, 54, 6}, {262, 66, 7}, {330, 106, 5}, {232, 132, 5},
            {70, 62, 5}, {66, 156, 6}, {290, 84, 4}}) {
            egg(g, "#48c8b0", at[0], at[1], at[2], at[2] * 0.5);
            grit(g, 0.6, 0.25);
            egg(g, "#d8fff0", at[0] - 2, at[1] - 3, 1.5, 1.5);
        }
        finish(g, "#1c1434");
        return g;
    }

    /** A prop seen by night: bluer and darker, while its warm lights stay lit. */
    static CellGrid night(CellGrid g) {
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                int v = g.get(x, y), r = v >> 16 & 255, gr = v >> 8 & 255, b = v & 255;
                if (v != 0 && v != DARK && !(r > 190 && gr > 140 && b < 150)) {
                    g.put(x, y, mix(v, c("#2c3484"), 0.34));
                }
            }
        }
        return g;
    }

    static void bigJelly(CellGrid w, int x, int y, int wide, int turn, String hex) {
        glow(w, x + wide / 2, y + wide / 3, wide, c(hex), 0.55);
        int[][] jelly = PlaceProps.recolour(PlaceProps.shrink(creature("Jellyfish", false, false), wide), turn);
        CellGrid one = new CellGrid(jelly.length, jelly[0].length);
        swim(one, jelly, 0, 0);
        full(w, one, x, y);
    }

    static CellGrid moonJelly() {
        CellGrid g = new CellGrid(92, 140);
        for (int i = 0; i < 9; i++) {
            double x = 14 + i * 8, end = 96 + (i * 37 % 40), sway = i % 2 == 0 ? 9 : -9;
            rod3(g, i % 2 == 0 ? "#c890e8" : "#e8a8e0", false, bez(1.6, 0.6, x, 40, x + sway, 66, x - sway, 90,
                    x + sway * 0.4, end));
        }
        for (int i = 0; i < 4; i++) {
            double x = 30 + i * 11;
            rod3(g, "#f4c8f0", false, bez(4.5, 1, x, 40, x - 10, 62, x + 12, 76, x - 4 + i * 2, 104 - i % 2 * 12));
        }
        egg(g, "#d8a0ec", 46, 34, 42, 31);
        for (int x = 0; x < 92; x++) {
            for (int y = 40; y < 70; y++) {
                if (g.get(x, y) != 0 && y > 44 + 4 * Math.abs(Math.sin(x * 0.21)) && Math.hypot((x - 46) / 42.0,
                        (y - 34) / 31.0) < 1 && Math.hypot((x - 46) / 36.0, (y - 56) / 17.0) < 1) {
                    g.put(x, y, mix(g.get(x, y), c("#40206c"), 0.45));
                }
            }
        }
        for (int[] at : new int[][] {{46, 17}, {32, 27}, {60, 27}, {46, 37}}) {
            double out = Math.atan2(at[1] - 27, at[0] - 46);
            for (double a = out - 2.2; a < out + 2.2; a += 0.12) {
                g.put((int) (at[0] + Math.cos(a) * 7), (int) (at[1] + Math.sin(a) * 5), c("#fff0ff"));
                g.put((int) (at[0] + Math.cos(a) * 6), (int) (at[1] + Math.sin(a) * 4), c("#f0c0f8"));
            }
        }
        for (int i = -3; i <= 3; i++) {
            mark(g, SHINE, 0.25, 46 + i * 3, 30, 46 + i * 13, 50 - Math.abs(i) * 2);
        }
        gloss(g, 26, 16, 10, 6);
        finish(g, "#241050");
        return g;
    }

    /** Mock switch: the far, middle and near layers that give the deep its depth. */
    static boolean DEPTH;

    /** Lays a shape on the world: faint with a lit left side far away, nearly black close to. */
    static void shape(CellGrid w, CellGrid art, int left, int top, String hue, boolean near) {
        for (int x = 0; x < art.wide; x++) {
            for (int y = 0; y < art.high; y++) {
                int part = art.get(x, y);
                int i = left + x, j = top + y;
                if (part == 0 || i < 0 || j < 0 || i >= WW || j >= HH) {
                    continue;
                }
                boolean edge = art.get(x - 1, y) == 0 || art.get(x, y - 1) == 0;
                if (near) {
                    w.put(i, j, mix(c("#0a0a24"), c(hue), edge ? 0.7 : part == 2 ? 0.3 : 0.08));
                } else {
                    // the foot of a far thing melts into the water
                    double fade = Math.min(1, (art.high - y) / (art.high * 0.45));
                    double a = (edge ? 0.55 : part == 2 ? 0.42 : part == 3 ? 0.95 : 0.22) * fade;
                    w.put(i, j, mix(w.get(i, j), c(hue), Math.floor(a / 0.05 + dither(i, j)) * 0.05));
                }
            }
        }
    }

    /** A tall mushroom: 1 is its body, 2 the lit parts and gills, 3 the glowing dots. */
    static CellGrid giantShroom(int wide, int high, int lean) {
        CellGrid g = new CellGrid(wide + 8, high);
        double cx = wide / 2.0 + 4, cap = wide * 0.34;
        for (int y = (int) cap; y < high; y++) {
            double t = (y - cap) / (high - cap);
            double mid = cx + lean * Math.sin(t * Math.PI), half = wide * (0.06 + 0.05 * t * t);
            for (int x = (int) (mid - half); x <= mid + half; x++) {
                g.put(x, y, x < mid - half * 0.4 ? 2 : 1);
            }
        }
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < cap + 6; y++) {
                double nx = (x - cx) / (wide / 2.0), ny = (y - cap) / cap;
                double lip = 5 * (1 - nx * nx);
                if (nx * nx + ny * ny <= 1 && y <= cap) {
                    g.put(x, y, nx * 0.7 + ny < -0.78 ? 2 : 1);
                } else if (Math.abs(nx) < 0.96 && y > cap && y < cap + lip) {
                    g.put(x, y, (int) (x / 3) % 2 == 0 ? 2 : 1);
                }
            }
        }
        for (int i = 0; i < 9; i++) {
            int x = (int) (cx + (noise(i, wide) - 0.5) * wide * 0.7);
            int y = (int) (cap * (0.35 + noise(i, high) * 0.5));
            g.oval(x, y, 1.5 + i % 2, 1.5 + i % 2, 3);
        }
        return g;
    }

    /** A cluster of pointed crystals, each with one lit face. */
    static CellGrid giantCrystals(int wide, int high) {
        CellGrid g = new CellGrid(wide, high);
        double[][] spikes = {{0.22, 0.62, -0.14, 0.09}, {0.78, 0.55, 0.16, 0.1}, {0.38, 0.84, -0.05, 0.11},
            {0.56, 1.0, 0.03, 0.14}, {0.68, 0.38, 0.22, 0.07}};
        for (double[] k : spikes) {
            double x = k[0] * wide, tall = k[1] * high, tip = x + k[2] * wide, half = k[3] * wide;
            double top = high - tall, shoulder = top + half * 1.6;
            g.poly(1, x - half, high, tip - half, shoulder, tip, top, tip + half, shoulder, x + half, high);
            g.poly(2, x - half, high, tip - half, shoulder, tip, top, tip - half * 0.15, shoulder + 3,
                    x - half * 0.2, high);
        }
        return g;
    }

    /** Far away: giant mushrooms and crystals, faint through the water. */
    static void giants(CellGrid w) {
        shape(w, giantShroom(92, 170, 9), -26, 395, "#58b8e8", false);
        shape(w, giantCrystals(96, 140), 470, 430, "#b078f8", false);
        shape(w, giantShroom(66, 120, -7), 70, 640, "#b078f8", false);
        shape(w, giantCrystals(88, 120), 300, 880, "#60a8ff", false);
        shape(w, giantShroom(120, 220, -12), -20, 940, "#58e8d8", false);
        shape(w, giantShroom(88, 190, 10), 455, 990, "#f078c8", false);
        shape(w, giantCrystals(80, 110), 190, 1100, "#b078f8", false);
    }

    /** Close to the eye: a few dark shapes at the edges that the dive slides past. */
    static void near(CellGrid w) {
        shape(w, giantCrystals(86, 96), -30, HH - 92, "#58e8d8", true);
        shape(w, giantCrystals(80, 84), WW - 52, HH - 82, "#f078c8", true);
        shape(w, giantShroom(46, 70, 5), WW - 30, 760, "#60a8ff", true);
        shape(w, giantShroom(42, 62, -5), -22, 590, "#b078f8", true);
    }

    static CellGrid glowingDeep() {
        STOPS = new String[] {"#3c74b4", "#2c5098", "#243478", "#1c1c5c", "#140f44", "#0c0a2c"};
        FAR_ROCK = "#1c1848";
        FAR_LIT = "#5c54b0";
        FAR_DARK = "#141038";
        SAND = "#6c648c";
        STONE = new String[] {"#4c4874", "#38345c", "#5c5488"};
        MOSS = new String[] {"#8cfce0", "#40b8b8", "#2c6c90", "#7c5cc8", "#d49cf8"};
        TOP = new String[] {"#9c94cc", "#6c6498", "#343060"};
        KELP = false;
        LIGHT = 0.8;
        String[] hues = {"#58e8d8", "#b078f8", "#f078c8", "#60a8ff"};
        CellGrid w = sea();
        // Ribbons of light drifting through the dark water.
        for (int band = 0; band < 5; band++) {
            for (int x = 0; x < WW; x++) {
                double mid = 150 + band * 235 + 50 * Math.sin(x * 0.012 + band * 2) + 20 * Math.sin(x * 0.04 + band);
                for (int y = (int) mid - 40; y < mid + 40; y++) {
                    double a = Math.floor((1 - Math.abs(y - mid) / 40) * (0.09 + 0.05 * Math.sin(x * 0.2 + band))
                            / 0.03 + dither(x, y)) * 0.03;
                    if (y >= 0 && y < HH && a > 0) {
                        w.put(x, y, mix(w.get(x, y), c(hues[band % 4]), Math.min(0.3, a)));
                    }
                }
            }
        }
        far(w, 13, 0.4, 160);
        pillars(w);
        if (DEPTH) {
            giants(w);
        }
        far(w, 17, 0.12, 92);
        floor(w);
        glow(w, 220, HH - 80, 190, c("#58a8e8"), 0.35);
        full(w, whale(), 20, HH - 176);
        ReefMap.glowFloor(w, hues);
        int[] marks = {1, 2, 3, 4, 5, 6, 7};
        int small = 0;
        for (int i = 0; i < Dive.SOLIDS.size(); i++) {
            if (i == 2 || i == 3) {
                continue;
            }
            var rock = Dive.SOLIDS.get(i);
            int x = (int) rock.x() / 3, y = (int) rock.y() / 3, wide = (int) rock.width() / 3;
            sink(w, ledge(wide, (int) rock.height() / 3, i * 17 + 3), x - 6, y - 8, -0.1, true);
            int mark = -1;
            for (int k : marks) {
                int[] at = PlaceProps.AT[k];
                if (at[0] > rock.x() && at[0] < rock.x() + rock.width() && Math.abs(at[1] - rock.y()) < 10) {
                    mark = k;
                }
            }
            if (mark >= 0) {
                int cx = x + wide / 2;
                glow(w, cx, y - 36, 78, c(hues[mark % 4]), 0.6);
                plateau(w, cx, y + 1, 46, 7);
                full(w, night(PlaceProps.art(mark)), cx - PlaceProps.WIDE / 2, y - PlaceProps.HIGH + 5);
                continue;
            }
            ReefMap.glowLedge(w, x, y, wide, small++);
        }
        glow(w, 308, 430, 120, c("#c078f0"), 0.6);
        full(w, moonJelly(), 262, 392);
        bigJelly(w, 150, 760, 54, 1, "#58e8d8");
        bigJelly(w, 470, 250, 40, 2, "#f0d878");
        for (int i = 0; i < 9; i++) {
            bigJelly(w, 60 + (int) (noise(i, 11) * (WW - 150)), 90 + (int) (noise(i, 12) * (HH - 340)), 16, i % 3,
                    hues[i % 4]);
        }
        // Trails of plankton and loose sparks.
        for (int trail = 0; trail < 9; trail++) {
            double x = 40 + noise(trail, 31) * (WW - 80), y = 80 + noise(trail, 32) * (HH - 200), a = trail;
            int col = c(hues[trail % 4]);
            for (int k = 0; k < 60; k++) {
                a += Math.sin(k * 0.11 + trail) * 0.12;
                x += Math.cos(a) * 3;
                y += Math.sin(a) * 1.6;
                int px = (int) x, py = (int) y;
                if (px > 0 && py > 0 && px < WW - 2 && py < HH - 2) {
                    w.put(px, py, mix(w.get(px, py), col, 0.2 + k / 80.0));
                }
            }
        }
        for (int i = 0; i < 700; i++) {
            int x = (int) (noise(i, 21) * (WW - 2)), y = (int) (noise(i, 22) * (HH - 2));
            w.put(x, y, mix(w.get(x, y), c(hues[i % 4]), i % 5 == 0 ? 0.95 : 0.55));
        }
        if (DEPTH) {
            near(w);
        }
        return w;
    }
}
