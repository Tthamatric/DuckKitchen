package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Fried dishes that are a whole plate of their own: rolls, baskets, a burger, a bento. Some are put
 * together in layers by the player; a layer is only drawn once it has been placed.
 */
public final class FriedDishArt {

    /** Size of a dish in cells. */
    public static final int WIDE = 76;
    public static final int HIGH = 52;
    private static final int INK = CellGrid.argb("#2a1410");
    private static final Map<String, Image> CACHE = new HashMap<>();

    private FriedDishArt() {
    }

    /** @return false for the creatures still served as four plain pieces */
    public static boolean has(FishSpecies species) {
        return species != FishSpecies.SQUID && species != FishSpecies.SHRIMP
                && species != FishSpecies.LOBSTER && species != FishSpecies.BLUE_CRAB
                && species != FishSpecies.TRIGGERFISH;
    }

    /**
     * @param x middle of the dish
     * @param y middle of the dish
     * @param cell side of one square on screen
     * @param done how far the frying went: 0 raw, 1 golden, 2 deep, 3 burnt
     * @param layers layers placed so far; pass a large number for a finished dish
     */
    public static void draw(GraphicsContext g, FishSpecies species, double x, double y, double cell,
            int done, int layers) {
        Image image = CACHE.computeIfAbsent(species.name() + done + ":" + Math.min(layers, 9),
                key -> paint(species, done, true, layer -> layer < layers).image());
        CellGrid.stamp(g, image, x - WIDE * cell / 2, y - HIGH * cell / 2, cell);
    }

    /** Draws one layer of a dish by itself, filling a box of the given size round x, y. */
    public static void ingredient(GraphicsContext g, FishSpecies species, int layer, double x,
            double y, double wide, double high) {
        CellGrid grid = paint(species, 1, false, each -> each == layer);
        int left = WIDE;
        int top = HIGH;
        int right = 0;
        int bottom = 0;
        for (int i = 0; i < WIDE; i++) {
            for (int j = 0; j < HIGH; j++) {
                if (grid.get(i, j) != 0) {
                    left = Math.min(left, i);
                    top = Math.min(top, j);
                    right = Math.max(right, i + 1);
                    bottom = Math.max(bottom, j + 1);
                }
            }
        }
        double cell = Math.min(3, Math.min(wide / (right - left), high / (bottom - top)));
        CellGrid.stamp(g, grid.image(), x - (left + right) * cell / 2, y - (top + bottom) * cell / 2,
                cell);
    }

    private static CellGrid paint(FishSpecies species, int done, boolean base, IntPredicate show) {
        CellGrid d = new CellGrid(WIDE, HIGH);
        switch (species) {
            case SARDINE -> sardine(d, done, base, show);
            case SALMON -> salmon(d, done, base, show);
            case EEL -> skewers(d, done, base, show);
            case ANCHOVY -> anchovy(d, done, base, show);
            case BARRACUDA -> barracuda(d, done, base, show);
            case NEEDLEFISH -> needlefish(d, done, base, show);
            case OCTOPUS -> takoyaki(d, done, base, show);
            case CUTTLEFISH -> cuttlefish(d, done, base, show);
            case FLOUNDER -> flounder(d, done, base, show);
            case ANGLERFISH -> anglerfish(d, done, base, show);
            case SPIDER_CRAB -> spiderCrab(d, done, base, show);
            case SWORDFISH -> burger(d, done, base, show);
            case GROUPER -> tacos(d, done, base, show);
            case COBIA -> bento(d, done, base, show);
            case MACKEREL -> tendon(d, done, base, show);
            case TUNA -> katsu(d, done, base, show);
            case SEA_BASS -> fishAndChips(d, done, base, show);
            case OYSTER -> omelette(d, done, base, show);
            default -> throw new IllegalArgumentException(species + " is served as plain pieces");
        }
        return d;
    }

