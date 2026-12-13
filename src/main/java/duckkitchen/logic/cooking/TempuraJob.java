package duckkitchen.logic.cooking;

import duckkitchen.logic.creature.FishSpecies;
import java.util.List;

/**
 * One fried dish being made by hand: cut the fish, chop what goes beside it, turn the pieces in
 * flour, pour the water and mix the batter, fry each piece on both sides, then either put the dish
 * together or, for plain tempura, sprinkle the plate and pour the sauce. Takoyaki are filled in the
 * holes of their pan instead of being floured.
 */
public class TempuraJob extends CookingJob {

    /** The steps, in order. Dipping and frying overlap, so they are one phase. */
    public enum Phase {
        CUT, CHOP, FLOUR, BATTER, FRY, ASSEMBLE, SPRINKLE, SAUCE, DONE
    }

    /** How far one side of a piece has cooked. */
    public enum Doneness {
        RAW, GOLD, DEEP, BURNT
    }

    /** Things a takoyaki hole needs before it cooks: batter, filling and the greens. */
    public static final int FILLS = 3;
    /** Pieces on a plain plate. */
    public static final int PIECES = 4;
    /** Seconds in the oil before a side is golden. */
    public static final double GOLD_AT = 5;
    /** Seconds before a golden side turns deep brown. */
    public static final double DEEP_AT = 9;
    /** Seconds before a side burns. */
    public static final double BURNT_AT = 12;
    /** Turns in the flour before a piece is covered: one for each side. */
    public static final int FLOUR_FLIPS = 2;
    /** Shakes of seaweed over the finished plate. */
    public static final int SHAKES = 3;
    /** The batter is mixed from here. */
    public static final double MIXED = 0.62;
    /** Beyond this the batter turns heavy. */
    public static final double OVERMIXED = 0.8;
    /** Radians of stirring that would fill the whole gauge. */
    private static final double FULL_STIR = 10 * Math.PI;

    private final double[] coat;
    private final boolean[] frying;
    private final boolean[] flipped;
    private final boolean[] racked;
    private final boolean[] raised;
    private final double[][] sides;
    private final int[] filled;
    private final FryPlan plan;
    private final List<Ingredient> chops;
    private final boolean takoyaki;
    private final boolean chips;
    private int chopped;
    private int placed;
    private Phase phase;
    private double batter;
    private double water;
    private int shakes;

    /** Four plain pieces with nothing to put together. */
    public TempuraJob() {
        this(FryPlan.PLAIN, false, false);
    }

    /** @param species the creature on the plate, which settles how the dish is made */
    public TempuraJob(FishSpecies species) {
        this(FryPlan.of(species), species == FishSpecies.OCTOPUS, species == FishSpecies.SEA_BASS);
    }

    private TempuraJob(FryPlan plan, boolean takoyaki, boolean chips) {
        this.plan = plan;
        this.takoyaki = takoyaki;
        this.chips = chips;
        this.chops = plan.sides();
        int count = plan.pieces();
        coat = new double[count];
        frying = new boolean[count];
        flipped = new boolean[count];
        racked = new boolean[count];
        raised = new boolean[count];
        sides = new double[count][2];
        filled = new int[count];
        if (chips) {
            coat[1] = 1;
        }
        phase = plan.cut() != FryPlan.Cut.NONE ? Phase.CUT
                : chops.isEmpty() ? Phase.FLOUR : Phase.CHOP;
    }

    /** @return how this dish is made */
    public FryPlan getPlan() {
        return plan;
    }

    /** @return how many things go into the oil */
    public int getPieceCount() {
        return coat.length;
    }

    /** @return true for balls cooked in a takoyaki pan */
    public boolean isTakoyaki() {
        return takoyaki;
    }

    /** @return true if this piece is the heap of chips, which needs no flour or batter */
    public boolean isChips(int piece) {
        return chips && piece == 1;
    }

    /** @return what is chopped, in order */
    public List<Ingredient> getChops() {
        return chops;
    }

    /** @return how many of them are done, which is also the one on the board */
    public int getChopped() {
        return chopped;
    }

    /** @return the layers of this dish */
    public List<String> getToppings() {
        return plan.layers();
    }

    /** @return layers placed so far */
    public int getPlaced() {
        return placed;
    }

    /**
     * Puts one more thing on the dish. Anything but the next one in order costs a mistake.
     *
     * @return true if it was the right one
     */
    public boolean place(String topping) {
        if (phase != Phase.ASSEMBLE) {
            return false;
        }
        if (!getToppings().get(placed).equals(topping)) {
            addMistakes(1);
            return false;
        }
        if (++placed == getToppings().size()) {
            phase = Phase.DONE;
        }
        return true;
    }

    /** @return the step being done */
    public Phase getPhase() {
        return phase;
    }

    /** What was on the board is cut: the creature, or the next thing beside it. */
    public void finishCut() {
        if (phase == Phase.CUT) {
            phase = chops.isEmpty() ? afterBoard() : Phase.CHOP;
        } else if (phase == Phase.CHOP && ++chopped == chops.size()) {
            phase = afterBoard();
        }
    }

    private Phase afterBoard() {
        return takoyaki ? Phase.BATTER : Phase.FLOUR;
    }

    /** Puts the next thing into a takoyaki hole; with the last one it starts to cook. */
    public void fill(int piece) {
        if (takoyaki && phase == Phase.FRY && !racked[piece] && filled[piece] < FILLS
                && ++filled[piece] == FILLS) {
            frying[piece] = true;
        }
    }

    /** @return how many things are in a takoyaki hole */
    public int getFill(int piece) {
        return filled[piece];
    }

