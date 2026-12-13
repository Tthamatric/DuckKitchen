package duckkitchen.ui.art;

import static duckkitchen.ui.art.GearParts.c;
import static duckkitchen.ui.art.GearParts.mix;
import static duckkitchen.ui.art.DeepMap.HH;
import static duckkitchen.ui.art.DeepMap.WW;
import static duckkitchen.ui.art.BayMap.dither;

import java.util.Random;

/** The far, middle and near layers of reef behind Coral Island. */
final class ReefDepths {

    private ReefDepths() {
    }


    // ---- shapes: 1 is the body, 2 a detail drawn a little stronger ----

    private static void branch(CellGrid g, Random r, double x, double y, double angle, double length,
            double thick, int depth) {
        double x1 = x + Math.cos(angle) * length, y1 = y - Math.sin(angle) * length;
        g.line(x, y, x1, y1, (int) Math.max(2, thick), 1);
        g.oval(x1, y1, thick * 0.55, thick * 0.55, 1);
        if (depth == 0) {
            g.oval(x1, y1, thick * 0.75, thick * 0.75, 2);
            return;
        }
        branch(g, r, x1, y1, angle + 0.35 + r.nextDouble() * 0.3, length * 0.74, thick * 0.74, depth - 1);
        branch(g, r, x1, y1, angle - 0.35 - r.nextDouble() * 0.3, length * 0.74, thick * 0.74, depth - 1);
    }

    private static void antlers(CellGrid g, long seed, double x, double y, double high) {
        branch(g, new Random(seed), x, y, Math.PI / 2, high * 0.38, high * 0.09, 3);
    }

    private static void fan(CellGrid g, double x, double y, double radius, double lean) {
        for (int a = 18; a <= 162; a++) {
            double t = Math.toRadians(a + lean);
            double reach = radius * (0.86 + 0.14 * Math.sin(a * 0.31));
            g.line(x, y, x + Math.cos(t) * reach, y - Math.sin(t) * reach, 2, 3);
        }
        for (int a = 18; a <= 162; a += 9) {
            double t = Math.toRadians(a + lean);
            double reach = radius * (0.86 + 0.14 * Math.sin(a * 0.31));
            g.line(x, y, x + Math.cos(t) * reach, y - Math.sin(t) * reach, 3, 1);
        }
        for (double ring = radius * 0.35; ring < radius; ring += radius * 0.18) {
            for (int a = 18; a < 162; a += 3) {
                double t = Math.toRadians(a + lean);
                g.box(x + Math.cos(t) * ring, y - Math.sin(t) * ring, 2, 2, 2);
            }
        }
        g.box(x - 4, y - 4, 8, radius * 0.12, 1);
    }

    private static void table(CellGrid g, double x, double base, double high, double wide) {
        g.poly(1, x - wide * 0.09, base, x - wide * 0.04, base - high, x + wide * 0.04, base - high,
                x + wide * 0.12, base);
        double[][] plates = {{0, 1, 0.5}, {-0.22, 0.68, 0.34}, {0.24, 0.48, 0.3}, {-0.14, 0.26, 0.26}};
        for (double[] p : plates) {
            double px = x + p[0] * wide, py = base - p[1] * high, rx = p[2] * wide;
            g.oval(px, py, rx, rx * 0.17, 1);
            for (double k = -rx + 4; k < rx - 3; k += 7) {
                g.oval(px + k, py - rx * 0.15 * Math.sqrt(1 - k * k / (rx * rx)), 3, 4, 1);
            }
            g.box(px - rx * 0.85, py + rx * 0.1, rx * 1.7, 2, 2);
        }
    }

    private static void brain(CellGrid g, double x, double base, double rx, double ry) {
        for (int i = (int) (x - rx); i <= x + rx; i++) {
            double top = base - ry * Math.sqrt(Math.max(0, 1 - (i - x) * (i - x) / (rx * rx)));
            for (int j = (int) top; j < base; j++) {
                boolean groove = Math.abs(Math.sin(i * 0.19 + Math.sin(j * 0.21) * 2.2)) < 0.2;
                g.put(i, j, groove ? 2 : 1);
            }
        }
    }

    private static void tubes(CellGrid g, long seed, double x, double base, double high) {
        Random r = new Random(seed);
        for (int i = -2; i <= 2; i++) {
            double tall = high * (0.45 + r.nextDouble() * 0.55), at = x + i * high * 0.16;
            g.line(at, base, at + i * 4, base - tall, (int) (high * 0.12), 1);
            g.oval(at + i * 4, base - tall, high * 0.07, high * 0.03, 2);
        }
    }

