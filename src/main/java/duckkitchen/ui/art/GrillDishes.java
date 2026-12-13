package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Ingredient;
import duckkitchen.logic.creature.FishSpecies;
import java.util.function.IntPredicate;

/**
 * The finished grilled plates, painted one layer at a time in the order of the plan: a plate that
 * is half put together is the finished plate with the rest left off, so what the player sets down
 * is always what the finished dish shows.
 */
final class GrillDishes {
    private GrillDishes() {
    }

    /**
     * @param show which layers to paint, or null for the whole plate
     * @return the plate, 150 x 100
     */
    static Solid draw(FishSpecies f, IntPredicate show) {
        Solid d = new Solid(150, 100);
        d.show = show;
        switch (f) {
            case ANCHOVY -> anchovy(d);
            case SARDINE -> sardine(d);
            case MACKEREL -> mackerel(d);
            case SALMON -> salmon(d);
            case EEL -> eel(d);
            case SEA_BASS -> seaBass(d);
            case GROUPER -> grouper(d);
            case SQUID -> squid(d);
            case OCTOPUS -> octopus(d);
            case SHRIMP -> shrimp(d);
            case LOBSTER -> lobster(d);
            case BLUE_CRAB -> crab(d);
            case OYSTER -> oyster(d);
            case TUNA -> tuna(d);
            case SWORDFISH -> swordfish(d);
            case TRIGGERFISH -> triggerfish(d);
            default -> throw new IllegalArgumentException(f + " is not grilled");
        }
        return d;
    }

    private static void anchovy(Solid d) {
        GrillParts.tray(d);
        d.at(1).stamp(GrillParts.anch(), 66, 55, 1.0, 0).stamp(GrillParts.anch(), 82, 76, 1.0, 0);
        GrillParts.pile(d.at(2), 75, 64, "#ffffff", 40, 30);
        GrillParts.garnish(d.at(3), 124, 52, 1);
    }

    private static void sardine(Solid d) {
        GrillParts.plate(d);
        d.at(1).stamp(GrillParts.sard(), 66, 48, 0.85, -1).stamp(GrillParts.sard(), 72, 66, 0.85, 1);
        GrillParts.garnish(d.at(2), 122, 78, 1);
        GrillParts.dip(d, 24, 80, "#e8c040");
    }

    private static void mackerel(Solid d) {
        GrillParts.plate(d);
        Solid s = d.sub(98, 44);
        s.at(1);
        s.poly("#e8d0a0", 3, 0.2, 4, 24, 8, 12, 24, 7, 52, 8, 76, 14, 94, 22, 92, 28, 70, 36, 44, 40, 20, 40, 6, 34);
        s.poly("#c8b48c", 5, 0.25, GrillParts.WEDGE);
        s.tint("#6c5238", 0.6, m -> {
            for (int x = 14; x < 84; x += 7) {
                m.line(x, 8, x + 4, 22, 2, 1);
                m.line(x + 3, 20, x + 8, 32, 1, 1);
            }
        });
        s.tint("#f0e4cc", 0.7, m -> m.line(10, 31, 80, 26, 2, 1));
        s.at(2).tint("#c8884c", 0.75, m -> m.round(34, 4, 62, 34, 10, 1));
        s.tint("#f0c878", 0.55, m -> m.oval(60, 14, 20, 3, 1));
        GrillParts.bars(s.at(1), "#3a1406", 30, 90, 6, 36, 16, 1);
        d.at(1).tint("#9c6c34", 0.5, m -> m.oval(75, 68, 48, 12, 1));
        d.at(-1).stamp(s, 72, 52, 1.22, 0);
        d.at(3).stamp(VegetableArt.bit(Ingredient.GINGER), 116, 84, 0.62, 0);
        d.stamp(VegetableArt.bit(Ingredient.GINGER), 128, 88, 0.55, 0);
        GrillParts.garnish(d.at(4), 24, 86, -1);
    }