    private static void sardine(CellGrid d, int done, boolean base, IntPredicate show) { // sardine: whole fish, side by side
        if (base) {
            plate(d);
        }
        if (show.test(0)) {
            greens(d, 60, 36, 4);
            greens(d, 15, 33, 8);
        }
        if (show.test(1)) {
            for (int i = 0; i < 4; i++) {
                int x = 16 + i * 13;
                flat(d, "#8a9ab8", x + 8, 15, x + 7, 3, x + 12, 8, x + 18, 4, x + 13, 15);
                fry(d, done, i + 11, 0.35,
                        m -> m.poly(1, x - 4, 40, x - 5, 33, x + 6, 15, x + 14, 13, x + 15, 20,
                                x + 5, 40, x, 43));
                flat(d, "#c8d4e4", x - 5, 36, x + 3, 37, x + 3, 42, x - 2, 49, x - 6, 43);
                layer(d, p -> p.box(x - 2, 40, 2, 2, c("#2a1410")));
                layer(d, p -> p.line(x + 2, 34, x + 10, 19, 1, c("#fff0c0")));
            }
        }
        if (show.test(2)) {
            lemon(d, 68, 30);
        }
        if (show.test(3)) {
            sauce(d, 66, 45, "#4a200c");
        }
    }

    private static void salmon(CellGrid d, int done, boolean base, IntPredicate show) { // salmon: fanned on a dark board
        if (base) {
            box(d, "#8a5a34", 2, 30, 72, 18, 3);
            box(d, "#a8703c", 4, 31, 68, 13, 2);
        }
        if (show.test(0)) {
            for (int i = 0; i < 4; i++) {
                disc(d, "#3f8a34", 8 + i * 4, 34 - i * 3, 5.5, 4.5);
                disc(d, "#d8f4b8", 8 + i * 4, 34 - i * 3, 3.8, 3);
            }
        }
        if (show.test(1)) {
            for (int i = 0; i < 4; i++) {
                int x = 22 + i * 11, y = 31 - i;
                fry(d, done, 5 + i, 0.3,
                        m -> m.poly(1, x - 8, y + 8, x + 4, y - 11, x + 13, y - 7, x + 3, y + 11));
                flat(d, "#f47e4a", x - 3, y + 6, x + 5, y - 7, x + 9, y - 5, x + 2, y + 8);
                layer(d, p -> {
                    p.line(x - 1, y + 3, x + 4, y + 5, 1, c("#ffd3b8"));
                    p.line(x + 2, y - 2, x + 7, y, 1, c("#ffd3b8"));
                });
            }
        }
        if (show.test(2)) {
            lemon(d, 65, 37);
        }
        if (show.test(3)) {
            sauce(d, 12, 43, "#5a2c12");
        }
    }

    private static void takoyaki(CellGrid d, int done, boolean base, IntPredicate show) { // octopus: takoyaki boat
        if (base) {
            flat(d, "#e8c48a", 2, 28, 74, 28, 62, 50, 14, 50);
            flat(d, "#c89a5a", 8, 31, 68, 31, 60, 46, 16, 46);
        }
        int[][] at = {{20, 27}, {38, 25}, {56, 27}, {28, 37}, {48, 37}};
        for (int[] a : at) {
            if (show.test(0)) {
                nugget(d, done, a[0], a[0], a[1], 9, 8);
            }
            if (show.test(1)) {
                layer(d, p -> {
                    p.oval(a[0], a[1] - 3, 6.5, 3.6, c("#6a2e0c"));
                    p.box(a[0] - 4, a[1] - 1, 2, 4, c("#6a2e0c"));
                    p.box(a[0] - 3, a[1] - 5, 3, 1, c("#b86a30"));
                });
            }
            if (show.test(2)) {
                stripes(d, "#fff6dc", a[0] - 6, a[0] + 7, a[1] - 3, 1.8);
            }
            if (show.test(3)) {
                chives(d, new int[][] {{a[0] - 3, a[1] - 6}, {a[0] + 2, a[1] - 5},
                    {a[0], a[1] - 2}});
            }
        }
        if (base) {
            layer(d, p -> p.line(56, 24, 68, 8, 2, c("#d8a868")));
            flat(d, "#e8c48a", 12, 45, 64, 45, 62, 50, 14, 50);
        }
    }

    private static void anchovy(CellGrid d, int done, boolean base, IntPredicate show) { // anchovy: crispy strips in a paper cone
        if (base) {
            box(d, "#8a5a34", 3, 42, 70, 9, 3);
        }
        if (show.test(1)) {
            for (int i = 0; i < 11; i++) {
                int each = i;
                double lean = (i - 5) * 3.2, high = 6 + noise(i, 2) * 9;
                fry(d, done, each + 31, 0.3,
                        m -> m.line(38 + lean * 0.4, 34, 38 + lean, high, 3, 1));
            }
        }
        if (show.test(0)) {
            flat(d, "#f4e6c8", 16, 22, 60, 22, 40, 51, 36, 51);
            flat(d, "#e0503a", 20, 28, 56, 28, 52, 34, 24, 34);
            layer(d, p -> {
                for (int x = 25; x < 52; x += 6) {
                    p.box(x, 30, 3, 2, c("#fff6e4"));
                }
            });
        }
        if (show.test(2)) {
            for (int[] a : new int[][] {{26, 17}, {34, 12}, {45, 15}, {52, 20}, {39, 21}}) {
                disc(d, "#e0281c", a[0], a[1], 2.6, 2.2);
                layer(d, p -> p.put(a[0], a[1], c("#ffc8a0")));
            }
        }
        if (show.test(3)) {
            sauce(d, 63, 44, "#fff0b0");
        }
    }

