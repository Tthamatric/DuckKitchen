package duckkitchen.logic.prep;

import java.util.List;

/**
 * Hold on a sac to fill the extractor and let go in time: for the extractor. Holding too long
 * bursts the sac, which is a mistake.
 */
public class HoldTask extends TargetTask {

    /** Share of the gauge that must be reached before letting go. */
    public static final double ENOUGH = 0.7;
    private static final double FILL_SECONDS = 2;
    /** A sac is bigger than the other spots, so it is easier to hold. */
    private static final double SAC_REACH = 44;

    private double level;
    private boolean holding;

    /** @param targets sacs to empty */
    public HoldTask(List<double[]> targets) {
        super(targets);
    }

    @Override
    public void press(double x, double y) {
        holding = getTargets().stream()
                .anyMatch(sac -> Math.hypot(sac[0] - x, sac[1] - y) <= SAC_REACH);
        if (!holding) {
            slip();
        }
    }

    @Override
    public void update(double seconds) {
        if (!holding) {
            return;
        }
        level += seconds / FILL_SECONDS;
        if (level > 1) {
            slip();
            level = 0;
            holding = false;
        }
    }

    /** The bottle poured past what it should fill, which is a mistake. */
    public void spill() {
        slip();
        holding = false;
    }

    @Override
    public void release() {
        if (holding && level >= ENOUGH) {
            complete(getTargets().get(0));
            level = 0;
        }
        holding = false;
    }

    /** @return how full the extractor is, 0 to 1 */
    public double getLevel() {
        return level;
    }
}
