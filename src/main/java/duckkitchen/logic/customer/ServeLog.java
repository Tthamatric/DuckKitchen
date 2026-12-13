package duckkitchen.logic.customer;

import duckkitchen.logic.cooking.Recipe;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

/** Who has been served what, for the guest book and the food book. */
public class ServeLog {

    /** One line of the log for each tag: G guests, D dishes, L looks, P paid, E earned, S stars, F pairs. */
    private final Map<String, Integer> entries = new LinkedHashMap<>();

    /**
     * @param guest who was served
     * @param look which of its looks it had
     * @param dish what it ate
     * @param paid money it paid
     * @param stars how well the dish was cooked, 0 to 3
     */
    public void record(CustomerKind guest, int look, Recipe dish, int paid, int stars) {
        entries.merge("G:" + guest.name(), 1, Integer::sum);
        entries.merge("D:" + dish.name(), 1, Integer::sum);
        entries.merge("L:" + guest.name(), 1 << look, (old, bit) -> old | bit);
        entries.merge("P:" + guest.name(), paid, Integer::sum);
        entries.merge("E:" + dish.name(), paid, Integer::sum);
        entries.merge("S:" + dish.name(), stars, Math::max);
        entries.merge("F:" + guest.name() + "/" + dish.name(), 1, Integer::sum);
    }

    /**
     * @param guest a customer
     * @return times they have been served
     */
    public int count(CustomerKind guest) {
        return get("G:" + guest.name());
    }

    /**
     * @param dish a dish on the menu
     * @return plates of it sold
     */
    public int count(Recipe dish) {
        return get("D:" + dish.name());
    }

    /**
     * @param guest a customer
     * @param look one of its looks
     * @return true if it has been served wearing that look
     */
    public boolean hasSeen(CustomerKind guest, int look) {
        return (get("L:" + guest.name()) & 1 << look) != 0;
    }

    /**
     * @param guest a customer
     * @return all the money it has paid
     */
    public int paid(CustomerKind guest) {
        return get("P:" + guest.name());
    }

    /**
     * @param dish a dish on the menu
     * @return all the money it has brought in
     */
    public int earned(Recipe dish) {
        return get("E:" + dish.name());
    }

    /**
     * @param dish a dish on the menu
     * @return the best cooking stars it was sold with
     */
    public int bestStars(Recipe dish) {
        return get("S:" + dish.name());
    }

    /**
     * @param guest a customer
     * @return the dish it has had most often, if it has had any
     */
    public Optional<Recipe> favourite(CustomerKind guest) {
        return Recipe.MENU.stream()
                .filter(dish -> times(guest, dish) > 0)
                .reduce((best, next) -> times(guest, next) > times(guest, best) ? next : best);
    }

    /**
     * @param dish a dish on the menu
     * @return the customer who has had it most often, if anyone has
     */
    public Optional<CustomerKind> topGuest(Recipe dish) {
        CustomerKind best = null;
        for (CustomerKind each : CustomerKind.values()) {
            if (times(each, dish) > (best == null ? 0 : times(best, dish))) {
                best = each;
            }
        }
        return Optional.ofNullable(best);
    }

    private int times(CustomerKind guest, Recipe dish) {
        return get("F:" + guest.name() + "/" + dish.name());
    }

    private int get(String key) {
        return entries.getOrDefault(key, 0);
    }

    /** @return how many different customers have been served */
    public int guestsMet() {
        return (int) entries.keySet().stream().filter(key -> key.startsWith("G:")).count();
    }

    /** @return how many different dishes have been sold */
    public int dishesSold() {
        return (int) entries.keySet().stream().filter(key -> key.startsWith("D:")).count();
    }

    /** @return the log as one line of text */
    public String encode() {
        StringJoiner text = new StringJoiner(";");
        entries.forEach((key, value) -> text.add(key + ":" + value));
        return text.toString();
    }

    /** @param text what {@link #encode()} wrote; damaged parts are skipped */
    public void load(String text) {
        entries.clear();
        for (String entry : text.split(";")) {
            String[] parts = entry.split(":");
            try {
                int value = Integer.parseInt(parts[2]);
                if (value > 0 && known(parts[0], parts[1])) {
                    entries.put(parts[0] + ":" + parts[1], value);
                }
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException damaged) {
                // A damaged entry is left out of the log.
            }
        }
    }

    /** True if the name belongs to a customer or a dish that exists, as the tag needs. */
    private static boolean known(String tag, String name) {
        return switch (tag) {
            case "G", "L", "P" -> CustomerKind.valueOf(name) != null;
            case "D", "E", "S" -> onMenu(name);
            case "F" -> {
                String[] pair = name.split("/");
                yield CustomerKind.valueOf(pair[0]) != null && onMenu(pair[1]);
            }
            default -> false;
        };
    }

    private static boolean onMenu(String name) {
        return Recipe.MENU.stream().anyMatch(recipe -> recipe.name().equals(name));
    }
}