    private static void barracuda(CellGrid d, int done, boolean base, IntPredicate show) { // barracuda: skewers on a plate
        if (base) {
            plate(d);
        }
        for (int i = 0; i < 3; i++) {
            int x = 16 + i * 18;
            if (show.test(0)) {
                layer(d, p -> p.line(x - 6, 47, x + 14, 5, 2, c("#e8c890")));
                for (int k = 0; k < 3; k++) {
                    nugget(d, done, 40 + i * 3 + k, x - 1 + k * 5, 36 - k * 10, 6.5, 5.5);
                }
            }
            if (show.test(1)) {
                for (int k = 0; k < 2; k++) {
                    disc(d, "#b8486c", x + 2 + k * 6, 31 - k * 11, 4, 2.4);
                    disc(d, "#f8d0dc", x + 2 + k * 6, 31 - k * 11, 2.2, 1.1);
                }
            }
            if (show.test(2)) {
                stripes(d, "#7a3410", x - 4, x + 12, 25, 6);
            }
        }
        if (show.test(3)) {
            sauce(d, 66, 42, "#4a200c");
        }
    }

    private static void needlefish(CellGrid d, int done, boolean base, IntPredicate show) { // needlefish: long strips in a bamboo cup
        if (base) {
            plate(d);
        }
        if (show.test(1)) {
            for (int i = 0; i < 9; i++) {
                int x = 27 + i * 3;
                double lean = (i - 4) * 1.3;
                double tip = 5 + noise(i, 9) * 9 + i % 2 * 3;
                fry(d, done, 50 + i, 0.2, m -> m.line(x, 33, x + lean, tip, 3, 1));
            }
        }
        if (show.test(0)) {
            flat(d, "#c8924a", 21, 27, 55, 27, 52, 47, 24, 47);
            layer(d, p -> {
                for (int x = 27; x < 52; x += 6) {
                    p.box(x, 29, 1, 17, c("#a8743a"));
                }
                p.box(24, 29, 2, 15, c("#e8b46c"));
            });
            box(d, "#8a5a2a", 20, 25, 36, 4, 1);
            box(d, "#8a5a2a", 23, 40, 30, 3, 1);
        }
        if (show.test(2)) {
            lemon(d, 63, 38);
        }
        if (show.test(3)) {
            sauce(d, 12, 42, "#e86a2a");
        }
    }

    private static void skewers(CellGrid d, int done, boolean base, IntPredicate show) { // eel: sticks on a wooden board
        if (base) {
            box(d, "#6c4420", 3, 36, 70, 14, 3);
            box(d, "#b47c40", 5, 37, 66, 10, 2);
        }
        for (int row = 0; row < 2; row++) {
            int y = 24 + row * 14;
            if (show.test(0)) {
                layer(d, p -> p.line(4, y + 5, 70, y - 3, 2, c("#e8c890")));
            }
            for (int k = 0; k < 3; k++) {
                int x = 20 + k * 17 + row * 4, top = y + 2 - k * 2;
                if (show.test(0)) {
                    nugget(d, done, 70 + row * 3 + k, x, top, 8, 7);
                    disc(d, "#b83a68", x + 1, top - 1, 4, 3.4);
                    disc(d, "#ffd0e0", x + 1, top - 1, 2.2, 1.8);
                }
                if (show.test(1)) {
                    stripes(d, "#5a2410", x - 6, x + 7, top - 3, 2);
                }
                if (show.test(2)) {
                    chives(d, new int[][] {{x - 4, top - 6}, {x + 3, top - 4}, {x, top + 3}});
                }
            }
        }
    }

