package duckkitchen.logic.prep;

/**
 * A job done by dragging the mouse over every cell of a shape. Used both for scaling fish and for
 * cooking, so both follow the same quality rule: dragging too fast damages the food.
 */
public class DragTask {

    /** Fastest safe drag speed in pixels per second. Tune this after play testing. */
    public static final double MAX_SPEED = 1800;

    private static final double DAMAGE_COOLDOWN = 0.4;

    private final boolean[] done;
    private int remaining;
    private int damage;
    private double cooldown;

    /**
     * @param cells number of cells to cover
     * @throws IllegalArgumentException if there is no cell
     */
    public DragTask(int cells) {
        if (cells <= 0) {
            throw new IllegalArgumentException("A task needs at least one cell");
        }
        done = new boolean[cells];
        remaining = cells;
    }

    /**
     * Records one mouse movement.
     *
     * @param touched cells under the brush during this movement
     * @param speed drag speed in pixels per second
     * @param seconds time the movement took
     */
    public void drag(int[] touched, double speed, double seconds) {
        cooldown -= seconds;
        if (touched.length > 0 && speed > MAX_SPEED && cooldown <= 0) {
            damage++;
            cooldown = DAMAGE_COOLDOWN;
        }
        for (int cell : touched) {
            if (!done[cell]) {
                done[cell] = true;
                remaining--;
            }
        }
    }

    /**
     * @param cell cell index
     * @return true if the cell has been covered
     */
    public boolean isCellDone(int cell) {
        return done[cell];
    }

    /** @return fraction covered, from 0 to 1 */
    public double getProgress() {
        return 1 - (double) remaining / done.length;
    }

    /** @return true when every cell is covered */
    public boolean isDone() {
        return remaining == 0;
    }

    /** @return number of times the player was too rough */
    public int getDamage() {
        return damage;
    }

    /** @return true if the player was never too rough */
    public boolean isPerfect() {
        return damage == 0;
    }
}
