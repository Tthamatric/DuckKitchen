package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.CellGrid.mix;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.game.GameClock;
import duckkitchen.ui.art.DockArt.Look;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * The settings screen's picture: a small plank sign hung under the sea of the chosen place, and the
 * sliders a fish swims along. Everything except the words.
 */
public final class SettingsArt {

    /** Side of one cell on screen. */
    private static final int CELL = 3;

    /** The sea of each place, painted when first shown. */
    private static final Map<Integer, Image> SEAS = new HashMap<>();

    /** The plants of each place, which sway, and what stands before them. */
    private static final Map<Integer, Image> PLANTS = new HashMap<>();
    private static final Map<Integer, Image> FRONTS = new HashMap<>();

    /** The two moon jellies of the deep, each on its own sheet so that it can bob. */
    private static Image[] jellies;

    /** Rings of two sizes. */
    private static final Image[] BUBBLES = new Image[2];

    /** The sign without and with the back button lit. */
    private static final Image[] SIGNS = new Image[2];

    private SettingsArt() {
    }

    /**
     * @param g where to draw
     * @param map 0 Coral Island, 1 Shipwreck Bay, 2 Glowing Deep
     * @param overBack true to light the back button
     * @param time seconds, for the fish swimming behind the sign
     */
    public static void board(GraphicsContext g, int map, boolean overBack, double time) {
        int lit = overBack ? 1 : 0;
        if (SIGNS[lit] == null) {
            SIGNS[lit] = sign(overBack ? "#f4b458" : "#e89c40").image();
        }
        g.setImageSmoothing(false);
        CellGrid.stamp(g, SEAS.computeIfAbsent(map, key -> sea(key).image()), 0, 0, CELL);
        light(g, time);
        passers(g, map, time);
        if (map == 0) {
            // a turtle paddles all the way across, behind the sign
            TurtleSwim.one(g, 0, GameClock.Phase.NOON, time * 34 % 1300 - 160,
                    292 + Math.sin(time * 0.8) * 14, 2, true, Math.sin(time * 2) * 4);
        }
        if (map == 2) {
            jellies(g, time);
            sparks(g, time);
        }
        swimmers(g, map, time);
        sway(g, PLANTS.computeIfAbsent(map, key -> plants(key).image()), map == 1 ? 3 : 1.5, time);
        CellGrid.stamp(g, FRONTS.computeIfAbsent(map, key -> front(key).image()), 0, 0, CELL);
        bubbles(g, time);
        CellGrid.stamp(g, SIGNS[lit], 0, 0, CELL);
    }

    /** Shafts of light that shift and breathe, and glints running along the surface. */
    private static void light(GraphicsContext g, double time) {
        int[][] shafts = {{120, 36}, {330, 18}, {640, 48}, {840, 24}};
        for (int k = 0; k < shafts.length; k++) {
            double x = shafts[k][0] + Math.sin(time * 0.4 + k * 1.7) * 40;
            double wide = shafts[k][1];
            g.setFill(Color.web("#ffffff", 0.05 + 0.04 * Math.sin(time * 0.9 + k * 2)));
            g.fillPolygon(new double[] {x, x + wide, x + wide - 90, x - 120},
                    new double[] {0, 0, 440, 440}, 4);
        }
        g.setFill(Color.web("#ffffff", 0.55));
        for (int k = 0; k < 14; k++) {
            double x = (k * 83 + time * (14 + k % 3 * 6)) % 1000 - 20;
            double y = 9 + k % 2 * 15 + Math.round(Math.sin(x * 0.05 + time * 2) * 2) * 3;
            g.fillRect(x - x % CELL, y, 21 - k % 3 * 3, CELL);
        }
    }

    /** Fish that cross the whole screen, behind the sign. */
    private static void passers(GraphicsContext g, int map, double time) {
        FishSpecies school = map == 2 ? FishSpecies.SQUID : FishSpecies.SARDINE;
        double x = time * 45 % 1400 - 200;
        for (int k = 0; k < 3; k++) {
            draw(g, school, x - k * 44, 44 + k % 2 * 24 + Math.sin(time * 3 + k) * 4, 36, true, time + k);
        }
        draw(g, map == 0 ? FishSpecies.SALMON : FishSpecies.MACKEREL, 1060 - (time * 32 + 500) % 1300,
                452 + Math.sin(time * 1.5) * 6, 58, false, time);
    }

