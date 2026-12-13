package duckkitchen.logic.creature;

import duckkitchen.logic.fishing.Solid;

/**
 * A shrimp or crab. It does not hang in open water: it crawls around the rock it lives on, or along
 * the sea floor. A lunging one leaves the rock and then walks back.
 */
public class Crustacean extends SeaCreature {

    private static final double STROLL = 0.6;
    private static final double RETURN_SPEED = 150;
    private static final double LOOK_AHEAD = 20;

    private final double floorY;
    private Solid rock;
    private double along;
    private int walk = 1;
    private double tilt;

    /**
     * @param species what the creature is
     * @param x starting horizontal position
     * @param y depth it walks at
     */
    public Crustacean(FishSpecies species, double x, double y) {
        super(species, x, y);
        this.floorY = y;
    }

    /**
     * Puts the creature on a rock.
     *
     * @param home rock to live on
     * @param start how far along the way around the rock
     * @param way +1 to walk clockwise, -1 the other way
     */
    public void crawlOn(Solid home, double start, int way) {
        rock = home;
        along = start;
        walk = way;
        direction = way;
        double[] point = rock.along(along, offset());
        x = point[0];
        y = point[1];
        tilt = point[2];
    }

    /** Distance from the rock's surface to the creature's middle. */
    private double offset() {
        return getRadius() * HALF_HEIGHT;
    }

    @Override
    protected void move(double seconds) {
        if (rock == null) {
            x += direction * speed() * seconds;
            y = floorY - Math.abs(Math.sin(age * 6)) * 4;
            return;
        }
        if (isLunging()) {
            x += direction * speed() * seconds;
            return;
        }
        along += walk * speed() * (isSprinting() ? 1 : STROLL) * seconds;
        double[] point = rock.along(along, offset());
        double gap = Math.hypot(point[0] - x, point[1] - y);
        double step = (speed() + RETURN_SPEED) * seconds;
        if (gap <= step) {
            x = point[0];
            y = point[1];
        } else {
            x += (point[0] - x) / gap * step;
            y += (point[1] - y) / gap * step;
        }
        tilt = point[2];
        direction = walk;
    }

    @Override
    public void sprint(double distance, double fromX, double fromY, double factor,
            boolean zigzag) {
        super.sprint(distance, fromX, fromY, factor, zigzag);
        if (rock != null) {
            // Run the way around the rock that leads away.
            double[] ahead = rock.along(along + LOOK_AHEAD, offset());
            double[] behind = rock.along(along - LOOK_AHEAD, offset());
            walk = Math.hypot(ahead[0] - fromX, ahead[1] - fromY)
                    >= Math.hypot(behind[0] - fromX, behind[1] - fromY) ? 1 : -1;
            direction = walk;
        }
    }

    @Override
    public boolean isClinging() {
        return rock != null && !isLunging();
    }

    @Override
    public double getTilt() {
        return isClinging() ? tilt : 0;
    }
}
