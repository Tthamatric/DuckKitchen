package duckkitchen.logic.game;

import duckkitchen.logic.cooking.Dish;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.customer.Customer;
import duckkitchen.logic.customer.CustomerKind;
import duckkitchen.logic.customer.Order;
import duckkitchen.logic.fishing.Catch;
import duckkitchen.logic.prep.PreparedFish;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.function.Consumer;

/**
 * Turns what is in the shop (the fish, the plates and the customers) into lines of text for the save
 * file, and back. Entries are separated by {@code ;} and their parts by {@code :}. Damaged entries
 * are skipped.
 */
final class StockText {

    private StockText() {
    }

    static String bag(GameState state) {
        StringJoiner text = new StringJoiner(";");
        state.getBag().getItems().forEach(fish -> text.add(fish.species().name() + ":" + fish.skin()));
        return text.toString();
    }

    static String prepared(GameState state) {
        StringJoiner text = new StringJoiner(";");
        state.getPreparedFish().getItems().forEach(fish ->
                text.add(fish.species().name() + ":" + fish.stars() + ":" + fish.skin()));
        return text.toString();
    }

    static String dishes(GameState state) {
        StringJoiner text = new StringJoiner(";");
        state.getDishes().getItems().forEach(dish -> text.add(
                dish.recipe().name() + ":" + dish.perfect() + ":" + dish.value() + ":" + dish.stars()));
        return text.toString();
    }

    static String guests(GameState state) {
        StringJoiner text = new StringJoiner(";");
        for (int seat = 0; seat < state.getBar().getSeatCount(); seat++) {
            Customer guest = state.getBar().getCustomer(seat);
            if (guest != null) {
                Order order = guest.order();
                text.add(seat + ":" + guest.kind().name() + ":" + guest.look() + ":" + guest.talk() + ":"
                        + order.getRecipe().name() + ":" + (order.isAccepted() ? order.getAcceptedAt() : ""));
            }
        }
        return text.toString();
    }

    static void loadBag(GameState state, String text) {
        each(text, 2, part -> add(state.getBag(),
                new Catch(FishSpecies.valueOf(part[0]), Integer.parseInt(part[1]))));
    }

    static void loadPrepared(GameState state, String text) {
        each(text, 3, part -> add(state.getPreparedFish(), new PreparedFish(FishSpecies.valueOf(part[0]),
                Integer.parseInt(part[1]), Integer.parseInt(part[2]))));
    }

    static void loadDishes(GameState state, String text) {
        each(text, 4, part -> add(state.getDishes(), new Dish(recipe(part[0]),
                Boolean.parseBoolean(part[1]), Integer.parseInt(part[2]), Integer.parseInt(part[3]))));
    }

    static void loadGuests(GameState state, String text) {
        Map<Integer, Customer> guests = new HashMap<>();
        each(text, 6, part -> {
            Order order = new Order(recipe(part[4]));
            if (!part[5].isEmpty()) {
                order.accept(Double.parseDouble(part[5]));
            }
            guests.put(Integer.parseInt(part[0]), new Customer(CustomerKind.valueOf(part[1]),
                    Integer.parseInt(part[2]), order, Integer.parseInt(part[3])));
        });
        state.getBar().restore(guests);
    }

    /** Hands every entry with the right number of parts to the reader. */
    private static void each(String text, int parts, Consumer<String[]> reader) {
        for (String entry : text.split(";")) {
            // the -1 keeps an empty last part, as in an order not yet taken
            String[] part = entry.split(":", -1);
            if (part.length != parts) {
                continue;
            }
            try {
                reader.accept(part);
            } catch (IllegalArgumentException damaged) {
                continue;
            }
        }
    }

    private static <T> void add(Storage<T> storage, T item) {
        try {
            storage.add(item);
        } catch (StorageFullException full) {
            // A save that holds more than fits loses the rest.
            System.err.println("Left out of the save: " + item);
        }
    }

    private static Recipe recipe(String name) {
        return Recipe.MENU.stream().filter(dish -> dish.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException(name));
    }
}
