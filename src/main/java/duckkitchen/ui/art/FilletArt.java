package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;

/** The creature on the cutting board, and one slice of it. */
final class FilletArt {
    private FilletArt() {
    }

    /** Flesh, fat lines, skin, and how it is marked: 0 marbled, 1 silver skinned, 2 white. */
    private record Loin(String meat, String line, String skin, int kind, int thick) {
    }

    private static Loin loin(FishSpecies f) {
        return switch (f) {
            case SALMON -> new Loin("#f27a3a", "#ffe9d6", "#7a8c9c", 0, 40);
            case TUNA -> new Loin("#a81e34", "#ee98a0", "#2c3c64", 0, 44);
            case SARDINE -> new Loin("#cc6c68", "#f4c4bc", "#aac4dc", 1, 30);
            case ANCHOVY -> new Loin("#d89c8c", "#f8d4c8", "#9ab8d0", 1, 20);
            case MACKEREL -> new Loin("#c48478", "#f0ccc0", "#3c7c8c", 1, 34);
            case SEA_BASS -> new Loin("#eed6cc", "#ffffff", "#7c8c54", 2, 36);
            case EEL -> new Loin("#e8dcb8", "#fffbe8", "#4c4c28", 2, 28);
            case BARRACUDA -> new Loin("#e4ccc2", "#ffffff", "#8c9cb0", 2, 28);
            case NEEDLEFISH -> new Loin("#dce4d8", "#ffffff", "#2c9c88", 1, 20);
            case SWORDFISH -> new Loin("#eeb49c", "#fff0e4", "#34405c", 2, 46);
            case GROUPER -> new Loin("#f0e0d4", "#ffffff", "#7c5434", 2, 42);
            case COBIA -> new Loin("#eedcc0", "#fff8ec", "#3c3450", 2, 40);
            case FLOUNDER -> new Loin("#e4e8dc", "#ffffff", "#8c6c44", 2, 26);
            case PUFFERFISH -> new Loin("#d4e4ec", "#ffffff", "#c8b878", 2, 30);
            case ANGLERFISH -> new Loin("#e8bcb8", "#ffe8e4", "#44305c", 2, 40);
            case SUNFISH -> new Loin("#ecdcd8", "#ffffff", "#8a9aaa", 2, 40);
            case JELLYFISH -> new Loin("#e8d4e0", "#ffffff", "#b890b8", 2, 22);
            case TRIGGERFISH -> new Loin("#eedfc8", "#ffffff", "#5a8a4a", 2, 32);
            default -> null;
        };
    }

    static Solid board(FishSpecies f) {
        Solid p = new Solid(112, 68);
        Loin l = loin(f);
        if (l != null) {
            loinBoard(p, f, l);
        } else {
            switch (f) {
                case SQUID -> squid(p, "#f2e4e4", "#c8607c", false);
                case CUTTLEFISH -> squid(p, "#f0e8f2", "#7c5c8c", true);
                case OCTOPUS -> octopus(p);
                case SHRIMP -> shrimp(p, 56, 34, 1.0);
                case LOBSTER -> lobster(p);
                case BLUE_CRAB -> crab(p, "#3c68a8", "#e8e0d4", false);
                case SPIDER_CRAB -> crab(p, "#cc4c2c", "#f4dcc8", true);
                case OYSTER -> oyster(p, 56, 34, 1.0);
                case SEA_URCHIN -> urchin(p, 56, 36, 1.0);
                case SEAHORSE -> seahorse(p);
                default -> throw new IllegalArgumentException(f + " is not cooked");
            }
        }
        return p;
    }

