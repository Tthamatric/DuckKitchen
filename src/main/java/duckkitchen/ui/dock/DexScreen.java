package duckkitchen.ui.dock;

import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.customer.Customer;
import duckkitchen.logic.customer.CustomerKind;
import duckkitchen.logic.customer.ServeLog;
import duckkitchen.logic.fishing.Chest;
import duckkitchen.logic.game.FishLog;
import duckkitchen.logic.game.GameState;
import duckkitchen.ui.art.BoilArt;
import duckkitchen.ui.art.BookArt;
import duckkitchen.ui.art.ChestArt;
import duckkitchen.ui.art.GuestArt;
import duckkitchen.ui.art.PrepArt;
import duckkitchen.ui.art.ServedArt;
import duckkitchen.ui.art.Silhouette;
import duckkitchen.ui.art.Sprites;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Lang;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * The three dictionaries: fish, guests and food, as an open scrapbook. Photographs on the left page
 * (nine, or four larger ones for the food), and the chosen one written up on the right. What has
 * not been met yet is only a faint shape.
 */
public class DexScreen extends BaseScreen {

    private static final Color SOFT = Color.web("#6c4c30");
    /** How far apart the cards of a white rim are drawn from the food. */
    private static final int RIM = 2;
    private static final double SCROLL_STEP = 40;
    /** Middle of the right page. */
    private static final double MID = 680;
    /** The scroll bar, beside the spine. */
    private static final double BAR_X = 450;
    private static final double BAR_TOP = 108;
    private static final double BAR_H = 392;
    private static final Properties STORIES = load("fishdex");
    private static final Properties GUEST_STORIES = load("guestdex");
    /** The part of each fish picture that has the fish in it. */
    private static final Map<FishSpecies, Rectangle2D> BOUNDS = new EnumMap<>(FishSpecies.class);
    private static final Map<Chest.Tier, Rectangle2D> CHEST_BOUNDS = new EnumMap<>(Chest.Tier.class);
    private static final int FISH_COUNT = FishSpecies.values().length;

    private final BaseScreen back;
    private Tab tab = Tab.FISH;
    private int chosen;
    private int topRow;
    private double scrolled;
    /** True while the scroll bar's handle is being dragged. */
    private boolean draggingBar;

    /** The three books. */
    private enum Tab {
        FISH, GUESTS, FOOD
    }

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param back screen to return to
     */
    public DexScreen(Navigator navigator, GameState state, BaseScreen back) {
        super(navigator, state);
        this.back = back;
    }

    private static Properties load(String name) {
        Properties stories = new Properties();
        try (InputStream in = DexScreen.class.getResourceAsStream("/duckkitchen/" + name + ".properties")) {
            if (in != null) {
                try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    stories.load(reader);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read the dictionary: " + e.getMessage());
        }
        return stories;
    }

    @Override
    public boolean pausesGame() {
        return true;
    }

    @Override
    protected void update(double seconds) {
    }

    private int size() {
        return switch (tab) {
            case FISH -> FISH_COUNT + 1;
            case GUESTS -> CustomerKind.values().length;
            case FOOD -> Recipe.MENU.size();
        };
    }

    /** Photographs across the page; the food has fewer, so each picture stays sharp. */
    private int columns() {
        return tab == Tab.FOOD ? 2 : 3;
    }

    /** Rows of photographs on show. */
    private int shownRows() {
        return tab == Tab.FOOD ? 2 : 3;
    }

    private double cardWidth() {
        return tab == Tab.FOOD ? 190 : 116;
    }

    private double cardHeight() {
        return tab == Tab.FOOD ? 192 : 112;
    }

    private double cardLeft(int column) {
        return 50 + column * (tab == Tab.FOOD ? 200 : 134);
    }

    private double cardTop(int row) {
        return tab == Tab.FOOD ? 108 + row * 197 : 112 + row * 130;
    }

    private int rows() {
        return Math.ceilDiv(size(), columns());
    }

    private void scroll(int by) {
        topRow = Math.clamp(topRow + by, 0, Math.max(0, rows() - shownRows()));
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ESCAPE || key == KeyCode.B) {
            navigator.show(back);
        } else if (key == KeyCode.UP || key == KeyCode.W) {
            scroll(-1);
        } else if (key == KeyCode.DOWN || key == KeyCode.S) {
            scroll(1);
        }
    }

