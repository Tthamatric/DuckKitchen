package duckkitchen.logic.creature;

import duckkitchen.logic.temperament.HookEffect;
import duckkitchen.logic.temperament.Schooling;
import duckkitchen.logic.temperament.Temperament;

/**
 * A creature swimming during a dive. Subclasses decide how it moves; health and wall bouncing are
 * the same for all of them.
 */
public abstract class SeaCreature {

    /** Share of creatures wearing the common skin, then the uncommon one; the rest are rare. */
    private static final double COMMON_SHARE = 0.6;
    private static final double UNCOMMON_SHARE = 0.9;

    /** Half the width of a creature's body, in radii; rocks and the hook's mouth use it. */
    public static final double HALF_WIDTH = 1.2;
    /** Half the height of a creature's body, in radii. */
    public static final double HALF_HEIGHT = 0.7;

    private final FishSpecies species;
    private int health;
    private int lastDamage = 1;
    private int skin;

    /** Horizontal position in pixels. */
    protected double x;
    /** Vertical position (depth) in pixels. */
    protected double y;
    /** +1 when swimming right, -1 when swimming left. */
    public int direction = 1;
    private double liveliness = 1;
    /** Seconds this creature has been swimming. */
    protected double age;

    private static final double FLEE_CLIMB = 0.35;
    private static final double ZIGZAG_SPEED = 140;
    private static final double ZIGZAG_RATE = 18;
    private static final double PUFF_SCALE = 1.8;

    private Temperament temperament;
    private double sprintLeft;
    private double sprintFactor = 5;
    private double sprintClimb;
    private double climbGain = FLEE_CLIMB;
    private boolean erratic;
    private double windupLeft;
    private double pendingRun;
    private double pendingX;
    private double pendingY;
    private double pendingFactor;
    private boolean pendingToward;
    private boolean lunging;
    private double inflatedUntil;

    /**
     * @param species what the creature is
     * @param x starting horizontal position
     * @param y starting depth
     */
    protected SeaCreature(FishSpecies species, double x, double y) {
        this.species = species;
        this.health = species.getCategory().getHealth();
        this.x = x;
        this.y = y;
        this.temperament = species.getTemperament().create();
        if (temperament instanceof Schooling school) {
            school.add(this);
        }
    }

    /**
     * Picks a skin: 60% common (0), 30% uncommon (1), 10% rare (2).
     *
     * @param roll a random number from 0 up to but not including 1
     * @return the skin number
     */
    public static int rollSkin(double roll) {
        if (roll < COMMON_SHARE) {
            return 0;
        }
        return roll < UNCOMMON_SHARE ? 1 : 2;
    }

    /** @return which look this creature wears; only changes the picture */
    public int getSkin() {
        return skin;
    }

    /** @param skin which look this creature wears */
    public void setSkin(int skin) {
        this.skin = skin;
    }

    /**
     * Creates the subclass that matches the species.
     *
     * @param species what to create
     * @param x starting horizontal position
     * @param y starting depth
     * @return a new creature
     */
    public static SeaCreature create(FishSpecies species, double x, double y) {
        if (species == FishSpecies.OYSTER || species == FishSpecies.SEA_URCHIN) {
            return new Shellfish(species, x, y);
        }
        if (species == FishSpecies.FLOUNDER) {
            return new Flatfish(species, x, y);
        }
        return switch (species.getCategory()) {
            case SQUID_SHELL -> new Squid(species, x, y);
            case SHRIMP_CRAB -> new Crustacean(species, x, y);
            default -> new Fish(species, x, y);
        };
    }

    /**
     * Moves the creature and turns it around at the sides of the water.
     *
     * @param seconds time since the last frame
     * @param width width of the water in pixels
     */
    public final void update(double seconds, double width) {
        age += seconds;
        if (windupLeft > 0) {
            windupLeft -= seconds;
            if (windupLeft <= 0) {
                if (pendingToward) {
                    dash(pendingX, pendingY, pendingRun, pendingFactor);
                } else {
                    sprint(pendingRun, pendingX, pendingY, pendingFactor, false);
                }
            }
        } else if (!temperament.isStill(this)) {
            move(seconds);
            if (sprintLeft > 0) {
                double speed = speed();
                sprintLeft -= speed * seconds;
                if (!isClinging()) {
                    y += sprintClimb * speed * climbGain * seconds;
                }
                if (erratic) {
                    y += Math.cos(age * ZIGZAG_RATE) * ZIGZAG_SPEED * seconds;
                }
            }
        }
        double radius = getRadius();
        if (x < radius) {
            x = radius;
            direction = 1;
        } else if (x > width - radius) {
            x = width - radius;
            direction = -1;
        }
    }

