package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;

import duckkitchen.logic.creature.FishCategory;
import duckkitchen.logic.creature.FishSpecies;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.stream.Stream;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * What lives under each place's title scene, drawn around the settings board with the title's own
 * pictures: far things small and lost in the water, near things whole and lit.
 */
final class SettingsSea {
    private static final String INK = "#241c34";
    private static Image[] deep;
    private static final java.util.Map<String, Image> STRAIGHT = new java.util.HashMap<>();

    private SettingsSea() {
    }

    static void draw(GraphicsContext g, int map, double t) {
        g.setImageSmoothing(false);
        if (map == 0) {
            coral(g, t);
        } else if (map == 1) {
            wreck(g, t);
        } else {
            deep(g, t);
        }
    }

    /** Puts a picture with its foot on a line, {@code cell} screen pixels to each of its cells. */
    private static void put(GraphicsContext g, String name, double t,
            java.util.function.DoubleFunction<CellGrid> art, double left, double foot, int cell, double alpha) {
        TitleArt.Frame f = TitleArt.frame("sea " + name, false, t, art);
        g.setGlobalAlpha(alpha);
        g.drawImage(f.image(), left, foot - f.grid().high * cell, f.grid().wide * cell, f.grid().high * cell);
        g.setGlobalAlpha(1);
    }

    private static void still(GraphicsContext g, String name, java.util.function.Supplier<CellGrid> art,
            double left, double foot, int cell, double alpha) {
        put(g, name, 0, at -> art.get(), left, foot, cell, alpha);
    }

    /**
     * One of the game's fish, held level: the body never bends or tips, only the tail beats.
     *
     * @param x middle of the fish
     * @param right true when it swims to the right
     */
    static void swimmer(GraphicsContext g, FishSpecies species, double x, double y, double wide, boolean right,
            double alpha, double t) {
        swimmer(g, species, species == FishSpecies.ANGLERFISH ? 1 : 0, x, y, wide, right, alpha, t);
    }

    static void swimmer(GraphicsContext g, FishSpecies species, int skin, double x, double y, double wide,
            boolean right, double alpha, double t) {
        int across = (int) Math.round(wide);
        Image art = STRAIGHT.computeIfAbsent(species.name() + skin + " " + across, key -> {
            Image full = Sprites.creature(species, skin);
            return TitleLeaps.shrunk(full, across, (int) Math.round(across * full.getHeight() / full.getWidth()));
        });
        double w = art.getWidth();
        double h = art.getHeight();
        double body = Math.round(w * 0.7);
        double tail = Math.round((w - body) * (0.86 + 0.14 * Math.sin(t * 9 + x * 0.05)));
        g.save();
        g.setImageSmoothing(false);
        g.setGlobalAlpha(alpha);
        g.translate(Math.round(x), Math.round(y));
        g.scale(right ? -1 : 1, 1); // the art faces left
        g.drawImage(art, 0, 0, body, h, -Math.round(w / 2), -Math.round(h / 2), body, h);
        g.drawImage(art, body, 0, w - body, h, -Math.round(w / 2) + body, -Math.round(h / 2), tail, h);
        g.restore();
    }

    /** A fish going to and fro across a stretch of water, turning to face the way it goes. */
    private static void patrol(GraphicsContext g, FishSpecies species, double from, double to, double y,
            double wide, double speed, double t) {
        double turn = t * speed + from + y;
        double side = Math.cos(turn) >= 0 ? 1 : -1;
        double x = (from + to) / 2 + Math.sin(turn) * (to - from) / 2;
        double dip = y + Math.sin(turn * 2.3) * 8;
        for (int k = 0; k < 3; k++) {
            double age = (t * 0.9 + k / 3.0) % 1;
            g.setFill(Color.web("#e8fcff", 0.55 * (1 - age)));
            g.fillRect(Math.floor((x - side * (wide * 0.6 + age * 24)) / 3) * 3,
                    Math.floor((dip - age * 9 + k * 3 - 3) / 3) * 3, 3, 3);
        }
        swimmer(g, species, x, dip, wide, side > 0, 1, t);
    }

