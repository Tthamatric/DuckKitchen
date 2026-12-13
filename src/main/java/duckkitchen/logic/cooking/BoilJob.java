package duckkitchen.logic.cooking;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.prep.HoldTask;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The steps of making one bowl of soup: slice the fish, chop the ingredients of that soup, put the
 * fish and the ingredients in the pot, season it and stir.
 */
public class BoilJob extends CookingJob {

    /** What the cook is doing now. */
    public enum Phase {
        /** Slicing the fish along the dashed lines. */
        CUT,
        /** Chopping the vegetables, one at a time. */
        CHOP,
        /** Carrying the pieces of fish into the pot. */
        POT_IN,
        /** Putting the chopped vegetables into the pot. */
        VEGETABLES,
        /** Adding the seasoning. */
        SEASON,
        /** Stirring until it is cooked. */
        SIMMER,
        /** The bowl is ready. */
        DONE
    }

    /** How many kinds of ingredient go in a soup. */
    public static final int VEGETABLE_COUNT = 4;
    /** How many shakes or spoonfuls of seasoning a soup takes. */
    public static final int SHAKES = 3;
    /** What went wrong with the stirring, if anything. */
    public enum Stir {
        FINE, TOO_FAST, WRONG_WAY, STOPPED, OVERCOOKED
    }

    /** Fastest the ladle may go, in radians a second: a turn and a quarter. */
    public static final double TOP_SPEED = 2.5 * Math.PI;
    /** Longest the ladle may rest once the stirring has begun. */
    public static final double REST_SECONDS = 1.2;
    /** Radians of stirring that fill the gauge: six turns. */
    private static final double FULL_STIR = 12 * Math.PI;
    /** The most one move of the mouse can count, so a jump does not cook the soup. */
    private static final double MOVE_CAP = 0.8;
    /** Seconds over which the speed of the ladle is measured. */
    private static final double SPEED_WINDOW = 0.35;
    /** How far back the ladle may slip before it counts as the wrong way round. */
    private static final double BACK_LIMIT = Math.PI / 2;
    /** Seconds after a slip in which the same stirring is not counted again. */
    private static final double GRACE = 1.5;

    private final Set<Integer> added = new HashSet<>();
    private final List<Ingredient> ingredients;
    private final List<Ingredient> chops;
    private final Soup.Style style;
    private Phase phase;
    private int chopped;
    private int pieces;
    private int shakes;
    private double level;
    private double turned;
    private double window;
    private double backwards;
    private double resting;
    private double grace;
    /** True from the first stir until the ladle has rested too long. */
    private boolean going;

    /**
     * @param fish the fish in this soup
     * @param soup which soup, which settles what goes in with the fish
     */
    public BoilJob(FishSpecies fish, Soup soup) {
        ingredients = soup.getIngredients();
        style = soup.getStyle();
        chops = ingredients;
        pieces = SashimiJob.piecesFor(fish, 1);
        // even a creature served whole is cut loose first, so the cook sees it before the pot
        phase = Phase.CUT;
    }

    /** What was on the board is cut: the fish, or the next vegetable. */
    public void finishCut() {
        if (phase == Phase.CUT) {
            phase = Phase.CHOP;
        } else if (phase == Phase.CHOP && ++chopped == chops.size()) {
            phase = Phase.POT_IN;
        }
    }

    /** One piece of fish drops into the pot. */
    public void addPiece() {
        if (phase == Phase.POT_IN && --pieces == 0) {
            phase = Phase.VEGETABLES;
        }
    }

    /** @param vegetable which heap goes in, 0 to {@value #VEGETABLE_COUNT} - 1 */
    public void addVegetable(int vegetable) {
        if (phase == Phase.VEGETABLES && added.add(vegetable)
                && added.size() == VEGETABLE_COUNT) {
            phase = Phase.SEASON;
        }
    }

    /** One shake or spoonful of seasoning. */
    public void addDose() {
        if (phase == Phase.SEASON && style != Soup.Style.POUR && ++shakes == SHAKES) {
            phase = Phase.SIMMER;
        }
    }

    /** The bottle has been poured up to the mark. */
    public void finishPour() {
        if (phase == Phase.SEASON && style == Soup.Style.POUR) {
            phase = Phase.SIMMER;
        }
    }

    /**
     * Moves the ladle round. Only clockwise cooks the soup. Stirring past the end of the gauge
     * overcooks it, which is a mistake and starts the gauge again.
     *
     * @param radians how far round the ladle went, clockwise on the screen if positive
     * @return what went wrong, if anything
     */
    public Stir stir(double radians) {
        if (phase != Phase.SIMMER) {
            return Stir.FINE;
        }
        if (Math.abs(radians) > 0.02) {
            resting = 0;
            going = true;
        }
        if (radians < 0) {
            backwards -= radians;
            if (backwards > BACK_LIMIT && grace <= 0) {
                backwards = 0;
                return fault(Stir.WRONG_WAY);
            }
            return Stir.FINE;
        }
        backwards = 0;
        turned += radians;
        level += Math.min(radians, MOVE_CAP) / FULL_STIR;
        if (level <= 1) {
            return Stir.FINE;
        }
        level = 0;
        return fault(Stir.OVERCOOKED);
    }

    /**
     * Lets time pass over the pot: the ladle must neither race nor rest.
     *
     * @return what went wrong, if anything
     */
    public Stir simmer(double seconds) {
        if (phase != Phase.SIMMER) {
            return Stir.FINE;
        }
        grace -= seconds;
        window += seconds;
        Stir result = Stir.FINE;
        if (window >= SPEED_WINDOW) {
            if (turned / window > TOP_SPEED && grace <= 0) {
                result = fault(Stir.TOO_FAST);
            }
            window = 0;
            turned = 0;
        }
        resting += seconds;
        if (going && resting > REST_SECONDS) {
            going = false;
            result = fault(Stir.STOPPED);
        }
        return result;
    }

    private Stir fault(Stir what) {
        grace = GRACE;
        addMistakes(1);
        return what;
    }

    /**
     * The player lets go of the ladle.
     *
     * @return true if the soup is cooked enough, which finishes it
     */
    public boolean finishStir() {
        if (phase != Phase.SIMMER || level < HoldTask.ENOUGH) {
            return false;
        }
        phase = Phase.DONE;
        return true;
    }

    /** @return the current step */
    public Phase getPhase() {
        return phase;
    }

    /** @return what goes in the pot with the fish */
    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    /** @return those of them that are chopped first */
    public List<Ingredient> getChops() {
        return chops;
    }

    /** @return how many of those are done, which is also the one on the board */
    public int getChopped() {
        return chopped;
    }

    /** @return pieces of fish not yet in the pot */
    public int getPieces() {
        return pieces;
    }

    /**
     * @param vegetable which one
     * @return true if it is in the pot
     */
    public boolean isAdded(int vegetable) {
        return added.contains(vegetable);
    }

    /** @return shakes or spoonfuls in the pot */
    public int getShakes() {
        return shakes;
    }

    /** @return how cooked the soup is, 0 to 1 */
    public double getLevel() {
        return level;
    }

    @Override
    public double progress() {
        return phase.ordinal() / (double) Phase.DONE.ordinal();
    }

    @Override
    public boolean isDone() {
        return phase == Phase.DONE;
    }
}
