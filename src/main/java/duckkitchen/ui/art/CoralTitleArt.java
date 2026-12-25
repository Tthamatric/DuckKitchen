package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.DeepMap.finish;
import static duckkitchen.ui.art.GearArt.rod3;
import static duckkitchen.ui.art.GearArt.slab3;
import static duckkitchen.ui.art.GearParts.SHINE;
import static duckkitchen.ui.art.GearParts.bez;
import static duckkitchen.ui.art.GearParts.mark;
import static duckkitchen.ui.art.PlaceProps.egg;
import static duckkitchen.ui.art.PlaceProps.gloss;
import static duckkitchen.ui.art.TitleArt.dab;

import duckkitchen.logic.creature.FishSpecies;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * What lives round the pier of the Coral Island title: two islands and a sailing boat out on the
 * water, a coral reef with clownfish, and two turtles.
 */
final class CoralTitleArt {

    private static final String INK = "#241c34";

    private CoralTitleArt() {
    }

    /** The islands and the boat, drawn before the duck so that the fishing line passes over them. */
    static void behind(GraphicsContext g, double t, boolean snowy) {
        TitleArt.seat(g, TitleArt.frame("islet", snowy, t, at -> island(false, at)), 274, 106, 4, t, true);
        TitleArt.seat(g, TitleArt.frame("island", snowy, t, at -> island(true, at)), 186, 117, 5, t, true);
        TitleArt.seat(g, TitleArt.frame("boat", snowy, t, CoralTitleArt::boat),
                82 + TitleArt.wave(t, 0.5, 0) * 4, 120 + Math.round(TitleArt.wave(t, 1, 0)), 5, t, false);
    }

    /** The reef, the fish and the turtles. */
    static void front(GraphicsContext g, double t) {
        reef(g, t);
        g.setImageSmoothing(false);
        double ride = Math.round(TitleArt.wave(t, 1, 0));
        hover(g, t, 196, 396, 26, 2, 0, true);
        hover(g, t + 0.8, 724, 340, 22, 1, 2, false);
    }

    private static void sprite(GraphicsContext g, String name, double t,
            java.util.function.DoubleFunction<CellGrid> art, double left, double foot) {
        TitleArt.Frame f = TitleArt.frame(name, false, t, art);
        g.drawImage(f.image(), left * 3, (foot - f.grid().high) * 3, f.grid().wide * 3,
                f.grid().high * 3);
    }

    private static void reef(GraphicsContext g, double t) {
        sprite(g, "weed a", t, at -> weed(at, 1), 196, 176);
        sprite(g, "weed b", t, at -> weed(at, 3), 300, 172);
        sprite(g, "fan", t, at -> branch("#8890d0", "#d0d8ff", at + 1), 214, 170);
        sprite(g, "tubes", 0, at -> tubes(), 280, 170);
        sprite(g, "rock a", 0, at -> rock(56, 18, "#545c88", "#6c74a0"), 194, 182);
        sprite(g, "rock b", 0, at -> rock(64, 16, "#5c6490", "#747cac"), 236, 183);
        sprite(g, "rock c", 0, at -> rock(40, 20, "#545c88", "#6c74a0"), 286, 182);
        sprite(g, "orange coral", t, at -> branch("#f07850", "#ffd0a8", at), 198, 176);
        sprite(g, "brain", 0, at -> brain(), 232, 178);
        sprite(g, "anemone", t, at -> anemone(at), 254, 176);
        sprite(g, "pink coral", t, at -> branch("#e05890", "#ffc0dc", at + 2), 290, 181);
        // in front of the coral, where they can be seen
        double wide = FishSpecies.CLOWNFISH.getCategory().getRadius() * 2.8;
        // low among the coral, with the water running across them
        double[][] home = {{694, 470, 0.55}, {832, 456, 0.7}};
        for (int i = 0; i < home.length; i++) {
            double x = home[i][0];
            double y = home[i][1];
            TitleArt.fish(g, FishSpecies.CLOWNFISH, x, y, wide, 14, home[i][2], t + i * 2.6);
            g.setFill(Color.web("#bff4f0", 0.4));
            for (int k = 0; k < 3; k++) {
                double shift = Math.round(Math.sin(t * 1.7 + k * 2 + i) * 4) * 3;
                g.fillRect(x - 30 + shift + k * 6, y - 12 + k * 12, 45, 3);
            }
        }
        CellGrid.stamp(g, TitleArt.frame("starfish", false, 0, at -> starfish(false)).image(),
                690, 512, 36.0 / 32);
        for (int i = 0; i < 9; i++) {
            double up = (t * 0.25 + i * 0.37) % 1;
            g.setFill(Color.web("#f0fcff", 0.9 - up * 0.6));
            g.fillRect(640 + i % 5 * 48 + Math.round(Math.sin(t * 4 + i)) * 3, 500 - up * 90, 6, 6);
        }
    }