    /** @param piece a piece turned over in the flour */
    public void flour(int piece) {
        if (phase != Phase.FLOUR) {
            return;
        }
        coat[piece] = Math.min(1, coat[piece] + 1.0 / FLOUR_FLIPS);
        for (double each : coat) {
            if (each < 1) {
                return;
            }
        }
        phase = Phase.BATTER;
    }

    /** @return share of a piece covered in flour, 0 to 1 */
    public double getCoat(int piece) {
        return coat[piece];
    }

    /** @param share part of the pitcher poured into the flour */
    public void pour(double share) {
        if (phase == Phase.BATTER) {
            water = Math.min(1, water + share);
        }
    }

    /** @return share of the water that is in the bowl; stirring starts once it is all in */
    public double getWater() {
        return water;
    }

    /**
     * @param radians how far the chopsticks went round
     * @return false once the batter is overmixed, which costs a mistake and moves on
     */
    public boolean stir(double radians) {
        if (phase != Phase.BATTER || water < 1) {
            return true;
        }
        batter += radians / FULL_STIR;
        if (batter <= OVERMIXED) {
            return true;
        }
        addMistakes(1);
        phase = Phase.FRY;
        return false;
    }

    /** @return true if the chopsticks were let go on a good batter */
    public boolean finishStir() {
        if (phase != Phase.BATTER || batter < MIXED) {
            return false;
        }
        phase = Phase.FRY;
        return true;
    }

    /** @return how mixed the batter is */
    public double getBatter() {
        return batter;
    }

    /**
     * Lets a piece go into the oil. Fish goes in battered and chips go in bare; the other way
     * round is a mistake.
     *
     * @param piece which piece
     * @param dipped true if it has been through the batter
     * @return false if the batter was wrong for this piece
     */
    public boolean drop(int piece, boolean dipped) {
        if (phase != Phase.FRY || takoyaki || racked[piece] || frying[piece]) {
            return true;
        }
        frying[piece] = true;
        if (dipped != isChips(piece)) {
            return true;
        }
        addMistakes(1);
        return false;
    }

    /** @param seconds time passed for everything in the oil */
    public void fry(double seconds) {
        for (int i = 0; i < sides.length; i++) {
            if (frying[i] && !raised[i]) {
                sides[i][flipped[i] ? 1 : 0] += seconds;
            }
        }
    }

    /** @param piece a piece in the oil to turn over */
    public void flip(int piece) {
        if (frying[piece]) {
            flipped[piece] = !flipped[piece];
        }
    }

    /** @param piece a piece in the oil taken up in the chopsticks; it stops cooking */
    public void pickUp(int piece) {
        raised[piece] = frying[piece];
    }

    /** @param piece a piece in the chopsticks put back into the oil */
    public void putBack(int piece) {
        raised[piece] = false;
    }

    /**
     * Lays a piece on the tray. A side that is not golden costs a mistake, once for the piece.
     *
     * @param piece a piece taken out of the oil
     * @return true if it was golden on both sides
     */
    public boolean lift(int piece) {
        if (!frying[piece]) {
            return false;
        }
        boolean golden = getDoneness(piece, 0) == Doneness.GOLD
                && getDoneness(piece, 1) == Doneness.GOLD;
        if (!golden) {
            addMistakes(1);
        }
        frying[piece] = false;
        raised[piece] = false;
        racked[piece] = true;
        for (boolean each : racked) {
            if (!each) {
                return golden;
            }
        }
        phase = getToppings().isEmpty() ? Phase.SPRINKLE : Phase.ASSEMBLE;
        return golden;
    }

    /** One shake of seaweed over the plate. */
    public void sprinkle() {
        if (phase == Phase.SPRINKLE && ++shakes == SHAKES) {
            phase = Phase.SAUCE;
        }
    }

    /** The dipping cup is filled. */
    public void finishSauce() {
        if (phase == Phase.SAUCE) {
            phase = Phase.DONE;
        }
    }

    /** @return shakes so far */
    public int getShakes() {
        return shakes;
    }

    /** @return true while the piece is in the oil */
    public boolean isFrying(int piece) {
        return frying[piece];
    }

    /** @return true once the piece is on the rack */
    public boolean isRacked(int piece) {
        return racked[piece];
    }

    /** @return true if the piece has its first side up */
    public boolean isFlipped(int piece) {
        return flipped[piece];
    }

    /** @return seconds that side has spent in the oil */
    public double getSideSeconds(int piece, int side) {
        return sides[piece][side];
    }

    /** @return how far that side has cooked */
    public Doneness getDoneness(int piece, int side) {
        double seconds = sides[piece][side];
        return seconds < GOLD_AT ? Doneness.RAW
                : seconds < DEEP_AT ? Doneness.GOLD
                : seconds < BURNT_AT ? Doneness.DEEP : Doneness.BURNT;
    }

    @Override
    public double progress() {
        double floured = 0;
        int lifted = 0;
        for (int i = 0; i < coat.length; i++) {
            floured += coat[i] / coat.length;
            lifted += racked[i] ? 1 : 0;
        }
        return switch (phase) {
            case CUT -> 0;
            case CHOP -> 0.05 + 0.1 * chopped / chops.size();
            case FLOUR -> 0.15 + 0.2 * floured;
            case BATTER -> 0.35 + 0.05 * water + 0.1 * Math.min(1, batter / MIXED);
            case FRY -> 0.5 + 0.36 * lifted / coat.length;
            case ASSEMBLE -> 0.86 + 0.14 * placed / getToppings().size();
            case SPRINKLE -> 0.86 + 0.08 * shakes / SHAKES;
            case SAUCE -> 0.94;
            case DONE -> 1;
        };
    }

    @Override
    public boolean isDone() {
        return phase == Phase.DONE;
    }
}
