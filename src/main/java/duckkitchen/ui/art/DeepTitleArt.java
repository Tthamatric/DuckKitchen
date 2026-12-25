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

    private static final Image JELLY = DeepMap.moonJelly().image();
    private static final Image SHAPE = BigShadow.image(BigShadow.Kind.WHALE, 1, true);
    private static final Image BACK = back().image();
    private static final Image SPOUT = spout().image();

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

    private static final double[][] AT = {{180, 270}, {560, 290}, {650, 292}};

    private static final String[] HUE = {"#48f0e0", "#c088ff", "#48f0e0"};

    static double beat(int i, double t) {
        return 0.5 + 0.5 * Math.sin(t * Math.PI / 2 + i * 2.1);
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
                for (int i = 0; i < 3; i++) {
                    double d = Math.hypot(x * cell - AT[i][0], (y * cell - AT[i][1]) * 1.2) / 84;
                    if (d < best) {
                        best = d;
                        near = i;
                    }
                }
                Color light = Color.web(HUE[near]);
                double b = beat(near, t);
                if (under.getOpacity() > 0.5) {
                    double k = best < 1 ? (0.12 + 0.6 * b) * (1 - best * 0.5) : 0;
                    out.getPixelWriter().setColor(x, y, under.interpolate(light, k));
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
        for (int i = 0; i < 3; i++) {
            double b = beat(i, t);
            double x = AT[i][0];
            double y = AT[i][1];
            // wavering light on the water below
            for (int k = 0; i > 0 && k < 14; k++) {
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
     * A whale at the surface: its glowing shape under the water, the top of its back above it, and a
     * spout that shoots up every seven seconds.
     */
    static void whale(GraphicsContext g, double t) {
        double left = 600;
        double water = 348 + Math.round(Math.sin(t * Math.PI / 2)) * 3;
        g.save();
        g.setImageSmoothing(false);
        Image under = SHAPE;
        double wide = under.getWidth() * 3;
        double high = under.getHeight() * 2.4;
        TitleWeather.halo(g, left + wide / 2, water + high / 2, wide * 0.4, Color.web("#50e8f0"), 0.14);
        g.setGlobalAlpha(0.6);
        double strip = under.getHeight() / 20.0;
        for (int row = 0; row < 20; row++) {
            double shift = Math.round(Math.sin(t * Math.PI + row * 0.7) * 1.4) * 3;
            g.drawImage(under, 0, row * strip, under.getWidth(), strip, left - 24 + shift, water + row * high / 20,
                    wide, high / 20 + 0.5);
        }
        g.setGlobalAlpha(1);
        CellGrid.stamp(g, BACK, left + 42, water - 60, 3);
        double age = t % 7;
        if (age < 3.6) {
            // it shoots up fast, stands, and thins away
            double up = Math.min(1, age / 0.45);
            g.setGlobalAlpha(Math.min(1, (3.6 - age) / 0.8));
            g.drawImage(SPOUT, left + 48, water - 36 - SPOUT.getHeight() * 3 * up, SPOUT.getWidth() * 3,
                    SPOUT.getHeight() * 3 * up);
            g.setGlobalAlpha(1);
        }
        g.setFill(Color.web("#c8fcff", 0.8));
        for (int i = 0; i < 16; i++) {
            g.fillRect(left + 30 + i * 14.4, water + (i % 3 - 1) * 3 + Math.round(Math.sin(t * 3 + i)) * 3, 12, 3);
        }
        g.restore();
    }

    /** Only the top of the back and the blowhole. */
    private static CellGrid back() {
        CellGrid g = new CellGrid(70, 22);
        PlaceProps.egg(g, "#3c3c88", 34, 24, 32, 17);
        PlaceProps.egg(g, "#4c50a0", 28, 17, 20, 9);
        PlaceProps.egg(g, "#4c50a0", 24, 9, 7, 4);
        PlaceProps.egg(g, "#7478c4", 24, 13, 9, 2.4);
        GearArt.slab3(g, "#3c3c88", 50, 14, 57, 6, 59, 16);
        g.outline(Solid.c("#1d1420"));
        g.line(21, 7, 27, 7, 1, Solid.c("#1d1420"));
        for (int[] at : new int[][] {{40, 14}, {46, 17}, {37, 19}, {14, 18}}) {
            g.box(at[0], at[1], 2, 1, Solid.c("#8cf0e8"));
        }
        return g;
    }

    /** A column of water that opens into two falling plumes. */
    private static CellGrid spout() {
        CellGrid g = new CellGrid(44, 46);
        GearArt.slab3(g, "#b8f4f0", 20, 45, 21, 20, 23, 20, 25, 45);
        for (int side : new int[] {-1, 1}) {
            for (int i = 0; i < 9; i++) {
                double f = i / 8.0;
                PlaceProps.egg(g, "#d8fcf8", 22 + side * f * 17, 18 - Math.sin(f * Math.PI) * 13 + f * f * 9,
                        4.6 - f * 2.8, 4 - f * 2.4);
            }
        }
        PlaceProps.egg(g, "#ffffff", 22, 17, 5, 5);
        g.outline(Solid.c("#2c5c80"));
        for (int[] at : new int[][] {{3, 30}, {40, 31}, {8, 36}, {35, 38}, {15, 3}, {30, 2}}) {
            g.box(at[0], at[1], 2, 2, Solid.c("#d8fcf8"));
        }
        return g;
    }

    /** Jellyfish under the surface: broken into wavering strips, and dim, so none seems to float. */
    static void under(GraphicsContext g, double t) {
        // middle across, middle down, width
        double[][] at = {{600, 502, 64}, {928, 396, 40}, {896, 504, 72}};
        g.save();
        g.setImageSmoothing(false);
        for (int i = 0; i < at.length; i++) {
            double wide = at[i][2];
            // the glowing kind of the deep, not the one that is caught and cooked
            Image art = JELLY;
            double high = wide * art.getHeight() / art.getWidth();
            double x = at[i][0] + Math.sin(t * Math.PI / 4 + i * 2) * 14 - wide / 2;
            double y = at[i][1] + Math.sin(t * Math.PI / 2 + i) * 5 - high / 2;
            TitleWeather.halo(g, x + wide / 2, y + high / 2, wide * 0.7, Color.web(i == 1 ? "#b890ff" : "#60f0e8"),
                    0.22 + 0.1 * Math.sin(t * Math.PI + i * 2));
            double strip = art.getHeight() / 14;
            g.setGlobalAlpha(0.45);
            for (int row = 0; row < 14; row++) {
                double shift = Math.round(Math.sin(t * Math.PI + row * 0.8 + i) * 1.4) * 3;
                g.drawImage(art, 0, row * strip, art.getWidth(), strip, x + shift, y + row * high / 14, wide,
                        high / 14 + 0.5);
            }
            g.setGlobalAlpha(1);
            // the surface runs across it
            g.setFill(Color.web("#8ca8e8", 0.45));
            for (int k = 0; k < 4; k++) {
                double line = y + high * (0.2 + k * 0.22);
                g.fillRect(x + Math.sin(t * 1.7 + k * 2 + i) * 9, Math.floor(line / 3) * 3, wide * 0.8, 3);
            }
        }
        g.restore();
    }

    /** Plankton that shines round the posts and the float and in drifts on the water. */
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
