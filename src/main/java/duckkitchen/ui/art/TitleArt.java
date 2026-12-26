package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.ui.art.DockArt.Look;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import duckkitchen.logic.creature.FishSpecies;

/**
 * The title screen's picture: the chosen place at its own hour (coral island at noon, shipwreck bay
 * in the evening, glowing deep at night) with the duck fishing off a short pier, and the wooden signs
 * the game's name and the buttons are written on.
 */
public final class TitleArt {

    /** Side of one cell on screen. */
    private static final int CELL = 3;
    /** How far below the top of the picture the signs hang, in pixels. */
    public static final double DROP = 24;
    private static final int NIGHT = 2;
    private static final int INK = DockArt.INK;

    /** The weather over the title, rolled each time the screen is entered. */
    public enum Sky {
        CLEAR, RAIN, STORM, SNOW;

        /** Chance of rain of any kind and of snow, and how much of the rain has lightning. */
        private static final double CLEAR_SHARE = 0.56;
        private static final double RAIN_SHARE = 0.32;
        private static final double THUNDER_SHARE = 0.4;

        /**
         * @param random source of the dice
         * @return clear 56%, rain 32% (two fifths of it thundery), snow 12%
         */
        public static Sky roll(Random random) {
            double die = random.nextDouble();
            if (die < CLEAR_SHARE) {
                return CLEAR;
            }
            if (die < CLEAR_SHARE + RAIN_SHARE) {
                return random.nextDouble() < THUNDER_SHARE ? STORM : RAIN;
            }
            return SNOW;
        }

        boolean wet() {
            return this == RAIN || this == STORM;
        }
    }

    /** A picture and the cells it was made from, for one instant of a moving thing. */
    record Frame(CellGrid grid, Image image) {
    }

    private static final Map<String, Frame> FRAMES = new HashMap<>();
    private static final Map<Integer, Image[]> SCENES = new HashMap<>();
    private static final Map<String, Image> PIECES = new HashMap<>();

    private TitleArt() {
    }

    /**
     * @param t seconds
     * @return how far down the signs have swung, in screen pixels
     */
    public static double nod(double t) {
        return Math.sin(t * Math.PI / 2) > 0.7 ? CELL : 0;
    }

