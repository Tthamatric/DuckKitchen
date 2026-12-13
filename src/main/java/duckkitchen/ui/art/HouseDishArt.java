package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Ingredient;

/** The fried dishes served as a meal: burger, salad, sweet and sour, whole crab. */
final class HouseDishArt {
    private HouseDishArt() {
    }

    private static final String GOLD = "#e8a02c";

    private static void plate(Solid d) {
        d.stamp(UtensilArt.plate(), 75, 66, 1.18, 0);
    }

    private static void veg(Solid d, Ingredient in, double x, double y, double scale) {
        d.stamp(VegetableArt.bit(in), x, y, scale, 0);
    }

    private static void cup(Solid d, String sauce, double x, double y) {
        d.sauces.add(sauce);
    }

    /** A craggy fried chunk with its own edge. */
    private static void chunk(Solid d, String colour, double cx, double cy, double rx, double ry, int seed) {
        Solid one = new Solid(80, 64);
        double[] points = new double[24];
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            double r = 0.8 + Solid.noise(i, seed) * 0.36;
            points[i * 2] = 40 + Math.cos(a) * rx * r;
            points[i * 2 + 1] = 32 + Math.sin(a) * ry * r;
        }
        one.poly(colour, 1, 0, points);
        FriedPlateArt.crumbs(one);
        one.flat("#fbd878", m -> m.oval(40 - rx * 0.35, 32 - ry * 0.4, rx * 0.25, ry * 0.18, 1));
        d.stamp(one, cx, cy, 1, 0);
    }

    /** Chips edged in brown rather than black, so a bundle still reads as chips. */
    private static void chips(Solid d, double... ends) {
        for (int i = 0; i + 3 < ends.length; i += 4) {
            int k = i;
            d.flat("#a86c10", m -> m.line(ends[k], ends[k + 1], ends[k + 2], ends[k + 3], 8, 1));
            d.flat("#f8d058", m -> m.line(ends[k], ends[k + 1], ends[k + 2], ends[k + 3], 4, 1));
        }
    }

    /** A thick slice of cutlet standing so that the cooked flesh shows. */
    private static void slice(Solid d, String flesh, double x, double y, double turn) {
        Solid one = new Solid(40, 52);
        one.poly(GOLD, 1, 0, 6, 12, 14, 5, 26, 6, 34, 40, 28, 48, 14, 46);
        FriedPlateArt.crumbs(one);
        one.flat(flesh, m -> m.poly(1, 10, 14, 17, 9, 24, 10, 30, 39, 25, 43, 17, 42));
        one.flat("#fff8f0", m -> m.line(15, 16, 22, 36, 2, 1));
        d.stamp(one, x, y, 1, turn);
    }

    private static void leaf(Solid d, double x, double y, double rx, double ry) {
        d.oval("#48a434", 0, x, y, rx, ry);
        d.flat("#2c6c20", m -> m.line(x - rx * 0.7, y, x + rx * 0.7, y, 1, 1));
    }

    private static void drizzle(Solid d, String colour, double x0, double x1, double y, double high) {
        for (double x = x0; x < x1; x += 10) {
            double fx = x;
            d.flat(colour, m -> {
                m.line(fx, y - high, fx + 5, y + high, 2, 1);
                m.line(fx + 5, y + high, fx + 10, y - high, 2, 1);
            });
        }
    }

    static Solid swordfish(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // A tall burger with the cheese running, chips in a red carton.
            plate(d);
            chips(d, 106, 66, 100, 34, 113, 66, 111, 26, 120, 66, 122, 30, 126, 66, 134, 36, 116, 66, 117, 42);
            d.poly("#d8342c", 1, 0, 96, 52, 106, 58, 128, 58, 140, 52, 132, 82, 104, 82);
            d.flat("#f8f4e8", m -> m.box(110, 64, 16, 12, 1));
            d.round("#d88c34", 1, 0, 18, 72, 72, 14, 7);
            for (int i = 0; i < 7; i++) {
                d.oval("#6cbc3c", 0, 20 + i * 11, 71 + i % 2 * 2, 9, 6);
            }
            Solid patty = new Solid(100, 40);
            patty.poly(GOLD, 1, 0, 8, 14, 18, 8, 40, 10, 62, 6, 86, 12, 94, 22, 82, 32, 56, 29, 36, 34, 14, 28);
            FriedPlateArt.crumbs(patty);
            d.stamp(patty, 54, 62, 1, 0);
            d.poly("#f8c428", 1, 0, 20, 50, 90, 50, 88, 58, 80, 56, 74, 68, 68, 56, 42, 56, 34, 63, 28, 55, 18, 56);
            d.round("#e0442c", 1, 0, 22, 43, 64, 9, 4);
            d.flat("#f8f0d8", m -> m.line(24, 43, 84, 43, 3, 1));
            d.body("#e89c3c", 1, 0, m -> {
                m.oval(54, 40, 36, 28, 1);
                m.box(0, 41, 150, 60, 0);
            });
            for (double[] a : new double[][] {{36, 28}, {48, 20}, {62, 24}, {74, 32}, {52, 32}, {40, 36}}) {
                d.flat("#fff4d4", m -> m.oval(a[0], a[1], 2.4, 1.6, 1));
            }
        } else if (v == 1) {
            // Sliced on a hot iron plate with butter, beans and sweetcorn.
            d.round("#8c5c2c", 1, 0, 4, 66, 142, 30, 10);
            d.oval("#34303c", 0, 75, 64, 68, 28);
            d.oval("#4c4658", 0, 75, 62, 58, 22);
            for (int i = 0; i < 4; i++) {
                d.tube("#4c9c30", 0, 5, 28 + i * 4, 52 - i * 4, 44, 40 - i * 2, 62 + i * 3, 44 - i * 2);
            }
            for (int i = 0; i < 9; i++) {
                d.oval("#f8cc28", 0, 100 + i % 3 * 8, 42 + i / 3 * 7, 4.5, 4);
            }
            for (int i = 0; i < 4; i++) {
                slice(d, "#f8dcc8", 44 + i * 19, 64, 14);
            }
            d.round("#fce878", 1, 0, 66, 44, 18, 12, 3);
            d.flat("#fffbd0", m -> m.box(69, 46, 8, 3, 1));
            veg(d, Ingredient.LEMON, 126, 70, 0.9);
        } else {
            // FilletArt fingers stacked crosswise on paper with two dips.
            d.round("#a8743c", 1, 0, 4, 62, 142, 32, 8);
            d.poly("#f4ecd8", 1, 0, 14, 62, 40, 48, 128, 52, 138, 78, 106, 90, 24, 86);
            for (int x = 24; x < 128; x += 16) {
                int fx = x;
                d.flat("#d8483c", m -> m.box(fx, 80, 7, 5, 1));
            }
            double[][] sticks = {{26, 76, 84, 70}, {40, 64, 100, 60}, {36, 66, 66, 40}, {60, 70, 86, 36}, {48, 48, 98, 42}};
            for (double[] a : sticks) {
                Solid one = new Solid(150, 100);
                one.chain(GOLD, 1, 0, a[0], a[1], 8, a[2], a[3], 8);
                FriedPlateArt.crumbs(one);
                d.stamp(one, 75, 50, 1, 0);
            }
            cup(d, "#f4ecc0", 116, 66);
            cup(d, "#c8341c", 128, 84);
            leaf(d, 22, 60, 10, 6);
            veg(d, Ingredient.LEMON, 20, 78, 0.85);
        }
        return d;
    }

    static Solid grouper(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // Two full tacos with sauce over the filling.
            plate(d);
            for (int i = 0; i < 2; i++) {
                double x = 42 + i * 66;
                d.body("#d8a038", 1, 0, m -> {
                    m.oval(x, 54, 32, 24, 1);
                    m.box(0, 55, 150, 60, 0);
                });
                for (int k = 0; k < 6; k++) {
                    d.oval("#6cbc3c", 0, x - 25 + k * 10, 52 - k % 2 * 4, 8, 7);
                }
                chunk(d, GOLD, x - 14, 46, 12, 9, i);
                chunk(d, GOLD, x + 13, 47, 12, 9, i + 5);
                chunk(d, GOLD, x, 40, 13, 10, i + 9);
                for (double[] a : new double[][] {{-22, 52}, {-2, 53}, {22, 52}, {8, 33}}) {
                    d.round("#e0442c", 1, 0, (int) (x + a[0]) - 3, (int) a[1] - 3, 7, 7, 2);
                }
                drizzle(d, "#fffaf0", x - 22, x + 18, 44, 5);
                d.body("#f4c450", 1, 0, m -> {
                    m.oval(x, 54, 32, 28, 1);
                    m.box(0, 0, 150, 55, 0);
                });
                d.speckle("#fff0b0", "#b87c18", 0.7, m -> {
                    m.oval(x, 56, 28, 22, 1);
                    m.box(0, 0, 150, 58, 0);
                });
            }
            veg(d, Ingredient.LEMON, 75, 86, 0.8);
        } else if (v == 1) {
            // Fried and smothered in a glossy sweet chilli sauce, the Thai way.
            plate(d);
            chunk(d, GOLD, 42, 62, 24, 17, 2);
            chunk(d, GOLD, 108, 62, 24, 17, 7);
            chunk(d, GOLD, 75, 66, 28, 19, 4);
            chunk(d, GOLD, 75, 48, 24, 17, 11);
            d.poly("#d8341c", 1, 0, 40, 52, 54, 42, 66, 34, 84, 34, 98, 44, 112, 52, 104, 60, 98, 56, 94, 70,
                    86, 60, 74, 62, 66, 74, 60, 60, 50, 62, 46, 56);
            d.flat("#ff9460", m -> {
                m.line(58, 42, 70, 38, 3, 1);
                m.oval(94, 50, 3, 2, 1);
                m.oval(64, 66, 1.6, 3, 1);
            });
            for (double[] a : new double[][] {{54, 50}, {82, 42}, {98, 54}, {72, 54}}) {
                d.oval("#f04828", 0, a[0], a[1], 5, 4);
                d.flat("#8c1808", m -> m.oval(a[0], a[1], 1.6, 1.6, 1));
            }
            for (double[] a : new double[][] {{64, 46}, {88, 52}, {76, 40}, {104, 48}}) {
                d.flat("#6cc43c", m -> m.line(a[0] - 4, a[1] + 2, a[0] + 4, a[1] - 2, 3, 1));
            }
            leaf(d, 70, 29, 10, 6);
            leaf(d, 86, 30, 9, 5);
        } else {
            // A whole golden fillet beside a heap of green mango salad.
            plate(d);
            Solid fillet = new Solid(100, 64);
            fillet.poly(GOLD, 1, 0, 6, 36, 14, 18, 34, 8, 60, 10, 84, 22, 94, 34, 78, 46, 52, 54, 24, 50);
            FriedPlateArt.crumbs(fillet);
            fillet.flat("#b87014", m -> {
                for (int x = 26; x < 78; x += 16) {
                    m.line(x, 16, x + 8, 46, 2, 1);
                }
            });
            d.stamp(fillet, 52, 56, 1, -6);
            d.oval("#c8dc70", 0, 108, 62, 28, 17);
            for (int i = 0; i < 22; i++) {
                double x = 84 + Solid.noise(i, 5) * 44;
                double y = 48 + Solid.noise(i, 8) * 24;
                String colour = i % 6 == 0 ? "#e0442c" : i % 5 == 0 ? "#b4508c" : i % 2 == 0 ? "#f8f0a0" : "#8cbc3c";
                d.flat(colour, m -> m.line(x, y, x + 9, y - 5, 3, 1));
            }
            leaf(d, 112, 44, 9, 5);
            cup(d, "#8c4818", 30, 82);
            veg(d, Ingredient.LEMON, 118, 82, 0.85);
        }
        return d;
    }

    private static void taco(Solid d, double x, double half) {
        d.body("#d8a038", 1, 0, m -> {
            m.oval(x, 54, half, 24, 1);
            m.box(0, 55, 150, 60, 0);
        });
        for (double k = x - half + 7; k < x + half - 4; k += 10) {
            d.oval("#6cbc3c", 0, k, 50, 8, 7);
        }
        chunk(d, GOLD, x - half * 0.44, 46, half * 0.38, 9, 1);
        chunk(d, GOLD, x + half * 0.42, 47, half * 0.38, 9, 6);
        chunk(d, GOLD, x, 39, half * 0.4, 10, 10);
        d.round("#e0442c", 1, 0, (int) (x - half * 0.7), 49, 7, 7, 2);
        d.round("#e0442c", 1, 0, (int) (x + half * 0.1), 50, 7, 7, 2);
        d.body("#f4c450", 1, 0, m -> {
            m.oval(x, 54, half, 28, 1);
            m.box(0, 0, 150, 55, 0);
        });
        d.speckle("#fff0b0", "#b87c18", 0.7, m -> {
            m.oval(x, 56, half - 4, 22, 1);
            m.box(0, 0, 150, 58, 0);
        });
    }

    private static void salad(Solid d, double cx, double cy, double rx) {
        d.oval("#c8dc70", 0, cx, cy, rx, 17);
        for (int i = 0; i < 22; i++) {
            double x = cx - rx + 4 + Solid.noise(i, 5) * (rx * 2 - 14);
            double y = cy - 12 + Solid.noise(i, 8) * 23;
            String colour = i % 6 == 0 ? "#e0442c" : i % 5 == 0 ? "#b4508c" : i % 2 == 0 ? "#f8f0a0" : "#8cbc3c";
            d.flat(colour, m -> m.line(x, y, x + 9, y - 5, 3, 1));
        }
        leaf(d, cx + 4, cy - 18, 9, 5);
    }

    /** The chosen mango salad, with the fish cut up the way the tacos had it. */
    static Solid grouperSalad(int v) {
        Solid d = new Solid(150, 100);
        plate(d);
        if (v == 0) {
            salad(d, 112, 60, 26);
            taco(d, 54, 36);
        } else if (v == 1) {
            salad(d, 118, 60, 22);
            taco(d, 36, 23);
            taco(d, 78, 23);
        } else {
            salad(d, 108, 60, 28);
            for (int i = 0; i < 4; i++) {
                slice(d, "#fbf4ec", 30 + i * 18, 62, 10);
            }
        }
        cup(d, "#8c4818", 26, 84);
        veg(d, Ingredient.LEMON, 118, 82, 0.85);
        return d;
    }

    static Solid anglerfish(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // Karaage heaped in a paper lined basket, with lemon and mayonnaise.
            d.poly("#f8f4e8", 1, 0, 10, 56, 26, 38, 44, 52, 62, 30, 86, 50, 106, 34, 120, 50, 142, 42, 130, 70, 20, 70);
            double[][] pile = {{44, 56}, {76, 52}, {106, 56}, {58, 42}, {90, 40}, {74, 30}, {34, 64}, {62, 66}, {92, 66}, {116, 66}};
            for (int i = 0; i < pile.length; i++) {
                chunk(d, i % 3 == 0 ? "#d88820" : GOLD, pile[i][0], pile[i][1], 17, 14, i * 3);
            }
            d.poly("#9c6830", 1, 0, 12, 68, 138, 68, 122, 96, 28, 96);
            for (int x = 30; x < 124; x += 15) {
                int fx = x;
                d.flat("#5c3814", m -> m.line(fx, 72, fx + 3, 92, 2, 1));
            }
            veg(d, Ingredient.LEMON, 128, 60, 0.9);
            veg(d, Ingredient.PARSLEY, 24, 60, 0.8);
            cup(d, "#f8eeb0", 134, 88);
        } else if (v == 1) {
            // Over a bowl of rice with a sweet glaze, shiso and nori.
            d.oval("#24202c", 0, 75, 60, 60, 18);
            d.oval("#f8f6ea", 0, 75, 56, 53, 15);
            d.poly("#1c3828", 1, 0, 96, 56, 102, 12, 126, 18, 118, 60);
            leaf(d, 42, 40, 18, 13);
            chunk(d, "#d88820", 54, 50, 20, 15, 3);
            chunk(d, "#d88820", 94, 52, 20, 15, 9);
            chunk(d, "#d88820", 74, 38, 21, 17, 6);
            drizzle(d, "#6c2c0c", 50, 96, 42, 6);
            for (double[] a : new double[][] {{64, 32}, {80, 44}, {54, 52}, {96, 50}}) {
                d.flat("#6cc43c", m -> m.oval(a[0], a[1], 3, 2.4, 1));
            }
            d.poly("#2c3c6c", 1, 0, 15, 62, 40, 70, 75, 74, 110, 70, 135, 62, 118, 88, 98, 96, 52, 96, 32, 88);
            d.flat("#f4f4fc", m -> m.box(34, 82, 82, 4, 1));
        } else {
            // Sweet and sour: glossy pieces tumbled with peppers and onion.
            plate(d);
            d.oval("#e8641c", 0, 75, 66, 52, 18);
            double[][] pile = {{44, 60}, {74, 66}, {104, 60}, {60, 48}, {90, 48}};
            for (int i = 0; i < pile.length; i++) {
                chunk(d, "#e0701c", pile[i][0], pile[i][1], 18, 14, i * 4 + 1);
                int k = i;
                d.flat("#ffb468", m -> m.line(pile[k][0] - 8, pile[k][1] - 3, pile[k][0] - 1, pile[k][1] - 7, 3, 1));
            }
            String[] pepper = {"#4cac34", "#f8c828", "#d83024"};
            double[][] bits = {{36, 48}, {74, 38}, {114, 50}, {58, 68}, {92, 68}, {48, 36}, {104, 38}, {122, 68}, {28, 68}};
            for (int i = 0; i < bits.length; i++) {
                double x = bits[i][0];
                double y = bits[i][1];
                d.poly(pepper[i % 3], 1, 0, x - 6, y - 3, x + 3, y - 7, x + 8, y + 1, x - 2, y + 6);
            }
            for (double[] a : new double[][] {{66, 56}, {88, 36}, {112, 70}}) {
                d.tube("#f4ecf4", 0, 4, a[0] - 8, a[1], a[0], a[1] - 10, a[0] + 8, a[1]);
            }
        }
        return d;
    }

    private static final String CRAB = "#d0401c";

    private static void leg(Solid d, double... p) {
        // body end, knee, tip: golden where the shell was peeled, red at the claw.
        Solid one = new Solid(150, 100);
        one.chain(GOLD, 1, 0, p[0], p[1], 6.5, p[2], p[3], 6);
        one.chain(GOLD, 1, 0, p[2], p[3], 6, p[4], p[5], 4.5);
        FriedPlateArt.crumbs(one);
        one.chain(CRAB, 1, 0, p[4], p[5], 4.5, p[4] + (p[4] - p[2]) * 0.35, p[5] + (p[5] - p[3]) * 0.35 + 6, 1.5);
        d.stamp(one, 75, 50, 1, 0);
    }

    /** The spiny shell of the crab, seen from the front, its top at y. */
    private static void carapace(Solid d, double cx, double y) {
        for (int i = -3; i <= 3; i++) {
            d.poly(CRAB, 1, 0, cx + i * 8 - 4, y + 8 + Math.abs(i) * 2, cx + i * 9, y - 3 + Math.abs(i) * 3,
                    cx + i * 8 + 4, y + 8 + Math.abs(i) * 2);
        }
        d.oval(CRAB, 0, cx, y + 21, 30, 18);
    }

    static Solid spiderCrab(int v) {
        Solid d = new Solid(150, 100);
        if (v == 0) {
            // The shell filled with its own meat, baked golden, the fried legs either side.
            plate(d);
            for (int s = -1; s <= 1; s += 2) {
                leg(d, 75 + s * 22, 52, 75 + s * 46, 28, 75 + s * 64, 44);
                leg(d, 75 + s * 26, 62, 75 + s * 52, 48, 75 + s * 66, 66);
                leg(d, 75 + s * 20, 70, 75 + s * 38, 70, 75 + s * 54, 84);
            }
            carapace(d, 75, 40);
            d.oval("#f8c040", 0, 75, 58, 22, 10);
            d.speckle("#fff4b0", "#b8640c", 0.9, m -> m.oval(75, 58, 20, 9, 1));
            for (double[] a : new double[][] {{66, 56}, {78, 60}, {86, 55}}) {
                d.flat("#4c9c30", m -> m.oval(a[0], a[1], 2.4, 2, 1));
            }
            veg(d, Ingredient.LEMON, 75, 86, 0.85);
        } else if (v == 1) {
            // The head set up whole at the back, a heap of fried legs before it.
            plate(d);
            for (int s = -1; s <= 1; s += 2) {
                d.tube(CRAB, 0, 6, 75 + s * 22, 30, 75 + s * 50, 2, 75 + s * 64, 34);
                d.tube(CRAB, 0, 6, 75 + s * 26, 38, 75 + s * 58, 24, 75 + s * 70, 54);
            }
            carapace(d, 75, 10);
            d.dots("#1d1420", 34, 15, "##", "##");
            d.dots("#1d1420", 42, 15, "##", "##");
            leg(d, 28, 76, 62, 58, 104, 66);
            leg(d, 122, 78, 88, 58, 46, 62);
            leg(d, 30, 62, 72, 76, 112, 82);
            leg(d, 118, 64, 80, 80, 38, 84);
            cup(d, "#4a2614", 130, 82);
        } else {
            // Legs split open in their shells on a dark platter, white meat with a golden crust.
            d.round("#34303c", 1, 0, 4, 34, 142, 62, 10);
            for (int i = 0; i < 3; i++) {
                double y = 44 + i * 18;
                d.chain(CRAB, 1, 0, 16, y, 9, 96, y + 2, 8);
                d.chain(CRAB, 1, 0, 96, y + 2, 6, 112, y + 6, 2);
                d.chain("#fbf0e4", 1, 0, 22, y - 1, 4.5, 88, y + 1, 4);
                Solid crust = new Solid(150, 100);
                crust.chain(GOLD, 1, 0, 34, y - 1, 5.5, 74, y, 5.5);
                FriedPlateArt.crumbs(crust);
                d.stamp(crust, 75, 50, 1, 0);
            }
            veg(d, Ingredient.LEMON, 128, 48, 0.9);
            leaf(d, 126, 64, 12, 7);
            cup(d, "#d8a030", 128, 82);
        }
        return d;
    }
}
