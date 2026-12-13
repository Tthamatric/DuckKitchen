package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.alpha;
import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.CellGrid.stamp;

import duckkitchen.logic.prep.PrepStep;
import duckkitchen.ui.art.DockArt.Look;
import duckkitchen.ui.core.PixelText;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/** The things drawn on the cutting board: scales, cut lines, worms, shell bits and the scrap bucket,
 * with the kitchen around the board. */
public final class PrepArt {

    /** Middle of the mouth of the scrap bin. */
    public static final double BIN_X = 912;
    /** Screen height of the scrap bin. */
    public static final double BIN_Y = 402;
    /** Middle of the garnish tray, above the bin. */
    public static final double TRAY_X = 908;
    /** Middle of the garnish tray, above the bin. */
    public static final double TRAY_Y = 272;

    private PrepArt() {
    }

    /** Pixels of one arc-shaped scale: o shadow, l light, . body. */
    private static final String[] SCALES = {"..oo..", "....o.", ".l...o", ".l...o", "....o.",
        "..oo.."};
    /** Half the side of the grid worms are stamped into, in blocks. */
    private static final int REACH = 40;
    /** Size of one block of a worm or a shell bit: as big as a cell of the creature. */
    private static double block = 8;

    /** Makes worms and shell bits as chunky as the cells of the creature on the board. */
    public static void sizeWorms(double cell) {
        block = Math.max(4, Math.round(cell * 0.42));
    }

    /**
     * One square of the scales still on the creature, on a grid twice as fine as its picture.
     *
     * @param g where to draw
     * @param parts the creature on the board
     * @param skin colour of the fish
     * @param u left of the square, in half pixels
     * @param v top of the square, in half pixels
     * @param side side of the square, in half pixels
     */
    public static void scales(GraphicsContext g, FishParts parts, Color skin, int u, int v, int side) {
        // See-through, so the round shading of the body still shows under the scales.
        Color dark = skin.interpolate(Color.web("#3a1c14"), 0.55).deriveColor(0, 1, 1, 0.7);
        Color mid = skin.interpolate(Color.WHITE, 0.25).deriveColor(0, 1, 1, 0.22);
        Color light = skin.interpolate(Color.WHITE, 0.7).deriveColor(0, 1, 1, 0.75);
        double half = parts.cell / 2;
        for (int y = v; y < v + side; y++) {
            for (int x = u; x < u + side; x++) {
                if (!parts.isMeatCell(x / 2, y / 2)) {
                    continue;
                }
                // Every other column of scales sits half a scale lower.
                char pixel = SCALES[(y + x / 6 % 2 * 3) % 6].charAt(x % 6);
                g.setFill(pixel == 'o' ? dark : pixel == 'l' ? light : mid);
                g.fillRect(parts.left + x * half, parts.top + y * half, half, half);
            }
        }
    }

    /** A soft light that breathes round a scale still to be found. */
    public static void glint(GraphicsContext g, double x, double y, double time) {
        // Neighbours are out of step, so they do not breathe as one.
        double wave = Math.sin((time + (x * 7 + y * 3) % 100 / 100) * Math.PI * 2);
        for (int ring = 3; ring >= 1; ring--) {
            double r = ring * 8 + wave * 4;
            g.setFill(Color.web("#fff6a8", 0.2 + 0.08 * wave));
            for (double dx = -r; dx <= r; dx += 4) {
                for (double dy = -r; dy <= r; dy += 4) {
                    if (dx * dx + dy * dy <= r * r) {
                        g.fillRect(Math.round((x + dx) / 2) * 2, Math.round((y + dy) / 2) * 2, 4, 4);
                    }
                }
            }
        }
        g.setFill(Color.web("#ffffff", 0.6 + 0.4 * wave));
        g.fillRect(x - 4, y - 4, 8, 8);
    }

