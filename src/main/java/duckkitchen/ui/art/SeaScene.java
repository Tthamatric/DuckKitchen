package duckkitchen.ui.art;

import duckkitchen.logic.fishing.Dive;
import duckkitchen.logic.fishing.Plant;
import java.util.HashMap;
import java.util.Map;
import static duckkitchen.ui.art.CellGrid.alpha;
import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.CellGrid.mix;
import static duckkitchen.ui.art.CellGrid.stamp;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/** The things that move in the water: bubbles, ribbon weed, ink and the hook. */
public final class SeaScene {


    private static final int CELL = 4;
    private static final double VIEW_W = 960;
    private static final double VIEW_H = 540;
    private static final Map<String, Image> CACHE = new HashMap<>();

    private SeaScene() {
    }

    private static double snap(double value) {
        return Math.floor(value / CELL) * CELL;
    }

    /** Streams of bubbles climbing from the floor to the surface. */
    public static void bubbles(GraphicsContext g, double camX, double camY, double time) {
        for (int i = 0; i < 70; i++) {
            double y = Dive.DEPTH - (time * (34 + i % 5 * 11) + i * 397) % Dive.DEPTH;
            double x = i * 211 % (int) Dive.WIDTH + Math.sin(time * 1.7 + i) * 7;
            if (y < camY - 20 || y > camY + VIEW_H + 20 || x < camX - 20 || x > camX + VIEW_W + 20) {
                continue;
            }
            bubble(g, x, y, 2 + i % 3);
        }
    }

    /** One bubble, so many cells across. */
    public static void bubble(GraphicsContext g, double x, double y, int cells) {
        double size = cells * 3;
        g.setFill(Color.web("#dffcff", 0.22));
        g.fillRect(x, y, size, size);
        g.setFill(Color.web("#eaffff", 0.7));
        g.fillRect(x, y - 3, size, 3);
        g.fillRect(x, y + size, size, 3);
        g.fillRect(x - 3, y, 3, size);
        g.fillRect(x + size, y, 3, size);
        g.setFill(Color.WHITE);
        g.fillRect(x, y, 3, 3);
    }

    private static Image floor() {
        CellGrid grid = new CellGrid((int) Dive.WIDTH / CELL, 44);
        Random random = new Random(7);
        for (int x = 0; x < grid.wide; x++) {
            int top = 10 + (int) Math.round(3 * Math.sin(x * 0.05) + 1.6 * Math.sin(x * 0.17));
            for (int y = top; y < grid.high; y++) {
                int deep = y - top;
                double wave = Math.sin(x * 0.09 + deep * 0.35) * 2.5;
                int color = deep == 0 ? argb("#f6e6b8") : deep < 3 ? argb("#e2cc98")
                        : deep < 9 ? argb("#c8ac7c") : argb("#a88c66");
                if (deep > 3 && Math.floorMod((int) (deep + wave), 7) == 0) {
                    color = mix(color, argb("#5a4030"), 0.22);
                }
                if (random.nextInt(13) == 0) {
                    color = mix(color, argb(random.nextBoolean() ? "#fff4d8" : "#5a4030"), 0.35);
                }
                grid.put(x, y, color);
            }
        }
        int ink = argb("#4a3430");
        for (int i = 0; i < 40; i++) {
            int x = 10 + i * 12 + random.nextInt(8);
            int y = 17 + random.nextInt(12);
            switch (i % 4) {
                case 0 -> {
                    for (int[] stone : new int[][] {{0, 0, 4}, {5, 1, 3}, {2, 3, 2}}) {
                        grid.oval(x + stone[0], y + stone[1], stone[2] + 1, stone[2] * 0.8 + 1, ink);
                        grid.oval(x + stone[0], y + stone[1], stone[2], stone[2] * 0.8, argb("#8a8a9a"));
                        grid.put(x + stone[0] - 1, y + stone[1] - 1, argb("#d0d0de"));
                    }
                }
                case 1 -> starfish(grid, x, y, argb(i % 8 == 1 ? "#ff8a54" : "#ee628a"));
                case 2 -> shell(grid, x, y, argb(i % 8 == 2 ? "#ffc4d0" : "#fff0dc"), ink);
                default -> {
                    for (int coin = 0; coin < 3; coin++) {
                        grid.oval(x + coin * 3, y + coin % 2 * 2, 2.5, 1.8, argb("#b0802a"));
                        grid.oval(x + coin * 3, y + coin % 2 * 2 - 0.5, 1.8, 1.2, argb("#ffd84a"));
                    }
                }
            }
        }
        return grid.image();
    }