    private static void salmon(Solid d) {
        GrillParts.plate(d);
        d.at(1);
        for (int k = 0; k < 3; k++) { // asparagus, half hidden under the steak
            d.tube("#58a838", 0, 3, 74, 84 + k * 3, 104, 80 + k * 3, 132, 74 + k * 3);
            d.flat("#9ae068", m -> m.oval(131, 74, 1.4, 1.2, 1));
        }
        Solid s = d.sub(116, 64);
        s.at(1);
        s.poly("#b8481c", 4, 0.1, 4, 34, 12, 18, 38, 8, 76, 8, 102, 16, 112, 34, 100, 50, 72, 58, 40, 58, 16, 50);
        s.poly("#f0864c", 7, 0.2, 2, 30, 10, 14, 36, 4, 76, 4, 104, 12, 114, 30, 102, 44, 74, 52, 40, 52, 14, 44);
        s.at(2).tint("#a8501c", 0.55, m -> m.oval(58, 28, 48, 22, 1));
        s.at(1).tint("#fbe8d0", 0.75, m -> {
            m.line(10, 22, 44, 12, 1, 1);
            m.line(14, 34, 66, 20, 1, 1);
            m.line(30, 44, 96, 26, 1, 1);
            m.line(56, 14, 94, 14, 1, 1);
        });
        s.tint("#ffd070", 0.4, m -> m.oval(60, 20, 30, 6, 1));
        GrillParts.bars(s, "#4a1c08", 8, 100, 6, 48, 14, 2);
        GrillParts.sesame(s.at(3), 58, 28, 38, 12, 18);
        d.at(-1).stamp(s, 75, 60, 1.0, 0);
        GrillParts.wheel(d.at(4), 22, 80, 9);
        GrillParts.sprig(d, 112, 44, 28, -30);
    }

    private static void eel(Solid d) {
        d.round("#2c0c10", 4, 0.06, 6, 24, 138, 68, 8);
        d.round("#b8281c", 3, 0.06, 12, 30, 126, 56, 6);
        d.oval("#f8f6ea", 0.4, 75, 60, 56, 24);
        d.speckle("#ffffff", "#c8c4ac", 0.8, m -> m.oval(75, 60, 54, 22, 1));
        Solid e = d.sub(124, 52);
        e.at(1);
        for (int k = 0; k < 3; k++) {
            double ox = 4 + k * 38;
            e.poly("#7a3612", 5, 0.3, ox + 2, 44, ox + 10, 6, ox + 34, 4, ox + 30, 46);
        }
        e.at(2).tint("#2c0c04", 0.4, m -> m.round(0, 0, 124, 52, 2, 1)); // the sauce darkens it
        e.tint("#e8a040", 0.55, m -> {
            for (int k = 0; k < 3; k++) {
                m.line(14 + k * 38, 12, 34 + k * 38, 11, 1, 1);
                m.line(12 + k * 38, 22, 30 + k * 38, 20, 1, 1);
            }
        });
        e.tint("#fff0b0", 0.6, m -> {
            for (int k = 0; k < 3; k++) {
                m.line(18 + k * 38, 9, 30 + k * 38, 9, 1, 1);
            }
        });
        GrillParts.sesame(e, 62, 24, 52, 12, 26);
        e.at(1).tint("#241008", 0.6, m -> {
            for (int k = 0; k < 3; k++) {
                m.line(10 + k * 38, 32, 28 + k * 38, 24, 1, 1);
                m.line(10 + k * 38, 42, 28 + k * 38, 34, 1, 1);
            }
        });
        e.tint("#7c8896", 0.7, m -> m.line(6, 46, 120, 46, 1, 1)); // the skin edge
        d.at(-1).stamp(e, 72, 58, 1.0, -3);
        d.at(3);
        for (int k = 0; k < 8; k++) { // sansho and scallion
            double x = 24 + Solid.noise(k, 44) * 100;
            d.flat("#3c9c30", m -> m.oval(x, 40 + (x % 5), 1.2, 1.2, 1));
        }
        GrillParts.rings(d, 24, 36, 14);
        d.oval("#f4f0e8", 0.1, 126, 82, 11, 6);
        d.flat("#f0c0a0", m -> m.oval(126, 81, 8, 3, 1));
    }

