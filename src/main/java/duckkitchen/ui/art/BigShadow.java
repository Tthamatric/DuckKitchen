package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;

/**
 * The large creatures that pass far behind the fishing: a humpback whale, a whale shark and a manta
 * ray, painted facing left in a few frames of their swim.
 */
final class BigShadow {

    /** Which creature. */
    enum Kind { WHALE, WHALE_SHARK, MANTA }

    /** Frames in one stroke of the tail or the wings. */
    static final int FRAMES = 6;
    private static final int WIDE = 124;
    private static final int HIGH = 60;

    private static final Map<Integer, Image> CACHE = new HashMap<>();

    private BigShadow() {
    }

    /**
     * @param kind which creature
     * @param frame step of its swim
     * @param glow true for the violet water of the deep
     * @return the creature, one pixel for each cell
     */
    static Image image(Kind kind, int frame, boolean glow) {
        int key = kind.ordinal() * 100 + frame * 2 + (glow ? 1 : 0);
        return CACHE.computeIfAbsent(key, k -> {
            String[] tone = glow ? new String[] {"#4c3c98", "#7460c0", "#342870", "#a894e4"}
                    : new String[] {"#12486c", "#2c6c90", "#0a3250", "#5c9cbc"};
            double swing = Math.sin(frame * 2 * Math.PI / FRAMES);
            CellGrid g = new CellGrid(WIDE, HIGH);
            switch (kind) {
                case WHALE -> whale(g, tone, swing);
                case WHALE_SHARK -> shark(g, tone, swing);
                case MANTA -> manta(g, tone, swing);
            }
            return g.image();
        });
    }

    /** A closed smooth curve through the points (Catmull-Rom), filled. */
    private static void blob(CellGrid g, String hex, double... p) {
        int n = p.length / 2;
        double[] out = new double[n * 16];
        for (int i = 0; i < n; i++) {
            for (int s = 0; s < 8; s++) {
                double t = s / 8.0;
                for (int axis = 0; axis < 2; axis++) {
                    double a = p[(i + n - 1) % n * 2 + axis];
                    double b = p[i * 2 + axis];
                    double c = p[(i + 1) % n * 2 + axis];
                    double d = p[(i + 2) % n * 2 + axis];
                    out[(i * 8 + s) * 2 + axis] = 0.5 * (2 * b + (c - a) * t
                            + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t);
                }
            }
        }
        g.poly(argb(hex), out);
    }

    private static void whale(CellGrid g, String[] tone, double swing) {
        double t = swing * 5;
        // the far flipper, then the body bending towards the tail
        blob(g, tone[2], 40, 36, 54, 47, 66, 52, 62, 45, 50, 36);
        blob(g, tone[0], 4, 29, 10, 20, 30, 14, 56, 15, 80, 21 + t * 0.3, 98, 27 + t * 0.7,
                107, 28 + t, 98, 32 + t * 0.7, 80, 36 + t * 0.3, 56, 43, 28, 43, 10, 37);
        // two broad lobes of the tail
        blob(g, tone[0], 103, 29 + t, 110, 18 + t * 1.3, 121, 14 + t * 1.5, 116, 23 + t * 1.3,
                112, 30 + t, 117, 36 + t * 1.2, 122, 46 + t * 1.4, 110, 41 + t * 1.2);
        // pale throat with its long grooves
        blob(g, tone[1], 6, 31, 22, 33, 44, 36, 64, 38, 56, 43, 28, 43, 10, 37);
        for (int row = 0; row < 3; row++) {
            g.line(11 + row * 3, 35 + row * 3, 44 - row * 5, 37 + row * 2, 1, argb(tone[0]));
        }
        // mouth, eye, the small fin on its back and the long near flipper
        g.line(5, 29, 20, 30, 1, argb(tone[2]));
        g.line(20, 30, 28, 33, 1, argb(tone[2]));
        g.box(25, 28, 3, 2, argb(tone[2]));
        g.put(25, 28, argb(tone[3]));
        blob(g, tone[0], 68, 18, 78, 13, 79, 18, 82, 22);
        blob(g, tone[2], 34, 33, 44, 44, 52, 54 - swing * 2, 60, 58 - swing * 3, 55, 49, 46, 34);
        for (int k = 0; k < 5; k++) {
            g.put(7 + k * 4, 24 - k, argb(tone[1]));
            g.put(46 + k * 3, 54 - (4 - k), argb(tone[1]));
        }
    }