    @Override
    public void mouseScrolled(double amount) {
        scrolled += amount;
        while (Math.abs(scrolled) >= SCROLL_STEP) {
            scroll(scrolled > 0 ? -1 : 1);
            scrolled -= Math.signum(scrolled) * SCROLL_STEP;
        }
    }

    /** Moves the page so that the middle of the handle is as near to this height as it can be. */
    private void scrollTo(double y) {
        int steps = rows() - shownRows();
        if (steps > 0) {
            double travel = BAR_H - handleHeight();
            topRow = (int) Math.clamp(Math.round((y - BAR_TOP - handleHeight() / 2) / travel * steps), 0, steps);
        }
    }

    @Override
    public void mouseDragged(double x, double y) {
        if (draggingBar) {
            scrollTo(y);
        }
    }

    @Override
    public void mouseReleased(double x, double y) {
        draggingBar = false;
    }

    @Override
    public void mousePressed(double x, double y) {
        if (x >= 906 && x <= 940 && y >= 12 && y <= 44) {
            navigator.show(back);
            return;
        }
        for (Tab each : Tab.values()) {
            double left = 66 + each.ordinal() * 108;
            if (x >= left && x <= left + 96 && y >= 18 && y <= 76) {
                tab = each;
                chosen = 0;
                topRow = 0;
                return;
            }
        }
        if (x >= BAR_X - 4 && x <= BAR_X + 18 && y >= BAR_TOP && y <= BAR_TOP + BAR_H) {
            draggingBar = true;
            scrollTo(y);
            return;
        }
        for (int i = 0; i < columns() * shownRows(); i++) {
            double left = cardLeft(i % columns());
            double top = cardTop(i / columns());
            int index = topRow * columns() + i;
            if (x >= left && x < left + cardWidth() && y >= top && y < top + cardHeight()
                    && index < size()) {
                chosen = index;
                return;
            }
        }
    }

    @Override
    protected void draw(GraphicsContext g) {
        shell(g);
        grid(g);
        switch (tab) {
            case FISH -> {
                if (chosen < FISH_COUNT) {
                    fishPage(g, FishSpecies.values()[chosen]);
                } else {
                    chestPage(g);
                }
            }
            case GUESTS -> guestPage(g, CustomerKind.values()[chosen]);
            case FOOD -> foodPage(g, Recipe.MENU.get(chosen));
        }
    }

    private int collected() {
        return switch (tab) {
            case FISH -> state.getFishLog().speciesFound()
                    + (chestsOpened() > 0 ? 1 : 0);
            case GUESTS -> state.getServeLog().guestsMet();
            case FOOD -> state.getServeLog().dishesSold();
        };
    }

    /** The open book, its tabs, and how much of this part is filled in. */
    private void shell(GraphicsContext g) {
        BookArt.cover(g);
        for (Tab each : Tab.values()) {
            BookArt.tab(g, each.ordinal(), each == tab);
            PixelText.plain(g, each.name(), 114 + each.ordinal() * 108, each == tab ? 38 : 45, 1.5,
                    Hud.INK);
        }
        String name = switch (tab) {
            case FISH -> "Fish book";
            case GUESTS -> "Guest book";
            case FOOD -> "Food book";
        };
        PixelText.plain(g, name, 300, 85, 2, Hud.INK);
        PixelText.plain(g, collected() + "/" + size(), 414, 85, 2, Hud.INK);
        Hud.button(g, "X", 906, 12, 34, 32, false);
    }

    private double handleHeight() {
        return Math.max(44, BAR_H * Math.min(1, (double) shownRows() / rows()));
    }

    private double handleTop() {
        int steps = rows() - shownRows();
        return steps <= 0 ? BAR_TOP : BAR_TOP + (BAR_H - handleHeight()) * topRow / steps;
    }

    private void grid(GraphicsContext g) {
        for (int i = 0; i < columns() * shownRows() && topRow * columns() + i < size(); i++) {
            int index = topRow * columns() + i;
            double w = cardWidth();
            double h = cardHeight();
            double midX = cardLeft(i % columns()) + w / 2;
            double midY = cardTop(i / columns()) + h / 2;
            g.save();
            g.translate(midX, midY);
            // pasted in by hand, a little askew; the food stays straight to keep it sharp
            if (tab != Tab.FOOD) {
                g.rotate(index % 2 == 0 ? -2.5 : 2);
            }
            photo(g, index, w, h);
            g.restore();
            if (i % 4 == 0) {
                BookArt.tape(g, midX, midY - h / 2, i % 8 == 0 ? -6 : 7);
            }
        }
        g.setFill(Color.web("#c8a878"));
        g.fillRect(BAR_X + 3, BAR_TOP, 6, BAR_H);
        BookArt.card(g, BAR_X, handleTop(), 12, handleHeight(), "#fff8e8");
    }

