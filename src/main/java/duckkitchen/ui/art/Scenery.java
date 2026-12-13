package duckkitchen.ui.art;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Pixel-art scenery shared by the title screen and the dock. */
public final class Scenery {

    private static final double CELL = 3;

    /** Fills a block of the pixel grid whose origin is (ox, oy). */
    public static void cells(GraphicsContext g, double ox, double oy, int cx, int cy, int w, int h,
            String color) {
        g.setFill(Color.web(color));
        g.fillRect(ox + cx * CELL, oy + cy * CELL, w * CELL, h * CELL);
    }

    /** A pixel-art palm: ringed trunk that leans, feathered fronds that sway, and coconuts. */
    public static void palm(GraphicsContext g, double time, double ox, double oy, int height, int lean,
            int id) {
        int topX = 0;
        for (int i = 0; i <= height; i++) {
            double f = (double) i / height;
            int x = (int) Math.round(lean * f * f);
            int y = -i;
            boolean ring = (i / 2) % 2 == 0;
            int width = i < 2 ? 3 : 2;
            cells(g, ox, oy, x - (i < 2 ? 1 : 0), y, width, 1, ring ? "#a8723e" : "#7a4e2a");
            cells(g, ox, oy, x + width - 1 - (i < 2 ? 1 : 0), y, 1, 1, ring ? "#7a4e2a" : "#5e3a1e");
            topX = x;
        }
        int topY = -height;
        int sway = (int) Math.round(Math.sin(time * 1.6 + id * 1.7));
        int[][] fronds = {{-1, 13, 5}, {-1, 9, 14}, {-1, 6, 30}, {1, 13, 5}, {1, 9, 14}, {1, 6, 30},
            {-1, 5, -2}, {1, 5, -2}};
        for (int[] fr : fronds) {
            int dir = fr[0];
            int len = fr[1];
            double droop = fr[2] / 100.0;
            for (int step = 0; step <= len; step++) {
                int fx = topX + dir * step + (step > 3 ? sway : 0);
                int fy = topY - (int) Math.round(0.3 * step) + (int) Math.round(droop * step * step);
                cells(g, ox, oy, fx, fy, 1, 1, "#6edc7a");
                cells(g, ox, oy, fx, fy + 1, 1, 1, "#2f9a4a");
                cells(g, ox, oy, fx, fy + 2, 1, 1, "#1f6f38");
                if (step % 2 == 1 && step < len) {
                    cells(g, ox, oy, fx, fy + 3, 1, 1, "#1f6f38");
                }
            }
        }
        cells(g, ox, oy, topX - 2, topY + 1, 2, 2, "#4a2e18");
        cells(g, ox, oy, topX + 1, topY + 1, 2, 2, "#4a2e18");
        cells(g, ox, oy, topX - 2, topY + 1, 1, 1, "#8a6038");
        cells(g, ox, oy, topX + 1, topY + 1, 1, 1, "#8a6038");
        cells(g, ox, oy, topX - 1, topY - 1, 3, 2, "#2f9a4a");
    }

    private Scenery() {
    }
}