    /** Lays a shape into the water in one tint; its foot melts away and its top edge catches light. */
    private static void haze(CellGrid w, CellGrid art, int left, int top, String hue, double strength,
            boolean melt) {
        int col = c(hue), lit = c("#e8fff4");
        for (int x = 0; x < art.wide; x++) {
            for (int y = 0; y < art.high; y++) {
                int part = art.get(x, y), i = left + x, j = top + y;
                if (part == 0 || i < 0 || j < 0 || i >= WW || j >= HH) {
                    continue;
                }
                double fade = melt ? Math.min(1, (art.high - y) / (art.high * 0.3) + 0.35) : 1;
                double a = strength * (part == 2 ? 1.35 : part == 3 ? 0.55 : 1) * fade;
                int under = w.get(i, j);
                int out = mix(under, col, Math.floor(a / 0.04 + dither(i, j)) * 0.04);
                if (art.get(x, y - 1) == 0 || art.get(x - 1, y) == 0
                        || art.get(x - 2, y - 2) == 0) {
                    out = mix(out, lit, strength * 0.55 * fade);
                } else if (art.get(x + 3, y) == 0 || art.get(x, y + 3) == 0) {
                    out = mix(out, c("#141c60"), strength * 0.45 * fade);
                }
                w.put(i, j, out);
            }
        }
    }

    /** A long reef ridge crowned with every kind of coral, as one silhouette. */
    private static void ridge(CellGrid w, long seed, int base, int low, int high, String hue, double strength) {
        Random r = new Random(seed);
        CellGrid art = new CellGrid(WW, HH);
        double phase = r.nextDouble() * 6;
        for (int x = 0; x < WW; x++) {
            // tall at the sides, open in the middle so the water still shows
            double side = Math.pow(Math.abs(x - WW / 2.0) / (WW / 2.0), 1.6);
            double top = base - low - (high - low) * side - 22 * Math.sin(x * 0.031 + phase)
                    - 12 * Math.sin(x * 0.093 + phase * 2);
            art.box(x, top, 1, HH - top, 1);
        }
        for (int x = 14; x < WW; x += 34 + r.nextInt(26)) {
            int y = 0;
            while (y < HH && art.get(x, y) == 0) {
                y++;
            }
            double tall = 46 + r.nextInt(60);
            switch (r.nextInt(5)) {
                case 0 -> antlers(art, seed + x, x, y + 8, tall);
                case 1 -> fan(art, x, y + 8, tall * 0.7, r.nextInt(30) - 15);
                case 2 -> table(art, x, y + 8, tall * 0.8, tall);
                case 3 -> brain(art, x, y + 10, tall * 0.4, tall * 0.5);
                default -> tubes(art, seed + x, x, y + 8, tall);
            }
        }
        haze(w, art, 0, 0, hue, strength, false);
    }

    /** A tall stack of corals standing far off. */
    private static void tower(CellGrid w, long seed, int middle, int high, String hue, double strength) {
        Random r = new Random(seed);
        CellGrid art = new CellGrid(180, high + 90);
        double sway = r.nextDouble() * 6;
        for (int y = 90; y < art.high; y++) {
            double up = (y - 90) / (double) high;
            double half = 15 + 44 * up * up + 6 * Math.sin(y * 0.06 + sway) + 4 * Math.sin(y * 0.19);
            art.box(90 + 7 * Math.sin(y * 0.025 + sway) - half, y, half * 2, 1, 1);
        }
        table(art, 90 + 7 * Math.sin(90 * 0.025 + sway), 112, 44, 96);
        for (int y = 150; y < high; y += 55 + r.nextInt(30)) {
            int side = r.nextBoolean() ? 1 : -1;
            double x = 90 + side * (18 + 26 * Math.pow((y - 90) / (double) high, 2));
            switch (r.nextInt(3)) {
                case 0 -> fan(art, x, y, 38, -side * 38);
                case 1 -> branch(art, r, x, y, Math.PI / 2 - side * 0.8, 22, 7, 2);
                default -> {
                    art.oval(x + side * 14, y, 34, 7, 1);
                    art.box(x + side * 14 - 28, y + 3, 56, 2, 2);
                }
            }
        }
        for (int y = 130; y < art.high - 20; y += 34) {
            double up = (y - 90) / (double) high;
            double mid = 90 + 7 * Math.sin(y * 0.025 + sway);
            for (int side : new int[] {-1, 1}) {
                double x = mid + side * (12 + 40 * up * up + r.nextInt(8));
                if (r.nextBoolean()) {
                    brain(art, x, y + 12, 13 + r.nextInt(9), 14 + r.nextInt(8));
                } else {
                    tubes(art, seed + y + side, x, y + 14, 30 + r.nextInt(18));
                }
            }
        }
        haze(w, art, middle - 90, HH - art.high - 10, hue, strength, true);
    }

    private static void school(CellGrid w, int x, int y, int count, int way, long seed) {
        Random r = new Random(seed);
        CellGrid art = new CellGrid(150, 80);
        for (int i = 0; i < count; i++) {
            double fx = 16 + r.nextInt(115), fy = 8 + r.nextInt(62);
            double s = 0.8 + r.nextDouble() * 0.5;
            art.oval(fx, fy, 8 * s, 3.6 * s, 1);
            art.poly(1, fx - way * 6 * s, fy, fx - way * 13 * s, fy - 4 * s, fx - way * 13 * s, fy + 4 * s);
            art.box(fx + way * 4 * s, fy - 1, 2, 2, 2);
        }
        haze(w, art, x, y, "#12609c", 0.36, false);
    }

