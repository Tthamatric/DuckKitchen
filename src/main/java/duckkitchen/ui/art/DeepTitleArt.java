package duckkitchen.ui.art;

import static duckkitchen.ui.art.TitleWeather.block;
import static duckkitchen.ui.art.TitleWeather.rnd;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * What glows on the Glowing Deep title: the crystals breathing light, plankton shining where the
 * water is stirred, and jellyfish seen under the surface.
 */
final class DeepTitleArt {

    /** Where the back and the belly of the whale run: across, top, bottom. */
    private static final double[][] HULL = {{4, 42, 48}, {7, 34, 58}, {12, 28, 64}, {22, 21, 71}, {36, 17, 75},
        {52, 18, 74}, {66, 22, 69}, {80, 29, 60}, {92, 35, 51}, {102, 37, 45}, {110, 33, 41}, {117, 27, 35}};

    /** Dark to light, down the back and along the flank; then the belly. */
    private static final String[] BLUE = {"#242468", "#30348c", "#3c4cb0", "#4868cc", "#5c8ce0", "#80b4f0",
        "#b0dcff"};
    private static final String[] CREAM = {"#6c68a8", "#9490c4", "#bcb4dc", "#dcd4ec", "#f4ecf4", "#fffaf4"};

    private static final Image[] JELLIES = new Image[6];

    static {
        int[] cells = {20, 12, 24, 15, 21, 14};
        for (int i = 0; i < cells.length; i++) {
            JELLIES[i] = (i % 2 == 0 ? jelly(cells[i], "#b068e8", "#e8c0ff", "#7840b0", "#f0a0e8")
                    : jelly(cells[i], "#38b8d8", "#b0f4ff", "#2478a0", "#80e8f0")).image();
        }
    }

    private static final Image[] SPOUTS = {spout(0).image(), spout(1).image(), spout(2).image(),
        spout(3).image()};
    private static final Image[] BEADS = {bead(2).image(), bead(3).image()};
    private static final Image FOAM = foam().image();
    private static final Image WHALE = wholeWhale().image();
    private static final Image SUNK = sunk(WHALE);
    private static final Color[][] CURTAIN = {
        shades("#d0ffe0", "#48ff90", "#30e8b0", "#30b8e8", "#8070f0", "#c058d8"),
        shades("#f0d8ff", "#c878ff", "#a860f0", "#e060c0", "#f86898"),
        shades("#d8f8ff", "#50d8ff", "#4898ff", "#6870f0", "#9860e0")};

    private static Color[] shades(String... hex) {
        Color[] out = new Color[hex.length];
        for (int i = 0; i < hex.length; i++) {
            out[i] = Color.web(hex[i]);
        }
        return out;
    }

    private static final Map<Integer, Image> FRAMES = new HashMap<>();

    private DeepTitleArt() {
    }

    /** Draws the far layer with its crystals lit, and the light they cast. */
    static void crystals(GraphicsContext g, Image far, double ride, double t) {
        // one breath of light lasts four seconds, redrawn ten times a second
        int step = (int) (t * 10) % 40;
        Image glowing = FRAMES.computeIfAbsent(step, key -> lit(far, key / 10.0));
        CellGrid.stamp(g, glowing, 0, ride, 3);
        shine(g, t);
    }

    private static final double[][] AT = {{310, 272}, {858, 270}};

    private static final String[] HUE = {"#48f0e0", "#c088ff", "#48f0e0"};

    static double beat(int i, double t) {
        // all of them breathe as one
        return 0.5 + 0.5 * Math.sin(t * Math.PI / 2);
    }

