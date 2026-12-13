package duckkitchen.logic.game;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.fishing.Catch;
import duckkitchen.logic.fishing.Chest;
import java.util.EnumMap;
import java.util.Map;

/** What the player has caught so far: how many of each species and which looks. */
public class FishLog {

    private static final String CHEST = "CHEST_";

    private final Map<FishSpecies, Integer> counts = new EnumMap<>(FishSpecies.class);
    private final Map<FishSpecies, Integer> looks = new EnumMap<>(FishSpecies.class);
    private final Map<Chest.Tier, Integer> chests = new EnumMap<>(Chest.Tier.class);

    /** @param tier the kind of chest that was just opened */
    public void recordChest(Chest.Tier tier) {
        chests.merge(tier, 1, Integer::sum);
    }

    /**
     * @param tier kind of chest
     * @return how many of that kind have been opened
     */
    public int chestCount(Chest.Tier tier) {
        return chests.getOrDefault(tier, 0);
    }

    /** @param fish a creature that was just caught */
    public void record(Catch fish) {
        counts.merge(fish.species(), 1, Integer::sum);
        looks.merge(fish.species(), 1 << fish.skin(), (old, added) -> old | added);
    }

    /**
     * @param species what to look up
     * @return how many have been caught
     */
    public int count(FishSpecies species) {
        return counts.getOrDefault(species, 0);
    }

    /**
     * @param species what to look up
     * @param skin which look
     * @return true if one with that look has been caught
     */
    public boolean hasSeen(FishSpecies species, int skin) {
        return (looks.getOrDefault(species, 0) & 1 << skin) != 0;
    }

    /** @return how many species have been caught at least once */
    public int speciesFound() {
        return counts.size();
    }

    /** @return the log as one line of text, for the save file */
    public String encode() {
        StringBuilder text = new StringBuilder();
        counts.forEach((species, count) -> text.append(species.name()).append(':').append(count)
                .append(':').append(looks.get(species)).append(';'));
        chests.forEach((tier, count) -> text.append(CHEST).append(tier.name()).append(':')
                .append(count).append(":0;"));
        return text.toString();
    }

    /**
     * Brings back a saved log. Damaged or unknown entries are skipped.
     *
     * @param text what {@link #encode()} returned
     */
    public void load(String text) {
        counts.clear();
        looks.clear();
        chests.clear();
        for (String entry : text.split(";")) {
            String[] parts = entry.split(":");
            if (parts.length != 3) {
                continue;
            }
            try {
                if (parts[0].startsWith(CHEST)) {
                    chests.put(Chest.Tier.valueOf(parts[0].substring(CHEST.length())),
                            Integer.parseInt(parts[1]));
                    continue;
                }
                FishSpecies species = FishSpecies.valueOf(parts[0]);
                int count = Integer.parseInt(parts[1]);
                int look = Integer.parseInt(parts[2]);
                counts.put(species, count);
                looks.put(species, look);
            } catch (IllegalArgumentException damaged) {
                continue;
            }
        }
    }
}
