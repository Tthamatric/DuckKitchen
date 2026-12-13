package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Ingredient;

/** Other fried plates, and a few things served beside food. */
final class FriedPlateArt {
    private FriedPlateArt() {
    }

    // ---- chopsticks ----
    static Solid sticks(int v) {
        Solid p = new Solid(112, 52);
        if (v == 0) {
            // Dark wood, square tops with a gold band, a slight cross.
            for (int s = -1; s <= 1; s += 2) {
                p.poly("#6c3c20", 1, 0, 6, 26 + s * 11, 106, 24 + s * 4 - 4, 106, 24 + s * 4 + 4, 6, 28 + s * 11);
                int side = s;
                p.flat("#e8b838", m -> m.poly(1, 84, 20 + side * 5, 90, 20 + side * 5, 90, 28 + side * 5, 84, 28 + side * 5));
            }
        } else if (v == 1) {
            // Long bamboo cooking chopsticks tied with a string.
            for (int s = -1; s <= 1; s += 2) {
                p.chain("#e0b86c", 1, 0, 4, 26 + s * 12, 2, 104, 26 + s * 5, 4);
                p.flat("#a87c38", m -> m.line(76, 26, 80, 26, 1, 1));
            }
            p.tube("#c8302c", 0, 3, 103, 18, 122, 26, 103, 34);
        } else {
            // Red lacquer with pale tips.
            for (int s = -1; s <= 1; s += 2) {
                p.chain("#b4241c", 1, 0, 24, 26 + s * 10, 3, 106, 26 + s * 4, 4);
                p.chain("#ecd8a8", 1, 0, 4, 26 + s * 12.4, 2, 24, 26 + s * 10, 3);
                int side = s;
                p.flat("#f4cc48", m -> m.oval(96, 26 + side * 4.6, 2.4, 2.4, 1));
            }
        }
        return p;
    }

    // ---- wasabi ----
    static Solid wasabi(int v) {
        Solid p = new Solid(88, 56);
        String green = "#9cc458";
        if (v == 0) {
            // A soft grated heap with a point.
            p.poly(green, 1, 0, 12, 46, 18, 34, 28, 30, 34, 20, 44, 8, 50, 22, 62, 26, 68, 36, 78, 46, 60, 52, 30, 52);
            p.speckle("#d8f090", "#648c2c", 1, 0.8, 12, 10, 78, 52);
        } else if (v == 1) {
            // Pressed into a leaf, as a sushi shop does.
            p.poly(green, 1, 0, 6, 30, 22, 14, 48, 10, 72, 18, 84, 28, 68, 42, 44, 48, 20, 44);
            p.flat("#68942c", m -> m.line(8, 30, 80, 28, 2, 1));
            for (int x = 22; x < 70; x += 16) {
                int fx = x;
                p.flat("#68942c", m -> {
                    m.line(fx, 29, fx + 10, 18, 2, 1);
                    m.line(fx, 29, fx + 10, 40, 2, 1);
                });
            }
        } else {
            // The fresh root with a little of it grated beside.
            p.chain("#7ca444", 1, 0, 16, 18, 9, 36, 28, 11, 54, 38, 8);
            for (int i = 0; i < 5; i++) {
                double x = 16 + i * 8;
                p.flat("#4c6c24", m -> m.line(x, 16 + (x - 16) * 0.55, x + 6, 12 + (x - 16) * 0.55, 2, 1));
            }
            p.oval("#d4e8a8", 0, 13, 17, 6, 8);
            p.chain("#a8d060", 1, 0, 60, 46, 8, 70, 40, 11, 80, 47, 6);
            p.speckle("#e4f8a8", "#6c9430", 1, 0.8, 52, 28, 88, 56);
        }
        return p;
    }