    private static void seaBass(Solid d) {
        GrillParts.plate(d);
        d.at(2).oval("#b8d858", 0.2, 75, 74, 26, 4);
        Solid s = d.sub(98, 46);
        s.at(1);
        s.poly("#8c6c30", 3, 0.2, 4, 26, 8, 14, 24, 9, 52, 10, 76, 16, 94, 24, 92, 30, 70, 38, 44, 42, 20, 42, 6, 36);
        s.poly("#f2ead2", 6, 0.25, GrillParts.WEDGE);
        s.tint("#d8a050", 0.4, m -> m.oval(48, 12, 34, 3, 1));
        s.tint("#d8c8a0", 0.7, m -> {
            m.line(14, 16, 44, 14, 1, 1);
            m.line(16, 26, 60, 22, 1, 1);
        });
        GrillParts.bars(s, "#5a3010", 14, 84, 8, 34, 15, 1);
        s.at(2).tint("#c0dc58", 0.75, m -> m.oval(48, 19, 26, 13, 1));
        s.tint("#effab0", 0.7, m -> {
            m.line(32, 13, 60, 11, 1, 1);
            m.line(36, 24, 64, 22, 1, 1);
        });
        for (int k = 0; k < 14; k++) {
            double x = 30 + Solid.noise(k, 91) * 36;
            double y = 10 + Solid.noise(k, 92) * 18;
            int kind = k % 5;
            s.at(kind < 3 ? 3 : 2).flat(kind < 3 ? "#e02818" : kind == 3 ? "#f8f0c8" : "#3c9c30",
                    m -> m.oval(x, y, 2.2, 1.5, 1));
        }
        d.at(-1).stamp(s, 74, 58, 1.3, 0);
        GrillParts.chili(d.at(3), 28, 84, -10);
        GrillParts.chili(d, 112, 88, 8);
        GrillParts.garnish(d.at(4), 124, 82, 1);
    }

    private static void grouper(Solid d) {
        GrillParts.plate(d);
        GrillParts.foil(d.at(1));
        Solid f = GrillParts.fish(true);
        d.at(2).stamp(f, 75, 56, 1.18, 0);
        d.at(3).stamp(GrillParts.sleeve(f, 0.36, 0.74, false), 75, 56, 1.18, 0);
        GrillParts.garnish(d.at(4), 126, 88, 1);
    }

    private static void squid(Solid d) {
        d.oval("#34303c", 0, 75, 64, 70, 28);
        d.oval("#f4f0ea", 0, 75, 62, 62, 23);
        d.at(2).oval("#b81808", 0.2, 75, 64, 58, 21);
        d.at(1).stamp(GrillParts.squidTop(), 76, 60, 1.0, 0);
        d.at(2).oval("#b81808", 0.2, 72, 70, 40, 6);
        d.tint("#c01808", 0.7, m -> m.oval(76, 64, 34, 5, 1));
        d.at(3);
        for (int k = 0; k < 16; k++) {
            double x = 26 + Solid.noise(k, 2) * 100;
            double y = 54 + Solid.noise(k, 7) * 26;
            d.flat("#ffb838", m -> m.oval(x, y, 1.1, 0.9, 1));
        }
        GrillParts.chili(d, 30, 76, -12);
        GrillParts.rings(d.at(4), 100, 82, 5);
    }

    private static void octopus(Solid d) {
        GrillParts.plate(d);
        for (int k = 0; k < 3; k++) {
            d.at(1).stamp(GrillParts.tentacle(0), 74, 46 + k * 17, 0.88, -5 + k * 5);
            d.at(2).stamp(GrillParts.tentacle(0.6), 74, 46 + k * 17, 0.88, -5 + k * 5);
        }
        GrillParts.sesame(d.at(2), 74, 62, 40, 20, 24);
        GrillParts.garnish(d.at(3), 126, 84, 1);
    }

    private static void shrimp(Solid d) {
        GrillParts.tray(d);
        Solid plain = GrillParts.peeled();
        Solid butter = GrillParts.peeled();
        butter.tint("#f8dc50", 0.5, m -> m.oval(28, 22, 24, 14, 1));
        butter.tint("#fff4a0", 0.6, m -> m.oval(22, 16, 8, 3, 1));
        for (int k = 0; k < 3; k++) {
            d.at(1).stamp(plain, 35 + k * 40, 64, 0.95, 0);
            d.at(2).stamp(butter, 35 + k * 40, 64, 0.95, 0);
        }
        GrillParts.dip(d.at(2), 22, 80, "#f8d838");
        GrillParts.garnish(d.at(3), 124, 80, 1);
    }

