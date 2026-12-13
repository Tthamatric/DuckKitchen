package duckkitchen.logic.creature;

/** A fish: swims straight and bobs gently up and down. */
public class Fish extends SeaCreature {

    /**
     * @param species what the fish is
     * @param x starting horizontal position
     * @param y starting depth
     */
    public Fish(FishSpecies species, double x, double y) {
        super(species, x, y);
    }

    @Override
    protected void move(double seconds) {
        x += direction * speed() * seconds;
        y += Math.sin(age * 2) * 12 * seconds;
    }
}
