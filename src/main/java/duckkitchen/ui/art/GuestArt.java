package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.CellGrid.mix;

import duckkitchen.logic.customer.CustomerKind;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.scene.image.Image;

/**
 * The customers: twelve animals in three looks each, drawn from code on a {@value #WIDTH} by
 * {@value #HEIGHT} grid and shaded the way the fish are.
 */
public final class GuestArt {

    /** Cells across a portrait. */
    public static final int WIDTH = 48;
    /** Cells down a portrait. */
    public static final int HEIGHT = 56;

    private static final Map<Integer, Image> CACHE = new HashMap<>();

    /**
     * @param kind which animal
     * @param look which of its looks, 0 to 2
     * @return its portrait, one pixel for each cell
     */
    public static Image image(CustomerKind kind, int look) {
        return CACHE.computeIfAbsent(kind.ordinal() * 3 + look,
                key -> draw(kind.ordinal(), look).image());
    }

    private static final int W = 48, H = 54, DARK = 0xFF1d1420, WHITE = 0xFFfdfbf4;
    private static final int SHADOW = 0xFF241a46, SHINE = 0xFFfff6d6, BLUSH = 0xFFff6490;

    private final CellGrid g = new CellGrid(W, H);

    /** What the light does to each cell, kept so a patch of another colour is shaded the same way. */
    private final int[] light = new int[W * H], raw = new int[W * H];
    private final double[] amount = new double[W * H];
    private final boolean[] body = new boolean[W * H];
    /** Set while drawing things that sit on the body the way fins do on a fish. */
    boolean fin;
    boolean softWhite;

    private boolean isBody(int x, int y) {
        return x >= 0 && y >= 0 && x < W && y < H && body[y * W + x];
    }

    void set(int x, int y, int base, int col, double t) {
        int i = y * W + x;
        raw[i] = base;
        light[i] = col;
        // white keeps clean: a full shade would turn it grey
        amount[i] = softWhite && base == argb("#fbf8f0") && col == SHADOW ? t * 0.5 : t;
        g.put(x, y, mix(base, col, amount[i]));
    }

