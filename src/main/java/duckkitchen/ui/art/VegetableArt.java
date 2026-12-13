package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Ingredient;

/** Vegetables and herbs, whole and chopped. */
final class VegetableArt {
    private VegetableArt() {
    }

    private static final String LEAF = "#3c8a30";
    private static final String VEIN = "#d8f4a8";

    /** One goji berry as it hangs on the twig. */
    static Solid berry() {
        Solid p = new Solid(112, 68);
        p.chain("#d42c14", 6, 0.35, 56, 27, 4, 56, 34, 7, 55, 41, 3.5);
        p.spot("#ffb494", 0.8, 54, 31, 1.6, 2.4);
        return p;
    }

    static Solid whole(Ingredient in) {
        Solid p = new Solid(112, 68);
        switch (in) {
            case LEMONGRASS -> {
                for (int i = -1; i <= 1; i++) {
                    p.chain("#8cac48", 3, 0.15, 44, 34 + i * 5, 3.5, 80, 34 + i * 12, 2.5, 108, 34 + i * 22, 1);
                    p.line("#e4f0b0", 0.6, 1, 46, 34 + i * 5, 80, 33 + i * 12, 106, 34 + i * 22);
                }
                p.chain("#d8e0a4", 7, 0.1, 10, 34, 8, 24, 34, 10, 58, 34, 6);
                for (int x = 22; x < 56; x += 11) {
                    p.line("#9c7ca4", 0.5, 1, x, 26, x + 5, 34, x, 42);
                }
                p.oval("#c8bc8c", 0.3, 7, 34, 4, 8);
            }
            case LIME_LEAF -> {
                p.tube("#5c7c24", 0.1, 3, 6, 36, 16, 33, 28, 34);
                p.oval("#1c5c24", 0.1, 46, 34, 22, 17);
                p.oval("#1c5c24", 0.1, 82, 34, 25, 20);
                p.poly("#1c5c24", 3, 0.1, 100, 22, 110, 34, 100, 46);
                p.line("#a4d46c", 0.8, 2, 26, 34, 66, 32, 108, 34);
                for (int x = 34; x < 100; x += 11) {
                    p.line("#7cb454", 0.6, 1, x, 33, x + 6, 28, x + 12, 18);
                    p.line("#7cb454", 0.6, 1, x, 35, x + 6, 40, x + 12, 50);
                }
                p.spot("#d4f4ac", 0.3, 78, 24, 10, 4);
            }
            case MUSHROOM -> mushroom(p, "#e8dcc4", "#b88c5c", false);
            case SHIITAKE -> mushroom(p, "#e0cca4", "#74421c", true);
            case CHILI -> {
                p.tube("#386c20", 0.1, 4, 6, 18, 16, 20, 28, 28);
                p.chain("#d01c14", 9, 0.06, 34, 30, 11, 58, 36, 12, 86, 40, 8, 108, 30, 1.5);
                p.chain("#44842c", 4, 0.15, 24, 28, 6, 34, 28, 10);
                p.line("#ffa08c", 0.85, 2, 42, 25, 66, 30, 90, 36);
            }
            case MORNING_GLORY -> {
                for (int i = 0; i < 3; i++) {
                    double y = 18 + i * 16;
                    p.tube("#6ca83c", 0.12, 5, 6, 30 + i * 4, 40, y + 4, 84, y);
                    leaf(p, 78, y, 106, y - 8 + i * 6, 8);
                    leaf(p, 54, y + 2, 70, y + (i == 1 ? 14 : -12), 5);
                    p.line("#e0f4b0", 0.6, 1, 8, 29 + i * 4, 40, y + 3, 80, y - 1);
                }
            }
            case CAULIFLOWER -> {
                for (double[] a : new double[][] {{46, 8, 78, 6}, {46, 60, 80, 62}, {40, 20, 62, 4}}) {
                    leaf(p, a[0], a[1] < 34 ? 28 : 40, a[2], a[3] + (a[1] < 34 ? 6 : -6), 9);
                }
                p.chain("#d8e0b0", 6, 0.1, 10, 34, 7, 34, 34, 9, 52, 34, 14);
                for (double[] a : new double[][] {{58, 24, 15}, {60, 44, 15}, {76, 18, 13}, {78, 50, 13}, {94, 26, 12}, {94, 43, 12}, {76, 34, 17}}) {
                    p.oval("#f2ecd4", 0.5, a[0], a[1], a[2], a[2] * 0.82);
                }
                p.speckle("#ffffff", "#c4b48c", 3, 0.5, 46, 6, 108, 62);
            }
            case SHALLOT -> {
                bulb(p, "#a4486c", 60, 25, 30, 17);
                bulb(p, "#8c385c", 56, 46, 28, 16);
            }
            case TOFU -> {
                p.poly("#f4ead0", 5, 0.05, 14, 18, 30, 8, 104, 8, 90, 18);
                p.poly("#ccbc90", 5, 0.05, 90, 18, 104, 8, 104, 48, 90, 60);
                p.round("#fbf4e0", 7, 0.07, 14, 18, 77, 43, 5);
                p.speckle("#ffffff", "#d4c498", 6, 0.6, 16, 20, 88, 58);
                p.line("#ffffff", 0.8, 2, 18, 22, 50, 20, 84, 22);
            }
            case WAKAME -> {
                p.chain("#4c6c2c", 3, 0.2, 6, 36, 5, 28, 34, 4);
                p.poly("#1c4c34", 5, 0.3, 24, 34, 36, 16, 48, 22, 60, 8, 72, 18, 90, 10, 92, 22, 108, 24,
                        98, 34, 108, 46, 90, 46, 88, 60, 70, 50, 56, 62, 46, 46, 34, 52);
                p.line("#8cb868", 0.75, 3, 26, 34, 62, 30, 104, 32);
                for (int x = 38; x < 92; x += 13) {
                    p.line("#3c7c50", 0.8, 1, x, 31, x + 8, 24, x + 10, 14);
                    p.line("#3c7c50", 0.8, 1, x, 35, x + 4, 44, x + 12, 54);
                }
            }
            case SCALLION -> allium(p, 3, 5, "#eceed8", "#3c8a30");
            case LEEK -> allium(p, 1, 17, "#eceed8", "#2c6c40");
            case DAIKON -> {
                for (double[] a : new double[][] {{4, 14}, {2, 34}, {6, 54}}) {
                    p.tube(LEAF, 0.1, 3, 28, 34, 20, (34 + a[1]) / 2, a[0] + 8, a[1]);
                    p.oval(LEAF, 0.3, a[0] + 9, a[1], 10, 6.5);
                    p.line(VEIN, 0.6, 1, a[0] + 2, a[1], a[0] + 9, a[1] - 1, a[0] + 17, a[1]);
                }
                p.poly("#eeeede", 12, 0.05, 24, 24, 34, 19, 60, 19, 88, 25, 104, 32, 110, 36, 102, 41,
                        84, 47, 58, 50, 34, 49, 24, 44);
                p.tint("#b8dc80", 0.55, m -> m.poly(1, 24, 24, 34, 19, 36, 49, 24, 44));
                for (int i = 0; i < 9; i++) {
                    double x = 40 + i * 7;
                    double y = 38 + i % 3 * 3;
                    p.line("#a8a48c", 0.6, 1, x, y, x + 3, y + 2, x + 6, y + 1);
                }
            }
            case CELERY -> {
                for (int i = 0; i < 4; i++) {
                    double y = 14 + i * 13;
                    p.tube("#a4cc68", 0.1, 8, 14, 28 + i * 4, 46, y + 2, 86, y);
                    p.line("#e8fcc0", 0.7, 1, 16, 27 + i * 4, 46, y, 84, y - 2);
                    p.line("#5c8c34", 0.6, 1, 18, 31 + i * 4, 46, y + 5, 84, y + 3);
                    for (double[] a : new double[][] {{94, -4}, {100, 4}, {88, 3}}) {
                        p.oval(LEAF, 0.4, a[0], y + a[1], 8, 5);
                    }
                }
                p.oval("#d8e4b4", 0.3, 12, 34, 7, 11);
            }
            case GINGER -> {
                p.body("#d0a860", 9, 0.22, m -> {
                    m.oval(52, 38, 30, 14, 1);
                    m.oval(30, 36, 14, 10, 1);
                    m.oval(66, 22, 9, 13, 1);
                    m.oval(86, 40, 18, 10, 1);
                    m.oval(40, 52, 8, 10, 1);
                    m.oval(98, 31, 7, 9, 1);
                    m.oval(18, 38, 10, 8, 1);
                });
                for (double[] a : new double[][] {{36, 30, 34, 38, 38, 46}, {56, 27, 52, 38, 57, 50},
                        {76, 33, 73, 40, 77, 47}, {60, 20, 66, 23, 73, 21}, {90, 32, 94, 38, 92, 48}}) {
                    p.line("#8a5c28", 0.6, 1, a[0], a[1], a[2], a[3], a[4], a[5]);
                }
                p.spot("#d88a7a", 0.55, 66, 11, 5, 4).spot("#d88a7a", 0.55, 99, 23, 5, 4)
                        .spot("#d88a7a", 0.55, 40, 60, 5, 4).spot("#fff2b8", 0.85, 10, 38, 3, 6);
            }
            case POTATO -> {
                p.chain("#c89850", 20, 0.18, 32, 36, 20, 56, 33, 26, 82, 36, 22);
                for (double[] a : new double[][] {{28, 28}, {52, 46}, {74, 22}, {90, 40}, {60, 14}, {38, 48}}) {
                    p.spot("#6c4418", 0.75, a[0], a[1], 3, 1.6);
                    p.spot("#f4d898", 0.7, a[0], a[1] + 2, 3, 1);
                }
                p.speckle("#e8c884", "#8c6428", 5, 0.55, 12, 8, 106, 62);
            }
            case CARROT -> {
                for (double[] a : new double[][] {{4, 12}, {2, 30}, {5, 52}}) {
                    p.tube(LEAF, 0.1, 2, 24, 34, 16, 34, a[0] + 4, a[1]);
                    for (int k = 0; k < 4; k++) {
                        p.oval(LEAF, 0.5, a[0] + 4 + k * 3, a[1] + (k % 2 == 0 ? -3 : 4), 4.5, 3);
                    }
                }
                p.chain("#ec7414", 12, 0.07, 30, 34, 14, 60, 35, 11, 108, 38, 2);
                for (int i = 0; i < 8; i++) {
                    double x = 34 + i * 9;
                    p.line("#a84408", 0.55, 1, x, 25 + i, x + 3, 28 + i, x + 1, 34 + i % 3 * 3);
                }
            }
            case ONION -> onion(p);
            case PARSLEY -> {
                for (int i = -2; i <= 2; i++) {
                    p.tube("#5c9c34", 0.1, 3, 6, 34 + i * 2, 34, 34 + i * 4, 70, 34 + i * 11);
                }
                for (double[] a : new double[][] {{62, 12}, {58, 56}, {74, 24}, {76, 46}, {90, 14}, {94, 54}, {94, 34}, {76, 34}}) {
                    for (int k = 0; k < 6; k++) {
                        p.oval("#2c7c28", 0.6, a[0] + Math.cos(k) * 7, a[1] + Math.sin(k) * 5, 5.5, 4.5);
                    }
                    p.oval("#44982c", 0.6, a[0], a[1], 6, 5);
                }
            }
            case NAPA -> napa(p);
            case LETTUCE -> {
                // a loose frilly rosette, no stalk showing
                for (double[] a : new double[][] {{36, 22}, {52, 12}, {74, 12}, {92, 22}, {96, 40},
                        {82, 56}, {60, 58}, {40, 48}, {32, 34}}) {
                    p.oval("#5cac34", 0.55, a[0], a[1], 14, 11);
                }
                for (double[] a : new double[][] {{50, 24}, {70, 20}, {82, 34}, {72, 48}, {52, 46},
                        {46, 34}}) {
                    p.oval("#84c444", 0.5, a[0], a[1], 13, 10);
                }
                p.oval("#c4e47c", 0.4, 63, 35, 17, 13);
                p.line("#eefcc8", 0.8, 1, 52, 38, 62, 30, 74, 32);
                p.line("#eefcc8", 0.6, 1, 56, 24, 62, 30, 60, 44);
            }
            case CABBAGE -> cabbage(p);
            case CROWN_DAISY -> {
                for (int i = -1; i <= 1; i++) {
                    p.tube("#7cac54", 0.1, 4, 6, 34 + i * 3, 36, 34 + i * 6, 66, 34 + i * 18);
                }
                for (double[] a : new double[][] {{56, 14}, {54, 52}, {72, 28}, {74, 48}, {90, 12}, {92, 56}, {94, 34}}) {
                    for (int k = 0; k < 5; k++) {
                        double t = -1.1 + k * 0.55;
                        p.chain("#347c34", 3, 0.2, a[0] - 8, a[1], 2.5, a[0] + Math.cos(t) * 13,
                                a[1] + Math.sin(t) * 11, 3.5);
                    }
                }
                p.oval("#f4c81c", 0.4, 100, 20, 7, 6).oval("#a87408", 0.4, 100, 20, 3, 2.6);
            }
            case GINSENG -> {
                String root = "#dcc490";
                p.chain(root, 7, 0.12, 20, 34, 7, 36, 34, 12, 60, 34, 9);
                p.chain(root, 4, 0.12, 56, 30, 6, 80, 18, 4, 106, 14, 1);
                p.chain(root, 4, 0.12, 56, 38, 6, 82, 48, 4, 108, 56, 1);
                p.chain(root, 3, 0.12, 60, 34, 4, 90, 34, 2.5, 106, 30, 1);
                p.chain(root, 2, 0.12, 40, 42, 3, 48, 56, 2, 64, 62, 1);
                p.chain("#a88850", 3, 0.2, 6, 30, 3, 12, 34, 5, 20, 34, 6);
                for (int x = 24; x < 60; x += 7) {
                    p.line("#8c6c34", 0.55, 1, x, 25, x + 3, 33, x, 43);
                }
            }
            case GOJI -> {
                // the twig alone: its berries are separate, so each one can be picked off
                p.tube("#7c5428", 0.12, 4, 6, 18, 56, 12, 106, 18);
                for (double[] a : new double[][] {{20, 40}, {37, 50}, {52, 38}, {67, 51}, {82, 39}, {97, 48}}) {
                    p.tube("#5c7c24", 0.1, 2, a[0] - 5, 15, a[0], 20, a[0], a[1] - 8);
                }
                for (double x : new double[] {14, 44, 74, 100}) {
                    leaf(p, x, 15, x + 11, 4, 5);
                }
            }
            case JUJUBE -> {
                p.tube("#6c4824", 0.1, 3, 6, 26, 16, 26, 26, 32);
                p.chain("#9c2c14", 22, 0.12, 46, 34, 22, 66, 35, 25, 84, 35, 20);
                for (int i = 0; i < 6; i++) {
                    double y = 18 + i * 7;
                    p.line("#4c0c04", 0.45, 1, 30 + i % 2 * 6, y, 56, y + 5, 96 - i % 3 * 6, y + 1);
                }
                p.spot("#ffb494", 0.55, 52, 22, 11, 4);
            }
            case TOMATO -> {
                p.body("#e0301c", 22, 0.05, m -> {
                    m.oval(60, 36, 33, 27, 1);
                    m.oval(44, 35, 20, 24, 1);
                    m.oval(77, 34, 19, 23, 1);
                });
                p.line("#8c0c0c", 0.35, 1, 28, 34, 52, 18, 92, 30);
                p.line("#8c0c0c", 0.3, 1, 28, 34, 56, 50, 90, 46);
                p.poly("#348426", 4, 0.15, 22, 34, 32, 29, 28, 14, 38, 27, 52, 24, 42, 34, 54, 42, 38, 41,
                        32, 54, 30, 40);
                p.tube("#348426", 0.1, 4, 30, 34, 16, 34, 8, 26);
                p.spot("#ffffff", 0.6, 66, 22, 8, 4);
            }
            case CUCUMBER -> {
                p.chain("#2c7424", 12, 0.12, 20, 36, 10, 44, 33, 14, 76, 34, 14, 102, 39, 10);
                for (int i = -2; i <= 2; i++) {
                    p.line("#a8dc6c", 0.4, 1, 18, 36 + i * 4, 60, 30 + i * 6, 106, 39 + i * 3);
                }
                p.speckle("#e4fca8", "#0c3c0c", 6, 0.75, 16, 22, 106, 46);
                p.oval("#d8d49c", 0.3, 9, 36, 4, 5);
                p.oval("#f4d030", 0.3, 112, 41, 3, 4);
            }
            case PINEAPPLE -> {
                // the crown: one fan of spiky leaves, ribs picked out in light green
                p.body("#3f9234", 6, 0.1, m -> m.poly(1, 34, 36, 24, 26, 14, 24, 20, 20, 8, 12, 22, 14, 20, 6, 30, 14,
                        34, 4, 38, 16, 48, 8, 46, 20, 36, 28));
                p.body("#3f9234", 6, 0.1, m -> m.poly(1, 34, 36, 22, 40, 10, 44, 20, 48, 8, 58, 24, 54, 22, 64, 32,
                        56, 36, 66, 42, 54, 50, 62, 46, 48, 36, 44));
                p.tint("#9ee06a", 0.8, m -> {
                    m.line(34, 34, 12, 14, 1, 1);
                    m.line(34, 34, 22, 10, 1, 1);
                    m.line(34, 38, 12, 58, 1, 1);
                    m.line(34, 38, 24, 62, 1, 1);
                    m.line(34, 36, 8, 36, 1, 1);
                });
                p.body("#3f9234", 6, 0.1, m -> m.poly(1, 36, 33, 6, 30, 4, 36, 6, 42, 36, 40));
                p.tint("#9ee06a", 0.8, m -> m.line(34, 36, 8, 36, 1, 1));
                p.body("#e8a020", 24, 0.1, m -> m.oval(72, 37, 38, 26, 1));
                p.tint("#b86c10", 0.85, m -> {
                    for (int c = -80; c <= 200; c += 15) {
                        m.line(c, 0, c + 70, 70, 1, 1);
                        m.line(c, 70, c + 70, 0, 1, 1);
                    }
                });
                for (int i = -4; i <= 14; i++) {
                    for (int j = -4; j <= 14; j++) {
                        double x = 4 + (i + j) * 7.5;
                        double y = 36 + (j - i) * 7.5;
                        p.spot("#4a2008", 0.9, x, y, 1.1, 1.0);
                    }
                }
                p.tint("#fff0a0", 0.6, m -> m.oval(66, 19, 20, 3.5, 1));
            }
            case LEMON -> {
                p.body("#f4cc18", 20, 0.16, m -> {
                    m.oval(56, 36, 36, 24, 1);
                    m.poly(1, 12, 33, 24, 28, 24, 44, 12, 38);
                    m.poly(1, 90, 29, 101, 35, 101, 39, 90, 43);
                });
                p.speckle("#fffbd0", "#a87400", 5, 0.4, 24, 16, 90, 58);
                p.spot("#5a7a1c", 0.85, 14, 35.5, 3, 4).spot("#ffffff", 0.55, 44, 24, 9, 4);
            }
        }
        return p;
    }