    private static void shark(CellGrid g, String[] tone, double swing) {
        double t = swing * 5;
        blob(g, tone[2], 42, 36, 52, 45, 64, 49, 58, 40, 52, 35);
        blob(g, tone[0], 4, 26, 8, 20, 24, 17, 50, 17, 76, 22 + t * 0.3, 98, 27 + t * 0.7,
                108, 29 + t, 98, 31 + t * 0.7, 76, 34 + t * 0.3, 50, 39, 22, 40, 6, 33);
        // a tall tail that sweeps, and the fin on its back
        blob(g, tone[0], 103, 29 + t, 110, 16 + t * 1.2, 120, 6 + t * 1.4, 117, 19 + t * 1.3,
                112, 29 + t, 116, 37 + t * 1.2, 118, 45 + t * 1.3, 108, 37 + t);
        blob(g, tone[0], 50, 19, 62, 10, 70, 6, 69, 13, 74, 21);
        blob(g, tone[1], 6, 32, 24, 34, 50, 35, 76, 33 + t * 0.3, 50, 39, 22, 40);
        // wide mouth, eye, gills and the near fin
        g.line(4, 28, 14, 31, 1, argb(tone[2]));
        g.box(13, 25, 2, 2, argb(tone[2]));
        for (int i = 0; i < 4; i++) {
            g.line(26 + i * 3, 26, 25 + i * 3, 33, 1, argb(tone[2]));
        }
        blob(g, tone[2], 34, 34, 40, 44, 50, 54 - swing * 2, 56, 55 - swing * 2, 50, 44, 48, 34);
        // rows of pale spots
        for (int row = 0; row < 4; row++) {
            for (int x = 20 + row % 2 * 3; x < 94 - row * 4; x += 7) {
                double bend = Math.max(0, x - 60) / 48.0 * t;
                int y = (int) (20 + row * 4 + bend + (x > 70 ? (x - 70) * (1.5 - row) / 7 : 0));
                if (x < 38 && row > 1) {
                    continue;
                }
                g.box(x, y, 2, row % 2 == 0 ? 2 : 1, argb(tone[3]));
            }
        }
    }

    private static void manta(CellGrid g, String[] tone, double swing) {
        double lift = (swing + 1) * 5;
        double tip = lift;
        // a long thin tail that trails and waves
        for (int x = 78; x < 122; x++) {
            int y = 30 + (int) Math.round(Math.sin(x / 9.0 - swing * 2) * (x - 78) / 18.0);
            g.box(x, y, 1, x < 96 ? 2 : 1, argb(tone[0]));
        }
        // both wings, their tips drawn in and swept back as they beat
        blob(g, tone[0], 20, 24, 34, 18, 48 + lift, 8 + tip * 0.7, 66 + lift, 2 + tip,
                66, 12 + lift, 70, 22, 84, 29, 70, 37, 66, 48 - lift, 66 + lift, 58 - tip,
                48 + lift, 52 - tip * 0.7, 34, 42, 20, 36, 17, 30);
        // the horns either side of the mouth
        blob(g, tone[0], 24, 22, 14, 19, 6, 19, 10, 23, 20, 27);
        blob(g, tone[0], 24, 38, 14, 41, 6, 41, 10, 37, 20, 33);
        blob(g, tone[2], 17, 27, 22, 30, 17, 33);
        // pale shoulders, a ridge down the back and the eyes
        blob(g, tone[1], 30, 24, 44, 19 + lift * 0.4, 54, 20 + lift * 0.5, 44, 27, 32, 28);
        blob(g, tone[1], 30, 36, 44, 41 - lift * 0.4, 54, 40 - lift * 0.5, 44, 33, 32, 32);
        g.line(40, 30, 70, 30, 1, argb(tone[2]));
        g.box(20, 22, 2, 2, argb(tone[3]));
        g.box(20, 37, 2, 2, argb(tone[3]));
        for (int k = 0; k < 6; k++) {
            g.put(56 + k * 3, 25 + k % 2, argb(tone[1]));
            g.put(56 + k * 3, 35 - k % 2, argb(tone[1]));
        }
    }
}