    // Coral Island: the title's reef and the reef's own fish.
    private static void coral(GraphicsContext g, double t) {
        put(g, "far fan", t, at -> CoralTitleArt.branch("#8890d0", "#d0d8ff", at), 96, 508, 3, 0.4);
        put(g, "far pink", t, at -> CoralTitleArt.branch("#e05890", "#ffc0dc", at + 1), 780, 506, 3, 0.4);
        still(g, "far tubes", CoralTitleArt::tubes, 846, 500, 2, 0.45);

        put(g, "weed a", t, at -> CoralTitleArt.weed(at, 1), -6, 506, 4, 1);
        put(g, "weed b", t, at -> CoralTitleArt.weed(at, 3), 902, 502, 4, 1);
        put(g, "fan", t, at -> CoralTitleArt.branch("#8890d0", "#d0d8ff", at + 1), 20, 512, 4, 1);
        still(g, "tubes", CoralTitleArt::tubes, 860, 514, 4, 1);
        still(g, "rock a", () -> CoralTitleArt.rock(56, 18, "#545c88", "#6c74a0"), -24, 544, 3, 1);
        still(g, "rock b", () -> CoralTitleArt.rock(64, 16, "#5c6490", "#747cac"), 100, 546, 3, 1);
        still(g, "rock c", () -> CoralTitleArt.rock(40, 20, "#545c88", "#6c74a0"), 866, 546, 3, 1);
        put(g, "orange", t, at -> CoralTitleArt.branch("#f07850", "#ffd0a8", at), 108, 528, 3, 1);
        still(g, "brain", CoralTitleArt::brain, 778, 534, 3, 1);
        put(g, "anemone", t, at -> CoralTitleArt.anemone(at), 40, 538, 3, 1);
        put(g, "pink", t, at -> CoralTitleArt.branch("#e05890", "#ffc0dc", at + 2), 826, 540, 3, 1);
        CellGrid.stamp(g, TitleArt.frame("starfish", false, 0, at -> CoralTitleArt.starfish(false)).image(),
                206, 500, 36.0 / 32);

        patrol(g, FishSpecies.CLOWNFISH, 30, 180, 366, 50, 0.9, t);
        patrol(g, FishSpecies.SEAHORSE, 130, 168, 290, 62, 0.35, t);
        patrol(g, FishSpecies.TRIGGERFISH, 800, 920, 292, 74, 0.6, t);
        patrol(g, FishSpecies.PUFFERFISH, 800, 920, 372, 58, 0.45, t);
    }

    // Shipwreck Bay keeps its old picture; added are the new anchor, a letter and a crab on the sand.
    private static void wreck(GraphicsContext g, double t) {
        grab(g, t);
        put(g, "anchor", t, at -> anchor(), 764, 530, 3, 1);
        still(g, "letter", SettingsSea::bottle, 668, 528, 3, 1);
        // the crab scuttles along the sand and back, stopping now and then
        double walk = t * 0.22 + Math.sin(t * 1.3) * 0.2;
        double at = 260 + (Math.asin(Math.sin(walk)) / Math.PI + 0.5) * 500;
        double step = Math.floorMod((int) (walk * 24), 2) * 3;
        swimmer(g, FishSpecies.BLUE_CRAB, at, 516 - step, 56, false, 1, 0);
    }

