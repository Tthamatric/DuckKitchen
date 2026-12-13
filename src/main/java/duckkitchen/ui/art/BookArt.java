package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;

import duckkitchen.ui.art.DockArt.Look;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * The paper and leather of the dictionary: an open scrapbook with its marker tabs, ribbon, tape,
 * clips and little pictures.
 */
public final class BookArt {

    /** A small picture beside a number. */
    public enum Icon {
        HOOK, PALETTE, COIN, STAR
    }

    private static final Color INK = Color.web("#2a1a18");
    private static final Map<String, Image> CACHE = new HashMap<>();

    private BookArt() {
    }

    private static Image made(String name, Supplier<CellGrid> art) {
        return CACHE.computeIfAbsent(name, key -> art.get().image());
    }

    private static void part(CellGrid g, String hex, Look look, Consumer<CellGrid> shape) {
        DockArt.piece(g, m -> DockArt.part(m, hex, look, shape));
    }

    private static void box(CellGrid g, String hex, Look look, int x, int y, int w, int h, int r) {
        part(g, hex, look, s -> s.round(x, y, w, h, r, 1));
    }

    /** The table with the book lying open on it, over the whole screen. */
    public static void cover(GraphicsContext g) {
        g.setImageSmoothing(false);
        CellGrid.stamp(g, made("cover", BookArt::paintCover), 0, 0, 3);
    }

    /**
     * A marker tab along the top of the book, 96 points wide from x = 66 + 108 * place.
     *
     * @param place 0 to 2, which also picks its colour
     * @param open true for the tab of the pages on show, which stands taller
     */
    public static void tab(GraphicsContext g, int place, boolean open) {
        Image image = made("tab " + place + open, () -> {
            CellGrid c = new CellGrid(34, 22);
            box(c, new String[] {"#58a8e0", "#f0a040", "#80b858"}[place], Look.ROUND, 1, 1, 32,
                    open ? 20 : 16, 4);
            return c;
        });
        CellGrid.stamp(g, image, 63 + place * 108, open ? 15 : 27, 3);
    }

    /** A red ribbon for a name, centred on midX with its top at y. */
    public static void ribbon(GraphicsContext g, double midX, double y) {
        Image image = made("ribbon", () -> {
            CellGrid c = new CellGrid(96, 20);
            part(c, "#c84c48", Look.CLOTH, s -> s.poly(1, 2, 4, 16, 4, 16, 18, 2, 18, 8, 11));
            part(c, "#c84c48", Look.CLOTH, s -> s.poly(1, 94, 4, 80, 4, 80, 18, 94, 18, 88, 11));
            box(c, "#e8685c", Look.CLOTH, 12, 1, 72, 15, 2);
            return c;
        });
        CellGrid.stamp(g, image, midX - 144, y, 3);
    }

    /** A little picture 28 points square. */
    public static void icon(GraphicsContext g, Icon kind, double x, double y) {
        Image image = made("icon " + kind, () -> {
            CellGrid c = new CellGrid(14, 14);
            switch (kind) {
                case HOOK -> {
                    box(c, "#c4ccd4", Look.ROUND, 7, 1, 3, 9, 1);
                    box(c, "#c4ccd4", Look.ROUND, 3, 9, 7, 3, 1);
                    box(c, "#c4ccd4", Look.ROUND, 3, 6, 2, 4, 0);
                    part(c, "#e0584c", Look.ROUND, s -> s.oval(8.5, 2.5, 2, 2, 1));
                }
                case PALETTE -> {
                    part(c, "#e8bc80", Look.ROUND, s -> s.oval(7, 7, 6, 5.5, 1));
                    part(c, "#e0584c", Look.FLAT, s -> s.oval(5, 5, 1.5, 1.5, 1));
                    part(c, "#58a8e0", Look.FLAT, s -> s.oval(9, 5, 1.5, 1.5, 1));
                    part(c, "#80b858", Look.FLAT, s -> s.oval(5, 9, 1.5, 1.5, 1));
                }
                case COIN -> {
                    part(c, "#f8c848", Look.ROUND, s -> s.oval(7, 7, 6, 6, 1));
                    c.box(6, 4, 2, 7, argb("#a87820"));
                }
                case STAR -> part(c, "#f8c848", Look.ROUND, s -> s.poly(1, 7, 0, 9, 5, 14, 5, 10, 8,
                        12, 13, 7, 10, 2, 13, 4, 8, 0, 5, 5, 5));
            }
            return c;
        });
        CellGrid.stamp(g, image, x, y, 2);
    }