    /** One photograph, drawn around the origin. */
    private void photo(GraphicsContext g, int index, double w, double h) {
        BookArt.card(g, -w / 2, -h / 2, w, h, "#ffffff");
        g.setFill(Color.web(tab == Tab.FOOD ? "#ecd2a0" : "#bfe4ec"));
        g.fillRect(-w / 2 + 8, -h / 2 + 8, w - 16, h - 40);
        boolean seen;
        String name;
        switch (tab) {
            case FISH -> {
                if (index < FISH_COUNT) {
                    FishSpecies species = FishSpecies.values()[index];
                    seen = state.getFishLog().count(species) > 0;
                    name = species.getDisplayName();
                    fish(g, species, 0, -42, -42, 84, 58, seen);
                } else {
                    seen = chestsOpened() > 0;
                    name = "Treasure chest";
                    chest(g, bestChest(), -42, -42, 84, 58, seen);
                }
            }
            case GUESTS -> {
                CustomerKind kind = CustomerKind.values()[index];
                seen = state.getServeLog().count(kind) > 0;
                name = kind.getName();
                guest(g, kind, 0, 0, -48, 72.0 / GuestArt.HEIGHT, seen);
            }
            default -> {
                Recipe recipe = Recipe.MENU.get(index);
                seen = state.getServeLog().count(recipe) > 0;
                name = recipe.name();
                sticker(g, recipe, 0, -12, seen);
            }
        }
        BookArt.corners(g, -w / 2, -h / 2, w, h);
        String words = seen ? name.toUpperCase(Locale.ROOT) : "???";
        double cell = Math.min(1.5, 1.5 * (w - 12) / PixelText.width(words, 1.5));
        PixelText.plain(g, words, 0, h / 2 - 22, cell, Hud.INK);
        if (index == chosen) {
            g.setStroke(Color.web("#ffb020"));
            g.setLineWidth(4);
            g.strokeRect(-w / 2, -h / 2, w, h);
        }
    }

    /** A dish at its own size, with a white edge round it like a sticker once it has been sold. */
    private static void sticker(GraphicsContext g, Recipe recipe, double x, double y, boolean seen) {
        if (seen) {
            g.save();
            g.setImageSmoothing(false);
            g.setEffect(new ColorAdjust(0, -1, 1, 0));
            for (int dx = -RIM; dx <= RIM; dx += RIM) {
                for (int dy = -RIM; dy <= RIM; dy += RIM) {
                    ServedArt.centred(g, recipe, x + dx, y + dy, 1, true);
                }
            }
            g.restore();
        }
        g.save();
        g.setImageSmoothing(false);
        ServedArt.centred(g, recipe, x, y, 1, true, !seen);
        g.restore();
    }

    /** The big picture at the top of the right page, taped in at two corners. */
    private static void window(GraphicsContext g, Runnable inside) {
        BookArt.card(g, MID - 150, 72, 300, 150, "#ffffff");
        g.save();
        g.beginPath();
        g.rect(MID - 140, 78, 280, 138);
        g.clip();
        inside.run();
        g.restore();
        BookArt.tape(g, MID - 140, 82, -35);
        BookArt.tape(g, MID + 140, 82, 35);
    }

    private static void woodTable(GraphicsContext g) {
        g.save();
        g.translate(MID - 140 - 180, 78 - 140);
        BoilArt.table(g);
        g.restore();
    }

    private static void heading(GraphicsContext g, String name) {
        BookArt.ribbon(g, MID, 224);
        PixelText.heading(g, name.toUpperCase(Locale.ROOT), MID, 236, 3, 196, Hud.INK);
    }

    /** One of the three numbers under the name; place counts from 0. */
    private static void chip(GraphicsContext g, int place, BookArt.Icon icon, String title,
            String value) {
        double x = MID - 148 + place * 100;
        BookArt.card(g, x, 284, 96, 46, new String[] {"#bfe4ec", "#fcd8c0", "#d8ecb0"}[place]);
        BookArt.icon(g, icon, x + 6, 293);
        boolean thai = Lang.isThai();
        PixelText.plain(g, title, x + 63, thai ? 296 : 295, 1, SOFT);
        double cell = Math.min(1.5, 1.5 * 54 / PixelText.width(value, 1.5));
        PixelText.plain(g, value, x + 63, thai ? 314 : 309, cell, Hud.INK);
    }