    /** The long block of fillet, skin side down. */
    private static void loinBoard(Solid p, FishSpecies f, Loin l) {
        double half = l.thick() / 2.0;
        double top = 32 - half;
        double low = 32 + half;
        p.poly(l.meat(), Math.min(12, half * 0.7), 0.10,
                7, top + half * 0.5, 22, top + 2, 40, top, 74, top, 96, top + 3, 107, top + half * 0.6,
                103, low - 3, 88, low, 54, low + 2, 28, low, 12, low - 5);
        int n = l.kind() == 0 ? 8 : 7;
        for (int i = 0; i < n; i++) {
            double x = 16 + i * 88.0 / n;
            if (f == FishSpecies.TUNA) {
                p.line(l.line(), 0.45, 1, x - 4, top + 2, x + 18, 30, x - 2, low - 2);
            } else if (f == FishSpecies.SWORDFISH) {
                p.line(l.line(), 0.6, 1, x, top, x + 18, 32, x - 2, low);
                p.line("#a86458", 0.35, 1, x + 4, top + 6, x + 14, 32, x + 3, low - 6);
            } else {
                p.line(l.line(), l.kind() == 0 ? 0.74 : 0.55, l.kind() == 0 ? 2 : 1,
                        x, top + 2, x + 13, 32, x + 2, low - 2);
                if (l.kind() == 0) {
                    p.line(l.line(), 0.4, 1, x + 4, top + 2, x + 17, 32, x + 6, low - 2);
                }
            }
        }
        if (l.kind() == 1) {
            // Dark red line down the middle of an oily fish.
            p.line("#6c2028", 0.45, 3, 14, 33, 56, 36, 100, 31);
        }
        if (f == FishSpecies.COBIA || f == FishSpecies.GROUPER) {
            p.spot("#c86c68", 0.4, 60, low - 8, 34, 4);
        }
        // The skin showing along the near edge, with a silver seam above it.
        p.poly(l.skin(), 5, 0.3,
                10, low - 8, 30, low - 3, 60, low - 1, 90, low - 4, 104, low - 10, 100, low - 1, 84,
                low + 6, 56, low + 9, 28, low + 7, 14, low + 1);
        p.line("#fff4ee", 0.8, 1, 12, low - 7, 56, low + 4, 103, low - 9);
        for (int i = 0; i < 12; i++) {
            double x = 20 + i * 7;
            double y = low + 3 - Math.abs(i - 6) * 0.5;
            switch (f) {
                case MACKEREL -> p.line("#10242c", 0.8, 2, x, y - 3, x + 3, y, x - 1, y + 4);
                case SARDINE -> p.spot("#24344c", i % 2 == 0 ? 0.8 : 0, x, y, 2, 2);
                case FLOUNDER, GROUPER -> p.spot("#3c2410", 0.6, x, y + i % 3, 2.4, 1.8);
                case BARRACUDA -> p.line("#2c3c50", 0.55, 2, x, y - 2, x + 4, y + 2, x, y + 5);
                default -> p.spot("#ffffff", 0.25, x, y, 1.2, 1);
            }
        }
        if (f == FishSpecies.EEL) {
            p.tint("#ffffff", 0.12, m -> m.box(0, top, 112, 6, 1));
        }
    }

    private static void squid(Solid p, String flesh, String skin, boolean cuttle) {
        if (cuttle) {
            // The frilled fin all round a broad mantle.
            p.oval("#a890b4", 0.3, 54, 34, 44, 27);
            for (int i = 0; i < 30; i++) {
                double a = i * Math.PI / 15;
                p.spot("#e4d8ec", 0.6, 54 + Math.cos(a) * 40, 34 + Math.sin(a) * 24, 2, 2);
            }
            p.poly(flesh, 13, 0.08, 14, 34, 24, 17, 52, 12, 86, 18, 98, 34, 86, 50, 52, 56, 24, 51);
        } else {
            p.poly(skin, 4, 0.2, 6, 34, 30, 8, 34, 22);
            p.poly(skin, 4, 0.2, 6, 34, 30, 60, 34, 46);
            p.poly(flesh, 13, 0.08, 6, 34, 22, 22, 46, 17, 94, 19, 102, 26, 102, 42, 94, 49, 46, 51, 22, 46);
        }
        for (int i = 0; i < 7; i++) {
            double x = 24 + i * 10;
            p.line("#b89cac", 0.4, 1, x, 16, x + 10, 34, x + 20, 52);
            p.line("#ffffff", 0.5, 1, x + 20, 16, x + 10, 34, x, 52);
        }
        p.speckle(skin, "#8c3c5c", 5, cuttle ? 0.3 : 0.45, 20, 14, 100, 26);
    }