    /**
     * Draws the whole picture except the signs.
     *
     * @param g where to draw
     * @param map 0 Coral Island, 1 Shipwreck Bay, 2 Glowing Deep
     * @param t seconds
     * @param sky the weather
     */
    public static void scene(GraphicsContext g, int map, double t, Sky sky) {
        // each place is seen at the hour with the same number: noon, evening, night
        boolean night = map == NIGHT;
        boolean snowy = sky == Sky.SNOW;
        Image[] layers = SCENES.computeIfAbsent(map + (snowy ? 10 : 0), key -> paint(map, snowy));
        g.setImageSmoothing(false);
        CellGrid.stamp(g, layers[0], 0, 0, CELL);
        double width = layers[1].getWidth() * CELL;
        double drift = Math.floor(t * 18 / CELL) * CELL % width;
        if (map == NIGHT) {
            DeepTitleArt.sky(g, t);
        }
        CellGrid.stamp(g, layers[1], drift - width, 42, CELL);
        CellGrid.stamp(g, layers[1], drift, 42, CELL);
        if (night) {
            stars(g, t);
        }
        CellGrid.stamp(g, layers[2], 0, 0, CELL);
        DockMotion.water(g, layers[3], 0, CELL, t);
        crests(g, t);
        if (map == 0) {
            CoralTitleArt.behind(g, t, snowy);
        } else if (map == 1) {
            WreckTitleArt.behind(g, t, snowy);
        } else {
            double ride = Math.round(Math.sin(t * Math.PI / 2)) * (double) CELL;
            DeepTitleArt.crystals(g, layers[4], ride, t);
            DeepTitleArt.shimmer(g, t);
            DeepTitleArt.whale(g, t);
            DeepTitleArt.under(g, t);
        }
        if (night) {
            leap(g, t);
        } else {
            DockMotion.bird(g, 40 + Math.floor(t * 30 / CELL) * CELL % 960,
                    170 + Math.round(Math.sin(t * Math.PI / 2) * 3) * 3, (int) (t * 4) % 2 == 0);
            DockMotion.bird(g, 700 + Math.floor(t * 18 / CELL) * CELL % 960,
                    205 + Math.round(Math.cos(t * Math.PI / 2) * 3) * 3, (int) (t * 4) % 2 == 1);
            TitleLeaps.draw(g, map, t);
        }
        postRings(g, t);
        CellGrid.stamp(g, PIECES.computeIfAbsent("pier", key -> pier().image()), 0, 0, CELL);
        int hour = map;
        CellGrid.stamp(g, PIECES.computeIfAbsent("lamp " + hour, key -> lamp(hour).image()), 4 * CELL,
                86 * CELL, CELL);
        CellGrid.stamp(g, PIECES.computeIfAbsent("bucket", key -> bucket().image()), 16 * CELL, 112 * CELL,
                CELL);
        if (hour > 0) {
            lampLight(g, hour, t);
        }
        fisher(g, t);
        if (night) {
            DeepTitleArt.plankton(g, t);
        }
        if (map == 0) {
            CoralTitleArt.front(g, t);
        } else if (map == 1) {
            WreckTitleArt.front(g, t);
        }
        if (snowy) {
            g.setFill(Color.web("#c8dcff", 0.14));
            g.fillRect(0, 0, 960, 540);
            TitleWeather.rings(g, t, 16, 9, 0.8, 200);
        } else if (sky.wet()) {
            g.setFill(Color.web("#1c2444", 0.38));
            g.fillRect(0, 0, 960, 540);
            TitleWeather.rings(g, t, 46, 22, 1.5, 100);
        }
    }

    /**
     * Draws what falls from the sky, and the snow lying on the signs: call it after the signs and
     * their words.
     *
     * @param g where to draw
     * @param t seconds
     * @param sky the weather
     */
    public static void overlay(GraphicsContext g, double t, Sky sky) {
        if (sky == Sky.SNOW) {
            double nod = nod(t);
            // drifts on the pier, on PLAY and along the top of the name board
            for (int[] drift : new int[][] {{6, 45}, {105, 30}, {222, 39}}) {
                TitleWeather.clump(g, drift[0], 387, drift[1]);
            }
            TitleWeather.heap(g, 393, 234 + nod, 45, 12);
            TitleWeather.heap(g, 495, 234 + nod, 72, 15);
            TitleWeather.heap(g, 273, 96 + nod, 84, 15);
            TitleWeather.heap(g, 357, 96 + nod, 36, 9);
            TitleWeather.heap(g, 564, 96 + nod, 33, 9);
            TitleWeather.heap(g, 609, 96 + nod, 75, 15);
            TitleWeather.snow(g, t);
        } else if (sky.wet()) {
            TitleWeather.rain(g, t);
        }
    }

    /**
     * Draws the board with the sleepy duck over it and the four button signs hanging below.
     *
     * @param g where to draw
     * @param chosen the button to light up, 0 to 3
     * @param t seconds
     */
    public static void signs(GraphicsContext g, int chosen, double t) {
        boolean blink = t % 3 > 2.75 && t % 3 < 2.92;
        Image signs = PIECES.computeIfAbsent("signs " + chosen + blink, key -> boards(chosen, blink).image());
        g.setImageSmoothing(false);
        CellGrid.stamp(g, signs, 0, DROP + nod(t), CELL);
    }

    static double wave(double t, double turns, double phase) {
        return Math.sin(t * turns * Math.PI / 2 + phase);
    }

