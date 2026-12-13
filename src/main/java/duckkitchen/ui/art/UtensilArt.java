package duckkitchen.ui.art;

/** Knife, chopsticks, bottles, pots, plates and the other kitchen things. */
final class UtensilArt {
    private UtensilArt() {
    }

    private static final String STEEL = "#a4b2be";
    private static final String WOOD = "#9c6430";
    private static final String CHINA = "#e8ecf0";
    private static final String BLACK = "#3c3a44";

    static Solid knife() {
        Solid p = new Solid(112, 30);
        p.poly(STEEL, 4, 0.04, 3, 17, 14, 8, 34, 3, 74, 1, 74, 15, 40, 18, 16, 19);
        p.line("#ffffff", 0.7, 1, 6, 17, 30, 11, 74, 10);
        p.tint("#e8f2f8", 0.45, m -> m.poly(1, 4, 17, 74, 11, 74, 15, 40, 18, 16, 19));
        p.round(BLACK, 3, 0.05, 73, 0, 6, 17, 1);
        p.round("#8c5428", 7, 0.14, 79, 1, 31, 15, 5);
        for (int k = 0; k < 4; k++) {
            p.line("#4a2810", 0.4, 1, 80, 4 + k * 3, 94, 6 + k * 3, 108, 3 + k * 3);
        }
        p.spot("#e8d8a0", 0.95, 88, 8.5, 1.8, 1.8).spot("#e8d8a0", 0.95, 101, 8.5, 1.8, 1.8);
        return p;
    }

    /** A small straw broom, its bristles at the left: flared, tied at the neck, with a short handle. */
    static Solid brush() {
        Solid p = new Solid(112, 34);
        p.poly("#e8c470", 6, 0.3, 34, 12, 3, 3, 3, 31, 34, 22);
        for (int i = 0; i < 5; i++) {
            double y = 5 + i * 5.6;
            p.line("#b88a38", 0.7, 1, 34, 17, 18, (17 + y) / 2, 3, y);
        }
        p.line("#fff0b8", 0.8, 2, 32, 13, 18, 9, 4, 5);
        p.round("#7c4c24", 7, 0.2, 30, 9, 10, 16, 3);
        p.line("#d8a068", 0.8, 1, 31, 12, 35, 12, 39, 12);
        p.chain("#c08850", 4, 0.14, 38, 17, 2.4, 52, 17, 2.4, 62, 17, 2.4);
        p.line("#f4d09c", 0.8, 1, 40, 15, 52, 15, 60, 15);
        p.spot("#2a1a18", 0.9, 61, 17, 1.6, 1.6);
        return p;
    }

    static Solid sticks(boolean open) {
        Solid p = new Solid(88, 36);
        int gap = open ? 12 : 4;
        int near = open ? 5 : 3;
        for (int side = -1; side <= 1; side += 2) {
            p.chain("#cc9454", 3, 0.12, 5, 18 + side * gap, 2.2, 83, 18 + side * near, 4);
            int half = side < 0 ? 0 : 18;
            p.tint("#8c1c14", 0.9, m -> m.box(62, half, 24, 18, 1));
        }
        return p;
    }

    /** A bottle with a cap, its sauce seen through it and a paper label with a mark. */
    static Solid bottle(String glass, String cap, String label, String mark) {
        Solid p = new Solid(32, 64);
        p.round(cap, 3, 0.1, 11, 1, 10, 9, 2);
        p.round(glass, 4, 0.05, 12, 9, 8, 10, 1);
        p.chain(glass, 12, 0.06, 16, 25, 8, 16, 33, 12.5, 16, 50, 12.5);
        p.round(glass, 4, 0.05, 4, 46, 25, 16, 4);
        p.round(label, 2, 0.08, 6, 33, 20, 18, 2);
        p.oval(mark, 0.15, 16, 42, 6, 6);
        p.line("#ffffff", 0.55, 2, 8, 26, 7, 40, 8, 57);
        return p;
    }

