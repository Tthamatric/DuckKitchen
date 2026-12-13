package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Ingredient;
import duckkitchen.logic.cooking.Soup;
import duckkitchen.logic.creature.FishSpecies;

/** The fried pieces and the finished sashimi, fried and soup dishes. */
final class DishArt {
    private DishArt() {
    }

    private static Solid crumb(Solid p, String colour) {
        return p.speckle("#ffdc78", "#8c4808", 3, 0.55, 0, 0, p.w, p.h);
    }

    private static Solid blob(Solid p, String colour, double... xyr) {
        return crumb(p.chain(colour, 9, 0.5, xyr), colour);
    }

    /** A whole golden piece, head to the left and tail to the right. */
    static Solid fried(FishSpecies f) {
        if (f == FishSpecies.OCTOPUS) {
            return FriedPlateArt.friedOctopus(0);
        }
        if (f == FishSpecies.CUTTLEFISH) {
            return FriedPlateArt.friedCuttlefish(2);
        }
        Solid p = new Solid(88, 52);
        String c = "#e8a02c";
        switch (f) {
            case SHRIMP -> {
                tail(p, "#d83c1c", 68, 20);
                blob(p, c, 14, 34, 8.8, 32, 32, 11, 52, 28, 9.9, 68, 21, 6);
            }
            case LOBSTER -> {
                // The tail still in its split red shell, the meat battered on top, a wide fan.
                String shell = "#b42418";
                p.chain(shell, 1, 0, 14, 34, 12, 40, 36, 15, 66, 34, 10);
                p.poly(shell, 1, 0, 64, 28, 82, 12, 80, 26, 87, 34, 80, 40, 84, 50, 64, 40);
                for (int x = 18; x < 66; x += 11) {
                    int fx = x;
                    p.flat("#6c140c", m -> m.line(fx, 38, fx + 4, 50, 2, 1));
                }
                Solid meat = new Solid(88, 52);
                meat.chain(c, 1, 0, 16, 25, 9, 38, 23, 13, 62, 27, 8);
                crumb(meat, c);
                p.stamp(meat, 44, 26, 1, 0);
            }
            case SARDINE -> {
                p.poly("#8ca4c0", 1, 0, 62, 23, 70, 22, 77, 15, 87, 9, 83, 18, 79, 26, 83, 34, 87, 43, 77, 37,
                        70, 30, 62, 29);
                p.line("#4c6484", 0.8, 1, 68, 25, 76, 20, 84, 12);
                p.line("#4c6484", 0.8, 1, 68, 27, 76, 32, 84, 40);
                blob(p, c, 9, 28, 5, 30, 27, 12, 52, 26, 9, 68, 26, 4);
            }
            case ANCHOVY, NEEDLEFISH -> {
                for (int i = -1; i <= 1; i++) {
                    blob(p, c, 8, 26 + i * 14, 3, 44, 24 + i * 12, 4.5, 80, 26 + i * 15, 2.5);
                }
            }
            case SEA_BASS -> blob(p, c, 12, 28, 9, 34, 25, 20, 58, 27, 17, 76, 28, 8);
            case FLOUNDER -> blob(p, c, 24, 26, 17, 44, 26, 23, 66, 27, 15);
            case EEL -> {
                blob(p, c, 12, 27, 11, 44, 24, 12, 76, 28, 10);
                for (int x = 26; x < 70; x += 14) {
                    p.line("#5c2c08", 0.6, 2, x, 15, x + 5, 25, x, 36);
                }
            }
            case SQUID -> {
                for (int i = 0; i < 3; i++) {
                    double x = 20 + i * 24;
                    double y = 30 - i % 2 * 8;
                    double cx = x;
                    p.body(c, 6, 0.5, m -> {
                        m.oval(cx, y, 17, 15, 1);
                        m.oval(cx, y, 7, 6, 0);
                    });
                }
                crumb(p, c);
            }
            case OYSTER -> {
                p.poly(c, 1, 0, 6, 30, 14, 16, 26, 14, 36, 6, 52, 12, 68, 8, 74, 20, 86, 28, 76, 38, 78, 46,
                        60, 44, 48, 50, 32, 44, 18, 46, 16, 36);
                crumb(p, c);
                for (double[] a : new double[][] {{28, 28}, {52, 21}, {62, 36}}) {
                    p.chain("#d8ccb0", 1, 0, a[0] - 9, a[1] + 2, 4, a[0], a[1] - 1, 8, a[0] + 9, a[1] + 1, 3);
                    p.flat("#6c645c", m -> m.line(a[0] - 7, a[1] + 6, a[0] + 5, a[1] + 6, 2, 1));
                    p.flat("#fffbe8", m -> m.oval(a[0] - 1, a[1] - 3, 3, 2, 1));
                }
            }
            case BLUE_CRAB -> {
                // Whole, both claws open in front and the legs spread.
                for (int side = -1; side <= 1; side += 2) {
                    for (int i = 0; i < 3; i++) {
                        p.tube(c, 0, 4, 44 + side * 18, 30 + i * 4, 44 + side * 38, 24 + i * 8,
                                44 + side * 40, 36 + i * 7);
                    }
                    p.tube(c, 0, 7, 44 + side * 14, 24, 44 + side * 32, 28, 44 + side * 30, 16);
                    p.chain(c, 1, 0, 44 + side * 30, 18, 6, 44 + side * 28, 11, 8);
                    p.chain("#d8481c", 1, 0, 44 + side * 33, 9, 4, 44 + side * 31, 2, 1.5);
                    p.chain("#d8481c", 1, 0, 44 + side * 23, 8, 3, 44 + side * 19, 2, 1.5);
                }
                Solid body = new Solid(88, 52);
                body.poly(c, 1, 0, 18, 30, 28, 22, 38, 18, 50, 18, 60, 22, 70, 30, 58, 38, 52, 43, 36, 43, 30, 38);
                crumb(body, c);
                p.stamp(body, 44, 26, 1, 0);
                p.dots("#1d1420", 20, 9, "##", "##");
                p.dots("#1d1420", 25, 9, "##", "##");
            }
            case SPIDER_CRAB -> {
                // A long jointed leg with its red tip.
                blob(p, c, 8, 40, 7, 36, 16, 5.5);
                blob(p, c, 36, 16, 6, 66, 32, 4.5);
                p.chain("#d8401c", 1, 0, 66, 32, 4.5, 78, 34, 3, 84, 46, 1.5);
            }
            default -> {
                // A thick cut off a big fish: crumb all round, the cut face showing its flesh.
                String flesh = switch (f) {
                    case SALMON -> "#f4906c";
                    case TUNA -> "#b43c54";
                    case SWORDFISH -> "#f0c4a4";
                    case MACKEREL -> "#d4a898";
                    default -> "#f8f0e0";
                };
                p.round(c, 9, 0.5, 8, 9, 68, 36, 13);
                crumb(p, c);
                p.oval(c, 0.4, 70, 27, 11, 18);
                p.oval(flesh, 0.1, 71, 27, 7, 13);
                p.line("#ffffff", 0.5, 1, 69, 17, 74, 27, 69, 37);
            }
        }
        return p;
    }

