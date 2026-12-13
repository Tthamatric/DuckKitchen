package duckkitchen.ui.art;

import duckkitchen.logic.cooking.TempuraJob;
import duckkitchen.logic.creature.FishSpecies;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/** Everything on the tempura table, drawn in square pixels. */
public final class TempuraArt {

    private static final String LINE = "#2a1410";
    /** Seaweed tab icon. */
    public static final Image NORI_ICON = noriIcon();
    /** Dark, body and highlight of the crust at each doneness, raw first. */
    static final String[][] CRUST = {{"#b9a06a", "#f4e8c0", "#fffbe8"},
        {"#a8661a", "#f2b63c", "#ffe08a"}, {"#6e3a0c", "#c9741c", "#e89a3c"},
        {"#1c0e06", "#4a2a14", "#6e4426"}};

    private TempuraArt() {
    }

    /** Four shrimp with their heads on, the head line at square 17. */
    public static final Image SHRIMP_BOARD = four(true);
    /** Four crab legs, the joint to trim at square 14. */
    public static final Image CRAB_BOARD = four(false);

    private static Image four(boolean shrimp) {
        FishArt.B b = new FishArt.B("#000000", null, "#000000");
        for (int i = 0; i < 4; i++) {
            int y = 3 + i * 8;
            if (shrimp) {
                b.poly(FishArt.c("#e8703c"), 8, y + 1, 14, y - 1, 17, y, 17, y + 5, 11, y + 5);
                b.ell(13, y + 1.5, 1, 1, FishArt.c("#2a1a18"));
                b.line(9, y + 1, 3, y - 1, FishArt.c("#e8703c"), 1);
                b.poly(FishArt.c("#f8b8a0"), 18, y, 38, y - 1, 43, y + 2, 38, y + 5, 18, y + 5);
                for (int x = 22; x < 38; x += 5) {
                    b.line(x, y, x - 2, y + 4, FishArt.c("#ffe4d8"), 1);
                }
                b.poly(FishArt.c("#e8402c"), 42, y + 1, 51, y - 2, 48, y + 2, 51, y + 6);
            } else {
                b.poly(FishArt.c("#4a70c0"), 5, y, 14, y - 1, 14, y + 5, 5, y + 4);
                b.poly(FishArt.c("#f6eee8"), 15, y, 46, y + 1, 50, y + 3, 46, y + 5, 15, y + 5);
                b.line(17, y + 1, 45, y + 2, FishArt.c("#4a70c0"), 1);
            }
        }
        return b.render();
    }

    private static Image noriIcon() {
        FishArt.B b = new FishArt.B("#000000", "#000000", "#000000");
        b.poly(FishArt.c("#cfeaf8"), 20, 10, 36, 10, 36, 30, 20, 30);
        b.poly(FishArt.c("#3f8a3a"), 22, 17, 34, 17, 34, 28, 22, 28);
        b.ell(25, 21, 2, 1, FishArt.c("#6cbc58"));
        b.ell(31, 25, 2, 1, FishArt.c("#6cbc58"));
        b.ell(29, 20, 1, 1, FishArt.c("#245c28"));
        b.poly(FishArt.c("#c8463a"), 18, 4, 38, 4, 38, 10, 18, 10);
        b.line(19, 5, 36, 5, FishArt.c("#ff8a70"), 1);
        return b.render();
    }

    private static void rect(GraphicsContext g, String color, double x, double y, double w,
            double h) {
        g.setFill(Color.web(color));
        g.fillRect(x, y, w, h);
    }

    private static double q(double value) {
        return Math.round(value / 4) * 4;
    }

    /** Draws a filled oval in a web colour. */
    public static void oval(GraphicsContext g, String color, double x, double y, double rx, double ry) {
        for (double row = -ry; row < ry; row += 4) {
            double half = q(rx * Math.sqrt(Math.max(0, 1 - Math.pow((row + 2) / ry, 2))));
            if (half > 0) {
                rect(g, color, x - half, y + row, 2 * half, 4);
            }
        }
    }