    static Solid sauceDish(String liquid) {
        Solid p = new Solid(56, 36);
        p.oval(CHINA, 0.04, 28, 18, 26, 16);
        p.oval("#c4ccd8", 0.04, 28, 18, 20, 11.5);
        if (liquid != null) {
            p.oval(liquid, 0.08, 28, 19, 17, 9);
            p.line("#ffffff", 0.4, 1, 16, 18, 20, 13, 30, 12);
        }
        p.line("#3a6ac8", 0.8, 1, 4, 20, 28, 38, 52, 20);
        return p;
    }

    static Solid wasabiBowl() {
        Solid p = new Solid(56, 44);
        p.poly("#4c6c8c", 12, 0.06, 4, 18, 52, 18, 44, 38, 34, 42, 22, 42, 12, 38);
        p.oval("#6c8cac", 0.05, 28, 18, 24, 11);
        p.oval("#2c4464", 0.05, 28, 18, 20, 8);
        p.add(wasabi(), 16, 3);
        return p;
    }

    static Solid wasabi() {
        Solid p = new Solid(24, 20);
        p.chain("#8cbc44", 7, 0.5, 8, 14, 5, 12, 10, 7, 17, 14, 5);
        p.oval("#a4d058", 0.5, 13, 7, 4, 4);
        return p;
    }

    static Solid pickledGinger() {
        Solid p = new Solid(34, 22);
        for (double[] a : new double[][] {{10, 14, -4}, {24, 13, 5}, {17, 9, 0}}) {
            p.oval("#f0a4b0", 0.12, a[0], a[1], 10, 7);
            p.line("#ffe4e4", 0.7, 1, a[0] - 7, a[1] + 1, a[0], a[1] + a[2], a[0] + 7, a[1] - 1);
        }
        return p;
    }

    static Solid shiso() {
        Solid p = new Solid(48, 32);
        p.body("#3c8c34", 4, 0.2, m -> {
            m.oval(24, 16, 17, 12, 1);
            for (int i = 0; i < 14; i++) {
                double a = i * Math.PI / 7;
                m.oval(24 + Math.cos(a) * 17, 16 + Math.sin(a) * 11, 3.4, 3, 1);
            }
        });
        p.line("#c4ec9c", 0.8, 1, 5, 17, 24, 15, 43, 14);
        for (int x = 14; x < 38; x += 6) {
            p.line("#a4d47c", 0.6, 1, x, 16, x + 4, 11, x + 8, 6);
            p.line("#a4d47c", 0.6, 1, x, 16, x + 4, 21, x + 8, 26);
        }
        return p;
    }

    static Solid ladle() {
        Solid p = new Solid(76, 44);
        p.chain("#8c5428", 3, 0.12, 74, 4, 3, 34, 24, 2.4);
        p.oval(STEEL, 0.05, 20, 28, 18, 14);
        p.oval("#6c7c8c", 0.05, 20, 26, 14, 9);
        p.line("#ffffff", 0.7, 1, 8, 25, 14, 18, 26, 19);
        return p;
    }

    static Solid saltShaker() {
        Solid p = new Solid(32, 56);
        p.round("#dce8f0", 8, 0.05, 6, 17, 20, 37, 5);
        p.round("#fcfcf4", 6, 0.4, 9, 30, 14, 21, 3);
        p.round(STEEL, 5, 0.1, 7, 4, 18, 15, 6);
        for (int[] a : new int[][] {{12, 8}, {16, 6}, {20, 8}, {14, 11}, {18, 11}}) {
            p.spot("#2c343c", 1, a[0], a[1], 1.2, 1.2);
        }
        p.line("#ffffff", 0.7, 2, 10, 22, 9, 36, 11, 49);
        return p;
    }

    /** An open crock of seasoning, its lid leaning on it and a heap showing. */
    static Solid tub(String paste) {
        Solid p = new Solid(96, 68);
        p.oval("#8c5a34", 0.1, 80, 48, 11, 18);
        p.oval("#c89058", 0.1, 77, 48, 7, 13);
        p.round("#a86c44", 12, 0.08, 6, 28, 64, 36, 12);
        p.oval("#c89466", 0.1, 38, 30, 34, 11);
        p.oval("#4a2c1c", 0.05, 38, 30, 28, 8);
        p.chain(paste, 7, 0.55, 18, 30, 5, 36, 21, 12, 56, 30, 5);
        p.oval(paste, 0.5, 38, 29, 22, 6);
        p.round("#fbf0d4", 3, 0.03, 24, 44, 28, 14, 4);
        p.oval(paste, 0.2, 38, 51, 7, 5);
        return p;
    }