    /** A filled ellipse of one colour, for small details painted over an outlined shape. */
    static void dab(CellGrid g, String color, double cx, double cy, double rx, double ry) {
        for (int y = (int) (cy - ry); y <= cy + ry; y++) {
            for (int x = (int) (cx - rx); x <= cx + rx; x++) {
                double dx = (x - cx) / rx;
                double dy = (y - cy) / ry;
                if (dx * dx + dy * dy <= 1) {
                    g.put(x, y, argb(color));
                }
            }
        }
    }

    /**
     * A moving thing as it looks at this instant. All of them repeat every eight seconds, so ten
     * pictures a second are made once and kept.
     */
    static Frame frame(String name, boolean snowy, double t, DoubleFunction<CellGrid> art) {
        int step = (int) (t * 10) % 80;
        return FRAMES.computeIfAbsent(name + " " + snowy + " " + step, key -> {
            CellGrid grid = art.apply(step / 10.0);
            if (snowy) {
                cap(grid);
            }
            return new Frame(grid, grid.image());
        });
    }

    /** A cap of snow on whatever faces the sky. */
    private static void cap(CellGrid art) {
        for (int x = 0; x < art.wide; x++) {
            for (int y = 0; y < art.high - 2; y++) {
                if (art.get(x, y) != 0) {
                    art.put(x, y + 1, argb("#f8fcff"));
                    if (art.get(x, y + 2) != 0 && x % 3 != 0) {
                        art.put(x, y + 2, argb("#c8dcf4"));
                    }
                    break;
                }
            }
        }
    }

    /**
     * Sets something into the sea: what is below {@code cut} rows of its foot shows faintly through the
     * water, a shadow lies along the contact and broken foam washes against its ends.
     */
    static void seat(GraphicsContext g, Frame frame, double left, double water, int under, double t,
            boolean shallows) {
        CellGrid art = frame.grid();
        Image image = frame.image();
        double scale = image.getHeight() / art.high;
        int cut = art.high - under;
        double top = water - cut;
        int from = art.wide;
        int to = 0;
        for (int x = 0; x < art.wide; x++) {
            if (art.get(x, cut - 1) != 0) {
                from = Math.min(from, x);
                to = Math.max(to, x);
            }
        }
        double mid = (left + (from + to) / 2.0) * 3;
        double half = (to - from) / 2.0 * 3;
        if (shallows) {
            for (int i = 3; i >= 1; i--) {
                g.setFill(Color.web("#a8f4e0", 0.17));
                g.fillOval(mid - half - i * 20, water * 3 - i * 6, (half + i * 20) * 2, i * 14);
            }
        }
        // the reflection, breaking up the further it gets from the object
        g.save();
        for (int row = 0; row < cut * 0.5; row++) {
            double shift = Math.round(Math.sin(t * Math.PI + row * 0.8) * (0.4 + row * 0.08)) * 3;
            g.setGlobalAlpha(0.34 * (1 - row / (cut * 0.5)));
            g.drawImage(image, 0, (cut - 1 - row) * scale, image.getWidth(), scale, left * 3 + shift,
                    (water + row) * 3, art.wide * 3, 3);
        }
        g.restore();
        g.drawImage(image, 0, 0, image.getWidth(), cut * scale, left * 3, top * 3, art.wide * 3, cut * 3);
        g.save();
        for (int row = 0; row < under; row++) {
            g.setGlobalAlpha(0.3 * (1 - row / (double) under));
            double shift = Math.round(Math.sin(t * Math.PI + row) * 0.8) * 3;
            g.drawImage(image, 0, (cut + row) * scale, image.getWidth(), scale, left * 3 + shift, (water + row) * 3,
                    art.wide * 3, 3);
        }
        g.restore();
        // dark right where it meets the water
        g.setFill(Color.web("#102840", 0.35));
        g.fillRect((left + from) * 3, water * 3, (to - from + 1) * 3, 3);
        // foam: short patches that swell and fade, thickest at the two ends
        for (int i = 0; i < 22; i++) {
            double life = (t * 0.5 + Solid.noise(i, 51)) % 1;
            double side = Solid.noise(i, 52);
            side = side < 0.35 ? side * 0.4 : side > 0.65 ? 1 - (1 - side) * 0.4 : side;
            double out = (side - 0.5) * 2;
            double x = mid + out * half + out * life * 16;
            double y = water * 3 + Math.floor(Solid.noise(i, 53) * 3) * 3 + life * 3;
            g.setFill(Color.web("#f4fcff", Math.sin(life * Math.PI) * 0.8));
            g.fillRect(Math.floor(x / 3) * 3, Math.floor(y / 3) * 3, 3 + Math.floor(Solid.noise(i, 54) * 3) * 3, 3);
        }
    }