    /**
     * Moves the creature in its own way.
     *
     * @param seconds time since the last frame
     */
    protected abstract void move(double seconds);

    /** @param factor how much faster it swims than usual, 1 for normal */
    public void setLiveliness(double factor) {
        this.liveliness = factor;
    }

    /** @return horizontal speed now, much higher while sprinting */
    protected final double speed() {
        double base = species.getCategory().getSpeed() * liveliness;
        return sprintLeft > 0 ? base * sprintFactor : base;
    }

    /**
     * Runs away from a point at five times the swimming speed.
     *
     * @param distance how far to run, in pixels
     * @param fromX horizontal position to run away from
     * @param fromY depth to run away from
     */
    public void sprint(double distance, double fromX, double fromY) {
        sprint(distance, fromX, fromY, 5, false);
    }

    /**
     * Runs away from a point.
     *
     * @param distance how far to run, in pixels
     * @param fromX horizontal position to run away from
     * @param fromY depth to run away from
     * @param factor how many times faster than swimming
     * @param zigzag true to wobble up and down while running
     */
    public void sprint(double distance, double fromX, double fromY, double factor,
            boolean zigzag) {
        sprintLeft = Math.max(sprintLeft, distance);
        sprintFactor = factor;
        erratic = zigzag;
        lunging = false;
        climbGain = FLEE_CLIMB;
        direction = x >= fromX ? 1 : -1;
        sprintClimb = Math.clamp((y - fromY) / Math.max(Math.hypot(x - fromX, y - fromY), 1),
                -1, 1);
    }

    /**
     * Charges at a point in a straight line.
     *
     * @param targetX horizontal position to charge at
     * @param targetY depth to charge at
     * @param distance how far to run, in pixels
     * @param factor how many times faster than swimming
     */
    public void dash(double targetX, double targetY, double distance, double factor) {
        sprintLeft = distance;
        sprintFactor = factor;
        erratic = false;
        lunging = true;
        climbGain = 1;
        direction = targetX >= x ? 1 : -1;
        sprintClimb = Math.clamp((targetY - y) / Math.max(Math.abs(targetX - x), 40), -2, 2);
    }

    /** @return true while the creature charges at a point */
    protected final boolean isLunging() {
        return lunging && sprintLeft > 0;
    }

    /** @return true while the creature holds on to a rock, so rocks do not push it */
    public boolean isClinging() {
        return false;
    }

    /** @return how far the creature is turned to follow a surface, in degrees */
    public double getTilt() {
        return 0;
    }

    /**
     * Drags the creature along with the hook it holds in its mouth.
     *
     * @param hookX horizontal position of the hook
     * @param hookY depth of the hook
     * @param way +1 if the hook moves right, -1 if left
     */
    public void carry(double hookX, double hookY, int way) {
        sprintLeft = 0;
        windupLeft = 0;
        direction = way;
        x = hookX - way * getRadius() * HALF_WIDTH;
        y = hookY;
    }

    /**
     * Freezes for a moment, then runs. The pause warns the player.
     *
     * @param windup seconds to freeze
     * @param distance how far to run afterwards, in pixels
     * @param pointX horizontal position to run from, or at
     * @param pointY depth to run from, or at
     * @param factor how many times faster than swimming
     * @param toward true to charge at the point, false to run away from it
     */
    public void alert(double windup, double distance, double pointX, double pointY, double factor,
            boolean toward) {
        windupLeft = windup;
        pendingRun = distance;
        pendingX = pointX;
        pendingY = pointY;
        pendingFactor = factor;
        pendingToward = toward;
        direction = pointX >= x ? 1 : -1;
    }