    /** A frond along a curve: smooth on top, cut into leaflets underneath. */
    static void frond(CellGrid g, String color, double x, double y, double mx, double my, double ex, double ey) {
        int n = 10;
        double[] p = new double[(n + 1) * 4];
        for (int i = 0; i <= n; i++) {
            double f = i / (double) n;
            double px = (1 - f) * (1 - f) * x + 2 * (1 - f) * f * mx + f * f * ex;
            double py = (1 - f) * (1 - f) * y + 2 * (1 - f) * f * my + f * f * ey;
            double deep = i % 2 == 0 ? 1.2 : 5.4;
            p[i * 2] = px;
            p[i * 2 + 1] = py - 1;
            p[(2 * n + 1 - i) * 2] = px;
            p[(2 * n + 1 - i) * 2 + 1] = py + deep * (1 - f * 0.7);
        }
        slab3(g, color, p);
        for (double f = 0.1; f < 0.85; f += 0.03) {
            double px = (1 - f) * (1 - f) * x + 2 * (1 - f) * f * mx + f * f * ex;
            double py = (1 - f) * (1 - f) * y + 2 * (1 - f) * f * my + f * f * ey;
            dab(g, "#8cd860", px, py, 0.5, 0.5);
        }
    }

    /** The trunk stands still; only the ends of the leaves move, slowly. */
    static void palm(CellGrid g, double x, double y, double tx, double ty, double bow, double t) {
        rod3(g, "#a87048", false, bez(2.8, 1.8, x, y, x + bow, y - (y - ty) * 0.35, x + bow, ty + (y - ty) * 0.3,
                tx, ty));
        double breeze = Math.round(TitleArt.wave(t, 1, tx));
        double[][] ends = {{-18, 3}, {17, 2}, {-13, -9}, {14, -8}, {6, -13}, {-9, 8}, {10, 9}};
        for (int i = 0; i < ends.length; i++) {
            frond(g, i >= 2 && i <= 4 ? "#2c7448" : "#40a050", tx, ty, tx + ends[i][0] * 0.55,
                    ty + ends[i][1] * 0.5 - 7, tx + ends[i][0] + breeze, ty + ends[i][1]);
        }
        egg(g, "#8c5428", tx - 1.6, ty + 2, 2.2, 2.2);
        egg(g, "#a86830", tx + 2, ty + 2.4, 2.2, 2.2);
    }

    /** Rock under sand under green, cut flat where the sea covers it. */
    static CellGrid island(boolean big, double t) {
        CellGrid g = big ? new CellGrid(76, 64) : new CellGrid(46, 46);
        if (big) {
            slab3(g, "#7c6c78", 2, 63, 7, 55, 16, 51, 30, 49, 52, 49, 63, 52, 66, 47, 71, 50, 74, 63);
            slab3(g, "#f4d894", 4, 59, 12, 51, 28, 47, 50, 47, 62, 51, 69, 58, 40, 60);
            for (int[] b : new int[][] {{23, 45, 6}, {33, 43, 8}, {45, 44, 7}, {53, 46, 4}}) {
                egg(g, "#3c8c4c", b[0], b[1], b[2], b[2] * 0.6);
            }
            palm(g, 34, 45, 20, 17, -5, t);
            palm(g, 42, 45, 57, 25, 7, t + 1.5);
            egg(g, "#f07858", 26, 55, 2.4, 1.5);
            egg(g, "#9098b0", 56, 55, 4, 2.6);
        } else {
            slab3(g, "#7c6c78", 2, 45, 7, 39, 15, 35, 31, 35, 36, 32, 41, 37, 44, 45);
            slab3(g, "#f4d894", 3, 43, 12, 35, 30, 34, 40, 42, 22, 44);
            egg(g, "#3c8c4c", 20, 33, 6, 3.6);
            palm(g, 24, 32, 22, 13, 5, t + 2.4);
        }
        finish(g, INK);
        ledges(g);
        return g;
    }

    /** Ledges in the rock. */
    private static void ledges(CellGrid g) {
        for (int x = 8; x < g.wide - 8; x += 9) {
            int y = g.high - 5 - x % 3;
            for (int k = 0; k < 5; k++) {
                dab(g, "#584c60", x + k, y + k * 0.3, 0.5, 0.5);
            }
        }
    }

