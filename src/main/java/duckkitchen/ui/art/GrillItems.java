package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import javafx.scene.image.Image;

/** What lies on the grate: the very item the finished plate shows, raw, grilled or burnt. */
final class GrillItems {
    private GrillItems() {
    }

    static String raw(FishSpecies f) {
        return switch (f) {
            case OCTOPUS -> "#e8b8c8";
            case SQUID -> "#f2e4e4";
            case SHRIMP -> "#d8d0c8";
            case LOBSTER -> "#5c6c88";
            case BLUE_CRAB -> "#5a7ca8";
            case EEL -> "#a89c84";
            case MACKEREL -> "#8ca4b0";
            case SALMON -> "#f27a3a";
            case SEA_BASS -> "#e8dcc0";
            case TUNA -> "#a81e34";
            case SWORDFISH -> "#eeb49c";
            default -> "#eed6cc";
        };
    }

    static Solid oyster(String meat, String frill) {
        Solid o = new Solid(46, 38);
        o.stamp(GrillParts.shell("#7c7468"), 23, 19, 1.1, 0);
        o.flat(meat, m -> m.oval(23, 20, 12, 7, 1));
        o.flat(frill, m -> m.oval(20, 18, 6, 2.2, 1));
        return o;
    }

    static Solid item(FishSpecies f) {
        switch (f) {
            case OCTOPUS:
                return GrillParts.tentacle(0);
            case SQUID:
                return GrillParts.squidTop();
            case SHRIMP:
                return GrillParts.peeled();
            case LOBSTER:
                return GrillParts.lobsterBase();
            case BLUE_CRAB: {
                Solid c = new Solid(140, 84);
                GrillParts.crabLegs(c, 70, 52, "#b8421a", "#e26a30", 0);
                c.poly("#e26a30", 1, 0.1, 2, 54, 24, 36, 48, 30, 70, 28, 92, 30, 116, 36, 138, 54, 116, 68, 92, 74, 70, 76, 48, 74, 24, 68);
                c.tint("#f4a060", 0.5, m -> m.oval(70, 31, 40, 2.5, 1));
                return c;
            }
            case EEL: {
                Solid e = new Solid(40, 52);
                e.poly("#7a3612", 5, 0.3, 2, 44, 10, 6, 34, 4, 30, 46);
                e.tint("#7c8896", 0.7, m -> m.line(4, 46, 30, 46, 1, 1));
                return e;
            }
            case MACKEREL: {
                Solid s = new Solid(98, 44);
                s.poly("#e8d0a0", 3, 0.2, 4, 24, 8, 12, 24, 7, 52, 8, 76, 14, 94, 22, 92, 28, 70, 36, 44, 40, 20, 40, 6, 34);
                s.poly("#c8b48c", 5, 0.25, GrillParts.WEDGE);
                s.tint("#6c5238", 0.6, m -> {
                    for (int x = 14; x < 84; x += 7) {
                        m.line(x, 8, x + 4, 22, 2, 1);
                    }
                });
                s.tint("#f0e4cc", 0.7, m -> m.line(10, 31, 80, 26, 2, 1));
                return s;
            }
            case SALMON: {
                Solid s = new Solid(116, 64);
                s.poly("#b8481c", 4, 0.1, 4, 34, 12, 18, 38, 8, 76, 8, 102, 16, 112, 34, 100, 50, 72, 58, 40, 58, 16, 50);
                s.poly("#f0864c", 7, 0.2, 2, 30, 10, 14, 36, 4, 76, 4, 104, 12, 114, 30, 102, 44, 74, 52, 40, 52, 14, 44);
                s.tint("#fbe8d0", 0.75, m -> {
                    m.line(10, 22, 44, 12, 1, 1);
                    m.line(14, 34, 66, 20, 1, 1);
                    m.line(30, 44, 96, 26, 1, 1);
                });
                return s;
            }
            case SEA_BASS: {
                Solid s = new Solid(98, 46);
                s.poly("#8c6c30", 3, 0.2, 4, 26, 8, 14, 24, 9, 52, 10, 76, 16, 94, 24, 92, 30, 70, 38, 44, 42, 20, 42, 6, 36);
                s.poly("#f2ead2", 6, 0.25, GrillParts.WEDGE);
                s.tint("#d8a050", 0.4, m -> m.oval(48, 12, 34, 3, 1));
                return s;
            }
            case TUNA: {
                Solid s = new Solid(112, 34);
                s.flat("#c89850", m -> m.line(2, 18, 110, 18, 2, 1));
                for (int q = 0; q < 4; q++) {
                    s.stamp(GrillParts.piece(0), 16 + q * 26, 15, 0.95, 0);
                }
                return s;
            }
            case SWORDFISH:
                return GrillParts.slab();
            default:
                return null;
        }
    }

    static double fit(FishSpecies f) {
        return switch (f) {
            case OCTOPUS -> 0.9;
            case SQUID -> 0.95;
            case SHRIMP -> 1.5;
            case LOBSTER -> 0.72;
            case BLUE_CRAB -> 0.78;
            case EEL -> 1.3;
            case MACKEREL -> 1.05;
            case SALMON -> 0.92;
            case SEA_BASS -> 1.05;
            case TUNA -> 1.0;
            case SWORDFISH -> 0.9;
            default -> 1;
        };
    }

    /**
     * One thing on the grate.
     *
     * @param tone 0 raw, 1 grilled right, 2 burnt
     * @return a picture 280 points wide
     */
    static Image piece(FishSpecies f, int tone) {
        Solid s;
        if (f == FishSpecies.OYSTER) {
            s = oyster(tone == 0 ? "#e8dcc8" : tone == 1 ? "#e8b868" : "#3c2818", tone == 0 ? "#fff8e8" : tone == 1 ? "#f8dc98" : "#1c1008");
        } else {
            s = item(f);
            if (tone == 0) {
                GrillParts.recolor(s, raw(f), 0.7);
            } else if (tone == 2) {
                GrillParts.recolor(s, "#2c1c14", 0.88);
            }
            if (tone > 0 && f != FishSpecies.TUNA && f != FishSpecies.SHRIMP) {
                GrillParts.bars(s, tone == 1 ? "#3a1406" : "#120a06", s.w * 0.25, s.w * 0.8, 6, s.h - 6, 12, 1);
            }
        }
        Solid cv = new Solid(112, 68);
        cv.stamp(s, 56, 34, f == FishSpecies.OYSTER ? 2.0 : fit(f), 0);
        return cv.sprite(56, 34, 0);
    }
}