    // Glowing Deep: the title's crystal isles, jellyfish and whale, mushrooms, and fish on the move.
    private static void deep(GraphicsContext g, double t) {
        double breath = 0.5 + 0.5 * Math.sin(t * Math.PI / 2);
        if (deep == null) {
            deep = new Image[] {isle().image(),
                    DeepTitleArt.jelly(48, "#b068e8", "#e8c0ff", "#7840b0", "#f0a0e8").image(),
                    DeepTitleArt.jelly(36, "#38b8d8", "#b0f4ff", "#2478a0", "#80e8f0").image()};
        }
        // the whale swims by far off, across the top
        double swim = 1060 - (t * 22 + 300) % 1400;
        g.setGlobalAlpha(0.55);
        Image whale = TitleArt.frame("sea whale", false, 0, at -> DeepTitleArt.wholeWhale()).image();
        g.drawImage(whale, Math.floor(swim / 2) * 2, 30 + Math.round(Math.sin(t * 0.8) * 5) * 2,
                whale.getWidth() * 2, whale.getHeight() * 2);
        g.setGlobalAlpha(1);

        // jellyfish higher than the crystals, so that nothing stands in front of them
        pulse(g, deep[1], 98, 236, t, 0, 3, 1);
        pulse(g, deep[2], 866, 196, t, 1, 3, 1);
        pulse(g, deep[2], 178, 322, t, 2, 1.5, 0.6);
        pulse(g, deep[1], 786, 378, t, 3, 1.2, 0.55);

        TitleWeather.halo(g, 96, 480, 130, Color.web("#b068f0"), 0.18 + 0.22 * breath);
        TitleWeather.halo(g, 862, 480, 130, Color.web("#38d0d8"), 0.18 + 0.22 * breath);
        CellGrid.stamp(g, deep[0], -10, 348, 3);
        g.save();
        g.translate(960, 0);
        g.scale(-1, 1);
        CellGrid.stamp(g, deep[0], -10, 348, 3);
        g.restore();
        // mushrooms on the open sand under the board, clear of the crystals: left x, size, cell, hue
        int[][] caps = {{202, 13, 3, 0}, {284, 7, 3, 1}, {326, 8, 2, 0}, {366, 5, 2, 1},
                {566, 5, 2, 0}, {598, 8, 2, 1}, {636, 7, 3, 0}, {672, 13, 3, 1}};
        for (int[] m : caps) {
            boolean teal = m[3] == 0;
            double middle = m[0] + (m[1] + 2) * m[2];
            TitleWeather.halo(g, middle, 532 - m[1] * m[2] * 1.4, m[1] * m[2] * 1.3,
                    Color.web(teal ? "#5ce0d0" : "#ff8cd0"), 0.15 + 0.3 * breath);
            still(g, "cap " + m[1] + " " + m[3], () -> teal ? shroom("#5ce0d0", "#c8fff0", m[1])
                    : shroom("#ff8cd0", "#ffd0ec", m[1]), m[0], 536, m[2], 1);
        }

        patrol(g, FishSpecies.NAUTILUS, 40, 160, 116, 58, 0.4, t);
        patrol(g, FishSpecies.ANGLERFISH, 810, 910, 290, 96, 0.3, t);
    }

    /**
     * A title jellyfish about a point: the bell draws in and the animal is pushed up, then it opens and
     * sinks, never bent. {@code near} is 1 close by, less where the water half hides it.
     */
    private static void pulse(GraphicsContext g, Image art, double middle, double level, double t, int i,
            double cell, double near) {
        double beat = Math.max(0, Math.sin(t * 2.2 + i * 1.7));
        double wide = art.getWidth() * cell * (1 - 0.1 * beat);
        double high = art.getHeight() * cell * (1 + 0.05 * beat);
        double x = middle + Math.sin(t * 0.4 + i * 2) * 8 - wide / 2;
        double y = level - beat * 6 - art.getHeight() * cell / 2;
        int rows = (int) art.getHeight();
        for (int row = 0; row < rows; row++) {
            double deep = (double) row / rows;
            // only the trailing threads drift, and by no more than one cell
            double shift = deep < 0.5 ? 0 : Math.round(Math.sin(t * 2 + row * 0.16 + i) * 0.7) * cell;
            g.setGlobalAlpha((0.95 - deep * 0.4) * near);
            g.drawImage(art, 0, row, art.getWidth(), 1, x + shift, y + row * high / rows, wide, high / rows + 0.4);
        }
        g.setGlobalAlpha(1);
    }

    /** The big crystal isle of the title, on a sheet of its own. */
    static CellGrid isle() {
        CellGrid g = new CellGrid(80, 62);
        DockArt.isle(g, 40, 50);
        return g;
    }