    static Solid spoon(String heap) {
        Solid p = new Solid(76, 34);
        p.chain(STEEL, 3, 0.05, 74, 8, 3.2, 40, 18, 1.8, 28, 21, 2);
        p.oval(STEEL, 0.05, 17, 22, 15, 10);
        p.oval("#7c8c9c", 0.05, 17, 21, 11, 6.5);
        if (heap != null) {
            p.chain(heap, 7, 0.55, 9, 20, 4, 17, 15, 8, 25, 20, 4);
        }
        return p;
    }

    /** @param flame which of two flickering shapes, or -1 with the fire out */
    static Solid stove(int flame) {
        Solid p = new Solid(150, 56);
        for (int i = 0; flame >= 0 && i < 9; i++) {
            double x = 35 + i * 10;
            double tall = 18 + ((i + flame) % 2) * 7;
            p.chain("#f06c14", 4, 0.25, x, 22, 5, x + 1, 22 - tall * 0.5, 3, x, 22 - tall, 0.6);
            p.chain("#ffd83c", 2, 0.2, x, 22, 2.6, x, 22 - tall * 0.5, 0.6);
        }
        p.round("#44424c", 6, 0.1, 10, 21, 130, 31, 5);
        p.round("#2c2a34", 3, 0.1, 24, 17, 102, 8, 3);
        for (int x = 34; x <= 104; x += 35) {
            p.oval(STEEL, 0.1, x + 6, 39, 6, 6);
            p.line("#2c343c", 1, 2, x + 6, 39, x + 7, 36, x + 9, 34);
        }
        p.round(BLACK, 2, 0.1, 18, 51, 14, 5, 1);
        p.round(BLACK, 2, 0.1, 118, 51, 14, 5, 1);
        return p;
    }

    static Solid pot(String body, String broth) {
        Solid p = new Solid(130, 72);
        p.chain("#4c4a54", 4, 0.1, 6, 26, 5, 22, 24, 5);
        p.chain("#4c4a54", 4, 0.1, 108, 24, 5, 124, 26, 5);
        p.poly(body, 22, 0.08, 16, 22, 114, 22, 108, 58, 96, 68, 34, 68, 22, 58);
        p.oval(body, 0.06, 65, 22, 50, 18);
        p.oval("#34303c", 0.06, 65, 22, 45, 14);
        p.oval(broth, 0.1, 65, 24, 42, 11);
        p.line("#ffffff", 0.4, 1, 30, 22, 44, 15, 70, 14);
        p.line("#ffffff", 0.35, 2, 24, 36, 28, 52, 40, 62);
        return p;
    }

    static Solid pan() {
        Solid p = new Solid(150, 70);
        p.chain("#6c4424", 5, 0.15, 112, 30, 4.5, 146, 18, 6);
        p.oval("#44424c", 0.08, 62, 40, 58, 28);
        p.oval("#24222c", 0.06, 62, 37, 51, 22);
        p.oval("#c89420", 0.08, 62, 40, 45, 17);
        p.line("#fff4b4", 0.6, 1, 26, 38, 44, 27, 72, 26);
        for (double[] a : new double[][] {{36, 44, 2.5}, {48, 50, 1.8}, {80, 46, 2.8}, {92, 38, 1.6}, {68, 52, 2}}) {
            p.oval("#f4d054", 0.05, a[0], a[1], a[2], a[2]);
        }
        return p;
    }

    static Solid rack() {
        Solid p = new Solid(90, 68);
        p.round("#6c7480", 3, 0.1, 3, 5, 84, 60, 6);
        p.round("#2c2a34", 2, 0.1, 8, 10, 74, 50, 3);
        for (int x = 14; x < 80; x += 9) {
            p.chain("#c4ccd4", 1.5, 0.1, x, 11, 1.4, x, 59, 1.4);
        }
        p.chain("#c4ccd4", 1.5, 0.1, 9, 24, 1.4, 81, 24, 1.4);
        p.chain("#c4ccd4", 1.5, 0.1, 9, 46, 1.4, 81, 46, 1.4);
        return p;
    }

