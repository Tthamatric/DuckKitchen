package duckkitchen.ui.dock;

import duckkitchen.logic.fishing.Gear;
import duckkitchen.logic.fishing.Upgrade;
import duckkitchen.logic.game.GameState;
import duckkitchen.ui.art.ShopArt;
import duckkitchen.ui.art.SignArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import java.util.Locale;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/** The tackle shop: a cabinet with one bay for each thing that can be improved. */
public class ShopScreen extends BaseScreen {

    /** Width of one bay of the cabinet on screen. */
    private static final double BAY = 192;
    private static final double TAG_Y = 450;
    private static final double BACK_X = 420;
    private static final double BACK_Y = 498;

    /** What each upgrade does, on its card: three lines, then why it is worth buying. */
    private static final Map<Upgrade, String[]> SAY = Map.of(
            Upgrade.HOOK, new String[] {"A sharper hook: each hit", "takes more health away,",
                    "so big fish tire sooner", "Catch faster!"},
            Upgrade.ROD, new String[] {"The hook follows faster,", "easier to dodge danger",
                    "and to come round again", "Dodge rocks!"},
            Upgrade.CABLE, new String[] {"A longer line:", "the hook dives deeper,",
                    "you find more kinds of fish", "New fish!"},
            Upgrade.BOX, new String[] {"Two places hold more:", "fish you have caught",
                    "and fish you have prepared", "Fewer trips!"},
            Upgrade.SEATS, new String[] {"One more chair at the bar:", "more guests can wait,",
                    "more orders to pick from", "Sell more!"});
    private static final Image CARD = SignArt.shopCard().image();

    private final BaseScreen back;
    private double mouseX;
    private double mouseY;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param back screen to return to
     */
    public ShopScreen(Navigator navigator, GameState state, BaseScreen back) {
        super(navigator, state);
        this.back = back;
    }

    @Override
    public boolean pausesGame() {
        return true;
    }