    private static void cuttlefish(CellGrid d, int done, boolean base, IntPredicate show) { // cuttlefish: Thai fish cakes
        if (base) {
            plate(d);
        }
        if (show.test(0)) {
            disc(d, "#2e7a34", 38, 36, 36, 14);
            disc(d, "#4a9a42", 38, 35, 32, 11.5);
            layer(d, p -> {
                p.line(8, 35, 68, 35, 1, c("#a8e080"));
                for (int x = 14; x < 66; x += 8) {
                    p.line(x, 35, x + 6, 28, 1, c("#78c060"));
                }
            });
        }
        if (show.test(1)) {
            for (int[] a : new int[][] {{22, 28}, {40, 24}, {30, 37}, {49, 35}}) {
                int x = a[0], y = a[1];
                fry(d, done, x + y, 0.5, m -> m.oval(x, y, 10, 7, 1));
                layer(d, p -> {
                    p.box(x - 4, y - 2, 3, 2, c("#fff2d8"));
                    p.box(x + 3, y + 1, 2, 2, c("#fff2d8"));
                    p.box(x + 1, y - 4, 2, 1, c("#4caf3a"));
                    p.box(x - 2, y + 2, 2, 1, c("#e8481c"));
                });
            }
        }
        if (show.test(2)) {
            for (int[] a : new int[][] {{62, 28}, {65, 34}}) {
                disc(d, "#2f8a3a", a[0], a[1], 5.5, 4.5);
                disc(d, "#d8f4b8", a[0], a[1], 4, 3.2);
            }
        }
        if (show.test(3)) {
            sauce(d, 63, 43, "#e0461c");
        }
    }

    private static void flounder(CellGrid d, int done, boolean base, IntPredicate show) { // flounder: golden stack like pancakes
        if (base) {
            plate(d);
        }
        if (show.test(0)) {
            for (int i = 0; i < 3; i++) {
                int each = i;
                int y = 35 - i * 9;
                fry(d, done, 120 + i, 0.4,
                        m -> m.oval(36 + (each % 2) * 2, y, 22 - each * 2, 6.5, 1));
            }
        }
        if (show.test(1)) {
            layer(d, p -> {
                p.oval(37, 13, 14, 4.5, c("#fff2c8"));
                p.oval(26, 17, 3, 4, c("#fff2c8"));
                p.oval(46, 18, 2.5, 5, c("#fff2c8"));
            });
        }
        if (show.test(2)) {
            disc(d, "#ffe45c", 37, 10, 4, 3);
            chives(d, new int[][] {{31, 12}, {43, 13}, {35, 15}, {41, 9}});
            greens(d, 11, 39, 31);
        }
        if (show.test(3)) {
            lemon(d, 63, 39);
        }
    }

    private static void anglerfish(CellGrid d, int done, boolean base, IntPredicate show) { // anglerfish: basket on washi paper
        if (base) {
            disc(d, "#8a5a2a", 38, 38, 36, 12);
            disc(d, "#c8934a", 38, 36, 33, 10);
            layer(d, p -> {
                for (int x = 8; x < 70; x += 5) {
                    p.line(x, 29, x + 3, 44, 1, c("#a8743a"));
                }
            });
        }
        if (show.test(0)) {
            flat(d, "#ffffff", 14, 30, 54, 22, 66, 38, 24, 46);
        }
        if (show.test(1)) {
            nugget(d, done, 131, 28, 28, 13, 11);
            nugget(d, done, 132, 48, 24, 12, 13);
            nugget(d, done, 133, 40, 35, 12, 8);
        }
        if (show.test(2)) {
            for (int[] a : new int[][] {{58, 35}, {64, 29}, {15, 37}}) {
                disc(d, "#7a4a28", a[0], a[1], 6.5, 4.5);
                layer(d, p -> {
                    p.line(a[0] - 2, a[1] - 2, a[0] + 2, a[1] + 2, 1, c("#f0d8a8"));
                    p.line(a[0] + 2, a[1] - 2, a[0] - 2, a[1] + 2, 1, c("#f0d8a8"));
                });
            }
        }
        if (show.test(3)) {
            sauce(d, 66, 44, "#7a4214");
        }
    }

    private static void spiderCrab(CellGrid d, int done, boolean base, IntPredicate show) {
        if (base) {
            plate(d);
        }
        if (show.test(0)) {
            greens(d, 60, 37, 6);
            greens(d, 54, 41, 9);
        }
        if (show.test(1)) {
            for (int i = 0; i < 3; i++) {
                int x = 14 + i * 5;
                int y = 14 + i * 9;
                layer(d, p -> {
                    p.line(x + 25, y + 4, x + 44, y + 1, 5, c("#fff4ee"));
                    for (int k = 27; k < 44; k += 4) {
                        p.line(x + k, y + 1, x + k - 1, y + 5, 2, c("#e0482c"));
                    }
                });
                fry(d, done, 47 + i, 0.35, m -> {
                    for (int k = 0; k <= 24; k++) {
                        double r = 4.4 * (0.9 + 0.2 * Math.sin(k * 0.9));
                        m.oval(x + 4 + k, y + 5 - k / 24.0, r, r, 1);
                    }
                });
            }
        }
        if (show.test(2)) {
            lemon(d, 11, 40);
        }
    }