    static Solid flourTray() {
        Solid p = new Solid(130, 72);
        p.round(STEEL, 5, 0.05, 3, 5, 124, 63, 8);
        p.round("#6c7c8c", 3, 0.05, 10, 11, 110, 51, 5);
        p.round("#f4ecd8", 9, 0.25, 12, 14, 106, 46, 14);
        p.speckle("#ffffff", "#cfc0a0", 5, 0.7, 14, 16, 116, 58);
        p.line("#c8b890", 0.6, 2, 30, 44, 50, 30, 74, 40);
        return p;
    }

    static Solid bowl(String body, String inside, double grain) {
        Solid p = new Solid(84, 60);
        p.poly(body, 20, 0.06, 5, 22, 79, 22, 68, 48, 54, 57, 30, 57, 16, 48);
        p.oval(body, 0.05, 42, 22, 37, 16);
        p.oval("#a4acbc", 0.05, 42, 22, 32, 12);
        p.oval(inside, grain, 42, 24, 29, 9.5);
        p.line("#ffffff", 0.5, 2, 12, 30, 18, 45, 32, 53);
        return p;
    }

    /** @param level how full, 0 to 1 */
    static Solid pitcher(double level) {
        Solid p = new Solid(60, 64);
        p.chain("#a4c8dc", 3, 0.05, 42, 20, 3, 55, 28, 3, 53, 44, 3, 42, 50, 3);
        p.poly("#cce4f0", 14, 0.04, 6, 8, 44, 8, 42, 58, 12, 58);
        if (level > 0.03) {
            double top = 55 - 42 * Math.min(1, level);
            p.poly("#6cb4e8", 10, 0.06, 11, top, 42, top, 41, 55, 13, 55);
        }
        p.oval("#e4f4fc", 0.04, 26, 9, 19, 5);
        p.poly("#cce4f0", 3, 0.04, 1, 4, 12, 7, 8, 14);
        p.line("#ffffff", 0.75, 2, 12, 14, 14, 34, 16, 52);
        return p;
    }

    static Solid noriShaker() {
        Solid p = new Solid(32, 56);
        p.round("#dce8f0", 8, 0.05, 6, 15, 20, 39, 5);
        p.round("#244c30", 6, 0.75, 9, 24, 14, 27, 3);
        p.round("#c8402c", 5, 0.1, 7, 3, 18, 14, 5);
        p.round("#fbf4dc", 2, 0.05, 8, 31, 16, 12, 2);
        p.poly("#1c3c24", 2, 0.4, 11, 34, 21, 33, 20, 40, 12, 41);
        p.line("#ffffff", 0.6, 2, 10, 19, 9, 34, 11, 49);
        return p;
    }

    static Solid woodPlate() {
        Solid p = new Solid(96, 56);
        p.oval("#7c4c24", 0.1, 48, 31, 45, 24);
        p.oval("#b47c40", 0.1, 48, 27, 45, 23);
        for (int i = 1; i < 4; i++) {
            p.line("#7c4c20", 0.4, 1, 8 + i * 6, 27 + i * 3, 48, 27 + i * 9 - 14, 88 - i * 6, 25 + i * 3);
        }
        return p;
    }

    static Solid plate() {
        Solid p = new Solid(120, 64);
        p.body("#a4b0c0", 4, 0.03, m -> m.oval(60, 34, 57, 27, 1));
        p.body(CHINA, 4, 0.03, m -> m.oval(60, 31, 57, 27, 1));
        p.body("#fbfcff", 2, 0.02, m -> m.oval(60, 31, 44, 20, 1));
        p.line("#3a6ac8", 0.75, 1, 10, 36, 60, 68, 110, 36);
        return p;
    }

    /** A deep sauce cup, empty. */
    static Solid cup() {
        Solid p = new Solid(40, 34);
        p.poly("#5c7c9c", 10, 0.06, 4, 11, 36, 11, 32, 29, 26, 32, 14, 32, 8, 29);
        p.oval("#7c9cbc", 0.05, 20, 11, 16, 7);
        p.oval("#dce8f8", 0.04, 20, 12, 13, 5);
        p.line("#ffffff", 0.5, 1, 8, 17, 10, 25, 16, 30);
        return p;
    }
}
