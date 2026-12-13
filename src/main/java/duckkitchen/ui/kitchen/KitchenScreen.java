package duckkitchen.ui.kitchen;

import duckkitchen.logic.cooking.CookMethod;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.customer.Customer;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.prep.PreparedFish;
import duckkitchen.ui.art.GuestArt;
import duckkitchen.ui.art.FishParts;
import duckkitchen.ui.art.KitchenArt;
import duckkitchen.ui.art.ServedArt;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import duckkitchen.ui.dock.OrderPanel;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.Effect;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * Where cooking starts: pick the way to cook on the left, then one of the prepared fish that can
 * be cooked that way, lying on ice. The ones somebody has ordered that way come first, bright and
 * flagged with the customer's face; the rest are faded and can only be thrown away.
 */
public class KitchenScreen extends BaseScreen {

    private static final Color CREAM = Color.web("#fff3dc");
    private static final double TITLE_X = 537;

    private CookMethod method = CookMethod.SASHIMI;
    /** Fish whose cross was clicked once, or null. */
    private PreparedFish throwing;
    /** Seconds on this screen, for the sea in the window. */
    private double time;

    /**
     * Opens on the sashimi tab.
     *
     * @param navigator used to move to another screen
     * @param state the player's game
     */
    public KitchenScreen(Navigator navigator, GameState state) {
        super(navigator, state);
    }

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param method way of cooking to show
     */
    KitchenScreen(Navigator navigator, GameState state, CookMethod method) {
        super(navigator, state);
        this.method = method;
    }

    private Recipe orderOf(int seat) {
        return state.getBar().getCustomer(seat).order().getRecipe();
    }

    /** The seats waiting for this fish cooked the chosen way. */
    private List<Integer> seatsWanting(PreparedFish fish) {
        Recipe made = new Recipe(fish.species(), method);
        return state.pendingSeats().stream().filter(seat -> orderOf(seat).equals(made)).toList();
    }

    private Optional<Integer> seatWanting(PreparedFish fish) {
        return seatsWanting(fish).stream().findFirst();
    }

    /** @return one prepared fish of each kind that can be cooked the chosen way, ordered ones first */
    private List<PreparedFish> shown() {
        Map<FishSpecies, PreparedFish> next = new LinkedHashMap<>();
        state.getPreparedFish().getItems().stream().filter(fish -> method.suits(fish.species()))
                .forEach(fish -> next.putIfAbsent(fish.species(), fish));
        // the storage holds no more than the case has trays
        return next.values().stream()
                .sorted(Comparator.comparing(fish -> seatWanting(fish).isEmpty()))
                .limit(KitchenArt.SLOTS).toList();
    }

    private long count(FishSpecies species) {
        return state.getPreparedFish().getItems().stream()
                .filter(fish -> fish.species() == species).count();
    }

    private static boolean inside(double x, double y, double left, double top, double w,
            double h) {
        return x >= left && x <= left + w && y >= top && y <= top + h;
    }

    @Override
    public void mousePressed(double x, double y) {
        if (OrderPanel.over(state, OrderPanel.Place.KITCHEN, x, y)) {
            OptionalInt seat = OrderPanel.click(state, OrderPanel.Place.KITCHEN, x, y);
            seat.ifPresent(found -> method = orderOf(found).method());
            return;
        }
        int tab = KitchenArt.tabAt(x, y);
        if (tab >= 0) {
            Arrays.stream(CookMethod.values()).filter(way -> way.getTab() == tab).findFirst()
                    .ifPresentOrElse(way -> {
                        method = way;
                        throwing = null;
                    }, () -> showMessage("Not on the menu yet"));
            return;
        }
        List<PreparedFish> fish = shown();
        for (int i = 0; i < fish.size(); i++) {
            double left = KitchenArt.slotX(i) - KitchenArt.SLOT_W / 2;
            double top = KitchenArt.slotY(i);
            if (inside(x, y, left, top, KitchenArt.SLOT_W, KitchenArt.SLOT_H)) {
                if (x > left + KitchenArt.SLOT_W - 28 && y < top + 28) {
                    discard(fish.get(i));
                } else {
                    cook(fish.get(i));
                }
                return;
            }
        }
    }

    private void discard(PreparedFish fish) {
        if (fish.equals(throwing)) {
            state.getPreparedFish().remove(fish);
            throwing = null;
        } else {
            throwing = fish;
            showMessage("Click the cross again to throw it away");
        }
    }

