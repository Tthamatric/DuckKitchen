package duckkitchen.logic.prep;

import java.util.List;

/** Snip along dashed lines one after another: for the shears. */
public class SnipTask extends TargetTask {

    private final List<List<double[]>> lines;

    /** @param lines the lines to snip, in order, each a list of points {x, y} along it */
    public SnipTask(List<List<double[]>> lines) {
        super(lines.stream().map(line -> line.get(line.size() / 2)).toList());
        this.lines = List.copyOf(lines);
    }

    /** @return how many lines are already snipped */
    public int getDone() {
        return lines.size() - getTargets().size();
    }

    @Override
    public void press(double x, double y) {
        if (isDone()) {
            return;
        }
        boolean onLine = lines.get(getDone()).stream()
                .anyMatch(point -> Math.hypot(point[0] - x, point[1] - y) <= REACH);
        if (onLine) {
            complete(getTargets().get(0));
        } else {
            slip();
        }
    }
}
