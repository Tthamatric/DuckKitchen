package duckkitchen.logic.creature;

/** Group of sea creatures. Menus are tied to a category, not to a single species. */
public enum FishCategory {
    SMALL("Small fish", 3, 70, 24),
    MEDIUM("Medium fish", 8, 80, 36),
    SLENDER("Slender fish", 10, 100, 36),
    SQUID_SHELL("Squid and shellfish", 14, 40, 36),
    SHRIMP_CRAB("Shrimp and crab", 16, 45, 34),
    LARGE("Large fish", 30, 60, 55);

    private final String name;
    private final int health;
    private final double speed;
    private final double radius;

    FishCategory(String name, int health, double speed, double radius) {
        this.name = name;
        this.health = health;
        this.speed = speed;
        this.radius = radius;
    }

    /** @return the display name */
    public String getName() {
        return name;
    }

    /** @return health of a creature of this group; a hit takes away the hook's damage */
    public int getHealth() {
        return health;
    }

    /** @return swimming speed in pixels per second */
    public double getSpeed() {
        return speed;
    }

    /** @return collision radius in pixels */
    public double getRadius() {
        return radius;
    }
}