    /** A small taped photograph in the row under the numbers; the caption sits at its foot. */
    private static void snapshot(GraphicsContext g, double midX, double w, int place, String caption,
            Runnable picture) {
        g.save();
        g.translate(midX, 368);
        g.rotate(place % 2 == 0 ? -3 : 2);
        BookArt.card(g, -w / 2, -36, w, 74, "#ffffff");
        g.setFill(Color.web("#e8dcc0"));
        g.fillRect(-w / 2 + 6, -30, w - 12, 48);
        picture.run();
        double cell = Math.min(1, (w - 8) / PixelText.width(caption, 1));
        PixelText.plain(g, caption, 0, 23, cell, Hud.INK);
        g.restore();
        BookArt.tape(g, midX, 332, place % 2 == 0 ? -6 : 5);
    }

    /** The words at the foot of the page, in letters small enough for all of them to fit. */
    private static void note(GraphicsContext g, String text) {
        BookArt.card(g, MID - 142, 410, 284, 98, "#fff8d8");
        // Thai letters have their own height whatever the size, with marks over and under them.
        boolean thai = Lang.isThai();
        double size = 15;
        List<String> lines = Hud.wrap(text, 266, size);
        while (size > 9 && lines.size() * (thai ? 18 : 11 * Hud.cell(size)) > 90) {
            size -= 1;
            lines = Hud.wrap(text, 266, size);
        }
        double cell = Hud.cell(size);
        double step = thai ? 18 : 11 * cell;
        double first = 459 - lines.size() * step / 2 + step - 3;
        for (int i = 0; i < lines.size(); i++) {
            PixelText.line(g, lines.get(i).strip(), MID, first + i * step, cell, Hud.INK,
                    TextAlignment.CENTER);
        }
        BookArt.clip(g, MID - 138, 412);
    }

    private static void unknown(GraphicsContext g, String hint) {
        heading(g, "???");
        Hud.text(g, hint, MID, 320, 15, Hud.INK, TextAlignment.CENTER);
    }

    private void fishPage(GraphicsContext g, FishSpecies species) {
        FishLog log = state.getFishLog();
        int count = log.count(species);
        // The first look the player has really seen.
        int shown = 0;
        while (shown < 2 && count > 0 && !log.hasSeen(species, shown)) {
            shown++;
        }
        int skin = shown;
        window(g, () -> {
            g.setFill(Color.web("#bfe4ec"));
            g.fillRect(MID - 140, 78, 280, 138);
            g.setFill(Color.web("#9cd0dc"));
            g.fillRect(MID - 140, 178, 280, 38);
            g.setFill(Color.web("#e8d49c"));
            g.fillRect(MID - 140, 201, 280, 15);
            fish(g, species, skin, MID - 105, 94, 210, 102, count > 0);
        });
        if (count == 0) {
            unknown(g, "Catch one to learn about it");
            return;
        }
        heading(g, species.getDisplayName());
        int looks = 0;
        for (int k = 0; k < 3; k++) {
            looks += log.hasSeen(species, k) ? 1 : 0;
        }
        String price = Recipe.MENU.stream().filter(each -> each.species() == species).findFirst()
                .map(each -> "$" + Math.round(each.price() * species.getPriceFactor())).orElse("-");
        chip(g, 0, BookArt.Icon.HOOK, "Caught", Integer.toString(count));
        chip(g, 1, BookArt.Icon.PALETTE, "Looks", looks + "/3");
        chip(g, 2, BookArt.Icon.COIN, "Price", price);
        for (int k = 0; k < 3; k++) {
            int look = k;
            boolean seen = log.hasSeen(species, k);
            snapshot(g, MID - 100 + k * 100, 90, k, seen ? Integer.toString(k + 1) : "???",
                    () -> fish(g, species, look, -34, -28, 68, 44, seen));
        }
        note(g, story(STORIES, species.name()));
    }