    /** The far layer with its crystals lit from within: it stays behind the duck. */
    static Image lit(Image far, double t) {
        int w = (int) far.getWidth();
        int h = (int) far.getHeight();
        double cell = 3; // the scale the title scene stamps its layers at
                var out = new WritableImage(w, h);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color under = far.getPixelReader().getColor(x, y);
                int near = 0;
                double best = 9;
                for (int i = 0; i < AT.length; i++) {
                    double d = Math.hypot(x * cell - AT[i][0], (y * cell - AT[i][1]) * 1.2) / 84;
                    if (d < best) {
                        best = d;
                        near = i;
                    }
                }
                Color light = Color.web(HUE[near]);
                double b = beat(near, t);
                if (under.getOpacity() > 0.5) {
                    double k = best < 1 ? (0.06 + 0.36 * b) * (1 - best * 0.5) : 0;
                    out.getPixelWriter().setColor(x, y, under.interpolate(Color.web("#f0ffff"), k));
                } else if (best < 1) {
                    // steps of light, as the rest of the picture is shaded
                    double step = Math.ceil((1 - best) * 4) / 4;
                    out.getPixelWriter().setColor(x, y, light.deriveColor(0, 1, 1, step * (0.14 + 0.4 * b)));
                }
            }
        }
        return out;
    }

    static void shine(GraphicsContext g, double t) {
        for (int i = 0; i < AT.length; i++) {
            double b = beat(i, t);
            double x = AT[i][0];
            double y = AT[i][1];
            // wavering light on the water below
            for (int k = 0; k < 14; k++) {
                double wide = 54 - k * 3 + 8 * Math.sin(t * 3 + k);
                block(g, HUE[i], (0.6 - k * 0.038) * (0.35 + b * 0.65),
                        x - wide / 2 + 6 * Math.sin(t * 2.2 + k * 1.7), 327 + k * 9, wide, 3);
            }
            for (int m = 0; m < 7; m++) {
                double up = (t / 4 + rnd(m, i + 70)) % 1;
                block(g, HUE[i], 1 - up, x - 36 + rnd(m, i + 80) * 72, y - 20 - up * 90, 3, 3);
                if (up > 0.45 && up < 0.6) {
                    block(g, "#ffffff", 0.9, x - 36 + rnd(m, i + 80) * 72, y - 20 - up * 90, 3, 3);
                }
            }
        }
    }

    /**
     * A whole whale resting at the surface: back, blowhole and flukes in the air, the rest of it seen
     * wavering through the water, and a spout from the blowhole every seven seconds.
     */
    static void whale(GraphicsContext g, double t) {
        double left = 585;
        double water = 360 + Math.round(Math.sin(t * Math.PI / 2) * 1.5) * 2;
        double top = water - SURFACE * 2;
        int wide = (int) WHALE.getWidth();
        g.save();
        g.setImageSmoothing(false);
        TitleWeather.halo(g, left + wide, water + 24, 110, Color.web("#50e8f0"), 0.16);
        g.drawImage(WHALE, 0, 0, wide, SURFACE, left, top, wide * 2, SURFACE * 2);
        for (int row = SURFACE; row < (int) WHALE.getHeight(); row++) {
            double shift = row < SURFACE + 5 ? 0 : Math.round(Math.sin(t * Math.PI + row * 0.3) * 0.8) * 2;
            g.setGlobalAlpha(0.9 - (row - SURFACE) * 0.008);
            g.drawImage(SUNK, 0, row, wide, 1, left + shift, top + row * 2, wide * 2, 2);
        }
        g.setGlobalAlpha(1);
        fountain(g, t % 7, t, left + 42 * 2, top + 32, water);
        g.drawImage(FOAM, left - 3 + Math.round(Math.sin(t * 2) ) * 3, water - 12, FOAM.getWidth() * 3,
                FOAM.getHeight() * 3);
        g.restore();
    }

    /** The row of the whale's picture that lies on the surface. */
    private static final int SURFACE = 52;

    /** A colour from a ramp by how much light falls there, the steps meeting in a fine weave. */
    private static int tone(String[] ramp, double light, int x, int y) {
        double[] weave = {0, 0.5, 0.75, 0.25};
        double at = Math.clamp(light, 0, 1) * (ramp.length - 1) + weave[(x % 2) + (y % 2) * 2] - 0.375;
        return Solid.c(ramp[(int) Math.clamp(Math.round(at), 0, ramp.length - 1)]);
    }

    private static double at(double x, int side) {
        for (int i = 1; i < HULL.length; i++) {
            if (x <= HULL[i][0]) {
                double f = (x - HULL[i - 1][0]) / (HULL[i][0] - HULL[i - 1][0]);
                return HULL[i - 1][side] + (HULL[i][side] - HULL[i - 1][side]) * f;
            }
        }
        return HULL[HULL.length - 1][side];
    }

    /** A round whale side on, head to the left, shaded and glossed as the turtle is. */
    private static CellGrid wholeWhale() {
        int ink = Solid.c("#141840");
        CellGrid g = new CellGrid(142, 80);
        // the flukes, lit along their upper edges
        CellGrid flukes = new CellGrid(142, 80);
        GearArt.slab3(flukes, "#3c4cb0", 112, 31, 106, 24, 100, 12, 103, 8, 111, 11, 117, 18, 120, 23, 123, 15,
                130, 7, 139, 5, 141, 9, 137, 20, 129, 29, 119, 34);
        for (int x = 0; x < 142; x++) {
            for (int y = 0; y < 80; y++) {
                if (flukes.get(x, y) != 0) {
                    g.put(x, y, tone(BLUE, 0.85 - (y - 6) / 34.0, x, y));
                }
            }
        }
        // the body: a round form, the light coming from above and in front
        for (int x = 4; x <= 117; x++) {
            double top = at(x, 1);
            double low = at(x, 2);
            // the belly begins here, a soft line rising to the tail
            double belly = 51 + Math.sin(Math.min(1, x / 90.0) * Math.PI) * 6 - Math.max(0, x - 70) * 0.28;
            for (int y = (int) Math.round(top); y <= (int) Math.round(low); y++) {
                double v = (y - top) / Math.max(1, low - top);
                double up = 1 - 2 * v;
                double round = Math.sqrt(Math.max(0, 1 - up * up));
                double front = 1 - Math.abs(x - 34) / 100.0;
                double light = 0.92 - v * 1.15 + 0.22 * front * round - Math.max(0, 0.12 - v) * 1.6;
                if (y > belly) {
                    g.put(x, y, tone(CREAM, 0.25 + 0.75 * round * front + (v > 0.9 ? 0.25 : 0), x, y));
                } else {
                    g.put(x, y, tone(BLUE, v < 0.07 ? 0.85 : light, x, y));
                }
            }
            if (x > 5 && x < 96 && belly < low - 1) {
                g.put(x, (int) Math.round(belly), Solid.c("#20286c"));
                g.put(x, (int) Math.round(belly) + 1, Solid.c("#fffaf4"));
            }
        }
        // the pleats of the throat, each with its lit edge
        for (int i = 0; i < 4; i++) {
            for (int x = 14 + i * 6; x < 76 - i * 7; x++) {
                int y = (int) Math.round(61 + i * 3.6 + Math.sin((x - 10) / 84.0 * Math.PI) * 3.4);
                if (y < at(x, 2) - 1) {
                    g.put(x, y, Solid.c("#9490c4"));
                    g.put(x, y + 1, Solid.c("#fffaf4"));
                }
            }
        }
        g.outline(ink);
        // a starry back: a little constellation that shines, joined by faint lines
        int[][] star = {{50, 27}, {62, 33}, {71, 29}, {80, 40}, {90, 41}, {66, 44}, {56, 41}};
        for (int i = 0; i < star.length; i++) {
            if (i > 0) {
                g.line(star[i - 1][0], star[i - 1][1], star[i][0], star[i][1], 1, Solid.c("#6c94e0"));
            }
        }
        for (int i = 0; i < star.length; i++) {
            int x = star[i][0];
            int y = star[i][1];
            int big = i % 2 == 0 ? 2 : 1;
            g.box(x - big, y, big * 2 + 1, 1, Solid.c("#78fff0"));
            g.box(x, y - big, 1, big * 2 + 1, Solid.c("#78fff0"));
            g.put(x, y, Solid.c("#ffffff"));
        }
        // the gloss: a wet shine along the head and back
        g.line(20, 27, 30, 22, 3, Solid.c("#e8f8ff"));
        g.line(33, 21, 37, 20, 2, Solid.c("#e8f8ff"));
        g.box(16, 31, 2, 2, Solid.c("#ffffff"));
        g.line(92, 39, 100, 41, 2, Solid.c("#b0dcff"));
        g.line(127, 12, 134, 8, 2, Solid.c("#b0dcff"));
        g.line(106, 12, 111, 17, 2, Solid.c("#b0dcff"));
        // the near flipper, rounded, with pale freckles along it
        CellGrid flipper = new CellGrid(142, 80);
        GearArt.slab3(flipper, "#3c4cb0", 46, 57, 55, 54, 66, 59, 78, 68, 84, 76, 82, 79, 74, 79, 62, 74, 51, 66);
        for (int x = 0; x < 142; x++) {
            for (int y = 0; y < 80; y++) {
                if (flipper.get(x, y) != 0) {
                    flipper.put(x, y, tone(BLUE, 0.9 - (y - 54) / 30.0 - (x - 46) / 130.0, x, y));
                }
            }
        }
        flipper.outline(ink);
        flipper.line(52, 57, 66, 62, 2, Solid.c("#b0dcff"));
        for (int[] spot : new int[][] {{61, 68}, {68, 72}, {75, 75}}) {
            flipper.oval(spot[0], spot[1], 2, 1.5, Solid.c("#a0c8f8"));
        }
        CellGrid hole = new CellGrid(142, 80);
        PlaceProps.egg(hole, "#5874cc", 42, 18, 7, 3);
        hole.outline(ink);
        hole.line(38, 18, 46, 18, 1, ink);
        for (CellGrid part : new CellGrid[] {flipper, hole}) {
            for (int x = 0; x < 142; x++) {
                for (int y = 0; y < 80; y++) {
                    if (part.get(x, y) != 0) {
                        g.put(x, y, part.get(x, y));
                    }
                }
            }
        }
        // the eye, deep blue with two glints, under a soft lid; blush and smile
        for (int x = -8; x <= 8; x++) {
            for (int y = -9; y <= 9; y++) {
                double r = Math.hypot(x / 5.4, y / 6.2);
                if (r <= 1) {
                    g.put(24 + x, 41 + y, r > 0.78 ? ink : y > 1 ? Solid.c("#2c50a0") : Solid.c("#181430"));
                } else if (r <= 1.28 && y < 2) {
                    g.put(24 + x, 41 + y, Solid.c(y < -4 ? "#80b4f0" : "#20286c"));
                }
                if (Math.hypot(x + 1.8, y + 2.6) <= 2.3 || Math.hypot(x - 2.2, y - 2.8) <= 1.1) {
                    g.put(24 + x, 41 + y, Solid.c("#ffffff"));
                }
            }
        }
        for (int x = -6; x <= 6; x++) {
            for (int y = -3; y <= 3; y++) {
                double r = Math.hypot(x / 5.0, y / 2.6);
                if (r <= 1 && (r < 0.7 || (x + y) % 2 == 0)) {
                    g.put(31 + x, 51 + y, Solid.c("#f08cb8"));
                }
            }
        }
        return g;
    }

    /** The picture as it looks through the water. */
    private static Image sunk(Image art) {
        int w = (int) art.getWidth();
        int h = (int) art.getHeight();
        var out = new WritableImage(w, h);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color under = art.getPixelReader().getColor(x, y);
                Color seen = under.interpolate(Color.web("#2868b8"), 0.28);
                out.getPixelWriter().setColor(x, y, seen.deriveColor(0, 1, 1, under.getOpacity()));
            }
        }
        return out;
    }

    /**
     * A glowing jellyfish so many cells wide: a domed bell with a scalloped hem, a soft light inside,
     * frilled arms and fine threads.
     */
    static CellGrid jelly(int w, String bell, String lit, String dim, String arm) {
        int ink = Solid.c("#1d1430");
        double s = w / 48.0;
        int h = (int) (70 * s) + 2;
        CellGrid g = new CellGrid(w + 2, h);
        for (int i = 0; i < (w < 16 ? 4 : 6); i++) {
            double x = w * (0.18 + i * (w < 16 ? 0.21 : 0.128));
            for (int y = (int) (24 * s); y < h - 2 - i % 3 * 5 * s; y++) {
                g.put((int) Math.round(x + Math.sin(y * 0.2 / s + i * 1.4) * 3 * s), y, Solid.c(lit));
            }
        }
        CellGrid arms = new CellGrid(w + 2, h);
        for (int i = 0; i < 3; i++) {
            double x = (17 + i * 7) * s;
            GearArt.rod3(arms, arm, false, GearParts.bez(Math.max(0.6, 3 * s), Math.max(0.5, 1.2 * s), x, 22 * s,
                    x - (8 - i * 4) * s, 34 * s, x + (8 - i * 3) * s, 44 * s, x - (4 - i * 4) * s,
                    (58 - i % 2 * 8) * s));
        }
        if (w >= 18) {
            arms.outline(ink);
        }
        CellGrid top = new CellGrid(w + 2, h);
        double cx = w / 2.0;
        PlaceProps.egg(top, bell, cx, 18 * s, 21 * s, 16 * s);
        for (int x = 0; x < w + 2; x++) {
            for (int y = (int) Math.round(22 * s + Math.abs(Math.sin(x * 0.5 / s)) * 3 * s); y < h; y++) {
                top.put(x, y, 0);
            }
        }
        for (int x = 0; x < w + 2; x++) {
            for (int y = 0; y < h; y++) {
                if (top.get(x, y) != 0 && (y > 19 * s || x > cx + 4 * s
                        && Math.hypot((x - cx) / (21 * s), (y - 18 * s) / (16 * s)) > 0.75)) {
                    top.put(x, y, Solid.c(dim));
                }
            }
        }
        top.outline(ink);
        for (int x = 0; x < w + 2; x++) {
            for (int y = 0; y < h; y++) {
                double far = Math.hypot((x - cx + s) / (13 * s), (y - 14 * s) / (8 * s));
                if (far < 1 && top.get(x, y) != 0 && top.get(x, y) != ink && (far < 0.6 || (x + y) % 2 == 0)) {
                    top.put(x, y, Solid.c(lit));
                }
            }
        }
        top.line((int) (10 * s) + 1, (int) (13 * s), (int) (14 * s) + 1, (int) (7 * s) + 1, w < 18 ? 1 : 2,
                Solid.c("#ffffff"));
        for (CellGrid part : new CellGrid[] {arms, top}) {
            for (int x = 0; x < w + 2; x++) {
                for (int y = 0; y < h; y++) {
                    if (part.get(x, y) != 0) {
                        g.put(x, y, part.get(x, y));
                    }
                }
            }
        }
        return g;
    }

    /**
     * One blow, seven seconds apart: the jet shoots up, stands, sinks back into the blowhole, and the
     * water it threw falls in an arc and splashes.
     */
    private static void fountain(GraphicsContext g, double age, double t, double x, double base, double water) {
        double up = age < 0.45 ? Math.sin(age / 0.45 * Math.PI / 2) : age < 1.7 ? 1 : 1 - (age - 1.7) / 0.6;
        if (up > 0) {
            Image jet = SPOUTS[(int) (t * 9) % SPOUTS.length];
            g.drawImage(jet, x - 44, base - jet.getHeight() * 2 * up, jet.getWidth() * 2, jet.getHeight() * 2 * up);
        }
        for (int i = 0; i < 26; i++) {
            double s = age - 1.3 - rnd(i, 61) * 0.8;
            if (s < 0) {
                continue;
            }
            int side = i % 2 == 0 ? 1 : -1;
            double dx = x + side * (4 + rnd(i, 62) * 30 + (14 + rnd(i, 63) * 46) * s);
            double rise = 30 + rnd(i, 64) * 70;
            double y = base - 76 + rnd(i, 65) * 30 - rise * s + 260 * s * s;
            // on the whale's back it lands higher than on the sea
            double floor = Math.abs(dx - x) < 52 ? base + 2 : water;
            if (y < floor) {
                Image bead = BEADS[i % 3 == 0 ? 1 : 0];
                // a falling drop is drawn out long
                double stretch = Math.clamp(1 + (520 * s - rise) / 300, 1, 1.8);
                g.drawImage(bead, dx - bead.getWidth(), y - bead.getHeight() * stretch, bead.getWidth() * 2,
                        bead.getHeight() * 2 * stretch);
                continue;
            }
            // how long ago it struck
            double since = s - (rise + Math.sqrt(rise * rise + 1040 * (floor - (base - 76 + rnd(i, 65) * 30))))
                    / 520;
            if (since >= 0 && since < 0.3) {
                double fade = 1 - since / 0.3;
                block(g, "#e8ffff", fade, dx - 6 - since * 36, floor - 3 - since * 24, 3, 3);
                block(g, "#e8ffff", fade, dx + 3 + since * 36, floor - 3 - since * 24, 3, 3);
                block(g, "#a8f0f8", fade, dx - 6 - since * 20, floor, 12 + since * 40, 3);
            }
        }
    }

    /** A jet of water with a rolling crown; the frames make its sheen run upward. */
    private static CellGrid spout(int frame) {
        int ink = Solid.c("#1c4878");
        CellGrid g = new CellGrid(44, 46);
        double wob = frame % 2;
        GearArt.slab3(g, "#70d0ec", 19, 45, 20.5, 33, 19, 22, 20, 12, 24, 12, 25, 22, 23.5, 33, 25, 45);
        for (int side : new int[] {-1, 1}) {
            GearArt.rod3(g, "#90e4f4", false, GearParts.bez(3.6, 1.2, 22, 18, 22 + side * 4, 6, 22 + side * 13,
                    6 + wob, 22 + side * 17, 19 + wob * 2));
            GearArt.rod3(g, "#b8f4fc", false, GearParts.bez(2.8, 1, 22, 14, 22 + side * 2, 4, 22 + side * 7,
                    2 + wob, 22 + side * 10, 9 + wob * 2));
        }
        for (int[] puff : new int[][] {{22, 11, 5}, {18, 13, 3}, {26, 13, 3}, {22, 6, 3}}) {
            PlaceProps.egg(g, "#d8fcff", puff[0], puff[1] + (puff[0] == 22 ? 0 : wob), puff[2], puff[2] * 0.85);
        }
        g.outline(ink);
        // only the outside keeps its line: inside, the crown is one body of water
        for (int x = 1; x < 43; x++) {
            for (int y = 1; y < 24; y++) {
                if (g.get(x, y) != 0 && g.get(x - 1, y) != 0 && g.get(x + 1, y) != 0 && g.get(x, y - 1) != 0
                        && g.get(x, y + 1) != 0 && (g.get(x, y) & 0xff) < 0xa0) {
                    g.put(x, y, Solid.c("#b8f4fc"));
                }
            }
        }
        for (int k = 0; k < 3; k++) {
            // streaks running up the jet
            int y = 40 - (frame * 3 + k * 10) % 26;
            g.line(21, y, 21, y - 4, 1, Solid.c("#ffffff"));
            g.box(23, y - 8, 1, 2, Solid.c("#e0fcff"));
        }
        g.box(19, 9, 2, 2, Solid.c("#ffffff"));
        for (int side : new int[] {-1, 1}) {
            drop(g, 22 + side * 18, (int) (24 + wob * 2), 2);
            drop(g, 22 + side * 12, (int) (3 + wob), 2);
        }
        return g;
    }

    /** A single falling drop, so many cells in radius. */
    private static CellGrid bead(int r) {
        CellGrid g = new CellGrid(r * 2 + 3, r * 2 + 3);
        drop(g, r + 1, r + 1, r);
        return g;
    }

    /** A round bead of water with a glint. */
    private static void drop(CellGrid g, int x, int y, int r) {
        CellGrid bead = new CellGrid(g.wide, g.high);
        PlaceProps.egg(bead, "#a8f4f8", x, y, r, r);
        bead.outline(Solid.c("#1c4878"));
        bead.box(x - 1, y - 1, 1, 1, Solid.c("#ffffff"));
        for (int i = 0; i < g.wide; i++) {
            for (int j = 0; j < g.high; j++) {
                if (bead.get(i, j) != 0) {
                    g.put(i, j, bead.get(i, j));
                }
            }
        }
    }

    /** Puffs of foam where the water meets the body. */
    private static CellGrid foam() {
        CellGrid g = new CellGrid(94, 9);
        // a few uneven clumps at the nose, the flipper and the tail, open water between them
        double[][] puff = {{3, 5, 3}, {7, 6, 2}, {11, 6, 1.3}, {34, 6, 2.2}, {38, 5, 1.4}, {66, 6, 1.6},
            {71, 5, 3.4}, {76, 6, 2}, {83, 6, 1.2}};
        for (double[] p : puff) {
            PlaceProps.egg(g, "#d8f8ff", p[0], p[1], p[2], p[2] * 0.7);
        }
        g.outline(Solid.c("#2c5c90"));
        return g;
    }

    /**
     * The northern lights: curtains of upright rays with a bright lower hem, green fading up through
     * teal to violet, folding and brightening slowly; and now and then a falling star.
     */
    static void sky(GraphicsContext g, double t) {
        // hem height, how far it folds, tallest ray, strength
        double[][] curtain = {{122, 26, 112, 0.6}, {176, 18, 82, 0.46}, {86, 20, 70, 0.4}};
        g.save();
        for (int c = 0; c < curtain.length; c++) {
            double[] q = curtain[c];
            for (int x = 0; x < 960; x += 3) {
                double hem = q[0] + Math.sin(x / 170.0 + c * 2.4 + t * 0.14) * q[1]
                        + Math.sin(x / 59.0 - t * 0.1 + c) * q[1] * 0.3;
                double ray = 0.5 + 0.5 * Math.sin(x / 6.1 + Math.sin(x / 23.0 + t * 0.35 + c) * 2.4);
                double patch = Math.max(0, 0.45 + 0.55 * Math.sin(x / 131.0 + c * 1.9 - t * 0.22));
                double tall = q[2] * (0.45 + 0.35 * ray + 0.2 * Math.sin(x / 41.0 + c));
                for (int k = 0; k < tall; k += 3) {
                    double up = k / tall;
                    double strength = q[3] * patch * (0.5 + 0.5 * ray) * Math.pow(1 - up, 0.6) * (k == 0 ? 1.5 : 1);
                    g.setGlobalAlpha(Math.min(1, strength));
                    g.setFill(CURTAIN[c][(int) (up * CURTAIN[c].length)]);
                    g.fillRect(x, Math.floor((hem - k) / 3) * 3, 3, 3);
                }
            }
        }
        g.restore();
        double shoot = t % 5;
        if (shoot < 0.7) {
            for (int k = 0; k < 18; k++) {
                block(g, "#fff8d0", (1 - k / 18.0) * (1 - shoot), 820 - shoot * 340 + k * 9,
                        40 + shoot * 130 - k * 3, k == 0 ? 9 : 6, k == 0 ? 6 : 3);
            }
        }
    }

    /** The sky's lights on the sea and specks that shine. */
    static void shimmer(GraphicsContext g, double t) {
        String[] hue = {"#38f0c0", "#8878ff", "#48c8ff"};
        for (int i = 0; i < 90; i++) {
            double on = 0.5 + 0.5 * Math.sin(t * Math.PI / 2 + i * 1.7);
            block(g, hue[i % 3], 0.3 * on, rnd(i, 95) * 960 + Math.sin(t + i) * 6, 312 + rnd(i, 96) * 120,
                    12 + i % 3 * 6, 3);
        }
        for (int i = 0; i < 200; i++) {
            double on = Math.sin(t * Math.PI + i * 2.3);
            if (on > 0.2) {
                double near = rnd(i, 98);
                double x = (rnd(i, 97) * 960 + t * 12) % 960;
                block(g, i % 3 == 0 ? "#c8b0ff" : "#68fff0", Math.min(1, on * (0.8 + near * 0.5)), x,
                        318 + near * near * 216, near > 0.7 && i % 2 == 0 ? 6 : 3, 3);
            }
        }
    }

    /** Jellyfish under the surface: broken into wavering strips, and dim, so none seems to float. */
    static void under(GraphicsContext g, double t) {
        // middle across, middle down: clear of the signs, big near ones low, small far ones higher
        double[][] at = {{300, 490}, {330, 394}, {652, 480}, {758, 508}, {886, 462}, {100, 505}};
        g.save();
        g.setImageSmoothing(false);
        for (int i = 0; i < at.length; i++) {
            Image art = JELLIES[i];
            // the bell draws in and the animal is pushed up, then it opens and sinks: never bent
            double beat = Math.max(0, Math.sin(t * 2.2 + i * 1.7));
            double wide = art.getWidth() * 3 * (1 - 0.1 * beat);
            double high = art.getHeight() * 3 * (1 + 0.05 * beat);
            double x = at[i][0] + Math.sin(t * 0.4 + i * 2) * 8 - wide / 2;
            double y = at[i][1] - beat * 6 - art.getHeight() * 1.5;
            int rows = (int) art.getHeight();
            for (int row = 0; row < rows; row++) {
                double deep = (double) row / rows;
                // only the trailing threads drift, and by no more than one cell
                double shift = deep < 0.5 ? 0 : Math.round(Math.sin(t * 2 + row * 0.16 + i) * 0.7) * 3;
                // the water swallows the light the further down it is
                g.setGlobalAlpha(0.72 - deep * 0.45);
                g.drawImage(art, 0, row, art.getWidth(), 1, x + shift, y + row * high / rows, wide,
                        high / rows + 0.4);
            }
            g.setGlobalAlpha(1);
            // the ripples of the surface pass over it, so it lies beneath them
            for (int k = 0; k < 5; k++) {
                double line = Math.floor((y + high * (0.08 + k * 0.19)) / 3) * 3;
                double slide = Math.round(Math.sin(t * 1.5 + k * 2.1 + i) * 4) * 3;
                g.setFill(Color.web(k % 2 == 0 ? "#22367c" : "#6c94dc", k % 2 == 0 ? 0.7 : 0.45));
                g.fillRect(x - 9 + slide + k % 3 * 6, line, wide * (k % 2 == 0 ? 1 : 0.6), 3);
            }
        }
        g.restore();
    }

    static void plankton(GraphicsContext g, double t) {
        // the three posts, then the float
        double[][] stirred = {{52, 522, 34}, {148, 522, 34}, {244, 522, 34}, {364, 438, 30}};
        for (int i = 0; i < stirred.length; i++) {
            double x = stirred[i][0];
            double y = stirred[i][1];
            double reach = stirred[i][2];
            double swell = 0.5 + 0.5 * Math.sin(t * Math.PI / 2 + i * 1.6);
            g.setFill(Color.web("#40e8ff", 0.10 + 0.14 * swell));
            g.fillOval(x - reach, y - reach * 0.3, reach * 2, reach * 0.6);
            for (int n = 0; n < 16; n++) {
                double turn = rnd(n, i + 40) * Math.PI * 2 + t * (0.2 + rnd(n, i + 41) * 0.3);
                double out = 0.35 + rnd(n, i + 42) * 0.9;
                double on = 0.55 + 0.45 * Math.sin(t * Math.PI + n * 2.1);
                block(g, n % 3 == 0 ? "#d8ffff" : "#48f0f0", on, x + Math.cos(turn) * reach * out,
                        y + Math.sin(turn) * reach * 0.32 * out, n % 5 == 0 ? 6 : 3, 3);
            }
        }
        for (int i = 0; i < 70; i++) {
            double on = Math.sin(t * Math.PI / 2 + i * 2.3);
            if (on > 0.3) {
                double x = (rnd(i, 93) * 960 + t * 8) % 960;
                double y = 330 + rnd(i, 94) * 204;
                block(g, i % 4 == 0 ? "#b8a0ff" : "#58f8e8", on, x, y, i % 9 == 0 ? 6 : 3, 3);
            }
        }
    }
}
