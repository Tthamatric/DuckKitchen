package duckkitchen.ui.art;

import static duckkitchen.ui.art.DeepMap.finish;
import static duckkitchen.ui.art.GearArt.rod3;
import static duckkitchen.ui.art.GearArt.slab3;
import static duckkitchen.ui.art.GearParts.SHADOW;
import static duckkitchen.ui.art.GearParts.bez;
import static duckkitchen.ui.art.GearParts.mark;
import static duckkitchen.ui.art.PlaceProps.egg;
import static duckkitchen.ui.art.TitleArt.dab;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * The Shipwreck Bay title: a lighthouse with its sweeping beam, a wreck with a sailor's bones
 * waving from the rail, and a small ghost that keeps the duck company.
 */
final class WreckTitleArt {

    private static final String INK = "#241c34";

    private WreckTitleArt() {
    }

    /** The lighthouse and the wreck, drawn before the pier. */
    static void behind(GraphicsContext g, double t, boolean snowy) {
        TitleArt.seat(g, TitleArt.frame("lighthouse", snowy, 0, at -> lighthouse()), 179, 118, 6, t, false);
        double turn = TitleArt.wave(t, 1, 0);
        g.setFill(Color.web("#fff0a0", 0.22));
        g.fillPolygon(new double[] {603, 603 + turn * 300, 603 + turn * 300},
                new double[] {198, 168, 232}, 3);
        double ride = Math.round(TitleArt.wave(t, 1, 0));
        TitleArt.seat(g, TitleArt.frame("wreck", snowy, t, WreckTitleArt::wreck), 222, 144 + ride, 6, t, false);
        g.drawImage(TitleArt.frame("bones", false, t, WreckTitleArt::bones).image(),
                (222 + 6) * 3, (144 + ride - 56) * 3, 90, 120);
    }

    /** The ghost, drawn in front of everything on the pier. */
    static void front(GraphicsContext g, double t) {
        haunt(g, 4, 108, t);
    }

    static CellGrid lighthouse() {
        CellGrid g = new CellGrid(44, 68);
        egg(g, "#646c88", 22, 62, 20, 6);
        egg(g, "#808aa4", 14, 59, 9, 6);
        egg(g, "#9098b0", 31, 60, 10, 5.4);
        slab3(g, "#f4ecdc", 15, 23, 29, 23, 33, 58, 11, 58);
        slab3(g, "#e0484c", 14, 31, 30, 31, 30.8, 39, 13.2, 39);
        slab3(g, "#e0484c", 12.4, 47, 31.6, 47, 32.4, 54, 11.6, 54);
        slab3(g, "#7c4c30", 19, 58, 19, 50, 22, 48, 25, 50, 25, 58);
        egg(g, "#6cb8d8", 22, 27, 1.8, 2.2);
        egg(g, "#6cb8d8", 22, 43, 1.8, 2.2);
        slab3(g, "#4a4060", 11, 20, 33, 20, 32, 23.6, 12, 23.6);
        slab3(g, "#ffe478", 16, 11, 28, 11, 28, 20, 16, 20);
        slab3(g, "#e0484c", 13, 11, 16, 6, 22, 3, 28, 6, 31, 11);
        rod3(g, "#f0bc30", false, 22, 0.5, 0.9, 22, 3, 0.9);
        rod3(g, "#4a4060", false, 12, 16.5, 0.6, 16, 16.5, 0.6);
        rod3(g, "#4a4060", false, 28, 16.5, 0.6, 32, 16.5, 0.6);
        finish(g, INK);
        for (int y = 12; y < 20; y++) {
            g.put(20, y, Solid.c("#c89030"));
            g.put(24, y, Solid.c("#c89030"));
        }
        for (int x = 13; x <= 31; x += 3) {
            dab(g, "#4a4060", x, 18, 0.4, 2);
        }
        dab(g, "#ffffff", 18, 14, 0.8, 2);
        return g;
    }

