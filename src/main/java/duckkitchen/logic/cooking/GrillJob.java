package duckkitchen.logic.cooking;

import duckkitchen.logic.creature.FishSpecies;
import java.util.List;

/**
 * One grilled dish being made by hand: cut the fish, chop what goes with it, grill each side by
 * stopping a sliding marker in the green, then put the plate together.
 */
public class GrillJob extends CookingJob {

    /** The steps, in order. */
    public enum Phase {
        CUT, CHOP, GRILL, ASSEMBLE, DONE
    }

    /** How one stop of the marker came out. */
    public enum Verdict {
        /** In the green. */
        PERFECT,
        /** Near the green: good enough, but half a slip. */
        GOOD,
        /** Stopped before the green: still raw. */
        RAW,
        /** Stopped after the green: burnt. */
        BURNT
    }

    /** Half the width of the green, as a share of the whole bar. */
    public static final double GREEN = 0.075;
    /** Half the width of the yellow, as a share of the whole bar. */
    public static final double YELLOW = 0.16;
    /** Bars per second the marker travels at the first stop. */
    public static final double SPEED = 1.4;
    /** How much faster each stop is than the one before. */
    public static final double FASTER = 0.16;

    private final GrillPlan plan;
    private final Verdict[] stops;
    private Phase phase;
    private int chopped;
    private int stopped;
    private int placed;
    private int halves;

    /** @param species the creature on the plate, which settles how the dish is made */
    public GrillJob(FishSpecies species) {
        plan = GrillPlan.of(species);
        stops = new Verdict[plan.presses()];
        phase = plan.cut() != FryPlan.Cut.NONE ? Phase.CUT
                : plan.sides().isEmpty() ? Phase.GRILL : Phase.CHOP;
    }

    /** @return how this dish is made */
    public GrillPlan getPlan() {
        return plan;
    }

    /** @return the step being done */
    public Phase getPhase() {
        return phase;
    }

    /** @return what is chopped, in order */
    public List<Ingredient> getChops() {
        return plan.sides();
    }

    /** @return how many of them are done, which is also the one on the board */
    public int getChopped() {
        return chopped;
    }

    /** What was on the board is cut: the creature, or the next thing beside it. */
    public void finishCut() {
        if (phase == Phase.CUT) {
            phase = plan.sides().isEmpty() ? Phase.GRILL : Phase.CHOP;
        } else if (phase == Phase.CHOP && ++chopped == plan.sides().size()) {
            phase = Phase.GRILL;
        }
    }

    /** @return stops so far */
    public int getStopped() {
        return stopped;
    }

    /** @return stops in all */
    public int getStopCount() {
        return stops.length;
    }

    /** @return which piece the next stop is for, and for a big piece which side */
    public int pieceOf(int stop) {
        return plan.big() ? 0 : stop / GrillPlan.SIDES;
    }

    /** @return bars per second the marker moves at for the next stop */
    public double speed() {
        return SPEED + FASTER * stopped;
    }

    /**
     * Stops the marker. The green is worth nothing wrong, near it half a slip, and anywhere else
     * a whole slip.
     *
     * @param marker where the marker is, 0 to 1
     * @param target middle of the green, 0 to 1
     * @return how it came out
     */
    public Verdict stop(double marker, double target) {
        if (phase != Phase.GRILL) {
            return Verdict.PERFECT;
        }
        double off = marker - target;
        Verdict verdict = Math.abs(off) <= GREEN ? Verdict.PERFECT
                : Math.abs(off) <= YELLOW ? Verdict.GOOD : off < 0 ? Verdict.RAW : Verdict.BURNT;
        if (verdict == Verdict.GOOD && ++halves == 2) {
            addMistakes(1);
            halves = 0;
        } else if (verdict == Verdict.RAW || verdict == Verdict.BURNT) {
            addMistakes(1);
        }
        stops[stopped++] = verdict;
        if (stopped == stops.length) {
            phase = Phase.ASSEMBLE;
        }
        return verdict;
    }

    /** @return layers placed so far */
    public int getPlaced() {
        return placed;
    }

    /**
     * Puts one more thing on the plate. Anything but the next one in order costs a mistake.
     *
     * @param layer which layer
     * @return true if it was the right one
     */
    public boolean place(int layer) {
        if (phase != Phase.ASSEMBLE) {
            return false;
        }
        if (layer != placed) {
            addMistakes(1);
            return false;
        }
        if (++placed == plan.layers().size()) {
            phase = Phase.DONE;
        }
        return true;
    }

    @Override
    public double progress() {
        return switch (phase) {
            case CUT -> 0;
            case CHOP -> 0.05 + 0.15 * chopped / plan.sides().size();
            case GRILL -> 0.2 + 0.5 * stopped / stops.length;
            case ASSEMBLE -> 0.7 + 0.3 * placed / plan.layers().size();
            case DONE -> 1;
        };
    }

    @Override
    public boolean isDone() {
        return phase == Phase.DONE;
    }
}