    private static void tail(Solid p, String colour, double x, double y) {
        for (int k = -1; k <= 1; k++) {
            p.poly(colour, 3, 0.15, x - 2, y - 3, x + 16, y - 6 + k * 12, x + 18, y + k * 12 + 2, x - 2,
                    y + 3);
        }
    }

    private static void food(Solid d, FishSpecies f, double x, double y, double scale, double turn) {
        d.stamp(fried(f), x, y, scale, turn);
    }

    private static void veg(Solid d, Ingredient in, double x, double y, double scale) {
        d.stamp(VegetableArt.bit(in), x, y, scale, 0);
    }

    private static void dip(Solid d, String sauce, double x, double y) {
        d.sauces.add(sauce);
    }

    private static void shreds(Solid d, String colour, double cx, double cy, double wide) {
        d.oval(colour, 0.7, cx, cy, wide, wide * 0.45);
        for (int i = 0; i < 12; i++) {
            double x = cx - wide + Solid.noise(i, 3) * wide * 1.7;
            double y = cy - wide * 0.35 + Solid.noise(i, 9) * wide * 0.7;
            d.line("#ffffff", 0.55, 1, x, y, x + 5, y - 4, x + 10, y);
        }
    }

    private static void rice(Solid d, double cx, double cy, double rx, double ry) {
        d.oval("#f8f6ea", 0.4, cx, cy, rx, ry);
        d.speckle("#ffffff", "#c8c4ac", 0.8, m -> m.oval(cx, cy, rx - 2, ry - 2, 1));
    }

