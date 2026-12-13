package duckkitchen.logic.fishing;

import java.util.Random;

/**
 * A lucky chest that now and then waits in the water. The hook opens it by touching it.
 *
 * @param x where it floats, across
 * @param y where it floats, down
 * @param tier how fine a chest it is
 */
public record Chest(double x, double y, Tier tier) {

    /** Share of dives that have a chest. */
    public static final double CHANCE = 1.0 / 7;

    /** The three chests and how often each turns up, in percent. */
    public enum Tier {
        WOOD(70), SILVER(24), GOLD(6);

        private final int share;

        Tier(int share) {
            this.share = share;
        }

        /** @return percent of chests that are of this kind */
        public int getShare() {
            return share;
        }

        /** @return the least and the most money a chest of this kind can give */
        public int[] worth() {
            int least = Integer.MAX_VALUE;
            int most = 0;
            for (Row row : INSIDE[ordinal()]) {
                least = Math.min(least, row.least());
                most = Math.max(most, row.most());
            }
            return new int[] {least, most};
        }
    }

    /** What can be inside. */
    public enum Loot {
        COINS("Coins"), PEARL("Pearl"), GEM("Gem"), BLACK_PEARL("Black pearl"), CROWN("Crown");

        private final String title;

        Loot(String title) {
            this.title = title;
        }

        /** @return the English name */
        public String getTitle() {
            return title;
        }
    }

    /**
     * @param loot what was inside
     * @param money what it sells for
     */
    public record Prize(Loot loot, int money) {
    }

    /** One line of a chest's table: percent chance, thing, least and most money. */
    private record Row(int share, Loot loot, int least, int most) {
    }

    private static final Row[][] INSIDE = {
        {new Row(70, Loot.COINS, 60, 120), new Row(22, Loot.PEARL, 80, 80),
            new Row(8, Loot.GEM, 150, 150)},
        {new Row(45, Loot.COINS, 200, 350), new Row(25, Loot.PEARL, 80, 80),
            new Row(18, Loot.GEM, 150, 150), new Row(12, Loot.BLACK_PEARL, 300, 300)},
        {new Row(35, Loot.COINS, 600, 900), new Row(20, Loot.GEM, 150, 150),
            new Row(25, Loot.BLACK_PEARL, 300, 300), new Row(20, Loot.CROWN, 700, 700)}};

    /**
     * @param random source of luck
     * @return a tier picked by how often each turns up
     */
    public static Tier rollTier(Random random) {
        int left = random.nextInt(100);
        for (Tier tier : Tier.values()) {
            left -= tier.share;
            if (left < 0) {
                return tier;
            }
        }
        return Tier.WOOD;
    }

    /**
     * @param random source of luck
     * @return what was inside
     */
    public Prize open(Random random) {
        Row[] rows = INSIDE[tier.ordinal()];
        int left = random.nextInt(100);
        int i = 0;
        while (left >= rows[i].share()) {
            left -= rows[i++].share();
        }
        Row row = rows[i];
        // Coins come in whole tens.
        return new Prize(row.loot(),
                row.least() + 10 * random.nextInt((row.most() - row.least()) / 10 + 1));
    }
}
