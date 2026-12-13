package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Ingredient;

/** The squid and lobster sashimi plates. */
final class RawPlateArt {
    private RawPlateArt() {
    }

    private static final String SHELL = "#b42418";
    private static final String DEEP = "#8c1c14";

    private static void veg(Solid d, Ingredient in, double x, double y, double scale) {
        d.stamp(VegetableArt.bit(in), x, y, scale, 0);
    }

    private static void garnish(Solid d, double wasabiX, double gingerX, double y) {
        d.stamp(FriedPlateArt.wasabi(0), wasabiX, y, 0.42, 0);
        d.stamp(FriedPlateArt.ginger(0), gingerX, y, 0.45, 0);
    }

    /** A cube of raw tail meat with the pink of the skin along its top. */
    static void meat(Solid d, double x, double y, double r) {
        Solid one = new Solid(40, 40);
        one.round("#fbeee8", 1, 0, (int) (20 - r), (int) (20 - r), (int) (r * 2), (int) (r * 2), 5);
        one.flat("#e8745c", m -> m.box((int) (20 - r + 2), (int) (20 - r + 1), (int) (r * 2 - 4), 4, 1));
        one.flat("#e8c4bc", m -> m.line(20 - r + 4, 22, 20 + r - 4, 18, 2, 1));
        d.stamp(one, x, y, 1, 0);
    }

    /** A curve one cell wide, only over what is already there. */
    private static void strand(Solid d, String colour, double x0, double y0, double cx, double cy, double x1,
            double y1) {
        for (int i = 0; i <= 24; i++) {
            double t = i / 24.0;
            double a = (1 - t) * (1 - t);
            double b = 2 * (1 - t) * t;
            int x = (int) ((a * x0 + b * cx + t * t * x1) / 2) + 1;
            int y = (int) ((a * y0 + b * cy + t * t * y1) / 2) + 1;
            if (d.g.get(x, y) != 0) {
                d.g.put(x, y, Solid.c(colour));
            }
        }
    }