    /** All three kinds of chest share one page, like the three looks of a fish. */
    private void chestPage(GraphicsContext g) {
        int opened = chestsOpened();
        Chest.Tier best = bestChest();
        window(g, () -> {
            g.setFill(Color.web("#9cd0dc"));
            g.fillRect(MID - 140, 78, 280, 138);
            g.setFill(Color.web("#e8d49c"));
            g.fillRect(MID - 140, 190, 280, 26);
            chest(g, best, MID - 105, 90, 210, 112, opened > 0);
        });
        if (opened == 0) {
            unknown(g, "Open one to learn about it");
            return;
        }
        heading(g, "Treasure chest");
        int kinds = 0;
        int least = Integer.MAX_VALUE;
        int most = 0;
        for (Chest.Tier tier : Chest.Tier.values()) {
            kinds += state.getFishLog().chestCount(tier) > 0 ? 1 : 0;
            least = Math.min(least, tier.worth()[0]);
            most = Math.max(most, tier.worth()[1]);
        }
        chip(g, 0, BookArt.Icon.HOOK, "Opened", Integer.toString(opened));
        chip(g, 1, BookArt.Icon.PALETTE, "Looks", kinds + "/3");
        chip(g, 2, BookArt.Icon.COIN, "Worth", "$" + least + "-" + most);
        for (Chest.Tier tier : Chest.Tier.values()) {
            int k = tier.ordinal();
            boolean seen = state.getFishLog().chestCount(tier) > 0;
            snapshot(g, MID - 100 + k * 100, 90, k, seen ? tier.getShare() + "%" : "???",
                    () -> chest(g, tier, -34, -28, 68, 44, seen));
        }
        note(g, story(STORIES, "CHEST"));
    }

    private int chestsOpened() {
        return Arrays.stream(Chest.Tier.values()).mapToInt(state.getFishLog()::chestCount).sum();
    }

    /** The rarest chest the player has opened, or the wooden one before any. */
    private Chest.Tier bestChest() {
        Chest.Tier best = Chest.Tier.WOOD;
        for (Chest.Tier tier : Chest.Tier.values()) {
            if (state.getFishLog().chestCount(tier) > 0) {
                best = tier;
            }
        }
        return best;
    }

    private void guestPage(GraphicsContext g, CustomerKind kind) {
        ServeLog log = state.getServeLog();
        int count = log.count(kind);
        int shown = 0;
        while (shown < 2 && count > 0 && !log.hasSeen(kind, shown)) {
            shown++;
        }
        int look = shown;
        window(g, () -> {
            g.save();
            g.translate(MID - 140 - 630, 78 - 8);
            PrepArt.kitchen(g);
            g.restore();
            guest(g, kind, look, MID, 86, 116.0 / GuestArt.HEIGHT, count > 0);
            Hud.planks(g, MID - 140, 204, 280, 12, "#8a5a34", "#4a2a16", 20);
        });
        if (count == 0) {
            unknown(g, "Serve them once to meet them");
            return;
        }
        heading(g, kind.getName());
        int looks = 0;
        for (int k = 0; k < 3; k++) {
            looks += log.hasSeen(kind, k) ? 1 : 0;
        }
        chip(g, 0, BookArt.Icon.HOOK, "Served", Integer.toString(count));
        chip(g, 1, BookArt.Icon.PALETTE, "Looks", looks + "/3");
        chip(g, 2, BookArt.Icon.COIN, "Paid", "$" + log.paid(kind));
        for (int k = 0; k < 3; k++) {
            int each = k;
            boolean seen = log.hasSeen(kind, k);
            snapshot(g, MID - 111 + k * 74, 68, k, seen ? Integer.toString(k + 1) : "???",
                    () -> guest(g, kind, each, 0, -29, 46.0 / GuestArt.HEIGHT, seen));
        }
        snapshot(g, MID + 111, 68, 3, "Favourite", () -> log.favourite(kind)
                .ifPresent(recipe -> ServedArt.centred(g, recipe, 0, -6, 0.34, false)));
        note(g, story(GUEST_STORIES, kind.name() + ".fact"));
    }

