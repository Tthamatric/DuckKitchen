package duckkitchen.logic.cooking;

import static duckkitchen.logic.creature.FishSpecies.*;

import duckkitchen.logic.creature.FishSpecies;
import java.util.EnumSet;
import java.util.Set;

/** How a fish can be cooked, and which fish are good that way. */
public enum CookMethod {
    /** Sliced and served raw: only fish that are eaten that way. */
    SASHIMI("Sashimi", 1.0, 0.8, EnumSet.of(TUNA, SALMON, SARDINE, SEA_BASS, FLOUNDER, GROUPER, COBIA,
            SWORDFISH, SQUID, CUTTLEFISH, SHRIMP, LOBSTER, OYSTER, SEA_URCHIN, PUFFERFISH, ANGLERFISH,
            TRIGGERFISH)),
    /** Boiled with vegetables. */
    BOIL("Soup", 1.4, 0.5, EnumSet.of(SARDINE, SALMON, MACKEREL, SEA_BASS, FLOUNDER, TUNA, GROUPER,
            COBIA, BARRACUDA, EEL, ANGLERFISH, SQUID, CUTTLEFISH, OCTOPUS, OYSTER, SHRIMP,
            LOBSTER, BLUE_CRAB, SPIDER_CRAB, SEAHORSE, SUNFISH, PUFFERFISH, JELLYFISH, TRIGGERFISH)),
    /** Battered and deep fried. */
    TEMPURA("Fry", 1.8, 0.25, EnumSet.of(ANCHOVY, SARDINE, SALMON, MACKEREL, SEA_BASS, FLOUNDER,
            TUNA, SWORDFISH, GROUPER, COBIA, BARRACUDA, NEEDLEFISH, EEL, ANGLERFISH, SQUID,
            CUTTLEFISH, OCTOPUS, OYSTER, SHRIMP, LOBSTER, BLUE_CRAB, SPIDER_CRAB, TRIGGERFISH)),
    /** Grilled over charcoal, timed with a sliding marker. */
    GRILL("Grill", 1.6, 0.2, EnumSet.of(ANCHOVY, SARDINE, MACKEREL, SALMON, EEL, SEA_BASS, GROUPER, SQUID,
            OCTOPUS, SHRIMP, LOBSTER, BLUE_CRAB, OYSTER, TUNA, SWORDFISH, TRIGGERFISH));

    /** Price multiplier at 0, 1, 2 and 3 stars. */
    private static final double[] STAR_FACTORS = {0.64, 0.8, 1.0, 1.25};

    private final String dishWord;
    private final double priceFactor;
    private final double prepShare;
    private final Set<FishSpecies> species;

    CookMethod(String dishWord, double priceFactor, double prepShare,
            Set<FishSpecies> species) {
        this.dishWord = dishWord;
        this.priceFactor = priceFactor;
        this.prepShare = prepShare;
        this.species = species;
    }

    /** @return which of the four tabs in the kitchen this is: grilling has the third */
    public int getTab() {
        return this == TEMPURA ? 3 : this == GRILL ? 2 : ordinal();
    }

    /** @return the word after the fish's name on an order, as in "Eel Soup" */
    public String getDishWord() {
        return dishWord;
    }

    /** @return multiplier on the price, higher for a method that takes more work */
    public double getPriceFactor() {
        return priceFactor;
    }

    /**
     * Preparing and cooking are each worth a share of the final score; prices between whole stars
     * are in proportion.
     *
     * @param prepStars how well the fish was prepared, 0 to 3
     * @param cookStars how well it was cooked, 0 to 3
     * @return multiplier on the price of the plate
     */
    public double starFactor(int prepStars, int cookStars) {
        double score = prepShare * prepStars + (1 - prepShare) * cookStars;
        int below = (int) Math.min(score, 2);
        return STAR_FACTORS[below]
                + (STAR_FACTORS[below + 1] - STAR_FACTORS[below]) * (score - below);
    }

    /**
     * @param fish a creature
     * @return true if it can be cooked this way
     */
    public boolean suits(FishSpecies fish) {
        return species.contains(fish);
    }
}
