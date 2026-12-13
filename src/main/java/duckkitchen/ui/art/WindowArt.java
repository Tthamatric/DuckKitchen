package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.DockArt.part;
import static duckkitchen.ui.art.DockArt.piece;

import duckkitchen.logic.game.GameClock;
import duckkitchen.ui.art.DockArt.Look;
import duckkitchen.ui.menu.Place;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * The kitchen window: curtains tied back over a view of the sea that changes with the fishing
 * place and the time of day: an island off the coral, a wreck in the bay, glowing cliffs by the deep.
 * The clouds drift, something floats and the water glints.
 */
final class WindowArt {

    private static final int CELL = 3;
    /** The glass, in cells. */
    private static final int LEFT = 7;
    private static final int TOP = 5;
    private static final int WIDE = 64;
    private static final int HIGH = 24;
    /** Where the sea meets the sky. */
    private static final int LINE = TOP + 12;

    /** Colours by place, then by time of day: three bands of sky, two of sea, and the glints. */
    private static final String[][][] SKY = {
        {{"#7cbcf0", "#b4dcf4", "#fce0c8"}, {"#3c98e8", "#80c8f4", "#d0f0f8"},
            {"#4c3c78", "#d0687c", "#fcbc70"}, {"#0c1030", "#1c2458", "#384880"}},
        {{"#98b8d0", "#c0d4dc", "#f0dcc8"}, {"#6c9cc0", "#98bcd0", "#d0e0e0"},
            {"#3c3c60", "#a45c68", "#e8a060"}, {"#0c1420", "#1c2c40", "#344c60"}},
        {{"#6c68c8", "#a494dc", "#e8b8d8"}, {"#5460c0", "#7c90dc", "#b4c4f0"},
            {"#2c1c58", "#74408c", "#d874a0"}, {"#080420", "#1c1048", "#382874"}}};
    private static final String[][][] SEA = {
        {{"#80c8c8", "#3c98b0"}, {"#48c0cc", "#1c78b0"}, {"#c07080", "#584474"},
            {"#284478", "#101c48"}},
        {{"#78b0a8", "#3c7880"}, {"#4c9c9c", "#24646c"}, {"#8c6870", "#3c3c50"},
            {"#1c3c4c", "#0c1c28"}},
        {{"#6470c0", "#34388c"}, {"#4c60b8", "#24307c"}, {"#704c94", "#30205c"},
            {"#281c68", "#100830"}}};
    private static final String[][] GLINT = {
        {"#e8fcf0", "#c0f4f4", "#ffcc94", "#8ca0d0"}, {"#d8f0e0", "#c0e8e0", "#e8b890", "#6c94a0"},
        {"#a0f8f0", "#a0f8f0", "#a0f8f0", "#6cf8e8"}};

    /** What does not move for one place and time, and what does. */
    private record Layers(Image sky, Image cloud, Image land, Image floating) {
    }

    private static final Map<Integer, Layers> CACHE = new HashMap<>();
    private static Image frame;

    private WindowArt() {
    }

    /**
     * @param g where to draw
     * @param phase time of day outside
     * @param time seconds, which moves the clouds and the water
     */
    static void draw(GraphicsContext g, GameClock.Phase phase, double time) {
        int t = switch (phase) {
            case MORNING -> 0;
            case NOON -> 1;
            case EVENING -> 2;
            case NIGHT -> 3;
        };
        int place = switch (Place.selected()) {
            case CORAL_ISLAND -> 0;
            case SHIPWRECK_BAY -> 1;
            case GLOWING_DEEP -> 2;
        };
        Layers layers = CACHE.computeIfAbsent(place * 4 + t, key -> paint(place, t));
        if (frame == null) {
            frame = frame();
        }
        g.setImageSmoothing(false);
        CellGrid.stamp(g, layers.sky(), 0, 0, CELL);
        g.save();
        g.beginPath();
        g.rect(LEFT * CELL, TOP * CELL, WIDE * CELL, HIGH * CELL);
        g.clip();
        for (int i = 0; i < 2; i++) {
            double x = (time * 2 + i * 41) % (WIDE + 24) - 18;
            CellGrid.stamp(g, layers.cloud(), (LEFT + (int) x) * CELL, (TOP - 2 + i * 3) * CELL, CELL);
        }
        // the clouds pass behind whatever stands on the water
        CellGrid.stamp(g, layers.land(), 0, 0, CELL);
        g.setFill(javafx.scene.paint.Color.web(GLINT[place][t]));
        for (int i = 0; i < 14; i++) {
            int x = LEFT + (int) ((i * i * 13 + i * 29 + time * (i % 2 == 0 ? 3 : 5)) % (WIDE - 5));
            int y = LINE + 2 + (i * 7 + i * i) % (TOP + HIGH - LINE - 3);
            g.fillRect(x * CELL, y * CELL, 4 * CELL, CELL);
        }
        int bob = (int) Math.round(Math.sin(time * 2) * 0.7);
        CellGrid.stamp(g, layers.floating(), (LEFT + 6) * CELL, (LINE - 10 + bob) * CELL, CELL);
        g.restore();
        CellGrid.stamp(g, frame, 0, 0, CELL);
    }

