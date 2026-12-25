package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.SeaCreature;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Fish leaping out of the sea on the title screen: any time, any of the circles, any kind that can
 * leap, smaller when farther off.
 */
final class TitleLeaps {

    private static final FishSpecies[] FISH = {FishSpecies.SALMON, FishSpecies.ANCHOVY, FishSpecies.SARDINE,
        FishSpecies.MACKEREL, FishSpecies.NEEDLEFISH, FishSpecies.TUNA, FishSpecies.SHRIMP, FishSpecies.SEA_BASS,
        FishSpecies.BARRACUDA, FishSpecies.COBIA, FishSpecies.SWORDFISH, FishSpecies.TRIGGERFISH,
        FishSpecies.PUFFERFISH, FishSpecies.MANTA_RAY, FishSpecies.GROUPER, FishSpecies.SUNFISH};

    private static final int[] WEIGHT = {16, 10, 10, 10, 9, 9, 7, 7, 5, 4, 4, 3, 2, 2, 1, 1};

    /** Where fish leap, per map: middle x, middle y, half width, half height. */
    private static final double[][][] SPOTS = {
        {{165, 322, 112, 36}, {873, 334, 50, 24}, {860, 398, 78, 34}},
        {{311, 355, 67, 41}, {338, 496, 62, 39}, {820, 489, 140, 42}}};

    private static final double AIR = 1.1;

    record Leap(FishSpecies fish, int skin, double x, double y, int dir, double k, double born) {
        double travel() {
            return 90 * k * dir;
        }

        double wide() {
            return fish.getCategory().getRadius() * 2.8 * 0.75 * k;
        }
    }

    private static FishSpecies any() {
        int roll = RANDOM.nextInt(100);
        int i = 0;
        while (roll >= WEIGHT[i]) {
            roll -= WEIGHT[i++];
        }
        return FISH[i];
    }

    /** A leap starting somewhere inside a circle: smaller when farther, and wholly on screen. */
    static Leap make(int place, int spot, FishSpecies fish, double born) {
        double[] s = SPOTS[place][spot];
        while (true) {
            double u = RANDOM.nextDouble() * 2 - 1;
            double v = RANDOM.nextDouble() * 2 - 1;
            if (u * u + v * v > 1) {
                continue;
            }
            double y = Math.max(312, Math.min(516, s[1] + v * s[3]));
            double k = 0.45 + (y - 312) / 208 * 0.75;
            int dir = RANDOM.nextBoolean() ? 1 : -1;
            double half = fish.getCategory().getRadius() * 2.8 * 0.75 * k / 2 + 4;
            double middle = Math.max(45 * k + half + 4, Math.min(956 - 45 * k - half, s[0] + u * s[2]));
            // the duck stands in the left circle of the island map: do not leap behind it
            if (place == 0 && spot == 0 && middle > 95 && middle < 215) {
                continue;
            }
            int skin = SeaCreature.rollSkin(RANDOM.nextDouble());
            return new Leap(fish, skin, middle - 45 * k * dir, y, dir, k, born);
        }
    }

    private static void splash(GraphicsContext g, double x, double y, double k, double since) {
        if (since < 0 || since >= 0.7) {
            return;
        }
        double fade = 1 - since / 0.7;
        g.setFill(Color.web("#e8fcff", fade));
        for (int d = 0; d < 14; d++) {
            double a = d * Math.PI / 7;
            g.fillRect(x + Math.cos(a) * (10 + since * 36) * k, y + Math.sin(a) * (3 + since * 11) * k, 3, 3);
            g.fillRect(x + (d - 7) * (1.5 + since * 4) * k,
                    y - Math.sin(d * Math.PI / 13) * Math.sin(Math.min(1, since * 2.4) * Math.PI) * (10 + d % 3 * 9) * k,
                    3, 3);
        }
    }

    /** The art at the size it is drawn: every source pixel counts, so thin lines do not break up. */
    private static Image shrunk(Image art, int wide, int high) {
        return SMALLER.computeIfAbsent(System.identityHashCode(art) + ":" + wide + "x" + high, key -> {
            var from = art.getPixelReader();
            var out = new javafx.scene.image.WritableImage(wide, high);
            for (int y = 0; y < high; y++) {
                for (int x = 0; x < wide; x++) {
                    int left = (int) (x * art.getWidth() / wide);
                    int top = (int) (y * art.getHeight() / high);
                    int right = Math.max(left + 1, (int) ((x + 1) * art.getWidth() / wide));
                    int bottom = Math.max(top + 1, (int) ((y + 1) * art.getHeight() / high));
                    double r = 0;
                    double gr = 0;
                    double b = 0;
                    double solid = 0;
                    for (int sy = top; sy < bottom; sy++) {
                        for (int sx = left; sx < right; sx++) {
                            Color c = from.getColor(sx, sy);
                            r += c.getRed() * c.getOpacity();
                            gr += c.getGreen() * c.getOpacity();
                            b += c.getBlue() * c.getOpacity();
                            solid += c.getOpacity();
                        }
                    }
                    if (solid * 2 >= (right - left) * (bottom - top)) {
                        out.getPixelWriter().setColor(x, y, Color.color(Math.min(1, r / solid),
                                Math.min(1, gr / solid), Math.min(1, b / solid)));
                    }
                }
            }
            return out;
        });
    }

    private static final Random RANDOM = new Random();
    private static final List<Leap> LEAPS = new ArrayList<>();
    private static final java.util.Map<String, Image> SMALLER = new java.util.HashMap<>();
    private static int where = -1;
    private static double last;
    private static double next;

    private TitleLeaps() {
    }

    /**
     * @param map 0 Coral Island or 1 Shipwreck Bay
     * @param t seconds on the title screen
     */
    static void draw(GraphicsContext g, int map, double t) {
        // a new place, or the clock started over
        if (map != where || t < last) {
            where = map;
            LEAPS.clear();
            next = t + 0.5;
        }
        last = t;
        if (t >= next) {
            LEAPS.add(make(map, RANDOM.nextInt(SPOTS[map].length), any(), t));
            next = t + 0.6 + RANDOM.nextDouble() * 2.2;
        }
        LEAPS.removeIf(l -> t - l.born() > AIR + 0.8);
        for (Leap l : LEAPS) {
            double age = (t - l.born()) / AIR;
            double size = l.wide() / 75;
            splash(g, l.x(), l.y(), size, t - l.born());
            splash(g, l.x() + l.travel(), l.y(), size, t - l.born() - AIR);
            if (age < 0 || age >= 1) {
                continue;
            }
            double wide = Math.round(l.wide());
            double high = Math.round(wide * 0.6);
            Image art = shrunk(Sprites.creature(l.fish(), l.skin()), (int) wide, (int) high);
            g.save();
            g.translate(l.x() + age * l.travel(), l.y() - Math.sin(age * Math.PI) * 80 * l.k());
            if (l.dir() > 0) {
                g.scale(-1, 1);
            }
            g.rotate(35 - age * 70);
            g.setImageSmoothing(true);
            g.drawImage(art, -wide / 2, -high / 2, wide, high);
            g.restore();
        }
        g.setImageSmoothing(false);
    }
}
