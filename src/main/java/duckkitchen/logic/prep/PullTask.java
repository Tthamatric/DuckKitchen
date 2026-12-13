package duckkitchen.logic.prep;

import java.util.List;

/**
 * Grab something and draw it out gently: for the tweezers. Worms duck in and out of the flesh and
 * can only be grabbed while they are out; a hard yank snaps them.
 */
public class PullTask extends TargetTask {

    /** How far it must be dragged to come out, in pixels. */
    public static final double PULL = 60;
    /** A pull faster than this, in seconds, snaps. */
    public static final double GENTLE_SECONDS = 0.15;

    private static final double CYCLE = 2.6;
    private static final double OUT = 1.6;
    private static final double RISE = 0.3;

    private final boolean hides;
    private double time;
    private double[] held;
    private double pullingFor;

    /**
     * @param targets spots to pull out
     * @param hides true for worms, which come and go
     */
    public PullTask(List<double[]> targets, boolean hides) {
        super(targets);
        this.hides = hides;
    }

    /**
     * @param spot one of the targets
     * @return how far it is out of the flesh, 0 to 1
     */
    public double outness(double[] spot) {
        if (!hides || spot == held) {
            return 1;
        }
        double phase = (time + spot[0] * 0.013 + spot[1] * 0.007) % CYCLE;
        return phase >= OUT ? 0 : Math.min(1, Math.min(phase, OUT - phase) / RISE);
    }

    /** @return the spot in the tweezers, or null */
    public double[] getHeld() {
        return held;
    }

    @Override
    public void press(double x, double y) {
        // The grab may be at the hole or anywhere on the part sticking up above it.
        held = targetAt(x, y).or(() -> targetAt(x, y + REACH))
                .or(() -> targetAt(x, y + 2 * REACH))
                .filter(spot -> outness(spot) >= 0.5)
                .orElse(null);
        pullingFor = -1;
        if (held == null) {
            slip();
        }
    }

    @Override
    public void drag(double x, double y) {
        if (held == null) {
            return;
        }
        double distance = Math.hypot(x - held[0], y - held[1]);
        if (pullingFor < 0 && distance > REACH) {
            pullingFor = 0;
        }
        if (distance >= PULL) {
            if (pullingFor >= GENTLE_SECONDS) {
                complete(held);
            } else {
                slip();
            }
            held = null;
        }
    }

    @Override
    public void update(double seconds) {
        time += seconds;
        if (held != null && pullingFor >= 0) {
            pullingFor += seconds;
        }
    }

    @Override
    public void release() {
        held = null;
    }
}