    private static void lobster(Solid d) {
        GrillParts.slate(d);
        Solid l = GrillParts.lobsterBase(d.show);
        double cy = 40;
        l.at(1);
        for (int k = 0; k < 16; k++) { // the broken shell along both edges
            double x = 34 + k * 6.4;
            double w = k < 8 ? 7 : 4;
            l.flat("#7c1008", m -> m.oval(x, cy - w - 2, 3.4, 2.2, 1));
            l.flat("#7c1008", m -> m.oval(x, cy + w + 2, 3.4, 2.2, 1));
        }
        l.chain("#f8ecd8", 1, 0.3, 34, cy, 7, 76, cy, 9, 108, cy, 5);
        l.tint("#e8c898", 0.6, m -> m.line(36, cy + 4, 104, cy + 3, 1, 1));
        l.tint("#d8b078", 0.7, m -> {
            for (int x = 44; x < 104; x += 10) {
                m.line(x, cy - 5, x + 3, cy + 5, 1, 1);
            }
        });
        l.at(2);
        for (int k = 0; k < 7; k++) {
            double x = 38 + k * (66.0 / 7);
            GrillParts.cheese(l, x + 4, cy + (k % 2 == 0 ? -1 : 1), 9, 5.5);
        }
        l.flat("#58b440", m -> m.oval(60, cy - 2, 1.8, 1.2, 1));
        l.flat("#58b440", m -> m.oval(92, cy + 2, 1.8, 1.2, 1));
        d.at(-1).stamp(l, 74, 52, 0.94, 0);
        GrillParts.garnish(d.at(3), 128, 88, 1);
    }

    private static void crab(Solid d) {
        GrillParts.plate(d);
        Solid c = d.sub(140, 84);
        String shell = "#e26a30";
        double cx = 70;
        double cy = 52;
        c.at(1);
        GrillParts.crabLegs(c, cx, cy, "#b8421a", shell, 0);
        c.poly(shell, 1, 0.1, 2, 54, 24, 36, 48, 30, cx, 28, 92, 30, 116, 36, 138, 54, 116, 68, 92, 74, cx, 76, 48, 74, 24, 68);
        c.tint("#f4a060", 0.5, m -> m.oval(cx, 31, 40, 2.5, 1));
        // the top shell is lifted off: an open dish of pale meat and roe for the curry to fill
        c.oval("#8c4c10", 0.1, cx, cy, 42, 18);
        c.oval("#f2dcc0", 0.3, cx, cy, 40, 16);
        c.tint("#d8a47c", 0.6, m -> m.oval(cx, cy + 9, 34, 5, 1));
        c.tint("#e8883c", 0.6, m -> m.oval(cx - 12, cy - 2, 9, 4, 1));
        c.at(2);
        c.oval("#e89a1c", 0.3, cx, cy, 40, 16);
        c.tint("#c8641c", 0.7, m -> {
            m.line(cx - 30, cy + 8, cx - 4, cy - 10, 1, 1);
            m.line(cx + 6, cy + 10, cx + 30, cy - 4, 1, 1);
        });
        c.tint("#fff0c0", 0.8, m -> m.line(cx - 20, cy - 8, cx + 10, cy - 11, 1, 1));
        double[][] at = {{-24, -4}, {-9, -8}, {8, -6}, {24, -2}, {-17, 6}, {0, 4}, {16, 7}};
        int n = 0;
        for (double[] a : at) {
            GrillParts.chunk(c, cx + a[0], cy + a[1], 1.15, n++);
        }
        c.chain("#e26a30", 1, 0.1, cx + 14, cy - 8, 3.4, cx + 34, cy - 24, 3);
        c.flat("#fbf2e4", m -> m.oval(cx + 34, cy - 24, 2, 1.4, 1));
        for (int k = 0; k < 4; k++) {
            double x = cx - 26 + k * 17;
            c.flat("#e02818", m -> m.oval(x, cy + 11, 1.8, 1.2, 1));
            c.flat("#3c9c30", m -> m.oval(x + 7, cy - 12, 2.2, 1.3, 1));
        }
        d.at(-1).stamp(c, 76, 56, 0.98, 0);
    }