    static CellGrid wreck(double t) {
        CellGrid g = new CellGrid(96, 76);
        double flap = TitleArt.wave(t, 2, 0) * 1.6;
        // main mast leaning, its torn sail, and the broken stump of the other
        rod3(g, "#7c4c30", false, 50, 52, 2.4, 37, 4, 1.5);
        rod3(g, "#7c4c30", false, 24, 18, 1.4, 59, 9, 1.4);
        slab3(g, "#e4d8c0", 27, 19, 56, 12, 58 + flap, 24, 55 + flap, 34, 51, 29, 48 + flap, 42, 43, 33,
                37 + flap, 39, 34, 30, 28 + flap, 34);
        rod3(g, "#7c4c30", false, 71, 52, 2.2, 77, 32, 1.6);
        slab3(g, "#7c4c30", 75, 33, 77, 27, 78, 31, 81, 29, 80, 34);
        // hull: raised stern, rail, a long belly
        slab3(g, "#9a5c38", 5, 36, 21, 40, 24, 49, 42, 45, 47, 54, 54, 46, 72, 48, 74, 40, 91, 37, 85, 58,
                76, 68, 20, 70, 9, 56);
        slab3(g, "#6c3c28", 10, 57, 87, 54, 76, 68, 20, 70);
        rod3(g, "#c88c50", true, 5, 37, 1.6, 21, 41, 1.6);
        rod3(g, "#c88c50", true, 74, 41, 1.6, 91, 38, 1.6);
        // the hole stove in, its ribs showing
        slab3(g, "#281820", 45, 53, 52, 49, 58, 54, 65, 52, 63, 60, 68, 66, 55, 63, 47, 66, 49, 59);
        for (int x = 51; x <= 61; x += 5) {
            rod3(g, "#8c5434", false, x, 52, 0.9, x + 2, 63, 0.9);
        }
        for (int[] p : new int[][] {{19, 51}, {29, 54}, {78, 50}}) {
            egg(g, "#c88c50", p[0], p[1], 3.2, 3.2);
            egg(g, "#281820", p[0], p[1], 2, 2);
        }
        // weed hung over the side and rocks under it
        rod3(g, "#3c9c70", false, bez(1.8, 0.8, 34, 48, 30, 56, 38, 60, 33, 67));
        rod3(g, "#3c9c70", false, bez(1.6, 0.7, 82, 41, 85, 48, 79, 52, 82, 59));
        egg(g, "#646c88", 13, 70, 11, 5);
        egg(g, "#808aa4", 78, 69, 14, 6);
        egg(g, "#9098b0", 66, 72, 7, 3.6);
        // a gull that has made the stern its own
        egg(g, "#f4f4fc", 87, 31, 4, 3);
        egg(g, "#f4f4fc", 84, 28, 2.4, 2.4);
        slab3(g, "#f0a830", 82, 28, 79, 29, 82, 30);
        slab3(g, "#9098b0", 86, 30, 93, 30, 89, 33);
        finish(g, INK);
        mark(g, SHADOW, 0.6, 11, 49, 43, 52);
        mark(g, SHADOW, 0.6, 67, 50, 86, 46);
        mark(g, SHADOW, 0.6, 12, 63, 44, 65);
        mark(g, SHADOW, 0.6, 70, 62, 81, 61);
        rope(g, 37, 6, 6, 36);
        rope(g, 37, 6, 90, 37);
        dab(g, "#181020", 83.5, 27.5, 0.5, 0.5);
        return g;
    }

    static void rope(CellGrid g, double x1, double y1, double x2, double y2) {
        for (double f = 0; f <= 1; f += 0.01) {
            int x = (int) Math.round(x1 + (x2 - x1) * f);
            int y = (int) Math.round(y1 + (y2 - y1) * f + Math.sin(f * Math.PI) * 5);
            if (g.get(x, y) == 0) {
                g.put(x, y, Solid.c("#5c3c2c"));
            }
        }
    }