    private static void shape(CellGrid g, String hex, Look look, Consumer<CellGrid> paint) {
        piece(g, m -> part(m, hex, look, paint));
    }

    private static Layers paint(int place, int t) {
        CellGrid view = new CellGrid(80, 40);
        // the sky in bands, dithered where one meets the next
        for (int y = TOP; y < TOP + HIGH; y++) {
            for (int x = LEFT; x < LEFT + WIDE; x++) {
                String colour;
                if (y < LINE) {
                    int band = y < TOP + 4 ? 0 : y < TOP + 8 ? 1 : 2;
                    boolean next = (y == TOP + 3 || y == TOP + 7) && (x + y) % 2 == 0;
                    colour = SKY[place][t][next ? band + 1 : band];
                } else {
                    boolean deep = y > LINE + 6 || y > LINE + 4 && (x + y) % 2 == 0;
                    colour = SEA[place][t][deep ? 1 : 0];
                }
                view.put(x, y, argb(colour));
            }
        }
        if (t == 3) {
            for (int i = 0; i < 22; i++) {
                view.put(LEFT + i * 37 % WIDE, TOP + i * 5 % 10, argb("#fff4c0"));
            }
            shape(view, "#fff0b8", Look.ROUND, s -> s.oval(LEFT + 34, TOP + 5, 4, 4, 1));
            view.oval(LEFT + 36, TOP + 4, 3, 3, argb(SKY[place][3][0]));
        } else {
            int x = LEFT + (t == 0 ? 12 : t == 1 ? 34 : 24);
            int y = t == 1 ? TOP + 5 : LINE - 2;
            shape(view, t == 2 ? "#ffc860" : "#ffe880", Look.ROUND, s -> s.oval(x, y, 4, 4, 1));
        }
        CellGrid land = new CellGrid(80, 40);
        CellGrid floating = new CellGrid(18, 17);
        switch (place) {
            case 0 -> island(land, floating, t);
            case 1 -> wreck(land, floating, t);
            default -> cliffs(land, floating, t);
        }

        CellGrid cloud = new CellGrid(20, 10);
        shape(cloud, new String[] {"#fff4ec", "#ffffff", "#f8b4a8", "#5c6898"}[t], Look.ROUND, s -> {
            s.oval(6, 6, 3, 2, 1);
            s.oval(10, 5, 3.5, 2.5, 1);
            s.round(4, 6, 11, 2, 1, 1);
        });

        return new Layers(view.image(), cloud.image(), land.image(), floating.image());
    }

