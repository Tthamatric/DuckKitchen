package duckkitchen.logic.creature;

import duckkitchen.logic.temperament.TemperamentKind;

/** Every species that can be caught. Names stay in English in both game languages. */
public enum FishSpecies {
    ANCHOVY("Anchovy", FishCategory.SMALL, TemperamentKind.SCHOOLING),
    SARDINE("Sardine", FishCategory.SMALL, TemperamentKind.SCHOOLING),
    CLOWNFISH("Clownfish", FishCategory.SMALL, TemperamentKind.PANICKY),
    SALMON("Salmon", FishCategory.MEDIUM, TemperamentKind.PANICKY),
    MACKEREL("Mackerel", FishCategory.MEDIUM, TemperamentKind.CALM),
    PUFFERFISH("Pufferfish", FishCategory.MEDIUM, TemperamentKind.PUFFER),
    SEA_BASS("Sea Bass", FishCategory.MEDIUM, TemperamentKind.SKITTISH),
    EEL("Eel", FishCategory.SLENDER, TemperamentKind.SKITTISH),
    BARRACUDA("Barracuda", FishCategory.SLENDER, TemperamentKind.BITER_SNAP),
    NEEDLEFISH("Needlefish", FishCategory.SLENDER, TemperamentKind.BITER_DRAG),
    SQUID("Squid", FishCategory.SQUID_SHELL, TemperamentKind.INKER),
    OCTOPUS("Octopus", FishCategory.SQUID_SHELL, TemperamentKind.SKITTISH_MANY),
    OYSTER("Oyster", FishCategory.SQUID_SHELL, TemperamentKind.CLAMSHELL),
    CUTTLEFISH("Cuttlefish", FishCategory.SQUID_SHELL, TemperamentKind.INKER),
    SHRIMP("Shrimp", FishCategory.SHRIMP_CRAB, TemperamentKind.HIDER),
    LOBSTER("Lobster", FishCategory.SHRIMP_CRAB, TemperamentKind.CALM, 1.4),
    BLUE_CRAB("Blue Crab", FishCategory.SHRIMP_CRAB, TemperamentKind.BITER_SHORTEN),
    TUNA("Tuna", FishCategory.LARGE, TemperamentKind.SKITTISH_MANY),
    SWORDFISH("Swordfish", FishCategory.LARGE, TemperamentKind.CHARGER),
    GROUPER("Grouper", FishCategory.LARGE, TemperamentKind.CALM, 1.2),
    COBIA("Cobia", FishCategory.LARGE, TemperamentKind.PANICKY, 1.3),
    SEAHORSE("Seahorse", FishCategory.SMALL, TemperamentKind.HIDER),
    FLOUNDER("Flounder", FishCategory.MEDIUM, TemperamentKind.HIDER),
    JELLYFISH("Jellyfish", FishCategory.MEDIUM, TemperamentKind.CALM, 1.1),
    LIONFISH("Lionfish", FishCategory.MEDIUM, TemperamentKind.CHARGER, 1.5),
    NAUTILUS("Nautilus", FishCategory.SQUID_SHELL, TemperamentKind.CLAMSHELL),
    SEA_URCHIN("Sea Urchin", FishCategory.SQUID_SHELL, TemperamentKind.CLAMSHELL),
    SPIDER_CRAB("Spider Crab", FishCategory.SHRIMP_CRAB,
            TemperamentKind.SKITTISH_MANY),
    SUNFISH("Sunfish", FishCategory.LARGE, TemperamentKind.CALM, 1.3),
    MANTA_RAY("Manta Ray", FishCategory.LARGE, TemperamentKind.SKITTISH),
    ANGLERFISH("Anglerfish", FishCategory.LARGE, TemperamentKind.BITER_DRAG, 1.8),
    TRIGGERFISH("Triggerfish", FishCategory.MEDIUM, TemperamentKind.CHARGER, 0.8);

    private final String displayName;
    private final FishCategory category;
    private final TemperamentKind temperament;
    private final double priceFactor;

    FishSpecies(String displayName, FishCategory category,
            TemperamentKind temperament) {
        this(displayName, category, temperament, temperament.getPriceFactor());
    }

    FishSpecies(String displayName, FishCategory category,
            TemperamentKind temperament, double priceFactor) {
        this.priceFactor = priceFactor;
        this.temperament = temperament;
        this.displayName = displayName;
        this.category = category;
    }

    /** @return the English name */
    public String getDisplayName() {
        return displayName;
    }

    /** @return the group this species belongs to */
    public FishCategory getCategory() {
        return category;
    }

    /** @return how this species reacts to the hook */
    public TemperamentKind getTemperament() {
        return temperament;
    }

    /** @return multiplier on the category's base dish price, from how hard the species is to catch */
    public double getPriceFactor() {
        return priceFactor;
    }
}
