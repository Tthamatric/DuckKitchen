package duckkitchen.ui.art;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

/** A small picture built from rounded, lit solids, with the same cells and outline as the creatures. */
final class Solid {
    final int w;
    final int h;
    final CellGrid g;
    private int seed = 1;
    /** Which layers of a plate are painted at all; null paints every one. */
    java.util.function.IntPredicate show;
    private int layer;
    /** Sauces served with this dish, drawn in their own cups beside it. */
    final java.util.List<String> sauces = new java.util.ArrayList<>();

    /** Drawn in coordinates twice as fine as the cells, which are then the same size as a fish's. */
    Solid(int w, int h) {
        this.w = w;
        this.h = h;
        g = new CellGrid((w + 1) / 2 + 2, (h + 1) / 2 + 2);
    }

    /** A small picture that is painted by the same layers as this one. */
    Solid sub(int wide, int high) {
        Solid s = new Solid(wide, high);
        s.show = show;
        return s;
    }

    /** Everything painted from here on belongs to this layer of the plate; below zero is always painted. */
    Solid at(int k) {
        layer = k;
        return this;
    }

    private boolean on() {
        return layer < 0 || show == null || show.test(layer);
    }

    static final int DARK = 0xFF1d1420;
    private static final int SHADOW = 0xFF241a46;
    private static final int SHINE = 0xFFfff6d6;

    static int c(String hex) {
        return CellGrid.argb(hex);
    }

    static double noise(int a, int b) {
        double v = Math.sin(a * 12.9898 + b * 78.233) * 43758.5453;
        return v - Math.floor(v);
    }

    /** The cells a shape covers at least half of. */
    private boolean[][] mask(Consumer<CellGrid> shape) {
        CellGrid fine = new CellGrid(w, h);
        shape.accept(fine);
        boolean[][] m = new boolean[g.image().widthProperty().intValue()][g.image().heightProperty().intValue()];
        for (int x = 1; x < m.length - 1; x++) {
            for (int y = 1; y < m[0].length - 1; y++) {
                int n = 0;
                for (int i = 0; i < 4; i++) {
                    if (fine.get((x - 1) * 2 + i % 2, (y - 1) * 2 + i / 2) != 0) {
                        n++;
                    }
                }
                m[x][y] = n >= 2;
            }
        }
        return m;
    }

    /** Shaded exactly as the fish are: dark back, a band of light, a shadow under, glints. */
    Solid body(String base, double depth, double grain, Consumer<CellGrid> shape) {
        if (!on()) {
            return this;
        }
        int col = c(base);
        boolean[][] m = mask(shape);
        int wide = m.length;
        int high = m[0].length;
        int[][] before = new int[wide][high];
        for (int x = 0; x < wide; x++) {
            for (int y = 0; y < high; y++) {
                before[x][y] = g.get(x, y);
            }
        }
        for (int x = 1; x < wide - 1; x++) {
            for (int y = 1; y < high - 1; y++) {
                if (!m[x][y]) {
                    continue;
                }
                int top = y;
                while (m[x][top - 1]) {
                    top--;
                }
                int low = y;
                while (m[x][low + 1]) {
                    low++;
                }
                double t = (y - top + 0.5) / (low - top + 1);
                boolean checker = (x + y) % 2 == 0;
                int shaded = col;
                if (y == top && low - top > 3) {
                    shaded = CellGrid.mix(col, SHADOW, 0.34);
                } else if (t < 0.2) {
                    shaded = CellGrid.mix(col, SHADOW, checker || t < 0.14 ? 0.22 : 0.06);
                } else if (t < 0.38) {
                    shaded = CellGrid.mix(col, SHINE, checker && t > 0.3 ? 0.08 : 0.24);
                } else if (t > 0.86) {
                    shaded = CellGrid.mix(col, SHADOW, 0.26);
                } else if (t > 0.74 && checker) {
                    shaded = CellGrid.mix(col, SHADOW, 0.14);
                } else if (x % 4 == (y / 2 % 2) * 2 && y % 2 == 0) {
                    shaded = CellGrid.mix(col, SHINE, 0.16);
                }
                // Where this lies over something already there, a dark line keeps them apart.
                boolean over = !m[x - 1][y] && before[x - 1][y] != 0 || !m[x + 1][y] && before[x + 1][y] != 0
                        || !m[x][y - 1] && before[x][y - 1] != 0 || !m[x][y + 1] && before[x][y + 1] != 0;
                g.put(x, y, over ? DARK : shaded);
            }
        }
        return this;
    }

    /** One flat colour, for small marks that must not be shaded or outlined. */
    Solid flat(String hex, Consumer<CellGrid> shape) {
        if (!on()) {
            return this;
        }
        boolean[][] m = mask(shape);
        for (int x = 0; x < m.length; x++) {
            for (int y = 0; y < m[0].length; y++) {
                if (m[x][y]) {
                    g.put(x, y, c(hex));
                }
            }
        }
        return this;
    }

