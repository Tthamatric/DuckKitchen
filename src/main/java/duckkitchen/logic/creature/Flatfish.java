package duckkitchen.logic.creature;

import duckkitchen.logic.fishing.Dive;
import duckkitchen.logic.fishing.Solid;

/** A flatfish: lies flat on the sea floor or on a rock and only shuffles along it. */
public class Flatfish extends SeaCreature {

    /** Distance from the surface to the middle of a lying flatfish, in radii. */
    public static final double LIE_HEIGHT = 0.45;
    private static final double SHUFFLE = 0.5;

    private double left = 0;
    private double right = Dive.WIDTH;
    private double restY;

    /**
     * @param species what it is
     * @param x starting horizontal position
     * @param y depth it lies at
     */
    public Flatfish(FishSpecies species, double x, double y) {
        super(species, x, y);
        this.restY = y;
    }

    /**
     * Keeps the fish on one rock.
     *
     * @param rock rock to lie on
     */
    public void lieOn(Solid rock) {
        left = rock.x();
        right = rock.x() + rock.width();
        restY = rock.y() - getRadius() * LIE_HEIGHT;
        // Spread flatfish over the rock according to where they would have been in the sea.
        x = left + x / Dive.WIDTH * rock.width();
        y = restY;
    }

    @Override
    protected void move(double seconds) {
        x += direction * speed() * (isSprinting() ? 1 : SHUFFLE) * seconds;
        if (x < left) {
            x = left;
            direction = 1;
        } else if (x > right) {
            x = right;
            direction = -1;
        }
        y = restY;
    }

    @Override
    public boolean isClinging() {
        return true;
    }
}
