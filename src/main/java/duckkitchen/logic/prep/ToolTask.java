package duckkitchen.logic.prep;

import java.util.List;

/** Something done on the board with a tool and the mouse. Each tool has its own gesture. */
public interface ToolTask {

    /**
     * The mouse button went down.
     *
     * @param x mouse position
     * @param y mouse position
     */
    void press(double x, double y);

    /**
     * The mouse moved with the button held.
     *
     * @param x mouse position
     * @param y mouse position
     */
    default void drag(double x, double y) {
    }

    /** The mouse button came up. */
    default void release() {
    }

    /** @param seconds time since the last frame */
    default void update(double seconds) {
    }

    /** @return the spots still to be dealt with, each {x, y} */
    List<double[]> getTargets();

    /** @return how many times the player slipped */
    int getMistakes();

    /** @return share of the job done, 0 to 1 */
    double getProgress();

    /** @return true when nothing is left */
    default boolean isDone() {
        return getTargets().isEmpty();
    }
}
