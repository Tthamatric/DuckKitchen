package duckkitchen.logic.game;

/** In-game time. One day lasts six real minutes, split into four phases of a minute and a half. */
public class GameClock {

    /** The four sky colour sets. */
    public enum Phase {
        MORNING, NOON, EVENING, NIGHT
    }

    /** Length of one phase in seconds. */
    public static final double PHASE_SECONDS = 90;

    /** Length of one day in seconds. */
    public static final double DAY_SECONDS = PHASE_SECONDS * Phase.values().length;

    private double elapsed;

    /**
     * Advances the clock.
     *
     * @param seconds time passed since the last call
     * @throws IllegalArgumentException if {@code seconds} is negative
     */
    public void advance(double seconds) {
        if (seconds < 0) {
            throw new IllegalArgumentException("Time cannot go backwards: " + seconds);
        }
        elapsed += seconds;
    }

    /**
     * Returns the time since the game started.
     *
     * @return seconds since the start
     */
    public double getElapsedSeconds() {
        return elapsed;
    }

    /**
     * Returns the current day.
     *
     * @return the day number, starting at 1
     */
    public int getDay() {
        return (int) (elapsed / DAY_SECONDS) + 1;
    }

    /**
     * Returns the current part of the day.
     *
     * @return the current phase
     */
    public Phase getPhase() {
        return Phase.values()[(int) (elapsed % DAY_SECONDS / PHASE_SECONDS)];
    }
}
