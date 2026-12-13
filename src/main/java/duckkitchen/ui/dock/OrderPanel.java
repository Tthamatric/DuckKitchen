package duckkitchen.ui.dock;

import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.customer.Customer;
import duckkitchen.logic.game.GameState;
import duckkitchen.ui.art.Sprites;
import duckkitchen.ui.core.Lang;
import duckkitchen.ui.core.PixelText;
import duckkitchen.ui.menu.Place;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * The orders, flush against the right edge, looking like the storage lists on the dock. The kitchen
 * shows what is still to be cooked; the dock shows every order taken and which plates are
 * ready. In the kitchen the title folds the list away and it stays folded from screen to screen.
 * On the dock the list is one line, so that it does not cover the order tickets, and opens while
 * the pointer is on it.
 */
public final class OrderPanel {

    /** Where a list hangs. */
    public enum Place {
        KITCHEN(10), DOCK(52);

        private final double top;

        Place(double top) {
            this.top = top;
        }
    }

    /** Every list ends here, in line with the day box. */
    private static final double RIGHT = 948;
    private static final double MIN_WIDTH = 176;
    private static final double ROW = 19;
    private static final double HEAD = 28;

    private static boolean folded;
    private static boolean hovered;

    private OrderPanel() {
    }

    private static boolean shut(Place place) {
        return place == Place.DOCK ? !hovered : folded;
    }

    /** Opens the dock's list while the pointer is on it. */
    public static void hover(GameState state, double x, double y) {
        hovered = over(state, Place.DOCK, x, y);
    }

    /** The dock's list closes again when the player leaves. */
    public static void leave() {
        hovered = false;
    }

    private static List<Integer> seats(GameState state, Place place) {
        if (place == Place.KITCHEN) {
            return state.pendingSeats();
        }
        return IntStream.range(0, state.getBar().getSeatCount()).filter(seat -> {
            Customer customer = state.getBar().getCustomer(seat);
            return customer != null && customer.order().isAccepted();
        }).boxed().toList();
    }

    private static Recipe recipe(GameState state, int seat) {
        return state.getBar().getCustomer(seat).order().getRecipe();
    }

    private static String label(Place place, Recipe order) {
        // The dock writes the dish out; the kitchen sets the method in a column of its own.
        return place == Place.DOCK ? order.name() : order.species().getDisplayName();
    }

    /** Wide enough for the longest row that is showing, and never narrower than the title. */
    private static double width(GameState state, Place place, List<Integer> seats) {
        double wide = MIN_WIDTH;
        if (shut(place)) {
            return wide;
        }
        for (int seat : seats) {
            Recipe order = recipe(state, seat);
            double text = PixelText.width(label(place, order).toUpperCase(Locale.ROOT), 2);
            if (place == Place.KITCHEN) {
                text += PixelText.width(order.method().getDishWord().toUpperCase(Locale.ROOT), 2) + 16;
            }
            wide = Math.max(wide, text + 44);
        }
        return wide;
    }

    /** @return true if the point is on the title or on a row that is showing */
    public static boolean over(GameState state, Place place, double x, double y) {
        List<Integer> seats = seats(state, place);
        int rows = shut(place) ? 0 : seats.size();
        return x >= RIGHT - width(state, place, seats) && x <= RIGHT && y >= place.top - 4
                && y <= place.top + HEAD + rows * ROW;
    }

    /**
     * Folds or opens the list if the title is clicked.
     *
     * @return the seat of the clicked row, if a row was clicked
     */
    public static OptionalInt click(GameState state, Place place, double x, double y) {
        if (!over(state, place, x, y)) {
            return OptionalInt.empty();
        }
        if (y < place.top + HEAD) {
            folded = place == Place.KITCHEN ? !folded : folded;
            return OptionalInt.empty();
        }
        List<Integer> seats = seats(state, place);
        int row = (int) ((y - place.top - HEAD) / ROW);
        return row < seats.size() ? OptionalInt.of(seats.get(row)) : OptionalInt.empty();
    }

    /**
     * @param g where to draw
     * @param state the player's game
     * @param place which list
     * @param chosen which orders to light up
     */
    public static void draw(GraphicsContext g, GameState state, Place place, Predicate<Recipe> chosen) {
        List<Integer> seats = seats(state, place);
        int max = state.getBar().getSeatCount();
        PixelText.shadowed(g, (shut(place) ? "+ " : "- ") + (Lang.isThai() ? "ออเดอร์" : "Orders") + " "
                + seats.size() + "/" + max, RIGHT, place.top, 2, Color.WHITE, TextAlignment.RIGHT);
        double cell = MIN_WIDTH / max;
        for (int i = 0; i < max; i++) {
            g.setFill(i < seats.size() ? Color.web("#e8834f") : Color.web("#2a1a18", 0.6));
            g.fillRect(RIGHT - MIN_WIDTH + i * cell + 2, place.top + 16, cell - 2, 5);
        }
        if (shut(place) || seats.isEmpty()) {
            return;
        }
        double wide = width(state, place, seats);
        double left = RIGHT - wide;
        g.setFill(Color.web("#2a1a18", 0.62));
        g.fillRect(left, place.top + HEAD - 2, wide, seats.size() * ROW + 4);
        List<Integer> uncooked = state.pendingSeats();
        double y = place.top + HEAD;
        for (int seat : seats) {
            Recipe order = recipe(state, seat);
            if (chosen.test(order)) {
                g.setFill(Color.web("#ffb020", 0.45));
                g.fillRect(left, y, wide, ROW);
            }
            row(g, state, place, left, y, order, !uncooked.contains(seat));
            y += ROW;
        }
    }

    private static void row(GraphicsContext g, GameState state, Place place, double left, double y,
            Recipe order, boolean ready) {
        // Faded while there is neither the plate nor the fish to make it.
        g.setGlobalAlpha(ready || state.fishFor(order).isPresent() ? 1 : 0.5);
        if (ready) {
            g.setFill(Color.web("#aeb9c0"));
            g.fillOval(left + 2, y + 5, 28, 13);
            g.setFill(Color.WHITE);
            g.fillOval(left + 3, y + 5, 26, 11);
        }
        g.drawImage(Sprites.creature(order.species()), left + 5, y + 3, 22, 13);
        PixelText.shadowed(g, label(place, order), left + 34, y + 3, 2,
                Color.web(ready ? "#8fe06a" : "#ffffff"), TextAlignment.LEFT);
        if (place == Place.KITCHEN) {
            PixelText.shadowed(g, order.method().getDishWord(), RIGHT - 6, y + 3, 2,
                    Color.web("#ffd45a"), TextAlignment.RIGHT);
        }
        g.setGlobalAlpha(1);
    }
}
