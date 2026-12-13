package duckkitchen.logic.fishing;

/** One thing the player can improve at the tackle shop, each with its own levels and prices. */
public enum Upgrade {
    /** Health a hit takes away. */
    HOOK("Hook", "Damage per hit",
            new int[] {250, 400, 600, 900, 1250, 1600, 2200, 2800, 3500},
            3, 4, 5, 6, 8, 9, 11, 13, 15, 18),
    /** How fast the hook turns, times the plain turn rate. */
    ROD("Rod", "Turning speed",
            new int[] {200, 250, 350, 500, 600, 850, 1100, 1450, 1900},
            0.85, 0.92, 1.0, 1.08, 1.16, 1.25, 1.34, 1.44, 1.56, 1.7),
    /** Metres of line. The first three levels stop short of the sea floor at 75 m. */
    CABLE("Cable", "Length of the line",
            new int[] {300, 500, 800, 1100, 1500, 2100, 2750, 3500, 4250},
            45, 55, 65, 80, 95, 115, 130, 150, 170, 200),
    /** How many fish fit in the fish box. */
    BOX("Fish box", "Fish it holds",
            new int[] {200, 350, 500, 600, 850, 1150, 1500, 2000, 2500},
            4, 5, 6, 7, 8, 9, 10, 11, 12, 14),
    /** Chairs at the bar, so more customers can wait at once. */
    SEATS("Seats", "Chairs at the bar",
            new int[] {600, 900, 1300, 1800, 2250},
            3, 4, 5, 6, 7, 8);

    private final String title;
    private final String effect;
    private final int[] prices;
    private final double[] values;

    Upgrade(String title, String effect, int[] prices, double... values) {
        this.title = title;
        this.effect = effect;
        this.prices = prices;
        this.values = values;
    }

    /** @return the name on the shop card */
    public String getTitle() {
        return title;
    }

    /** @return what the upgrade improves */
    public String getEffect() {
        return effect;
    }

    /** @return the highest level this one goes to */
    public int getMaxLevel() {
        return values.length;
    }

    /**
     * @param level level from 1 to {@link #getMaxLevel()}
     * @return how strong the kit is at that level
     */
    public double value(int level) {
        return values[level - 1];
    }

    /**
     * @param level level the player has, below {@link #getMaxLevel()}
     * @return price of the next level
     */
    public int price(int level) {
        return prices[level - 1];
    }
}