    private static Image[] paint(int map, boolean snowy) {
        CellGrid[] dock = DockArt.scene(map, map, false, snowy, 0, false);
        return new Image[] {dock[0].image(), dock[1].image(), dock[2].image(), dock[3].image(),
                DockArt.farPlace(map, map).image()};
    }

    /** The duck on the pier with its rod; it breathes, and the float bobs in its rings. */
    private static void fisher(GraphicsContext g, double t) {
        int breathe = Math.sin(t * Math.PI) > 0.3 ? -1 : 0;
        int bob = (int) Math.round(Math.sin(t * Math.PI * 1.5) * 1.4);
        g.drawImage(Sprites.duckSide(), 84, 254 + breathe * CELL, 150, 150);
        g.setFill(Color.web("#e8fffa"));
        for (int ripple = 0; ripple < 2; ripple++) {
            double age = (t * 0.75 + ripple * 0.5) % 1;
            for (int k = 0; k < 48 && age < 0.85; k++) {
                g.fillRect((int) (121 + Math.cos(k * Math.PI / 24) * (5 + age * 13)) * CELL,
                        (int) (149 + Math.sin(k * Math.PI / 24) * (1.5 + age * 3.4)) * CELL, CELL, CELL);
            }
        }
        Image rod = PIECES.computeIfAbsent("rod " + breathe + bob, key -> rod(breathe, bob).image());
        CellGrid.stamp(g, rod, 0, 0, CELL);
    }

    private static void stars(GraphicsContext g, double t) {
        Random random = new Random(3);
        for (int i = 0; i < 26; i++) {
            double on = Math.sin(t * Math.PI + i * 1.7);
            double x = random.nextInt(318) * 3;
            double y = random.nextInt(75) * 3;
            if (on > 0.4) {
                g.setFill(Color.web("#fff8e0", on));
                g.fillRect(x, y, 3, 3);
                g.fillRect(x - 3, y, 9, 3);
                g.fillRect(x, y - 3, 3, 9);
            }
        }
    }

    /** Glints on the water that come and go. */
    private static void crests(GraphicsContext g, double t) {
        Random random = new Random(9);
        for (int i = 0; i < 28; i++) {
            double deep = random.nextDouble();
            double on = Math.sin(t * Math.PI / 2 + i);
            int length = 12 + (int) (deep * 8) * 3;
            double x = Math.floor((random.nextInt(960) + Math.sin(t * Math.PI / 4 + i) * 24) / 3) * 3;
            double y = Math.floor((318 + deep * 210) / 3) * 3;
            if (on > 0) {
                g.setFill(Color.web("#eafffb", on * 0.7));
                g.fillRect(x, y, length, 3);
                g.fillRect(x + 6, y - 3, Math.max(3, length - 15), 3);
            }
        }
    }