    /** A sailor's bones sitting on the rail, shins swinging over the side. */
    static CellGrid bones(double t) {
        CellGrid g = new CellGrid(30, 40);
        String bone = "#f4ecd8";
        double swing = TitleArt.wave(t, 1, 0) * 2;
        rod3(g, bone, false, 14, 14, 1.2, 14, 24, 1.2);
        for (int y = 16; y <= 20; y += 2) {
            rod3(g, bone, false, 10, y + 0.6, 0.8, 18, y, 0.8);
        }
        egg(g, bone, 14, 23.5, 4, 2);
        // arms resting, one hand raised in greeting
        rod3(g, bone, false, bez(1, 0.9, 10, 16, 6, 19, 6, 23, 8, 25));
        rod3(g, bone, false, bez(1, 0.9, 18, 16, 23, 17, 24, 13, 25, 9 + swing * 0.5));
        egg(g, bone, 25, 8 + swing * 0.5, 1.8, 1.8);
        for (int side = 0; side < 2; side++) {
            double s = side == 0 ? swing : -swing;
            double hip = 12 + side * 4;
            rod3(g, bone, false, hip, 24, 1.3, hip + 3, 28, 1.3);
            rod3(g, bone, false, hip + 3, 28, 1.1, hip + 3 + s, 36, 1.1);
            egg(g, "#5c3c2c", hip + 4 + s, 37, 2.4, 1.6);
        }
        egg(g, bone, 14, 8, 6, 5.6);
        slab3(g, "#2c2440", 4, 5, 9, 2, 14, 0, 19, 2, 24, 5, 19, 4.6, 9, 4.6);
        finish(g, INK);
        dab(g, "#1c1428", 11.5, 8.5, 1.6, 1.8);
        dab(g, "#1c1428", 16.5, 8.5, 1.6, 1.8);
        dab(g, "#1c1428", 14, 11, 0.6, 0.6);
        for (int x = 11; x <= 17; x += 2) {
            g.put(x, 13, Solid.c("#1c1428"));
        }
        dab(g, "#f0bc30", 14, 2.6, 0.8, 0.8);
        return g;
    }

    /** A sheet ghost that is a little scary and mostly sweet: 1 tongue out, 2 two fangs. */
    static CellGrid ghost(int kind, double t) {
        CellGrid g = new CellGrid(38, 46);
        double tail = TitleArt.wave(t, 2, 0) * 2.4;
        double[] p = new double[26 + 16];
        for (int i = 0; i <= 12; i++) {
            double turn = Math.PI + i * Math.PI / 12;
            p[i * 2] = 19 + Math.cos(turn) * 12.5;
            p[i * 2 + 1] = 17 + Math.sin(turn) * 12;
        }
        double[] skirt = {31, 18, 32, 32, 29 + tail, 40, 25, 34, 21 + tail, 44, 17, 35, 12 + tail, 41, 7, 31};
        System.arraycopy(skirt, 0, p, 26, skirt.length);
        slab3(g, "#d4f8f0", p);
        // little arms raised to say boo
        egg(g, "#d4f8f0", 5, 22, 3.6, 3);
        egg(g, "#d4f8f0", 33, 22, 3.6, 3);
        finish(g, "#2c5c74");
        for (int eye : new int[] {13, 25}) {
            dab(g, "#1c1c38", eye, 16, 3, 3.8);
            dab(g, "#ff6878", eye, 17, 1.2, 1.2);
            dab(g, "#ffffff", eye - 1, 14.2, 0.9, 0.9);
        }
        dab(g, "#f4a0b8", 8.5, 22, 2, 1.1);
        dab(g, "#f4a0b8", 29.5, 22, 2, 1.1);
        dab(g, "#1c1c38", 19, 24, 3.6, 2.6);
        dab(g, "#ffffff", 17, 22.5, 0.7, 1.2);
        dab(g, "#ffffff", 21, 22.5, 0.7, 1.2);
        return g;
    }

    static void haunt(GraphicsContext g, double x, double y, double t) {
        double bob = Math.round(TitleArt.wave(t, 1, 0) * 3) * 3;
        TitleWeather.halo(g, x + 57, y + 66 + bob, 90, Color.web("#8868f0"), 0.3);
        g.save();
        g.setGlobalAlpha(0.86);
        g.drawImage(TitleArt.frame("ghost", false, t, at -> ghost(1, at)).image(), x, y + bob, 114, 138);
        g.restore();
        // two will-o'-wisps keep it company
        for (int i = 0; i < 2; i++) {
            double a = t * Math.PI / 2 + i * Math.PI;
            double wx = x + 57 + Math.cos(a) * 58;
            double wy = y + 66 + bob + Math.sin(a) * 30;
            TitleWeather.halo(g, wx, wy, 16, Color.web("#90a0ff"), 0.6);
            g.setFill(Color.web("#c8f8ff"));
            g.fillRect(Math.floor(wx / 3) * 3 - 3, Math.floor(wy / 3) * 3 - 3, 9, 9);
            g.fillRect(Math.floor(wx / 3) * 3, Math.floor(wy / 3) * 3 - 9, 3, 6);
        }
    }
}
