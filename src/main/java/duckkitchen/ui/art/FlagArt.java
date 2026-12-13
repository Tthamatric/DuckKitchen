package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** The flag in a dish: a cloth banner on bamboo with the whole creature on it, as it swims. */
final class FlagArt {
    private static final double CELL = 4;

    private FlagArt() {
    }

    /**
     * @param x left edge of the cloth
     * @param y top edge of the cloth
     * @param pole cells of bamboo below the cloth
     * @param points screen points per cell of the creature: 3, or 2 for a dish shown small
     */
    static void draw(GraphicsContext gc, FishSpecies f, double x, double y, int pole, int points) {
        CellGrid g = new CellGrid(38, 28 + pole);
        int ox = 3;
        int oy = 4;
        g.box(ox + 1, oy + 4, 2, 18 + pole, CellGrid.argb("#d0a458"));
        for (int j = oy + 8; j < oy + 22 + pole; j += 9) {
            g.box(ox + 1, j, 2, 1, CellGrid.argb("#8a6030"));
        }
        g.poly(CellGrid.argb("#fff4dc"), ox + 3, oy, ox + 34, oy, ox + 30, oy + 11, ox + 34, oy + 22,
                ox + 3, oy + 22);
        for (int i = ox + 3; i < ox + 35; i++) {
            for (int j : new int[] {oy, oy + 1, oy + 20, oy + 21}) {
                if (g.get(i, j) != 0) {
                    g.put(i, j, CellGrid.argb(j == oy || j == oy + 20 ? "#d8503c" : "#a82c28"));
                }
            }
        }
        g.oval(ox + 2, oy - 1, 2, 2, CellGrid.argb("#f0c040"));
        g.outline(Solid.DARK);
        CellGrid.stamp(gc, g.image(), x - ox * CELL, y - oy * CELL, CELL);
        creature(gc, f, x + 17 * CELL, y + 11 * CELL, points);
    }

    /** The swimming picture trimmed to the creature, so that small ones are not lost in space. */
    private static void creature(GraphicsContext gc, FishSpecies f, double midX, double midY, int points) {
        var pixels = Sprites.creature(f).getPixelReader();
        int left = FishArt.W;
        int top = FishArt.H;
        int right = 0;
        int bottom = 0;
        for (int u = 0; u < FishArt.W; u++) {
            for (int v = 0; v < FishArt.H; v++) {
                if (pixels.getArgb(u * FishArt.S + 2, v * FishArt.S + 2) >>> 24 > 40) {
                    left = Math.min(left, u);
                    top = Math.min(top, v);
                    right = Math.max(right, u);
                    bottom = Math.max(bottom, v);
                }
            }
        }
        boolean wide = (right - left + 1) * points > 112 || (bottom - top + 1) * points > 72;
        int size = wide ? points - 1 : points;
        double x = Math.round(midX - (right - left + 1) * size / 2.0);
        double y = Math.round(midY - (bottom - top + 1) * size / 2.0);
        for (int u = left; u <= right; u++) {
            for (int v = top; v <= bottom; v++) {
                int argb = pixels.getArgb(u * FishArt.S + 2, v * FishArt.S + 2);
                if (argb >>> 24 > 40) {
                    gc.setFill(Color.rgb(argb >> 16 & 255, argb >> 8 & 255, argb & 255, (argb >>> 24) / 255.0));
                    gc.fillRect(x + (u - left) * size, y + (v - top) * size, size, size);
                }
            }
        }
    }
}