    /** The little fish of the place, going to and fro beside the sign. */
    private static void swimmers(GraphicsContext g, int map, double time) {
        if (map == 0) {
            roam(g, FishSpecies.CLOWNFISH, 70, 190, 60, 52, 0.7, time);
            roam(g, FishSpecies.CLOWNFISH, 74, 250, 46, 58, 0.9, time + 2);
            roam(g, FishSpecies.SALMON, 830, 138, 66, 42, 0.5, time + 1);
            roam(g, FishSpecies.SARDINE, 850, 220, 50, 50, 0.8, time + 4);
        } else if (map == 1) {
            for (int k = 0; k < 3; k++) {
                roam(g, FishSpecies.SARDINE, 840 + k % 2 * 24, 128 + k * 32, 54 - k * 6, 44, 0.8,
                        time + k * 0.6);
            }
            roam(g, FishSpecies.SEA_BASS, 70, 168, 62, 50, 0.45, time + 3);
        }
    }

    private static void roam(GraphicsContext g, FishSpecies fish, double middle, double y,
            double wide, double reach, double speed, double time) {
        double x = middle + Math.sin(time * speed) * reach;
        draw(g, fish, x, y + Math.sin(time * 2) * 5, wide, Math.cos(time * speed) > 0, time);
    }

    private static void draw(GraphicsContext g, FishSpecies fish, double x, double y, double wide,
            boolean right, double time) {
        Image image = Sprites.swimming(fish, 0, (int) (time * 8) % 8);
        double high = wide * image.getHeight() / image.getWidth();
        // the picture looks left
        g.drawImage(image, right ? x + wide : x, y, right ? -wide : wide, high);
    }

    /** Draws a sheet strip by strip, each pushed aside by the current, the foot standing still. */
    private static void sway(GraphicsContext g, Image sheet, double reach, double time) {
        for (int row = 0; row < sheet.getHeight(); row += 2) {
            double height = Math.clamp((172 - row) / 50.0, 0, 1);
            double aside = Math.round(Math.sin(time * 1.6 + row * 0.07) * reach * height) * CELL;
            g.drawImage(sheet, 0, row, sheet.getWidth(), 2, aside, row * CELL,
                    sheet.getWidth() * CELL, 2 * CELL);
        }
    }

    private static void jellies(GraphicsContext g, double time) {
        if (jellies == null) {
            int water = argb("#161c50");
            CellGrid left = new CellGrid(320, 180);
            set(left, DeepMap.moonJelly(), 30, 122, 0.52, water, 0, false);
            CellGrid right = new CellGrid(320, 180);
            set(right, DeepMap.moonJelly(), 294, 100, 0.4, water, 0.1, true);
            jellies = new Image[] {left.image(), right.image()};
        }
        for (int i = 0; i < 2; i++) {
            CellGrid.stamp(g, jellies[i], Math.round(Math.sin(time * 0.5 + i * 2) * 3) * CELL,
                    Math.round(Math.sin(time * 1.1 + i * 3) * 7) * CELL, CELL);
        }
    }

    /** Points of light that twinkle and drift in the deep. */
    private static void sparks(GraphicsContext g, double time) {
        String[] hues = {"#7cf0e0", "#d49cff", "#ff9cdc"};
        Random random = new Random(4);
        for (int i = 0; i < 90; i++) {
            double x = random.nextInt(320) * CELL + Math.sin(time * 0.7 + i) * 6;
            double y = (14 + random.nextInt(150)) * CELL + Math.cos(time * 0.5 + i) * 6;
            g.setFill(Color.web(hues[i % 3], 0.5 + 0.45 * Math.sin(time * 2.2 + i * 1.9)));
            g.fillRect(x, y, CELL, CELL);
        }
    }

    /** Bubbles that climb from the bottom, wobbling, most of them beside the sign. */
    private static void bubbles(GraphicsContext g, double time) {
        if (BUBBLES[0] == null) {
            for (int size = 0; size < 2; size++) {
                CellGrid ring = new CellGrid(9, 9);
                int r = 2 + size;
                for (int a = 0; a < 24; a++) {
                    ring.put((int) Math.round(4 + Math.cos(a * Math.PI / 12) * r),
                            (int) Math.round(4 + Math.sin(a * Math.PI / 12) * r),
                            argb("#eaffff"));
                }
                BUBBLES[size] = ring.image();
            }
        }
        double[] columns = {40, 75, 120, 905, 860, 925, 150, 800};
        for (int i = 0; i < 16; i++) {
            double y = 560 - (time * (28 + i % 5 * 9) + i * 137) % 600;
            double x = columns[i % columns.length] + Math.sin(time * 2 + i) * 8;
            g.setGlobalAlpha(0.75);
            CellGrid.stamp(g, BUBBLES[i % 2], x, y, CELL);
        }
        g.setGlobalAlpha(1);
    }

