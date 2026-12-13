package duckkitchen.logic.customer;

import duckkitchen.logic.cooking.CookMethod;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishCategory;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.fishing.Dive;
import duckkitchen.logic.fishing.Gear;
import duckkitchen.logic.fishing.Upgrade;
import duckkitchen.logic.game.GameClock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/** The counter where customers sit and wait. */
public class Bar {

    /** Guests come this far apart at least, and at most {@link #LONGEST_GAP}, in seconds. */
    static final double SHORTEST_GAP = 8;
    /** Longest wait for the next guest, in seconds. */
    static final double LONGEST_GAP = 20;

    /** Share of orders that are soup on a dry day. */
    public static final double SOUP_SHARE_DRY = 0.35;
    /** Share of orders that are soup while it rains. */
    public static final double SOUP_SHARE_RAIN = 0.7;

    private static final FishCategory[] KINDS = {FishCategory.SMALL, FishCategory.MEDIUM,
        FishCategory.SLENDER, FishCategory.SQUID_SHELL, FishCategory.SHRIMP_CRAB,
        FishCategory.LARGE};
    /** Percent of orders for each of {@link #KINDS}, day 1 first; the last row holds from then on. */
    private static final int[][] FISH_SHARE = {
        {80, 20, 0, 0, 0, 0}, {70, 25, 5, 0, 0, 0}, {60, 28, 12, 0, 0, 0},
        {50, 28, 12, 10, 0, 0}, {42, 28, 12, 12, 6, 0}, {36, 28, 12, 12, 8, 4},
        {32, 26, 12, 14, 10, 6}, {28, 26, 12, 14, 12, 8}, {25, 25, 12, 14, 14, 10}};
    /** Percent of dry-day orders that are sashimi; what soup leaves over is tempura. */
    private static final int[] SASHIMI_SHARE = {50, 50, 45, 40, 40, 35, 35, 30, 30};
    /** Percent of orders that ask for a fish already waiting in the kitchen or the bucket. */
    private static final int[] STOCK_SHARE = {0, 0, 0, 0, 20, 25, 30, 35, 40};

    /** A fish with a single dish counts this many times over, or it is hardly ever ordered. */
    private static final int ONLY_DISH_WEIGHT = 5;

    /** Most chairs the counter has room for. */
    private static final int MOST_SEATS = 8;

    private final Customer[] seats;
    private int open;
    private final Random random;
    private final Gear gear;
    private boolean raining;
    private double nextArrival = 1;
    private double lastSeen;
    private Supplier<List<FishSpecies>> stock = List::of;

    /**
     * A counter for a player with the starting kit.
     *
     * @param seatCount number of seats
     * @param random source of customers and orders
     */
    public Bar(int seatCount, Random random) {
        this(seatCount, random, new Gear());
    }

    /**
     * @param seatCount number of seats
     * @param random source of customers and orders
     * @param gear the player's kit, which decides what customers may ask for
     */
    public Bar(int seatCount, Random random, Gear gear) {
        this.gear = gear;
        this.seats = new Customer[Math.max(seatCount, MOST_SEATS)];
        this.open = seatCount;
        this.random = random;
    }

    /**
     * Same as {@link #update(double, boolean)} on a dry day.
     *
     * @param now current game time in seconds
     */
    public void update(double now) {
        update(now, false);
    }

    /**
     * Removes customers who waited too long and seats a new one when it is time. A chair that has
     * just been left stays empty for a while.
     *
     * @param now current game time in seconds
     * @param raining true while it rains, when customers ask for soup more often
     */
    public void update(double now, boolean raining) {
        this.raining = raining;
        lastSeen = now;
        for (int i = 0; i < seats.length; i++) {
            if (seats[i] != null && seats[i].order().isExpired(now)) {
                leave(i);
            }
        }
        if (now >= nextArrival) {
            seatNewCustomer(now);
            nextArrival = now + gap();
        }
    }

    private double gap() {
        return SHORTEST_GAP + random.nextDouble() * (LONGEST_GAP - SHORTEST_GAP);
    }