    /** A plump starfish with a face. */
    private static void starfish(CellGrid grid, int x, int y, int color) {
        double[] p = new double[20];
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double r = i % 2 == 0 ? 9 : 4.4;
            p[i * 2] = x + Math.cos(a) * r;
            p[i * 2 + 1] = y + Math.sin(a) * r * 0.85;
        }
        double[] rim = p.clone();
        for (int i = 0; i < 10; i++) {
            rim[i * 2] = x + (p[i * 2] - x) * 1.22;
            rim[i * 2 + 1] = y + (p[i * 2 + 1] - y) * 1.22;
        }
        grid.poly(argb("#5a2434"), rim);
        grid.poly(color, p);
        grid.put(x - 2, y - 1, argb("#3a1a28"));
        grid.put(x + 2, y - 1, argb("#3a1a28"));
        grid.box(x - 1, y + 1, 3, 1, argb("#3a1a28"));
        grid.put(x - 3, y + 1, argb("#ffd0c0"));
        grid.put(x + 3, y + 1, argb("#ffd0c0"));
        grid.put(x, y - 5, argb("#ffe0c0"));
    }

    private static void shell(CellGrid grid, int x, int y, int color, int ink) {
        grid.oval(x, y, 6, 5, ink);
        grid.oval(x, y, 5, 4, color);
        for (int k = -4; k <= 4; k += 2) {
            grid.line(x, y + 4, x + k, y - 3, 1, mix(color, ink, 0.25));
        }
        grid.box(x - 3, y + 3, 7, 2, color);
        grid.box(x - 3, y + 5, 7, 1, ink);
    }

    /**
     * A clump of kelp.
     *
     * @param plant where it grows
     * @param busy true when something hides in it, so that it shakes
     * @param time seconds since the dive began
     */
    public static void kelp(GraphicsContext g, Plant plant, boolean busy, double time) {
        double shake = busy ? snap(Math.sin(time * 14) * 4) : 0;
        // A plant pushed into the corner is a short one, so that it does not hide what stands behind.
        double size = plant.x() > plant.rock().x() + plant.rock().width() * 0.9 ? 0.55 : 1;
        clump(g, plant.x(), plant.y(), size, time * (busy ? 4 : 1) + plant.x() * 0.07, shake);
    }

    /** Five ribbon leaves rising from one root, swaying. */
    private static void clump(GraphicsContext g, double x, double foot, double size, double time,
            double shake) {
        int frame = Math.floorMod((int) (time * 4), 16);
        Image image = CACHE.computeIfAbsent("kelp" + frame, key -> ribbons(frame));
        stamp(g, image, x - 18 * 3 * size + shake, foot - 30 * 3 * size, 3 * size);
    }

    private static Image ribbons(int frame) {
        CellGrid grid = new CellGrid(36, 31);
        double beat = frame * Math.PI / 8;
        // Back leaves first, darker than the front ones.
        int[][] leaves = {{9, 18, 0}, {27, 16, 0}, {18, 28, 1}, {12, 21, 1}, {25, 23, 1}};
        for (int i = 0; i < leaves.length; i++) {
            int root = leaves[i][0];
            int tall = leaves[i][1];
            boolean front = leaves[i][2] == 1;
            int main = argb(front ? "#3fa864" : "#2a7a52");
            for (int k = 0; k < tall; k++) {
                double up = (double) k / tall;
                double middle = 18 + (root - 18) * (0.25 + up * 1.15)
                        + Math.sin(beat + k * 0.28 + i * 1.7) * up * 2.6
                        + Math.sin(k * 0.45 + i) * 1.1;
                int width = (int) Math.round(1 + 2.3 * Math.sin(Math.PI * Math.min(0.97, up * 0.85 + 0.1)));
                int from = (int) Math.round(middle - width / 2.0);
                grid.box(from, 30 - k, width, 1, main);
                grid.put(from, 30 - k, argb(front ? "#7ee08a" : "#46a068"));
                grid.put(from + width - 1, 30 - k, argb(front ? "#2a7a4c" : "#1c5a40"));
                if (width > 2 && k % 4 != 3) {
                    grid.put(from + width / 2, 30 - k, argb(front ? "#2f8c54" : "#216448"));
                }
            }
        }
        grid.outline(argb("#0e3028"));
        return grid.image();
    }

    /** A ragged cloud of ink round a point. */
    public static void ink(GraphicsContext g, double x, double y, double radius, double opacity) {
        Image cloud = CACHE.computeIfAbsent("ink", key -> {
            CellGrid grid = new CellGrid(56, 56);
            grid.oval(28, 28, 27, 27, alpha("#0a0812", 0.55));
            grid.oval(28, 28, 22, 22, alpha("#06050c", 0.97));
            Random random = new Random(3);
            for (int i = 0; i < 18; i++) {
                double a = i * Math.PI / 9;
                grid.oval(28 + Math.cos(a) * 21, 28 + Math.sin(a) * 21, 4 + random.nextInt(4),
                        4 + random.nextInt(4), alpha("#06050c", 0.97));
            }
            return grid.image();
        });
        g.setGlobalAlpha(opacity);
        double size = radius * 2.2 / 56;
        stamp(g, cloud, x - 28 * size, y - 28 * size, size);
        g.setGlobalAlpha(1);
    }

    /** The hook, pointing right; the caller turns it the way it travels. */
    public static void hook(GraphicsContext g) {
        Image hook = CACHE.computeIfAbsent("hook", key -> {
            CellGrid grid = new CellGrid(13, 11);
            int steel = argb("#dce6ee");
            grid.box(1, 2, 9, 2, steel);
            grid.box(9, 3, 2, 2, steel);
            grid.box(10, 4, 2, 3, steel);
            grid.box(9, 6, 2, 2, steel);
            grid.box(5, 7, 5, 2, steel);
            grid.box(5, 5, 2, 2, steel);
            grid.put(7, 6, steel);
            grid.box(1, 2, 8, 1, argb("#ffffff"));
            grid.outline(argb("#2a2430"));
            return grid.image();
        });
        stamp(g, hook, -18, -16, 2.5);
    }
}