    // ---- pickled ginger ----
    static Solid ginger(int v) {
        Solid p = new Solid(96, 60);
        if (v == 0) {
            // Thin ruffled sheets fanned over each other.
            for (int i = 0; i < 4; i++) {
                double x = 14 + i * 18;
                double y = 36 - (i % 2) * 8;
                p.poly("#f8bcc0", 1, 0, x - 10, y + 12, x - 8, y - 8, x, y - 16, x + 6, y - 10, x + 14, y - 15,
                        x + 24, y - 4, x + 18, y + 14, x + 4, y + 10);
                p.flat("#fce4e0", m -> m.line(x - 4, y + 6, x + 6, y - 8, 2, 1));
                p.flat("#e08894", m -> m.line(x + 6, y + 6, x + 14, y - 6, 2, 1));
            }
        } else if (v == 1) {
            // Rolled up into a rose.
            p.oval("#f0a8b0", 0, 48, 32, 32, 24);
            p.oval("#f8c4c8", 0, 44, 28, 23, 17);
            p.oval("#f0a0ac", 0, 51, 31, 15, 11);
            p.oval("#fcd8d8", 0, 47, 28, 8, 6);
            p.poly("#3c8c34", 1, 0, 66, 46, 92, 40, 80, 56);
        } else {
            // A heap in a small dish.
            p.oval("#3c5c8c", 0, 48, 40, 42, 17);
            p.oval("#e8ecf4", 0, 48, 36, 36, 12);
            for (double[] a : new double[][] {{32, 33, -1}, {64, 33, 1}, {48, 32, -1}, {38, 24, 1}, {58, 22, -1}, {48, 15, 1}}) {
                p.poly("#f4b0b8", 1, 0, a[0] - 17, a[1] + 6, a[0] - 8, a[1] - 9 - a[2], a[0] + 16, a[1] - 5 + a[2],
                        a[0] + 8, a[1] + 9);
            }
        }
        return p;
    }

    // ---- fried octopus, oyster, cuttlefish ----
    static void crumbs(Solid p) {
        p.speckle("#fcdc7c", "#a05c0c", 1, 0.75, 0, 0, p.w, p.h);
    }

    static Solid friedOctopus(int v) {
        Solid p = new Solid(96, 60);
        if (v == 0) {
            // Takoyaki balls with sauce and flakes.
            for (double[] a : new double[][] {{24, 34}, {52, 28}, {76, 38}}) {
                p.oval("#e49c30", 0, a[0], a[1], 17, 17);
            }
            crumbs(p);
            for (double[] a : new double[][] {{24, 28}, {52, 22}, {76, 32}}) {
                p.flat("#5c2810", m -> m.poly(1, a[0] - 12, a[1] - 2, a[0], a[1] - 8, a[0] + 12, a[1] - 2, a[0] + 5, a[1] + 6, a[0] - 3, a[1] + 1));
                p.flat("#f4d8b0", m -> m.line(a[0] - 7, a[1] - 3, a[0] - 1, a[1] - 6, 2, 1));
                p.flat("#4c9c30", m -> m.oval(a[0] + 4, a[1], 2, 2, 1));
            }
        } else if (v == 1) {
            // Battered arms curling, suckers showing.
            p.chain("#e49c30", 1, 0, 8, 46, 12, 28, 30, 10, 50, 24, 7, 60, 34, 4, 52, 40, 3);
            p.chain("#e49c30", 1, 0, 44, 52, 11, 66, 44, 9, 84, 30, 6, 78, 18, 3);
            crumbs(p);
            for (double[] a : new double[][] {{14, 46}, {24, 38}, {34, 32}, {54, 52}, {66, 48}, {76, 40}}) {
                p.flat("#a83450", m -> m.oval(a[0], a[1], 3.4, 3.4, 1));
                p.flat("#f4c0c4", m -> m.oval(a[0], a[1], 1.6, 1.6, 1));
            }
        } else {
            // A baby octopus fried whole.
            for (int i = 0; i < 6; i++) {
                double x = 16 + i * 13;
                p.tube("#e49c30", 0, 7, 48, 28, x, 36, x + (i < 3 ? -6 : 6), 54);
            }
            p.oval("#e49c30", 0, 48, 20, 20, 18);
            crumbs(p);
        }
        return p;
    }