    private void foodPage(GraphicsContext g, Recipe recipe) {
        ServeLog log = state.getServeLog();
        int count = log.count(recipe);
        window(g, () -> woodTable(g));
        // over the frame rather than clipped by it, the flag and plate being a touch taller
        sticker(g, recipe, MID, 148, count > 0);
        if (count == 0) {
            unknown(g, "Sell it once to write it down");
            return;
        }
        heading(g, recipe.name());
        int stars = log.bestStars(recipe);
        chip(g, 0, BookArt.Icon.COIN, "Price", "$" + recipe.price());
        chip(g, 1, BookArt.Icon.HOOK, "Sold", Integer.toString(count));
        chip(g, 2, BookArt.Icon.STAR, "Best", stars + "/3");
        snapshot(g, MID - 100, 90, 0, "Needs",
                () -> fish(g, recipe.species(), 0, -34, -28, 68, 44, true));
        snapshot(g, MID, 90, 1, "Top guest", () -> log.topGuest(recipe)
                .ifPresent(kind -> guest(g, kind, 0, 0, -29, 46.0 / GuestArt.HEIGHT, true)));
        snapshot(g, MID + 100, 90, 2, "Earned",
                () -> PixelText.plain(g, "$" + log.earned(recipe), 0, -14, 2.5, Hud.INK));
        note(g, story(GUEST_STORIES, storyKey(recipe)));
    }

    /** What a customer says at the bar this visit. */
    static String talk(Customer customer) {
        return story(GUEST_STORIES, customer.kind().name() + ".say" + customer.talk());
    }

    /** The text in the chosen language; English entries end in ".en". */
    private static String story(Properties stories, String key) {
        return stories.getProperty(Lang.isThai() ? key : key + ".en", "");
    }

    private static String storyKey(Recipe recipe) {
        return switch (recipe.method()) {
            case BOIL -> recipe.soup().name();
            case TEMPURA -> "TEMPURA";
            case GRILL -> "GRILL";
            case SASHIMI -> recipe.species().getCategory().name();
        };
    }

    /** A customer drawn {@code size} pixels to a cell, standing at {@code middle}. */
    private static void guest(GraphicsContext g, CustomerKind kind, int look, double middle,
            double top, double size, boolean seen) {
        Image art = GuestArt.image(kind, look);
        g.save();
        g.setImageSmoothing(false);
        g.drawImage(seen ? art : Silhouette.of(art), middle - GuestArt.WIDTH * size / 2,
                top, GuestArt.WIDTH * size, GuestArt.HEIGHT * size);
        g.restore();
    }

    /** A creature as big as its box allows, so a small fish looks as large as a big one. */
    private static void fish(GraphicsContext g, FishSpecies species, int skin, double x, double y,
            double w, double h, boolean seen) {
        Image art = Sprites.creature(species, skin);
        Rectangle2D in = BOUNDS.computeIfAbsent(species, key -> bounds(art));
        double k = Math.min(w / in.getWidth(), h / in.getHeight());
        double dw = in.getWidth() * k;
        double dh = in.getHeight() * k;
        Image shown = seen ? art : Silhouette.of(art);
        g.save();
        g.setImageSmoothing(false);
        g.drawImage(shown, in.getMinX(), in.getMinY(), in.getWidth(), in.getHeight(),
                x + (w - dw) / 2, y + (h - dh) / 2, dw, dh);
        g.restore();
    }

    /** A chest as big as its box allows. */
    private static void chest(GraphicsContext g, Chest.Tier tier, double x, double y, double w,
            double h, boolean seen) {
        Image art = ChestArt.closed(tier);
        Rectangle2D in = CHEST_BOUNDS.computeIfAbsent(tier, key -> bounds(art));
        double k = Math.min(w / in.getWidth(), h / in.getHeight());
        double dw = in.getWidth() * k;
        double dh = in.getHeight() * k;
        g.save();
        g.setImageSmoothing(false);
        g.drawImage(seen ? art : Silhouette.of(art), in.getMinX(), in.getMinY(), in.getWidth(),
                in.getHeight(), x + (w - dw) / 2, y + (h - dh) / 2, dw, dh);
        g.restore();
    }

    private static Rectangle2D bounds(Image art) {
        PixelReader pixels = art.getPixelReader();
        int left = (int) art.getWidth();
        int top = (int) art.getHeight();
        int right = 0;
        int bottom = 0;
        for (int x = 0; x < art.getWidth(); x++) {
            for (int y = 0; y < art.getHeight(); y++) {
                if (pixels.getArgb(x, y) >>> 24 != 0) {
                    left = Math.min(left, x);
                    right = Math.max(right, x + 1);
                    top = Math.min(top, y);
                    bottom = Math.max(bottom, y + 1);
                }
            }
        }
        return new Rectangle2D(left, top, right - left, bottom - top);
    }
}