    private static void leaf(Solid p, double x0, double y0, double x1, double y1, double wide) {
        p.chain(LEAF, wide * 0.7, 0.2, x0, y0, 1.5, (x0 + x1) / 2, (y0 + y1) / 2, wide, x1, y1, 1.5);
        p.line(VEIN, 0.55, 1, x0, y0, (x0 + x1) / 2, (y0 + y1) / 2 - 1, x1, y1);
    }

    private static void mushroom(Solid p, String stem, String cap, boolean cross) {
        p.chain(stem, 7, 0.18, 14, 34, 7, 30, 34, 9, 52, 34, 12);
        p.spot("#7c5c3c", 0.6, 9, 34, 4, 7);
        p.oval("#ecd8b0", 0.1, 58, 34, 15, 29);
        for (int i = 0; i < 22; i++) {
            double a = Math.PI * (0.5 + i / 21.0);
            p.line("#8a6c48", 0.45, 1, 62, 34, 62 + Math.cos(a) * 7, 34 + Math.sin(a) * 14,
                    62 + Math.cos(a) * 15, 34 + Math.sin(a) * 28);
        }
        p.chain(cap, 20, 0.24, 66, 34, 22, 74, 34, 31, 88, 34, 20);
        if (cross) {
            for (int k = 0; k < 3; k++) {
                double a = k * Math.PI / 3 + 0.4;
                p.line("#f4deb0", 0.9, 3, 82 - Math.cos(a) * 13, 34 - Math.sin(a) * 17, 82, 34,
                        82 + Math.cos(a) * 13, 34 + Math.sin(a) * 17);
            }
        } else {
            p.spot("#ffffff", 0.35, 80, 20, 9, 6);
        }
    }