    private void seatNewCustomer(double now) {
        List<CustomerKind> absent = new ArrayList<>(Arrays.asList(CustomerKind.values()));
        for (Customer customer : seats) {
            if (customer != null) {
                absent.remove(customer.kind());
            }
        }
        for (int i = 0; i < open; i++) {
            if (seats[i] == null) {
                CustomerKind kind = absent.get(random.nextInt(absent.size()));
                int look = random.nextInt(Customer.LOOKS);
                Recipe recipe = pickRecipe((int) (now / GameClock.DAY_SECONDS) + 1);
                seats[i] = new Customer(kind, look, new Order(recipe),
                        random.nextInt(Customer.TALKS));
                return;
            }
        }
    }

    /** @param stock tells which fish the player has caught and not yet cooked */
    public void setStock(Supplier<List<FishSpecies>> stock) {
        this.stock = stock;
    }

    private Recipe pickRecipe(int day) {
        int row = Math.clamp(day, 1, FISH_SHARE.length) - 1;
        List<FishSpecies> have = stock.get();
        List<Recipe> pool;
        if (!have.isEmpty() && random.nextInt(100) < STOCK_SHARE[row]) {
            FishSpecies fish = have.get(random.nextInt(have.size()));
            pool = Recipe.MENU.stream().filter(dish -> dish.species() == fish).toList();
        } else {
            FishCategory kind = pickKind(row);
            pool = Recipe.MENU.stream()
                    .filter(dish -> dish.species().getCategory() == kind).toList();
        }
        // In rain a hot soup is asked for more often.
        double soup = raining ? SOUP_SHARE_RAIN : SOUP_SHARE_DRY;
        double sashimi = (1 - soup) * SASHIMI_SHARE[row] / 100 / (1 - SOUP_SHARE_DRY);
        double roll = random.nextDouble();
        CookMethod way = roll < soup ? CookMethod.BOIL
                : roll < soup + sashimi ? CookMethod.SASHIMI
                : random.nextBoolean() ? CookMethod.TEMPURA : CookMethod.GRILL;
        List<Recipe> wanted = pool.stream().filter(dish -> dish.method() == way).toList();
        List<Recipe> from = wanted.isEmpty() ? pool : wanted;
        List<Recipe> weighted = from.stream()
                .flatMap(dish -> Collections.nCopies(weight(dish), dish).stream()).toList();
        return weighted.get(random.nextInt(weighted.size()));
    }

    private static int weight(Recipe dish) {
        long dishes = Recipe.MENU.stream().filter(other -> other.species() == dish.species()).count();
        return dishes == 1 ? ONLY_DISH_WEIGHT : 1;
    }

    /** Picks a kind of fish by the day's shares, leaving out what the cable cannot reach. */
    private FishCategory pickKind(int row) {
        int[] share = new int[KINDS.length];
        for (int i = 0; i < KINDS.length; i++) {
            // Nobody asks for a fish the line cannot get down to.
            boolean reach = Dive.reaches(KINDS[i], gear.value(Upgrade.CABLE));
            share[i] = reach ? FISH_SHARE[row][i] : 0;
        }
        int left = random.nextInt(Arrays.stream(share).sum());
        int kind = 0;
        while (left >= share[kind]) {
            left -= share[kind++];
        }
        return KINDS[kind];
    }

    /**
     * @param seat seat index
     * @return the customer there, or null if the seat is empty
     */
    public Customer getCustomer(int seat) {
        return seats[seat];
    }

    /** @param seat seat to empty */
    public void leave(int seat) {
        seats[seat] = null;
        nextArrival = Math.max(nextArrival, lastSeen + gap());
    }

    /**
     * Puts back the customers of a saved game, in place of whoever has just walked in.
     *
     * @param saved the customer at each seat that was taken
     */
    public void restore(Map<Integer, Customer> saved) {
        Arrays.fill(seats, null);
        saved.forEach((seat, customer) -> {
            if (seat >= 0 && seat < open) {
                seats[seat] = customer;
            }
        });
        nextArrival = lastSeen + gap();
    }

    /** @return number of seats */
    public int getSeatCount() {
        return open;
    }

    /** @param count chairs now at the counter; chairs are only ever added */
    public void setSeatCount(int count) {
        open = Math.clamp(count, open, seats.length);
    }
}
