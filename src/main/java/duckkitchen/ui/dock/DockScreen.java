package duckkitchen.ui.dock;

import duckkitchen.logic.fishing.Upgrade;
import duckkitchen.logic.cooking.Dish;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.customer.Customer;
import duckkitchen.logic.customer.Order;
import duckkitchen.logic.game.GameClock;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.prep.PreparedFish;
import duckkitchen.ui.art.CellGrid;
import duckkitchen.ui.art.DockArt;
import duckkitchen.ui.art.DockMotion;
import duckkitchen.ui.art.Soften;
import duckkitchen.ui.art.GuestArt;
import duckkitchen.ui.art.Lightning;
import duckkitchen.ui.art.MapArt;
import duckkitchen.ui.art.ServedArt;
import duckkitchen.ui.art.TicketArt;
import duckkitchen.ui.art.Rain;
import duckkitchen.ui.art.Sprites;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Interactable;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import duckkitchen.ui.fish.FishingScreen;
import duckkitchen.ui.fish.PrepScreen;
import duckkitchen.ui.kitchen.KitchenScreen;
import duckkitchen.ui.menu.PauseScreen;
import duckkitchen.ui.menu.Place;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/** The boat, the kitchen hut and the bar. The duck walks left and right between them. */
public class DockScreen extends BaseScreen {

