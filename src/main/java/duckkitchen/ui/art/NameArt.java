package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.DockArt.part;
import static duckkitchen.ui.art.DockArt.piece;

import duckkitchen.ui.art.DockArt.Look;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.function.Consumer;

/**
 * The shop name screen's picture: the duck from the roof of the house holding up a sign under a
 * striped awning, and the two wooden buttons below.
 */
public final class NameArt {

    /** Screen pixels of the two buttons: left edge of each, shared top and size. */
    public static final double[] BUTTON_X = {336, 492};
    public static final double BUTTON_Y = 408;
    public static final double BUTTON_W = 132;
    public static final double BUTTON_H = 42;

    private static final int CELL = 3;
    private static final double SCALE = 1.5;
    private static final Image[] SIGNS = new Image[2];
    private static final Image[][] BUTTONS = new Image[2][2];

    private NameArt() {
    }

    /** The duck and its sign, with blank room for the name and for the words under it. */
    public static void sign(GraphicsContext g, double t) {
        int blink = t % 3 > 2.75 && t % 3 < 2.92 ? 1 : 0;
        if (SIGNS[blink] == null) {
            SIGNS[blink] = paintSign(blink == 1).image();
        }
        CellGrid.stamp(g, SIGNS[blink], 0, 0, CELL);
    }

    /**
     * One of the two buttons, without its word.
     *
     * @param g where to draw
     * @param index 0 for start, 1 for back
     * @param lit true while the mouse is over it
     */
    public static void button(GraphicsContext g, int index, boolean lit) {
        int on = lit ? 1 : 0;
        if (BUTTONS[index][on] == null) {
            CellGrid c = new CellGrid(46, 16);
            String face = lit ? "#ffd45a" : index == 0 ? "#f4b458" : "#f0dcb4";
            add(c, face, Look.ROUND, s -> s.round(1, 1, 44, 14, 6, 1));
            BUTTONS[index][on] = c.image();
        }
        CellGrid.stamp(g, BUTTONS[index][on], BUTTON_X[index] - CELL, BUTTON_Y - CELL, CELL);
    }

    private static void add(CellGrid g, String hex, Look look, Consumer<CellGrid> shape) {
        piece(g, m -> part(m, hex, look, shape));
    }

    /** Where a point of the house duck, as drawn on its roof, lands on this screen. */
    private static double across(double x) {
        return 160 + (x - 200) * SCALE;
    }

    private static double down(double y) {
        return 64 + (y - 88) * SCALE;
    }

    private static CellGrid paintSign(boolean blink) {
        CellGrid g = new CellGrid(320, 180);
        add(g, "#fbf6ea", Look.ROUND, s -> {
            s.poly(1, across(196), down(62), across(190), down(50), across(200), down(58),
                    across(205), down(46), across(206), down(61));
            s.oval(across(200), down(88), 31 * SCALE, 27 * SCALE, 1);
            s.round((int) across(163), (int) down(90), (int) (74 * SCALE), (int) (18 * SCALE), 16, 1);
        });
        for (int eye : new int[] {186, 214}) {
            if (blink) {
                g.box((int) across(eye) - 6, (int) down(80), 13, 2, argb("#2a1a18"));
            } else {
                g.oval(across(eye), down(80), 4 * SCALE, 5 * SCALE, argb("#2a1a18"));
                g.oval(across(eye) - 2, down(78), 1.6 * SCALE, 1.8 * SCALE, argb("#ffffff"));
            }
            g.oval(across(eye + (eye < 200 ? -8 : 8)), down(89), 4.5 * SCALE, 2.6 * SCALE,
                    argb("#ffb0bc"));
        }
        add(g, "#f4a038", Look.ROUND, s -> s.oval(across(200), down(92), 13 * SCALE, 5.5 * SCALE, 1));
        g.box((int) across(189), (int) down(92), (int) (23 * SCALE), 2, argb("#c87420"));

        add(g, "#8c5c3c", Look.DECK, s -> s.round(93, 86, 134, 42, 4, 1));
        g.box(95, 100, 130, 1, argb("#6c4430"));
        for (int x : new int[] {98, 221}) {
            for (int y : new int[] {96, 121}) {
                g.box(x, y, 2, 2, argb("#ffd45a"));
            }
        }
        add(g, "#fff3dc", Look.FLAT, s -> s.round(112, 113, 96, 12, 4, 1));
        for (int i = 0; i < 10; i++) {
            int at = 90 + i * 14;
            add(g, i % 2 == 0 ? "#f4a038" : "#fbf4e4", Look.ROUND, s -> {
                s.box(at, 80, 14, 8, 1);
                s.oval(at + 7, 88, 7, 4, 1);
            });
        }
        for (int hand : new int[] {93, 227}) {
            add(g, "#fbf6ea", Look.ROUND, s -> s.oval(hand, 106, 10, 8, 1));
        }
        return g;
    }
}