    /** One piece, shaded as FishArt shades: big pieces like a body, small ones like a fin. */
    void part(String hex, Consumer<CellGrid> shape) {
        CellGrid m = new CellGrid(W, H);
        shape.accept(m);
        int base = argb(hex), cells = 0, on = 0, same = 0;
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                if (m.get(x, y) != 0) {
                    cells++;
                    on += body[y * W + x] ? 1 : 0;
                    same += body[y * W + x] && raw[y * W + x] == base ? 1 : 0;
                }
            }
        }
        boolean patch = !fin && on >= cells * 0.85 && same < cells / 2;
        boolean big = !fin && !patch && cells >= 150;
        for (int x = 0; x < W; x++) {
            int top = 0, low = -1;
            for (int y = 0; y < H; y++) {
                if (m.get(x, y) == 0) {
                    continue;
                }
                if (y > low) {
                    top = y;
                    low = y;
                    while (low < H - 1 && m.get(x, low + 1) != 0) {
                        low++;
                    }
                }
                int i = y * W + x;
                if (patch && body[i]) {
                    set(x, y, base, light[i], amount[i]);
                } else if (big) {
                    double t = (y - top + 0.5) / (low - top + 1);
                    boolean checker = (x + y) % 2 == 0;
                    int col = SHADOW;
                    double a = 0;
                    if (y == top && low - top > 3) {
                        a = 0.34;
                    } else if (t < 0.2) {
                        a = checker || t < 0.14 ? 0.22 : 0.06;
                    } else if (t < 0.38) {
                        col = SHINE;
                        a = checker && t > 0.3 ? 0.08 : 0.24;
                    } else if (t > 0.86) {
                        a = 0.26;
                    } else if (t > 0.74 && checker) {
                        a = 0.14;
                    } else if (x % 4 == (y / 2 % 2) * 2 && y % 2 == 0 && base != WHITE) {
                        col = SHINE;
                        a = 0.16;
                    }
                    set(x, y, base, col, a);
                    body[i] = true;
                } else {
                    boolean beside = isBody(x - 1, y) && m.get(x - 1, y) == 0
                            || isBody(x, y - 1) && m.get(x, y - 1) == 0
                            || isBody(x, y + 1) && m.get(x, y + 1) == 0;
                    set(x, y, base, SHADOW, beside ? 0.28 : 0);
                    body[i] = false;
                }
            }
        }
        if (big) {
            for (int x = 0; x < W; x++) {
                for (int y = 0; y < H; y++) {
                    if (m.get(x, y) == 0 && g.get(x, y) != 0 && !body[y * W + x]
                            && (m.get(x - 1, y) != 0 || m.get(x, y - 1) != 0 || m.get(x, y + 1) != 0)) {
                        g.put(x, y, mix(g.get(x, y), SHADOW, 0.28));
                    }
                }
            }
        }
    }

    void oval(String hex, double x, double y, double rx, double ry) {
        part(hex, m -> m.oval(x, y, rx, ry, 1));
    }

    void both(String hex, double x, double y, double rx, double ry) {
        oval(hex, x, y, rx, ry);
        oval(hex, W - x, y, rx, ry);
    }

    void poly(String hex, double... p) {
        part(hex, m -> m.poly(1, p));
    }

    void mirrored(String hex, double... p) {
        poly(hex, p);
        double[] q = p.clone();
        for (int i = 0; i < q.length; i += 2) {
            q[i] = W - q[i];
        }
        poly(hex, q);
    }

    void box(String hex, int x, int y, int w, int h, int radius) {
        part(hex, m -> m.round(x, y, w, h, radius, 1));
    }

    void dot(int x, int y, int col) {
        g.put(x, y, col);
    }

    void blush(int x, int y) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 2; j++) {
                if (g.get(x + i, y + j) != 0) {
                    g.put(x + i, y + j, mix(g.get(x + i, y + j), BLUSH, 0.82));
                }
            }
        }
    }

    /** The glossy eye the fish have: a soft white ring, a big dark bead and two glints. */
    double ring = 0.5;

    void eye(int x, int y) {
        for (int i = 0; i < 5; i++) {
            for (int[] at : new int[][] {{i, -1}, {i, 5}, {-1, i}, {5, i}}) {
                if (g.get(x + at[0], y + at[1]) != 0) {
                    g.put(x + at[0], y + at[1], mix(g.get(x + at[0], y + at[1]), WHITE, ring));
                }
            }
        }
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (!((i == 0 || i == 4) && (j == 0 || j == 4))) {
                    dot(x + i, y + j, DARK);
                }
            }
        }
        for (int[] at : new int[][] {{1, 1}, {2, 1}, {1, 2}, {2, 2}, {3, 3}}) {
            dot(x + at[0], y + at[1], WHITE);
        }
    }

    void happy(int x, int y) {
        for (int[] at : new int[][] {{0, 2}, {1, 1}, {2, 0}, {3, 1}, {4, 2}, {0, 1}, {1, 0}, {3, 0}, {4, 1}}) {
            if (at[1] != 0 || at[0] != 1 && at[0] != 3) {
                dot(x + at[0], y + at[1], DARK);
            }
        }
        dot(x + 1, y, DARK);
        dot(x + 3, y, DARK);
    }

    void eyes(int y, int gap, boolean shut) {
        if (shut) {
            happy(24 - gap - 5, y + 1);
            happy(24 + gap, y + 1);
        } else {
            eye(24 - gap - 5, y);
            eye(24 + gap, y);
        }
        blush(24 - gap - 6, y + 6);
        blush(24 + gap + 3, y + 6);
    }

    void smile(int y) {
        for (int[] at : new int[][] {{-2, 0}, {-1, 1}, {0, 1}, {1, 0}}) {
            dot(24 + at[0], y + at[1], DARK);
        }
    }

    void nose(String hex, int y) {
        for (int i = -2; i <= 2; i++) {
            dot(24 + i, y, argb(hex));
        }
        for (int i = -1; i <= 1; i++) {
            dot(24 + i, y + 1, argb(hex));
        }
        dot(23, y, mix(argb(hex), WHITE, 0.6));
    }

    void soft(int x, int y) {
        if (g.get(x, y) != 0) {
            g.put(x, y, mix(g.get(x, y), DARK, 0.28));
        }
    }

    void whisker(int x, int y) {
        if (g.get(x, y) != 0) {
            g.put(x, y, mix(g.get(x, y), DARK, 0.45));
        }
    }

    void whiskers(int y, String hex) {
        for (int i = 0; i < 4; i++) {
            whisker(7 + i, y);
            whisker(40 - i, y);
            whisker(7 + i, y + 3);
            whisker(40 - i, y + 3);
        }
    }

    void teeth(int y) {
        for (int x = 22; x <= 26; x++) {
            for (int j = 0; j < 3; j++) {
                dot(x, y + j, x == 22 || x == 26 || j == 2 ? DARK : x == 24 ? argb("#b8a8b8") : WHITE);
            }
        }
    }

    // ---- clothes and extras ----

    void torso(String shirt, String trim, int pattern) {
        poly(shirt, 14, 31, 34, 31, 41, 54, 7, 54);
        if (pattern == 0) {
            mirrored(trim, 17, 31, 24, 38, 21, 41, 15, 34);
            for (int y = 43; y < 54; y += 5) {
                oval(trim, 24, y, 1.3, 1.3);
            }
        } else if (pattern == 1) {
            for (int y = 40; y < 54; y += 6) {
                for (int x = 0; x < W; x++) {
                    for (int j = 0; j < 2; j++) {
                        if (g.get(x, y + j) != 0) {
                            g.put(x, y + j, mix(g.get(x, y + j), argb(trim), 0.85));
                        }
                    }
                }
            }
        } else {
            box(trim, 16, 41, 16, 14, 3);
            mirrored(trim, 15, 32, 18, 31, 22, 42, 19, 43);
            both("#ffe070", 18.5, 43, 1.6, 1.6);
        }
    }

    void paws(String hex) {
        fin = true;
        both(hex, 12, 49, 5.5, 4.5);
        fin = false;
        for (int x : new int[] {11, 13, 35, 37}) {
            soft(x, 51);
            soft(x, 52);
        }
    }

    void strawHat(int y) {
        oval("#e8c068", 24, y, 19, 3.8);
        part("#f4d484", m -> m.round(14, y - 8, 20, 9, 4, 1));
        part("#e0584c", m -> m.box(14, y - 3, 20, 3, 1));
    }

    void beanie(String hex, int y) {
        part(hex, m -> {
            for (int x = 11; x < 37; x++) {
                double up = Math.sqrt(Math.max(0, 1 - Math.pow((x - 23.5) / 13, 2)));
                m.box(x, y - 8 * up, 1, 8 * up + 1, 1);
            }
        });
        part(mixHex(hex, 0.4), m -> m.round(11, y - 1, 26, 4, 2, 1));
        oval("#fff4e0", 24, y - 9, 3, 3);
    }

    private static String mixHex(String hex, double toWhite) {
        return String.format("#%06x", mix(argb(hex), 0xFFFFFFFF, toWhite) & 0xFFFFFF);
    }

    void bow(String hex, int x, int y) {
        fin = true;
        poly(hex, x, y, x - 7, y - 4, x - 7, y + 4);
        poly(hex, x, y, x + 7, y - 4, x + 7, y + 4);
        oval("#ffe070", x, y, 2.2, 2.2);
        fin = false;
    }

    void scarf(String hex) {
        fin = true;
        box(hex, 12, 32, 24, 5, 2);
        box(hex, 28, 35, 7, 12, 2);
        for (int x = 29; x < 34; x += 2) {
            dot(x, 47, argb(hex));
            dot(x, 48, mix(argb(hex), DARK, 0.4));
        }
        fin = false;
    }

    void glasses(int y, int gap, String hex) {
        int col = argb(hex);
        for (int cx : new int[] {24 - gap - 3, 24 + gap + 2}) {
            for (int a = 0; a < 360; a += 5) {
                dot((int) Math.floor(cx + 0.5 + 4.6 * Math.cos(Math.toRadians(a))),
                        (int) Math.floor(y + 2.5 + 4.6 * Math.sin(Math.toRadians(a))), col);
            }
        }
        for (int x = 24 - gap + 2; x < 24 + gap - 1; x++) {
            dot(x, y + 1, col);
        }
    }

    void flower(int x, int y, String hex) {
        fin = true;
        for (int a = 0; a < 5; a++) {
            oval(hex, x + 3.2 * Math.cos(a * 1.2566), y + 3.2 * Math.sin(a * 1.2566), 2.3, 2.3);
        }
        oval("#ffd840", x, y, 2, 2);
        fin = false;
    }

    void sailor() {
        box("#fdfbf4", 15, 3, 18, 7, 3);
        box("#3c6cc0", 14, 8, 20, 3, 1);
        oval("#e0584c", 24, 3, 2.5, 1.5);
    }

    /** A shiba: white cheeks and brows, a curled tail and a neckerchief. */
    void shiba(int v) {
        String fur = new String[] {"#e8903c", "#4a3c46", "#f2d6a4"}[v];
        String tan = v == 1 ? "#d8975c" : "#fff4e4";
        String[] shirt = SHIRTS[v];
        // curled tail behind the shoulder
        oval(fur, 40.5, 35, 7, 7);
        oval("#fff4e4", 40, 35.5, 3.6, 3.6);
        oval(fur, 39.5, 36.5, 1.8, 1.8);
        torso(shirt[0], shirt[1], v);
        // thick upright ears
        mirrored(fur, 7, 18, 9.5, 2, 13, 1, 22, 10);
        mirrored("#f6dcc0", 10.5, 12, 11.5, 5, 17, 9.5);
        // head with the fluffy shiba cheeks
        oval(fur, 24, 19, 15.5, 13);
        both(fur, 13.5, 25, 8.5, 7);
        if (v == 1) {
            both(tan, 13, 25.5, 6.5, 5);
        }
        both("#fff4e4", 14.5, 27.5, 6.5, 4.8);
        oval("#fff4e4", 24, 28, 9, 6.8);
        // eyebrow dots
        both(tan, 17.5, 13, 2.6, 1.9);
        if (v == 0) {
            happy(15, 18);
            happy(28, 18);
            blush(10, 23);
            blush(35, 23);
        } else {
            eyes(17, 4, false);
        }
        // big black nose, open mouth, tongue
        for (int x = 22; x <= 26; x++) { dot(x, 23, DARK); dot(x, 24, DARK); }
        for (int x = 23; x <= 25; x++) dot(x, 25, DARK);
        dot(23, 23, argb("#9a8aa0"));
        dot(24, 26, DARK);
        smile(27);
        for (int x = 23; x <= 25; x++) { dot(x, 29, argb("#f2788c")); dot(x, 30, argb("#f2788c")); }
        dot(24, 31, argb("#f2788c"));
        dot(24, 29, argb("#c85468"));
        paws("#fff4e4");
        // neckerchief
        String cloth = new String[] {"#4a9a68", "#d84c48", "#4a78c0"}[v];
        fin = true;
        poly(cloth, 14, 33, 34, 33, 24, 43);
        for (int[] at : new int[][] {{19, 35}, {24, 35}, {29, 35}, {22, 38}, {26, 38}}) {
            dot(at[0], at[1], argb("#fff4e0"));
        }
        fin = false;
    }

    /** A dugong: a round head, two soft whisker pads, flippers, a whale tail and sea grass. */
    void dugong(int v) {
        String skin = new String[] {"#9aaec8", "#bca294", "#d4b6c0"}[v];
        String pale = new String[] {"#d4dfee", "#ecdccc", "#f8e6e8"}[v];
        int lip = argb("#6c5470");
        String[] shirt = SHIRTS[v];
        fin = true;
        poly(skin, 33, 46, 39, 24, 43, 24, 44, 46);
        poly(skin, 41, 26, 36, 19, 34, 11, 39, 14, 41.5, 18, 43, 13, 47.5, 9, 47, 19, 43, 26);
        fin = false;
        torso(shirt[0], shirt[1], v);
        // a round head, narrowing a little towards the chin so nothing juts out
        poly(skin, 19, 5, 29, 5, 35, 8, 39, 14, 40, 22, 38, 29, 33, 35, 28, 37, 20, 37, 15, 35,
                10, 29, 8, 22, 9, 14, 13, 8);
        // two soft whisker pads side by side
        oval(pale, 20.5, 29, 4.6, 4.4);
        oval(pale, 27.5, 29, 4.6, 4.4);
        eyes(15, 7, v == 2);
        dot(22, 22, lip);
        dot(26, 22, lip);
        for (int y = 27; y <= 33; y++) {
            dot(24, y, lip);
        }
        dot(23, 34, lip);
        dot(25, 34, lip);
        for (int[] at : new int[][] {{19, 28}, {21, 30}, {18, 31}}) {
            soft(at[0], at[1]);
            soft(48 - at[0], at[1]);
        }
        // flippers rather than round paws
        fin = true;
        poly(skin, 15, 42, 18, 47, 14, 53, 7, 54, 6, 50, 10, 44);
        poly(skin, 33, 42, 30, 47, 34, 53, 41, 54, 42, 50, 38, 44);
        fin = false;
        if (v != 1) {
            for (int i = 0; i < 9; i++) {
                dot(27 + i, 33 + i / 3, argb("#7ccc6c"));
                dot(27 + i, 34 + i / 3, argb("#3c8c48"));
            }
            for (int i = 0; i < 4; i++) {
                dot(34 + i, 34 - i, argb("#7ccc6c"));
                dot(32 + i, 37 + i, argb("#5cb05c"));
            }
        }
        if (v == 0) {
            flower(35, 8, "#ff90b8");
        } else if (v == 1) {
            sailor();
        } else {
            bow("#58b8e8", 34, 8);
        }
    }

    /** The top of a lop ear folds forward and shows its pink side. */
    private void foldedEar(String fur) {
        fin = true;
        poly(fur, 27, 4, 32, 1, 39, 3, 45, 10, 46, 17, 43, 20, 39, 19, 36, 12, 29, 10);
        poly("#ffb0c0", 33, 6, 38, 6, 42, 11, 43, 16, 40, 16, 38, 11, 33, 9);
        fin = false;
        for (int x = 28; x <= 35; x++) {
            soft(x, 11);
        }
    }

    // ---- the mermaid on her rock, drawn with the same brushes ----

    /** @return the mermaid, long coral hair and a starfish, her tail curled round to the right */
    static CellGrid mermaid() {
        GuestArt p = new GuestArt();
        String hair = "#f0688c";
        String skin = "#ffdcc0";
        // the hair behind her
        p.poly(hair, 13, 8, 20, 4, 28, 4, 35, 8, 39, 16, 38, 25, 42, 33, 39, 38, 34, 35, 30, 38,
                18, 38, 14, 35, 9, 38, 6, 33, 10, 25, 9, 16);
        p.mermaidTail();
        p.poly(skin, 20, 30, 28, 30, 30, 34, 29, 40, 19, 40, 18, 34);
        p.oval("#ffa0c0", 21, 34.5, 3, 2.6);
        p.oval("#ffa0c0", 27, 34.5, 3, 2.6);
        p.fin = true;
        p.poly(skin, 18, 32, 21, 34, 19, 39, 23, 42, 22, 44, 18, 43, 15, 39);
        p.poly(skin, 30, 32, 27, 34, 29, 39, 25, 42, 26, 44, 30, 43, 33, 39);
        p.fin = false;
        p.oval(skin, 24, 19, 12.5, 12);
        p.eyes(18, 3, false);
        p.smile(27);
        // the fringe and the locks beside the face
        p.poly(hair, 11, 17, 13, 10, 19, 5, 29, 5, 35, 9, 37, 17, 32, 13, 27, 12, 22, 15, 16, 14);
        p.poly(hair, 10, 14, 14, 14, 13, 27, 10, 30);
        p.poly(hair, 38, 14, 34, 14, 35, 27, 38, 30);
        p.fin = true;
        p.poly("#ffd45a", 34, 5, 35.5, 8.5, 39, 9, 36.5, 11.5, 37.5, 15, 34, 13, 30.5, 15,
                31.5, 11.5, 29, 9, 32.5, 8.5);
        p.fin = false;
        return p.finished();
    }

    private void mermaidTail() {
        fin = true;
        poly("#70e4d0", 40, 45, 37, 34, 41, 36, 43, 39, 45, 35, 48, 33, 47, 43, 44, 47);
        fin = false;
        poly("#38c4b0", 17, 39, 31, 39, 34, 43, 39, 44, 43, 42, 46, 45, 43, 50, 36, 53, 24, 53,
                18, 50, 15, 45);
        poly("#a8f0dc", 20, 41, 28, 41, 29, 45, 34, 48, 30, 50, 23, 49, 19, 45);
        // a few scales, as shade only
        for (int[] at : new int[][] {{22, 44}, {26, 47}, {32, 51}, {37, 49}, {18, 46}}) {
            soft(at[0], at[1]);
            soft(at[0] + 1, at[1] + 1);
            soft(at[0] + 2, at[1]);
        }
    }

    // ---- the twelve ----

    private static CellGrid draw(int kind, int v) {
        GuestArt p = new GuestArt();
        p.paint(kind, v);
        return p.finished();
    }

    private CellGrid finished() {
        // two spare rows on top, so ears and hats keep their line
        CellGrid out = new CellGrid(W, H + 2);
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                out.put(x, y + 2, g.get(x, y));
            }
        }
        out.outline(DARK);
        return out;
    }

    private static final String[][] SHIRTS = {{"#58a8d8", "#fff4d8"}, {"#e8786c", "#fff4d8"}, {"#5cb48c", "#3c5c9c"}};

    void paint(int kind, int v) {
        String[] shirt = SHIRTS[(v + kind) % 3];
        switch (kind) {
            case 0 -> {
                String fur = new String[] {"#f0a050", "#9ca4bc", "#fbf4e8"}[v];
                torso(shirt[0], shirt[1], (v + kind) % 3);
                mirrored(fur, 9, 17, 10, 2, 21, 9);
                mirrored("#ff9cb0", 12, 12, 12, 6, 17, 9);
                oval(fur, 24, 20, 16, 14);
                if (v == 2) {
                    poly("#e8944c", 9, 14, 20, 7, 21, 15, 12, 20);
                    poly("#5c4c58", 30, 7, 39, 15, 34, 19, 28, 13);
                } else {
                    for (int x : new int[] {19, 23, 27}) {
                        part(mixHex(fur, -0.0), m -> m.box(x, 7, 2, x == 23 ? 6 : 4, 1));
                        for (int y = 7; y < (x == 23 ? 13 : 11); y++) {
                            soft(x, y);
                            soft(x + 1, y);
                        }
                    }
                }
                oval("#fff4e4", 24, 27, 8, 5);
                eyes(17, 4, false);
                nose("#f0708c", 24);
                smile(27);
                whiskers(24, fur);
                paws(fur);
                if (v == 1) {
                    glasses(17, 4, "#c88c2c");
                } else if (v == 2) {
                    bow("#e8588c", 36, 8);
                }
            }
            case 1 -> {
                String fur = new String[] {"#c8935c", "#94684c", "#e0b070"}[v];
                torso(shirt[0], shirt[1], (v + kind) % 3);
                both(fur, 11, 9, 4, 4.5);
                both("#8c5c3c", 11, 9, 2, 2.5);
                box(fur, 8, 7, 32, 28, 11);
                box(mixHex("#a87450", v == 1 ? 0 : 0.08), 15, 22, 18, 13, 6);
                for (int x : new int[] {20, 27}) {
                    dot(x, 24, DARK);
                    dot(x + 1, 24, DARK);
                    dot(x, 25, DARK);
                }
                eyes(15, 5, true);
                smile(30);
                paws(fur);
                if (v == 0) {
                    oval("#ff9c2c", 24, 5, 5, 4.5);
                    oval("#58a850", 27, 1.5, 3, 1.6);
                } else if (v == 2) {
                    flower(37, 9, "#ff90b8");
                } else {
                    strawHat(10);
                }
            }
            case 2 -> {
                String fur = new String[] {"#a06c48", "#6c4c40", "#c8985c"}[v];
                torso(shirt[0], shirt[1], (v + kind) % 3);
                both(fur, 9, 11, 4.5, 4.5);
                oval(fur, 24, 20, 16.5, 13.5);
                oval("#f8e4c4", 24, 27, 13, 7.5);
                eyes(15, 5, false);
                nose("#3c2830", 22);
                smile(27);
                for (int x : new int[] {15, 17, 30, 32}) {
                    dot(x, 25, argb("#a88868"));
                    dot(x + 1, 27, argb("#a88868"));
                }
                paws(fur);
                if (v == 0) {
                    oval("#9ca0b0", 24, 48, 6, 4.5);
                } else if (v == 1) {
                    part("#f8b8a0", m -> m.poly(1, 24, 53, 16, 45, 19, 42, 24, 41, 29, 42, 32, 45));
                    for (int x : new int[] {20, 24, 28}) {
                        for (int y = 44; y < 50; y++) {
                            dot(x + (x - 24) * (49 - y) / 16, y, argb("#c8786c"));
                        }
                    }
                } else {
                    scarf("#e0584c");
                }
            }
            case 3 -> {
                String fur = new String[] {"#fbf6ee", "#f4e8d4", "#fbe8ec"}[v];
                String ink = new String[] {"#40384c", "#8c5c40", "#8c7ca0"}[v];
                torso(shirt[0], shirt[1], (v + kind) % 3);
                both(ink, 11, 9, 6.5, 6.5);
                oval(fur, 24, 20, 16.5, 14.5);
                both(ink, 15, 20, 7, 8);
                ring = 0.12;
                eyes(17, 5, false);
                nose("#3c2830", 25);
                smile(28);
                paws(ink);
                if (v == 0) {
                    part("#6cc050", m -> m.poly(1, 30, 30, 40, 24, 44, 27, 36, 32));
                } else if (v == 1) {
                    beanie("#e89038", 10);
                } else {
                    bow("#8c78d8", 24, 36);
                }
            }
            case 4 -> shiba(v);
            case 5 -> {
                String fur = new String[] {"#fbf6f0", "#c89c78", "#b8b4c8"}[v];
                torso(shirt[0], shirt[1], (v + kind) % 3);
                oval(fur, 16, 12, 4.5, 11.5);
                oval("#ffb0c0", 16, 12, 2, 8.5);
                if (v == 2) {
                    oval(fur, 31, 11, 4.8, 9);
                    oval("#ffb0c0", 31, 11, 2, 6);
                } else {
                    oval(fur, 32, 12, 4.5, 11.5);
                    oval("#ffb0c0", 32, 12, 2, 8.5);
                }
                oval(fur, 24, 23, 15, 12.5);
                if (v == 2) {
                    foldedEar(fur);
                }
                eyes(20, 4, false);
                nose("#f0708c", 27);
                smile(29);
                teeth(31);
                paws(fur);
                if (v == 0) {
                    flower(35, 17, "#ff7890");
                } else if (v == 1) {
                    glasses(20, 4, "#5c4090");
                }
            }
            case 6 -> {
                String fur = new String[] {"#3c4c78", "#40404c", "#a4b0c4"}[v];
                torso(fur, "#ffffff", 3);
                oval("#fbf8f0", 24, 45, 10, 12);
                oval(fur, 24, 20, 16, 14.5);
                part("#fbf8f0", m -> {
                    m.oval(18.5, 21, 7.5, 8, 1);
                    m.oval(29.5, 21, 7.5, 8, 1);
                    m.oval(24, 27, 10, 6.5, 1);
                });
                eyes(17, 4, false);
                poly("#ffa828", 19, 25, 29, 25, 24, 30);
                dot(23, 26, argb("#fff0a0"));
                both(fur, 9, 44, 4, 9);
                if (v == 0) {
                    bow("#e0484c", 24, 36);
                } else if (v == 1) {
                    poly(fur, 21, 7, 19, 1, 24, 5, 25, 0, 28, 7);
                    scarf("#e0584c");
                } else {
                    beanie("#58a8d8", 10);
                }
            }
            case 7 -> {
                String fur = new String[] {"#7cc858", "#48b8a8", "#f0b440"}[v];
                torso(shirt[0], shirt[1], (v + kind) % 3);
                both(fur, 14, 12, 8, 8);
                oval(fur, 24, 23, 18, 12);
                oval(mixHex(fur, 0.55), 24, 31, 12, 4);
                both("#ffffff", 14, 12, 5.5, 5.5);
                eye(12, 10);
                eye(31, 10);
                for (int x = 13; x <= 35; x++) {
                    dot(x, 25 + (int) Math.round(3 * Math.sin(Math.PI * (x - 13) / 22.0)), DARK);
                }
                blush(8, 24);
                blush(36, 24);
                dot(22, 19, DARK);
                dot(26, 19, DARK);
                paws(fur);
                if (v == 0) {
                    flower(38, 6, "#ff90b8");
                } else if (v == 1) {
                    bow("#e8588c", 24, 36);
                } else {
                    scarf("#3c80c8");
                }
            }
            case 8 -> {
                String fur = new String[] {"#b07848", "#4c444c", "#e8b058"}[v];
                String pale = v == 1 ? "#c8a078" : "#f4d8ac";
                torso(shirt[0], shirt[1], (v + kind) % 3);
                both(fur, 11, 9, 6, 6);
                both(pale, 11, 9, 3, 3);
                oval(fur, 24, 20, 16.5, 14.5);
                oval(pale, 24, 27, 9, 7);
                eyes(16, 5, false);
                nose("#3c2830", 23);
                smile(28);
                paws(fur);
                if (v == 0) {
                    scarf("#58a050");
                } else if (v == 1) {
                    beanie("#d85048", 10);
                } else {
                    part("#ffc030", m -> m.round(17, 43, 14, 11, 3, 1));
                    box("#e8903c", 16, 42, 16, 3, 1);
                }
            }
            case 9 -> dugong(v);
            case 10 -> {
                String fur = new String[] {"#f08038", "#f4f4f8", "#f0cc88"}[v];
                String tip = new String[] {"#5c3434", "#a8b4d0", "#a87850"}[v];
                oval(fur, 41, 41, 6, 12);
                oval("#fffaf2", 42.5, 32, 4, 5);
                torso(shirt[0], shirt[1], (v + kind) % 3);
                mirrored(fur, v == 2 ? 5 : 8, 19, v == 2 ? 6 : 10, 0, 22, 10);
                mirrored(tip, v == 2 ? 5.5 : 8.8, 8, v == 2 ? 6 : 10, 0, v == 2 ? 12 : 14, 5);
                mirrored("#ffd8d0", v == 2 ? 9 : 11, 15, v == 2 ? 9 : 11, v == 2 ? 6 : 8, 17, 11);
                oval(fur, 24, 21, 15.5, 13);
                mirrored("#fffaf2", 6, 23, 18, 23, 24, 33, 14, 33);
                oval("#fffaf2", 24, 28, 6, 5);
                eyes(17, 4, v == 0);
                nose("#3c2830", 25);
                smile(29);
                paws(tip);
                if (v == 0) {
                    scarf("#4c8cc8");
                } else if (v == 1) {
                    flower(36, 10, "#8cc8f8");
                } else {
                    glasses(17, 4, "#3c2c34");
                }
            }
            default -> {
                String fur = new String[] {"#f0b458", "#b4acb8", "#fbf0dc"}[v];
                torso(shirt[0], shirt[1], (v + kind) % 3);
                both(fur, 12, 10, 5, 5.5);
                both("#ffa8b8", 12, 10, 2.5, 3);
                oval(fur, 24, 20, 15, 13.5);
                both(fur, 13, 26, 9, 8);
                if (v == 2) {
                    oval("#d89448", 17, 13, 6, 5);
                }
                oval("#fffaf2", 24, 28, 9, 7);
                both("#fffaf2", 13, 28, 5, 4);
                eyes(17, 4, v == 1);
                nose("#f0708c", 24);
                smile(27);
                teeth(29);
                paws("#ffd0c0");
                if (v == 0) {
                    part("#8c6440", m -> m.poly(1, 24, 54, 18, 46, 24, 40, 30, 46));
                    oval("#f0dcb0", 24, 47, 2, 3.5);
                } else if (v == 1) {
                    beanie("#5cb48c", 10);
                } else {
                    bow("#ff8c3c", 24, 36);
                }
            }
        }
    }
}