    /** Far hills, an island with a palm and a lighthouse; a little sailing boat. */
    private static void island(CellGrid view, CellGrid boat, int t) {
        shape(view, new String[] {"#98b8c0", "#78b0b4", "#8c5880", "#202c58"}[t], Look.FLAT,
                s -> s.poly(1, LEFT, LINE, LEFT + 9, LINE - 6, LEFT + 16, LINE - 3, LEFT + 25, LINE - 8,
                        LEFT + 36, LINE));
        // an island with a palm and a lighthouse
        int ix = LEFT + 48;
        shape(view, t == 3 ? "#4c4870" : "#ecd49c", Look.ROUND, s -> s.oval(ix, LINE + 3, 15, 4, 1));
        shape(view, new String[] {"#5ca878", "#48a060", "#6c4c6c", "#182848"}[t], Look.ROUND,
                s -> s.oval(ix + 1, LINE + 1, 10, 3, 1));
        shape(view, t == 3 ? "#9098c0" : "#fbf4e4", Look.ROUND, s -> s.round(ix + 2, LINE - 10, 5, 12, 1, 1));
        view.box(ix + 2, LINE - 6, 5, 2, argb("#d85048"));
        shape(view, t >= 2 ? "#ffe070" : "#bfe4ec", Look.FLAT, s -> s.round(ix + 2, LINE - 13, 5, 3, 0, 1));
        shape(view, "#d85048", Look.CLOTH, s -> s.poly(1, ix, LINE - 13, ix + 4, LINE - 17, ix + 9, LINE - 13));
        shape(view, "#a8744c", Look.ROUND, s -> s.round(ix - 8, LINE - 6, 2, 9, 0, 1));
        String leaf = t == 3 ? "#244c58" : "#3ca05c";
        shape(view, leaf, Look.ROUND,
                s -> s.poly(1, ix - 7, LINE - 9, ix - 14, LINE - 6, ix - 11, LINE - 10));
        shape(view, leaf, Look.ROUND, s -> s.poly(1, ix - 7, LINE - 9, ix, LINE - 6, ix - 3, LINE - 10));
        shape(view, leaf, Look.ROUND,
                s -> s.poly(1, ix - 7, LINE - 8, ix - 12, LINE - 13, ix - 6, LINE - 11, ix - 2, LINE - 13));

        shape(boat, t == 3 ? "#7880a8" : "#fbf4e4", Look.CLOTH, s -> s.poly(1, 8, 11, 8, 1, 15, 11));
        shape(boat, t == 3 ? "#585c88" : "#f0a058", Look.CLOTH, s -> s.poly(1, 6, 10, 6, 3, 2, 10));
        shape(boat, t == 3 ? "#3c2c48" : "#a8603c", Look.DECK,
                s -> s.poly(1, 1, 12, 17, 12, 14, 16, 4, 16));
        if (t == 3) {
            boat.box(9, 13, 2, 1, argb("#ffe070"));
        }
    }

    /** Dark crags, the old ship stuck on them with its sail in rags; a barrel adrift. */
    private static void wreck(CellGrid view, CellGrid barrel, int t) {
        String rock = new String[] {"#6c7c84", "#546874", "#584454", "#1c2834"}[t];
        shape(view, rock, Look.FLAT, s -> s.poly(1, LEFT, LINE, LEFT + 4, LINE - 7, LEFT + 8,
                LINE - 4, LEFT + 13, LINE - 10, LEFT + 20, LINE));
        shape(view, rock, Look.ROUND, s -> s.oval(LEFT + 58, LINE + 3, 8, 5, 1));
        String hull = t == 3 ? "#34283c" : "#7c5040";
        shape(view, hull, Look.ROUND, s -> s.round(LEFT + 47, LINE - 13, 2, 14, 0, 1));
        shape(view, hull, Look.ROUND, s -> s.poly(1, LEFT + 56, LINE - 9, LEFT + 60, LINE - 11,
                LEFT + 55, LINE + 1, LEFT + 53, LINE + 1));
        shape(view, t == 3 ? "#5c6478" : "#e0d4bc", Look.CLOTH, s -> s.poly(1, LEFT + 40, LINE - 11,
                LEFT + 46, LINE - 12, LEFT + 46, LINE - 3, LEFT + 43, LINE - 5, LEFT + 42, LINE - 3,
                LEFT + 40, LINE - 6));
        view.box(LEFT + 38, LINE - 12, 19, 1, argb("#3c2428"));
        shape(view, hull, Look.DECK, s -> s.poly(1, LEFT + 36, LINE - 1, LEFT + 44, LINE + 1,
                LEFT + 62, LINE - 5, LEFT + 59, LINE + 4, LEFT + 42, LINE + 6));
        for (int i = 0; i < 3; i++) {
            view.box(LEFT + 45 + i * 5, LINE + 2 - i, 2, 2,
                    argb(t == 3 && i == 1 ? "#a0f0c0" : "#2a1a18"));
        }
        if (t < 3) {
            for (int[] gull : new int[][] {{20, 4}, {26, 2}, {58, 3}}) {
                int x = LEFT + gull[0];
                int y = TOP + gull[1];
                view.put(x, y, argb("#ffffff"));
                view.put(x + 1, y + 1, argb("#ffffff"));
                view.put(x + 2, y, argb("#ffffff"));
                view.put(x + 3, y + 1, argb("#ffffff"));
                view.put(x + 4, y, argb("#ffffff"));
            }
        }
        shape(barrel, t == 3 ? "#4c3848" : "#a8704c", Look.WALL, s -> s.round(5, 11, 8, 6, 2, 1));
        barrel.box(7, 11, 1, 6, argb("#4a2c28"));
        barrel.box(10, 11, 1, 6, argb("#4a2c28"));
    }

