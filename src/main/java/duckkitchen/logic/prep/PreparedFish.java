package duckkitchen.logic.prep;

import duckkitchen.logic.creature.FishSpecies;

/**
 * A prepared fish waiting to be cooked.
 *
 * @param species what it is
 * @param stars how well it was prepared, 0 to 3
 * @param skin which of its three looks it wears
 */
public record PreparedFish(FishSpecies species, int stars, int skin) {

    private static final double RARE_FACTOR = 1.1;
    private static final int RARE_SKIN = 2;

    /**
     * A fish in its common look.
     *
     * @param species what it is
     * @param perfect true if it was prepared without a mistake
     */
    public PreparedFish(FishSpecies species, boolean perfect) {
        this(species, perfect ? 3 : 2, 0);
    }

    /** @return true if it was prepared without a mistake */
    public boolean perfect() {
        return stars == 3;
    }

    /**
     * @return multiplier on a dish's base price: the species, a bit more for a rare look
     */
    public double priceFactor() {
        return species.getPriceFactor() * (skin == RARE_SKIN ? RARE_FACTOR : 1);
    }
}