    private static void burger(CellGrid d, int done, boolean base, IntPredicate show) {
        if (base) {
            plate(d);
        }
        if (show.test(0)) {
            for (int i = 0; i < 5; i++) {
                double x = 59 + i * 3;
                int lean = i - 1;
                int top = 30 + i % 2 * 4;
                fry(d, done, 90 + i, 0.1, m -> m.line(x, 45, x + lean, top, 3, 1));
            }
        }
        if (show.test(1)) {
            flat(d, "#e89a3a", 14, 36, 56, 36, 54, 43, 16, 43);
        }
        if (show.test(2)) {
            layer(d, p -> {
                for (int x = 13; x < 58; x += 6) {
                    p.oval(x + 1, 35, 4, 2.8, c("#6cc04a"));
                }
            });
        }
        if (show.test(3)) {
            fry(d, done, 81, 0.5, m -> m.round(12, 26, 47, 9, 4, 1));
        }
        if (show.test(4)) {
            flat(d, "#ffd43a", 18, 26, 52, 26, 46, 31, 42, 27, 28, 27, 24, 31);
        }
        if (show.test(5)) {
            layer(d, p -> p.round(16, 22, 39, 4, 2, c("#e8483a")));
        }
        if (show.test(6)) {
            layer(d, p -> {
                p.oval(35.5, 18, 22, 11, c("#e89a3a"));
                for (int x = 12; x < 60; x++) {
                    for (int y = 23; y < 30; y++) {
                        p.put(x, y, 0);
                    }
                }
                p.oval(30, 11, 11, 3, c("#ffc468"));
                for (int[] a : new int[][] {{24, 13}, {34, 10}, {44, 12}, {30, 17}, {40, 18}, {49, 17}}) {
                    p.box(a[0], a[1], 2, 1, c("#fff6dc"));
                }
            });
        }
    }

    private static void tacos(CellGrid d, int done, boolean base, IntPredicate show) {
        if (base) {
            plate(d);
        }
        for (int i = 0; i < 2; i++) {
            int x = 22 + i * 30;
            if (show.test(0)) {
                disc(d, "#d8a040", x, 27, 15, 15);
            }
            if (show.test(1)) {
                for (int k = 0; k < 3; k++) {
                    nugget(d, done, 100 + i * 3 + k, x - 8 + k * 8, 20 - (k == 1 ? 3 : 0), 5.5, 5);
                }
            }
            if (show.test(2)) {
                greens(d, x - 6, 27, 11 + i);
                greens(d, x + 7, 27, 13 + i);
            }
            if (show.test(3)) {
                layer(d, p -> {
                    for (int k = -8; k <= 8; k += 5) {
                        p.box(x + k, 25 + (k & 3), 3, 3, c("#e8382a"));
                    }
                });
            }
            if (show.test(4)) {
                for (int k = -6; k <= 6; k += 6) {
                    disc(d, "#b8486c", x + k, 22, 3, 2);
                    disc(d, "#f8d0dc", x + k, 22, 1.5, 0.8);
                }
            }
            if (show.test(5)) {
                layer(d, p -> {
                    p.oval(x, 29, 16, 14, c("#f4c458"));
                    for (int px = x - 18; px < x + 19; px++) {
                        for (int py = 12; py < 29; py++) {
                            p.put(px, py, 0);
                        }
                    }
                    for (int k = 0; k < 8; k++) {
                        p.box(x - 10 + (k * 7) % 21, 32 + (k * 3) % 8, 2, 1, c("#d89a30"));
                    }
                });
                stripes(d, "#fff6dc", x - 10, x + 11, 18, 3);
            }
        }
    }

