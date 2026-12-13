package duckkitchen.ui.art;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/** The thought cloud holding an order over a customer's head, drawn in cells like the customers. */
public final class TicketArt {

    /** Size of one cell, the same as a customer's. */
    private static final int CELL = 2;
    private static final String WHITE = "#fffaf0";
    private static final Map<Integer, Image> CACHE = new HashMap<>();

    private TicketArt() {
    }

    /**
     * @param g where to draw
     * @param x middle of the cloud
     * @param bottom where the smallest thought bubble ends, over the customer's head
     * @param wide cells across
     * @param high cells down, bubbles included
     */
    public static void draw(GraphicsContext g, double x, double bottom, int wide, int high) {
        Image image = CACHE.computeIfAbsent(wide * 1000 + high, key -> paint(wide, high).image());
        CellGrid.stamp(g, image, x - wide * CELL / 2.0, bottom - high * CELL, CELL);
    }

    private static CellGrid paint(int w, int h) {
        CellGrid g = new CellGrid(w, h);
        int low = h - 14;
        piece(g, s -> {
            s.round(5, 10, w - 10, low - 15, 8, 1);
            int puffs = w / 17;
            for (int i = 0; i <= puffs; i++) {
                double x = 11 + i * (w - 22.0) / puffs;
                s.oval(x, 12, 10, 9, 1);
                s.oval(x, low - 7, 10, 7, 1);
            }
            for (double y = 22; y < low - 10; y += 13) {
                s.oval(8, y, 7, 9, 1);
                s.oval(w - 9, y, 7, 9, 1);
            }
        });
        piece(g, s -> s.oval(w / 2 + 4, h - 8, 5, 4, 1));
        piece(g, s -> s.oval(w / 2, h - 2.5, 2.5, 2, 1));
        return g;
    }

    /** A white puff with its own dark outline, laid over the picture. */
    private static void piece(CellGrid under, Consumer<CellGrid> shape) {
        CellGrid m = new CellGrid(under.wide, under.high);
        DockArt.part(m, WHITE, DockArt.Look.FLAT, shape);
        m.outline(DockArt.INK);
        for (int y = 0; y < under.high; y++) {
            for (int x = 0; x < under.wide; x++) {
                if (m.get(x, y) != 0) {
                    under.put(x, y, m.get(x, y));
                }
            }
        }
    }
}