    @Override
    protected void update(double seconds) {
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ESCAPE) {
            navigator.show(back);
        }
    }

    @Override
    public void mouseMoved(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    @Override
    public void mousePressed(double x, double y) {
        if (over(x, y, BACK_X, BACK_Y, 120, 36)) {
            navigator.show(back);
            return;
        }
        for (Upgrade upgrade : Upgrade.values()) {
            if (overTag(x, y, upgrade) && !state.getGear().isMax(upgrade)) {
                if (state.buy(upgrade)) {
                    Audio.play(Audio.Sfx.CATCH);
                    showMessage(upgrade.getTitle() + " is now level " + state.getGear().level(upgrade));
                } else {
                    showMessage("Not enough money yet");
                }
            }
        }
    }

    private static boolean over(double x, double y, double left, double top, double w, double h) {
        return x >= left && x <= left + w && y >= top && y <= top + h;
    }

    private static boolean overTag(double x, double y, Upgrade upgrade) {
        return over(x, y, upgrade.ordinal() * BAY + 24, TAG_Y, 144, 33);
    }

    @Override
    protected void draw(GraphicsContext g) {
        Gear gear = state.getGear();
        int[] levels = new int[Upgrade.values().length];
        for (Upgrade upgrade : Upgrade.values()) {
            levels[upgrade.ordinal()] = gear.level(upgrade);
        }
        g.setImageSmoothing(false);
        g.drawImage(ShopArt.shop(levels), -3, -3, 3 * ShopArt.WIDTH, 3 * ShopArt.HEIGHT);
        PixelText.plain(g, "TACKLE SHOP", 480, 52, 3.6, Color.web("#f0e0bc"));
        PixelText.plain(g, "$" + state.getMoney(), 884, 60, 2.5, Color.web("#f0c860"));
        for (Upgrade upgrade : Upgrade.values()) {
            bay(g, upgrade);
        }
        PixelText.plain(g, "BACK", 480, 509, 2.5,
                Color.web(over(mouseX, mouseY, BACK_X, BACK_Y, 120, 36) ? "#a8402c" : "#1d1420"));
        for (Upgrade upgrade : Upgrade.values()) {
            // only on the picture itself, so it is gone by the time the pointer is on the price
            if (over(mouseX, mouseY, upgrade.ordinal() * BAY + 12, 159, 168, 168)) {
                card(g, upgrade);
            }
        }
    }

    /** The sign that explains one upgrade, beside the picture the pointer is on. */
    private void card(GraphicsContext g, Upgrade upgrade) {
        // to the right of the picture, or to the left where the shop's edge is in the way
        double left = upgrade.ordinal() * BAY + (upgrade.ordinal() < 3 ? 183 : -261);
        double mid = left + 135;
        double top = 80;
        g.drawImage(CARD, left, top, 3 * CARD.getWidth(), 3 * CARD.getHeight());
        String[] say = SAY.get(upgrade);
        PixelText.heading(g, upgrade.getTitle(), mid, top + 30, 2.5, 184, Color.web("#3c2410"));
        for (int i = 0; i < 3; i++) {
            PixelText.heading(g, say[i], mid, top + 80 + i * 24, 1.5, 236, Color.web("#2a1a18"));
        }
        g.setFill(Color.web("#c8a870"));
        for (double x = left + 33; x < left + 237; x += 12) {
            g.fillRect(x, top + 156, 6, 3);
        }
        String[] numbers = numbers(upgrade);
        for (int i = 0; i < numbers.length; i++) {
            double y = top + (numbers.length == 1 ? 177 : 166 + i * 23);
            PixelText.heading(g, numbers[i], mid, y, 1.5, 208, Color.web("#a85c14"));
        }
        PixelText.shadowed(g, say[3], mid, top + 229, 2, Color.web("#e4f4d4"), TextAlignment.CENTER);
    }

    /** What the player has now and what the next level gives, one line for each thing changed. */
    private String[] numbers(Upgrade upgrade) {
        int level = state.getGear().level(upgrade);
        String change = amount(upgrade, upgrade.value(level));
        if (!state.getGear().isMax(upgrade)) {
            change += " > " + amount(upgrade, upgrade.value(level + 1));
        }
        return switch (upgrade) {
            case HOOK -> new String[] {"Hit damage  " + change};
            case ROD -> new String[] {"Turn speed  " + change};
            case CABLE -> new String[] {"Line length  " + change};
            case BOX -> new String[] {"In the bucket  " + change + " pcs",
                    "Cleaned fish  " + change + " pcs"};
            case SEATS -> new String[] {"Number of chairs  " + change + " pcs"};
        };
    }

    private void bay(GraphicsContext g, Upgrade upgrade) {
        Gear gear = state.getGear();
        int level = gear.level(upgrade);
        double mid = upgrade.ordinal() * BAY + 96;
        PixelText.plain(g, upgrade.getTitle().toUpperCase(Locale.ROOT), mid, 354, 2.3,
                Color.web("#1d1420"));
        int most = upgrade.getMaxLevel();
        for (int i = 0; i < most; i++) {
            double x = mid - most * 8 + i * 16 + 1;
            g.setFill(Color.web("#1d1420"));
            g.fillRect(x, 386, 14, 14);
            g.setFill(Color.web(i < level ? "#e0a838" : "#6c5444"));
            g.fillRect(x + 3, 389, 8, 8);
            g.setFill(Color.web(i < level ? "#fce8a0" : "#8c7058"));
            g.fillRect(x + 3, 389, 8, 3);
        }
        boolean max = gear.isMax(upgrade);
        String now = amount(upgrade, upgrade.value(level));
        PixelText.plain(g, max ? now : now + " > " + amount(upgrade, upgrade.value(level + 1)),
                mid, 415, 1.6, Color.web("#d8ecc8"));
        boolean can = !max && state.getMoney() >= upgrade.price(level);
        PixelText.plain(g, max ? "MAX" : "BUY $" + upgrade.price(level), mid, 462, 2,
                Color.web(can ? "#1d1420" : "#8a7a68"));
        if (can && overTag(mouseX, mouseY, upgrade)) {
            g.setStroke(Color.web("#ffb020"));
            g.setLineWidth(4);
            g.strokeRect(mid - 74, TAG_Y - 1, 148, 35);
        }
    }

    private static String amount(Upgrade upgrade, double value) {
        return switch (upgrade) {
            case HOOK, SEATS -> Integer.toString((int) value);
            case ROD -> String.format(Locale.ROOT, "X%.2f", value);
            case CABLE -> (int) value + "M";
            case BOX -> Integer.toString((int) value);
        };
    }
}