    /**
     * A slider: a line of water filled as far as the value, with a fish swimming at that point.
     *
     * @param g where to draw
     * @param from left end on screen
     * @param to right end on screen
     * @param y middle of the line
     * @param value 0 to 1
     * @param fish the fish on this slider
     * @param time seconds, for its tail
     */
    public static void slider(GraphicsContext g, double from, double to, double y, double value,
            FishSpecies fish, double time) {
        double at = from + (to - from) * value;
        g.setFill(Color.web("#2a1a18"));
        g.fillRect(from - 3, y - 6, to - from + 6, 12);
        g.setFill(Color.web("#0c3450"));
        g.fillRect(from, y - 3, to - from, 6);
        g.setFill(Color.web("#7ce8e0"));
        g.fillRect(from, y - 3, at - from, 6);
        for (int k = 0; k < 4; k++) {
            g.setFill(Color.web("#eaffff", 0.85 - k * 0.18));
            g.fillRect(at - 50 - k * 22, y - 10 - k % 2 * 7, 6 - k, 6 - k);
        }
        Image image = Sprites.swimming(fish, 0, (int) (time * 8) % 8);
        double width = 92;
        double height = width * image.getHeight() / image.getWidth();
        g.save();
        // the picture looks left, and here it swims to the right
        g.translate(at, y);
        g.scale(-1, 1);
        g.drawImage(image, -width / 2, -height / 2, width, height);
        g.restore();
    }

    private static CellGrid sea(int map) {
        return switch (map) {
            case 0 -> coralIsland();
            case 1 -> shipwreckBay();
            default -> glowingDeep();
        };
    }

    /** Coral Island: bright shallow water over a reef. */
    private static CellGrid coralIsland() {
        CellGrid g = water(new String[] {"#b6f4ee", "#7ce4e2", "#4ccdda", "#31b0cc", "#2492ba"}, 0.17,
                "#ffffff");
        int water = argb("#4cc4d8");
        // a reef far off
        for (int[] at : new int[][] {{20, 0, 1}, {58, 3, 4}, {262, 2, 3}, {300, 1, 5}}) {
            set(g, DeepMap.coral(at[1], at[2], at[0], 44), at[0], 166, 1, water, 0.7, false);
        }
        floor(g, "#f4dca4", "#c8a468", 168, 162, 170, 166, 172, 165, 170);
        return g;
    }

    /** Shipwreck Bay: the sunken ship in green-blue dusk, weed, an anchor and the treasure. */
    private static CellGrid shipwreckBay() {
        CellGrid g = water(new String[] {"#80ccc4", "#439cae", "#2b7494", "#215a7c", "#183c5e", "#0e243e"},
                0.13, "#e8fff4");
        int water = argb("#2b6c8c");
        set(g, BayMap.wreck(), 30, 176, 0.62, water, 0.42, false);
        floor(g, "#b49c74", "#7c6444", 170, 164, 171, 167, 173, 165, 168);
        return g;
    }

    /** Glowing Deep: night-blue water, glowing crystals, mushrooms and moon jellies. */
    private static CellGrid glowingDeep() {
        CellGrid g = water(new String[] {"#2c3c88", "#222c70", "#1a2058", "#121640", "#0a0c2a"}, 0.07,
                "#b8c8ff");
        int water = argb("#161c50");
        set(g, ReefMap.crystal(0, "#7c64d8", 3), 40, 168, 1.3, water, 0.5, false);
        set(g, ReefMap.crystal(0, "#4c8cd8", 7), 282, 168, 1.5, water, 0.5, false);
        floor(g, "#2c2c5c", "#8c8cd8", 169, 163, 171, 167, 172, 164, 170);
        light(g, 24, 160, 40, "#c48cff", 0.5);
        light(g, 296, 160, 42, "#6ce0f0", 0.5);
        set(g, ReefMap.crystal(0, "#c48cff", 1), 20, 178, 1, water, 0, false);
        set(g, ReefMap.shroom(0, "#5ce0d0", 2), 50, 180, 0.85, water, 0, false);
        set(g, ReefMap.crystal(0, "#6ce0f0", 5), 298, 178, 1, water, 0, true);
        set(g, ReefMap.shroom(0, "#ff8cd0", 4), 268, 180, 0.8, water, 0, true);
        light(g, 30, 84, 30, "#d49cff", 0.45);
        light(g, 292, 70, 26, "#7cf0e0", 0.45);
        return g;
    }