    /** A little picture written cell by cell, '#' painted, its corner at these cells. */
    Solid dots(String hex, int x, int y, String... rows) {
        if (!on()) {
            return this;
        }
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                if (rows[j].charAt(i) == '#') {
                    g.put(x + i, y + j, c(hex));
                }
            }
        }
        return this;
    }

    /** The picture with the fish's dark outline round it. */
    CellGrid lined() {
        var image = g.image();
        CellGrid out = new CellGrid((int) image.getWidth(), (int) image.getHeight());
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                out.put(x, y, g.get(x, y));
            }
        }
        out.outline(DARK);
        return out;
    }

    Solid oval(String base, double grain, double cx, double cy, double rx, double ry) {
        return body(base, Math.max(1.5, Math.min(rx, ry) * 0.8), grain, m -> m.oval(cx, cy, rx, ry, 1));
    }

    Solid poly(String base, double depth, double grain, double... points) {
        return body(base, depth, grain, m -> m.poly(1, points));
    }

    Solid round(String base, double depth, double grain, int x, int y, int wide, int high, int r) {
        return body(base, depth, grain, m -> m.round(x, y, wide, high, r, 1));
    }

    /** A curved bar from one end to the other, bent towards the middle point. */
    Solid tube(String base, double grain, int thick, double x0, double y0, double cx, double cy, double x1,
            double y1) {
        return body(base, Math.max(1.5, thick * 0.55), grain, m -> bend(m, x0, y0, cx, cy, x1, y1, thick));
    }

    /** One solid along a path of x, y, radius, thinning or swelling from point to point. */
    Solid chain(String base, double depth, double grain, double... xyr) {
        return body(base, depth, grain, m -> {
            for (int i = 0; i + 5 < xyr.length; i += 3) {
                for (int k = 0; k <= 24; k++) {
                    double t = k / 24.0;
                    double r = xyr[i + 2] + (xyr[i + 5] - xyr[i + 2]) * t;
                    m.oval(xyr[i] + (xyr[i + 3] - xyr[i]) * t, xyr[i + 1] + (xyr[i + 4] - xyr[i + 1]) * t,
                            r, r, 1);
                }
            }
        });
    }

    /** Tints what is already painted inside a shape. */
    Solid tint(String hex, double strength, Consumer<CellGrid> shape) {
        if (!on()) {
            return this;
        }
        boolean[][] m = mask(shape);
        for (int x = 0; x < m.length; x++) {
            for (int y = 0; y < m[0].length; y++) {
                if (m[x][y] && g.get(x, y) != 0 && g.get(x, y) != DARK) {
                    g.put(x, y, CellGrid.mix(g.get(x, y), c(hex), strength));
                }
            }
        }
        return this;
    }

    Solid line(String hex, double strength, int thick, double x0, double y0, double cx, double cy,
            double x1, double y1) {
        return tint(hex, strength, m -> bend(m, x0, y0, cx, cy, x1, y1, thick));
    }

    Solid spot(String hex, double strength, double cx, double cy, double rx, double ry) {
        return tint(hex, strength, m -> m.oval(cx, cy, rx, ry, 1));
    }

    /** A broken scatter of two colours over a rectangle, for crumbs and pith. */
    Solid speckle(String light, String dark, int step, double strength, int x0, int y0, int x1, int y1) {
        if (!on()) {
            return this;
        }
        for (int x = x0 / 2 + 1; x <= x1 / 2; x++) {
            for (int y = y0 / 2 + 1; y <= y1 / 2; y++) {
                double n = noise(x, y);
                if (g.get(x, y) != 0 && g.get(x, y) != DARK && (n < 0.13 || n > 0.87)) {
                    g.put(x, y, CellGrid.mix(g.get(x, y), c(n > 0.5 ? light : dark), strength));
                }
            }
        }
        return this;
    }

    /** The same scatter kept inside a shape, so that the plate round it stays clean. */
    Solid speckle(String light, String dark, double strength, Consumer<CellGrid> shape) {
        if (!on()) {
            return this;
        }
        boolean[][] m = mask(shape);
        for (int x = 0; x < m.length; x++) {
            for (int y = 0; y < m[0].length; y++) {
                double n = noise(x, y);
                if (m[x][y] && g.get(x, y) != 0 && g.get(x, y) != DARK && (n < 0.13 || n > 0.87)) {
                    g.put(x, y, CellGrid.mix(g.get(x, y), c(n > 0.5 ? light : dark), strength));
                }
            }
        }
        return this;
    }

    static void bend(CellGrid m, double x0, double y0, double cx, double cy, double x1, double y1,
            int thick) {
        double px = x0;
        double py = y0;
        for (int i = 1; i <= 14; i++) {
            double t = i / 14.0;
            double a = (1 - t) * (1 - t);
            double b = 2 * (1 - t) * t;
            double x = a * x0 + b * cx + t * t * x1;
            double y = a * y0 + b * cy + t * t * y1;
            m.line(px, py, x, y, thick, 1);
            px = x;
            py = y;
        }
    }

    /** Lays another picture on this one with its top left corner here. */
    Solid put(Solid other, int x, int y) {
        if (!on()) {
            return this;
        }
        CellGrid from = other.lined();
        for (int i = 0; i < other.w; i++) {
            for (int j = 0; j < other.h; j++) {
                if (from.get(i, j) != 0) {
                    g.put(x / 2 + i, y / 2 + j, from.get(i, j));
                }
            }
        }
        return this;
    }

    Solid add(Solid other, int x, int y) {
        if (!on()) {
            return this;
        }
        return put(other, x, y);
    }

    /** Lays a smaller copy of another picture centred here, optionally turned. */
    Solid stamp(Solid other, double cx, double cy, double scale, double degrees) {
        if (!on()) {
            return this;
        }
        CellGrid from = other.lined();
        int ow = (int) from.image().getWidth();
        int oh = (int) from.image().getHeight();
        double a = Math.toRadians(degrees);
        double mx = cx / 2 + 1;
        double my = cy / 2 + 1;
        int reach = (int) Math.ceil(Math.hypot(ow, oh) * scale / 2) + 1;
        for (int x = (int) mx - reach; x <= mx + reach; x++) {
            for (int y = (int) my - reach; y <= my + reach; y++) {
                double dx = x + 0.5 - mx;
                double dy = y + 0.5 - my;
                int u = (int) Math.floor((dx * Math.cos(a) + dy * Math.sin(a)) / scale + ow / 2.0);
                int v = (int) Math.floor((-dx * Math.sin(a) + dy * Math.cos(a)) / scale + oh / 2.0);
                if (from.get(u, v) != 0) {
                    g.put(x, y, from.get(u, v));
                }
            }
        }
        return this;
    }

    /** Lays another picture on this one; its edge is drawn only where it overlaps something. */
    Solid lay(Solid other, int cellsRight, int cellsDown) {
        if (!on()) {
            return this;
        }
        CellGrid from = other.lined();
        for (int x = 0; x < from.image().getWidth(); x++) {
            for (int y = 0; y < from.image().getHeight(); y++) {
                if (other.g.get(x, y) != 0 || from.get(x, y) != 0 && g.get(x + cellsRight, y + cellsDown) != 0) {
                    g.put(x + cellsRight, y + cellsDown, from.get(x, y));
                }
            }
        }
        return this;
    }

    /**
     * This picture centred on a sheet of the given cells, five points a cell, turned by some
     * degrees: the form the cooking screens draw.
     */
    Image sprite(int wide, int high, double degrees) {
        CellGrid from = lined();
        int ow = (int) from.image().getWidth();
        int oh = (int) from.image().getHeight();
        double a = Math.toRadians(degrees);
        WritableImage out = new WritableImage(wide * 5, high * 5);
        for (int x = 0; x < wide; x++) {
            for (int y = 0; y < high; y++) {
                double dx = x + 0.5 - wide / 2.0;
                double dy = y + 0.5 - high / 2.0;
                int u = (int) Math.floor(dx * Math.cos(a) + dy * Math.sin(a) + ow / 2.0);
                int v = (int) Math.floor(-dx * Math.sin(a) + dy * Math.cos(a) + oh / 2.0);
                int argb = from.get(u, v);
                for (int i = 0; argb != 0 && i < 25; i++) {
                    out.getPixelWriter().setArgb(x * 5 + i % 5, y * 5 + i / 5, argb);
                }
            }
        }
        return out;
    }

    private static final Map<String, Image> KEPT = new HashMap<>();

    /** Draws a picture that is made once and kept under a name, as {@link #show} does. */
    static void keep(GraphicsContext gc, String name, Supplier<Solid> picture, double x, double y,
            double unit) {
        Image image = KEPT.computeIfAbsent(name, key -> picture.get().img());
        double cell = unit * 2;
        CellGrid.stamp(gc, image, x - image.getWidth() * cell / 2, y - image.getHeight() * cell / 2, cell);
    }

    Image img() {
        return lined().image();
    }

    /** Draws centred on a point; one drawing unit is so many screen points. */
    void show(GraphicsContext gc, double x, double y, double unit) {
        Image image = img();
        double cell = unit * 2;
        CellGrid.stamp(gc, image, x - image.getWidth() * cell / 2, y - image.getHeight() * cell / 2, cell);
    }
}