    private void cook(PreparedFish fish) {
        throwing = null;
        String dish = new Recipe(fish.species(), method).name();
        Optional<Integer> seat = seatWanting(fish);
        if (seat.isEmpty()) {
            showMessage("Nobody ordered " + dish);
        } else if (state.getDishes().isFull()) {
            showMessage("The plates are full, serve first");
        } else {
            navigator.show(CookingScreen.of(navigator, state, seat.get()));
        }
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ESCAPE || key == KeyCode.E) {
            navigator.showDock();
        }
    }

    @Override
    protected void update(double seconds) {
        time += seconds;
    }

    @Override
    protected void drawMessage(GraphicsContext g, String text) {
        Hud.pixelPanel(g, text, 468, 40);
    }

    @Override
    protected void draw(GraphicsContext g) {
        KitchenArt.room(g, method.getTab(), state.getClock().getPhase(), time);
        KitchenArt.iceCase(g);
        KitchenArt.plaque(g, TITLE_X, 66, 198);
        PixelText.shadowed(g, "Pick a fish", TITLE_X, 79, 2.5, Color.WHITE, TextAlignment.CENTER);
        List<PreparedFish> fish = shown();
        for (int i = 0; i < KitchenArt.SLOTS; i++) {
            if (i < fish.size()) {
                tray(g, i, fish.get(i));
            } else {
                KitchenArt.tray(g, i, true);
            }
        }
        if (fish.isEmpty()) {
            Hud.pixelPanel(g, state.getPreparedFish().getItems().isEmpty() ? "No prepared fish yet"
                    : "No fish for this dish", TITLE_X, 316);
        }
        OrderPanel.draw(g, state, OrderPanel.Place.KITCHEN, order -> order.method() == method);
        if (state.pendingSeats().isEmpty()) {
            PixelText.plain(g, "No order yet, take one at the counter", 480, 522, 1.5, CREAM);
        }
        PixelText.plain(g, "Esc back", 902, 522, 1.5, CREAM);
    }

    private void tray(GraphicsContext g, int index, PreparedFish fish) {
        double x = KitchenArt.slotX(index);
        double y = KitchenArt.slotY(index);
        List<Integer> wanting = seatsWanting(fish);
        Image picture = FishParts.prepared(fish.species(), fish.skin());
        double scale = Math.min(88 / picture.getWidth(), 56 / picture.getHeight());
        double width = picture.getWidth() * scale;
        double height = picture.getHeight() * scale;
        KitchenArt.tray(g, index, wanting.isEmpty());
        g.setGlobalAlpha(wanting.isEmpty() ? 0.4 : 1);
        g.drawImage(picture, x - width / 2, y + 44 - height / 2, width, height);
        g.setGlobalAlpha(1);
        g.setFill(wanting.isEmpty() ? Color.web("#b9bcc2") : CREAM);
        g.fillRect(x - 48, y + 88, 96, 20);
        String name = fish.species().getDisplayName();
        PixelText.plain(g, name, x, y + 93,
                Math.min(1.5, 1.5 * 90 / PixelText.width(name, 1.5)), Hud.INK);
        if (!wanting.isEmpty()) {
            wanted(g, index, wanting);
        }
        long count = count(fish.species());
        if (count > 1) {
            PixelText.plain(g, "X" + count, x - 30, y + 9, 1.5, Hud.INK);
        }
        g.setGlobalAlpha(wanting.isEmpty() && fish != throwing ? 0.55 : 1);
        Hud.button(g, "", x + 28, y + 5, 20, 18, fish == throwing);
        PixelText.plain(g, "X", x + 38, y + 9, 1.5, Hud.INK);
        g.setGlobalAlpha(1);
    }

    /** The flag with the face of the first customer waiting, and how many more there are. */
    private void wanted(GraphicsContext g, int index, List<Integer> seats) {
        double x = KitchenArt.slotX(index);
        double y = KitchenArt.slotY(index);
        KitchenArt.flag(g, index);
        Customer customer = state.getBar().getCustomer(seats.get(0));
        g.drawImage(GuestArt.image(customer.kind(), customer.look()), x - 31.5, y - 71, 30, 35);
        if (seats.size() > 1) {
            PixelText.plain(g, "X" + seats.size(), x + 25, y - 55, 2, Color.WHITE);
        }
    }

    /** A finished dish, 180 wide, as the food dictionary shows it; a shadow hides the food. */
    public static void plate(GraphicsContext g, Recipe recipe, double x, double y, Effect shadow) {
        g.save();
        g.setEffect(shadow);
        ServedArt.draw(g, recipe, x + 90, y + 94, 1, true);
        g.restore();
    }
}