    /** A fish that leaps out of the water every four seconds. */
    private static void leap(GraphicsContext g, double t) {
        double age = (t % 4) / 1.1;
        if (age < 1) {
            Image fish = Sprites.swimming(FishSpecies.SALMON, 0, (int) (t * 8) % 8);
            double width = 66;
            double height = width * fish.getHeight() / fish.getWidth();
            g.save();
            g.translate(690 + age * 110, 440 - Math.sin(age * Math.PI) * 85);
            g.scale(-1, 1);
            g.rotate(35 - age * 70);
            g.drawImage(fish, -width / 2, -height / 2, width, height);
            g.restore();
        }
        splash(g, 690, age);
        splash(g, 800, age - 1);
    }

    private static void splash(GraphicsContext g, double x, double age) {
        if (age < 0 || age >= 0.5) {
            return;
        }
        double reach = 6 + age * 60;
        g.setFill(Color.web("#eafffb", 0.9 - age * 1.6));
        for (int k = 0; k < 6; k++) {
            double side = (k - 2.5) / 2.5;
            g.fillRect(Math.floor((x + side * reach) / 3) * 3,
                    Math.floor((440 - (1 - Math.abs(side)) * reach * 0.6) / 3) * 3, 6, 3);
        }
        g.fillRect(x - reach, 441, reach * 2, 3);
    }

    /** Rings round the posts of the short pier. */
    private static void postRings(GraphicsContext g, double t) {
        for (int i = 0; i < 3; i++) {
            double age = (t * 0.5 + i * 0.33) % 1;
            double middle = (14 + i * 32 + 3.5) * CELL;
            g.setFill(Color.web("#eafffb", 0.8 * (1 - age)));
            for (int k = 0; k < 60; k++) {
                double angle = k * Math.PI / 30;
                g.fillRect(Math.floor((middle + Math.cos(angle) * (15 + age * 24)) / 3) * 3,
                        Math.floor((522 + Math.sin(angle) * (3 + age * 7)) / 3) * 3, 3, 3);
            }
        }
    }

    private static void part(CellGrid g, String hex, Look look, Consumer<CellGrid> shape) {
        DockArt.part(g, hex, look, shape);
    }

    private static CellGrid blank() {
        return new CellGrid(320, 180);
    }

    /** The pier with its posts and rope. */
    private static CellGrid pier() {
        CellGrid a = blank();
        for (int x : new int[] {14, 46, 78}) {
            DockArt.piece(a, m -> part(m, "#9c6844", Look.ROUND, s -> s.box(x, 136, 7, 46, 1)));
            a.box(x, 164, 7, 10, argb("#4c7c5c"));
            a.box(x, 164, 2, 10, argb("#6ca07c"));
        }
        for (int x = 0; x < 84; x++) {
            int sag = (int) (Math.sin((x % 32) / 32.0 * Math.PI) * 5);
            a.box(18 + x, 148 + sag, 1, 2, argb("#e4cc94"));
        }
        for (int i = 0; i < 9; i++) {
            int x = -4 + i * 11;
            DockArt.piece(a, m -> part(m, x % 2 == 0 ? "#b4784c" : "#a86c40", Look.ROUND, s -> s.box(x, 130, 10, 6, 1)));
        }
        DockArt.piece(a, m -> part(m, "#c8905c", Look.DECK, s -> s.box(-2, 136, 100, 5, 1)));
        return a;
    }

    // the lamp and the bucket of fish on the pier, the same at every place

    private static void box(CellGrid g, String hex, Look look, int x, int y, int w, int h, int r) {
        DockArt.piece(g, m -> DockArt.part(m, hex, look, s -> s.round(x, y, w, h, r, 1)));
    }

    private static void oval(CellGrid g, String hex, Look look, double x, double y, double rx,
            double ry) {
        DockArt.piece(g, m -> DockArt.part(m, hex, look, s -> s.oval(x, y, rx, ry, 1)));
    }

    private static void poly(CellGrid g, String hex, Look look, double... p) {
        DockArt.piece(g, m -> DockArt.part(m, hex, look, (Consumer<CellGrid>) s -> s.poly(1, p)));
    }

