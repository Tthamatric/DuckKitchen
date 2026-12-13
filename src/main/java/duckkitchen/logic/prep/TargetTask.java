package duckkitchen.logic.prep;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** A job made of spots on the food. Missing them is a mistake. */
public abstract class TargetTask implements ToolTask {

    /** How close the mouse must be to a spot, in pixels. */
    public static final double REACH = 28;

    private final List<double[]> targets;
    private final int total;
    private int mistakes;

    /** @param targets spots to deal with, each {x, y} */
    protected TargetTask(List<double[]> targets) {
        this.targets = new ArrayList<>(targets);
        this.total = targets.size();
    }

    /**
     * @param x mouse position
     * @param y mouse position
     * @return the spot under the mouse, if any
     */
    protected final Optional<double[]> targetAt(double x, double y) {
        return targets.stream()
                .filter(spot -> Math.hypot(spot[0] - x, spot[1] - y) <= REACH)
                .findFirst();
    }

    /** @param spot a spot that is finished */
    protected final void complete(double[] spot) {
        targets.remove(spot);
    }

    /** Counts a mistake. */
    protected final void slip() {
        mistakes++;
    }

    @Override
    public List<double[]> getTargets() {
        return Collections.unmodifiableList(targets);
    }

    @Override
    public int getMistakes() {
        return mistakes;
    }

    @Override
    public double getProgress() {
        return total == 0 ? 1 : 1 - (double) targets.size() / total;
    }
}
