package duckkitchen.logic.fishing;

import duckkitchen.logic.creature.FishSpecies;

/**
 * A creature in the bucket, remembered with the look it had in the water.
 *
 * @param species what it is
 * @param skin which of its three looks it wears
 */
public record Catch(FishSpecies species, int skin) {
}