    /** A glowing mushroom: a domed cap with pale spots on a bent stem. */
    static CellGrid shroom(String cap, String spot, int r) {
        CellGrid g = new CellGrid(r * 2 + 4, r * 2 + 4);
        double middle = r + 2;
        GearArt.rod3(g, "#d8d0f0", false, middle, r * 2 + 3, 3.2, middle, r + 1, 2.4);
        GearArt.slab3(g, cap, 2, r + 1, 4, r * 0.45, middle - r * 0.45, 2, middle + r * 0.45, 2, r * 2,
                r * 0.45, r * 2 + 2, r + 1);
        DeepMap.finish(g, INK);
        TitleArt.dab(g, spot, middle - r * 0.5, r * 0.6, 2.4, 1.6);
        TitleArt.dab(g, spot, middle + r * 0.15, r * 0.32, 1.6, 1.1);
        TitleArt.dab(g, spot, middle + r * 0.6, r * 0.8, 1.4, 1.1);
        TitleArt.dab(g, spot, middle - r * 0.05, r * 0.86, 0.9, 0.7);
        return g;
    }

    /** Set with {@code -Dkraken=always} to see the grab without waiting for luck. */
    private static final boolean ALWAYS = "always".equals(System.getProperty("kraken"));
    private static final long SEED = System.nanoTime();

    /**
     * Luck for the kraken: time is cut into spells, and in some of them it strikes.
     *
     * @return seconds since this strike began (negative just before), or -100 in a quiet spell
     */
    static double strike(double t, double every, double chance) {
        double spell = ALWAYS ? 8 : every;
        long n = (long) (t / spell);
        if (!ALWAYS && new SplittableRandom(SEED + n).nextDouble() >= chance) {
            return -100;
        }
        return t % spell - 2;
    }

    /** The fish one strike takes: its kind, its colours and how long it is drawn. */
    record Prey(FishSpecies species, int skin, int wide) {
        /** How far, in pixels toward the head, the middle of the body lies from the middle of the picture. */
        double middle() {
            // a shrimp's feelers reach far ahead of it
            return wide * (species == FishSpecies.SHRIMP ? -0.12 : 0.08);
        }
    }

    /** What the arm can drag under: small, middling and slender fish, and shrimp. Big ones it leaves be. */
    private static final List<FishSpecies> CATCHABLE = Stream.of(FishSpecies.values())
            .filter(f -> f.getCategory() == FishCategory.SMALL || f.getCategory() == FishCategory.MEDIUM
                    || f.getCategory() == FishCategory.SLENDER || f == FishSpecies.SHRIMP)
            .filter(f -> f != FishSpecies.JELLYFISH && f != FishSpecies.SEAHORSE) // neither leaps
            .toList();

    /** The fish of the spell that {@code t} is in, the same from its first moment to its last. */
    static Prey prey(double t, double every) {
        SplittableRandom luck = new SplittableRandom(SEED * 31 + (long) (t / (ALWAYS ? 8 : every)));
        FishSpecies species = CATCHABLE.get(luck.nextInt(CATCHABLE.size()));
        int wide = switch (species.getCategory()) {
            case SMALL -> 46;
            case SLENDER -> 74;
            case SHRIMP_CRAB -> 62;
            default -> 60;
        };
        return new Prey(species, luck.nextInt(3), wide);
    }

