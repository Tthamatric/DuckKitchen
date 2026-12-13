package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;

import duckkitchen.ui.art.DockArt.Look;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * What lives round the pier of the Coral Island title: a turtle and its young swimming, clownfish at
 * home in their anemones on the reef, and a lamp, a bucket of fish and a sailing boat by the duck.
 * Positions are in the picture's cells.
 */
final class CoralTitleArt {

    private static final int CELL = 3;
    private static final int TEAL = 0xff1c9cb8;
    private static final int DEEP = 0xff11648c;
    private static final Map<String, Image> CACHE = new HashMap<>();

    private CoralTitleArt() {
    }

    /** The boat out on the water, drawn before the duck so that the fishing line passes over it. */
    static void behind(GraphicsContext g, double t) {
        int bob = (int) Math.round(Math.sin(t * 1.6));
        stamp(g, "boat foam", () -> foam(26), 90, 114);
        stamp(g, "boat", CoralTitleArt::boat, 90, 88 + bob);
    }

    /** Everything else, over the pier and the water. */
    static void front(GraphicsContext g, double t) {
        // the reef under the water, and the homes on it
        stamp(g, "sand", () -> sunk(sand(), 214, 148, 148, 0.35), 214, 148);
        stamp(g, "red coral", () -> sunk(coral(0, "#f0708c"), 222, 140, 140, 0.45), 222, 140);
        stamp(g, "violet coral", () -> sunk(coral(2, "#b878e0"), 268, 134, 134, 0.45), 268, 134);
        stamp(g, "brain coral", () -> sunk(coral(1, "#f0b048"), 284, 150, 150, 0.45), 284, 150);
        stamp(g, "low coral", () -> sunk(coral(1, "#e0a850"), 96, 158, 158, 0.45), 96, 158);
        stamp(g, "green coral", () -> sunk(coral(2, "#58c8a0"), 52, 158, 158, 0.45), 52, 158);
        stamp(g, "pink home", () -> sunk(anemone("#f08ca0"), 204, 152, 152, 0.3), 204, 152);
        stamp(g, "violet home", () -> sunk(anemone("#c88cf0"), 84, 154, 154, 0.35), 84, 154);
        // the clownfish potter about their homes
        int drift = (int) Math.round(Math.sin(t * 0.9) * 4);
        int dart = (int) Math.round(Math.sin(t * 1.3 + 2) * 3);
        stamp(g, "clown", () -> sunk(clown(32, 22), 196, 137, 0, 0.22), 196 + drift, 137);
        stamp(g, "clown small", () -> sunk(clown(22, 16), 236, 146, 0, 0.22), 236 + dart, 146);
        stamp(g, "clown low", () -> sunk(clown(22, 16), 112, 158, 0, 0.25), 112 - drift / 2, 158);
        stamp(g, "star", () -> sunk(star(), 55, 164, 0, 0.1), 55, 164);

        // mother turtle by the pier and the little one out to sea, each rising and falling
        int mother = (int) Math.round(Math.sin(t * 1.4));
        stamp(g, "turtle " + mother,
                () -> sunk(turtle(0), 70, 126 + mother, 148, 0.5), 70, 126 + mother);
        stamp(g, "turtle foam", () -> foam(48), 66, 146);
        int baby = (int) Math.round(Math.sin(t * 2 + 1));
        int along = (int) Math.round(Math.sin(t * 0.4) * 8);
        stamp(g, "baby " + baby, () -> sunk(baby(), 244, 118 + baby, 132, 0.5), 244 + along, 118 + baby);
        stamp(g, "baby foam", () -> foam(28), 240 + along, 130);

        stamp(g, "lamp", CoralTitleArt::lamp, 4, 86);
        stamp(g, "bucket", CoralTitleArt::bucket, 20, 112);
    }

    private static void stamp(GraphicsContext g, String name, Supplier<CellGrid> art, int x, int y) {
        CellGrid.stamp(g, CACHE.computeIfAbsent(name, key -> art.get().image()), x * CELL, y * CELL,
                CELL);
    }

    private static void box(CellGrid g, String hex, Look look, int x, int y, int w, int h, int r) {
        DockArt.piece(g, m -> DockArt.part(m, hex, look, s -> s.round(x, y, w, h, r, 1)));
    }

