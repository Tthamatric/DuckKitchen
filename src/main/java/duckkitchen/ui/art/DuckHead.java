package duckkitchen.ui.art;

/** The duck's head: tall glossy eyes, a pink blush and a little tuft, laid over the body by {@link Sprites}. */
final class DuckHead {
    private static final String WHITE = "#fbf6ea";
    private static final String ORANGE = "#f4a038";
    private static final String BLUSH = "#f8aec0";
    private static final String EYE = "#1d1420";
    private static final String BEAK_LINE = "#b8681c";
    /** Row of the middle of the face on the 112 by 112 grid. */
    private static final int FACE = 38;

    private DuckHead() {
    }

    /** @return the head facing front, on a 112 by 112 grid of half cells */
    static Solid front() {
        Solid d = new Solid(112, 112);
        d.body(WHITE, 16, 0.1, m -> {
            m.oval(56, FACE - 4, 26, 23, 1);
            m.round(24, FACE + 2, 64, 22, 11, 1);
            m.poly(1, 48, FACE - 17, 48, FACE - 30, 54, FACE - 21, 61, FACE - 32, 65, FACE - 17);
        });
        for (int side = -1; side <= 1; side += 2) {
            eye(d, 56 + side * 14.5, FACE + 3);
            blush(d, 56 + side * 24, FACE + 13.5);
        }
        d.oval(ORANGE, 0.1, 56, FACE + 13, 9.5, 4.8);
        d.flat(BEAK_LINE, m -> m.box(49, FACE + 14, 14, 1, 1));
        return d;
    }

    /** @return the head seen from the right, on a 112 by 112 grid of half cells */
    static Solid side() {
        Solid d = new Solid(112, 112);
        d.body(WHITE, 16, 0.1, m -> {
            m.oval(52, FACE - 4, 27, 23, 1);
            m.round(26, FACE + 2, 56, 22, 11, 1);
            m.poly(1, 40, FACE - 17, 36, FACE - 31, 48, FACE - 22, 54, FACE - 33, 59, FACE - 17);
        });
        eye(d, 66, FACE + 3);
        blush(d, 55, FACE + 12);
        d.oval(ORANGE, 0.1, 81, FACE + 12, 9.5, 4.6);
        d.flat(BEAK_LINE, m -> m.box(74, FACE + 13, 14, 1, 1));
        return d;
    }

    private static void blush(Solid d, double x, double y) {
        d.flat(BLUSH, m -> m.oval(x, y, 5, 3.2, 1));
    }

    private static void eye(Solid d, double x, double y) {
        d.flat(EYE, m -> m.oval(x, y, 4.8, 6.8, 1));
        d.flat("#fbf4ff", m -> m.oval(x - 1.7, y - 3.2, 2, 2.4, 1));
        d.flat("#ffffff", m -> m.oval(x + 1.4, y + 3.4, 0.9, 0.9, 1));
    }
}