    /**
     * The surprise in the bay: once in a while a fish strays too near the sand, and the kraken's arm
     * comes up, curls over it and pulls it under. Between times nothing shows.
     */
    private static void grab(GraphicsContext g, double t) {
        double u = strike(t, 8, 1);
        if (u < 0 || u > 5) {
            return;
        }
        Prey stray = prey(t, 8);
        // held at the middle of the body, a little toward the head
        double gripX = 868;
        double gripY = 296;
        double top = u < 1.3 ? 640 : 640 - ease((u - 1.3) / 0.9) * 383;
        if (u > 2.6) {
            double down = ease((u - 2.6) / 1.7);
            gripY = 296 + down * 312;
            gripX = 868 + down * 8 + Math.sin(u * 30) * 4 * (1 - down);
            top = gripY - 33;
        }
        boolean held = u > 2.2 && u < 4.3;
        int sway = WreckTitleArt.sway(t, 1);
        double lead = u < 2.2 ? 1 - ease(u / 2.2) : 0;
        if (top < 620) {
            CellGrid.stamp(g, TitleArt.frame("bay arm", false, t, at -> WreckTitleArt.tentacle(at, 1, 34)).image(),
                    Math.round((gripX - 99) / 3) * 3, Math.round(top / 3) * 3, 3);
        }
        // the fish lies over the arm, so that all of it shows, with one strap across its middle
        if (u < 4.3) {
            swimmer(g, stray.species(), stray.skin(), gripX + sway + stray.middle() + lead * 132,
                    gripY + (held ? (int) (u * 9) % 2 * 3 : 0), stray.wide(), false, 1, t);
        }
        if (held) {
            CellGrid.stamp(g, TitleArt.frame("grip right", false, 0, at -> WreckTitleArt.grip(1)).image(),
                    Math.round((gripX + sway - 21) / 3) * 3, Math.round((gripY - 30) / 3) * 3, 3);
        }
        if (u > 3.9) {
            double age = (u - 3.9) / 1.1;
            for (int k = 0; k < 14; k++) {
                g.setFill(Color.web(k % 3 == 0 ? "#e8fcff" : "#c4b084", 0.9 * (1 - age)));
                g.fillRect(Math.floor((874 + Math.cos(k * 2.4) * (14 + age * 50)) / 3) * 3,
                        Math.floor((524 - Math.abs(Math.sin(k * 1.7)) * age * 60) / 3) * 3, 6, 6);
            }
        }
    }

    static double ease(double x) {
        double c = Math.max(0, Math.min(1, x));
        return c * c * (3 - 2 * c);
    }

    static CellGrid anchor() {
        CellGrid g = new CellGrid(48, 60);
        GearArt.rod3(g, "#8890a8", true, 24, 11, 2, 24, 52, 2.4);
        GearArt.rod3(g, "#8890a8", true, 13, 18, 1.6, 35, 18, 1.6);
        for (int side : new int[] {-1, 1}) {
            GearArt.rod3(g, "#8890a8", true, GearParts.bez(2.6, 1.4, 24, 54, 24 + side * 8, 54,
                    24 + side * 16, 49, 24 + side * 18, 38));
            GearArt.slab3(g, "#8890a8", 24 + side * 23, 43, 24 + side * 18, 31, 24 + side * 12, 42);
        }
        for (int k = 0; k < 16; k++) {
            double a = Math.PI * k / 8;
            PlaceProps.egg(g, "#8890a8", 24 + Math.cos(a) * 4.6, 6.5 + Math.sin(a) * 4.6, 1.5, 1.5);
        }
        DeepMap.finish(g, INK);
        for (int[] p : new int[][] {{24, 30}, {23, 42}, {14, 51}, {34, 50}, {17, 18}}) {
            TitleArt.dab(g, "#b06838", p[0], p[1], 1.6, 1.2);
        }
        for (int k = 0; k < 30; k++) {
            g.put(19 - (int) Math.round(Math.sin(k * 0.23) * 9), 8 + k, argb(k % 3 == 0 ? "#8c6c40" : "#d8b878"));
        }
        return g;
    }

    /** The letter in its bottle, lying level on the sand. */
    static CellGrid bottle() {
        CellGrid g = new CellGrid(24, 11);
        GearArt.slab3(g, "#2c9c5c", 1, 3, 3, 1, 14, 1, 17, 4, 20, 4, 20, 7, 17, 7, 14, 10, 3, 10, 1, 8);
        GearArt.slab3(g, "#b88450", 20, 4, 23, 4, 23, 7, 20, 7);
        DeepMap.finish(g, INK);
        g.box(5, 4, 8, 4, argb("#f4e2b0"));
        g.box(8, 4, 2, 4, argb("#c83c48"));
        g.box(3, 2, 7, 1, argb("#d8fff0"));
        return g;
    }
}