    /** An onion shape with its root tuft on the left and dry tip on the right. */
    private static void bulb(Solid p, String skin, double cx, double cy, double rx, double ry) {
        p.chain("#d8c89c", 4, 0.3, cx - rx - 3, cy, 4, cx - rx + 8, cy, 5);
        p.chain(skin, ry * 0.8, 0.1, cx - rx + 6, cy, ry * 0.5, cx - rx * 0.15, cy, ry, cx + rx * 0.45,
                cy, ry * 0.8, cx + rx + 4, cy, 2);
        for (int k = -2; k <= 2; k++) {
            p.line("#fff0d8", 0.4, 1, cx - rx + 5, cy + k, cx, cy + k * ry * 0.55, cx + rx + 2, cy);
        }
        p.spot("#ffffff", 0.35, cx - rx * 0.2, cy - ry * 0.55, rx * 0.3, ry * 0.16);
    }

    private static void allium(Solid p, int stalks, int thick, String pale, String green) {
        for (int i = 0; i < stalks; i++) {
            double y = stalks == 1 ? 34 : 16 + i * 18;
            double tip = stalks == 1 ? 34 : 8 + i * 26;
            p.tube(green, 0.1, thick + 1, 48, y, 78, y - 2, 108, tip - (stalks == 1 ? 14 : 0));
            p.tube(green, 0.1, thick - 1, 56, y, 86, y + 4, 106, tip + (stalks == 1 ? 18 : 12));
            p.tube(green, 0.1, thick, 62, y, 86, y - 6, 108, tip + (stalks == 1 ? 2 : 2));
            p.round(pale, thick * 0.6, 0.06, 14, (int) y - (thick + 2) / 2, 40, thick + 2, 2);
            p.oval(pale, 0.06, 17, y, thick, thick * 0.75);
            p.oval("#d8c89c", 0.3, 15 - thick * 0.7, y, 3, thick * 0.5 + 1);
            p.tint("#9cd060", 0.45, m -> m.box(40, y - thick, 16, thick * 2 + 1, 1));
            for (int k = -2; k <= 2; k++) {
                p.line("#c4c8a8", 0.35, 1, 20, y, 34, y + k * thick * 0.2, 50, y + k * thick * 0.25);
            }
        }
    }