    private static double fixed(int i, int salt) {
        double v = Math.sin(i * 12.9898 + salt * 78.233) * 43758.5453;
        return v - Math.floor(v);
    }

    /**
     * One battered piece, with no head: either a flaky one with its tail, claw or ring shape bare
     * to tell what it is, or bites of it on a bamboo skewer. The rim shows the side that is in the
     * oil, the middle the side that is up.
     *
     * @param top doneness of the side facing up, 0 raw to 3 burnt
     * @param rim doneness of the side underneath
     */
    public static void piece(GraphicsContext g, FishSpecies species, double x, double y, double length,
            double turn, int top, int rim) {
        // The underside shows below the top, so both sides can be read.
        ServedArt.piece(g, species, x, y + 5, length, turn, rim);
        ServedArt.piece(g, species, x, y, length, turn, top);
    }

    private static final Map<String, Image> PIECES = new HashMap<>();
    /** Cells of one piece's picture. */
    private static final int WIDE = 44;
    private static final int HIGH = 26;

    private static int c(String hex) {
        return CellGrid.argb(hex);
    }

    private static Image paint(FishSpecies species, int top, int rim) {
        CellGrid g = new CellGrid(WIDE, HIGH);
        Fry fry = new Fry(g, top, rim);
        switch (species) {
            case SHRIMP -> {
                tail(g, 32, 12, "#e0402c", "#ff9a80");
                fry.batter(1, 0.4, m -> stick(m, 7, 15, 31, 12, 9));
            }
            case LOBSTER -> {
                tail(g, 31, 13, "#c42a1c", "#ff8a70");
                layer(g, p -> p.oval(38, 13, 2.5, 4, c("#e0402c")));
                fry.batter(2, 0.35, m -> stick(m, 8, 13, 30, 13, 13));
            }
            case SARDINE -> {
                // A whole small fish: head and tail out of the batter.
                tail(g, 33, 13, "#6a7a98", "#c8d4e4");
                head(g, 9, 13, "#c8d4e4");
                fry.batter(3, 0.35, m -> m.oval(23, 13, 12, 6.5, 1));
            }
            case MACKEREL -> {
                fry.batter(4, 0.35, m -> m.poly(1, 6, 17, 13, 8, 32, 10, 30, 16));
            }
            case SEA_BASS -> {
                tail(g, 33, 13, "#4a6a34", "#a8c878");
                head(g, 8, 13, "#8cac60");
                fry.batter(5, 0.4, m -> m.poly(1, 11, 7, 22, 4, 33, 11, 33, 15, 22, 22, 11, 19));
            }
            case ANCHOVY -> {
                for (int i = 0; i < 3; i++) {
                    int y = 6 + i * 7;
                    fry.batter(16 + i, 0.2, m -> stick(m, 4, y + 1, 39, y - 1, 4));
                }
            }
            case GROUPER -> {
                fry.batter(6, 0.45, m -> ball(m, 18, 13, 13, 8));
            }
            case COBIA -> {
                fry.batter(7, 0.3, m -> m.poly(1, 3, 15, 10, 9, 34, 11, 33, 16, 12, 18));
            }
            case FLOUNDER -> {
                fry.batter(8, 0.5, m -> m.oval(18, 13, 15, 10, 1));
            }
            case BARRACUDA -> {
                fry.batter(9, 0.3, m -> stick(m, 4, 14, 33, 12, 6.5));
            }
            case NEEDLEFISH -> {
                fry.batter(10, 0.25, m -> stick(m, 3, 15, 36, 11, 4.5));
            }
            case EEL -> {
                fry.batter(11, 0.35, m -> {
                    for (int x = 5; x <= 38; x++) {
                        m.oval(x, 13 + Math.sin(x / 5.0) * 3.5, 3.8, 3.8, 1);
                    }
                });
            }
            case BLUE_CRAB -> {
                claw(g, 24, 11, "#e86828", "#2a68b8");
                fry.batter(12, 0.45, m -> ball(m, 17, 15, 11, 8));
            }
            case SPIDER_CRAB -> {
                layer(g, p -> {
                    p.line(20, 11, 37, 7, 4, c("#e0482c"));
                    p.line(37, 7, 41, 12, 3, c("#e0482c"));
                    for (int x = 25; x < 37; x += 5) {
                        p.line(x, 11 - (x - 20) / 4, x, 13 - (x - 20) / 4, 1, c("#f8b890"));
                    }
                });
                fry.batter(13, 0.4, m -> stick(m, 8, 16, 23, 12, 11));
            }
            case SQUID -> {
                fry.batter(14, 0.25, m -> ring(m, 15, 13, 11, 9.5));
                fry.batter(15, 0.25, m -> ring(m, 29, 13, 11, 9.5));
            }
            default -> skewer(g, fry, species);
        }
        g.outline(c(LINE));
        return g.image();
    }