    /** A loose scale flying off: a few outlined pixels. */
    public static void flake(GraphicsContext g, double x, double y, double size, Color skin, boolean corner) {
        int[][] shape = corner ? new int[][] {{1, 0}, {0, 1}, {1, 1}}
                : new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}};
        g.setFill(Color.web("#1d1420"));
        for (int[] dot : shape) {
            g.fillRect(x + dot[0] * size - 2, y + dot[1] * size - 2, size + 4, size + 4);
        }
        g.setFill(skin.interpolate(Color.WHITE, 0.5));
        for (int[] dot : shape) {
            g.fillRect(x + dot[0] * size, y + dot[1] * size, size, size);
        }
    }

    /** Rounds to the pixel grid of the dashed lines. */
    private static double snap(double value) {
        return Math.round(value / 3) * 3;
    }

    /**
     * A cut line, upright or level, of cream chalk stitches ringed with the fish art's dark outline.
     *
     * @param g where to draw
     * @param line {x1, y1, x2, y2}
     */
    public static void cutLine(GraphicsContext g, double[] line) {
        boolean upright = line[0] == line[2];
        double across = snap(upright ? line[0] : line[1]);
        double from = snap(upright ? line[1] : line[0]);
        double to = snap(upright ? line[3] : line[2]);
        for (double a = from; a + 12 <= to + 3; a += 21) {
            strip(g, upright, across, a, a + 12, 6, "#1d1420");
            strip(g, upright, across, a + 3, a + 9, 3, "#fff8e8");
        }
    }

    private static void strip(GraphicsContext g, boolean upright, double across, double from,
            double to, double half, String color) {
        g.setFill(Color.web(color));
        if (upright) {
            g.fillRect(across - half, from, half * 2, to - from);
        } else {
            g.fillRect(from, across - half, to - from, half * 2);
        }
    }

    /** Draws a grid of blocks with a dark pixel outline round it, its middle at (x, y). */
    private static void blocks(GraphicsContext g, Color[][] grid, double x, double y) {
        for (int row = 1; row < grid.length - 1; row++) {
            for (int col = 1; col < grid[row].length - 1; col++) {
                Color color = grid[row][col];
                if (color == null && (grid[row][col - 1] != null || grid[row][col + 1] != null
                        || grid[row - 1][col] != null || grid[row + 1][col] != null)) {
                    color = Color.web("#1d1420");
                }
                if (color != null) {
                    g.setFill(color);
                    g.fillRect(x + (col - REACH) * block, y + (row - REACH) * block, block, block);
                }
            }
        }
    }

    private static void put(Color[][] grid, int x, int y, Color color) {
        if (x + REACH >= 0 && y + REACH >= 0 && x + REACH < REACH * 2 && y + REACH < REACH * 2) {
            grid[y + REACH][x + REACH] = color;
        }
    }

    /**
     * Stamps a thick line of blocks along a path.
     *
     * @param path points in blocks from the middle of the grid
     * @param green true for the round green worm, false for the pink ringed one
     * @return the grid, with a face on the far end
     */
    private static Color[][] body(List<double[]> path, boolean green) {
        Color[][] grid = new Color[REACH * 2][REACH * 2];
        Color base = Color.web(green ? "#9ccc4c" : "#ff9eaa");
        Color band = Color.web(green ? "#86b83c" : "#f0828f");
        Color shine = Color.web(green ? "#e2f4a0" : "#ffd8dc");
        Color dark = Color.web(green ? "#6c9c34" : "#d9667c");
        Color deep = Color.web(green ? "#4e7c26" : "#b0485e");
        double length = 0;
        double[] last = path.get(0);
        double[] way = {0, -1};
        for (int i = 1; i < path.size(); i++) {
            double dx = path.get(i)[0] - path.get(i - 1)[0];
            double dy = path.get(i)[1] - path.get(i - 1)[1];
            double piece = Math.hypot(dx, dy);
            if (piece == 0) {
                continue;
            }
            way = new double[] {dx / piece, dy / piece};
            for (double t = 0; t < piece; t += 0.5) {
                double along = length + t;
                last = new double[] {path.get(i - 1)[0] + dx * t / piece,
                    path.get(i - 1)[1] + dy * t / piece};
                boolean ring = (int) (along / 2.5) % 2 == 1;
                int thick = along < 1.5 ? 2 : 4;
                for (int a = 0; a < thick; a++) {
                    double side = a - (thick - 1) / 2.0;
                    Color color = thick == 2 ? (a == 0 ? base : dark)
                            : a == 0 ? (ring ? base : shine)
                            : a == 1 ? (ring ? band : base)
                            : a == 2 ? (ring ? dark : base) : (ring ? deep : dark);
                    // a wet glint every now and then on the lit side
                    if (a == 0 && !ring && (int) (along * 2) % 5 == 0) {
                        color = Color.WHITE;
                    }
                    put(grid, (int) Math.round(last[0] - way[1] * side),
                            (int) Math.round(last[1] + way[0] * side), color);
                }
            }
            length += piece;
        }
        if (length > 3) {
            // a head as wide as the body: a rounded tip and two eyes
            double[] tip = {last[0] + way[0], last[1] + way[1]};
            Color eye = Color.web("#1d1420");
            for (int a = 1; a <= 2; a++) {
                double side = a - 1.5;
                put(grid, (int) Math.round(tip[0] - way[1] * side),
                        (int) Math.round(tip[1] + way[0] * side), base);
                put(grid, (int) Math.round(last[0] - way[1] * side),
                        (int) Math.round(last[1] + way[0] * side), eye);
            }
            if (green) {
                // the green one also has two feelers on its head, bending outwards
                for (int side = -1; side <= 1; side += 2) {
                    put(grid, (int) Math.round(last[0] + way[0] * 2 - way[1] * side * 1.5),
                            (int) Math.round(last[1] + way[1] * 2 + way[0] * side * 1.5), eye);
                    put(grid, (int) Math.round(last[0] + way[0] * 3 - way[1] * side * 2.5),
                            (int) Math.round(last[1] + way[1] * 3 + way[0] * side * 2.5), eye);
                }
            }
        }
        return grid;
    }

    private static void hole(GraphicsContext g, double x, double y) {
        String[] shape = {".ooooo.", "ooooooo", ".ooooo."};
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length(); col++) {
                if (shape[row].charAt(col) == 'o') {
                    g.setFill(Color.web(row == 0 ? "#3a1a1c" : "#6a2e30"));
                    g.fillRect(x + (col - 3.5) * block, y + (row - 1.5) * block, block, block);
                }
            }
        }
    }

    /**
     * A worm looking out of its hole.
     *
     * @param g where to draw
     * @param green which of the two kinds of worm
     * @param x the hole
     * @param y the hole
     * @param out 0 hidden to 1 right out
     */
    public static void worm(GraphicsContext g, boolean green, double x, double y, double out) {
        hole(g, x, y);
        double phase = System.currentTimeMillis() / 220.0 + x;
        List<double[]> path = new ArrayList<>();
        for (double t = 0; t <= 2 + 9 * out; t += 0.5) {
            path.add(new double[] {(Math.sin(t / 2.6 + phase) - Math.sin(phase)) * 0.9, -t});
        }
        blocks(g, body(path, green), x, y);
    }

    /** A worm stretched between its hole and the tweezers. */
    public static void pulledWorm(GraphicsContext g, boolean green, double x, double y, double toX,
            double toY) {
        hole(g, x, y);
        double endX = (toX - x) / block;
        double endY = (toY - y) / block;
        List<double[]> path = new ArrayList<>();
        for (double t = 0; t <= 1; t += 0.1) {
            double bend = 2 * t * (1 - t);
            path.add(new double[] {bend * (endX / 2 + 4) + t * t * endX,
                bend * endY / 2 + t * t * endY});
        }
        blocks(g, body(path, green), x, y);
    }

    /** A worm on its way to the bin, free of its hole. */
    public static void looseWorm(GraphicsContext g, boolean green) {
        List<double[]> path = new ArrayList<>();
        for (double t = -7; t <= 7; t += 0.5) {
            path.add(new double[] {Math.sin(t / 2.6) * 1.8, -t});
        }
        blocks(g, body(path, green), 0, 0);
    }

    /** A broken bit of shell stuck in an oyster. */
    public static void shellBit(GraphicsContext g, double x, double y) {
        String[] shape = {"..ww..", ".wwww.", "wwwsww", ".wsss.", "..s..."};
        Color[][] grid = new Color[REACH * 2][REACH * 2];
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length(); col++) {
                char pixel = shape[row].charAt(col);
                if (pixel != '.') {
                    put(grid, col - 3, row - 2, Color.web(pixel == 'w' ? "#fff4dc" : "#d8c49a"));
                }
            }
        }
        blocks(g, grid, x, y);
    }

    /** Size of one cell of the kitchen, matching the creatures on the board. */
    private static final int PIXEL = 4;
    private static final Map<String, Image> CACHE = new HashMap<>();

    /** The prep kitchen: plank wall, shelf, counter, cutting board, banana leaf and title sign. */
    public static void kitchen(GraphicsContext g) {
        kitchen(g, null);
    }

    /**
     * The prep kitchen with its porthole.
     *
     * @param g where to draw
     * @param phase time of day seen through the porthole; none leaves the wall bare
     */
    public static void kitchen(GraphicsContext g, duckkitchen.logic.game.GameClock.Phase phase) {
        g.setImageSmoothing(false);
        // The prep screen (the one with a porthole) keeps its top right bare for the fish list.
        boolean bare = phase != null;
        stamp(g, CACHE.computeIfAbsent(bare ? "bare wall" : "wall", key -> back(bare)), 0, 0, 3);
        if (phase != null) {
            PortholeArt.draw(g, phase);
        }
        stamp(g, CACHE.computeIfAbsent("kitchen", key -> room()), 0, 0, PIXEL);
    }

    private static Image room() {
        CellGrid grid = new CellGrid(240, 135);
        board(grid);
        leaf(grid);
        sign(grid);
        return grid.image();
    }

    /** One rounded, shaded and outlined piece of the kitchen. */
    private static void piece(CellGrid grid, String hex, Look look, int x, int y, int w, int h, int r) {
        DockArt.piece(grid, m -> DockArt.part(m, hex, look, s -> s.round(x, y, w, h, r, 1)));
    }

    private static void ball(CellGrid grid, String hex, double x, double y, double radius) {
        DockArt.piece(grid, m -> DockArt.part(m, hex, Look.ROUND, s -> s.oval(x, y, radius, radius, 1)));
    }

    /** Upright planks, the counter with its drawers and, unless bare, jars and hanging pans. */
    private static Image back(boolean bare) {
        CellGrid grid = new CellGrid(320, 180);
        for (int x = 0; x < 320; x += 20) {
            piece(grid, x / 20 % 2 == 0 ? "#b88454" : "#ac784c", Look.WALL, x, -2, 19, 134, 1);
        }
        if (!bare) {
            shelfAndPans(grid);
        }
        piece(grid, "#c89058", Look.DECK, -4, 128, 328, 16, 2);
        piece(grid, "#8c5c3c", Look.WALL, -4, 144, 328, 40, 2);
        for (int x = 20; x < 320; x += 70) {
            piece(grid, "#9c6844", Look.ROUND, x, 150, 54, 28, 3);
            ball(grid, "#e8c060", x + 27, 156, 2.5);
        }
        return grid.image();
    }

    /** Decorations of the top right. */
    private static void shelfAndPans(CellGrid grid) {
        String[] jars = {"#e8f0f4", "#f4d070", "#d8745c", "#a8d070"};
        piece(grid, "#7c5034", Look.DECK, 238, 21, 70, 5, 2);
        for (int i = 0; i < jars.length; i++) {
            piece(grid, jars[i], Look.ROUND, 242 + i * 17, 8, 11, 13, 3);
            piece(grid, "#8c5c3c", Look.FLAT, 243 + i * 17, 5, 9, 4, 1);
        }
        // two pans on a rail, above the garnish tray
        piece(grid, "#7c5034", Look.DECK, 287, 31, 33, 4, 1);
        for (int i = 0; i < 2; i++) {
            int x = 296 + i * 15;
            int y = 46 + i * 5;
            grid.line(x, 35, x, y - 7, 1, argb("#4a2416"));
            ball(grid, i == 0 ? "#c8584c" : "#8c949c", x, y, 8);
        }
    }

    private static void board(CellGrid grid) {
        grid.round(37, 26, 178, 99, 11, argb("#4e321e"));
        grid.round(33, 20, 180, 101, 11, argb("#2a1a18"));
        grid.round(34, 21, 178, 99, 10, argb("#b8814a"));
        grid.round(34, 21, 178, 96, 10, argb("#d9a566"));
        grid.round(37, 24, 172, 90, 8, argb("#f2cf94"));
        // The groove that catches the juice.
        grid.round(40, 27, 166, 84, 7, argb("#cf9c5e"));
        grid.round(41, 29, 164, 81, 6, argb("#eec688"));
        for (int i = 0; i < 80; i++) {
            int x = 44 + i * 37 % 140;
            int y = 31 + i * 17 % 76;
            grid.box(x, y, 6 + i * 7 % 16, 1, argb(i % 4 == 0 ? "#f6d8a0" : "#e0b274"));
        }
        // Old knife marks.
        for (int[] cut : new int[][] {{52, 96, 63, 90}, {178, 38, 190, 44}, {60, 40, 66, 36}}) {
            grid.line(cut[0], cut[1], cut[2], cut[3], 1, argb("#c89458"));
        }
        grid.oval(204, 30, 3.4, 3.4, argb("#2a1a18"));
        grid.oval(204, 30.5, 2.4, 2.4, argb("#80522e"));
    }

    /** The banana leaf the fish is laid on: pointed ends, a midrib, veins and a torn edge. */
    private static void leaf(CellGrid grid) {
        int middle = 71;
        for (int x = 56; x < 192; x++) {
            double along = (x - 56) / 136.0;
            double half = 33 * Math.pow(Math.sin(Math.PI * Math.min(0.995, along * 0.96 + 0.02)), 0.62);
            for (int y = (int) (middle - half); y <= middle + half; y++) {
                double from = Math.abs(y - middle) / Math.max(1, half);
                boolean vein = Math.floorMod(x - Math.abs(y - middle) * 3 / 4, 11) == 0;
                int color = argb(from > 0.9 ? "#2c6636" : y < middle ? "#4f9a54" : "#438a4a");
                if (vein && from < 0.9) {
                    color = argb(y < middle ? "#6cb868" : "#59a45a");
                }
                grid.put(x, y, color);
            }
            grid.put(x, (int) (middle - half), argb("#1f4a2a"));
            grid.put(x, (int) (middle + half), argb("#1f4a2a"));
            // A shadow on the board under the leaf.
            grid.box(x, (int) (middle + half) + 1, 1, 2, argb("#c8955a"));
        }
        grid.box(50, middle - 1, 140, 3, argb("#8ccc74"));
        grid.box(50, middle + 1, 140, 1, argb("#5c9c50"));
        // Splits in the edge.
        for (int[] split : new int[][] {{86, 44, 89, 49}, {150, 45, 147, 50}, {114, 99, 116, 94}}) {
            grid.line(split[0], split[1], split[2], split[3], 1, argb("#2c6636"));
        }
    }

    private static void sign(CellGrid grid) {
        for (int x : new int[] {90, 150}) {
            grid.line(x, 0, x, 12, 1, argb("#c8a870"));
        }
        grid.round(78, 11, 94, 12, 3, argb("#2a1a18"));
        grid.round(79, 12, 92, 10, 2, argb("#8a5a34"));
        grid.round(80, 13, 90, 8, 2, argb("#4a2c18"));
        grid.box(80, 12, 90, 1, argb("#c08a54"));
        for (int x : new int[] {82, 167}) {
            grid.box(x, 16, 2, 2, argb("#f0c060"));
        }
    }

    /** The small plate that keeps heads and tails for decorating the dish. */
    public static void tray(GraphicsContext g) {
        Image plate = CACHE.computeIfAbsent("tray", key -> {
            CellGrid grid = new CellGrid(28, 34);
            grid.oval(15, 18, 12.5, 15.5, alpha("#000000", 0.25));
            grid.oval(13.5, 16, 12.5, 15.5, argb("#2a1a18"));
            grid.oval(13.5, 16, 11.5, 14.5, argb("#aebcc6"));
            grid.oval(13.5, 15, 11, 13.5, argb("#ffffff"));
            grid.oval(13.5, 15.5, 8, 10.5, argb("#e4eef2"));
            grid.oval(13.5, 15, 7.5, 10, argb("#fbfdfd"));
            for (int k = 0; k < 14; k++) {
                int half = (int) Math.round(3.4 * Math.sin(Math.PI * (k + 0.5) / 14));
                grid.box(7 + k, 22 - half, 1, half * 2 + 1, argb(k % 3 == 0 ? "#7ac870" : "#4f9a54"));
            }
            grid.box(7, 22, 14, 1, argb("#a8e090"));
            return grid.image();
        });
        stamp(g, plate, TRAY_X - 54, TRAY_Y - 66, PIXEL);
        PixelText.shadowed(g, "garnish", TRAY_X, TRAY_Y + 70, 1.5, Color.WHITE,
                TextAlignment.CENTER);
    }

    /** Size of one tool card at the left. */
    public static final double CARD_W = 104;
    public static final double CARD_H = 78;

    /**
     * One tool on a wooden card with its name along the bottom.
     *
     * @param chosen the tool in the hand
     * @param needed false if this creature has no job for it
     * @param done true once its job is finished
     */
    public static void toolCard(GraphicsContext g, PrepStep step, double x, double y,
            boolean chosen, boolean needed, boolean done) {
        double left = chosen ? x + 9 : x;
        Image card = CACHE.computeIfAbsent("card" + step + chosen, key -> card(step, chosen));
        stamp(g, card, left, y, 2);
        String name = step.getTool().toUpperCase(java.util.Locale.ROOT);
        double cell = Math.min(1.25, 1.25 * (CARD_W - 18) / PixelText.width(name, 1.25));
        PixelText.plain(g, name, left + CARD_W / 2, y + CARD_H - 15, cell, Color.web("#fff3dc"));
        if (!needed) {
            stamp(g, CACHE.computeIfAbsent("dim", key -> {
                CellGrid grid = new CellGrid(52, 39);
                grid.round(0, 0, 52, 39, 5, alpha("#33201a", 0.62));
                return grid.image();
            }), left, y, 2);
            return;
        }
        stamp(g, CACHE.computeIfAbsent("badge" + done, key -> badge(done)), left + CARD_W - 15, y - 9, 3);
    }

    private static Image card(PrepStep step, boolean chosen) {
        CellGrid grid = new CellGrid(52, 39);
        grid.round(1, 2, 51, 37, 5, alpha("#000000", 0.3));
        piece(grid, chosen ? "#ffc23a" : "#b07c46", Look.DECK, 1, 1, 49, 36, 5);
        piece(grid, "#fff3dc", Look.FLAT, 3, 3, 45, 27, 4);
        piece(grid, "#5a3820", Look.FLAT, 3, 31, 45, 5, 2);
        CellGrid tool = icon(step, false);
        for (int y = 0; y < tool.high; y++) {
            for (int x = 0; x < tool.wide; x++) {
                if (tool.get(x, y) != 0) {
                    grid.put(x + 1, y + 1, tool.get(x, y));
                }
            }
        }
        return grid.image();
    }

    /**
     * A chubby picture of a tool, 48 cells by 30, its working end at the left.
     *
     * @param pinched true for the tweezers and shears with their jaws shut, as in the hand
     */
    static CellGrid icon(PrepStep step, boolean pinched) {
        CellGrid grid = new CellGrid(48, 30);
        switch (step) {
            case SCALE -> {
                piece(grid, "#c4d0dc", Look.ROUND, 4, 7, 18, 17, 5);
                for (int y = 10; y < 22; y += 4) {
                    for (int x = 8; x < 19; x += 4) {
                        grid.box(x, y, 2, 2, argb("#5c6878"));
                    }
                }
                piece(grid, "#94a0ac", Look.FLAT, 20, 13, 8, 5, 1);
                piece(grid, "#c0824e", Look.ROUND, 26, 10, 20, 11, 5);
                grid.box(38, 15, 3, 2, argb("#f0c040"));
            }
            case TRIM -> {
                shape(grid, "#d4dee8", Look.ROUND, 1, 22, 8, 11, 18, 7, 30, 8, 30, 21);
                grid.line(8, 12, 28, 10, 2, argb("#ffffff"));
                piece(grid, "#c0824e", Look.ROUND, 29, 9, 18, 12, 4);
                grid.box(34, 14, 2, 2, argb("#f0c040"));
                grid.box(41, 14, 2, 2, argb("#f0c040"));
            }
            case PICK -> {
                int gap = pinched ? 7 : 0;
                shape(grid, "#c4d0dc", Look.ROUND, 4, 5 + gap, 8, 3 + gap, 44, 12, 44, 15, 30, 14);
                shape(grid, "#aab6c4", Look.ROUND, 4, 25 - gap, 8, 27 - gap, 44, 18, 44, 15, 30, 16);
                piece(grid, "#8c98a8", Look.ROUND, 30, 8, 17, 15, 5);
                piece(grid, "#ff90a0", Look.ROUND, 1, 3 + gap, 7, 5, 2);
                piece(grid, "#ff90a0", Look.ROUND, 1, 22 - gap, 7, 5, 2);
            }
            case CUT -> {
                int gap = pinched ? 8 : 0;
                shape(grid, "#c4d0dc", Look.ROUND, 2, 4 + gap, 8, 3 + gap, 30, 14, 26, 18);
                shape(grid, "#aab6c4", Look.ROUND, 2, 26 - gap, 8, 27 - gap, 30, 16, 26, 12);
                for (int y : pinched ? new int[] {5, 14} : new int[] {2, 17}) {
                    piece(grid, "#e05848", Look.ROUND, 29, y, 17, 11, 5);
                    grid.round(33, y + 3, 9, 5, 2, argb("#5a2018"));
                }
                ball(grid, "#f0c040", 26, 15, 3);
            }
            case SQUEEZE -> {
                piece(grid, "#d6f2fb", Look.ROUND, 8, 8, 26, 14, 4);
                grid.box(12, 13, 20, 6, argb("#5a3c78"));
                grid.box(11, 10, 18, 1, argb("#ffffff"));
                shape(grid, "#c4d0dc", Look.FLAT, 1, 15, 9, 12, 9, 18);
                piece(grid, "#94a0ac", Look.FLAT, 33, 5, 4, 20, 1);
                DockArt.piece(grid, m -> DockArt.part(m, "#e05848", Look.ROUND, s -> s.oval(40, 15, 7, 8, 1)));
            }
        }
        return grid;
    }

    private static void shape(CellGrid grid, String hex, Look look, double... points) {
        DockArt.piece(grid, m -> DockArt.part(m, hex, look, s -> s.poly(1, points)));
    }

    private static Image badge(boolean done) {
        CellGrid grid = new CellGrid(8, 8);
        grid.oval(4, 4, 3.9, 3.9, argb("#2a1a18"));
        grid.oval(4, 4, 2.9, 2.9, argb(done ? "#4aa842" : "#f4b81c"));
        if (done) {
            for (int[] at : new int[][] {{2, 4}, {3, 5}, {4, 4}, {5, 3}}) {
                grid.put(at[0], at[1], argb("#ffffff"));
            }
        } else {
            grid.put(3, 2, argb("#fff0b0"));
        }
        return grid.image();
    }

    /** The wooden bucket the cut parts and worms are thrown into, with what is in it peeping out. */
    public static void bin(GraphicsContext g, int pieces) {
        int shown = Math.min(pieces, 6);
        stamp(g, CACHE.computeIfAbsent("bin" + shown, key -> barrel(shown)), BIN_X - 44, BIN_Y - 20,
                PIXEL);
        PixelText.shadowed(g, "scraps", BIN_X, BIN_Y + 78, 1.5, Color.WHITE, TextAlignment.CENTER);
    }

    private static Image barrel(int pieces) {
        CellGrid grid = new CellGrid(24, 25);
        grid.oval(12, 22, 11, 3, alpha("#000000", 0.25));
        grid.round(2, 5, 20, 18, 5, argb("#2a1a18"));
        grid.round(3, 5, 18, 17, 4, argb("#b87c46"));
        for (int x = 6; x < 20; x += 4) {
            grid.box(x, 6, 1, 15, argb("#8a5630"));
        }
        grid.box(4, 8, 2, 12, argb("#d89c62"));
        for (int y : new int[] {9, 18}) {
            grid.box(2, y, 20, 2, argb("#6c7a86"));
            grid.box(3, y, 17, 1, argb("#a8b8c4"));
        }
        // A face on the barrel.
        for (int x : new int[] {8, 15}) {
            grid.box(x, 13, 2, 2, argb("#2a1a18"));
            grid.put(x, 13, argb("#ffffff"));
        }
        grid.box(11, 15, 2, 1, argb("#2a1a18"));
        grid.put(6, 15, argb("#ff7a9a"));
        grid.put(18, 15, argb("#ff7a9a"));
        grid.oval(12, 5, 10.5, 4.2, argb("#2a1a18"));
        grid.oval(12, 5, 9.5, 3.2, argb("#d89c62"));
        grid.oval(12, 5.4, 8, 2.4, argb("#4a2c16"));
        for (int i = 0; i < pieces; i++) {
            grid.oval(6 + i * 2.4, 5 - i % 3 * 0.8, 2, 1.6, argb(i % 2 == 0 ? "#f7cdbd" : "#9ab0c4"));
        }
        return grid.image();
    }
}
