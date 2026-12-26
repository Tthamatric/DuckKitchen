package duckkitchen.ui.art;

import static duckkitchen.ui.art.TitleWeather.block;
import static duckkitchen.ui.art.TitleWeather.halo;
import static duckkitchen.ui.art.TitleWeather.rnd;

import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

/**
 * Lightning now and then: a bolt that flashes the sky and the sea. It falls at one of two places,
 * the usual one on the right or the place's own one on the left. On the title scene of Shipwreck Bay
 * it strikes the stern of the wreck and the lamp on the dock instead.
 */
public final class Lightning {

    /** Shortest wait between two strikes, in seconds. */
    public static final double MIN_WAIT = 25;
    /** Longest wait between two strikes, in seconds. */
    public static final double MAX_WAIT = 50;
    private static final double SEA = 303;
    private static final double[] LEFT = {80, 320, 80};
    /** What the bay's title scene draws the bolts onto, as x and y: the stern, then the lamp. */
    private static final double[][] BAY_TITLE = {{877, 306}, {47, 286}};

    private final boolean onTitle;

    private final Random random = new Random();
    private double strike = -10;
    private double next = Double.NaN;
    private double hit;
    private double low;

    /** @param onTitle true for the title scene, false for the dock */
    public Lightning(boolean onTitle) {
        this.onTitle = onTitle;
    }

    /**
     * @param rainLength how long today's rain lasts, which differs from one rainy day to another
     * @return true if this rain brings thunder, as two in five do
     */
    public static boolean thunders(double rainLength) {
        return new Random(Double.doubleToLongBits(rainLength)).nextDouble() < 0.4;
    }

    /**
     * Draws the flash if a strike is on, and sets off the next one when its time comes.
     *
     * @param g where to draw
     * @param now seconds, on any clock that only goes forward
     * @param map 0 Coral Island, 1 Shipwreck Bay, 2 Glowing Deep
     */
    public void draw(GraphicsContext g, double now, int map) {
        // first strike, or the screen was away: do not fire one that is long overdue
        if (Double.isNaN(next) || next - now > MAX_WAIT || now - next > 1) {
            next = now + 4 + random.nextDouble() * 6;
        }
        if (now >= next) {
            strike = now;
            boolean right = random.nextBoolean();
            if (onTitle && map == 1) {
                hit = BAY_TITLE[right ? 0 : 1][0];
                low = BAY_TITLE[right ? 0 : 1][1];
            } else {
                hit = right ? 838 : LEFT[map] + random.nextInt(31) - 15;
                low = 356;
            }
            next = now + MIN_WAIT + random.nextDouble() * (MAX_WAIT - MIN_WAIT);
        }
        flash(g, now - strike, hit, low);
    }

    /** One stroke of the bolt, stepping down in jags from a point to another. */
    static void stroke(GraphicsContext g, double x, double y, double toX, double toY, int jags, int salt,
            double size, double alpha) {
        double px = x;
        double py = y;
        for (int i = 1; i <= jags; i++) {
            double f = (double) i / jags;
            double nx = x + (toX - x) * f + (i == jags ? 0 : (rnd(i, salt) - 0.5) * 56);
            double ny = y + (toY - y) * f;
            double w = Math.max(3, size * (1 - f * 0.55));
            for (int k = 0; k <= 14; k++) {
                double bx = px + (nx - px) * k / 14;
                double by = py + (ny - py) * k / 14;
                block(g, "#7868f0", 0.28 * alpha, bx - w, by - 3, w * 3, 9);
                block(g, "#c8d8ff", 0.85 * alpha, bx - w / 3, by, w * 1.7, 6);
                block(g, "#ffffff", alpha, bx, by, w * 0.8, 6);
            }
            px = nx;
            py = ny;
        }
    }

    private static void flash(GraphicsContext g, double in, double hit, double low) {
        // two flickers: a short one, a gap, then the long one that fades
        double a = in < 0 ? 0 : in < 0.1 ? 1 : in < 0.2 ? 0 : Math.max(0, 1 - (in - 0.2) * 1.8);
        if (a <= 0) {
            return;
        }
        // near the left edge the bolt comes in from the other side, to stay on the screen
        double x = hit < 120 ? hit + 38 : hit - 38;
        g.setFill(new LinearGradient(0, 0, 0, 540, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#e8ecff", 0.62 * a)), new Stop(SEA / 540, Color.web("#c8d4ff", 0.3 * a)),
                new Stop(1, Color.web("#a8c0ff", 0.14 * a))));
        g.fillRect(0, 0, 960, 540);
        g.setGlobalBlendMode(BlendMode.SCREEN);
        halo(g, x - 30, 20, 190, Color.web("#b8b0ff"), 0.8 * a);
        halo(g, hit, low, 90, Color.web("#d8e8ff"), 0.9 * a);
        g.setGlobalBlendMode(BlendMode.SRC_OVER);
        stroke(g, 2 * x - hit - 2, 0, hit, low, 9, 11, 10, a);
        stroke(g, x - 22, 118, hit - 122, 232, 5, 23, 6, a * 0.8);
        stroke(g, x + 10, 196, hit + 74, 270, 4, 37, 5, a * 0.7);
        // the sea takes the light: streaks across it, and a broken column under a strike into the water
        for (int k = 0; k < 20 && low == 356; k++) {
            double wide = 14 + rnd(k, 5) * 46 + k * 3;
            block(g, "#f0f4ff", a * (0.9 - k * 0.035), hit - wide / 2 + (rnd(k, 6) - 0.5) * 20, 362 + k * 9, wide, 3);
        }
        for (int k = 0; k < 60; k++) {
            block(g, "#c8dcff", a * 0.6, rnd(k, 7) * 960, SEA + 8 + rnd(k, 8) * 230, 9 + rnd(k, 9) * 24, 3);
        }
        for (int k = 0; k < 14; k++) {
            double an = Math.PI + k * Math.PI / 13;
            double r = 12 + in * 110;
            block(g, "#ffffff", a, hit + Math.cos(an) * r, low + Math.sin(an) * r * 0.6, 6, 6);
        }
    }
}