    private static void octopus(Solid p) {
        String skin = "#a83450";
        p.chain(skin, 9, 0.2, 14, 28, 15, 44, 25, 12, 72, 30, 9, 96, 38, 7, 101, 50, 5, 90, 55, 4, 83, 49, 2.5);
        p.line("#ecd0d0", 0.85, 5, 12, 37, 50, 30, 96, 44);
        for (int i = 0; i < 10; i++) {
            double x = 15 + i * 8.4;
            double y = 40 - Math.sin(i / 9.0 * Math.PI) * 4 + Math.max(0, i - 6) * 2.4;
            p.oval("#f0b8bc", 0.05, x, y, 4.6 - i * 0.22, 3.8 - i * 0.18);
            p.spot("#7c2438", 0.8, x, y, 1.4, 1.2);
        }
        p.oval("#f0e4e4", 0.08, 10, 28, 6, 12);
        p.spot("#d8b8c0", 0.8, 10, 28, 2.5, 6);
        p.speckle("#e88c9c", "#5c1428", 4, 0.5, 18, 8, 108, 34);
    }

    static void shrimp(Solid p, double cx, double cy, double s) {
        // Rings of tail curling over, the fan at the end of the last one.
        double x = cx;
        double y = cy;
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * (1.2 - i * 0.155);
            x = cx + Math.cos(a) * 33 * s;
            y = cy + 15 * s - Math.sin(a) * 27 * s;
            double r = (15 - i * 1.1) * s;
            p.oval("#f09070", 0.08, x, y, r, r);
            p.line("#fff0e4", 0.75, Math.max(1, (int) (3 * s)), x - r * 0.2, y - r * 0.8, x + r * 0.6,
                    y, x - r * 0.1, y + r * 0.8);
        }
        for (int k = -1; k <= 1; k++) {
            p.poly("#dc4c30", 3 * s, 0.15, x - 5 * s, y + 2 * s, x + 3 * s, y + 2 * s,
                    x + (4 + k * 11) * s, y + (24 - Math.abs(k) * 4) * s, x + (-3 + k * 9) * s,
                    y + (22 - Math.abs(k) * 4) * s);
        }
    }

    /**
     * One peeled shrimp curled into a C, thick at the head and fine at the tip: no shell, legs or
     * tail fan. It is drawn lying on its side, as the piece is stood up afterwards.
     */
    private static void peeled(Solid p) {
        double[][] spine = {{12, 7, 7}, {28, 6, 8.5}, {40, 17, 8.5}, {35, 29, 6.5}, {23, 31, 4.5},
            {18, 25, 2.5}};
        double[] path = new double[spine.length * 3];
        for (int i = 0; i < spine.length; i++) {
            System.arraycopy(spine[i], 0, path, i * 3, 3);
        }
        p.chain("#fcd4c0", 9, 0.04, path);
        for (int i = 0; i + 1 < spine.length; i++) {
            double[] a = spine[i];
            double[] b = spine[i + 1];
            double x = (a[0] + b[0]) / 2;
            double y = (a[1] + b[1]) / 2;
            // the orange skin colour left along the back, then a pale joint across it
            p.line("#ee6a40", 0.95, 3, a[0] + (a[0] - 24) * 0.28, a[1] + (a[1] - 19) * 0.28,
                    x + (x - 24) * 0.32, y + (y - 19) * 0.32, b[0] + (b[0] - 24) * 0.28,
                    b[1] + (b[1] - 19) * 0.28);
            if (i < spine.length - 2) {
                p.line("#f4906c", 0.9, 2, x + (24 - x) * 0.3, y + (19 - y) * 0.3, x, y,
                        x - (24 - x) * 0.35, y - (19 - y) * 0.35);
            }
        }
        p.line("#ffffff", 0.85, 1, 18, 13, 31, 15, 32, 24);
    }

    private static void lobster(Solid p) {
        String shell = "#c42c20";
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) {
                p.tube(shell, 0.1, 3, 34 + i * 9, 34 + side * 8, 28 + i * 11, 34 + side * 22,
                        34 + i * 11, 34 + side * 28);
            }
            p.tube(shell, 0.1, 6, 32, 34 + side * 8, 18, 34 + side * 20, 20, 34 + side * 22);
            p.oval(shell, 0.25, 15, 34 + side * 21, 13, 9);
            p.line("#4c0804", 0.8, 2, 3, 34 + side * 24, 12, 34 + side * 22, 20, 34 + side * 20);
            p.line("#e86c4c", 0.7, 1, 24, 34 + side * 4, 6, 34 + side * 2, 1, 34 + side * 10);
        }
        p.oval(shell, 0.2, 40, 34, 20, 13);
        for (int i = 0; i < 4; i++) {
            p.oval(shell, 0.2, 62 + i * 10, 34, 8.5 - i * 0.6, 12.5 - i);
            p.line("#ffb48c", 0.6, 1, 57 + i * 10, 26 + i, 61 + i * 10, 34, 57 + i * 10, 42 - i);
        }
        for (int k = -1; k <= 1; k++) {
            p.oval("#a82014", 0.2, 103 - Math.abs(k) * 4, 34 + k * 9, 8, 5);
        }
        p.spot("#180404", 1, 25, 29, 2, 2);
        p.spot("#180404", 1, 25, 39, 2, 2);
    }

    private static void crab(Solid p, String shell, String under, boolean spider) {
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) {
                double x = 56 + side * (spider ? 12 : 22);
                double reach = spider ? 52 : 44;
                p.tube(shell, 0.2, spider ? 3 : 4, x, 30 + i * 5, 56 + side * (reach - i * 2),
                        8 + i * 14, 56 + side * (reach - i * 4), 26 + i * 12);
            }
            p.tube(shell, 0.2, 6, 56 + side * 16, 26, 56 + side * 38, 14, 56 + side * 30, 8);
            p.oval(shell, 0.2, 56 + side * 24, 9, spider ? 7 : 11, spider ? 5 : 7);
            p.line(under, 0.8, 1, 56 + side * 34, 8, 56 + side * 22, 10, 56 + side * 14, 7);
        }
        if (spider) {
            p.poly(shell, 14, 0.3, 56, 16, 74, 28, 76, 46, 64, 56, 48, 56, 36, 46, 38, 28);
            p.speckle("#ffd4a4", "#7c1c0c", 5, 0.8, 38, 20, 76, 54);
        } else {
            p.poly(shell, 15, 0.2, 26, 36, 34, 24, 48, 20, 64, 20, 78, 24, 86, 36, 76, 50, 56, 56, 36, 50);
            p.poly(under, 5, 0.1, 40, 46, 56, 41, 72, 46, 64, 55, 48, 55);
            p.speckle("#8cb0e4", "#142c54", 4, 0.5, 30, 22, 84, 42);
        }
        for (int side = -1; side <= 1; side += 2) {
            p.tube(shell, 0.1, 3, 56 + side * 7, 22, 56 + side * 8, 18, 56 + side * 9, 16);
            p.oval("#2c1410", 0, 56 + side * 9, 15, 3, 3);
        }
    }

    static void oyster(Solid p, double cx, double cy, double s) {
        p.oval("#6c645c", 0.5, cx, cy + 3 * s, 48 * s, 29 * s);
        p.oval("#e4dccc", 0.1, cx, cy, 40 * s, 22 * s);
        p.oval("#b4a890", 0.15, cx + 3 * s, cy + 2 * s, 28 * s, 15 * s);
        p.oval("#e8dcc0", 0.1, cx - 4 * s, cy, 17 * s, 10 * s);
        p.line("#3c3430", 0.7, 1, cx - 24 * s, cy + 4 * s, cx, cy + 22 * s, cx + 30 * s, cy + 4 * s);
        p.line("#ffffff", 0.7, 1, cx - 16 * s, cy - 3 * s, cx - 8 * s, cy - 9 * s, cx + 4 * s, cy - 6 * s);
        for (int i = 1; i < 4; i++) {
            p.line("#2c241c", 0.35, 1, cx - (46 - i * 3) * s, cy + 4 * s, cx, cy + (36 - i * 3) * s,
                    cx + (46 - i * 3) * s, cy + 4 * s);
        }
    }

    /** An oyster still shut, side on: the flat lid over the cupped half, hinge to the left. */
    static Solid shell() {
        Solid p = new Solid(112, 68);
        p.poly("#7c6c5c", 6, 0.5, 6, 32, 14, 46, 30, 56, 56, 59, 82, 56, 100, 46, 106, 32);
        p.poly("#a89c8a", 6, 0.5, 6, 32, 14, 18, 36, 8, 66, 6, 92, 12, 106, 30, 80, 33, 40, 34);
        for (int i = 0; i < 4; i++) {
            p.line("#5c4e42", 0.5, 1, 14 + i * 3, 30 - i * 6, 56, 14 - i * 2 + 8, 98 - i * 4, 30 - i * 5);
        }
        p.line("#d0c6b4", 0.6, 1, 22, 20, 50, 13, 80, 16);
        p.line("#2c241c", 0.9, 2, 6, 32, 56, 35, 106, 31);
        p.spot("#d8cdb8", 0.7, 30, 44, 4, 2);
        p.spot("#d8cdb8", 0.7, 78, 47, 5, 2);
        return p;
    }

    static void urchin(Solid p, double cx, double cy, double s) {
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI / 20;
            double far = (i % 2 == 0 ? 1.0 : 0.82) * s;
            p.tube("#3c2050", 0.1, Math.max(1, (int) (2.4 * s)), cx + Math.cos(a) * 24 * s,
                    cy + Math.sin(a) * 15 * s, cx + Math.cos(a) * 40 * far, cy + Math.sin(a) * 26 * far,
                    cx + Math.cos(a) * 50 * far, cy + Math.sin(a) * 32 * far);
        }
        p.oval("#4c2c64", 0.4, cx, cy, 32 * s, 22 * s);
        p.oval("#c89c58", 0.2, cx, cy - 2 * s, 24 * s, 15 * s);
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 2 / 5 - Math.PI / 2;
            p.oval("#f09c14", 0.3, cx + Math.cos(a) * 11 * s, cy - 2 * s + Math.sin(a) * 7 * s,
                    10 * s, 5.5 * s);
        }
    }

    private static void seahorse(Solid p) {
        String body = "#d8a428";
        p.poly("#f4d468", 2, 0.2, 56, 22, 72, 14, 78, 30, 66, 36);
        p.chain(body, 4, 0.15, 5, 46, 3, 22, 32, 4);
        p.chain(body, 9, 0.2, 26, 28, 11, 38, 24, 7, 52, 34, 14, 66, 42, 10, 82, 46, 6, 96, 40, 4.5,
                98, 28, 3.5, 88, 25, 3, 85, 33, 2.2);
        p.chain("#a87814", 2, 0.1, 22, 18, 3, 28, 8, 2);
        for (int i = 0; i < 10; i++) {
            double x = 36 + i * 5.2;
            p.line("#7c540c", 0.55, 1, x, 20 + i * 1.7, x + 4, 33 + i, x, 46 + i * 0.4);
        }
        p.spot("#201004", 1, 25, 25, 2.4, 2.4);
        p.speckle("#fff0b0", "#8c5c08", 4, 0.45, 4, 6, 102, 62);
    }

    /** One slice or piece, as it goes on a plate or into a pot. */
    static Solid slice(FishSpecies f) {
        Solid p = new Solid(64, 44);
        Loin l = loin(f);
        if (l != null) {
            p.poly(l.meat(), 7, 0.10, 6, 14, 14, 8, 44, 7, 56, 11, 58, 26, 50, 35, 20, 37, 8, 30);
            for (int i = 0; i < 4; i++) {
                double x = 12 + i * 12;
                p.line(l.line(), l.kind() == 0 ? 0.8 : 0.55, l.kind() == 0 ? 2 : 1, x, 9, x + 10, 20,
                        x + 1, 36);
            }
            if (l.kind() != 0) {
                p.poly(l.skin(), 3, 0.3, 8, 8, 14, 7, 46, 6, 57, 10, 52, 13, 30, 12, 8, 15);
                p.line("#fff4ee", 0.7, 1, 9, 15, 30, 12, 54, 13);
                if (f == FishSpecies.MACKEREL) {
                    for (int i = 0; i < 6; i++) {
                        p.line("#10242c", 0.8, 2, 14 + i * 7, 7, 17 + i * 7, 9, 13 + i * 7, 12);
                    }
                }
            }
            p.line("#ffffff", 0.45, 1, 10, 30, 18, 35, 46, 33);
            return p;
        }
        switch (f) {
            case SQUID -> {
                p.oval("#f4ecec", 0.05, 32, 22, 21, 16);
                p.oval("#d8a4b0", 0.1, 32, 22, 9, 7);
                p.spot("#7c4454", 0.7, 32, 22, 5, 4);
                p.line("#c8607c", 0.8, 2, 14, 16, 32, 3, 52, 17);
            }
            case CUTTLEFISH -> {
                p.poly("#f2eef6", 7, 0.05, 8, 12, 50, 7, 58, 28, 16, 37);
                for (int i = 0; i < 5; i++) {
                    p.line("#b4a0c0", 0.6, 1, 10 + i * 10, 10, 16 + i * 10, 22, 18 + i * 10, 37);
                    p.line("#b4a0c0", 0.4, 1, 18 + i * 10, 8, 12 + i * 10, 22, 8 + i * 10, 36);
                }
            }
            case OCTOPUS -> {
                p.oval("#a83450", 0.3, 32, 22, 22, 17);
                p.oval("#f0e4e4", 0.08, 32, 21, 16, 12);
                p.spot("#d8b8c0", 0.7, 32, 21, 8, 6);
                for (int i = 0; i < 7; i++) {
                    p.oval("#f0b8bc", 0, 14 + i * 6, 35 + Math.sin(i / 6.0 * Math.PI) * 4, 3, 2.6);
                }
            }
            case SHRIMP -> peeled(p);
            case LOBSTER -> {
                p.oval("#f4ece4", 0.08, 32, 22, 22, 16);
                p.line("#d8402c", 0.9, 4, 11, 20, 20, 3, 42, 7);
                p.line("#d8402c", 0.6, 2, 18, 22, 32, 14, 48, 24);
                p.line("#c8b0a4", 0.6, 1, 16, 28, 30, 22, 46, 32);
            }
            case BLUE_CRAB, SPIDER_CRAB -> {
                String shell = f == FishSpecies.BLUE_CRAB ? "#3c68a8" : "#d0502c";
                p.tube("#f6eee4", 0.08, 15, 10, 28, 30, 18, 52, 18);
                p.line("#d8402c", 0.8, 3, 12, 22, 30, 11, 52, 11);
                for (int i = 0; i < 4; i++) {
                    p.line("#d8b4a4", 0.5, 1, 20 + i * 9, 15, 22 + i * 9, 22, 18 + i * 9, 28);
                }
                p.oval(shell, 0.3, 10, 29, 8, 9);
            }
            case OYSTER -> oyster(p, 32, 20, 0.62);
            case SEA_URCHIN -> {
                for (int i = 0; i < 3; i++) {
                    p.oval("#f09c14", 0.35, 18 + i * 14, 26 - i * 4, 15, 8);
                }
            }
            case SEAHORSE -> {
                p.oval("#c8961c", 0.3, 32, 22, 17, 15);
                p.oval("#f4dc84", 0.15, 32, 22, 9, 8);
                p.speckle("#fff0b0", "#7c4c08", 3, 0.6, 14, 6, 50, 38);
            }
            default -> throw new IllegalArgumentException(f + " is not cooked");
        }
        return p;
    }
}