    /** Two bites on a bamboo skewer, each creature with its own cut and its own go-between. */
    private static void skewer(CellGrid g, Fry fry, FishSpecies species) {
        layer(g, p -> p.box(1, 12, 42, 2, c("#d8b070")));
        switch (species) {
            case SALMON -> cubes(g, fry, "#f0875a", "#ffd3b8", "#6ab84a");
            case TUNA -> cubes(g, fry, "#b02e40", "#e07078", "#f4f8e0");
            case SWORDFISH -> cubes(g, fry, "#f3c9a8", "#e0a080", "#d83828");
            case OCTOPUS -> {
                fry.batter(20, 0.4, m -> ball(m, 12, 13, 7, 7));
                fry.batter(21, 0.4, m -> ball(m, 27, 13, 7, 7));
            }
            case OYSTER -> {
                fry.batter(22, 0.45, m -> ball(m, 12, 13, 8, 6));
                fry.batter(23, 0.45, m -> ball(m, 31, 13, 8, 6));
                layer(g, p -> {
                    p.oval(21.5, 13, 3.5, 6, c("#6e6a60"));
                    p.oval(21.5, 13, 1.8, 4, c("#e4dcc0"));
                });
            }
            case CUTTLEFISH -> {
                for (int i = 0; i < 2; i++) {
                    int x = 6 + i * 18;
                    layer(g, p -> {
                        p.round(x + 6, 6, 10, 14, 3, c("#fffdf6"));
                        p.box(x + 13, 7, 3, 12, c("#a478c0"));
                        p.line(x + 8, 8, x + 13, 17, 1, c("#d4c0e4"));
                    });
                    fry.batter(24 + i, 0.3, m -> m.round(x, 6, 12, 15, 4, 1));
                }
            }
            default -> {
                fry.batter(26, 0.45, m -> ball(m, 11, 13, 7, 7));
                fry.batter(27, 0.45, m -> ball(m, 27, 13, 7, 7));
            }
        }
    }

    /** Cubes of a big fish with a bit of vegetable between, one bare end showing the flesh. */
    private static void cubes(CellGrid g, Fry fry, String flesh, String line, String vegetable) {
        fry.batter(30, 0.25, m -> m.round(5, 6, 13, 14, 3, 1));
        layer(g, p -> p.round(19, 8, 5, 10, 2, c(vegetable)));
        layer(g, p -> {
            p.round(30, 7, 11, 12, 2, c(flesh));
            p.line(34, 8, 32, 17, 1, c(line));
            p.line(39, 9, 37, 17, 1, c(line));
        });
        fry.batter(31, 0.25, m -> m.round(25, 6, 11, 14, 3, 1));
    }