    private final Lightning lightning = new Lightning(false);
    private static final double TALK_W = 430;
    private static final int TICKET_BOTTOM = 250;
    private static final Color TICKET_INK = Color.web("#1d1420");
    /** Colour of the method's name, by its tab in the kitchen. */
    private static final Color[] TICKET_METHOD = {Color.web("#a81810"), Color.web("#1c5088"),
        Color.web("#6c4018"), Color.web("#7c4400")};
    /** Height of the tip of the speech bubble's tail. */
    private static final double TALK_TIP = 240;
    /** The bubble closes when the duck walks this far from the seat. */
    private static final double TALK_RANGE = 90;
    private static final double FLOOR = 430;
    /** Feet of the duck inside the boat, below the rail. */
    private static final double DECK = 399;
    /** Top of the boat's rail; what is below it hides the duck. */
    private static final double RAIL = 378;
    /** Where the duck starts to step up, then the two ends of the gangway. */
    private static final double STEP_UP = 294;
    private static final double GANGWAY_TOP = 324;
    private static final double GANGWAY_FOOT = 393;
    private static final double WALK_SPEED = 240;
    private static final double REACH = 52;
    private static final double BOAT_X = 140;
    /** Side of one cell of the scene on screen. */
    private static final int CELL = 3;
    /** Where the scene's first column and last column lie along the dock, with three chairs. */
    private static final double SCENE_X = -90 - DockArt.LEFT * CELL;
    private static final double WORLD_W = 1350;
    private static final double KITCHEN_X = 530;
    private static final double SHOP_X = 706;
    private static final double SEAT_X = 840;
    /** Where the counter ends while it has three chairs. */
    private static final double BAR_END = 1344;
    /** Screen pixels to one pixel of a softened scene. */
    private static final double FINE = CELL / 2.0;
    /** How closely each depth follows the dock as the camera moves: 0 stands still, 1 is the dock. */
    private static final double[] DEPTH = {0, 0.15, 0.35, 1, 0.65, 1, 1, 1};
    /** Only the last few are kept: each is some 12 MB of pictures, and there are dozens in all. */
    private static final Map<String, Scenery> SCENES = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Scenery> eldest) {
            return size() > 6;
        }
    };

    /** The painted depths of one place at one hour, and the posts its water laps. */
    private record Scenery(Image[] layers, List<Double> posts) {
    }

    private static final double WALK_MAX = 1250;

    private final Set<KeyCode> pressed = new HashSet<>();
    private final List<Interactable> spots = new ArrayList<>();
    private double duckX = 300;
    private int facing = 1;
    private boolean walking;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     */
    public DockScreen(Navigator navigator, GameState state) {
        super(navigator, state);
        spots.add(new Boat());
        spots.add(new KitchenDoor());
        spots.add(new TackleStall());
        // Every chair there can ever be; one not bought yet has nobody in it.
        for (int seat = 0; seat < (int) Upgrade.SEATS.value(Upgrade.SEATS.getMaxLevel()); seat++) {
            spots.add(new Seat(seat));
        }
    }

    private final class Boat implements Interactable {
        @Override
        public double x() {
            return BOAT_X;
        }

        @Override
        public String prompt() {
            return "E Scale fish   Space Go fishing";
        }

        @Override
        public void interact() {
            navigator.show(new PrepScreen(navigator, state));
        }
    }

    private final class KitchenDoor implements Interactable {
        @Override
        public double x() {
            return KITCHEN_X;
        }

        @Override
        public String prompt() {
            return "E Enter kitchen";
        }

        @Override
        public void interact() {
            navigator.show(new KitchenScreen(navigator, state));
        }
    }

    /** The customer whose speech bubble is open, or null. */
    private Customer talking;

    private final class Seat implements Interactable {
        private final int index;

        Seat(int index) {
            this.index = index;
        }

        @Override
        public double x() {
            return seatX(index);
        }

        @Override
        public String prompt() {
            Customer customer = state.getBar().getCustomer(index);
            if (customer == null) {
                return "";
            }
            if (!customer.order().isAccepted()) {
                return "E Take order";
            }
            return state.dishFor(index).isPresent() ? "E Serve" : "E Talk";
        }

        @Override
        public void interact() {
            Customer customer = state.getBar().getCustomer(index);
            if (customer == null) {
                return;
            }
            Order order = customer.order();
            if (!order.isAccepted()) {
                order.accept(state.getClock().getElapsedSeconds());
                showMessage(customer.kind().getName() + " orders " + order.getRecipe().name());
                Audio.play(Audio.Sfx.BELL);
                return;
            }
            if (state.dishFor(index).isEmpty()) {
                // A second press puts the bubble away.
                talking = talking == customer ? null : customer;
                return;
            }
            int paid = state.serve(index);
            talking = null;
            Audio.play(paid > 0 ? Audio.Sfx.COIN : Audio.Sfx.ERROR);
            showMessage(paid > 0
                    ? customer.kind().getName() + ": Delicious!  +$" + paid
                    : "No " + order.getRecipe().name() + " ready yet");
        }
    }

    private final class TackleStall implements Interactable {
        @Override
        public double x() {
            return SHOP_X;
        }

        @Override
        public String prompt() {
            return "E Tackle shop";
        }

        @Override
        public void interact() {
            navigator.show(new ShopScreen(navigator, state, DockScreen.this));
        }
    }

    /** @return the name on the signs; the player chooses it when a game starts */
    private String shopName() {
        return state.getShopName().isEmpty() ? "DUCK" : state.getShopName();
    }

    private static final double BOOK_W = 130;

    private double seatX(int seat) {
        int count = state.getBar().getSeatCount();
        return SEAT_X + seat * (count <= 3 ? 160 : count == 4 ? 120 : 108);
    }

    /** How much longer the counter, the pier and the world are than with three chairs. */
    private double stretch() {
        double over = seatX(state.getBar().getSeatCount() - 1) + 84 - BAR_END;
        return Math.ceil(Math.max(0, over) / CELL) * CELL;
    }

    /** The camera follows the duck along the dock. */
    private double cameraX() {
        return Math.clamp(duckX - WIDTH / 2.0, SCENE_X, WORLD_W + stretch() - WIDTH);
    }

    private Optional<Interactable> nearest() {
        return spots.stream().filter(spot -> Math.abs(spot.x() - duckX) <= REACH).findFirst();
    }

    /** The books button sits just left of the day and money box. */
    private double bookX() {
        return Hud.statusLeft(state) - 8 - BOOK_W;
    }

    @Override
    public void onShow() {
        pressed.clear();
        OrderPanel.leave();
    }

    @Override
    public void keyPressed(KeyCode key) {
        pressed.add(key);
        if (key == KeyCode.E) {
            nearest().ifPresent(Interactable::interact);
        } else if (key == KeyCode.B) {
            navigator.show(new DexScreen(navigator, state, this));
        } else if (key == KeyCode.ESCAPE) {
            navigator.show(new PauseScreen(navigator, state, this));
        } else if (key == KeyCode.SPACE) {
            if (Math.abs(duckX - BOAT_X) <= REACH) {
                navigator.show(new FishingScreen(navigator, state));
            } else {
                showMessage("Walk to the boat first");
            }
        }
    }

    @Override
    public void keyReleased(KeyCode key) {
        pressed.remove(key);
    }

    @Override
    protected void update(double seconds) {
        int right = pressed.contains(KeyCode.D) || pressed.contains(KeyCode.RIGHT) ? 1 : 0;
        int left = pressed.contains(KeyCode.A) || pressed.contains(KeyCode.LEFT) ? 1 : 0;
        int direction = right - left;
        walking = direction != 0;
        if (walking) {
            facing = direction;
        }
        duckX = Math.clamp(duckX + direction * WALK_SPEED * seconds, 110, WALK_MAX + stretch());
    }

    @Override
    protected void draw(GraphicsContext g) {
        double wet = state.getWeather().getIntensity();
        boolean snow = state.getWeather().isSnowing();
        // paint the sea under the boat now, and the next hour's, so that fishing starts at once
        GameClock.Phase phase = state.getClock().getPhase();
        MapArt.prepare(Place.selected(), phase);
        MapArt.prepare(Place.selected(),
                GameClock.Phase.values()[(phase.ordinal() + 1) % GameClock.Phase.values().length]);
        Scenery dry = scene(false, snow);
        Scenery rainy = wet > 0 ? scene(true, false) : null;
        double time = state.getClock().getElapsedSeconds();
        g.setImageSmoothing(false);
        drawFar(g, dry, rainy, wet, time);
        // behind the dock, so that the bolt falls out at sea
        if (wet > 0.5 && Lightning.thunders(state.getWeather().getRainLength())) {
            lightning.draw(g, time, Place.selected().map());
        }
        g.save();
        g.translate(-cameraX(), 0);
        drawGuests(g);
        // the mermaid on her rock at the far left
        double bob = Math.sin(time * 1.2) * 1.5;
        g.drawImage(Sprites.mermaid(), SCENE_X + 2, 309 + bob, 120, 135);
        layer(g, dry, rainy, wet, 7, SCENE_X, 0);
        drawSigns(g);
        drawJumpingFish(g, state.getClock().getElapsedSeconds());
        drawDuck(g);
        g.restore();
        if (snow) {
            Rain.snow(g);
        }
        Rain.dock(g, wet, SCENE_X - cameraX(), (int) stretch() / CELL,
                state.getClock().getPhase() == GameClock.Phase.NIGHT);
        // after the weather, so that the words stay readable
        g.save();
        g.translate(-cameraX(), 0);
        drawOrders(g);
        drawPrompt(g);
        g.restore();
        drawHud(g);
    }

    /** Everything behind the guests, the far things sliding more slowly than the dock. */
    private void drawFar(GraphicsContext g, Scenery dry, Scenery rainy, double wet, double time) {
        double camera = cameraX() - SCENE_X;
        double wide = dry.layers()[1].getWidth() * FINE;
        for (int i = 0; i < 7; i++) {
            double x = -camera * DEPTH[i];
            double y = i == 6 ? boatBob(time) : 0;
            if (i == 1) {
                // the clouds drift, and come round again from the left
                x = Math.floorMod((int) (x + time * 12), (int) wide) - wide;
                layer(g, dry, rainy, wet, i, x + wide, y);
            }
            if (i == 3) {
                DockMotion.water(g, dry.layers()[i], x, FINE, time);
                if (rainy != null) {
                    g.setGlobalAlpha(wet);
                    DockMotion.water(g, rainy.layers()[i], x, FINE, time);
                    g.setGlobalAlpha(1);
                }
                DockMotion.life(g, camera, time);
                if (Place.selected().map() == 2) {
                    DockMotion.jellies(g, camera, time);
                }
            } else {
                layer(g, dry, rainy, wet, i, x, y);
            }
            if (i == 5) {
                DockMotion.rings(g, dry.posts(), camera, time);
            }
        }
        DockMotion.gull(g, camera, time);
    }

    /** @return the dock for this place, hour and weather, painted once and kept */
    private Scenery scene(boolean wet, boolean snow) {
        int map = Place.selected().map();
        int time = switch (state.getClock().getPhase()) {
            case MORNING -> 3;
            case NOON -> 0;
            case EVENING -> 1;
            case NIGHT -> 2;
        };
        int more = (int) stretch() / CELL;
        return SCENES.computeIfAbsent(map + " " + time + " " + wet + " " + snow + " " + more, key -> {
            CellGrid[] cells = DockArt.scene(map, time, wet, snow, more);
            Image[] layers = new Image[cells.length];
            for (int i = 0; i < cells.length; i++) {
                layers[i] = Soften.image(cells[i]);
            }
            return new Scenery(layers, DockMotion.posts(cells[7]));
        });
    }

    /** One depth of the dock, with the rainy picture fading in over the dry one. */
    private static void layer(GraphicsContext g, Scenery dry, Scenery rainy, double wet, int depth,
            double x, double y) {
        CellGrid.stamp(g, dry.layers()[depth], x, y, FINE);
        if (rainy != null) {
            g.setGlobalAlpha(wet);
            CellGrid.stamp(g, rainy.layers()[depth], x, y, FINE);
            g.setGlobalAlpha(1);
        }
    }

    private void drawGuests(GraphicsContext g) {
        for (int seat = 0; seat < state.getBar().getSeatCount(); seat++) {
            Customer customer = state.getBar().getCustomer(seat);
            if (customer != null) {
                CellGrid.stamp(g, GuestArt.image(customer.kind(), customer.look()),
                        seatX(seat) - GuestArt.WIDTH, 252, 2);
            }
        }
    }

    /** The shop's name over the kitchen door and the word on the stall. */
    private void drawSigns(GraphicsContext g) {
        Color ink = Color.web("#fff3dc");
        PixelText.heading(g, shopName(), 507, 306, 3, 144, ink);
        PixelText.heading(g, "SHOP", 705, 256, 3, 90, ink);
    }

    /** A fish that leaps out of the water in front of the pier every few seconds. */
    private void drawJumpingFish(GraphicsContext g, double time) {
        double period = 6;
        long jump = (long) (time / period);
        double t = time % period;
        if (t > 1.4) {
            return;
        }
        double p = t / 1.4;
        FishSpecies[] kinds = {FishSpecies.SALMON, FishSpecies.MACKEREL, FishSpecies.CLOWNFISH,
            FishSpecies.SEA_BASS};
        double x = cameraX() + 540 + (jump * 211) % 300 + p * 60;
        double y = 500 - Math.sin(p * Math.PI) * 85;
        g.save();
        g.translate(x, y);
        g.rotate((p - 0.5) * -80);
        g.drawImage(Sprites.creature(kinds[(int) (jump % kinds.length)]), -28, -17, 56, 34);
        g.restore();
        if (p < 0.12 || p > 0.88) {
            g.setStroke(Color.web("#ffffff", 0.7));
            g.setLineWidth(2);
            g.strokeOval(x - 16, 496, 32, 8);
        }
    }

    /** A ticket over everyone still waiting to order; the one the duck stands by opens up. */
    private void drawOrders(GraphicsContext g) {
        int near = orderBesideDuck();
        for (int seat = 0; seat < state.getBar().getSeatCount(); seat++) {
            Customer customer = state.getBar().getCustomer(seat);
            if (customer != null && !customer.order().isAccepted() && seat != near) {
                drawTicket(g, seatX(seat), customer.order().getRecipe(), false);
            }
        }
        // Last, so the open one lies over its neighbours.
        if (near >= 0) {
            drawTicket(g, seatX(near), state.getBar().getCustomer(near).order().getRecipe(), true);
        }
    }

    /** @return the seat within reach whose order is not taken yet, or -1 */
    private int orderBesideDuck() {
        for (int seat = 0; seat < state.getBar().getSeatCount(); seat++) {
            Customer customer = state.getBar().getCustomer(seat);
            if (customer != null && !customer.order().isAccepted()
                    && Math.abs(seatX(seat) - duckX) <= REACH) {
                return seat;
            }
        }
        return -1;
    }

    /** The plate, the fish's name and how it is cooked; a little larger and with its sauces when open. */
    private static void drawTicket(GraphicsContext g, double x, Recipe recipe, boolean open) {
        int wide = open ? 68 : 56;
        int high = open ? 94 : 80;
        int bottom = open ? TICKET_BOTTOM + 10 : TICKET_BOTTOM;
        int top = bottom - 2 * high;
        TicketArt.draw(g, x, bottom, wide, high);
        ServedArt.draw(g, recipe, x, top + (open ? 74 : 62), open ? 0.55 : 0.45, open);
        String method = recipe.soup() == null ? recipe.method().getDishWord()
                : recipe.soup().getDishWord();
        PixelText.heading(g, recipe.species().getDisplayName(), x, top + (open ? 112 : 94),
                open ? 1.6 : 1.3, 2 * wide - 24, TICKET_INK);
        PixelText.heading(g, method, x, top + (open ? 137 : 114), open ? 1.85 : 1.5, 2 * wide - 28,
                TICKET_METHOD[recipe.method().getTab()]);
    }

    private void drawDuck(GraphicsContext g) {
        double bounce = walking
                ? Math.abs(Math.sin(state.getClock().getElapsedSeconds() * 12)) * 5 : 0;
        // on the boat the duck rises and falls with it
        double bob = boatBob(state.getClock().getElapsedSeconds()) * (1 - downGangway(duckX));
        double floor = duckFloor(duckX) + bob;
        double top = floor - 110 - bounce;
        g.save();
        if (duckX < GANGWAY_TOP) {
            // the side of the hull is in front of the legs
            g.beginPath();
            g.rect(duckX - 60, top - 10, 120, RAIL + bob - top + 10);
            g.clip();
        }
        g.setFill(Color.web("#241a46", 0.35));
        g.fillOval(duckX - 48, floor - 10, 96, 15);
        if (walking) {
            g.drawImage(Sprites.duckSide(), duckX - 56 * facing, top, 112 * facing, 112);
        } else {
            g.drawImage(Sprites.duckFront(), duckX - 56, top, 112, 112);
        }
        g.restore();
    }

    private static double boatBob(double time) {
        return Math.round(Math.sin(time * 2.4) * 2) * 2;
    }

    /** @return 0 at the top of the gangway or before it, 1 at its foot or past it */
    private static double downGangway(double x) {
        return Math.clamp((x - GANGWAY_TOP) / (GANGWAY_FOOT - GANGWAY_TOP), 0, 1);
    }

    /** @return height of the duck's feet: deck, a step up to the rail, down the gangway, pier */
    static double duckFloor(double x) {
        if (x <= GANGWAY_TOP) {
            return DECK + (RAIL - DECK) * Math.clamp((x - STEP_UP) / (GANGWAY_TOP - STEP_UP), 0, 1);
        }
        return RAIL + (FLOOR - RAIL) * downGangway(x);
    }

    /** The speech bubble, or else what pressing a key would do here. */
    private void drawPrompt(GraphicsContext g) {
        if (drawTalk(g)) {
            return;
        }
        nearest().map(Interactable::prompt)
                .filter(prompt -> !prompt.isEmpty())
                .ifPresent(prompt -> {
                    // Kept between the storage lists on the left and the order list on the right.
                    double half = PixelText.width(prompt.toUpperCase(Locale.ROOT), 2) / 2;
                    double x = Math.clamp(duckX, cameraX() + 200 + half,
                            cameraX() + WIDTH - 200 - half);
                    Hud.pixelCentered(g, prompt, x, orderBesideDuck() >= 0 ? 12 : 200);
                });
    }

    /** The speech bubble over the customer being talked to, while the duck stays by them. */
    private boolean drawTalk(GraphicsContext g) {
        for (int seat = 0; talking != null && seat < state.getBar().getSeatCount(); seat++) {
            if (state.getBar().getCustomer(seat) == talking
                    && Math.abs(duckX - seatX(seat)) < TALK_RANGE) {
                speech(g, seatX(seat), talking);
                return true;
            }
        }
        talking = null;
        return false;
    }

    /** A pixel speech bubble whose tail points down at the customer. */
    private void speech(GraphicsContext g, double x, Customer customer) {
        List<String> lines = Hud.wrap(DexScreen.talk(customer), TALK_W - 36, 16);
        double h = 52 + 22 * lines.size();
        double left = Math.max(cameraX() + 12, Math.min(cameraX() + WIDTH - 12 - TALK_W,
                x - TALK_W / 2));
        double top = TALK_TIP - 16 - h;
        g.setFill(Color.web("#2a1a18"));
        g.fillRect(left + 6, top, TALK_W - 12, h);
        g.fillRect(left, top + 6, TALK_W, h - 12);
        g.fillRect(left + 3, top + 3, TALK_W - 6, h - 6);
        g.setFill(Color.web("#fff4e0"));
        g.fillRect(left + 9, top + 4, TALK_W - 18, h - 8);
        g.fillRect(left + 4, top + 9, TALK_W - 8, h - 18);
        for (int i = 0; i < 4; i++) {
            g.setFill(Color.web("#2a1a18"));
            g.fillRect(x - 14 + i * 4, top + h + i * 4, 28 - i * 8, 4);
            g.setFill(Color.web("#fff4e0"));
            if (i < 3) {
                g.fillRect(x - 10 + i * 4, top + h + i * 4 - 4, 20 - i * 8, 4);
            }
        }
        Hud.label(g, customer.kind().getName(), left + 18, top + 24, 15);
        for (int i = 0; i < lines.size(); i++) {
            Hud.label(g, lines.get(i), left + 18, top + 50 + 22 * i, 16);
        }
        Hud.text(g, "E ▸", left + TALK_W - 16, top + h - 10, 13, Color.web("#a8703a"),
                TextAlignment.RIGHT);
    }

    @Override
    protected void drawMessage(GraphicsContext g, String text) {
        Hud.pixelCentered(g, text, WIDTH / 2, 110);
    }

    private final Set<String> folded = new HashSet<>();
    private final Map<String, Double> headerTops = new LinkedHashMap<>();

    @Override
    public void mouseMoved(double x, double y) {
        OrderPanel.hover(state, x, y);
    }

    @Override
    public void mousePressed(double x, double y) {
        if (x >= bookX() && x <= bookX() + BOOK_W && y >= 12 && y <= 40) {
            navigator.show(new DexScreen(navigator, state, this));
            return;
        }
        OrderPanel.click(state, OrderPanel.Place.DOCK, x, y);
        for (Map.Entry<String, Double> header : headerTops.entrySet()) {
            if (x >= 12 && x <= 188 && y >= header.getValue() - 2 && y <= header.getValue() + 22) {
                if (!folded.remove(header.getKey())) {
                    folded.add(header.getKey());
                }
            }
        }
    }

    private void drawHud(GraphicsContext g) {
        Hud.pixelStatus(g, state);
        // The fish dictionary, just left of the day box. B opens it too.
        g.setFill(Hud.INK);
        double bookX = bookX();
        g.fillRect(bookX, 12, BOOK_W, 28);
        g.setFill(Color.web("#4a3228"));
        g.fillRect(bookX + 2, 14, BOOK_W - 4, 24);
        PixelText.shadowed(g, "Books", bookX + BOOK_W / 2, 19, 2, Color.WHITE,
                javafx.scene.text.TextAlignment.CENTER);
        double y = 12;
        y = storage(g, y, "Fish", state.getBag().size(), state.getBag().getCapacity(),
                Color.web("#378add"), List.of(), false);
        Map<FishSpecies, Integer> fish = new LinkedHashMap<>();
        for (PreparedFish prepared : state.getPreparedFish().getItems()) {
            fish.merge(prepared.species(), 1, Integer::sum);
        }
        List<Hud.Row> fishRows = new ArrayList<>();
        fish.forEach((species, count) ->
                fishRows.add(new Hud.Row(species, species.getDisplayName(), count, false)));
        y = storage(g, y, "Prepared", state.getPreparedFish().size(),
                state.getPreparedFish().getCapacity(), Color.web("#5c9a52"), fishRows, true);
        Map<Recipe, Integer> menu = new LinkedHashMap<>();
        for (Dish dish : state.getDishes().getItems()) {
            menu.merge(dish.recipe(), 1, Integer::sum);
        }
        List<Hud.Row> dishRows = new ArrayList<>();
        menu.forEach((recipe, count) ->
                dishRows.add(new Hud.Row(recipe.species(), recipe.name(), count, true)));
        storage(g, y, "Dishes", state.getDishes().size(), state.getDishes().getCapacity(),
                Color.web("#e8834f"), dishRows, true);
        OrderPanel.draw(g, state, OrderPanel.Place.DOCK, order -> false);
    }

    /**
     * One storage: a title with a thin meter and, when {@code detailed}, a grey box with a line for
     * each kind in it. Clicking the title of a detailed storage folds it.
     *
     * @return where the next storage starts
     */
    private double storage(GraphicsContext g, double top, String name, int value, int max,
            Color color, List<Hud.Row> rows, boolean detailed) {
        String sign = !detailed ? "" : folded.contains(name) ? "+ " : "- ";
        Hud.storage(g, top, sign + name, value, max, color);
        if (!detailed) {
            return top + 30;
        }
        headerTops.put(name, top);
        if (folded.contains(name) || rows.isEmpty()) {
            return top + 30;
        }
        return Hud.storageRows(g, top + 26, rows) + 10;
    }
}