    /** A tight round head, one loose leaf wrapping each side. */
    private static void cabbage(Solid p) {
        p.oval("#8cbc6c", 0.3, 64, 35, 37, 31);
        p.oval("#c4e0a0", 0.2, 64, 33, 31, 27);
        p.chain("#9ccc78", 8, 0.3, 36, 22, 7, 42, 48, 14, 64, 62, 5);
        p.chain("#a8d484", 8, 0.3, 94, 20, 7, 90, 46, 14, 68, 62, 5);
        p.line("#f4fce0", 0.8, 1, 38, 28, 46, 48, 62, 60);
        p.line("#f4fce0", 0.8, 1, 92, 26, 86, 46, 70, 60);
        p.line("#f4fce0", 0.8, 2, 62, 58, 62, 34, 52, 12);
        p.line("#f4fce0", 0.6, 1, 62, 36, 74, 26, 80, 14);
        p.line("#7cac5c", 0.6, 1, 50, 14, 66, 10, 80, 18);
        p.spot("#ffffff", 0.4, 50, 22, 9, 5);
    }

    /** A long head of pale ribs under crinkled leaf tips. */
    private static void napa(Solid p) {
        for (int i = 0; i < 6; i++) {
            p.oval("#a8cc58", 0.4, 88 + i % 2 * 5, 13 + i * 8.4, 12, 8);
        }
        p.chain("#eef0c8", 18, 0.15, 38, 34, 18, 62, 34, 25, 88, 34, 21);
        for (int k = -1; k <= 1; k++) {
            p.line("#ffffff", 0.85, 3, 26, 34 + k * 4, 52, 34 + k * 13, 88, 34 + k * 14);
            p.line("#c4cc94", 0.6, 1, 28, 38 + k * 6, 54, 40 + k * 12, 84, 40 + k * 13);
        }
        p.line("#d4e48c", 0.7, 2, 70, 16, 86, 20, 96, 30);
        p.line("#d4e48c", 0.7, 2, 70, 52, 86, 48, 96, 38);
    }

