package duckkitchen.logic.cooking;

import duckkitchen.logic.creature.FishSpecies;
import java.util.ArrayList;
import java.util.List;

/** The steps of making one plate of sashimi: slice, arrange, wasabi, condiment. */
public class SashimiJob extends CookingJob {

    /** What the cook is doing now. */
    public enum Phase {
        /** Slicing a fish along the dashed lines. */
        CUT,
        /** Carrying the pieces to the plate. */
        ARRANGE,
        /** Putting wasabi on the plate. */
        WASABI,
        /** Adding the condiment that suits the fish. */
        SAUCE,
        /** The plate is ready. */
        DONE
    }

    /** Middle of the plate on the screen, and its two radii. */
    public static final double PLATE_X = 425;
    public static final double PLATE_Y = 300;
    public static final double PLATE_RX = 230;
    public static final double PLATE_RY = 118;

    /** Room one piece takes on the plate, as two radii. */
    private static final double PIECE_RX = 55;
    private static final double PIECE_RY = 72;

    /** Something the player put on the plate. */
    public record Placed(FishSpecies species, double x, double y) {
    }

    private final List<FishSpecies> toCut = new ArrayList<>();
    private final List<FishSpecies> waiting = new ArrayList<>();
    private final List<Placed> placed = new ArrayList<>();
    private final Condiment condiment;
    private Phase phase;
    private double wasabiX;
    private double wasabiY;
    private double lemonX;
    private double lemonY;

    /**
     * @param fish the prepared fish that go on this plate
     */
    public SashimiJob(List<FishSpecies> fish) {
        condiment = Condiment.of(fish.get(0));
        for (FishSpecies species : fish) {
            if (needsKnife(species)) {
                toCut.add(species);
            }
            // A lone dish of oysters is a ring of them, enough to fill the plate.
            int pieces = species == FishSpecies.OYSTER && fish.size() == 1 ? 6
                    : piecesFor(species, fish.size());
            for (int i = 0; i < pieces; i++) {
                waiting.add(species);
            }
        }
        phase = toCut.isEmpty() ? Phase.ARRANGE : Phase.CUT;
    }

    /**
     * @param species a creature
     * @return false for those that are served as they are
     */
    public static boolean needsKnife(FishSpecies species) {
        return species != FishSpecies.OYSTER && species != FishSpecies.SEA_URCHIN
                && species != FishSpecies.JELLYFISH;
    }

    /**
     * @param species a creature
     * @param fishOnPlate how many fish share the plate
     * @return how many pieces it gives
     */
    public static int piecesFor(FishSpecies species, int fishOnPlate) {
        if (species == FishSpecies.OYSTER) {
            return fishOnPlate == 1 ? 3 : 2;
        }
        return fishOnPlate == 1 ? 5 : 3;
    }

    /**
     * @param x point on the screen
     * @param y point on the screen
     * @return true if the point is on the plate
     */
    public static boolean onPlate(double x, double y) {
        return Math.pow((x - PLATE_X) / PLATE_RX, 2) + Math.pow((y - PLATE_Y) / PLATE_RY, 2) <= 1;
    }

    /** @return the current step */
    public Phase getPhase() {
        return phase;
    }

    /** @return the fish under the knife, only during {@link Phase#CUT} */
    public FishSpecies cutting() {
        return toCut.get(0);
    }

    /** The fish under the knife is sliced: on to the next one, or to the plate. */
    public void finishCut() {
        if (phase == Phase.CUT) {
            toCut.remove(0);
            if (toCut.isEmpty()) {
                phase = Phase.ARRANGE;
            }
        }
    }

    /** @return the pieces not yet on the plate */
    public List<FishSpecies> getWaiting() {
        return List.copyOf(waiting);
    }

    /** @return the pieces on the plate, in the order they were put there */
    public List<Placed> getPlaced() {
        return List.copyOf(placed);
    }

    /**
     * @param index which waiting piece
     * @param x where it was let go
     * @param y where it was let go
     * @return true if it landed on the plate
     */
    public boolean place(int index, double x, double y) {
        if (phase != Phase.ARRANGE || !onPlate(x, y)) {
            return false;
        }
        placed.add(new Placed(waiting.remove(index), x, y));
        if (waiting.isEmpty()) {
            phase = needsWasabi() ? Phase.WASABI : Phase.SAUCE;
        }
        return true;
    }

    /**
     * @param x where the wasabi goes
     * @param y where the wasabi goes
     * @return true if it landed on a free part of the plate
     */
    public boolean addWasabi(double x, double y) {
        if (phase != Phase.WASABI || !onPlate(x, y) || onFish(x, y) && hasRoom()) {
            return false;
        }
        wasabiX = x;
        wasabiY = y;
        phase = Phase.SAUCE;
        return true;
    }

    /** @return true for lemon, which is laid on the plate where the others are poured */
    public boolean laysLemon() {
        return condiment == Condiment.LEMON;
    }

    /**
     * @param x where the lemon goes
     * @param y where the lemon goes
     * @return true if it landed on a free part of the plate, which finishes it
     */
    public boolean addLemon(double x, double y) {
        if (phase != Phase.SAUCE || !laysLemon() || !onPlate(x, y) || onFish(x, y) && hasRoom()) {
            return false;
        }
        lemonX = x;
        lemonY = y;
        phase = Phase.DONE;
        return true;
    }

    /** @return where the player put the lemon, across */
    public double getLemonX() {
        return lemonX;
    }

    /** @return where the player put the lemon, down */
    public double getLemonY() {
        return lemonY;
    }

    /** @return true for the fish eaten with soy sauce, which are the ones wasabi goes with */
    public boolean needsWasabi() {
        return condiment == Condiment.SOY;
    }

    private boolean onFish(double x, double y) {
        return placed.stream().anyMatch(
                p -> Math.hypot((x - p.x()) / PIECE_RX, (y - p.y()) / PIECE_RY) < 1);
    }

    /** False if the pieces are spread so that nothing is left over, so the game cannot stick. */
    private boolean hasRoom() {
        for (double x = PLATE_X - PLATE_RX; x <= PLATE_X + PLATE_RX; x += 10) {
            for (double y = PLATE_Y - PLATE_RY; y <= PLATE_Y + PLATE_RY; y += 10) {
                if (onPlate(x, y) && !onFish(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** @return where the player put the wasabi, across */
    public double getWasabiX() {
        return wasabiX;
    }

    /** @return where the player put the wasabi, down */
    public double getWasabiY() {
        return wasabiY;
    }

    /** @return what goes with this plate */
    public Condiment getCondiment() {
        return condiment;
    }

    /** The right amount of the condiment is on. */
    public void finishSauce() {
        if (phase == Phase.SAUCE) {
            phase = Phase.DONE;
        }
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