    private static void bento(CellGrid d, int done, boolean base, IntPredicate show) {
        if (base) {
            box(d, "#2a1a30", 2, 14, 72, 36, 4);
            box(d, "#c83a3a", 4, 16, 68, 28, 3);
            box(d, "#5a1c20", 7, 19, 36, 22, 2);
            box(d, "#5a1c20", 46, 19, 23, 10, 2);
            box(d, "#5a1c20", 46, 31, 23, 10, 2);
            layer(d, p -> {
                p.line(8, 48, 66, 45, 2, c("#e8c890"));
                p.line(10, 51, 68, 48, 2, c("#e8c890"));
            });
        }
        if (show.test(0)) {
            disc(d, "#ffffff", 57.5, 24, 10, 4.5);
            disc(d, "#e8384a", 57.5, 23, 2.6, 2);
        }
        if (show.test(1)) {
            for (int i = 0; i < 3; i++) {
                int x = 14 + i * 11;
                int top = 17 + i * 2;
                fry(d, done, 110 + i, 0.45, m -> m.line(x - 2, 38, x + 5, top, 8, 1));
            }
        }
        if (show.test(2)) {
            for (int i = 0; i < 3; i++) {
                disc(d, "#3f8a34", 11 + i * 2, 39 - i * 4, 4.5, 3.8);
                disc(d, "#d8f4b8", 11 + i * 2, 39 - i * 4, 3, 2.4);
            }
        }
        if (show.test(3)) {
            for (int i = 0; i < 3; i++) {
                disc(d, i == 1 ? "#ffd43a" : "#f08a2a", 51 + i * 6.5, 36, 3, 3);
            }
        }
    }

    private static void tendon(CellGrid d, int done, boolean base, IntPredicate show) {
        if (base) {
            disc(d, "#2a4a8a", 38, 36, 32, 15);
            disc(d, "#ffffff", 38, 29, 31, 8);
            disc(d, "#3a5aa0", 38, 28, 28, 6);
            layer(d, p -> {
                p.round(12, 38, 52, 3, 1, c("#e8f0ff"));
                for (int x = 16; x < 62; x += 9) {
                    p.oval(x, 45, 2.5, 2.5, c("#e8f0ff"));
                }
            });
        }
        if (show.test(0)) {
            disc(d, "#f6f0e0", 38, 28, 28, 6);
        }
        if (show.test(1)) {
            for (int[] a : new int[][] {{24, 22, -1}, {40, 18, 0}, {55, 22, 1}}) {
                int x = a[0];
                int y = a[1];
                int s = a[2];
                fry(d, done, x, 0.45, m -> m.poly(1, x - 8 + s * 3, y - 8, x + 6 + s * 3, y - 10,
                        x + 9 - s * 2, y + 7, x - 7 - s * 2, y + 8));
                stripes(d, "#6a2c0c", x - 6, x + 7, y, 3);
            }
        }
        if (show.test(2)) {
            disc(d, "#ffd23a", 40, 29, 6, 4);
        }
        if (show.test(3)) {
            chives(d, new int[][] {{30, 28}, {48, 27}, {35, 12}, {52, 17}, {22, 18}});
        }
    }

    private static void katsu(CellGrid d, int done, boolean base, IntPredicate show) {
        if (base) {
            plate(d);
        }
        if (show.test(0)) {
            greens(d, 17, 27, 1);
            greens(d, 24, 22, 2);
        }
        if (show.test(1)) {
            for (int i = 0; i < 5; i++) {
                int x = 23 + i * 9;
                fry(d, done, 21 + i, 0.4, m -> m.poly(1, x, 40, x + 4, 22, x + 12, 20, x + 14, 24, x + 9, 41));
                flat(d, "#f09a92", x + 3, 38, x + 6, 25, x + 11, 24, x + 8, 38);
                flat(d, "#b8304a", x + 5, 35, x + 7, 28, x + 9, 28, x + 7, 35);
            }
        }
        if (show.test(2)) {
            stripes(d, "#5a2410", 28, 66, 24, 2.5);
            sauce(d, 12, 41, "#4a200c");
        }
        if (show.test(3)) {
            lemon(d, 66, 40);
        }
    }

