package duckkitchen.logic.prep;

import duckkitchen.logic.creature.FishSpecies;
import java.util.EnumSet;
import java.util.Set;

/** One job on the cutting board, done with its own tool. */
public enum PrepStep {
    /** Scrape the scales off. */
    SCALE("Scaler"),
    /** Cut off the parts that are not eaten. */
    TRIM("Knife"),
    /** Pull out parasites and pin bones. */
    PICK("Tweezers"),
    /** Snip spines, open shells or take out the beak. */
    CUT("Shears"),
    /** Draw out ink or venom without bursting the sac. */
    SQUEEZE("Extractor");

    private final String tool;

    PrepStep(String tool) {
        this.tool = tool;
    }

    /** @return the name of the tool */
    public String getTool() {
        return tool;
    }

    /**
     * What has to be done to a creature. Only creatures with scales are scaled.
     *
     * @param species what lies on the board
     * @return the jobs, in no particular order
     */
    public static Set<PrepStep> stepsFor(FishSpecies species) {
        return switch (species) {
            case ANCHOVY, SARDINE, CLOWNFISH, FLOUNDER -> EnumSet.of(SCALE, TRIM);
            case SALMON, SEA_BASS, BARRACUDA, NEEDLEFISH, GROUPER, TRIGGERFISH ->
                    EnumSet.of(SCALE, TRIM, PICK);
            case LIONFISH -> EnumSet.of(CUT, SCALE, TRIM);
            case MACKEREL, EEL, TUNA, SWORDFISH, COBIA, SUNFISH, ANGLERFISH ->
                    EnumSet.of(TRIM, PICK);
            case SEAHORSE, MANTA_RAY -> EnumSet.of(TRIM);
            case PUFFERFISH -> EnumSet.of(CUT, SQUEEZE, TRIM);
            // Its sting is in the tentacles, which go with the trim.
            case JELLYFISH -> EnumSet.of(TRIM);
            // Head and tentacles are eaten, so squid are opened, not trimmed.
            case SQUID, CUTTLEFISH -> EnumSet.of(SQUEEZE, CUT, PICK);
            case OCTOPUS -> EnumSet.of(SQUEEZE, CUT);
            case SEA_URCHIN -> EnumSet.of(CUT);
            case NAUTILUS -> EnumSet.of(CUT);
            case LOBSTER -> EnumSet.of(CUT, TRIM, PICK);
            // Claws and legs are eaten: the shell comes off and the gills are pulled out.
            case OYSTER, SHRIMP, BLUE_CRAB, SPIDER_CRAB -> EnumSet.of(CUT, PICK);
        };
    }

    /**
     * Some jobs cannot start before another one is done: there is nothing to pull out of a
     * closed shell, and venomous spines go before the knife.
     *
     * @param species what lies on the board
     * @param step a job
     * @return the job that has to come first, or null if this one can start at once
     */
    public static PrepStep firstFor(FishSpecies species, PrepStep step) {
        boolean waits = switch (species) {
            case SQUID, CUTTLEFISH, SHRIMP, LOBSTER, BLUE_CRAB, SPIDER_CRAB, OYSTER ->
                    step == PICK || step == SQUEEZE;
            case PUFFERFISH, LIONFISH -> step == TRIM;
            default -> false;
        };
        return waits ? CUT : null;
    }

    /**
     * @param species what lies on the board
     * @return how many things the tweezers have to pull out of it
     */
    public static int picksFor(FishSpecies species) {
        return switch (species) {
            case SHRIMP, LOBSTER, SQUID, CUTTLEFISH -> 1;
            case BLUE_CRAB, SPIDER_CRAB -> 2;
            case SUNFISH, SWORDFISH, ANGLERFISH -> 4;
            case SALMON, MACKEREL, COBIA, GROUPER, OYSTER -> 3;
            default -> stepsFor(species).contains(PICK) ? 2 : 0;
        };
    }

}