    static Solid friedCuttlefish(int v) {
        Solid p = new Solid(96, 60);
        if (v == 0) {
            // Strips cut open, white and scored at the ends.
            for (int i = 0; i < 3; i++) {
                int y = 10 + i * 16;
                p.chain("#e49c30", 1, 0, 10, y + 6, 7, 70, y, 7);
                p.speckle("#fcdc7c", "#a05c0c", 1, 0.75, 0, y - 8, 76, y + 14);
                p.oval("#f4f0f6", 0, 72, y, 6, 7);
                p.flat("#a890bc", m -> m.line(68, y - 2, 76, y + 2, 1, 1));
            }
        } else if (v == 1) {
            // Round patties, a piece cut to show the white flecks.
            p.oval("#e49c30", 0, 30, 32, 24, 21);
            p.poly("#e49c30", 1, 0, 52, 18, 86, 22, 88, 42, 56, 48);
            crumbs(p);
            p.poly("#f8eedc", 1, 0, 50, 20, 60, 22, 62, 46, 52, 46);
            for (int y = 25; y < 44; y += 6) {
                int fy = y;
                p.flat("#a890bc", m -> m.oval(56, fy, 2, 1.6, 1));
            }
        } else {
            // The little mantle whole with its tentacles, as street stalls fry it.
            for (int i = 0; i < 5; i++) {
                p.tube("#e49c30", 0, 5, 34, 30, 18, 12 + i * 9, 4, 8 + i * 11);
            }
            p.chain("#e49c30", 1, 0, 36, 30, 12, 60, 30, 20, 86, 30, 10);
            crumbs(p);
            p.chain("#c88020", 1, 0, 42, 14, 2, 70, 9, 3, 90, 20, 2);
        }
        return p;
    }

    // ---- fish and chips ----
    static void fry(Solid p, double x0, double y0, double x1, double y1) {
        // A cut chip: square ends, a pale side and a browned tip.
        double dx = x1 - x0;
        double dy = y1 - y0;
        double len = Math.hypot(dx, dy);
        double nx = -dy / len * 3.2;
        double ny = dx / len * 3.2;
        p.poly("#f0c040", 1, 0, x0 + nx, y0 + ny, x1 + nx, y1 + ny, x1 - nx, y1 - ny, x0 - nx, y0 - ny);
        p.flat("#c88018", m -> m.oval(x1 - dx / len * 2, y1 - dy / len * 2, 2, 2, 1));
    }

    private static Solid batter(int wide) {
        Solid p = new Solid(wide, 56);
        p.poly("#e49c30", 1, 0, 4, 34, 12, 18, 30, 8, 52, 12, wide - 18, 20, wide - 4, 18, wide - 10, 30, wide - 2, 42, wide - 20, 40, wide - 40, 48, 24, 50, 10, 46);
        crumbs(p);
        p.flat("#b87014", m -> m.line(18, 30, wide - 24, 28, 1, 1));
        return p;
    }