    private static void oval(CellGrid g, String hex, Look look, double x, double y, double rx,
            double ry) {
        DockArt.piece(g, m -> DockArt.part(m, hex, look, s -> s.oval(x, y, rx, ry, 1)));
    }

    private static void poly(CellGrid g, String hex, Look look, double... p) {
        DockArt.piece(g, m -> DockArt.part(m, hex, look, (Consumer<CellGrid>) s -> s.poly(1, p)));
    }

    /**
     * Art laid into the sea: from the waterline down it is tinted and wavers.
     *
     * @param left where the art goes, across
     * @param top where it goes, down
     * @param line the waterline, 0 for art that is wholly under
     */
    private static CellGrid sunk(CellGrid art, int left, int top, int line, double amount) {
        CellGrid out = new CellGrid(art.wide + 1, art.high);
        for (int y = 0; y < art.high; y++) {
            int at = top + y;
            boolean under = at >= line;
            int shift = under && at / 2 % 3 == 0 ? 1 : 0;
            for (int x = 0; x < art.wide; x++) {
                int colour = art.get(x, y);
                if (colour != 0 && left + x + shift < 320) {
                    out.put(x + shift, y,
                            under ? CellGrid.mix(colour, at < 135 ? TEAL : DEEP, amount) : colour);
                }
            }
        }
        return out;
    }

    /** Broken rings of foam round something that floats; the middle of the top one is at (x, 2). */
    private static CellGrid foam(int span) {
        int reach = span / 2 + 4;
        CellGrid g = new CellGrid((reach + 12) * 2 + 1, 10);
        for (int ring = 0; ring < 3; ring++) {
            int wide = reach + ring * 6;
            for (int x = -wide; x <= wide; x++) {
                double s = (double) x / wide;
                int dip = (int) Math.round(Math.sqrt(Math.max(0, 1 - s * s)) * (2 + ring * 2));
                if (Math.floorMod(x + ring * 7, 17 - ring * 3) >= 4 + ring * 3) {
                    g.put(reach + 4 + x, 1 + dip,
                            argb(ring == 0 ? "#f0fffc" : ring == 1 ? "#a4ece8" : "#6cd0d8"));
                }
            }
        }
        return g;
    }

    /** The game's turtle at half size, so its cells match the title's. */
    private static CellGrid turtle(int look) {
        CellGrid big = TurtleArt.side(look);
        CellGrid out = new CellGrid(big.wide / 2 + 2, big.high / 2 + 2);
        int ink = argb("#16241c");
        for (int y = 0; y < big.high / 2; y++) {
            for (int x = 0; x < big.wide / 2; x++) {
                int solid = 0;
                int inked = 0;
                int pick = 0;
                for (int i = 0; i < 4; i++) {
                    int colour = big.get(x * 2 + i % 2, y * 2 + i / 2);
                    if (colour == 0) {
                        continue;
                    }
                    solid++;
                    if (colour == ink) {
                        inked++;
                    } else if (pick == 0) {
                        pick = colour;
                    }
                }
                if (solid >= 2) {
                    out.put(x + 1, y + 1, inked >= 3 || pick == 0 ? ink : pick);
                }
            }
        }
        // a clear eye, which halving would blur
        out.box(6, 17, 3, 4, ink);
        out.put(6, 17, argb("#ffffff"));
        out.box(8, 22, 2, 1, argb("#ff7a9a"));
        out.outline(ink);
        return out;
    }

    /** The young one, smaller still and facing the other way. */
    private static CellGrid baby() {
        CellGrid big = turtle(2);
        CellGrid out = new CellGrid(32, 24);
        for (int y = 0; y < 24; y++) {
            for (int x = 0; x < 32; x++) {
                out.put(31 - x, y, big.get(x * big.wide / 32, y * big.high / 24));
            }
        }
        return out;
    }

    private static CellGrid clown(int wide, int high) {
        CellGrid g = new CellGrid(32, 22);
        poly(g, "#f8841c", Look.ROUND, 20, 11, 29, 4, 29, 18);
        oval(g, "#f8841c", Look.ROUND, 14, 11, 11, 7.5);
        g.box(11, 5, 2, 12, argb("#fff8ec"));
        g.box(18, 5, 2, 12, argb("#fff8ec"));
        g.box(5, 8, 2, 3, argb("#1d1420"));
        g.put(5, 8, argb("#ffffff"));
        g.box(7, 13, 2, 1, argb("#ff7a9a"));
        CellGrid out = new CellGrid(wide, high);
        for (int y = 0; y < high; y++) {
            for (int x = 0; x < wide; x++) {
                out.put(x, y, g.get(x * 32 / wide, y * 22 / high));
            }
        }
        return out;
    }

