package duckkitchen.logic.prep;

import duckkitchen.logic.creature.FishSpecies;
import java.util.EnumSet;
import java.util.Set;

/** The preparing of one creature: which jobs are left and how many mistakes were made. */
public class PrepJob {

    private final FishSpecies species;
    private final Set<PrepStep> needed;
    private final Set<PrepStep> done = EnumSet.noneOf(PrepStep.class);
    /** Most mistakes that still give three stars, two stars and one star. */
    private final int[] limits;
    private int mistakes;

    /** @param species what lies on the board */
    public PrepJob(FishSpecies species) {
        this.species = species;
        this.needed = PrepStep.stepsFor(species);
        // Little creatures show every slip; big and fiddly ones forgive more.
        this.limits = switch (species.getCategory()) {
            case SMALL -> new int[] {0, 1, 2};
            case MEDIUM -> new int[] {0, 2, 3};
            case SLENDER -> new int[] {1, 2, 3};
            case SQUID_SHELL -> new int[] {1, 2, 4};
            case SHRIMP_CRAB -> new int[] {1, 3, 4};
            case LARGE -> new int[] {1, 3, 5};
        };
    }

    /**
     * @param step a job
     * @return true if this creature needs it at all
     */
    public boolean needs(PrepStep step) {
        return needed.contains(step);
    }

    /**
     * @param step a job
     * @return true once it is finished
     */
    public boolean isDone(PrepStep step) {
        return done.contains(step);
    }

    /**
     * @param step a job
     * @return true while another job has to be done before this one
     */
    public boolean isBlocked(PrepStep step) {
        PrepStep first = PrepStep.firstFor(species, step);
        return first != null && !done.contains(first);
    }

    /**
     * Records a finished job.
     *
     * @param step the job
     * @param slips mistakes made while doing it
     */
    public void finish(PrepStep step, int slips) {
        if (needed.contains(step) && done.add(step)) {
            mistakes += slips;
        }
    }

    /** @return true when every job is finished */
    public boolean isFinished() {
        return done.containsAll(needed);
    }

    /** @return mistakes made in the finished jobs */
    public int getMistakes() {
        return mistakes;
    }

    /** @return most mistakes that still give three stars, two stars and one star */
    public int[] limits() {
        return limits.clone();
    }

    /**
     * Counts down from three: a star is lost with each of the creature's limits that is passed.
     *
     * @return 0 to 3
     */
    public int stars() {
        int stars = 3;
        for (int limit : limits) {
            if (mistakes > limit) {
                stars--;
            }
        }
        return stars;
    }
}
