package duckkitchen.ui.art;

import static duckkitchen.ui.art.GearParts.*;
import static duckkitchen.ui.art.GearArt.*;
import static duckkitchen.ui.art.PlaceProps.egg;
import static duckkitchen.ui.art.PlaceProps.gloss;
import static duckkitchen.ui.art.DeepMap.*;
import static duckkitchen.ui.art.BayMap.*;

import duckkitchen.logic.fishing.Dive;
import java.util.Random;

/** Coral Island, and the light of morning, noon, evening and night over every map. */
final class ReefMap {

    private ReefMap() {
    }

    static final String[] GLOW = {"#58e8d8", "#b078f8", "#f078c8", "#60a8ff"};
    static final String[] REEF = {"#ff4c78", "#ff8c1c", "#a858f0", "#10b8ac", "#ffc81c", "#3c80f8", "#ff6cc0", "#58cc40"};

    /** Rounds a whole prop: lit from the upper left, shaded lower right, then rim light and outline. */
    static CellGrid done(CellGrid g, String ink) {
        int x0 = g.wide, x1 = 0, y0 = g.high, y1 = 0;
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (g.get(x, y) != 0) {
                    x0 = Math.min(x0, x);
                    x1 = Math.max(x1, x);
                    y0 = Math.min(y0, y);
                    y1 = Math.max(y1, y);
                }
            }
        }
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                if (g.get(x, y) == 0 || g.get(x, y) == DARK) {
                    continue;
                }
                double l = ((x - x0) / (double) Math.max(1, x1 - x0) + (y - y0) / (double) Math.max(1, y1 - y0)) - 0.9;
                l = Math.floor(l * 6 + dither(x, y)) / 6;
                g.put(x, y, l < 0 ? mix(g.get(x, y), c("#fffce0"), Math.min(0.28, -l * 0.34))
                        : mix(g.get(x, y), c("#241050"), Math.min(0.34, l * 0.36)));
            }
        }
        finish(g, ink);
        return g;
    }

    // ---- crystals ----

    static void prism(CellGrid g, String hex, double x, double base, double high, double lean, double half) {
        double tx = x + lean, ty = base - high, sh = ty + half * 1.5;
        slab3(g, hex, x - half, base, tx - half, sh, tx, ty, tx + half, sh, x + half, base);
        for (double k = 1; k < half; k++) {
            mark(g, SHINE, 0.45, tx - k, sh + 1, x - k, base);
            mark(g, SHADOW, 0.36, tx + k, sh + 1, x + k, base);
        }
        mark(g, SHINE, 0.9, tx - half + 1, sh, tx, ty + 1);
        mark(g, SHINE, 0.9, tx, ty + 1, x, base - 2);
    }

    static CellGrid crystal(int kind, String hex, int seed) {
        CellGrid g = new CellGrid(60, 60);
        Random r = new Random(seed);
        switch (Math.floorMod(kind, 6)) {
            case 0 -> {
                for (int i : new int[] {0, 4, 1, 3, 2}) {
                    prism(g, hex, 14 + i * 8, 57, 40 - Math.abs(i - 2) * 10 + r.nextInt(8), (i - 2) * 5, 4.5);
                }
            }
            case 1 -> {
                egg(g, "#54487c", 30, 44, 23, 11);
                for (int i : new int[] {0, 6, 1, 5, 2, 4, 3}) {
                    prism(g, hex, 15 + i * 5, 47, 38 - Math.abs(i - 3) * 8 + i % 2 * 4, (i - 3) * 2.2, 3);
                }
                egg(g, "#6c60a0", 30, 52, 24, 7);
                grit(g, 0.5, 0.25);
            }
            case 2 -> {
                for (int i = -4; i <= 4; i += 1) {
                    double a = i * 0.22, len = 26 + (i * i * 7) % 13 + r.nextInt(5);
                    prism(g, hex, 30 + i * 1.5, 57, len, Math.sin(a) * len, 2.6);
                }
            }
            case 3 -> {
                prism(g, hex, 30, 57, 52, 2, 9);
                prism(g, hex, 18, 57, 22, -6, 5);
                prism(g, hex, 43, 57, 28, 6, 5);
                prism(g, hex, 10, 26, 9, -1, 2.5);
                prism(g, hex, 50, 19, 9, 1, 2.5);
            }
            case 4 -> {
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI + i * Math.PI / 7;
                    slab3(g, hex, 30, 48, 30 + Math.cos(a - 0.2) * 18, 46 + Math.sin(a - 0.2) * 22,
                            30 + Math.cos(a) * 28, 46 + Math.sin(a) * 34, 30 + Math.cos(a + 0.2) * 18,
                            46 + Math.sin(a + 0.2) * 22);
                    mark(g, SHINE, 0.8, 30, 46, 30 + Math.cos(a) * 26, 46 + Math.sin(a) * 31);
                }
                egg(g, "#f0ffff", 30, 48, 7, 7);
            }
            default -> {
                for (int[] b : new int[][] {{12, 40, 17}, {30, 42, 15}, {20, 24, 16}, {38, 26, 13}, {31, 12, 11}}) {
                    double x = b[0], y = b[1], s = b[2], u = s * 0.35;
                    slab3(g, hex, x, y + u, x + s, y + u, x + s, y + s + u, x, y + s + u);
                    slab3(g, hex, x, y + u, x + u, y, x + s + u, y, x + s, y + u);
                    mark(g, SHINE, 0.6, x + u, y + 1, x + s + u - 2, y + 1);
                    slab3(g, hex, x + s, y + u, x + s + u, y, x + s + u, y + s, x + s, y + s + u);
                    for (double k = 1; k < u; k++) {
                        mark(g, SHADOW, 0.42, x + s + k, y + u - k + 1, x + s + k, y + s + u - k - 1);
                    }
                }
            }
        }
        gloss(g, 24, 30, 3, 5);
        return done(g, "#140c30");
    }

    // ---- mushrooms ----

    static void stalk(CellGrid g, double x, double foot, double top, double bend, double thick) {
        rod3(g, "#ccc4ec", false, bez(thick, thick * 0.65, x, foot, x - bend, foot - (foot - top) * 0.35,
                x + bend, foot - (foot - top) * 0.65, x, top));
    }

    static void spots(CellGrid g, double cx, double cy, double rx, double ry, int many, int seed) {
        Random r = new Random(seed);
        for (int i = 0; i < many; i++) {
            g.oval(cx + (r.nextDouble() - 0.5) * rx * 1.4, cy - r.nextDouble() * ry * 0.7 + 1,
                    1.2 + r.nextInt(2), 1 + r.nextInt(2) * 0.6, c("#f0fcff"));
        }
    }

    static void gills(CellGrid g, double cx, double cy, double rx, double ry) {
        egg(g, "#e8d8f8", cx, cy, rx, ry);
        for (int i = -6; i <= 6; i++) {
            mark(g, c("#40206c"), 0.45, cx, cy - ry * 0.4, cx + i * rx / 6.0, cy + ry - Math.abs(i) * ry / 9);
        }
    }

    static CellGrid shroom(int kind, String hex, int seed) {
        CellGrid g = new CellGrid(60, 60);
        switch (Math.floorMod(kind, 6)) {
            case 0 -> {
                stalk(g, 14, 57, 40, 3, 3.5);
                egg(g, hex, 14, 38, 11, 8);
                spots(g, 14, 38, 11, 8, 4, seed);
                stalk(g, 34, 57, 20, 5, 6);
                gills(g, 34, 25, 21, 7);
                egg(g, hex, 34, 19, 22, 13);
                spots(g, 34, 19, 22, 13, 9, seed + 1);
            }
            case 1 -> {
                for (int[] m : new int[][] {{13, 28, 10}, {45, 22, 11}, {29, 6, 13}}) {
                    stalk(g, m[0], 57, m[1] + 14, m[0] % 2 == 0 ? 4 : -4, 2.6);
                    slab3(g, hex, m[0] - m[2], m[1] + 22, m[0] - m[2] * 0.75, m[1] + 8, m[0] - 3, m[1], m[0] + 3,
                            m[1], m[0] + m[2] * 0.75, m[1] + 8, m[0] + m[2], m[1] + 22);
                    egg(g, hex, m[0], m[1] + 9, m[2] * 0.72, 9);
                    g.oval(m[0], m[1] + 22, m[2] - 2, 2, c("#f0fcff"));
                    gloss(g, m[0] - 4, m[1] + 8, 2.5, 5);
                }
            }
            case 2 -> {
                stalk(g, 30, 57, 18, 7, 5.5);
                for (int[] m : new int[][] {{18, 44, 15}, {43, 33, 14}, {29, 17, 23}}) {
                    gills(g, m[0], m[1] + 3, m[2], 5);
                    egg(g, hex, m[0], m[1], m[2], 6.5);
                    g.oval(m[0] - m[2] * 0.3, m[1] - 3, m[2] * 0.28, 1.4, c("#f0fcff"));
                }
            }
            case 3 -> {
                int[][] balls = {{10, 51, 7}, {50, 50, 8}, {20, 45, 8}, {41, 43, 9}, {30, 52, 7}, {29, 34, 11},
                    {15, 33, 5}, {46, 27, 6}};
                for (int[] b : balls) {
                    stalk(g, b[0], 57, b[1], 1, 1.6);
                    egg(g, hex, b[0], b[1], b[2], b[2] * 0.92);
                    
                    gloss(g, b[0] - b[2] * 0.4, b[1] - b[2] * 0.3, b[2] * 0.25, b[2] * 0.25);
                }
            }
            case 4 -> {
                stalk(g, 30, 57, 22, 6, 4.5);
                for (int i = -4; i <= 4; i++) {
                    rod3(g, hex, false, bez(1.2, 0.7, 30 + i * 4, 24, 30 + i * 6, 32, 30 + i * 4, 40, 30 + i * 5,
                            44 - Math.abs(i % 2) * 7));
                    g.oval(30 + i * 5, 45 - Math.abs(i % 2) * 7, 1.8, 1.8, c("#f0fcff"));
                }
                egg(g, hex, 30, 18, 23, 16);
                for (int x = 7; x < 54; x += 7) {
                    egg(g, hex, x + 3, 28, 4.5, 3.5);
                }
                for (int i = -2; i <= 2; i++) {
                    mark(g, SHINE, 0.4, 30 + i * 2, 4, 30 + i * 11, 26);
                }
                gloss(g, 20, 11, 6, 4);
            }
            default -> {
                for (int[] m : new int[][] {{8, 24, -9}, {52, 18, 9}, {20, 10, -6}, {41, 33, 7}}) {
                    rod3(g, "#ccc4ec", false, bez(2.8, 1.4, 30, 57, 30 + m[2], 48, m[0] - m[2], m[1] + 18, m[0], m[1]));
                    egg(g, hex, m[0], m[1], 8, 6);
                    spots(g, m[0], m[1], 8, 6, 3, seed + m[0]);
                    egg(g, "#e8d8f8", m[0], m[1] + 5, 6, 1.8);
                }
            }
        }
        return done(g, "#140c30");
    }

    /** One ledge's crystals and mushrooms: every ledge gets its own pair of shapes and colours. */
    static void glowLedge(CellGrid w, int x, int y, int wide, int n) {
        String a = GLOW[n % 4], b = GLOW[(n + 1 + n / 4) % 4];
        CellGrid back = crystal(n, a, n * 7 + 3), front = shroom(n * 5 + 2, b, n + 11);
        boolean flip = n % 2 == 0;
        if (DeepMap.DEPTH) {
            int cx = x + wide / 2;
            BayMap.plateau(w, cx, y + 1, wide / 2 + 5, 7);
            // the light of the pair spills over the top of the rock
            for (int i = cx - wide / 2 - 4; i < cx + wide / 2 + 4; i++) {
                for (int j = y - 5; j < y + 7; j++) {
                    double d = Math.hypot((i - cx) / (wide / 2.0 + 4), (j - y) / 6.0);
                    if (d < 1 && i >= 0 && j >= 0 && i < w.wide && j < w.high) {
                        w.put(i, j, mix(w.get(i, j), c(d < 0.5 ? a : b), (1 - d) * 0.5));
                    }
                }
            }
        }
        glow(w, x + wide / 2, y - 22, 46, c(a), 0.5);
        full(w, back, x + (flip ? 0 : wide - back.wide), y - back.high + 6);
        full(w, front, x + (flip ? wide - front.wide + 2 : -2), y - front.high + 8);
    }

    static void glowFloor(CellGrid w, String[] hues) {
        int[][] at = {{-8, 1, 0}, {34, 0, 1}, {196, 1, 3}, {288, 0, 4}, {478, 1, 4}, {520, 0, 2}, {580, 1, 5}, {455, 0, 5}};
        for (int i = 0; i < at.length; i++) {
            String hue = hues[(i * 3) % 4];
            CellGrid one = at[i][1] == 0 ? crystal(at[i][2], hue, i + 50) : shroom(at[i][2], hue, i + 50);
            glow(w, at[i][0] + 30, HH - 36, 38, c(hue), 0.4);
            full(w, one, at[i][0], HH - 8 - one.high + i % 3 * 4);
        }
    }

    // ---- more kinds of reef life ----

    static CellGrid reefKind(int kind, int hue, int seed) {
        String hex = REEF[Math.floorMod(hue, REEF.length)], other = REEF[Math.floorMod(hue + 3, REEF.length)];
        CellGrid g = new CellGrid(56, 56);
        Random r = new Random(seed);
        switch (Math.floorMod(kind, 12)) {
            case 0 -> {
                return done(staghorn(hex, seed, 48), "#34182c");
            }
            case 1 -> {
                return done(table(hex, 52), "#34182c");
            }
            case 2 -> {
                return done(fan(hex, 50), "#34182c");
            }
            case 3 -> {
                return done(brain(hex, 42), "#34182c");
            }
            case 4 -> {
                return done(tubes(hex, 44), "#34182c");
            }
            case 5 -> { // bubble coral
                for (int i = 0; i < 26; i++) {
                    double a = r.nextDouble() * Math.PI, d = Math.sqrt(r.nextDouble());
                    double x = 28 + Math.cos(a) * 19 * d, y = 46 - Math.sin(a) * 24 * d, s = 5 + r.nextInt(3);
                    egg(g, hex, x, y, s, s);
                    gloss(g, x - 2, y - 2, 2, 2);
                }
            }
            case 6 -> { // lettuce coral: ruffled leaves
                for (int[] leaf : new int[][] {{28, 26, 20}, {16, 38, 15}, {41, 37, 15}, {29, 44, 18}}) {
                    for (int i = -4; i <= 4; i++) {
                        egg(g, hex, leaf[0] + i * leaf[2] / 5.0, leaf[1] + Math.abs(i) * 1.4 + (i & 1) * 3, 5.5, 8);
                    }
                    for (int i = -4; i <= 4; i++) {
                        egg(g, "#fff0d0", leaf[0] + i * leaf[2] / 5.0, leaf[1] + Math.abs(i) * 1.4 + (i & 1) * 3 - 6,
                                3.5, 1.6);
                        mark(g, SHADOW, 0.35, leaf[0] + i * leaf[2] / 5.0, leaf[1] - 2, leaf[0] + i * 1.5, leaf[1] + 12);
                    }
                }
            }
            case 7 -> { // pillar coral
                for (int[] p : new int[][] {{14, 24, 6}, {42, 18, 6}, {28, 6, 7}, {21, 34, 5}, {36, 30, 5}}) {
                    rod3(g, hex, false, bez(p[2] + 1, p[2], 28 + (p[0] - 28) * 0.5, 53, p[0], 42, p[0], p[1] + 10,
                            p[0], p[1]));
                    grit(g, 0.45, 0.2);
                    egg(g, "#fff0d0", p[0], p[1] - 2, p[2] - 2.5, 2);
                }
            }
            case 8 -> { // flower-pot coral: a dome of open polyps
                egg(g, hex, 28, 42, 21, 16);
                for (int i = 0; i < 22; i++) {
                    double a = r.nextDouble() * Math.PI, d = 0.25 + 0.85 * r.nextDouble();
                    double x = 28 + Math.cos(a) * 20 * d, y = 42 - Math.sin(a) * 18 * d;
                    for (int k = 0; k < 6; k++) {
                        double t = k * Math.PI / 3;
                        egg(g, other, x + Math.cos(t) * 3, y + Math.sin(t) * 3, 2, 2);
                    }
                    egg(g, "#fff4a0", x, y, 1.8, 1.8);
                }
            }
            case 9 -> { // sea whips
                for (int i = 0; i < 7; i++) {
                    double x = 16 + i * 4, tip = 2 + r.nextInt(20), sway = i % 2 == 0 ? 9 : -9;
                    rod3(g, hex, false, bez(2.6, 1.4, 28, 54, x, 40, x + sway, 24, x + sway * 0.3, tip));
                    egg(g, "#fff4d0", x + sway * 0.3, tip, 2, 2);
                }
            }
            case 10 -> { // giant clam with a bright mantle
                egg(g, "#e8d8c0", 28, 42, 24, 13);
                for (int i = -3; i <= 3; i++) {
                    mark(g, SHADOW, 0.4, 28, 54, 28 + i * 8, 33 + Math.abs(i));
                }
                for (int i = -4; i <= 4; i++) {
                    egg(g, hex, 28 + i * 5, 34 - (i & 1) * 3, 4.5, 4);
                    egg(g, other, 28 + i * 5, 34 - (i & 1) * 3, 1.8, 1.6);
                    egg(g, "#e8d8c0", 28 + i * 5, 28 - (i & 1) * 4, 3, 2.5);
                }
            }
            default -> { // feather-duster worms
                for (int[] w : new int[][] {{14, 22}, {42, 16}, {28, 30}}) {
                    rod3(g, "#c8a478", false, bez(3.5, 2.5, 28, 54, w[0], 46, w[0], w[1] + 14, w[0], w[1]));
                    String crown = w[0] == 28 ? other : hex;
                    for (int k = 0; k < 15; k++) {
                        double a = Math.PI + k * Math.PI / 14;
                        rod3(g, crown, false, w[0], w[1] + 2, 1.6, w[0] + Math.cos(a) * 12, w[1] + 2 + Math.sin(a) * 13, 0.8);
                        egg(g, "#fff4d0", w[0] + Math.cos(a) * 12, w[1] + 2 + Math.sin(a) * 13, 1.2, 1.2);
                    }
                }
            }
        }
        return done(g, "#34182c");
    }

    /** Small animals that make the reef look lived in. */
    static CellGrid critter(int kind) {
        CellGrid g = new CellGrid(28, 24);
        switch (Math.floorMod(kind, 4)) {
            case 0 -> { // crab
                for (int side = -1; side <= 1; side += 2) {
                    for (int i = 0; i < 3; i++) {
                        rod3(g, "#e84c34", false, bez(1.4, 0.8, 14, 17, 14 + side * 9, 12 + i * 3, 14 + side * 11,
                                15 + i * 3, 14 + side * (11 - i), 20 + i));
                    }
                    egg(g, "#ff6444", 14 + side * 10, 9, 4, 3.5);
                    mark(g, DARK, 0.8, 14 + side * 10, 5, 14 + side * 10, 9);
                }
                egg(g, "#ff6444", 14, 16, 8, 6);
                for (int x : new int[] {11, 17}) {
                    egg(g, "#ffffff", x, 10, 2.4, 2.4);
                    g.put(x, 10, DARK);
                }
            }
            case 1 -> { // nudibranch
                egg(g, "#4c74f0", 14, 18, 12, 4);
                for (int i = 0; i < 5; i++) {
                    egg(g, "#ffb428", 8 + i * 3.6, 13 - (i & 1) * 2, 2, 4);
                }
                rod3(g, "#ffb428", false, 5, 16, 1.4, 3, 8, 0.8);
                rod3(g, "#ffb428", false, 8, 15, 1.4, 8, 7, 0.8);
                egg(g, "#fff4d0", 14, 20, 10, 1.2);
                g.put(5, 17, DARK);
            }
            case 2 -> { // snail
                egg(g, "#d8c4a8", 14, 20, 11, 3);
                egg(g, "#e88c3c", 16, 14, 8, 8);
                for (int i = 0; i < 40; i++) {
                    double a = i * 0.35, d = 7 - i * 0.16;
                    g.put((int) (16 + Math.cos(a) * d), (int) (14 + Math.sin(a) * d), c("#7c3c14"));
                }
                rod3(g, "#d8c4a8", false, 5, 19, 2, 3, 12, 1);
                g.put(3, 11, DARK);
            }
            default -> { // urchin
                for (int i = 0; i < 17; i++) {
                    double a = Math.PI * 0.95 + i * Math.PI * 1.1 / 16;
                    rod3(g, "#8c4cc8", false, 14, 17, 1.4, 14 + Math.cos(a) * 12, 17 + Math.sin(a) * 13, 0.6);
                }
                egg(g, "#5c2c8c", 14, 17, 7, 6);
                egg(g, "#ffd0f0", 12, 15, 1.6, 1.6);
            }
        }
        return done(g, "#241420");
    }

    // ---- coral island, second arrangement ----

    static void plant(CellGrid w, int kind, int hue, int cx, int footY) {
        CellGrid one = reefKind(kind, hue, kind * 13 + hue + cx);
        full(w, one, cx - one.wide / 2, footY - one.high + 5);
    }

    static CellGrid coralIsland() {
        STOPS = new String[] {"#c8f8ec", "#6ce4e0", "#30c4d8", "#2098c8", "#2478b4", "#2c4c94"};
        FAR_ROCK = "#2c8498";
        FAR_LIT = "#8cdcd0";
        FAR_DARK = "#247488";
        SAND = "#f8e4ac";
        STONE = new String[] {"#d89484", "#bc7c88", "#e8ac88"};
        MOSS = new String[] {"#ffd0a8", "#f08c90", "#c0607c", "#30c090", "#80e8b4"};
        TOP = new String[] {"#fff0c0", "#ecc490", "#b08474"};
        KELP = true;
        LIGHT = 1.4;
        CellGrid w = sea();
        ReefDepths.background(w);
        far(w, 31, 0.5, 140);
        ReefDepths.walls(w);
        int[] kinds = {0, 2, 4};
        for (int i = 0; i < 10; i++) {
            CellGrid one = coral(kinds[i % 3], i, i + 40, 80 + (i * 5 % 7) * 14);
            sink(w, one, (i * 197) % (WW - 40) - 40, HH - 14 - one.high, 0.55, false);
        }
        floor(w);
        full(w, reefArch(), WW / 2 - 125, HH - 178);
        // kind, colour, x, height above the floor line: back row first, so the front covers it
        int[][] beds = {
            // on the arch
            {2, 5, 214, 66}, {7, 2, 250, 108}, {9, 0, 300, 128}, {1, 1, 352, 118}, {8, 6, 398, 88}, {5, 3, 428, 50},
            // left cluster, tall behind
            {9, 2, 22, 40}, {2, 0, 66, 42}, {7, 4, 112, 34},
            {0, 1, 40, 18}, {6, 3, 94, 14}, {8, 5, 140, 18},
            {5, 6, 14, 2}, {3, 4, 70, 0}, {10, 2, 128, -2},
            // by the feet of the arch
            {4, 4, 208, 6}, {6, 0, 232, -4}, {11, 5, 424, 6}, {5, 1, 404, -4},
            // right cluster
            {2, 6, 618, 40}, {9, 1, 574, 38}, {7, 5, 528, 32},
            {11, 0, 596, 16}, {0, 3, 546, 14}, {1, 2, 496, 18},
            {3, 6, 626, 0}, {10, 3, 566, 0}, {6, 4, 508, -2},
            // two small ones framed by the arch, with open sand around them
            {4, 7, 296, -2}, {3, 2, 340, -4}};
        for (int[] b : beds) {
            plant(w, b[0], b[1], b[2], HH - 22 - b[3]);
        }
        for (int[] s : new int[][] {{170, 0}, {262, 4}, {372, 1}, {462, 6}}) {
            full(w, star(REEF[s[1]], 18), s[0], HH - 26);
        }
        for (int[] cr : new int[][] {{0, 178, 22}, {1, 262, 14}, {2, 372, 20}, {3, 456, 18}, {0, 520, 20}}) {
            full(w, critter(cr[0]), cr[1], HH - 10 - cr[2] - 14);
        }
        int n = 0;
        for (int i = 0; i < Dive.SOLIDS.size(); i++) {
            if (i == 2 || i == 3) {
                continue;
            }
            var rock = Dive.SOLIDS.get(i);
            int x = (int) rock.x() / 3, y = (int) rock.y() / 3, wide = (int) rock.width() / 3;
            sink(w, ledge(wide, (int) rock.height() / 3, i * 17 + 3), x - 6, y - 8, -0.3, true);
            int mark = -1;
            for (int k : new int[] {0, 2, 3, 5}) {
                int[] at = PlaceProps.AT[k];
                if (at[0] > rock.x() && at[0] < rock.x() + rock.width() && Math.abs(at[1] - rock.y()) < 10) {
                    mark = k;
                }
            }
            int cx = x + wide / 2;
            if (mark >= 0) {
                plant(w, n, n + 1, cx - 44, y + 2);
                plant(w, n + 5, n + 4, cx + 44, y + 2);
                landmark(w, mark, cx, y);
                full(w, critter(n), cx + 18, y - 18);
            } else {
                plant(w, n * 5 + 2, n, x + wide / 4, y);
                plant(w, n * 5 + 9, n + 2, x + wide * 3 / 4, y);
                plant(w, n * 5 + 3, n + 5, cx, y + 6);
                full(w, critter(n + 1), x + (n % 2 == 0 ? 0 : wide - 26), y - 14);
            }
            n++;
        }
        ReefDepths.near(w);
        return w;
    }

    static CellGrid light(CellGrid src, int time, boolean glowPlace) {
        CellGrid out = new CellGrid(src.wide, src.high);
        for (int x = 0; x < src.wide; x++) {
            for (int y = 0; y < src.high; y++) {
                int col = src.get(x, y);
                // clear stays clear, so that a single creature can be lit like the sea
                if (col == 0) {
                    continue;
                }
                int red = col >> 16 & 255, green = col >> 8 & 255, blue = col & 255;
                int top = Math.max(red, Math.max(green, blue)), spread = top - Math.min(red, Math.min(green, blue));
                boolean shines = glowPlace ? top > 190 && spread > 70 : red > 235 && green > 190 && blue < 140;
                double d = y / (double) HH, up = 1 - d;
                switch (time) {
                    case 0 -> {
                        col = mix(col, c("#ffe0b0"), 0.24 * up * up);
                        col = mix(col, c("#123058"), 0.04 + 0.12 * d);
                    }
                    case 1 -> col = mix(col, c("#ffffff"), 0.1 * up);
                    case 2 -> {
                        col = mix(col, c("#ff8a48"), 0.52 * up * up);
                        col = mix(col, c("#3c1458"), 0.12 + 0.3 * d);
                    }
                    default -> {
                        double keep = shines ? 0.04 : !glowPlace && spread > 120 && red > 165 ? 0.4 : 0.55 + 0.1 * d;
                        col = mix(col, c("#050a2c"), keep);
                        if (shines && glowPlace) {
                            col = mix(col, c("#e8ffff"), 0.18);
                        }
                    }
                }
                // sun or moon rays: low and slanted morning and evening, straight down at noon
                double slant = time == 0 ? 0.55 : time == 2 ? -0.7 : 0.06;
                double along = x - y * slant;
                double band = Math.sin(along * 0.052) + Math.sin(along * 0.021 + 1.7);
                double reach = time == 1 ? 0.85 : time == 3 ? 0.5 : 0.65;
                if (band > 0.7 && d < reach) {
                    double a = (band - 0.7) / 1.3 * (1 - d / reach) * (time == 1 ? 0.5 : time == 3 ? 0.2 : 0.42);
                    a = Math.floor(a / 0.035 + dither(x, y)) * 0.035;
                    col = mix(col, c(time == 0 ? "#fff0c0" : time == 1 ? "#f4ffff" : time == 2 ? "#ffb060" : "#a8c0ff"), a);
                }
                // caustic net on the sand and near the surface while the sun is high
                if (time < 2 && (d > 0.955 || d < 0.1)) {
                    double net = Math.abs(Math.sin(x * 0.11 + 2 * Math.sin(y * 0.09)) + Math.sin(y * 0.17 + 1.5 * Math.sin(x * 0.07)));
                    if (net < 0.16) {
                        col = mix(col, c("#ffffff"), time == 1 ? 0.34 : 0.18);
                    }
                }
                double wave = 7 + 2 * Math.sin(x * 0.09) + Math.sin(x * 0.23);
                if (y < wave) {
                    col = c(new String[] {"#fff0c8", "#f0ffff", "#ffb878", "#39487c"}[time]);
                } else if (y < wave + 3) {
                    col = mix(col, c(new String[] {"#ffe0a0", "#c0f8ff", "#ff9060", "#6c80c0"}[time]), 0.6);
                }
                out.put(x, y, col);
            }
        }
        if (time == 3) {
            for (int i = 0; i < (glowPlace ? 500 : 150); i++) {
                int x = (int) (noise(i, 41) * (WW - 2)), y = 30 + (int) (noise(i, 42) * (HH - 40));
                int col = c(glowPlace ? GLOW[i % 4] : i % 3 == 0 ? "#c8f8ff" : "#60d8c8");
                out.put(x, y, mix(out.get(x, y), col, 0.85));
                if (i % 7 == 0) {
                    glow(out, x, y, 7, col, 0.45);
                }
            }

        }
        return out;
    }

    static void landmark(CellGrid w, int which, int x, int y) {
        plateau(w, x, y + 1, 46, 7);
        sink(w, PlaceProps.art(which), x - PlaceProps.WIDE / 2, y - PlaceProps.HIGH + 5, -0.14, true);
    }
}