    private static CellGrid sand() {
        CellGrid g = new CellGrid(106, 32);
        oval(g, "#d8c490", Look.ROUND, 55, 21, 53, 18);
        return g;
    }

    /** Branches, a round brain or a bunch of tubes. */
    private static CellGrid coral(int kind, String hex) {
        CellGrid g = new CellGrid(40, 30);
        if (kind == 0) {
            box(g, hex, Look.ROUND, 17, 8, 6, 22, 2);
            box(g, hex, Look.ROUND, 7, 14, 5, 13, 2);
            box(g, hex, Look.ROUND, 7, 22, 12, 5, 2);
            box(g, hex, Look.ROUND, 28, 12, 5, 13, 2);
            box(g, hex, Look.ROUND, 20, 21, 12, 5, 2);
        } else if (kind == 1) {
            oval(g, hex, Look.ROUND, 20, 20, 15, 10);
            for (int x = 10; x < 34; x += 6) {
                g.line(x, 13, x + 3, 27, 1, argb("#8c5420"));
            }
        } else {
            for (int i = 0; i < 5; i++) {
                box(g, hex, Look.ROUND, 6 + i * 6, 12 + i % 2 * 5, 6, 18 - i % 2 * 5, 3);
            }
        }
        return g;
    }

    /** A mound with fingers tipped pale. */
    private static CellGrid anemone(String hex) {
        CellGrid g = new CellGrid(44, 28);
        for (int i = 0; i < 7; i++) {
            int x = 5 + i * 5;
            int top = 5 + Math.abs(i - 3) * 2;
            box(g, hex, Look.ROUND, x, top, 5, 24 - top, 2);
            oval(g, "#fff0d8", Look.FLAT, x + 2.5, top + 1.5, 2.2, 1.8);
        }
        oval(g, "#c86c58", Look.ROUND, 22, 24, 19, 4);
        return g;
    }

    private static CellGrid star() {
        CellGrid g = new CellGrid(16, 16);
        double[] p = new double[20];
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double r = i % 2 == 0 ? 7 : 3;
            p[i * 2] = 7 + Math.cos(a) * r;
            p[i * 2 + 1] = 7 + Math.sin(a) * r;
        }
        poly(g, "#f8a048", Look.ROUND, p);
        return g;
    }

    private static CellGrid lamp() {
        CellGrid g = new CellGrid(18, 46);
        box(g, "#7c5034", Look.WALL, 7, 10, 4, 36, 1);
        poly(g, "#5c3424", Look.DECK, 2, 8, 9, 1, 16, 8);
        box(g, "#ffe8a0", Look.FLAT, 4, 8, 10, 11, 2);
        box(g, "#5c3424", Look.DECK, 3, 18, 12, 3, 1);
        return g;
    }

    private static CellGrid bucket() {
        CellGrid g = new CellGrid(20, 20);
        poly(g, "#f08040", Look.ROUND, 8, 8, 4, 1, 12, 3);
        poly(g, "#90b8d8", Look.ROUND, 12, 9, 17, 3, 16, 10);
        poly(g, "#a8744c", Look.WALL, 2, 8, 18, 8, 15, 19, 5, 19);
        box(g, "#7c8ca0", Look.ROUND, 2, 11, 16, 2, 1);
        return g;
    }

    private static CellGrid boat() {
        CellGrid g = new CellGrid(34, 32);
        box(g, "#7c5034", Look.WALL, 16, 2, 2, 22, 0);
        poly(g, "#fbf4e4", Look.CLOTH, 18, 3, 18, 21, 31, 21);
        poly(g, "#f0a058", Look.CLOTH, 15, 8, 15, 21, 5, 21);
        poly(g, "#e0584c", Look.CLOTH, 18, 1, 25, 3, 18, 6);
        poly(g, "#a8603c", Look.DECK, 2, 23, 32, 23, 27, 31, 7, 31);
        return g;
    }
}