    /** A great ray gliding far behind everything. */
    private static void ray(CellGrid w, int x, int y) {
        CellGrid art = new CellGrid(200, 110);
        art.poly(1, 46, 48, 72, 34, 90, 8, 106, 34, 150, 12, 192, 4, 160, 40, 134, 62, 104, 76, 72, 66);
        art.oval(70, 51, 27, 16, 1);
        art.line(48, 44, 34, 40, 6, 1);
        art.line(50, 58, 36, 66, 6, 1);
        art.line(112, 72, 168, 96, 3, 1);
        for (int[] at : new int[][] {{96, 40}, {112, 48}, {124, 38}, {102, 58}, {140, 30}}) {
            art.oval(at[0], at[1], 3, 2, 2);
        }
        haze(w, art, x, y, "#1c6ca8", 0.34, false);
    }

    private static void bubbles(CellGrid w, int x, int from, int count) {
        Random r = new Random(x * 31L + from);
        for (int i = 0; i < count; i++) {
            int bx = x + r.nextInt(18) - 9, by = from - i * (16 + r.nextInt(14)), size = 2 + r.nextInt(3);
            for (int a = 0; a < 360; a += 12) {
                int px = (int) Math.round(bx + size * Math.cos(Math.toRadians(a)));
                int py = (int) Math.round(by + size * Math.sin(Math.toRadians(a)));
                w.put(px, py, mix(w.get(px, py), c("#ffffff"), 0.55));
            }
            w.put(bx - size / 2, by - size / 2, c("#ffffff"));
        }
    }

    /** Everything far away; drawn straight onto the water. */
    static void background(CellGrid w) {
        ray(w, 250, 330);
        ridge(w, 5, HH - 40, 250, 640, "#2474b4", 0.26);
        tower(w, 11, 150, 620, "#7c5cb8", 0.3);
        tower(w, 23, 470, 760, "#b4589c", 0.28);
        tower(w, 37, 312, 380, "#1c8c94", 0.3);
        school(w, 300, 170, 15, -1, 3);
        school(w, 60, 470, 18, 1, 9);
        school(w, 380, 720, 14, -1, 14);
        school(w, 170, 930, 12, 1, 21);
        ridge(w, 8, HH - 20, 110, 380, "#5448a0", 0.36);
        for (int[] b : new int[][] {{122, 1150, 12}, {430, 900, 10}, {560, 560, 9}, {236, 650, 7}}) {
            bubbles(w, b[0], b[1], b[2]);
        }
    }

    /** Large corals growing out of the two cliffs, nearer than the towers. */
    static void walls(CellGrid w) {
        Random r = new Random(77);
        String[] hues = {"#d8608c", "#8c64c8", "#e8905c", "#20a488", "#c45cb0"};
        for (int i = 0; i < 12; i++) {
            boolean left = i % 2 == 0;
            int y = 170 + i * 82 + r.nextInt(30);
            CellGrid art = new CellGrid(130, 120);
            double x = left ? 24 : 106, lean = left ? -42 : 42;
            switch (i % 3) {
                case 0 -> fan(art, x, 96, 66, lean);
                case 1 -> branch(art, r, x, 100, Math.PI / 2 + (left ? -0.7 : 0.7), 28, 8, 3);
                default -> {
                    art.oval(left ? 30 : 100, 80, 48, 8, 1);
                    art.box(left ? 0 : 66, 86, 66, 2, 2);
                    tubes(art, i, left ? 36 : 94, 76, 46);
                }
            }
            haze(w, art, left ? -14 : WW - 116, y - 90, hues[i % hues.length], 0.55, false);
        }
    }

    /** Dark shapes right at the edge of the glass, to frame the view. */
    static void near(CellGrid w) {
        CellGrid left = new CellGrid(130, 170);
        fan(left, 20, 168, 120, -20);
        antlers(left, 4, 70, 170, 110);
        haze(w, left, -24, HH - 168, "#103c6c", 0.7, false);
        CellGrid right = new CellGrid(130, 170);
        antlers(right, 12, 100, 170, 150);
        tubes(right, 6, 56, 170, 90);
        haze(w, right, WW - 108, HH - 168, "#2c1c60", 0.68, false);
        CellGrid side = new CellGrid(70, 90);
        fan(side, 6, 80, 56, -50);
        haze(w, side, -6, 600, "#0c4870", 0.6, false);
        CellGrid other = new CellGrid(70, 90);
        branch(other, new Random(9), 62, 84, Math.PI / 2 + 0.7, 26, 8, 3);
        haze(w, other, WW - 64, 780, "#1c3470", 0.6, false);
    }
}