    static CellGrid boat(double t) {
        CellGrid g = new CellGrid(52, 52);
        double flap = TitleArt.wave(t, 3, 0) * 1.6;
        double belly = TitleArt.wave(t, 1, 0) * 1.2;
        rod3(g, "#9c6844", false, 25, 3, 1, 25, 38, 1.4);
        slab3(g, "#fdf4dc", 27, 6, 35 + belly, 13, 41 + belly, 23, 43 + belly, 34, 27, 34);
        slab3(g, "#e0585c", 27, 18, 38.4 + belly, 19, 40.6 + belly, 25, 27, 25);
        slab3(g, "#f4e0b8", 23, 9, 23, 34, 5, 34, 13 - belly, 22);
        slab3(g, "#38c0a8", 26, 1, 37, 3 + flap, 33, 4 + flap * 0.5, 26, 7);
        slab3(g, "#b86c38", 2, 37, 50, 37, 44, 48, 10, 48);
        rod3(g, "#e8b060", true, 2, 37.5, 1.6, 50, 37.5, 1.6);
        rod3(g, "#fdf4dc", false, 8, 42, 0.9, 45, 42, 0.9);
        for (int x : new int[] {16, 26, 36}) {
            egg(g, "#8cd8f0", x, 45, 1.8, 1.8);
        }
        finish(g, INK);
        mark(g, 0xFFb89868, 0.6, 29, 10, 36 + belly, 32);
        mark(g, 0xFFb89868, 0.6, 21, 12, 12, 32);
        return g;
    }

    static CellGrid rock(int wide, int high, String base, String top) {
        CellGrid g = new CellGrid(wide, high);
        egg(g, base, wide / 2.0, high - 1, wide / 2.0 - 1, high - 3);
        egg(g, top, wide * 0.4, high * 0.55, wide * 0.25, high * 0.25);
        finish(g, "#241c34");
        return g;
    }

    /** Branches that fork and end in round tips. */
    static CellGrid branch(String color, String tip, double t) {
        CellGrid g = new CellGrid(34, 40);
        double s = TitleArt.wave(t, 1, 0);
        double[][] ends = {{5 + s, 16}, {11 + s, 5}, {20 + s, 9}, {29 + s, 14}, {27 + s, 27}};
        rod3(g, color, false, bez(4.4, 2.4, 17, 39, 16, 32, 15, 24, ends[1][0], ends[1][1]));
        rod3(g, color, false, bez(3.4, 2.2, 16, 32, 8, 30, 5, 24, ends[0][0], ends[0][1]));
        rod3(g, color, false, bez(3.4, 2.2, 16, 28, 21, 22, 20, 16, ends[2][0], ends[2][1]));
        rod3(g, color, false, bez(3.4, 2.2, 17, 35, 26, 30, 28, 22, ends[3][0], ends[3][1]));
        rod3(g, color, false, bez(2.6, 2, 24, 27, 27, 28, 28, 28, ends[4][0], ends[4][1]));
        for (double[] e : ends) {
            egg(g, tip, e[0], e[1], 2.8, 2.8);
        }
        finish(g, "#241c34");
        return g;
    }

    static CellGrid brain() {
        CellGrid g = new CellGrid(30, 22);
        egg(g, "#f0b848", 15, 14, 13.5, 11);
        finish(g, "#241c34");
        for (int i = 0; i < 4; i++) {
            for (double x = 4; x < 27; x += 0.5) {
                double y = 7 + i * 4 + Math.sin(x * 0.9 + i * 2) * 1.4;
                if (Math.hypot((x - 15) / 12, (y - 14) / 9.5) < 1) {
                    g.put((int) x, (int) Math.round(y), Solid.c("#b87828"));
                }
            }
        }
        dab(g, "#fff0b0", 9, 8, 1.6, 1);
        return g;
    }

    /** Tubes in a bunch, each with its dark mouth. */
    static CellGrid tubes() {
        CellGrid g = new CellGrid(30, 34);
        int[][] tube = {{8, 14, 4}, {21, 9, 5}, {15, 20, 4}};
        for (int[] p : tube) {
            rod3(g, "#9868d0", false, 15, 33, p[2], p[0], p[1], p[2]);
            egg(g, "#c8a0f0", p[0], p[1], p[2] + 0.6, p[2] * 0.6);
        }
        finish(g, "#241c34");
        for (int[] p : tube) {
            dab(g, "#3c2460", p[0], p[1], p[2] * 0.55, p[2] * 0.3);
        }
        return g;
    }

