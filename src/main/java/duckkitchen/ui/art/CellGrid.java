package duckkitchen.ui.art;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

/**
 * A grid of square cells, painted shape by shape and then turned into one picture. All the scenery
 * is made with it, so that every part of the game is drawn from the same kind of pixel.
 */
public final class CellGrid {

    /** Columns of cells. */
    public final int wide;
    /** Rows of cells. */
    public final int high;
    private final int[] cells;

    /**
     * @param wide columns of cells
     * @param high rows of cells
     */
    public CellGrid(int wide, int high) {
        this.wide = wide;
        this.high = high;
        this.cells = new int[wide * high];
    }

    /** @return a colour written {@code #rrggbb} as a number */
    public static int argb(String hex) {
        return 0xFF000000 | Integer.parseInt(hex.substring(1), 16);
    }

    /** @return the same colour, partly see-through */
    public static int alpha(String hex, double opacity) {
        return (int) (opacity * 255) << 24 | Integer.parseInt(hex.substring(1), 16);
    }

    /** @return a colour part of the way from one to another */
    public static int mix(int a, int b, double t) {
        return FishArt.mixc(a, b, t);
    }

    /** Draws a cell picture so that every cell stays a crisp square of this size. */
    public static void stamp(GraphicsContext g, Image image, double x, double y, double size) {
        boolean smooth = g.isImageSmoothing();
        g.setImageSmoothing(false);
        g.drawImage(image, x, y, image.getWidth() * size, image.getHeight() * size);
        g.setImageSmoothing(smooth);
    }

    /** Paints one cell; outside the grid nothing happens. */
    public void put(int x, int y, int argb) {
        if (x >= 0 && y >= 0 && x < wide && y < high) {
            cells[y * wide + x] = argb;
        }
    }

    /** @return the colour of a cell, 0 if empty or outside */
    public int get(int x, int y) {
        return x >= 0 && y >= 0 && x < wide && y < high ? cells[y * wide + x] : 0;
    }

    /** A rectangle of cells. */
    public void box(double x, double y, double w, double h, int argb) {
        for (int j = (int) y; j < y + h; j++) {
            for (int i = (int) x; i < x + w; i++) {
                put(i, j, argb);
            }
        }
    }

    /** A rectangle with its corners stepped off. */
    public void round(int x, int y, int w, int h, int radius, int argb) {
        for (int j = 0; j < h; j++) {
            for (int i = 0; i < w; i++) {
                double dx = Math.max(0, Math.max(radius - 0.5 - i, i - (w - radius - 0.5)));
                double dy = Math.max(0, Math.max(radius - 0.5 - j, j - (h - radius - 0.5)));
                if (dx * dx + dy * dy <= radius * radius) {
                    put(x + i, y + j, argb);
                }
            }
        }
    }

    /** An ellipse. */
    public void oval(double cx, double cy, double rx, double ry, int argb) {
        for (int j = (int) (cy - ry); j <= cy + ry; j++) {
            for (int i = (int) (cx - rx); i <= cx + rx; i++) {
                double dx = (i + 0.5 - cx) / rx;
                double dy = (j + 0.5 - cy) / ry;
                if (dx * dx + dy * dy <= 1) {
                    put(i, j, argb);
                }
            }
        }
    }

    /** A straight stroke, so many cells thick. */
    public void line(double x0, double y0, double x1, double y1, int thick, int argb) {
        int steps = (int) Math.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) * 2) + 1;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            box(Math.floor(x0 + (x1 - x0) * t - (thick - 1) / 2.0),
                    Math.floor(y0 + (y1 - y0) * t - (thick - 1) / 2.0), thick, thick, argb);
        }
    }

    /**
     * A filled shape.
     *
     * @param argb its colour
     * @param p the corners as x, y, x, y, ...
     */
    public void poly(int argb, double... p) {
        int n = p.length / 2;
        for (int y = 0; y < high; y++) {
            for (int x = 0; x < wide; x++) {
                double px = x + 0.5;
                double py = y + 0.5;
                boolean in = false;
                for (int i = 0, j = n - 1; i < n; j = i++) {
                    double xi = p[2 * i];
                    double yi = p[2 * i + 1];
                    double xj = p[2 * j];
                    double yj = p[2 * j + 1];
                    if ((yi > py) != (yj > py) && px < (xj - xi) * (py - yi) / (yj - yi) + xi) {
                        in = !in;
                    }
                }
                if (in) {
                    put(x, y, argb);
                }
            }
        }
    }

    /** Inks every empty cell that touches a painted one. */
    public void outline(int ink) {
        int[] before = cells.clone();
        for (int y = 0; y < high; y++) {
            for (int x = 0; x < wide; x++) {
                if (before[y * wide + x] == 0 && (x > 0 && before[y * wide + x - 1] != 0
                        || x < wide - 1 && before[y * wide + x + 1] != 0
                        || y > 0 && before[(y - 1) * wide + x] != 0
                        || y < high - 1 && before[(y + 1) * wide + x] != 0)) {
                    cells[y * wide + x] = ink;
                }
            }
        }
    }

    /** @return the grid as a picture, one point for each cell */
    public Image image() {
        WritableImage image = new WritableImage(wide, high);
        for (int y = 0; y < high; y++) {
            for (int x = 0; x < wide; x++) {
                image.getPixelWriter().setArgb(x, y, cells[y * wide + x]);
            }
        }
        return image;
    }
}
