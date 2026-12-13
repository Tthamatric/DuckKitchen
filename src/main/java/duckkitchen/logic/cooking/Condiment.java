package duckkitchen.logic.cooking;

import duckkitchen.logic.creature.FishSpecies;

/** What goes with a plate of sashimi, added last. */
public enum Condiment {
    SOY("Soy", "soy sauce"),
    SEAFOOD("Seafood", "seafood dip"),
    PONZU("Ponzu", "ponzu"),
    LEMON("Lemon", "lemon");

    private final String label;
    private final String words;

    Condiment(String label, String words) {
        this.label = label;
        this.words = words;
    }

    /** @return the name on its tab */
    public String getLabel() {
        return label;
    }

    /** @return the name inside a sentence */
    public String getWords() {
        return words;
    }

    /**
     * @param species a creature served raw
     * @return what is eaten with it
     */
    public static Condiment of(FishSpecies species) {
        return switch (species) {
            case SHRIMP, SQUID, CUTTLEFISH, LOBSTER -> SEAFOOD;
            case FLOUNDER, SEA_BASS, GROUPER, PUFFERFISH, ANGLERFISH -> PONZU;
            case OYSTER, SEA_URCHIN -> LEMON;
            default -> SOY;
        };
    }
}