    /** What sways with the water, on a clear sheet. */
    private static CellGrid plants(int map) {
        CellGrid g = new CellGrid(320, 180);
        if (map == 0) {
            int water = argb("#4cc4d8");
            set(g, DeepMap.coral(2, 2, 5, 52), 20, 172, 1, water, 0.08, false);
            set(g, DeepMap.coral(0, 0, 3, 48), 46, 177, 1, water, 0, false);
            set(g, DeepMap.coral(3, 4, 9, 40), 14, 180, 1, water, 0, false);
            set(g, DeepMap.coral(4, 5, 4, 56), 302, 172, 1, water, 0.08, false);
            set(g, DeepMap.coral(1, 1, 8, 40), 274, 178, 1, water, 0, false);
            set(g, DeepMap.coral(3, 3, 2, 34), 308, 180, 1, water, 0, false);
        } else if (map == 1) {
            int water = argb("#2b6c8c");
            set(g, BayMap.kelp(100, 3), 304, 178, 1, water, 0.25, false);
            set(g, BayMap.kelp(66, 8), 284, 180, 1, water, 0, true);
            set(g, BayMap.kelp(48, 11), 10, 180, 1, water, 0, false);
            set(g, BayMap.kelp(70, 5), 62, 182, 1, water, 0.2, true);
        }
        return g;
    }

    /** What stands in front of the plants and does not move. */
    private static CellGrid front(int map) {
        CellGrid g = new CellGrid(320, 180);
        if (map == 1) {
            int water = argb("#2b6c8c");
            set(g, PlaceProps.art(7), 44, 178, 0.62, water, 0.05, false);
            set(g, BayMap.brainCoral("#8c6494"), 304, 180, 1, water, 0, false);
            anchor(g);
        }
        return g;
    }

    /** The sign: ropes, the wide board with its four planks, the title's board and the back button. */
    private static CellGrid sign(String backWood) {
        CellGrid a = new CellGrid(320, 180);
        for (int x : new int[] {128, 190}) {
            for (int y = 0; y < 16; y++) {
                a.box(x, y, 2, 1, argb(y % 4 < 2 ? "#e4cc94" : "#8c744c"));
            }
        }
        DockArt.piece(a, m -> part(m, "#6c4430", Look.DECK, s -> s.round(66, 34, 188, 112, 9, 1)));
        for (int i = 0; i < 4; i++) {
            int y = 48 + i * 23;
            DockArt.piece(a, m -> part(m, "#9c6c48", Look.DECK, s -> s.round(72, y, 176, 21, 4, 1)));
            for (int x : new int[] {75, 243}) {
                a.box(x, y + 9, 2, 2, argb("#e8c878"));
            }
        }
        DockArt.piece(a, m -> part(m, "#a86c40", Look.DECK, s -> s.round(118, 14, 84, 27, 5, 1)));
        for (int x : new int[] {122, 195}) {
            for (int y : new int[] {18, 34}) {
                a.box(x, y, 3, 3, argb("#f4d080"));
            }
        }
        for (int y : new int[] {104, 127}) {
            arrow(a, 134, y, -1);
            arrow(a, 232, y, 1);
        }
        DockArt.piece(a, m -> part(m, backWood, Look.ROUND, s -> s.round(136, 155, 48, 17, 7, 1)));
        return a;
    }

    private static void part(CellGrid g, String hex, Look look, Consumer<CellGrid> shape) {
        DockArt.part(g, hex, look, shape);
    }

    private static void soft(CellGrid g, int x, int y, int col, double a) {
        if (x >= 0 && y >= 0 && x < g.wide && y < g.high) {
            g.put(x, y, mix(g.get(x, y), col, a));
        }
    }

    /** A soft round glow. */
    private static void light(CellGrid g, int x, int y, int r, String hex, double strength) {
        for (int j = -r; j <= r; j++) {
            for (int i = -r; i <= r; i++) {
                double d = Math.hypot(i, j) / r;
                if (d < 1) {
                    soft(g, x + i, y + j, argb(hex), (1 - d) * (1 - d) * strength);
                }
            }
        }
    }