    private static void whitePlate(Solid d) {
        d.stamp(UtensilArt.plate(), 75, 68, 1.18, 0);
    }

    private static void board(Solid d) {
        d.round("#6c4420", 3, 0.1, 6, 72, 138, 22, 6);
        d.round("#b47c40", 4, 0.12, 6, 54, 138, 34, 6);
        for (int y = 60; y < 86; y += 8) {
            d.line("#7c4c20", 0.4, 1, 9, y, 70, y + 3, 141, y - 1);
        }
    }

    /** A fried dish ready to carry out, 150x100. */
    static Solid dish(FishSpecies f) {
        return plated(f);
    }

    private static Solid plated(FishSpecies f) {
        switch (f) {
            case SEA_BASS:
                return FriedPlateArt.fishChips(0);
            case MACKEREL:
                return FriedPlateArt.mackerel(2);
            case SQUID:
                return FriedPlateArt.squidRings(2);
            case OYSTER:
                return FriedPlateArt.oysterDish(1);
            case LOBSTER:
                return FriedPlateArt.lobsterDish(0);
            case SWORDFISH:
                return HouseDishArt.swordfish(0);
            case GROUPER:
                return HouseDishArt.grouperSalad(0);
            case ANGLERFISH:
                return HouseDishArt.anglerfish(2);
            case SPIDER_CRAB:
                return HouseDishArt.spiderCrab(1);
            default:
        }
        Solid d = new Solid(150, 100);
        switch (f) {
            case ANCHOVY -> {
                board(d);
                for (int i = 0; i < 9; i++) {
                    d.stamp(fried(f), 40 + i * 6.5, 34 + i % 3 * 4, 0.62, -90 + (i - 4) * 9);
                }
                d.poly("#f4ead0", 20, 0.08, 34, 44, 106, 44, 74, 88);
                d.tint("#c8382c", 0.85, m -> m.box(34, 50, 74, 6, 1));
                for (double[] a : new double[][] {{54, 24}, {76, 18}, {90, 30}}) {
                    veg(d, Ingredient.CHILI, a[0], a[1], 0.5);
                }
                dip(d, "#f8e890", 124, 76);
            }
            case SARDINE -> {
                whitePlate(d);
                shreds(d, "#d4e8b4", 40, 66, 22);
                for (int i = 0; i < 4; i++) {
                    food(d, f, 52 + i * 18, 50 + i % 2 * 3, 0.82, -68);
                }
                veg(d, Ingredient.LEMON, 120, 68, 0.9);
                dip(d, "#4a2614", 100, 80);
            }
            case SALMON -> {
                board(d);
                for (int i = 0; i < 4; i++) {
                    food(d, f, 52 + i * 22, 60, 0.6, -64);
                }
                for (int i = 0; i < 3; i++) {
                    veg(d, Ingredient.CUCUMBER, 18 + i * 8, 54 + i * 7, 0.75);
                }
                veg(d, Ingredient.LEMON, 134, 66, 0.8);
                dip(d, "#4a2614", 30, 80);
            }
            case EEL -> {
                board(d);
                for (int i = 0; i < 3; i++) {
                    food(d, f, 44 + i * 31, 58, 0.72, -70);
                    d.line("#2c1004", 0.75, 4, 38 + i * 31, 78, 50 + i * 31, 58, 48 + i * 31, 34);
                }
                for (int i = 0; i < 6; i++) {
                    veg(d, Ingredient.SCALLION, 36 + i * 15, 46 + i % 2 * 20, 0.38);
                }
            }
            case OCTOPUS -> {
                // Six takoyaki balls in a paper boat.
                d.poly("#c89458", 1, 0, 6, 54, 144, 54, 124, 94, 26, 94);
                d.oval("#e8c898", 0, 75, 56, 66, 18);
                d.stamp(FriedPlateArt.friedOctopus(0), 74, 46, 0.9, 0);
                d.stamp(FriedPlateArt.friedOctopus(0), 72, 66, 0.95, 0);
                dip(d, "#c8341c", 134, 86);
            }
            case BARRACUDA -> {
                d.round("#c4ccd8", 5, 0.06, 8, 54, 134, 38, 10);
                for (int i = 0; i < 3; i++) {
                    double x = 36 + i * 38;
                    d.chain("#d8b478", 2, 0.1, x - 12, 88, 1.6, x + 14, 22, 1.6);
                    for (int k = 0; k < 3; k++) {
                        double px = x - 8 + k * 7.5;
                        double py = 74 - k * 17;
                        food(d, f, px, py, 0.34, -20);
                        if (k < 2) {
                            veg(d, Ingredient.ONION, px + 4, py - 9, 0.48);
                        }
                    }
                }
                dip(d, "#4a2614", 134, 82);
            }
            case NEEDLEFISH -> {
                whitePlate(d);
                for (int i = 0; i < 11; i++) {
                    d.stamp(fried(f), 48 + i * 5.4, 34 + i % 3 * 4, 0.65, -90 + (i - 5) * 3);
                }
                d.round("#8c5c2c", 8, 0.1, 46, 48, 60, 34, 5);
                for (int x = 54; x < 104; x += 10) {
                    d.line("#4c2c0c", 0.6, 1, x, 50, x, 66, x, 80);
                }
                d.tint("#3c342c", 0.8, m -> m.box(46, 56, 60, 4, 1));
                dip(d, "#c8341c", 28, 76);
                veg(d, Ingredient.LEMON, 122, 74, 0.9);
            }
            case BLUE_CRAB -> {
                whitePlate(d);
                // One whole crab at full size: shrunk, its claws turn to crumbs.
                food(d, f, 70, 54, 1.1, 0);
                veg(d, Ingredient.LEMON, 126, 74, 0.85);
                dip(d, "#c8341c", 28, 84);
            }
            case CUTTLEFISH -> {
                d.oval("#2c7c2c", 0.15, 72, 70, 68, 26);
                for (int x = 20; x < 130; x += 14) {
                    d.line("#a4d46c", 0.4, 1, x, 48, x + 6, 70, x, 92);
                }
                // four, as many as went into the oil
                for (double[] a : new double[][] {{60, 46}, {96, 52}, {58, 74}, {92, 78}}) {
                    food(d, f, a[0], a[1], 0.55, 0);
                }
                for (int i = 0; i < 3; i++) {
                    veg(d, Ingredient.CUCUMBER, 22 + i * 5, 58 + i * 11, 0.75);
                }
                dip(d, "#c8341c", 126, 80);
            }
            case TUNA -> {
                whitePlate(d);
                shreds(d, "#c4e098", 38, 54, 24);
                for (int i = 0; i < 5; i++) {
                    Solid cut = new Solid(20, 40);
                    cut.round("#e8a02c", 1, 0, 2, 2, 14, 34, 5);
                    crumb(cut, "");
                    cut.flat("#e89cac", m -> m.round(5, 6, 8, 26, 3, 1));
                    cut.flat("#a82c44", m -> m.box(7, 10, 4, 18, 1));
                    d.stamp(cut, 58 + i * 15, 62, 1, 10);
                }
                veg(d, Ingredient.LEMON, 126, 76, 0.85);
                dip(d, "#4a2614", 32, 80);
            }
            case COBIA -> {
                d.round("#241414", 4, 0.06, 6, 22, 138, 72, 9);
                d.round("#a82418", 3, 0.06, 11, 27, 78, 62, 5);
                d.round("#a82418", 3, 0.06, 93, 27, 46, 38, 4);
                d.round("#a82418", 3, 0.06, 93, 68, 46, 21, 4);
                for (int i = 0; i < 3; i++) {
                    food(d, f, 33 + i * 17, 56, 0.58, -80);
                }
                for (int i = 0; i < 3; i++) {
                    veg(d, Ingredient.CUCUMBER, 76, 40 + i * 15, 0.65);
                }
                rice(d, 116, 46, 19, 14);
                d.oval("#c8201c", 0.1, 116, 44, 5, 4);
                for (int i = 0; i < 3; i++) {
                    veg(d, Ingredient.CARROT, 104 + i * 12, 78, 0.55);
                }
            }
            case FLOUNDER -> {
                whitePlate(d);
                for (int i = 0; i < 3; i++) {
                    food(d, f, 74 + (i - 1) * 3, 66 - i * 14, 0.95 - i * 0.12, 0);
                }
                d.oval("#f8f0c0", 0.2, 72, 26, 15, 8);
                d.oval("#f4d840", 0.05, 72, 21, 6, 4);
                for (int i = 0; i < 3; i++) {
                    veg(d, Ingredient.PARSLEY, 24 + i * 7, 68 + i * 5, 0.55);
                }
                veg(d, Ingredient.LEMON, 122, 72, 1);
            }
            default -> {
                // Served plain: three pieces on a plate with a dip.
                whitePlate(d);
                for (int i = 0; i < 3; i++) {
                    food(d, f, 54 + i * 19, 46 + i * 12, 0.75, -24);
                }
                dip(d, "#4a2614", 32, 76);
            }
        }
        return d;
    }