    /** An iron arm holding a ship's lantern: dark by day, lit at dusk, bright at night. */
    private static CellGrid lamp(int hour) {
        CellGrid g = new CellGrid(18, 46);
        box(g, "#7c5034", Look.WALL, 2, 3, 3, 43, 1);
        box(g, "#5c3424", Look.DECK, 2, 3, 11, 2, 0);
        poly(g, "#5c3424", Look.DECK, 3, 11, 8, 5, 3, 5);
        g.line(11, 5, 11, 8, 1, Solid.c("#2a1c24"));
        poly(g, "#4c5468", Look.DECK, 7, 12, 11, 8, 16, 12);
        box(g, hour == 0 ? "#9cc0c8" : hour == 1 ? "#ffd070" : "#fff0a0", Look.FLAT, 8, 12, 8, 10, 3);
        g.line(11, 12, 11, 21, 1, Solid.c("#5c4030"));
        box(g, "#4c5468", Look.DECK, 7, 21, 10, 3, 1);
        if (hour > 0) {
            g.box(9, 14, 2, 4, Solid.c("#ffffff"));
        }
        return g;
    }

    /** The light round the lantern, its pool on the planks and its broken image in the water. */
    private static void lampLight(GraphicsContext g, int hour, double t) {
        double strong = (hour == 2 ? 1 : 0.6) * (0.94 + 0.06 * Math.sin(t * Math.PI * 3));
        double reach = hour == 2 ? 92 : 56;
        g.setFill(new RadialGradient(0, 0, 48, 309, reach, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ffd878", 0.55 * strong)), new Stop(1, Color.web("#ffd878", 0))));
        g.fillOval(48 - reach, 309 - reach, reach * 2, reach * 2);
        g.setFill(Color.web("#ffe090", 0.4 * strong));
        g.fillOval(12, 388, 72, 12);
        for (int k = 0; k < 6; k++) {
            g.fillRect(30 + k % 2 * 9 + Math.round(Math.sin(t * Math.PI + k)) * 3, 426 + k * 12, 30 - k * 3, 3);
        }
    }

    /** A tub with two fish looking out of it. */
    private static CellGrid bucket() {
        CellGrid g = new CellGrid(20, 20);
        g.line(3, 9, 6, 1, 1, Solid.c("#e8d8b0"));
        g.line(6, 1, 14, 1, 1, Solid.c("#e8d8b0"));
        g.line(14, 1, 17, 9, 1, Solid.c("#e8d8b0"));
        poly(g, "#f09048", Look.ROUND, 4, 10, 4, 6, 7, 3, 10, 6, 10, 10);
        poly(g, "#88b8e0", Look.ROUND, 10, 10, 11, 6, 14, 4, 16, 7, 16, 10);
        for (int[] eye : new int[][] {{6, 5}, {13, 6}}) {
            g.box(eye[0], eye[1], 2, 2, Solid.c("#181020"));
            g.put(eye[0], eye[1], Solid.c("#ffffff"));
        }
        poly(g, "#a8744c", Look.WALL, 2, 9, 18, 9, 16, 20, 4, 20);
        box(g, "#5c687c", Look.ROUND, 2, 11, 16, 2, 1);
        box(g, "#5c687c", Look.ROUND, 3, 16, 14, 2, 1);
        return g;
    }

    /**
     * A fish holding its place, facing the middle of the screen: it drifts a little way on and back,
     * rises and dips, beats its tail and leaves bubbles behind. It never turns round.
     */
    static void fish(GraphicsContext g, FishSpecies species, double cx, double cy, double wide, double reach,
            double speed, double t) {
        double turn = t * speed + cx;
        double side = cx < 480 ? 1 : -1;
        double x = cx + Math.sin(turn) * Math.min(reach, 20);
        double y = cy + Math.sin(turn * 1.7) * 7;
        double lean = Math.cos(turn * 1.7) * 7;
        Image art = Sprites.swimming(species, 0, Math.floorMod((int) (t * 7 + Math.sin(turn) * 3), 8));
        double high = wide * art.getHeight() / art.getWidth();
        for (int i = 0; i < 3; i++) {
            double age = (t * 0.9 + i / 3.0) % 1;
            g.setFill(Color.web("#e8fcff", 0.55 * (1 - age)));
            g.fillRect(Math.floor((x - side * (wide * 0.6 + age * 24)) / 3) * 3,
                    Math.floor((y - age * 9 + i * 3 - 3) / 3) * 3, 3, 3);
        }
        g.save();
        g.setImageSmoothing(false);
        g.setGlobalAlpha(0.94);
        g.translate(x, y);
        // the art faces left
        g.scale(-side, 1);
        g.rotate(-lean);
        g.drawImage(art, -wide / 2, -high / 2, wide, high);
        g.restore();
    }

    /** The rod, line and float, and the wing that holds the rod. */
    private static CellGrid rod(int lift, int bob) {
        CellGrid a = blank();
        DockArt.piece(a, m -> m.line(54, 122 + lift, 100, 86 + lift, 2, argb("#c98f5a")));
        a.line(101, 86 + lift, 121, 143 + bob, 1, argb("#fff3e0"));
        DockArt.piece(a, m -> {
            m.oval(121, 145 + bob, 3, 3, argb("#e8453a"));
            m.box(118, 142 + bob, 7, 2, argb("#fbf4e4"));
        });
        DockArt.piece(a, m -> m.oval(57, 120 + lift, 3, 2.6, argb("#fbf6ea")));
        return a;
    }

    private static void peekingDuck(CellGrid a, boolean blink) {
        DockArt.piece(a, m -> {
            part(m, "#fbf6ea", Look.ROUND, s -> {
                s.poly(1, 157, 8, 153, 1, 160, 5, 165, -1, 166, 8);
                s.oval(160, 22, 22, 18, 1);
            });
            for (int x : new int[] {151, 169}) {
                if (blink) {
                    m.box(x - 2, 16, 5, 1, INK);
                } else {
                    m.oval(x, 15, 2.6, 3.2, INK);
                    m.put(x - 1, 13, argb("#ffffff"));
                }
                m.oval(x + (x < 160 ? -5 : 5), 21, 3.4, 2, argb("#ffb0bc"));
            }
            part(m, "#f4a038", Look.ROUND, s -> s.oval(160, 21, 8, 3.6, 1));
        });
    }

    private static CellGrid boards(int chosen, boolean blink) {
        CellGrid a = blank();
        peekingDuck(a, blink);
        DockArt.piece(a, m -> part(m, "#a86c40", Look.DECK, s -> s.round(88, 24, 144, 30, 7, 1)));
        for (int x : new int[] {93, 224}) {
            for (int y : new int[] {29, 46}) {
                a.box(x, y, 3, 3, argb("#f4d080"));
            }
        }
        // the duck's wings hold on to the board
        for (int x : new int[] {140, 180}) {
            DockArt.piece(a, m -> part(m, "#fbf6ea", Look.ROUND, s -> s.oval(x, 26, 7, 4, 1)));
        }
        for (int x : new int[] {140, 178}) {
            for (int y = 87; y < 132; y++) {
                a.box(x, y, 2, 1, argb(y % 4 < 2 ? "#e4cc94" : "#8c744c"));
            }
        }
        for (int i = 0; i < 4; i++) {
            int y = 70 + i * 20;
            String wood = i == chosen ? "#e89c40" : "#b8844c";
            DockArt.piece(a, m -> part(m, wood, Look.DECK, s -> s.round(130, y, 60, 17, 5, 1)));
            for (int x : new int[] {134, 183}) {
                a.box(x, y + 7, 3, 3, argb("#f4d080"));
            }
        }
        return a;
    }
}
