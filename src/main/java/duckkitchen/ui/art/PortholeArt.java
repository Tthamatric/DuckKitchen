package duckkitchen.ui.art;

import duckkitchen.logic.game.GameClock;
import duckkitchen.ui.menu.Place;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * The iron porthole in the wall of the prep kitchen. The glass shows the sea outside as it is at
 * that hour and in the place the player picked.
 */
final class PortholeArt {
    /** Cell of the wall it hangs on. */
    private static final int CELL = 3;
    /** Where it sits, in wall cells: the free strip right of the board. */
    private static final int LEFT = 287;
    private static final int TOP = 70;
    private static final int HORIZON = 34;

    /** Sky top, sky by the horizon, sea top and sea deep, per place then per phase. */
    private static final String[][][] COLORS = {
        // coral island
        {{"#7ca8e4", "#ffdcc0", "#f4d8cc", "#4c8cac"}, {"#2c90e4", "#c4ecfa", "#34c0c8", "#106088"},
         {"#46387a", "#ffb870", "#9c5c88", "#262a56"}, {"#080c24", "#24346a", "#2c608c", "#041428"}},
        // shipwreck bay
        {{"#7484a8", "#d0b8c0", "#d8c8c4", "#2c4458"}, {"#6c88a4", "#b8c6cc", "#9cb4b8", "#243e50"},
         {"#33324e", "#e49c74", "#c88478", "#1c2438"}, {"#0a0c1c", "#222c48", "#283c5c", "#040c18"}},
        // glowing deep
        {{"#4c4c9c", "#bc98d4", "#bc98d4", "#2c3c80"}, {"#2c3c9c", "#7c8cdc", "#5c6cd0", "#1c2468"},
         {"#241458", "#e47c90", "#a8488c", "#241458"}, {"#04041c", "#18205c", "#18205c", "#04041c"}}};
    /** Sun and moon, per phase. */
    private static final String[] BODY = {"#fff0a0", "#fffbd8", "#ffb060", "#f8f0c8"};
    private static final Map<Integer, Image> CACHE = new HashMap<>();

    private PortholeArt() {
    }

    /**
     * @param g where to draw, the wall's cell being 3 pixels
     * @param phase time of day outside
     */
    static void draw(GraphicsContext g, GameClock.Phase phase) {
        int place = Place.selected().map();
        int time = phase.ordinal();
        Image glass = CACHE.computeIfAbsent(place * 4 + time, key -> glass(place, time).img());
        CellGrid.stamp(g, glass, LEFT * CELL, TOP * CELL, CELL);
    }

    private static Solid glass(int place, int time) {
        String[] c = COLORS[place][time];
        Solid d = new Solid(64, 64);
        d.oval("#8c98a6", 0.1, 32, 32, 29, 29);
        d.oval("#4c5664", 0.05, 32, 32, 22, 22);
        // the sky in four bands, the sea in three
        for (int i = 0; i < 4; i++) {
            band(d, mix(c[0], c[1], i / 3.0), 13 + i * 5, i == 3 ? HORIZON : 18 + i * 5);
        }
        for (int i = 0; i < 3; i++) {
            band(d, mix(c[2], c[3], i / 2.0), HORIZON + i * 6, i == 2 ? 52 : HORIZON + i * 6 + 6);
        }
        boolean night = time == 3;
        double[] at = {22, 30, 40, 40}; // where the sun or moon hangs: low and left, high, low and right
        double[] up = {29, 17, 29, 20};
        d.flat(place == 1 && !night ? mix(BODY[time], "#d8d8d8", 0.6) : BODY[time],
            m -> m.oval(at[time], up[time], 5.5, 5.5, 1));
        if (night) {
            d.flat(c[1], m -> m.oval(at[time] + 3, up[time] - 1, 4.6, 4.6, 1));
            d.flat("#fff6d8", m -> {
                m.oval(22, 20, 1, 1, 1);
                m.oval(30, 15, 1, 1, 1);
                m.oval(26, 27, 0.8, 0.8, 1);
                m.oval(46, 30, 0.8, 0.8, 1);
            });
        }
        String dark = mix(c[1], "#1d1420", 0.65);
        switch (place) {
            case 0 -> island(d, dark);
            case 1 -> wreck(d, dark);
            default -> crystals(d, night);
        }
        // the light dancing on the water
        d.flat(mix(BODY[time], c[2], 0.35), m -> {
            m.box(26, 38, 5, 1, 1);
            m.box(35, 42, 6, 1, 1);
            m.box(22, 46, 4, 1, 1);
        });
        d.flat("#ffffff", m -> m.poly(1, 20, 24, 26, 18, 27, 20, 21, 27));
        for (int i = 0; i < 8; i++) {
            double an = i * Math.PI / 4 + Math.PI / 8;
            d.flat("#f0d890", m -> m.oval(32 + Math.cos(an) * 26, 32 + Math.sin(an) * 26, 1.8, 1.8, 1));
        }
        return d;
    }

    /** Far land on the left, a little palm on it. */
    private static void island(Solid d, String dark) {
        d.flat(dark, m -> {
            m.poly(1, 14, HORIZON, 19, 30, 26, 28, 32, HORIZON);
            m.line(24, 28, 25, 21, 1, 1);
            m.poly(1, 25, 21, 19, 22, 21, 24, 25, 22, 29, 24, 31, 22);
        });
    }

    /** The broken mast of the old ship, a rag of sail on it. */
    private static void wreck(Solid d, String dark) {
        d.flat(dark, m -> {
            m.poly(1, 24, HORIZON, 27, 31, 41, 31, 44, HORIZON);
            m.line(33, 31, 34, 19, 2, 1);
            m.line(29, 24, 39, 22, 1, 1);
            m.poly(1, 34, 22, 39, 23, 36, 28, 34, 27);
        });
    }

    /** Glowing crystals standing at the horizon. */
    private static void crystals(Solid d, boolean night) {
        String glow = night ? "#9af4ff" : "#5ad0f0";
        String pink = night ? "#ff9ae8" : "#e86ac8";
        d.flat(glow, m -> m.poly(1, 15, HORIZON, 18, 25, 21, HORIZON));
        d.flat(pink, m -> m.poly(1, 22, HORIZON, 24, 28, 27, HORIZON));
        d.flat(glow, m -> m.poly(1, 42, HORIZON, 44, 29, 47, HORIZON));
        d.flat("#ffffff", m -> {
            m.box(18, 29, 1, 3, 1);
            m.box(24, 30, 1, 2, 1);
        });
    }

    /** A strip of the glass, cut to the round of it. */
    private static void band(Solid d, String hex, int from, int to) {
        Consumer<CellGrid> rows = m -> {
            for (int y = from; y < to; y++) {
                double half = Math.sqrt(19.0 * 19.0 - (y + 0.5 - 32) * (y + 0.5 - 32));
                m.box(32 - half, y, 2 * half, 1, 1);
            }
        };
        d.flat(hex, rows);
    }

    private static String mix(String a, String b, double t) {
        int x = Integer.parseInt(a.substring(1), 16);
        int y = Integer.parseInt(b.substring(1), 16);
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int p = (x >> shift) & 255;
            int q = (y >> shift) & 255;
            out |= (int) Math.round(p + (q - p) * t) << shift;
        }
        return String.format("#%06x", out);
    }
}
