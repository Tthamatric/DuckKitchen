package duckkitchen.logic.creature;

/** A squid or shellfish: jets forward in short bursts, then drifts and sinks. */
public class Squid extends SeaCreature {

    private static final double CYCLE_SECONDS = 2;
    private static final double BURST_SECONDS = 0.5;

    /**
     * @param species what the creature is
     * @param x starting horizontal position
     * @param y starting depth
     */
    public Squid(FishSpecies species, double x, double y) {
        super(species, x, y);
    }

    @Override
    protected void move(double seconds) {
        boolean bursting = age % CYCLE_SECONDS < BURST_SECONDS;
        x += direction * speed() * (isSprinting() ? 1 : bursting ? 3.5 : 0.4) * seconds;
        y += (bursting ? -45 : 15) * seconds;
    }
}