    /** A round onion lying down: a root pad at one end, the dry twisted neck at the other. */
    private static void onion(Solid p) {
        p.chain("#d8c89c", 6, 0.3, 30, 34, 6, 40, 34, 8);
        p.chain("#c8a868", 4, 0.2, 94, 34, 4, 106, 31, 2.5, 110, 24, 2);
        p.body("#d89434", 28, 0.1, m -> {
            m.oval(62, 34, 28, 30, 1);
            m.poly(1, 70, 6, 90, 24, 104, 32, 104, 37, 90, 45, 70, 62);
        });
        for (int k = -2; k <= 2; k++) {
            if (k != 0) {
                p.line("#a45c14", 0.6, 1, 37, 34 + k * 3, 62, 34 + k * 17, 99, 34 + k);
            }
        }
        p.line("#fce0a0", 0.7, 1, 40, 33, 66, 30, 100, 34);
        for (int k = -2; k <= 2; k++) {
            p.line("#8c6830", 0.8, 1, 33, 34 + k * 2, 30, 34 + k * 3, 26, 34 + k * 4);
        }
        p.spot("#ffffff", 0.45, 56, 16, 9, 5);
    }

    /** One chopped bit, for a heap or a pot. */
    static Solid bit(Ingredient in) {
        Solid p = new Solid(40, 28);
        switch (in) {
            case LEMONGRASS -> ring(p, "#d8e0a4", "#a88cb0", false);
            case LEEK -> ring(p, "#a4cc68", "#f4fcd8", true);
            case SCALLION -> ring(p, "#4c9c30", "#e4fcc0", true);
            case LIME_LEAF -> {
                p.chain("#24682c", 3, 0.15, 5, 20, 1.5, 20, 12, 5, 35, 8, 1.5);
                p.line("#a4d46c", 0.8, 1, 5, 20, 20, 12, 35, 8);
            }
            case MUSHROOM, SHIITAKE -> {
                p.round("#ecdcb4", 4, 0.1, 15, 12, 10, 13, 3);
                p.chain(in == Ingredient.SHIITAKE ? "#74421c" : "#b88c5c", 6, 0.15, 11, 13, 5, 20, 10, 8, 29, 13, 5);
                p.line("#f4deb0", 0.8, 1, 10, 15, 20, 14, 30, 15);
            }
            case CHILI -> ring(p, "#d01c14", "#fbe4a0", false);
            case MORNING_GLORY -> {
                p.tube("#6ca83c", 0.1, 5, 6, 22, 18, 16, 30, 8);
                p.oval(LEAF, 0.2, 28, 18, 8, 5);
                p.spot("#d8f4a8", 0.9, 6, 22, 2, 2);
            }
            case CAULIFLOWER -> {
                p.round("#d8e0b0", 3, 0.1, 17, 14, 7, 12, 2);
                for (double[] a : new double[][] {{13, 13}, {27, 13}, {20, 8}, {20, 14}}) {
                    p.oval("#f2ecd4", 0.5, a[0], a[1], 7.5, 6.5);
                }
            }
            case SHALLOT -> slices(p, "#8c385c", "#f4dce8");
            case ONION -> {
                for (double[] a : new double[][] {{3, 16}, {17, 11}, {13, 24}}) {
                    double x = a[0];
                    double y = a[1];
                    p.chain("#fdf8e8", 3, 0.05, x, y, 1.5, x + 5, y - 7, 3.5, x + 13, y - 8, 3.5,
                            x + 19, y - 2, 1.5);
                    p.line("#d8b868", 0.9, 1, x + 2, y - 2, x + 9, y - 6, x + 17, y - 4);
                }
            }
            case TOFU -> cube(p, "#fbf4e0");
            case POTATO -> cube(p, "#f4d884");
            case DAIKON -> disc(p, "#f4f4e4", "#d4d4bc", "#ffffff");
            case CARROT -> disc(p, "#ec7414", "#ffa848", "#a84408");
            case CUCUMBER -> disc(p, "#2c7424", "#d4ec9c", "#f8fcd8");
            case WAKAME -> {
                p.poly("#1c4c34", 3, 0.3, 6, 16, 14, 6, 22, 12, 34, 8, 32, 18, 22, 24, 16, 18);
                p.line("#8cb868", 0.7, 1, 8, 16, 20, 14, 32, 10);
            }
            case CELERY -> {
                p.tube("#a4cc68", 0.1, 7, 8, 16, 20, 26, 32, 16);
                p.line("#e8fcc0", 0.8, 1, 9, 13, 20, 22, 31, 13);
            }
            case GINGER -> disc(p, "#c8a060", "#f4dc8c", "#d4a848");
            case PARSLEY -> {
                for (double[] a : new double[][] {{14, 16}, {24, 12}, {23, 19}, {18, 10}}) {
                    p.oval("#2c7c28", 0.6, a[0], a[1], 6, 5);
                }
            }
            case NAPA, LETTUCE, CABBAGE -> {
                String leaf = in == Ingredient.NAPA ? "#a8cc58" : in == Ingredient.LETTUCE ? "#5cac34" : "#a8cc84";
                p.poly(leaf, 3, 0.35, 5, 18, 8, 8, 18, 10, 24, 4, 35, 10, 33, 20, 22, 18, 16, 24);
                p.line("#f4fcd0", 0.8, 2, 7, 19, 20, 13, 31, 11);
            }
            case CROWN_DAISY -> {
                p.chain("#347c34", 3, 0.2, 6, 20, 2, 20, 14, 5, 32, 6, 3);
                p.chain("#347c34", 3, 0.2, 16, 17, 2, 33, 18, 4);
            }
            case GINSENG -> disc(p, "#c8a870", "#f4e4b8", "#c8a860");
            case GOJI -> {
                p.chain("#d42c14", 5, 0.3, 11, 18, 3.5, 20, 14, 6, 29, 11, 3);
                p.spot("#ffb494", 0.8, 18, 11, 2, 1.4);
            }
            case JUJUBE -> disc(p, "#9c2c14", "#f4d494", "#8c4c1c");
            case TOMATO -> {
                p.chain("#e0301c", 7, 0.05, 11, 14, 6, 20, 17, 9, 30, 14, 6);
                p.oval("#f8806c", 0.1, 20, 13, 12, 5);
                p.speckle("#ffe08c", "#ffe08c", 4, 0.9, 12, 10, 30, 17);
            }
            case PINEAPPLE -> {
                p.poly("#f8d83c", 4, 0.1, 6, 12, 34, 12, 36, 22, 26, 26, 8, 24);
                p.poly("#fff49c", 2, 0.05, 9, 10, 32, 10, 30, 17, 12, 18);
                p.tint("#e0b01c", 0.7, m -> {
                    m.line(12, 19, 16, 24, 1, 1);
                    m.line(20, 18, 22, 25, 1, 1);
                    m.line(28, 17, 28, 23, 1, 1);
                });
                p.tint("#c8861c", 0.8, m -> m.line(8, 23, 34, 22, 1, 1));
            }
            case LEMON -> {
                p.poly("#f4cc18", 4, 0.15, 3, 10, 37, 10, 33, 18, 26, 24, 14, 24, 7, 18);
                p.poly("#fbec8c", 2, 0.05, 6, 11, 34, 11, 28, 19, 20, 22, 12, 19);
                for (int x = 8; x <= 32; x += 6) {
                    p.line("#fffce4", 0.9, 1, 20, 11, (20 + x) / 2.0, 15, x, 17);
                }
            }
        }
        return p;
    }