    /**
     * Stands a picture with the lowest thing in it at (middle, foot), shrunk by scale and faded
     * into the water.
     */
    private static void set(CellGrid w, CellGrid art, int middle, int foot, double scale, int water,
            double fade, boolean flip) {
        int low = 0;
        for (int y = 0; y < art.high; y++) {
            for (int x = 0; x < art.wide; x++) {
                if (art.get(x, y) != 0) {
                    low = Math.max(low, y);
                }
            }
        }
        int wide = (int) (art.wide * scale);
        int high = (int) ((low + 1) * scale);
        for (int j = 0; j < high; j++) {
            for (int i = 0; i < wide; i++) {
                int fromX = (int) ((flip ? wide - 1 - i : i) / scale);
                int fromY = (int) (j / scale);
                int col = art.get(Math.min(fromX, art.wide - 1), Math.min(fromY, art.high - 1));
                int x = middle - wide / 2 + i;
                int y = foot - high + j;
                if (col != 0 && x >= 0 && y >= 0 && x < w.wide && y < w.high) {
                    w.put(x, y, mix(col, water, fade));
                }
            }
        }
    }

    /** The sea seen from below: bands of colour, shafts of light and the ripples of the surface. */
    private static CellGrid water(String[] tones, double shine, String shineHue) {
        CellGrid g = new CellGrid(320, 180);
        for (int y = 0; y < 180; y++) {
            double at = y / 180.0 * (tones.length - 1);
            int band = (int) at;
            for (int x = 0; x < 320; x++) {
                double step = at - band;
                boolean next = step > 0.75 || step > 0.5 && (x + y) % 2 == 0;
                g.put(x, y, argb(tones[Math.min(next ? band + 1 : band, tones.length - 1)]));
            }
        }
        for (int[] shaft : new int[][] {{40, 12}, {96, 6}, {206, 16}, {268, 8}}) {
            for (int y = 0; y < 150; y++) {
                for (int x = 0; x < shaft[1] + y / 14; x++) {
                    soft(g, shaft[0] + x - y / 4, y, argb(shineHue), shine * (1 - y / 150.0));
                }
            }
        }
        for (int x = 0; x < 320; x++) {
            soft(g, x, (int) (3 + Math.sin(x * 0.16) * 2), argb(shineHue), shine * 4);
            soft(g, x, (int) (8 + Math.sin(x * 0.11 + 2) * 2.5), argb(shineHue), shine * 2);
        }
        return g;
    }

    /** Sand along the bottom, its top running through the given heights. */
    private static void floor(CellGrid g, String sand, String speck, int... heights) {
        double[] points = new double[heights.length * 2 + 4];
        for (int i = 0; i < heights.length; i++) {
            points[i * 2] = -2 + i * 324.0 / (heights.length - 1);
            points[i * 2 + 1] = heights[i];
        }
        int end = heights.length * 2;
        points[end] = 322;
        points[end + 1] = 182;
        points[end + 2] = -2;
        points[end + 3] = 182;
        DockArt.piece(g, m -> part(m, sand, Look.FLAT, s -> s.poly(1, points)));
        for (int i = 0; i < 90; i++) {
            soft(g, i * 47 % 320, 170 + i * 29 % 10, argb(speck), 0.6);
        }
    }

    /** An old anchor standing in the sand. */
    private static void anchor(CellGrid g) {
        int iron = argb("#8c8ca0");
        DockArt.piece(g, m -> {
            m.line(276, 128, 276, 170, 4, iron);
            m.line(266, 138, 286, 138, 3, iron);
            for (int k = 0; k <= 20; k++) {
                double a = Math.PI * k / 20;
                m.oval(276 + Math.cos(a) * 17, 158 + Math.sin(a) * 14, 2.2, 2.2, iron);
            }
            for (int k = 0; k < 24; k++) {
                double a = Math.PI * k / 12;
                m.oval(276 + Math.cos(a) * 5, 123 + Math.sin(a) * 5, 1.2, 1.2, iron);
            }
        });
    }

    private static void arrow(CellGrid g, int x, int y, int way) {
        DockArt.piece(g, m -> part(m, "#f4d080", Look.ROUND, s -> s.oval(x, y, 8, 8, 1)));
        g.poly(argb("#4a2416"), x - way * 2, y - 4, x + way * 3, y, x - way * 2, y + 4);
    }
}
