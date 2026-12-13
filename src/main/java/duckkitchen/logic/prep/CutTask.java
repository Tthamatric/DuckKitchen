package duckkitchen.logic.prep;

import java.util.ArrayList;
import java.util.List;

/**
 * Drag the knife along each cut line. A line comes apart once most of it has been traced; wandering
 * off a line that is half cut is a mistake.
 */
public class CutTask implements ToolTask {

    /** How close the knife must pass to a point of a line, in pixels. */
    public static final double REACH = 36;
    /** How far the knife may stray from the line it is cutting. */
    public static final double WANDER = 80;
    private static final double NEEDED = 0.85;
    private static final double STEP = 6;

    private final List<List<double[]>> lines;
    private final List<boolean[]> traced = new ArrayList<>();
    private final boolean[] cut;
    private int active = -1;
    private int mistakes;
    private boolean down;
    private boolean slipped;
    private double lastX;
    private double lastY;

    /** @param lines the cut lines, each a list of {x, y} points close together */
    public CutTask(List<List<double[]>> lines) {
        this.lines = List.copyOf(lines);
        this.cut = new boolean[lines.size()];
        lines.forEach(line -> traced.add(new boolean[line.size()]));
    }

    @Override
    public void press(double x, double y) {
        down = true;
        slipped = false;
        active = -1;
        lastX = x;
        lastY = y;
    }

    @Override
    public void drag(double x, double y) {
        if (!down) {
            return;
        }
        int steps = 1 + (int) (Math.hypot(x - lastX, y - lastY) / STEP);
        for (int s = 1; s <= steps; s++) {
            visit(lastX + (x - lastX) * s / steps, lastY + (y - lastY) * s / steps);
        }
        lastX = x;
        lastY = y;
    }

    private void visit(double x, double y) {
        // One stroke cuts one line: stay on the line already being cut, else take the closest one.
        // (Lines can lie closer together than REACH, so tracing every line in reach cut two at once.)
        int line = active;
        if (line < 0 || cut[line]) {
            double best = REACH;
            line = -1;
            for (int i = 0; i < lines.size(); i++) {
                double distance = cut[i] ? Double.MAX_VALUE : nearest(i, x, y);
                if (distance <= best) {
                    best = distance;
                    line = i;
                }
            }
        }
        if (line < 0) {
            return;
        }
        active = line;
        for (int j = 0; j < lines.get(line).size(); j++) {
            if (distance(lines.get(line).get(j), x, y) <= REACH) {
                traced.get(line)[j] = true;
            }
        }
        cut[line] = share(line) >= NEEDED;
        if (cut[line]) {
            active = -1;
        } else if (!slipped && nearest(line, x, y) > WANDER) {
            mistakes++;
            slipped = true;
            active = -1;
        }
    }

    private double share(int line) {
        int count = 0;
        for (boolean done : traced.get(line)) {
            count += done ? 1 : 0;
        }
        return lines.get(line).isEmpty() ? 1 : (double) count / lines.get(line).size();
    }

    private double nearest(int line, double x, double y) {
        return lines.get(line).stream().mapToDouble(point -> distance(point, x, y)).min().orElse(0);
    }

    private static double distance(double[] point, double x, double y) {
        return Math.hypot(point[0] - x, point[1] - y);
    }

    @Override
    public void release() {
        down = false;
        active = -1;
    }

    /**
     * @param line index of a line
     * @return true once it is cut through
     */
    public boolean isCut(int line) {
        return cut[line];
    }

    @Override
    public List<double[]> getTargets() {
        List<double[]> left = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            if (!cut[i]) {
                left.add(lines.get(i).get(0));
            }
        }
        return left;
    }

    @Override
    public int getMistakes() {
        return mistakes;
    }

    @Override
    public double getProgress() {
        return lines.isEmpty() ? 1 : 1 - (double) getTargets().size() / lines.size();
    }
}