    static Solid fishChips(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // A paper lined basket: chips jumbled inside it, the fish leaning on top.
            d.poly("#b42c20", 1, 0, 12, 50, 138, 50, 128, 66, 22, 66);
            d.poly("#f8f4e8", 1, 0, 18, 52, 40, 40, 66, 50, 100, 38, 132, 52, 124, 66, 26, 66);
            double[][] chips = {{82, 66, 70, 18}, {92, 66, 94, 14}, {100, 66, 116, 20}, {108, 68, 132, 34}, {88, 66, 82, 28}, {104, 66, 108, 26}, {114, 68, 128, 50}, {78, 66, 108, 44}};
            for (double[] a : chips) {
                fry(d, a[0], a[1], a[2], a[3]);
            }
            d.stamp(batter(88), 46, 50, 0.9, -14);
            d.poly("#d83c2c", 1, 0, 12, 62, 138, 62, 126, 92, 24, 92);
            for (int x = 30; x < 122; x += 24) {
                int fx = x;
                d.flat("#f8f4e8", m -> m.box(fx, 68, 10, 18, 1));
            }
            d.stamp(VegetableArt.bit(Ingredient.LEMON), 124, 62, 0.8, 0);
        } else if (v == 1) {
            // On a plate: chips in a paper cone behind, the fish in front.
            d.stamp(UtensilArt.plate(), 75, 74, 1.2, 0);
            double[][] chips = {{100, 54, 82, 18}, {104, 52, 96, 12}, {108, 52, 108, 10}, {112, 52, 120, 14}, {116, 54, 132, 22}, {106, 54, 102, 24}, {112, 54, 116, 28}};
            for (double[] a : chips) {
                fry(d, a[0], a[1], a[2], a[3]);
            }
            d.poly("#f0e4c4", 1, 0, 84, 38, 132, 38, 110, 82);
            d.flat("#c8382c", m -> m.line(90, 48, 126, 48, 4, 1));
            d.stamp(batter(88), 60, 68, 1, 8);
            d.stamp(VegetableArt.bit(Ingredient.LEMON), 124, 80, 0.8, 0);
            d.sauces.add("#f4f0c8");
        } else {
            // A wooden board: two pieces crossed, chips in a small pail.
            d.round("#a8743c", 1, 0, 6, 62, 138, 30, 6);
            double[][] chips = {{108, 54, 94, 16}, {112, 54, 108, 10}, {118, 54, 126, 14}, {122, 56, 136, 24}, {114, 56, 118, 24}, {106, 56, 100, 28}};
            for (double[] a : chips) {
                fry(d, a[0], a[1], a[2], a[3]);
            }
            d.poly("#a4b2be", 1, 0, 94, 44, 134, 44, 128, 82, 100, 82);
            d.flat("#6c7c8c", m -> m.line(96, 52, 132, 52, 2, 1));
            d.stamp(batter(88), 48, 60, 0.92, -24);
            d.stamp(batter(88), 56, 74, 0.92, 12);
            d.stamp(VegetableArt.bit(Ingredient.LEMON), 20, 84, 0.8, 0);
        }
        return d;
    }

    // ---- mackerel rice bowl ----
    private static Solid slab() {
        Solid p = new Solid(32, 40);
        p.poly("#e49c30", 1, 0, 2, 8, 18, 4, 28, 32, 12, 36);
        crumbs(p);
        p.flat("#e8c4b8", m -> m.poly(1, 14, 7, 17, 6, 25, 31, 22, 32));
        return p;
    }

    private static Solid longFry() {
        Solid p = new Solid(84, 36);
        for (int s = -1; s <= 1; s += 2) {
            p.poly("#3c7c8c", 1, 0, 62, 16, 80, 18 + s * 14, 74, 18);
        }
        p.chain("#e49c30", 1, 0, 8, 18, 6, 30, 17, 12, 64, 18, 6);
        crumbs(p);
        return p;
    }

    private static void rice(Solid d, double cx, double cy, double rx, double ry) {
        d.oval("#f8f6ea", 0, cx, cy, rx, ry);
    }

    static Solid mackerel(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // Whole fillets standing up out of the bowl, tails high.
            d.oval("#2c4c8c", 0, 75, 56, 56, 16);
            rice(d, 75, 52, 48, 14);
            d.stamp(longFry(), 54, 40, 0.85, 56);
            d.stamp(longFry(), 98, 40, 0.85, 124);
            d.stamp(longFry(), 76, 36, 0.85, 270);
            d.poly("#2c4c8c", 1, 0, 19, 58, 131, 58, 112, 88, 96, 94, 54, 94, 38, 88);
            d.flat("#f4f4fc", m -> m.box(30, 70, 90, 4, 1));
            for (double[] a : new double[][] {{44, 54}, {104, 54}}) {
                d.stamp(VegetableArt.bit(Ingredient.SCALLION), a[0], a[1], 0.6, 0);
            }
        } else if (v == 1) {
            // A long plate: slices fanned, grated daikon and lemon.
            d.round("#e8ecf4", 1, 0, 6, 48, 138, 42, 12);
            d.round("#fbfcff", 1, 0, 16, 56, 118, 26, 8);
            for (int i = 0; i < 5; i++) {
                d.stamp(slab(), 34 + i * 17, 64, 1, 0);
            }
            d.chain("#f4f4ec", 1, 0, 122, 74, 8, 128, 66, 11, 134, 74, 7);
            d.stamp(VegetableArt.bit(Ingredient.LEMON), 20, 76, 0.9, 0);
        } else {
            // Slices laid in a row across the rice, an egg yolk beside them.
            d.oval("#8c2c20", 0, 75, 52, 60, 22);
            rice(d, 75, 51, 51, 17);
            for (int i = 0; i < 4; i++) {
                d.stamp(slab(), 42 + i * 17, 50, 0.85, 0);
            }
            d.oval("#f4a81c", 0, 112, 52, 9, 8);
            d.poly("#8c2c20", 1, 0, 15, 54, 36, 66, 75, 71, 114, 66, 135, 54, 114, 88, 96, 95, 54, 95, 36, 88);
            d.flat("#f4cc48", m -> m.box(40, 80, 70, 3, 1));
        }
        return d;
    }

    // ---- squid rings, sitting on something instead of floating ----
    private static Solid ring(double rx, double ry) {
        Solid p = new Solid((int) rx * 2 + 6, (int) ry * 2 + 6);
        p.body("#e49c30", 1, 0, m -> {
            m.oval(rx + 3, ry + 3, rx, ry, 1);
            m.oval(rx + 3, ry + 2, rx * 0.45, ry * 0.38, 0);
        });
        crumbs(p);
        return p;
    }

    static Solid squidRings(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // A heap with lettuce under its edge, bigger rings at the bottom.
            d.stamp(UtensilArt.plate(), 75, 74, 1.2, 0);
            for (double[] a : new double[][] {{28, 70}, {40, 84}, {122, 68}, {108, 54}, {44, 56}}) {
                d.oval("#5cac34", 0, a[0], a[1], 15, 10);
            }
            for (double[] a : new double[][] {{50, 72}, {78, 78}, {106, 72}, {62, 60}, {94, 60}, {76, 46}}) {
                d.stamp(ring(19, 12), a[0], a[1], 1, 0);
            }
            d.stamp(VegetableArt.bit(Ingredient.LEMON), 122, 84, 0.8, 0);
        } else if (v == 1) {
            // Standing in a paper lined basket.
            for (double[] a : new double[][] {{46, 48}, {76, 36}, {106, 48}, {60, 60}, {92, 58}}) {
                d.stamp(ring(20, 18), a[0], a[1], 1, 0);
            }
            d.poly("#f8f4e8", 1, 0, 16, 56, 40, 70, 62, 60, 90, 72, 114, 58, 134, 62, 124, 80, 26, 80);
            d.poly("#8c5c2c", 1, 0, 18, 66, 132, 66, 118, 94, 32, 94);
            for (int x = 36; x < 116; x += 14) {
                int fx = x;
                d.flat("#5c3814", m -> m.line(fx, 70, fx + 4, 90, 2, 1));
            }
            d.sauces.add("#c8341c");
        } else {
            // Flat on a board in an overlapping row, a dip at the end.
            d.round("#a8743c", 1, 0, 6, 50, 138, 40, 8);
            for (int i = 0; i < 5; i++) {
                d.stamp(ring(17, 14), 28 + i * 18, 68 + (i % 2) * 4, 1, 0);
            }
            d.sauces.add("#c8341c");
        }
        return d;
    }

    // ---- fried oyster again, as whole dishes ----
    static Solid oysterDish(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // Kaki fry: plump breaded oysters leaning on a hill of shredded cabbage.
            d.stamp(UtensilArt.plate(), 75, 74, 1.2, 0);
            d.chain("#cfe8a8", 1, 0, 42, 58, 12, 66, 46, 18, 98, 58, 12);
            for (double[] a : new double[][] {{40, 56}, {54, 46}, {68, 40}, {82, 48}, {94, 58}, {62, 56}}) {
                d.flat("#f4fce4", m -> m.line(a[0] - 4, a[1] + 3, a[0] + 5, a[1] - 4, 1, 1));
            }
            for (double[] a : new double[][] {{46, 72}, {76, 66}, {106, 73}}) {
                Solid one = new Solid(150, 100);
                one.chain("#e49c30", 1, 0, 62, 54, 7, 72, 48, 14, 86, 52, 11, 92, 58, 5);
                crumbs(one);
                d.stamp(one, a[0], a[1] + 2, 1, -8);
            }
            d.stamp(VegetableArt.bit(Ingredient.LEMON), 124, 60, 0.8, 0);
            d.sauces.add("#f8f0c0");
            d.dots("#4c9c30", 13, 40, "#..#", "..#.");
        } else if (v == 1) {
            // The Thai way: crisp egg and batter in an iron pan, whole oysters on top.
            d.round("#2c2830", 1, 0, 128, 54, 22, 10, 4);
            d.oval("#2c2830", 0, 70, 60, 66, 34);
            d.oval("#4c4650", 0, 70, 58, 58, 28);
            d.poly("#e8a828", 1, 0, 20, 56, 30, 40, 48, 36, 62, 32, 84, 36, 102, 36, 118, 50, 112, 68, 120, 74,
                    96, 80, 76, 84, 58, 78, 36, 80, 28, 68);
            for (double[] a : new double[][] {{36, 52}, {98, 48}, {52, 72}, {104, 68}, {74, 42}}) {
                d.oval("#b86c14", 0, a[0], a[1], 9, 5);
            }
            d.speckle("#fff0a0", "#a05c0c", 0.75, m -> m.oval(70, 58, 48, 24, 1));
            for (double[] a : new double[][] {{48, 54}, {82, 50}, {66, 70}, {94, 68}}) {
                d.chain("#d8ccb0", 1, 0, a[0] - 9, a[1] + 2, 4, a[0], a[1] - 1, 8, a[0] + 9, a[1] + 1, 3);
                d.flat("#6c645c", m -> m.line(a[0] - 7, a[1] + 6, a[0] + 5, a[1] + 6, 2, 1));
                d.flat("#fffbe8", m -> m.oval(a[0] - 1, a[1] - 3, 3, 2, 1));
            }
            for (double[] a : new double[][] {{38, 62}, {64, 44}, {66, 56}, {88, 60}, {108, 56}, {80, 74}}) {
                d.flat("#3c8c2c", m -> m.line(a[0] - 4, a[1] + 2, a[0] + 4, a[1] - 3, 2, 1));
            }
            d.sauces.add("#c8341c");
        } else {
            // Three half shells on a bed of salt, a golden oyster in each.
            d.round("#6c4420", 1, 0, 4, 62, 142, 34, 8);
            d.round("#e4e8f0", 1, 0, 10, 60, 130, 26, 10);
            d.speckle("#ffffff", "#a8b4c4", 0.9, m -> m.round(10, 60, 130, 26, 10, 1));
            for (int i = 0; i < 3; i++) {
                double x = 30 + i * 44;
                double y = i == 1 ? 58 : 66;
                d.poly("#746a60", 1, 0, x - 24, y + 4, x - 16, y - 12, x + 4, y - 16, x + 22, y - 4,
                        x + 18, y + 12, x - 6, y + 16);
                d.flat("#dcdce4", m -> m.poly(1, x - 18, y + 4, x - 12, y - 8, x + 4, y - 11, x + 16, y - 2,
                        x + 12, y + 8, x - 6, y + 11));
                Solid one = new Solid(150, 100);
                one.chain("#e49c30", 1, 0, 66, 52, 7, 75, 48, 12, 84, 52, 6);
                crumbs(one);
                d.stamp(one, x, y + 1, 1, 0);
            }
            d.stamp(VegetableArt.bit(Ingredient.LEMON), 128, 86, 0.8, 0);
        }
        return d;
    }

    // ---- fried lobster: a big one, only its tail meat fried ----
    private static final String SHELL = "#b42418";
    private static final String DEEP = "#8c1c14";

    private static void tailMeat(Solid d, double... xyr) {
        Solid one = new Solid(150, 100);
        one.chain("#e49c30", 1, 0, xyr);
        crumbs(one);
        d.stamp(one, 75, 50, 1, 0);
    }

    static Solid lobsterDish(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0 || v == 3) {
            // Seen from above, claws wide open in front, the whole length of the platter.
            d.oval("#a4b0c0", 0, 78, 62, 70, 32);
            d.oval("#e8ecf4", 0, 78, 59, 70, 32);
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 3; i++) {
                    d.tube(DEEP, 0, 6, 54 + i * 8, 54 + s * 10, 56 + i * 11, 54 + s * 30, 68 + i * 12, 54 + s * 34);
                }
                d.tube(SHELL, 0, 9, 52, 54 + s * 9, 34, 54 + s * 28, 40, 54 + s * 24);
                d.chain(SHELL, 1, 0, 40, 54 + s * 26, 9, 24, 54 + s * 29, 15, 10, 54 + s * 31, 9);
                d.chain(SHELL, 1, 0, 24, 54 + s * 18, 6, 6, 54 + s * 13, 3);
                d.tube(DEEP, 0, 3, 36, 54 + s * 6, 14, 54 + s * 2, 2, 54 + s * 8);
            }
            d.chain(SHELL, 1, 0, 38, 54, 12, 52, 54, 17, 70, 54, 17);
            d.chain(SHELL, 1, 0, 78, 54, 19, 100, 54, 18, 118, 54, 14);
            d.poly(SHELL, 1, 0, 116, 46, 142, 30, 138, 48, 148, 54, 138, 60, 142, 78, 116, 62);
            if (v == 3) {
                for (int i = 0; i < 4; i++) {
                    RawPlateArt.meat(d, 82 + i * 12, 54, 11 - i);
                }
            } else {
                tailMeat(d, 82, 54, 13, 100, 54, 12, 116, 54, 8);
                for (int x = 90; x < 116; x += 11) {
                    int fx = x;
                    d.flat("#a05c0c", m -> m.line(fx, 45, fx + 3, 63, 2, 1));
                }
            }
            d.dots("#1d1420", 18, 24, "##", "##");
            d.dots("#1d1420", 18, 31, "##", "##");
            d.stamp(VegetableArt.bit(Ingredient.LEMON), 128, 86, 0.8, 0);
        } else if (v == 1) {
            // Head and claws standing up at the back, the fried tails lying in front.
            d.stamp(UtensilArt.plate(), 75, 72, 1.24, 0);
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 3; i++) {
                    d.tube(DEEP, 0, 5, 75 + s * 16, 46 + i * 5, 75 + s * 40, 42 + i * 8, 75 + s * 48, 58 + i * 8);
                }
                d.tube(SHELL, 0, 10, 75 + s * 12, 44, 75 + s * 46, 46, 75 + s * 44, 30);
                d.chain(SHELL, 1, 0, 75 + s * 42, 34, 9, 75 + s * 46, 20, 16, 75 + s * 38, 8, 7);
                d.chain(SHELL, 1, 0, 75 + s * 58, 28, 6, 75 + s * 62, 8, 3);
                d.tube(DEEP, 0, 3, 75 + s * 7, 24, 75 + s * 18, 2, 75 + s * 32, 4);
            }
            d.oval(SHELL, 0, 75, 44, 22, 22);
            d.dots("#1d1420", 34, 15, "##", "##");
            d.dots("#1d1420", 42, 15, "##", "##");
            for (int s = -1; s <= 1; s += 2) {
                d.poly(SHELL, 1, 0, 75 + s * 38, 68, 75 + s * 62, 58, 75 + s * 56, 74, 75 + s * 64, 86,
                        75 + s * 38, 80);
                tailMeat(d, 75 + s * 4, 70, 10, 75 + s * 20, 76, 14, 75 + s * 40, 74, 8);
            }
            d.stamp(VegetableArt.bit(Ingredient.LEMON), 75, 88, 0.8, 0);
        } else {
            // Head reared up at one end, the long fried tail curving away from it.
            d.stamp(UtensilArt.plate(), 75, 74, 1.24, 0);
            for (int i = 0; i < 3; i++) {
                d.tube(DEEP, 0, 5, 40 + i * 7, 62, 34 + i * 12, 82, 40 + i * 14, 90);
            }
            d.tube(SHELL, 0, 10, 42, 44, 24, 42, 20, 30);
            d.chain(SHELL, 1, 0, 22, 32, 9, 18, 20, 15, 28, 8, 7);
            d.chain(SHELL, 1, 0, 8, 26, 6, 5, 8, 3);
            d.tube(DEEP, 0, 2, 46, 36, 104, -4, 132, 30);
            d.chain(SHELL, 1, 0, 40, 52, 16, 58, 60, 21);
            d.tube(SHELL, 0, 10, 54, 46, 70, 40, 66, 28);
            d.chain(SHELL, 1, 0, 66, 30, 9, 68, 18, 15, 60, 6, 7);
            d.chain(SHELL, 1, 0, 80, 26, 6, 82, 8, 3);
            tailMeat(d, 72, 66, 18, 92, 72, 17, 112, 68, 12);
            for (int x = 82; x < 108; x += 11) {
                int fx = x;
                d.flat("#a05c0c", m -> m.line(fx, 58, fx - 2, 84, 2, 1));
            }
            d.poly(SHELL, 1, 0, 114, 62, 140, 44, 136, 62, 148, 68, 134, 72, 138, 88, 114, 76);
            d.dots("#1d1420", 20, 24, "##", "##");
        }
        return d;
    }
}