    /** The head or the tail of the fish as it is drawn in the sea, to dress a plate. */
    private static Solid part(FishSpecies f, boolean tail) {
        var image = Sprites.creature(f);
        // The fish picture is five points to a cell.
        int w = (int) image.getWidth() / 5;
        int h = (int) image.getHeight() / 5;
        int from = tail ? w * 3 / 4 : 0;
        int to = tail ? w : w * 2 / 5;
        Solid p = new Solid((to - from) * 2, h * 2);
        for (int x = from; x < to; x++) {
            for (int y = 0; y < h; y++) {
                int argb = image.getPixelReader().getArgb(x * 5 + 2, y * 5 + 2);
                if (argb >>> 24 > 128 && argb != Solid.DARK) {
                    p.g.put(x - from + 1, y + 1, argb);
                }
            }
        }
        return p;
    }

    private static void dress(Solid d) {
        d.stamp(FriedPlateArt.wasabi(0), 126, 78, 0.42, 0);
        d.stamp(FriedPlateArt.ginger(0), 28, 78, 0.45, 0);
    }

    /** A sashimi plate, 150x100. */
    static Solid sashimi(FishSpecies f) {
        Solid d = new Solid(150, 100);
        d.stamp(UtensilArt.plate(), 75, 66, 1.22, 0);
        switch (f) {
            case SQUID -> {
                return RawPlateArt.squid(1);
            }
            case OCTOPUS -> {
                d.stamp(UtensilArt.shiso(), 52, 56, 1.2, -10).stamp(UtensilArt.shiso(), 100, 56, 1.2, 12);
                d.stamp(SeafoodArt.octopusCut(0), 52, 52, 0.75, 0);
                d.stamp(SeafoodArt.octopusCut(0), 90, 66, 0.75, 0);
                dress(d);
            }
            case CUTTLEFISH -> {
                d.stamp(UtensilArt.shiso(), 46, 50, 1.2, -14).stamp(UtensilArt.shiso(), 104, 50, 1.2, 14)
                        .stamp(UtensilArt.shiso(), 76, 44, 1.2, 0);
                for (double[] a : new double[][] {{48, 50}, {101, 49}, {62, 71}, {106, 70}}) {
                    d.stamp(SeafoodArt.cuttlefishCut(0), a[0], a[1], 0.72, 0);
                }
                dress(d);
            }
            case SHRIMP -> {
                d.stamp(UtensilArt.shiso(), 50, 60, 1.1, -10).stamp(UtensilArt.shiso(), 100, 60, 1.1, 12);
                // Peeled with the tail on, as shrimp is served raw.
                for (int i = 0; i < 4; i++) {
                    d.stamp(SeafoodArt.shrimp(1), 46 + i * 19, 60, 0.55, -68);
                }
                dress(d);
            }
            case OYSTER -> {
                for (double[] a : new double[][] {{48, 52}, {100, 52}, {74, 74}}) {
                    d.stamp(SeafoodArt.oyster(0), a[0], a[1], 0.48, 0);
                }
                veg(d, Ingredient.LEMON, 120, 74, 0.9);
            }
            case SEA_URCHIN -> {
                Solid whole = new Solid(112, 68);
                FilletArt.urchin(whole, 56, 36, 1);
                d.stamp(UtensilArt.shiso(), 98, 66, 1.4, 0);
                d.stamp(whole, 54, 54, 0.78, 0);
                d.stamp(FilletArt.slice(f), 100, 64, 0.8, -10);
            }
            case PUFFERFISH -> {
                for (int i = 0; i < 12; i++) {
                    double a = i * Math.PI / 6;
                    d.stamp(FilletArt.slice(f), 75 + Math.cos(a) * 32, 60 + Math.sin(a) * 17, 0.46,
                            Math.toDegrees(a));
                }
                d.stamp(UtensilArt.shiso(), 75, 60, 0.7, 0);
                veg(d, Ingredient.SCALLION, 75, 58, 0.6);
            }
            case LOBSTER -> {
                return RawPlateArt.lobster(2);
            }
            default -> {
                shreds(d, "#d8e8d0", 75, 48, 40);
                d.stamp(UtensilArt.shiso(), 50, 48, 1.1, -18).stamp(UtensilArt.shiso(), 100, 48, 1.1, 18);
                for (int i = 0; i < 3; i++) {
                    d.stamp(FilletArt.slice(f), 56 + i * 19, 52, 0.58, -68);
                }
                for (int i = 0; i < 4; i++) {
                    d.stamp(FilletArt.slice(f), 46 + i * 19, 72, 0.62, -68);
                }
                veg(d, Ingredient.LEMON, 124, 54, 0.8);
                dress(d);
            }
        }
        return d;
    }