    static Solid squid(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // Cut fine as noodles into a nest, a yolk in the middle.
            d.oval("#1c2848", 0, 75, 70, 70, 28);
            d.oval("#2c3c6c", 0, 75, 66, 66, 26);
            d.stamp(UtensilArt.shiso(), 38, 54, 1.2, -20).stamp(UtensilArt.shiso(), 112, 54, 1.2, 20);
            d.oval("#f4f0f6", 0, 75, 62, 40, 21);
            for (int i = 0; i < 24; i++) {
                double x = 41 + Solid.noise(i, 2) * 50;
                double y = 50 + Solid.noise(i, 4) * 22;
                double bow = (i % 2 == 0 ? 1 : -1) * (6 + Solid.noise(i, 6) * 8);
                strand(d, "#a496b4", x, y, x + 9, y + bow, x + 18, y + (Solid.noise(i, 8) - 0.5) * 14);
            }
            d.stamp(UtensilArt.shiso(), 75, 46, 0.7, 0);
            for (double[] a : new double[][] {{71, 44}, {79, 43}, {75, 50}, {83, 49}}) {
                d.oval("#f46c1c", 0, a[0], a[1], 4.5, 4);
                d.flat("#ffd0a0", m -> m.oval(a[0] - 1, a[1] - 1, 1.6, 1.6, 1));
            }
            garnish(d, 126, 28, 80);
        } else if (v == 1) {
            // Scored slices opened out like a flower, roe at the heart.
            d.oval("#24202c", 0, 75, 68, 70, 28);
            d.oval("#3c3848", 0, 75, 65, 64, 25);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4;
                Solid petal = new Solid(56, 32);
                petal.poly("#f8f4f8", 1, 0, 4, 16, 14, 6, 34, 4, 52, 16, 34, 28, 14, 26);
                petal.flat("#c8b8d0", m -> {
                    for (int x = 16; x < 44; x += 9) {
                        m.line(x, 8, x + 6, 24, 1, 1);
                    }
                });
                petal.flat("#d87c9c", m -> m.line(40, 8, 50, 16, 3, 1));
                d.stamp(petal, 75 + Math.cos(a) * 34, 62 + Math.sin(a) * 17, 0.8, Math.toDegrees(a));
            }
            d.stamp(UtensilArt.shiso(), 75, 62, 0.9, 0);
            for (double[] a : new double[][] {{69, 60}, {78, 58}, {74, 65}, {83, 63}}) {
                d.oval("#f46c1c", 0, a[0], a[1], 4.5, 4);
                d.flat("#ffd0a0", m -> m.oval(a[0] - 1, a[1] - 1, 1.6, 1.6, 1));
            }
            garnish(d, 130, 22, 84);
        } else {
            // Broad white slices in a row on slate, a leaf between each, the arms beside.
            d.round("#34303c", 1, 0, 4, 36, 142, 60, 8);
            for (int i = 0; i < 4; i++) {
                double x = 20 + i * 22;
                d.stamp(UtensilArt.shiso(), x - 6, 60, 0.8, -70);
                Solid one = new Solid(40, 56);
                one.poly("#f8f4f8", 1, 0, 14, 6, 34, 8, 26, 50, 6, 48);
                one.flat("#d87c9c", m -> m.line(15, 9, 32, 11, 4, 1));
                one.flat("#d0c4d8", m -> {
                    for (int y = 18; y < 44; y += 8) {
                        m.line(12, y, 28, y + 3, 1, 1);
                    }
                });
                d.stamp(one, x + 6, 62, 1, 0);
            }
            d.stamp(UtensilArt.shiso(), 122, 54, 1, 10);
            for (int i = 0; i < 3; i++) {
                double y = 48 + i * 8;
                d.tube("#c86484", 0, 5, 112, y, 128, y - 10, 136, y + 4);
            }
            garnish(d, 128, 108, 82);
        }
        return d;
    }

    /** Head, both claws raised and the feelers, the face centred on cx. */
    private static void head(Solid d, double cx) {
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 3; i++) {
                d.tube(DEEP, 0, 5, cx + s * 14, 44 + i * 4, cx + s * 34, 40 + i * 7, cx + s * 40, 52 + i * 7);
            }
            d.tube(SHELL, 0, 9, cx + s * 12, 42, cx + s * 38, 44, cx + s * 36, 28);
            d.chain(SHELL, 1, 0, cx + s * 35, 32, 8, cx + s * 38, 18, 14, cx + s * 31, 7, 6);
            d.chain(SHELL, 1, 0, cx + s * 48, 26, 5, cx + s * 51, 8, 3);
            d.tube(DEEP, 0, 2, cx + s * 6, 24, cx + s * 14, 0, cx + s * 26, 3);
        }
        d.oval(SHELL, 0, cx, 41, 19, 20);
        d.flat("#1d1420", m -> {
            m.oval(cx - 7, 31, 3, 3, 1);
            m.oval(cx + 7, 31, 3, 3, 1);
        });
    }

    static Solid lobster(int v) {
        if (v == 2) {
            // The one liked for frying, its tail meat raw and cut.
            return FriedPlateArt.lobsterDish(3);
        }
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // Head standing at the back of a plate of ice, the meat heaped in the tail shell.
            d.stamp(UtensilArt.plate(), 75, 68, 1.2, 0);
            head(d, 75);
            d.chain(SHELL, 1, 0, 40, 72, 11, 75, 76, 17, 106, 72, 10);
            d.poly(SHELL, 1, 0, 104, 66, 132, 54, 126, 70, 136, 80, 126, 82, 132, 94, 104, 80);
            d.stamp(UtensilArt.shiso(), 36, 62, 1, -16).stamp(UtensilArt.shiso(), 112, 60, 1, 16);
            for (double[] a : new double[][] {{58, 64}, {76, 62}, {94, 64}, {48, 74}, {67, 76}, {86, 76}, {102, 73}}) {
                meat(d, a[0], a[1], 9);
            }
            veg(d, Ingredient.LEMON, 24, 82, 0.8);
        } else {
            // Served in a wooden boat.
            head(d, 75);
            d.poly("#c89458", 1, 0, 4, 58, 146, 58, 128, 92, 22, 92);
            d.poly("#e8c898", 1, 0, 4, 58, 24, 66, 126, 66, 146, 58, 128, 56, 22, 56);
            for (double x = 36; x < 120; x += 26) {
                d.stamp(UtensilArt.shiso(), x, 60, 1, x % 52 == 36 ? -12 : 12);
            }
            for (int i = 0; i < 6; i++) {
                meat(d, 40 + i * 14, 66 - i % 2 * 6, 9);
            }
            d.flat("#8c6030", m -> {
                m.line(20, 78, 130, 78, 2, 1);
                m.line(26, 85, 124, 85, 2, 1);
            });
            veg(d, Ingredient.LEMON, 128, 62, 0.8);
        }
        return d;
    }
}
