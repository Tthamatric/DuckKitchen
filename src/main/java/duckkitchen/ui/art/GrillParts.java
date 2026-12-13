package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Ingredient;
import duckkitchen.logic.creature.FishSpecies;
import java.util.function.Consumer;
import javafx.scene.image.Image;

/** The shared pieces the grilled plates and the food on the grate are painted from: dishes, garnishes, fish. */
final class GrillParts {
    private GrillParts() {
    }

    // ------------------------------------------------------------ parts
    static void plate(Solid d) {
        d.stamp(UtensilArt.plate(), 75, 66, 1.18, 0);
    }

    static void lime(Solid d, double x, double y, double turn) {
        d.stamp(VegetableArt.bit(Ingredient.LEMON), x, y, 0.9, turn * 0);
    }

    static void wheel(Solid d, double x, double y, double r) {
        Solid s = new Solid(40, 40);
        s.oval("#f0cc20", 0.1, 20, 20, 17, 17);
        s.flat("#fff4a8", m -> m.oval(20, 20, 13, 13, 1));
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            int k = i;
            s.flat("#f8dc50", m -> m.line(20, 20, 20 + Math.cos(a) * 12, 20 + Math.sin(a) * 12, 1, 1));
        }
        d.stamp(s, x, y, r / 17, 0);
    }

    static void sprig(Solid d, double x, double y, double len, double turn) {
        Solid s = new Solid(70, 20);
        s.flat("#2c6c28", m -> m.line(2, 10, len, 10, 1, 1));
        for (double k = 8; k < len; k += 6) {
            double fk = k;
            s.flat("#58b440", m -> {
                m.line(fk, 10, fk + 3, 4, 1, 1);
                m.line(fk, 10, fk + 3, 16, 1, 1);
            });
        }
        d.stamp(s, x, y, 1, turn);
    }

    static void rings(Solid d, double x, double y, int n) {
        for (int i = 0; i < n; i++) {
            double fx = x + i * 7;
            d.flat("#58b440", m -> m.oval(fx, y, 3, 2, 1));
            d.flat("#d8f0a0", m -> m.oval(fx, y, 1.4, 1, 1));
        }
    }

    static void chili(Solid d, double x, double y, double turn) {
        Solid s = new Solid(30, 12);
        s.chain("#d8201c", 1, 0, 3, 6, 2.5, 15, 5, 3, 27, 6, 1.5);
        s.flat("#38942c", m -> m.oval(3, 6, 2, 2, 1));
        d.stamp(s, x, y, 1, turn);
    }

    static void sesame(Solid d, double cx, double cy, double rx, double ry, int n) {
        for (int i = 0; i < n; i++) {
            double x = cx + (Solid.noise(i, 5) - 0.5) * 2 * rx;
            double y = cy + (Solid.noise(i, 8) - 0.5) * 2 * ry;
            d.flat("#fff4d8", m -> m.oval(x, y, 1.6, 1, 1));
        }
    }

    static void bars(Solid s, String hex, double x0, double x1, double y0, double y1, double gap, double thick) {
        for (double x = x0; x < x1; x += gap) {
            double fx = x;
            s.tint(hex, 0.62, m -> m.line(fx, y0, fx + (y1 - y0) * 0.55, y1, (int) thick, 1));
        }
    }

    static Solid shell(String outer) {
        Solid s = new Solid(40, 32);
        s.poly(outer, 1, 0, 3, 18, 7, 8, 18, 3, 32, 6, 38, 16, 32, 27, 18, 30, 7, 27);
        s.flat("#dcdce4", m -> m.poly(1, 8, 17, 11, 10, 19, 7, 29, 9, 33, 16, 28, 24, 19, 26, 11, 23));
        return s;
    }

    static void cheese(Solid d, double x, double y, double rx, double ry) {
        d.flat("#f6c840", m -> m.oval(x, y, rx, ry, 1));
        d.flat("#fde888", m -> m.oval(x - rx * 0.25, y - ry * 0.3, rx * 0.55, ry * 0.4, 1));
        d.flat("#b8681c", m -> m.oval(x + rx * 0.45, y + ry * 0.2, rx * 0.22, ry * 0.3, 1));
        d.flat("#b8681c", m -> m.oval(x - rx * 0.5, y + ry * 0.35, rx * 0.18, ry * 0.25, 1));
    }

    static void garlic(Solid d, double x, double y) {
        d.flat("#f8eccc", m -> m.oval(x, y, 2.6, 1.8, 1));
    }

    /** The creature picture as a Solid, its colours pulled towards a cooked tone, shading kept. */
    static Solid cooked(Image image, String tone, double k) {
        int w = (int) image.getWidth() / 5;
        int h = (int) image.getHeight() / 5;
        Solid s = new Solid(w * 2, h * 2);
        int target = CellGrid.argb(tone);
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                int a = image.getPixelReader().getArgb(x * 5 + 2, y * 5 + 2);
                if (a >>> 24 < 128) {
                    continue;
                }
                if (a == Solid.DARK) { // the outline is drawn again outside; inner dark marks stay
                    boolean edge = false;
                    for (int[] n : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        int nx = x + n[0];
                        int ny = y + n[1];
                        edge |= nx < 0 || ny < 0 || nx >= w || ny >= h
                                || image.getPixelReader().getArgb(nx * 5 + 2, ny * 5 + 2) >>> 24 < 128;
                    }
                    if (!edge) {
                        s.g.put(x + 1, y + 1, Solid.DARK);
                    }
                    continue;
                }
                s.g.put(x + 1, y + 1, shade(a, target, k));
            }
        }
        return s;
    }

    static int shade(int a, int target, double k) {
        double r = (a >> 16 & 255) / 255.0;
        double g = (a >> 8 & 255) / 255.0;
        double b = (a & 255) / 255.0;
        double lum = (r + g + b) / 3;
        if (lum > 0.94 || lum < 0.16) {
            return a;
        }
        double f = 0.45 + lum * 0.95;
        int tr = Math.min(255, (int) ((target >> 16 & 255) * f));
        int tg = Math.min(255, (int) ((target >> 8 & 255) * f));
        int tb = Math.min(255, (int) ((target & 255) * f));
        return CellGrid.mix(a, 0xFF000000 | tr << 16 | tg << 8 | tb, k);
    }

    /** Recolour a finished solid the same way. */
    static Solid recolor(Solid s, String tone, double k) {
        int target = CellGrid.argb(tone);
        for (int x = 0; x < s.g.image().getWidth(); x++) {
            for (int y = 0; y < s.g.image().getHeight(); y++) {
                int a = s.g.get(x, y);
                if (a != 0 && a != Solid.DARK) {
                    s.g.put(x, y, shade(a, target, k));
                }
            }
        }
        return s;
    }

    static Solid fish(FishSpecies f, String tone, double k) {
        Solid s = cooked(Sprites.creature(f), tone, k);
        bars(s, "#3a1406", s.w * 0.22, s.w * 0.78, 4, s.h - 4, 12, 2);
        return s;
    }

    // ------------------------------------------------------------ shrimp, the peeled meat
    static Solid peeled() {
        Solid s = new Solid(56, 50);
        double[][] p = {{8, 36}, {10, 22}, {18, 12}, {30, 9}, {42, 14}, {48, 24}};
        s.chain("#f6a484", 1, 0.1, p[0][0], p[0][1], 5, p[1][0], p[1][1], 8, p[2][0], p[2][1], 9, p[3][0], p[3][1], 9,
                p[4][0], p[4][1], 8, p[5][0], p[5][1], 5);
        s.tint("#d8603c", 0.75, m -> {
            for (int i = 1; i < 5; i++) {
                double dx = p[i + 1][0] - p[i - 1][0];
                double dy = p[i + 1][1] - p[i - 1][1];
                double l = Math.hypot(dx, dy);
                double nx = -dy / l * 8;
                double ny = dx / l * 8;
                m.line(p[i][0] - nx, p[i][1] - ny, p[i][0] + nx, p[i][1] + ny, 1, 1);
            }
        });
        s.tint("#c85c3c", 0.5, m -> m.line(14, 30, 28, 20, 1, 1));
        s.poly("#e8502c", 1, 0, 44, 28, 52, 22, 56, 30, 54, 42, 44, 40);
        s.tint("#fff0e0", 0.8, m -> m.line(14, 22, 16, 14, 1, 1));
        s.tint("#3a1406", 0.6, m -> {
            m.line(16, 14, 22, 26, 1, 1);
            m.line(26, 9, 32, 20, 1, 1);
        });
        return s;
    }

    static void tray(Solid d) {
        d.round("#e8ecf4", 1, 0, 4, 38, 142, 54, 12);
        d.round("#fbfcff", 1, 0, 12, 44, 126, 42, 8);
    }

    static void basket(Solid d) {
        d.oval("#8c5c2c", 0.2, 75, 64, 62, 27);
        d.tint("#5c3a18", 0.6, m -> {
            for (int x = 20; x < 132; x += 8) {
                m.line(x, 44, x + 6, 84, 1, 1);
            }
        });
        d.tint("#c89850", 0.5, m -> {
            for (int y = 46; y < 84; y += 6) {
                m.line(16, y, 134, y + 2, 1, 1);
            }
        });
        d.oval("#f4ecd8", 0.1, 75, 60, 50, 18);
    }

    static void slate(Solid d) {
        d.round("#2c3038", 3, 0.1, 6, 34, 138, 58, 8);
        d.round("#5a606c", 3, 0.2, 12, 40, 126, 46, 6);
    }

    // ------------------------------------------------------------ garnish kept together
    /** A wedge with a herb tucked behind it, all in one corner. */
    static void garnish(Solid d, double x, double y, int dir) {
        sprig(d, x + dir * 9, y - 7, 26, dir > 0 ? -35 : -145);
        d.stamp(VegetableArt.bit(Ingredient.LEMON), x, y, 0.9, 0);
    }

    static void dip(Solid d, double x, double y, String sauce) {
        d.oval("#e8ecf4", 0.1, x, y, 10, 6);
        d.flat(sauce, m -> m.oval(x, y - 0.5, 7, 3.6, 1));
        d.flat("#ffffff", m -> m.oval(x - 3, y - 1.8, 2, 0.8, 1));
    }

    static void pile(Solid d, double x, double y, String hex, int n, double r) {
        for (int k = 0; k < n; k++) {
            double a = Solid.noise(k, 61) * 6.28;
            double q = Solid.noise(k, 62) * r;
            double px = x + Math.cos(a) * q;
            double py = y + Math.sin(a) * q * 0.55;
            d.flat(hex, m -> m.oval(px, py, 2.6, 1.1, 1));
        }
    }

    // ------------------------------------------------------------ 1 anchovy
    static Solid anch() {
        Solid f = cooked(Sprites.creature(FishSpecies.ANCHOVY), "#d0a45c", 0.7);
        bars(f, "#3a1406", f.w * 0.34, f.w * 0.7, 10, f.h - 10, 20, 1);
        return f;
    }

    // ------------------------------------------------------------ 2 sardine
    static Solid sard() {
        return fish(FishSpecies.SARDINE, "#b88a58", 0.5);
    }

    // ------------------------------------------------------------ 3 mackerel, miso
    static final double[] WEDGE = {4, 22, 8, 10, 24, 5, 52, 6, 76, 12, 94, 20, 92, 26, 70, 34, 44, 38, 20, 38, 6, 32};

    // ------------------------------------------------------------ 9 octopus
    static Solid tentacle(double gloss) {
        Solid t = new Solid(124, 34);
        t.chain("#a8506c", 1, 0, 8, 22, 8, 34, 13, 7, 64, 20, 5.5, 92, 11, 4, 112, 16, 2.4, 118, 10, 1.4);
        for (int q = 0; q < 9; q++) {
            double x = 18 + q * 9.5;
            double y = 19 + 2 * Math.sin(q * 0.6);
            t.flat("#f6d8dc", m -> m.oval(x, y + 4, 1.7, 1.4, 1));
        }
        t.tint("#e02810", gloss, m -> m.oval(62, 13, 52, 8, 1));
        t.tint("#ffc890", 0.7, m -> m.line(20, 9, 90, 9, 1, 1));
        return t;
    }

    // ------------------------------------------------------------ 11 lobster, shell torn open
    static Solid lobsterBase() {
        return lobsterBase(null);
    }

    static Solid lobsterBase(java.util.function.IntPredicate show) {
        Solid l = new Solid(150, 80);
        l.show = show;
        l.at(1);
        String shell = "#c42418";
        String dark = "#8c1810";
        double cy = 40;
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 4; i++) {
                l.tube(dark, 0, 3, 58 + i * 8, cy + s * 12, 60 + i * 8, cy + s * 24, 68 + i * 7, cy + s * 32);
            }
            l.tube(dark, 0, 2, 30, cy + s * 6, 16, cy + s * 16, 4, cy + s * 26);
            l.tube(shell, 0, 8, 48, cy + s * 11, 42, cy + s * 24, 34, cy + s * 25);
            double py = cy + s * 25;
            l.chain(shell, 1, 0.1, 34, py, 9, 22, py, 12, 14, py, 10);
            l.chain(shell, 1, 0, 18, py - 5, 6, 3, py - 3, 1.5);
            l.chain(shell, 1, 0, 18, py + 5, 5.5, 3, py + 4, 1.4);
            l.tint("#2a0806", 0.85, m -> m.line(3, py, 20, py, 1, 1));
            l.tint("#f4d8a8", 0.7, m -> m.oval(5, py - 3, 3, 1.2, 1));
            l.tint("#f4d8a8", 0.7, m -> m.oval(5, py + 4, 3, 1.2, 1));
        }
        l.chain(shell, 1, 0.1, 74, cy, 15, 110, cy, 9);
        for (int i = -2; i <= 2; i++) {
            l.chain(shell, 1, 0.1, 108, cy, 3, 124, cy + i * 5.5, 6, 142, cy + i * 9, 3);
        }
        l.tint("#6c0c08", 0.7, m -> {
            for (int x = 86; x < 110; x += 8) {
                m.line(x, cy - 14, x + 2, cy + 14, 1, 1);
            }
        });
        l.chain(shell, 1, 0.1, 40, cy, 14, 74, cy, 17);
        l.chain(shell, 1, 0, 32, cy, 4, 12, cy, 1);
        l.tint("#6c0c08", 0.7, m -> m.line(54, cy - 15, 56, cy + 15, 1, 1));
        l.flat("#1d1420", m -> m.oval(30, cy - 7, 1.6, 1.6, 1));
        l.flat("#1d1420", m -> m.oval(30, cy + 7, 1.6, 1.6, 1));
        return l;
    }

    // ------------------------------------------------------------ 12 crab curry
    static void crabLegs(Solid c, double cx, double cy, String dark, String shell, int claws) {
        for (int s = -1; s <= 1; s += 2) {
            int sd = s;
            for (int i = 0; i < 3; i++) {
                c.tube(dark, 0, 3, cx + s * 30, cy + 6 + i * 4, cx + s * 52, cy + 10 + i * 7, cx + s * 60, cy + 22 + i * 7);
            }
            c.oval("#d0521c", 0, cx + s * 34, 78, 10, 4.5);
            c.tube(shell, 0, 7, cx + s * 28, cy - 6, cx + s * 56, cy - 10, cx + s * 52, cy - 24);
            double px = cx + s * 50;
            c.chain(shell, 1, 0.1, px, 24, 8, px - s * 2, 14, 8);
            c.chain(shell, 1, 0, px - s * 6, 10, 5, px - s * 14, 2, 1.6);
            c.chain(shell, 1, 0, px + s * 3, 10, 4.2, px + s * 6, 2, 1.4);
            c.tint("#2a0e06", 0.8, m -> m.line(px - sd * 2, 8, px - sd * 2, 14, 1, 1));
            c.tint("#f8e4b8", 0.7, m -> m.oval(px - sd * 13, 3, 2, 1.6, 1));
            c.tint("#f8e4b8", 0.7, m -> m.oval(px + sd * 6, 3, 1.5, 1.6, 1));
        }
    }

    // ------------------------------------------------------------ 14 tuna BBQ skewers
    static Solid piece(int kind) {
        Solid s = new Solid(30, 30);
        switch (kind) {
            case 0 -> { // tuna
                s.round("#7c2c1c", 4, 0.2, 2, 4, 26, 22, 6);
                s.tint("#d8783c", 0.5, m -> m.oval(12, 10, 8, 3, 1));
                s.tint("#1c0c08", 0.6, m -> {
                    m.line(6, 6, 18, 22, 1, 1);
                    m.line(14, 6, 24, 20, 1, 1);
                });
            }
            case 1 -> { // pineapple
                s.round("#f2c030", 4, 0.2, 2, 4, 26, 22, 6);
                s.tint("#fff0a0", 0.7, m -> m.oval(12, 10, 8, 3, 1));
                s.tint("#a87818", 0.7, m -> {
                    m.line(6, 8, 22, 20, 1, 1);
                    m.line(8, 20, 22, 6, 1, 1);
                });
                s.tint("#7c4a10", 0.7, m -> m.line(4, 12, 10, 18, 1, 1));
            }
            case 2 -> { // red pepper
                s.poly("#d8281c", 3, 0.2, 4, 12, 10, 4, 22, 6, 26, 16, 18, 24, 8, 22);
                s.tint("#ffa090", 0.6, m -> m.oval(14, 10, 6, 2, 1));
                s.tint("#701008", 0.6, m -> m.line(8, 8, 18, 22, 1, 1));
            }
            case 3 -> { // onion
                s.round("#d8c0d8", 4, 0.2, 2, 4, 26, 22, 8);
                s.tint("#a05c98", 0.7, m -> {
                    m.oval(14, 14, 10, 7, 1);
                });
                s.tint("#f8ecf4", 0.8, m -> m.oval(14, 14, 5, 3, 1));
            }
            default -> { // green pepper
                s.poly("#58a838", 3, 0.2, 4, 12, 10, 4, 22, 6, 26, 16, 18, 24, 8, 22);
                s.tint("#b8e878", 0.6, m -> m.oval(14, 10, 6, 2, 1));
                s.tint("#2c5c18", 0.6, m -> m.line(8, 8, 18, 22, 1, 1));
            }
        }
        return s;
    }

    // ------------------------------------------------------------ squid, lying down
    static Solid squidTop() {
        Solid s = new Solid(118, 54);
        for (int k = -3; k <= 3; k++) { // tentacles curling out of the head
            s.chain("#f0e0c8", 1, 0.1, 34, 28 + k * 2, 5, 18, 28 + k * 6, 3.4, 6, 28 + k * 9 + (k % 2) * 4, 1.6);
        }
        s.chain("#ead6b8", 1, 0.2, 38, 28, 12, 100, 28, 11); // the hood
        s.poly("#e0c8a8", 1, 0.1, 86, 28, 104, 6, 116, 28, 104, 50); // the fin
        s.tint("#a05870", 0.5, m -> m.oval(72, 20, 26, 5, 1));
        s.tint("#6a3412", 0.6, m -> {
            for (int x = 46; x < 108; x += 10) {
                m.line(x, 16, x + 6, 42, 1, 1);
            }
        });
        s.tint("#8c5028", 0.5, m -> {
            for (int k = -3; k <= 3; k++) {
                m.oval(8, 28 + k * 8, 3, 1.6, 1);
            }
        });
        s.flat("#1d1420", m -> m.oval(40, 22, 1.6, 1.6, 1));
        s.flat("#1d1420", m -> m.oval(40, 34, 1.6, 1.6, 1));
        return s;
    }

    // ------------------------------------------------------------ crab curry, the meat in pieces
    static void chunk(Solid c, double x, double y, double s, int seed) {
        double j = Solid.noise(seed, 5) * 2;
        c.poly("#fbf2e4", 2, 0.2, x - 6 * s, y, x - 4 * s, y - 3.4 * s, x + 1 * s, y - 4 * s - j, x + 6 * s, y - 1.6 * s,
                x + 5 * s, y + 3 * s, x - 1 * s, y + 4 * s, x - 5 * s, y + 3 * s);
        c.tint("#e8b8a0", 0.8, m -> {
            m.line(x - 4 * s, y + 1 * s, x + 4 * s, y - 1 * s, 1, 1);
            m.line(x - 3 * s, y + 3 * s, x + 3 * s, y + 1.5 * s, 1, 1);
        });
        c.tint("#e89070", 0.6, m -> m.oval(x + 3 * s, y + 2 * s, 1.6 * s, 1.0 * s, 1));
    }

    // ------------------------------------------------------------ tuna, three skewers, tomato, a bigger board
    static Solid skewerPiece(int kind) {
        if (kind != 5) {
            return piece(kind);
        }
        Solid s = new Solid(30, 30);
        s.oval("#d8281c", 0.2, 15, 15, 11, 10);
        s.tint("#ffb0a0", 0.7, m -> m.oval(11, 10, 4, 2, 1));
        s.flat("#58a838", m -> m.oval(15, 6, 3, 1.4, 1));
        s.tint("#701008", 0.5, m -> m.line(8, 18, 22, 20, 1, 1));
        return s;
    }

    static void bigBoard(Solid d) {
        d.round("#6c4420", 3, 0.1, 3, 66, 144, 28, 6);
        d.round("#b47c40", 4, 0.12, 3, 30, 144, 46, 6);
        for (int y = 40; y < 84; y += 9) {
            d.line("#7c4c20", 0.4, 1, 6, y, 70, y + 2, 142, y - 1);
        }
    }

    // ------------------------------------------------------------ swordfish
    static Solid slab() {
        Solid s = new Solid(118, 64);
        s.poly("#a8885c", 4, 0.1, 4, 34, 12, 18, 38, 8, 78, 8, 106, 16, 116, 34, 104, 50, 76, 58, 42, 58, 18, 50);
        s.poly("#ecd0a8", 7, 0.25, 2, 30, 10, 14, 36, 4, 78, 4, 106, 12, 116, 30, 104, 44, 76, 52, 42, 52, 16, 44);
        s.tint("#fff6e0", 0.8, m -> { // the pale lines of the muscle
            m.line(10, 24, 44, 12, 1, 1);
            m.line(14, 36, 70, 20, 1, 1);
            m.line(40, 46, 100, 26, 1, 1);
            m.line(60, 12, 96, 14, 1, 1);
        });
        s.tint("#a8483c", 0.8, m -> m.poly(1, 22, 28, 50, 22, 78, 28, 80, 32, 52, 34, 28, 34)); // the dark vein
        s.tint("#7c2c24", 0.6, m -> m.oval(52, 28, 14, 3, 1));
        s.tint("#8c98a6", 0.85, m -> { // the silver skin along the edge
            m.line(14, 48, 40, 54, 2, 1);
            m.line(40, 54, 80, 54, 2, 1);
            m.line(80, 54, 104, 46, 2, 1);
        });
        s.tint("#fffae8", 0.5, m -> m.oval(54, 14, 24, 4, 1));
        bars(s, "#3a1c0c", 10, 104, 6, 48, 15, 2);
        for (int k = 0; k < 14; k++) {
            double x = 16 + Solid.noise(k, 3) * 84;
            double y = 10 + Solid.noise(k, 6) * 34;
            s.flat("#16100c", m -> m.oval(x, y, 0.9, 0.9, 1));
        }
        return s;
    }

    static Solid bill() {
        Solid b = new Solid(132, 16);
        b.chain("#8c8478", 1, 0.1, 6, 8, 6, 40, 8, 5, 100, 6, 3, 128, 5, 1);
        b.tint("#d8d4c8", 0.7, m -> m.line(10, 5, 110, 4, 1, 1));
        b.tint("#3c3428", 0.6, m -> m.line(10, 11, 100, 8, 1, 1));
        b.tint("#3a1c0c", 0.5, m -> {
            for (int x = 20; x < 100; x += 16) {
                m.line(x, 3, x + 4, 12, 1, 1);
            }
        });
        return b;
    }

    // ------------------------------------------------------------ grouper, a sleeve of salt round the middle
    static Solid sleeve(Solid f, double from, double to) {
        return sleeve(f, from, to, true);
    }

    static Solid sleeve(Solid f, double from, double to, boolean clamp) {
        Solid s = new Solid(f.w, f.h);
        int cw = (int) f.g.image().getWidth();
        int ch = (int) f.g.image().getHeight();
        int xa = (int) (cw * from);
        int xb = (int) (cw * to);
        int[] top = new int[cw];
        int[] bot = new int[cw];
        for (int x = 0; x < cw; x++) {
            top[x] = -1;
            for (int y = 0; y < ch; y++) {
                if (f.g.get(x, y) != 0) {
                    if (top[x] < 0) {
                        top[x] = y;
                    }
                    bot[x] = y;
                }
            }
        }
        int ref = (int) (cw * 0.28);
        for (int x = xa; x <= xb && clamp; x++) { // keep to the body, not the fins standing off it
            if (top[x] >= 0) {
                top[x] = Math.max(top[x], top[ref] - 1);
                bot[x] = Math.min(bot[x], bot[ref] + 1);
            }
        }
        double mid = (xa + xb) / 2.0;
        double half = (xb - xa) / 2.0;
        Consumer<CellGrid> shape = m -> {
            for (int x = xa; x <= xb; x++) {
                if (top[x] < 0) {
                    continue;
                }
                double e = (x - mid) / half;
                double k = 4 * Math.pow(Math.abs(e), 4); // the ends curve in, like a wrapped sleeve
                // the salt stands a little proud of the body on top and below
                double y0 = (top[x] - 1) * 2 - 3 + k;
                double y1 = (bot[x] - 1) * 2 + 4 - k;
                m.line((x - 1) * 2, y0, (x - 1) * 2, y1, 2, 1);
            }
        };
        s.body("#f8f4ea", 8, 0.3, shape);
        s.speckle("#ffffff", "#c8c0aa", 0.85, shape);
        s.tint("#d4ccb6", 0.75, m -> {
            for (int y = 10; y <= 60; y += 8) {
                for (int x = 2 * xa + 4 + (y / 8 % 2) * 5; x < 2 * xb - 2; x += 10) {
                    m.oval(x, y, 4, 2.6, 1);
                }
            }
        });
        s.tint("#b4aa90", 0.85, m -> { // the seam where each end of the sleeve meets the fish
            for (int x = 0; x < 3; x++) {
                int ex = x == 0 ? xa + 1 : xb - 1;
                if (x < 2 && top[ex] >= 0) {
                    m.line((ex - 1) * 2, (top[ex] - 1) * 2 - 2, (ex - 1) * 2, (bot[ex] - 1) * 2 + 3, 1, 1);
                }
            }
        });
        s.tint("#a89e88", 0.9, m -> {
            double cx = mid * 2 - 8;
            m.line(cx - 10, 14, cx - 4, 28, 1, 1);
            m.line(cx - 4, 28, cx - 8, 44, 1, 1);
            m.line(cx + 12, 12, cx + 16, 26, 1, 1);
        });
        s.tint("#e8c890", 0.7, m -> m.oval(mid * 2 + 4, 20, 5, 2, 1));
        return s;
    }

    /** A crumpled foil tray: bright sheet, deep creases, edges folded up at both ends. */
    static void foil(Solid d) {
        int x = 6, y = 50, w = 138, h = 38;
        d.round("#8c94a6", 4, 0.1, x, y + 2, w, h, 9); // shadow side under the sheet
        d.round("#d4dae4", 5, 0.12, x, y, w, h, 9);
        d.poly("#eef2f8", 3, 0.1, x + 2, y + 6, x + 12, y - 8, x + 38, y - 4, x + 30, y + 10); // folded-up edge, left
        d.poly("#eef2f8", 3, 0.1, x + w - 2, y + 8, x + w - 12, y - 8, x + w - 40, y - 4, x + w - 32, y + 10);
        d.tint("#6c7488", 0.85, m -> { // creases
            m.line(x + 16, y + 4, x + 26, y + h - 4, 1, 1);
            m.line(x + 26, y + h - 4, x + 34, y + 12, 1, 1);
            m.line(x + w - 18, y + 4, x + w - 28, y + h - 5, 1, 1);
            m.line(x + w - 28, y + h - 5, x + w - 36, y + 12, 1, 1);
            m.line(x + 50, y + h - 3, x + 60, y + h - 12, 1, 1);
            m.line(x + 90, y + h - 4, x + 80, y + h - 13, 1, 1);
        });
        d.tint("#ffffff", 0.9, m -> { // bright glints
            m.line(x + 8, y + 5, x + 30, y - 2, 2, 1);
            m.line(x + w - 10, y + 6, x + w - 32, y - 2, 2, 1);
            m.line(x + 40, y + h - 7, x + 100, y + h - 7, 1, 1);
            m.line(x + 14, y + 20, x + 20, y + 26, 1, 1);
        });
        d.tint("#a8b0c4", 0.7, m -> m.oval(x + w / 2.0, y + h - 5, 52, 4, 1));
    }

    static Solid fish(boolean fins) {
        Solid f = cooked(Sprites.creature(FishSpecies.GROUPER), "#c4a060", 0.3);
        if (!fins) {
            int cw = (int) (f.w / 2);
            int xa = (int) (cw * 0.30);
            int xb = (int) (cw * 0.80);
            int ref = (int) (cw * 0.26);
            int rt = -1;
            int rb = 0;
            for (int y = 0; y < f.h / 2 + 2; y++) {
                if (f.g.get(ref, y) != 0) {
                    if (rt < 0) {
                        rt = y;
                    }
                    rb = y;
                }
            }
            for (int x = xa; x < xb; x++) {
                for (int y = 0; y < f.h / 2 + 2; y++) {
                    if (y < rt + 1 || y > rb - 1) {
                        f.g.put(x, y, 0);
                    }
                }
            }
        }
        return f;
    }
}