    /** A bowl or pot of soup, 150x100. */
    static Solid soup(Soup soup, FishSpecies f) {
        return pot(soup, f);
    }

    private static Solid pot(Soup soup, FishSpecies f) {
        Solid d = new Solid(150, 100);
        String body = switch (soup) {
            case TOM_YUM, CLEAR -> "#e4ecf4";
            case KAENG_SOM -> "#dce4f4";
            case MISO -> "#5c2424";
            case CREAM -> "#d89448";
            case SOY_HOTPOT -> "#5c6470";
            case MAEUNTANG -> "#443c38";
            case HERBAL -> "#bc704c";
            case SESAME -> "#e8dcc8";
        };
        String broth = switch (soup) {
            case TOM_YUM -> "#e8682c";
            case KAENG_SOM -> "#f0a01c";
            case MISO -> "#d4a050";
            case CLEAR -> "#cce0b4";
            case CREAM -> "#f8ecc0";
            case SOY_HOTPOT -> "#98582c";
            case MAEUNTANG -> "#c8281c";
            case HERBAL -> "#8c5424";
            case SESAME -> "#ecd8a0";
        };
        d.round(soup == Soup.MAEUNTANG ? "#a83424" : "#8c5c30", 4, 0.12, 18, 85, 114, 13, 5);
        if (soup == Soup.SOY_HOTPOT || soup == Soup.MAEUNTANG || soup == Soup.TOM_YUM) {
            d.chain(body, 4, 0.08, 4, 48, 5, 20, 48, 6).chain(body, 4, 0.08, 130, 48, 6, 146, 48, 5);
        }
        d.poly(body, 26, 0.08, 12, 46, 138, 46, 128, 74, 108, 90, 42, 90, 22, 74);
        if (soup == Soup.CLEAR || soup == Soup.KAENG_SOM) {
            d.line("#2c5cac", 0.85, 3, 18, 66, 75, 88, 132, 66);
        } else if (soup == Soup.CREAM || soup == Soup.HERBAL) {
            for (int x = 34; x < 124; x += 16) {
                d.line("#fff0c8", 0.35, 2, x, 64, x - 4, 76, x - 8, 86);
            }
        }
        d.oval(body, 0.05, 75, 44, 65, 27);
        d.oval(broth, 0.07, 75, 45, 56, 20);
        d.line("#ffffff", 0.45, 1, 32, 40, 48, 30, 72, 28);
        for (int i = 0; i < 3; i++) {
            double x = 48 + i * 27;
            double y = 42 + i % 2 * 9;
            d.stamp(f == FishSpecies.SQUID ? SeafoodArt.squidCut(0) : FilletArt.slice(f), x, y,
                    f == FishSpecies.SQUID ? 0.4 : 0.55, i == 1 ? 6 : -10);
            // The lower edge sits under the broth.
            d.tint(broth, 0.6, m -> m.oval(x, y + 11, 19, 5, 1));
        }
        double[][] spots = {{32, 46}, {62, 33}, {90, 34}, {118, 45}, {58, 58}, {96, 57}, {76, 59},
            {104, 40}};
        var in = soup.getIngredients();
        for (int i = 0; i < spots.length; i++) {
            veg(d, in.get(i % in.size()), spots[i][0], spots[i][1], 0.5);
        }
        return d;
    }
}