    /** @return true while the creature is running */
    public boolean isSprinting() {
        return sprintLeft > 0;
    }

    /** @return true while the creature aims at a point it is about to charge at */
    public boolean isAiming() {
        return windupLeft > 0 && pendingToward;
    }

    /** @return horizontal position of the point the creature aims at */
    public double getAimX() {
        return pendingX;
    }

    /** @return depth of the point the creature aims at */
    public double getAimY() {
        return pendingY;
    }

    /** @return true while the creature runs in a wild zigzag */
    public boolean isZigzagging() {
        return sprintLeft > 0 && erratic;
    }

    /** @return true while the creature is frozen, about to run */
    public boolean isAlerted() {
        return windupLeft > 0;
    }

    /**
     * Swells up for a while.
     *
     * @param seconds how long to stay puffed
     */
    public void inflate(double seconds) {
        inflatedUntil = age + seconds;
    }

    /** @return true while puffed up */
    public boolean isInflated() {
        return age < inflatedUntil;
    }

    /** @return true while the creature cannot be hurt and pushes the hook away */
    public boolean isGuarded() {
        return temperament.guards(this);
    }

    /** @return true if the creature can hurt the hook */
    public boolean hurtsHook() {
        return temperament.hurtsHook();
    }

    /** @return true while the creature hides and cannot be hit */
    public boolean isHidden() {
        return temperament.isHidden(this);
    }

    /** @return seconds since the creature started swimming */
    public double getAge() {
        return age;
    }

    /**
     * Lets the creature react to the hook, once a frame.
     *
     * @param hookX horizontal position of the hook
     * @param hookY depth of the hook
     */
    public void watch(double hookX, double hookY) {
        temperament.watch(this, hookX, hookY);
    }

    /**
     * Tells the creature it was hit and survived.
     *
     * @param hookX horizontal position of the hook
     * @param hookY depth of the hook
     * @return what happens to the hook or the dive
     */
    public HookEffect provoked(double hookX, double hookY) {
        return temperament.onHit(this, hookX, hookY);
    }

    /** @param temperament how the creature reacts to the hook from now on */
    public void setTemperament(Temperament temperament) {
        this.temperament = temperament;
    }

    /** @return how the creature reacts to the hook */
    public Temperament getTemperament() {
        return temperament;
    }

    /**
     * Moves the creature out of a rock. Hitting a rock from the side turns it around.
     *
     * @param dx horizontal push
     * @param dy vertical push
     */
    public void nudge(double dx, double dy) {
        x += dx;
        y += dy;
        if (dx != 0) {
            direction = dx > 0 ? 1 : -1;
        }
    }

    /**
     * Keeps the creature between two depths.
     *
     * @param top shallowest depth allowed
     * @param bottom deepest depth allowed
     */
    public void confine(double top, double bottom) {
        y = Math.clamp(y, top, bottom);
    }

    /** Removes one point of health. */
    public void takeHit() {
        takeHit(1);
    }

    /**
     * Removes health.
     *
     * @param damage points the hook takes away
     */
    public void takeHit(int damage) {
        health = Math.max(0, health - damage);
        lastDamage = damage;
    }

    /** @return true when one more hit like the last would catch the creature */
    public boolean isNearlyDefeated() {
        return health <= lastDamage;
    }

    /**
     * Knocks the creature away, used when the hook rams it.
     *
     * @param fromX horizontal position of the hook
     */
    public void knockAwayFrom(double fromX) {
        direction = x >= fromX ? 1 : -1;
        x += direction * 24;
    }

    /** @return true when the creature has no health left */
    public boolean isDefeated() {
        return health == 0;
    }

    /** @return remaining health */
    public int getHealth() {
        return health;
    }

    /** @return what the creature is */
    public FishSpecies getSpecies() {
        return species;
    }

    /** @return horizontal position */
    public double getX() {
        return x;
    }

    /** @return depth */
    public double getY() {
        return y;
    }

    /** @return +1 when swimming right, -1 when swimming left */
    public int getDirection() {
        return direction;
    }

    /** @return collision radius */
    public double getRadius() {
        return species.getCategory().getRadius() * (isInflated() ? PUFF_SCALE : 1);
    }
}