    private static void ring(Solid p, String outer, String inner, boolean hollow) {
        for (int i = 0; i < 2; i++) {
            double x = 13 + i * 13;
            double y = 17 - i * 6;
            p.oval(outer, 0.1, x, y, 8, 7);
            p.oval(inner, 0.1, x, y, 4.5, 4);
            if (hollow) {
                p.spot("#285c18", 0.7, x, y, 2.2, 2);
            }
        }
    }

    private static void slices(Solid p, String skin, String flesh) {
        p.oval(skin, 0.1, 20, 14, 15, 11);
        p.oval(flesh, 0.05, 20, 14, 11.5, 8.5);
        p.oval(skin, 0.1, 20, 14, 8, 6);
        p.oval(flesh, 0.05, 20, 14, 5, 3.5);
    }

    private static void disc(Solid p, String rim, String flesh, String heart) {
        p.oval(rim, 0.1, 20, 16, 15, 10);
        p.oval(flesh, 0.1, 20, 13, 14, 8.5);
        p.spot(heart, 0.8, 20, 13, 7, 4);
        p.speckle(heart, "#ffffff", 3, 0.5, 9, 8, 31, 18);
    }

    private static void cube(Solid p, String colour) {
        p.poly(colour, 3, 0.05, 10, 9, 17, 3, 32, 3, 25, 9);
        p.poly("#c4a860", 3, 0.05, 25, 9, 32, 3, 32, 18, 25, 25);
        p.round(colour, 4, 0.08, 10, 9, 16, 17, 3);
    }
}
