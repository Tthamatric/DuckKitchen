package duckkitchen.ui.art;

import duckkitchen.logic.prep.PrepStep;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * The big pixel tool that follows the mouse: the same chubby picture as its card on the prep
 * screen, drawn lying flat with its working end on the left, then turned so the handle hangs down
 * from the pointer.
 */
public final class ToolArt {

    /** Screen size of one cell, and half the side of the grid a turned tool is drawn in. */
    private static final int CELL = 4;
    private static final int MIDDLE = 64;
    private static final double TURN = 66;
    private static final Map<String, Image> CACHE = new HashMap<>();

    private ToolArt() {
    }

    /**
     * @param g where to draw
     * @param step which tool
     * @param x the pointer, where the tool touches
     * @param y the pointer
     * @param down true while the button is held
     */
    public static void cursor(GraphicsContext g, PrepStep step, double x, double y, boolean down) {
        boolean shut = down && (step == PrepStep.PICK || step == PrepStep.CUT);
        String key = step.name() + shut;
        Image tool = CACHE.computeIfAbsent(key, k -> turned(PrepArt.icon(step, shut), step, true));
        Image shadow = CACHE.computeIfAbsent(key + "shadow", k -> shadow(tool));
        double lift = down ? 5 : 14;
        put(g, shadow, x + lift, y + lift, 0.3);
        put(g, tool, x, y, 1);
    }

    /** Draws what the extractor has drawn up into the glass of the one in the hand. */
    public static void fill(GraphicsContext g, double x, double y, double level, Color liquid) {
        int cells = (int) Math.round(20 * level);
        Image drawn = CACHE.computeIfAbsent("fill" + cells + liquid, k -> {
            CellGrid flat = new CellGrid(48, 30);
            int paint = 0xFF000000 | (int) (liquid.getRed() * 255) << 16
                    | (int) (liquid.getGreen() * 255) << 8 | (int) (liquid.getBlue() * 255);
            for (int u = 12; u < 12 + cells; u++) {
                for (int v = 13; v < 19; v++) {
                    flat.put(u, v, paint);
                }
            }
            return turned(flat, PrepStep.SQUEEZE, false);
        });
        put(g, drawn, x, y, 1);
    }

    private static void put(GraphicsContext g, Image image, double x, double y, double alpha) {
        g.save();
        g.setGlobalAlpha(alpha);
        CellGrid.stamp(g, image, Math.round(x - MIDDLE * CELL), Math.round(y - MIDDLE * CELL), CELL);
        g.restore();
    }

    /**
     * The tool swung round about its working end, picked up cell by cell from the flat drawing, so
     * that its pixels stay square to the screen like everything else.
     */
    private static Image turned(CellGrid flat, PrepStep step, boolean inked) {
        double tipX = step == PrepStep.TRIM ? 1 : step == PrepStep.SCALE ? 4 : step == PrepStep.SQUEEZE ? 1 : 3;
        double tipY = step == PrepStep.TRIM ? 21 : 15;
        double cos = Math.cos(Math.toRadians(TURN));
        double sin = Math.sin(Math.toRadians(TURN));
        CellGrid grid = new CellGrid(MIDDLE * 2, MIDDLE * 2);
        for (int y = 0; y < grid.high; y++) {
            for (int x = 0; x < grid.wide; x++) {
                double across = x + 0.5 - MIDDLE;
                double down = y + 0.5 - MIDDLE;
                int u = (int) Math.floor(tipX + across * cos + down * sin);
                int v = (int) Math.floor(tipY - across * sin + down * cos);
                if (u >= 0 && v >= 0 && u < flat.wide && v < flat.high && flat.get(u, v) != 0) {
                    grid.put(x, y, flat.get(u, v));
                }
            }
        }
        if (inked) {
            grid.outline(FishArt.DARK);
        }
        return grid.image();
    }

    private static Image shadow(Image image) {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        WritableImage out = new WritableImage(width, height);
        PixelReader in = image.getPixelReader();
        PixelWriter writer = out.getPixelWriter();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                writer.setArgb(x, y, in.getArgb(x, y) & 0xFF000000);
            }
        }
        return out;
    }
}