    private static void oyster(Solid d) {
        d.round("#8c9098", 4, 0.06, 6, 36, 138, 56, 10);
        d.round("#c8ccd4", 3, 0.05, 11, 41, 128, 46, 8);
        d.speckle("#ffffff", "#9498a0", 0.9, m -> m.round(11, 41, 128, 46, 8, 1));
        double[][] spots = {{36, 64}, {75, 58}, {114, 64}};
        for (double[] a : spots) {
            d.at(1).stamp(GrillParts.shell("#7c7468"), a[0], a[1], 1.15, 0);
        }
        d.at(2);
        for (double[] a : spots) {
            GrillParts.cheese(d, a[0], a[1] - 1, 12, 7);
            GrillParts.garlic(d, a[0] - 4, a[1] + 1);
            d.flat("#58b440", m -> m.oval(a[0] + 4, a[1] - 2, 1.6, 1.2, 1));
        }
        GrillParts.lime(d.at(3), 124, 90, 0);
    }

    private static void tuna(Solid d) {
        GrillParts.bigBoard(d);
        int[] a = {0, 5, 0, 1, 0, 3, 0, 2};
        int[] b = {1, 0, 5, 0, 4, 0, 3, 0};
        Solid sauced = GrillParts.skewerPiece(0);
        sauced.tint("#2a0c04", 0.6, m -> m.round(2, 4, 26, 22, 6, 1));
        sauced.tint("#7c3c18", 0.6, m -> m.oval(12, 10, 8, 3, 1));
        for (int k = 0; k < 3; k++) {
            Solid s = d.sub(150, 100);
            int[] order = k == 1 ? b : a;
            s.at(1).flat("#c89850", m -> m.line(2, 54, 148, 54, 2, 1));
            for (int q = 0; q < 7; q++) {
                int kind = order[q % order.length];
                s.at(kind == 0 ? 1 : kind == 1 ? 3 : 4).stamp(GrillParts.skewerPiece(kind), 14 + q * 20, 50, 0.74, 0);
                if (kind == 0) {
                    s.at(2).stamp(sauced, 14 + q * 20, 50, 0.74, 0);
                }
            }
            d.at(-1).stamp(s, 75, 50 + (k - 1) * 17 + 12, 1.0, (k - 1) * 5);
        }
    }

    private static void swordfish(Solid d) {
        GrillParts.plate(d);
        d.at(1).stamp(GrillParts.bill(), 75, 46, 1.0, -8).stamp(GrillParts.slab(), 70, 64, 0.92, 0);
        d.round("#fce878", 1, 0, 62, 54, 14, 7, 3);
        d.at(2);
        for (int k = 0; k < 40; k++) {
            double x = 34 + Solid.noise(k, 3) * 74;
            double y = 48 + Solid.noise(k, 6) * 30;
            d.flat("#16100c", m -> m.oval(x, y, 1.7, 1.7, 1));
        }
        d.at(3).stamp(VegetableArt.bit(Ingredient.TOMATO), 22, 84, 0.8, 0);
        GrillParts.garnish(d.at(4), 126, 84, 1);
    }

    private static void triggerfish(Solid d) {
        GrillParts.basket(d);
        Solid f = GrillParts.cooked(Sprites.creature(FishSpecies.TRIGGERFISH), "#c4a060", 0.4);
        d.at(1).stamp(f, 75, 62, 1.0, 0);
        d.at(2).tint("#d82818", 0.4, m -> m.oval(78, 62, 36, 13, 1));
        for (int k = 0; k < 30; k++) {
            double x = 40 + Solid.noise(k, 9) * 70;
            double y = 48 + Solid.noise(k, 1) * 28;
            d.flat(k % 3 == 0 ? "#fff0e0" : "#e82818", m -> m.oval(x, y, 1.3, 1.0, 1));
        }
        d.at(3);
        for (int k = 0; k < 9; k++) {
            double x = 52 + k * 7;
            double y = 56 + (k % 3) * 5;
            d.flat(k % 2 == 0 ? "#e02818" : "#58b440", m -> m.oval(x, y, 2.6, 1.8, 1));
            d.flat("#ffe0a0", m -> m.oval(x, y, 1.1, 0.7, 1));
        }
        GrillParts.chili(d, 118, 86, -10);
        GrillParts.chili(d, 30, 84, 12);
    }
}
