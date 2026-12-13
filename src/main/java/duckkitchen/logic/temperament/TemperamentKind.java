package duckkitchen.logic.temperament;

/**
 * The temperaments in the game and what a dish made from such a fish is worth compared with the
 * category's base price: harder to catch means more money.
 */
public enum TemperamentKind {
    /** Never runs. */
    CALM(1.0),
    /** Runs when hit. */
    PANICKY(1.2),
    /** Runs once from the hook. */
    SKITTISH(1.4),
    /** Runs from the hook twice. */
    SKITTISH_MANY(1.8),
    /** Swims in a school that scatters together; plentiful, so a little cheaper. */
    SCHOOLING(0.9),
    /** Aims, then lunges and drags the hook away. */
    BITER_DRAG(1.3),
    /** Aims, then lunges and shortens the line. */
    BITER_SHORTEN(1.3),
    /** Aims, then lunges and bites through the line. */
    BITER_SNAP(1.5),
    /** Hides in the seaweed until the hook is close. */
    HIDER(1.3),
    /** Puffs up and cannot be hurt for a while. */
    PUFFER(1.5),
    /** Squirts ink. */
    INKER(1.3),
    /** Only open to attack now and then. */
    CLAMSHELL(1.5),
    /** Charges at the hook. */
    CHARGER(1.6);

    private final double priceFactor;

    TemperamentKind(double priceFactor) {
        this.priceFactor = priceFactor;
    }

    /** @return multiplier on the category's base price */
    public double getPriceFactor() {
        return priceFactor;
    }

    /** @return a new temperament of this kind (a school has no members yet) */
    public Temperament create() {
        return switch (this) {
            case CALM -> new Calm();
            case PANICKY -> new Panicky();
            case SKITTISH -> new Skittish(1);
            case SKITTISH_MANY -> new Skittish(2);
            case SCHOOLING -> new Schooling();
            case BITER_DRAG -> new Ambusher(HookEffect.DRAG, 220, 1.0, 280, 4);
            case BITER_SHORTEN -> new Ambusher(HookEffect.SHORTEN, 200, 1.0, 260, 6);
            case BITER_SNAP -> new Ambusher(HookEffect.SNAP, 240, 1.0, 300, 4);
            case HIDER -> new Hider();
            case PUFFER -> new Puffer();
            case INKER -> new Inker();
            case CLAMSHELL -> new Clamshell();
            case CHARGER -> new Ambusher(HookEffect.SHOVE, 280, 1.0, 320, 5);
        };
    }
}