    static CellGrid anemone(double t) {
        CellGrid g = new CellGrid(40, 30);
        egg(g, "#b84868", 20, 26, 11, 6);
        for (int i = 0; i < 9; i++) {
            double a = Math.PI + 0.25 + i * (Math.PI - 0.5) / 8;
            double lean = TitleArt.wave(t, 1, i * 0.8) * 1.5;
            double ex = 20 + Math.cos(a) * 16 + lean;
            double ey = 25 + Math.sin(a) * 17;
            rod3(g, i % 2 == 0 ? "#f87898" : "#f89cb0", false,
                    bez(2.4, 1.8, 20 + (i - 4) * 1.4, 25, 20 + (i - 4) * 3, 16, ex - lean, ey + 3, ex, ey));
            egg(g, "#ffd8e0", ex, ey, 2.2, 2.2);
        }
        finish(g, "#241c34");
        return g;
    }

    static CellGrid weed(double t, int seed) {
        CellGrid g = new CellGrid(20, 40);
        double s = TitleArt.wave(t, 1, seed) * 2;
        rod3(g, "#38a070", false, bez(2.6, 1.2, 10, 39, 4, 28, 14 + s, 18, 9 + s, 3));
        rod3(g, "#58c088", false, bez(2, 1, 11, 39, 18, 30, 8 + s, 22, 15 + s, 13));
        finish(g, "#241c34");
        return g;
    }

    static CellGrid starfish(boolean ridges) {
        CellGrid g = new CellGrid(32, 32);
        double[] p = new double[30];
        for (int i = 0; i < 15; i++) {
            // three points to an arm: two make a round tip, one the valley after it
            int arm = i / 3;
            int part = i % 3;
            double a = -Math.PI / 2 + arm * Math.PI * 2 / 5 + (part == 0 ? -0.14 : part == 1 ? 0.14 : Math.PI / 5);
            double r = part == 2 ? 6.8 : 14;
            p[i * 2] = 16 + Math.cos(a) * r;
            p[i * 2 + 1] = 17 + Math.sin(a) * r;
        }
        slab3(g, "#f08850", p);
        if (ridges) {
            for (int i = 0; i < 5; i++) {
                double a = -Math.PI / 2 + i * Math.PI * 2 / 5;
                mark(g, SHINE, 0.8, 16, 17, 16 + Math.cos(a) * 9, 17 + Math.sin(a) * 9);
            }
        }
        gloss(g, 13, 13, 1.8, 1.4);
        finish(g, INK);
        return g;
    }

    /** A swimmer at the surface: below the line it is tinted and wavers. */
    /**
     * A turtle paddling where it is: each stroke pushes it on and it slips back, and it rises and dips
     * through the water line. It never turns round.
     */
    private static void hover(GraphicsContext g, double t, double middle, double y, double reach, double k,
            double offset, boolean right) {
        double side = right ? 1 : -1;
        double x = middle + Math.sin(t * Math.PI / 8 + offset) * reach + Math.sin(t * Math.PI) * 3 * k * side;
        double down = y + Math.sin(t * Math.PI / 2 + offset) * 3 * k;
        Image art = TurtleArt.frame(0, t);
        double wide = art.getWidth() * k;
        for (int i = 0; i < 6; i++) {
            double age = (t * 0.5 + i / 6.0) % 1;
            g.setFill(Color.web("#f4fcff", 0.55 * (1 - age)));
            g.fillRect(x - side * (wide * 0.3 + age * 36 * k), down + art.getHeight() * k * 0.5 + (i % 2) * age * 15,
                    9, 3);
        }
        swim(g, art, x - wide / 2, down, k, 0.55 + 0.17 * Math.sin(t * 0.45 + offset), t + offset, right);
    }

    static void swim(GraphicsContext g, Image art, double x, double y, double k, double line, double t,
            boolean flip) {
        int w = (int) art.getWidth();
        int h = (int) art.getHeight();
        WritableImage wet = new WritableImage(w, h);
        for (int px = 0; px < w; px++) {
            for (int py = 0; py < h; py++) {
                Color c = art.getPixelReader().getColor(px, py);
                if (py > h * line && c.getOpacity() > 0.3) {
                    c = c.interpolate(Color.web("#30b0c0"), 0.4);
                }
                wet.getPixelWriter().setColor(flip ? w - 1 - px : px, py, c);
            }
        }
        for (int row = 0; row < h; row += 2) {
            double shift = row > h * line ? Math.round(Math.sin(t * Math.PI + row * 0.25) * 1.5) * k : 0;
            g.drawImage(wet, 0, row, w, 2, x + shift, y + row * k, w * k, 2 * k);
        }
        for (int i = 0; i < 14; i++) {
            double life = (t * 0.6 + Solid.noise(i, 61)) % 1;
            g.setFill(Color.web("#f4fcff", Math.sin(life * Math.PI) * 0.85));
            g.fillRect(x + w * k * (0.05 + 0.9 * Solid.noise(i, 62)), y + h * k * line + (i % 3) * 3,
                    6 + i % 3 * 3, 3);
        }
    }
}