    /** Draws a part by itself, inks round it and lays it on the piece. */
    private static void layer(CellGrid g, Consumer<CellGrid> shape) {
        CellGrid part = new CellGrid(WIDE, HIGH);
        shape.accept(part);
        part.outline(c(LINE));
        for (int y = 0; y < HIGH; y++) {
            for (int x = 0; x < WIDE; x++) {
                if (part.get(x, y) != 0) {
                    g.put(x, y, part.get(x, y));
                }
            }
        }
    }

    /** Where batter goes and how far each side of it has cooked. */
    private record Fry(CellGrid grid, int top, int rim) {

        /** Whatever the shape paints turns into batter, with loose flakes round its edge. */
        void batter(int salt, double flakes, Consumer<CellGrid> shape) {
            CellGrid mask = new CellGrid(WIDE, HIGH);
            shape.accept(mask);
            int under = rim == top ? CellGrid.mix(c(CRUST[rim][1]), c(CRUST[rim][0]), 0.5)
                    : c(CRUST[rim][1]);
            int speck = CellGrid.mix(c(CRUST[top][1]), c(CRUST[top][0]), 0.5);
            layer(grid, part -> {
                for (int y = 0; y < HIGH; y++) {
                    for (int x = 0; x < WIDE; x++) {
                        boolean near = mask.get(x - 1, y) != 0 || mask.get(x + 1, y) != 0
                                || mask.get(x, y - 1) != 0 || mask.get(x, y + 1) != 0;
                        if (mask.get(x, y) == 0 && !(near && fixed(x + y * 7, salt) < flakes)) {
                            continue;
                        }
                        double n = fixed(x / 2 + y / 2 * 31, salt + 3);
                        part.put(x, y, mask.get(x, y + 2) == 0 ? under
                                : mask.get(x, y - 2) == 0 || n > 0.78 ? c(CRUST[top][2])
                                : n < 0.2 ? speck : c(CRUST[top][1]));
                    }
                }
            });
        }
    }

    private static void head(CellGrid g, int x, int y, String skin) {
        layer(g, p -> {
            p.oval(x + 1, y, 7, 6, c(skin));
            p.box(x - 3, y - 2, 2, 2, c(LINE));
        });
    }

    /** Potato chips, or strips of fish before they are battered: a few sticks side by side. */
    public static void sticks(GraphicsContext g, double x, double y, double length, double turn,
            String color) {
        Image image = PIECES.computeIfAbsent("sticks" + color, key -> {
            CellGrid grid = new CellGrid(WIDE, HIGH);
            for (int i = 0; i < 4; i++) {
                int row = i;
                layer(grid, p -> p.line(6 + row % 2 * 3, 4 + row * 6, 34 + row % 2 * 4,
                        5 + row * 5.6, 3, c(color)));
            }
            return grid.image();
        });
        double size = length * 1.1 / WIDE;
        g.save();
        g.translate(x, y);
        g.rotate(turn);
        CellGrid.stamp(g, image, -WIDE / 2.0 * size, -HIGH / 2.0 * size, size);
        g.restore();
    }

    private static void stick(CellGrid g, double x0, double y0, double x1, double y1, double thick) {
        for (int i = 0; i <= 40; i++) {
            double t = i / 40.0;
            double r = thick / 2 * (0.9 + 0.2 * Math.sin(i * 1.3));
            g.oval(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, r, r, 1);
        }
    }