    /** Violet cliffs studded with glowing crystals and mushrooms; a shining jellyfish. */
    private static void cliffs(CellGrid view, CellGrid jelly, int t) {
        String rock = new String[] {"#5c4c8c", "#4c4888", "#48286c", "#201450"}[t];
        shape(view, rock, Look.ROUND, s -> s.poly(1, LEFT, LINE + 5, LEFT, LINE - 11, LEFT + 6,
                LINE - 9, LEFT + 9, LINE - 4, LEFT + 17, LINE + 4));
        shape(view, rock, Look.ROUND, s -> s.poly(1, LEFT + 38, LINE + 4, LEFT + 45, LINE - 5,
                LEFT + 49, LINE - 3, LEFT + 55, LINE - 12, LEFT + 64, LINE - 8, LEFT + 64, LINE + 6));
        int[][] crystals = {{6, -9}, {10, -3}, {46, -5}, {55, -12}, {60, -9}, {42, 2}};
        for (int i = 0; i < crystals.length; i++) {
            int x = LEFT + crystals[i][0];
            int y = LINE + crystals[i][1];
            shape(view, i % 2 == 0 ? "#6cf8e8" : "#f890e0", Look.ROUND,
                    s -> s.poly(1, x - 2, y + 1, x, y - 5, x + 2, y + 1));
        }
        for (int[] cap : new int[][] {{3, 2}, {50, 3}, {58, 1}}) {
            int x = LEFT + cap[0];
            int y = LINE + cap[1];
            view.box(x, y, 2, 3, argb("#e8e0ff"));
            shape(view, "#b878f8", Look.ROUND, s -> s.oval(x + 1, y, 3, 2, 1));
        }
        for (int i = 0; i < 12; i++) {
            view.put(LEFT + (i * 23 + 7) % WIDE, LINE - 2 - i * 7 % 9, argb("#c0fff0"));
        }
        for (int x : new int[] {7, 9, 11}) {
            jelly.box(x, 10, 1, 4 + x % 4, argb("#d8a0f8"));
        }
        shape(jelly, "#e0b0ff", Look.ROUND, s -> s.oval(9, 9, 3.5, 3, 1));
        jelly.box(8, 9, 1, 1, argb("#2c1848"));
        jelly.box(10, 9, 1, 1, argb("#2c1848"));
    }

    /** The wooden frame, curtains and sill, with nothing where the glass is. */
    private static Image frame() {
        CellGrid g = new CellGrid(80, 40);
        shape(g, "#9c6844", Look.DECK, s -> s.round(2, 1, 74, 32, 3, 1));
        for (int y = TOP; y < TOP + HIGH; y++) {
            for (int x = LEFT; x < LEFT + WIDE; x++) {
                g.put(x, y, 0);
            }
        }
        g.box(LEFT, TOP, WIDE, 1, argb("#2a1a18"));
        g.box(LEFT, TOP + HIGH - 1, WIDE, 1, argb("#2a1a18"));
        shape(g, "#9c6844", Look.WALL, s -> s.round(LEFT + WIDE / 2 - 1, TOP, 3, HIGH, 0, 1));
        shape(g, "#6c4430", Look.DECK, s -> s.round(4, 3, 70, 3, 1, 1));
        shape(g, "#e86c60", Look.CLOTH, s -> s.poly(1, 4, 5, 18, 5, 14, 13, 8, 18, 11, 30, 4, 30));
        shape(g, "#e86c60", Look.CLOTH, s -> s.poly(1, 74, 5, 60, 5, 64, 13, 70, 18, 67, 30, 74, 30));
        shape(g, "#f8c848", Look.ROUND, s -> s.round(4, 16, 6, 4, 1, 1));
        shape(g, "#f8c848", Look.ROUND, s -> s.round(68, 16, 6, 4, 1, 1));
        shape(g, "#c89058", Look.DECK, s -> s.round(0, 30, 78, 6, 1, 1));
        shape(g, "#f4ecd8", Look.ROUND, s -> s.round(10, 25, 7, 6, 2, 1));
        shape(g, "#c86c44", Look.ROUND, s -> s.round(63, 25, 8, 6, 2, 1));
        shape(g, "#58a848", Look.ROUND, s -> s.oval(67, 23, 6, 3.5, 1));
        shape(g, "#f890b8", Look.ROUND, s -> s.oval(65, 21.5, 2, 2, 1));
        shape(g, "#f8e060", Look.ROUND, s -> s.oval(70, 22, 2, 2, 1));
        return g.image();
    }
}