    private static void fishAndChips(CellGrid d, int done, boolean base, IntPredicate show) {
        if (base) {
            flat(d, "#c0443a", 4, 30, 72, 30, 62, 50, 14, 50);
            flat(d, "#fff6e4", 6, 24, 18, 31, 26, 25, 38, 32, 52, 24, 62, 31, 70, 24, 68, 38, 8, 38);
            layer(d, p -> {
                for (int x = 12; x < 64; x += 8) {
                    for (int y = 31; y < 38; y += 4) {
                        p.box(x + (y % 8 == 3 ? 4 : 0), y, 4, 3, c("#e86a5a"));
                    }
                }
            });
        }
        if (show.test(0)) {
            for (int i = 0; i < 9; i++) {
                double x = 40 + i * 3.5;
                double lean = (i - 4) * 1.6;
                flat(d, i % 2 == 0 ? "#ffd04a" : "#f0b432", x, 36, x + lean, 9 + i % 3 * 4,
                        x + lean + 4, 10 + i % 3 * 4, x + 4, 36);
            }
        }
        if (show.test(1)) {
            fry(d, done, 11, 0.45, m -> m.poly(1, 6, 36, 12, 20, 24, 14, 36, 17, 45, 27, 42, 36, 22, 39));
        }
        if (show.test(2)) {
            sauce(d, 31, 40, "#fff4d8");
        }
        if (show.test(3)) {
            lemon(d, 55, 38);
        }
        if (base) {
            box(d, "#c0443a", 12, 43, 52, 8, 2);
        }
    }

    /** The egg round the oysters, browned when it has been in the pan too long. */
    private static int egg(String hex, int done) {
        return done < 2 ? c(hex) : CellGrid.mix(c(hex), CellGrid.argb("#2a1608"), done == 2 ? 0.4 : 0.7);
    }

    private static void omelette(CellGrid d, int done, boolean base, IntPredicate show) {
        if (base) {
            box(d, "#8a5a34", 3, 40, 70, 10, 3);
            disc(d, "#2c2c34", 38, 35, 36, 14);
            disc(d, "#4a4a56", 38, 34, 32, 11.5);
        }
        if (show.test(0)) {
                layer(d, p -> {
                    p.oval(36, 32, 27, 10, egg("#f6c83a", done));
                    for (int i = 0; i < 14; i++) p.oval(36 + Math.cos(i * 0.45) * 25, 32 + Math.sin(i * 0.45) * 9, 4, 2.6, egg("#f6c83a", done));
                    for (int i = 0; i < 90; i++) {
                        int if5 = i;
                        double a = noise(if5, 3) * 6.28, r = Math.sqrt(noise(3, if5));
                        p.oval(36 + Math.cos(a) * r * 25, 32 + Math.sin(a) * r * 9, 2, 1.4,
                                egg(if5 % 4 == 0 ? "#c87a14" : if5 % 4 == 1 ? "#ffe88a" : if5 % 4 == 2 ? "#fff6dc" : "#e8a420", done));
                    }
                });
        }
        if (show.test(1)) {
            for (int[] a : new int[][] {{22, 31}, {36, 27}, {50, 31}, {31, 36}, {45, 37}}) {
                disc(d, "#8a8c84", a[0], a[1], 5.5, 3.6);
                layer(d, p -> {
                    p.oval(a[0] - 0.5, a[1] - 1, 3.8, 2.2, c("#d8d8c8"));
                    p.box(a[0] - 3, a[1] - 2, 2, 1, c("#ffffff"));
                });
            }
        }
        if (show.test(2)) {
            chives(d, new int[][] {{16, 33}, {27, 25}, {43, 26}, {56, 34}, {39, 33}, {26, 38}, {52, 27}, {19, 28}});
            for (int[] a : new int[][] {{29, 29}, {43, 33}, {20, 35}, {52, 37}, {37, 40}}) {
                disc(d, "#e0281c", a[0], a[1], 2.2, 1.6);
                layer(d, p -> p.put(a[0], a[1], c("#ffc8a0")));
            }
        }
        if (show.test(3)) {
            layer(d, p -> {
                p.line(41, 31, 46, 28, 1, c("#e83a2a"));
                p.line(25, 35, 28, 38, 1, c("#e83a2a"));
            });
            sauce(d, 64, 43, "#d8381c");
        }
    }

    private static int c(String hex) {
        return CellGrid.argb(hex);
    }

    private static double noise(int a, int b) {
        double v = Math.sin(a * 12.9898 + b * 78.233) * 43758.5453;
        return v - Math.floor(v);
    }

    private static void layer(CellGrid dish, Consumer<CellGrid> shape) {
        CellGrid part = new CellGrid(WIDE, HIGH);
        shape.accept(part);
        part.outline(INK);
        for (int y = 0; y < HIGH; y++)
            for (int x = 0; x < WIDE; x++)
                if (part.get(x, y) != 0) dish.put(x, y, part.get(x, y));
    }

