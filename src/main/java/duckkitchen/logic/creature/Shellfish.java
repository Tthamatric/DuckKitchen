package duckkitchen.logic.creature;

/** A shellfish that stays where it is, sitting on the bottom. */
public class Shellfish extends SeaCreature {

    /**
     * @param species what the creature is
     * @param x horizontal position
     * @param y depth
     */
    public Shellfish(FishSpecies species, double x, double y) {
        super(species, x, y);
    }

    @Override
    protected void move(double seconds) {
        // Stays put.
    }
}