    /** A white or tinted card with an ink edge and notched corners. */
    public static void card(GraphicsContext g, double x, double y, double w, double h,
            String colour) {
        g.setFill(INK);
        g.fillRect(x + 3, y, w - 6, h);
        g.fillRect(x, y + 3, w, h - 6);
        g.setFill(Color.web(colour));
        g.fillRect(x + 3, y + 3, w - 6, h - 6);
    }

    /** The brown corners that hold a photograph, for a card of the given size. */
    public static void corners(GraphicsContext g, double x, double y, double w, double h) {
        g.setFill(Color.web("#8c5c34"));
        for (int side = 0; side < 4; side++) {
            double cx = side % 2 == 0 ? x : x + w;
            double cy = side / 2 == 0 ? y : y + h;
            double in = side % 2 == 0 ? 16 : -16;
            double down = side / 2 == 0 ? 16 : -16;
            g.fillPolygon(new double[] {cx, cx + in, cx}, new double[] {cy, cy, cy + down}, 3);
        }
    }

    /** A strip of striped tape centred on the point, turned by some degrees. */
    public static void tape(GraphicsContext g, double x, double y, double turn) {
        g.save();
        g.translate(x, y);
        g.rotate(turn);
        g.setFill(Color.web("#f4d878", 0.85));
        g.fillRect(-22, -7, 44, 14);
        g.setFill(Color.web("#ffffff", 0.45));
        for (int i = -18; i < 20; i += 9) {
            g.fillRect(i, -7, 4, 14);
        }
        g.restore();
    }

    /** A paperclip hooked over the top of a note at (x, y). */
    public static void clip(GraphicsContext g, double x, double y) {
        g.setStroke(Color.web("#8c949c"));
        g.setLineWidth(3);
        g.strokeRoundRect(x, y - 14, 14, 32, 12, 12);
        g.strokeRoundRect(x + 4, y - 8, 6, 22, 6, 6);
    }

    private static CellGrid paintCover() {
        CellGrid g = new CellGrid(320, 180);
        for (int x = 0; x < 320; x++) {
            for (int y = 0; y < 180; y++) {
                g.put(x, y, argb(y % 22 == 14 ? "#5c3828" : y < 90 ? "#8c5c3c" : "#7c5034"));
            }
        }
        box(g, "#a8403c", Look.DECK, 6, 16, 300, 162, 9);
        // stitches round the leather
        for (int i = 9; i < 302; i += 5) {
            g.box(i, 19, 3, 1, argb("#f4c860"));
            g.box(i, 174, 3, 1, argb("#f4c860"));
        }
        for (int j = 19; j < 174; j += 5) {
            g.box(9, j, 1, 3, argb("#f4c860"));
            g.box(302, j, 1, 3, argb("#f4c860"));
        }
        // the edges of the pages under the open ones
        for (int i = 3; i > 0; i--) {
            String edge = i % 2 == 0 ? "#e0cca0" : "#f4e4c0";
            box(g, edge, Look.FLAT, 13 - i, 23 + i, 143, 147, 3);
            box(g, edge, Look.FLAT, 156 + i, 23 + i, 143, 147, 3);
        }
        box(g, "#fff4dc", Look.FLAT, 13, 23, 143, 147, 3);
        box(g, "#fff4dc", Look.FLAT, 156, 23, 143, 147, 3);
        // the pages dip into the spine
        for (int i = 0; i < 9; i++) {
            for (int y = 24; y < 170; y++) {
                for (int side = 0; side < 2; side++) {
                    int x = side == 0 ? 155 - i : 156 + i;
                    if (i < 3 || i < 6 && (x + y) % 2 == 0 || (x + y) % 4 == 0 && y % 2 == 0) {
                        g.put(x, y, CellGrid.mix(argb("#fff4dc"), argb("#8c6840"), 0.5 - i * 0.05));
                    }
                }
            }
        }
        g.box(155, 22, 2, 149, argb("#6c4c30"));
        part(g, "#3c98b8", Look.CLOTH,
                s -> s.poly(1, 150, 168, 162, 168, 164, 180, 157, 175, 150, 180));
        return g;
    }
}