    private static void ball(CellGrid g, double x, double y, double rx, double ry) {
        g.oval(x, y, rx, ry, 1);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            g.oval(x + Math.cos(a) * rx * 0.8, y + Math.sin(a) * ry * 0.8, 2.4, 2.2, 1);
        }
    }

    private static void ring(CellGrid g, double x, double y, double rx, double ry) {
        g.oval(x, y, rx, ry, 1);
        g.oval(x, y, rx * 0.42, ry * 0.4, 0);
    }

    /** A tail fin spreading to the right from x, y. */
    private static void tail(CellGrid g, int x, int y, String dark, String light) {
        layer(g, p -> {
            p.poly(c(dark), x - 2, y, x + 9, y - 7, x + 6, y, x + 9, y + 7);
            p.line(x + 2, y, x + 7, y - 5, 1, c(light));
            p.line(x + 2, y, x + 7, y + 5, 1, c(light));
        });
    }

    private static void claw(CellGrid g, int x, int y, String shell, String tip) {
        layer(g, p -> {
            p.oval(x + 7, y, 6.5, 5, c(shell));
            p.poly(c(shell), x + 10, y - 4, x + 19, y - 6, x + 13, y);
            p.poly(c(shell), x + 11, y + 1, x + 18, y + 4, x + 9, y + 5);
            p.poly(c(tip), x + 15, y - 5, x + 19, y - 6, x + 16, y - 2);
            p.poly(c(tip), x + 15, y + 3, x + 18, y + 4, x + 14, y + 4);
            p.oval(x + 6, y - 2, 3, 1.5, c("#ffa868"));
        });
    }

    /** White flour clinging to a slice, thicker the longer it was rubbed. */
    public static void dusting(GraphicsContext g, double x, double y, double w, double h, double coat,
            int salt) {
        for (int i = 0; i < coat * 60; i++) {
            rect(g, i % 4 == 0 ? "#e8e0cc" : "#fffdf4", q(x + (fixed(i, salt) - 0.5) * w),
                    q(y + (fixed(i, salt + 1) - 0.5) * h), 8, 8);
        }
    }

    /** Draws a tray. */
    public static void tray(GraphicsContext g, double x, double y, double w, double h) {
        Solid.keep(g, "tray", UtensilArt::flourTray, x + w / 2, y + h / 2, w / 134);
    }

    /** The clay bowl of batter, seen a little from above. */
    public static void bowl(GraphicsContext g, double x, double y, double s, boolean batter) {
        String inside = batter ? "#f4dc90" : "#d8dce8";
        Solid.keep(g, "bowl" + batter, () -> UtensilArt.bowl("#e8ecf4", inside, 0.05), x, y + 6 * 2.5 * s,
                2.5 * s);
    }

    /**
     * A round glass pitcher of iced water.
     *
     * @param x middle
     * @param y middle
     * @param tilt degrees, positive pours to the right
     * @param level share of the water still inside; it stays flat however the pitcher leans
     */
    public static void pitcher(GraphicsContext g, double x, double y, double tilt, double level) {
        double full = Math.round(level * 20) / 20.0;
        g.save();
        g.translate(x, y);
        g.rotate(tilt);
        // Mirrored, so that the spout is on the side it pours from.
        g.scale(-1, 1);
        Solid.keep(g, "pitcher" + full, () -> UtensilArt.pitcher(full), 0, 0, 3);
        g.restore();
    }

    /** The big bowl being mixed: a heap of dry flour that turns to batter as water goes in. */
    public static void mixingBowl(GraphicsContext g, double x, double y, double s, double water) {
        bowl(g, x, y, s, false);
        oval(g, "#e8e0c8", x, y + 6, 72 * s, 23 * s);
        if (water > 0) {
            double grow = 0.35 + 0.65 * water;
            oval(g, "#f2e2a8", x, y + 8, 72 * s * grow, 22 * s * grow);
            oval(g, "#fbf0c4", x - 12 * s * grow, y + 5, 46 * s * grow, 10 * s * grow);
        }
        if (water < 0.8) {
            double heap = 1 - water;
            oval(g, "#f6f0e0", x, y - 2, 60 * s * heap, 20 * s * heap);
            oval(g, "#ffffff", x - 8, y - 12 * heap, 30 * s * heap, 10 * s * heap);
        }
    }

    /** A little cross of light that twinkles. */
    public static void sparkle(GraphicsContext g, double x, double y, double time, int salt) {
        double size = q(4 + 8 * Math.abs(Math.sin(time * 5 + salt * 2)));
        rect(g, "#ffd45a", x - size, y, 2 * size + 4, 4);
        rect(g, "#ffd45a", x, y - size, 4, 2 * size + 4);
        rect(g, "#ffffff", x, y, 4, 4);
    }

    /** The round board the floured pieces wait on. */
    public static void woodPlate(GraphicsContext g, double x, double y) {
        Solid.keep(g, "wood", UtensilArt::woodPlate, x, y, 1.5);
    }

    /** A woven bamboo tray with paper on it, where fried pieces drain. */
    public static void basket(GraphicsContext g, double x, double y, double rx, double ry) {
        g.save();
        g.translate(x, y);
        g.rotate(90);
        Solid.keep(g, "rack", UtensilArt::rack, 0, 0, ry / 44);
        g.restore();
    }

    /** A shaker of green seaweed flakes, upside down while it is shaken. */
    public static void noriShaker(GraphicsContext g, double x, double y, double tilt) {
        g.save();
        g.translate(x, y);
        g.rotate(tilt);
        Solid.keep(g, "nori", UtensilArt::noriShaker, 0, 0, 2);
        g.restore();
    }

    /** An iron pan of golden oil; the stove under it is drawn first. */
    public static void pan(GraphicsContext g) {
        Solid.keep(g, "pan", UtensilArt::pan, 522, 280, 3.5);
    }

    /** Bubbles popping around something frying. */
    public static void bubbles(GraphicsContext g, double x, double y, double time, int salt) {
        for (int i = 0; i < 14; i++) {
            double age = (time * 1.7 + fixed(i, salt)) % 1;
            double angle = fixed(i, salt + 1) * Math.PI * 2;
            double bx = q(x + Math.cos(angle) * (48 + age * 22));
            double by = q(y + Math.sin(angle) * (20 + age * 12));
            g.setFill(Color.color(1, 0.96, 0.75, 1 - age));
            g.fillRect(bx, by, 8, 4);
            g.fillRect(bx, by + 8, 8, 4);
            g.fillRect(bx - 4, by + 4, 4, 4);
            g.fillRect(bx + 8, by + 4, 4, 4);
        }
    }

    /**
     * How long the side in the oil has been there: pale, golden, deep, burnt.
     *
     * @param seconds time of the side underneath
     * @param up doneness of the side already turned up, or -1 before the first flip
     */
    public static void meter(GraphicsContext g, double x, double y, double seconds, int up, double time) {
        double full = TempuraJob.BURNT_AT + 2;
        double wide = 96;
        double left = x - wide / 2;
        rect(g, LINE, left - 4, y - 4, wide + 8, 18);
        double[] ends = {0, TempuraJob.GOLD_AT, TempuraJob.DEEP_AT, TempuraJob.BURNT_AT, full};
        for (int i = 0; i < 4; i++) {
            double from = left + wide * ends[i] / full;
            double to = left + wide * ends[i + 1] / full;
            rect(g, CRUST[i][1], from, y, to - from, 10);
            rect(g, CRUST[i][2], from, y, to - from, 4);
        }
        if (seconds >= TempuraJob.GOLD_AT && seconds < TempuraJob.DEEP_AT && time % 0.4 < 0.25) {
            g.setStroke(Color.web("#ffffff"));
            g.setLineWidth(3);
            g.strokeRect(left + wide * TempuraJob.GOLD_AT / full, y - 3,
                    wide * (TempuraJob.DEEP_AT - TempuraJob.GOLD_AT) / full, 16);
        }
        double at = left + wide * Math.min(1, seconds / full);
        rect(g, LINE, at - 4, y - 8, 8, 24);
        rect(g, "#ffffff", at - 2, y - 6, 4, 20);
        if (up >= 0) {
            rect(g, LINE, left - 24, y - 4, 18, 18);
            rect(g, CRUST[up][1], left - 20, y, 10, 10);
        }
    }

    /** The empty dipping cup beside the food. */
    public static void cup(GraphicsContext g) {
        Solid.keep(g, "cup", UtensilArt::cup, 690, 312, 2.5);
    }
}