    private static void flat(CellGrid d, String color, double... p) { layer(d, g -> g.poly(c(color), p)); }
    private static void disc(CellGrid d, String color, double x, double y, double rx, double ry) { layer(d, g -> g.oval(x, y, rx, ry, c(color))); }
    private static void box(CellGrid d, String color, int x, int y, int w, int h, int r) { layer(d, g -> g.round(x, y, w, h, r, c(color))); }

    /**
     * Fried crust over any shape: light on top, deeper below, crumbs round the edge. Golden has its
     * own warm tones; raw, deep and burnt use the same ones as the pieces in the oil.
     */
    private static void fry(CellGrid dish, int done, int salt, double crumbs, Consumer<CellGrid> shape) {
        CellGrid mask = new CellGrid(WIDE, HIGH);
        shape.accept(mask);
        layer(dish, part -> {
            for (int y = 0; y < HIGH; y++) {
                for (int x = 0; x < WIDE; x++) {
                    boolean near = mask.get(x - 1, y) != 0 || mask.get(x + 1, y) != 0
                            || mask.get(x, y - 1) != 0 || mask.get(x, y + 1) != 0;
                    if (mask.get(x, y) == 0 && !(near && noise(x + salt, y * 7) < crumbs)) {
                        continue;
                    }
                    double n = noise(x + salt * 3, y * 31);
                    boolean under = mask.get(x, y + 2) == 0;
                    boolean lit = mask.get(x, y - 2) == 0;
                    String tone = done != 1 ? TempuraArt.CRUST[done][under || n < 0.14 ? 0
                                    : lit || n > 0.84 ? 2 : 1]
                            : under ? (n < 0.5 ? "#b86a14" : "#d0861e")
                            : lit ? (n < 0.5 ? "#ffe690" : "#ffd45e")
                            : n > 0.84 ? "#ffe690" : n > 0.6 ? "#f8c444" : n < 0.14 ? "#d8901e" : "#eeaa30";
                    part.put(x, y, c(tone));
                }
            }
        });
    }

    private static void nugget(CellGrid d, int done, int salt, double x, double y, double rx, double ry) {
        fry(d, done, salt, 0.35, m -> {
            m.oval(x, y, rx, ry, 1);
            for (int i = 0; i < 7; i++) {
                final int if1 = i;
                double a = if1 * 0.9 + salt;
                m.oval(x + Math.cos(a) * rx * 0.75, y + Math.sin(a) * ry * 0.75, rx * 0.32, ry * 0.32, 1);
            }
        });
    }

    private static void plate(CellGrid d) {
        disc(d, "#b8c4cc", 38, 41, 36, 10);
        disc(d, "#ffffff", 38, 39, 34, 9);
        disc(d, "#eef2f4", 38, 40, 27, 6.5);
    }

    private static void lemon(CellGrid d, int x, int y) {
        layer(d, p -> {
            for (int j = 0; j < 7; j++)
                for (int i = -8; i <= 8; i++)
                    if (Math.hypot(i, j * 1.15) < 8) p.put(x + i, y + j,
                            c(j == 0 || Math.hypot(i, j * 1.15) > 6.4 ? "#eab30f" : (i + 8) % 4 == 3 ? "#fffbe0" : "#ffe65a"));
        });
    }

    private static void sauce(CellGrid d, int x, int y, String liquid) {
        disc(d, "#e8e0d4", x, y + 1, 8, 5);
        disc(d, liquid, x, y - 0.5, 6, 2.6);
        layer(d, p -> p.box(x - 3, y - 1, 3, 1, c("#ffffff")));
    }

    private static void greens(CellGrid d, int x, int y, int salt) {
        for (int i = 0; i < 9; i++) {
            final int if2 = i;
            double a = noise(if2, salt) * 12 - 6, b = noise(salt, if2) * 5 - 2.5;
            disc(d, if2 % 3 == 0 ? "#a8dc6a" : if2 % 3 == 1 ? "#7cc04a" : "#cdeea0", x + a, y + b, 3.2, 2.6);
        }
    }

    private static void stripes(CellGrid d, String color, double x0, double x1, double y, double amp) {
        layer(d, p -> {
            for (double x = x0; x < x1; x += 0.5)
                p.box((int) x, (int) Math.round(y + (Math.abs((x / 5) % 2 - 1) - 0.5) * amp * 2), 1, 1, c(color));
        });
    }

    private static void chives(CellGrid d, int[][] at) {
        layer(d, p -> {
            for (int[] a : at) p.box(a[0], a[1], 2, 1, c("#4caf3a"));
        });
    }
}
