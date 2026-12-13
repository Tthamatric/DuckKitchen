package duckkitchen.ui.kitchen;

import duckkitchen.logic.cooking.BoilJob;
import duckkitchen.logic.cooking.CookingJob;
import duckkitchen.logic.cooking.Ingredient;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.cooking.SashimiJob;
import duckkitchen.logic.cooking.Soup;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.prep.HoldTask;
import duckkitchen.ui.art.BoilArt;
import duckkitchen.ui.art.IngredientArt;
import duckkitchen.ui.art.PrepArt;
import duckkitchen.ui.art.SashimiArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * Boiling soup by hand: slice the fish, chop what goes in that soup, put everything in the pot,
 * season it and stir with the ladle.
 */
public class BoilScreen extends CookingScreen {

    private static final int SLICES = 5;
    private static final double SHAKE_SECONDS = 0.7;
    private static final double FINISH_SECONDS = 3.2;
    private static final double[] VEG_PLACES = {222, 322, 638, 738};
    private static final double VEG_Y = 150;
    /** Where the packet of seasoning stands. */
    private static final double PACKET_X = 228;
    private static final double PACKET_Y = 336;
    /** Bits of one ingredient that go in: as many as the knife made. */
    private static final int BITS = 3;
    private static final double POT_X = BoilArt.POT_X;
    private static final double POT_Y = BoilArt.POT_Y;

    /** A piece of fish (vegetable -1) or a bit of an ingredient in the soup. */
    private static final class Floating {
        private final int vegetable;
        private final double x;
        private final double y;
        private final double turn;
        /** How far above the soup it still is. */
        private double height;
        private double speed;

        Floating(int vegetable, double x, double y, double turn, double height) {
            this.vegetable = vegetable;
            this.x = x;
            this.y = y;
            this.turn = turn;
            this.height = height;
        }
    }

    private final BoilJob job;
    /** The twig being picked, or null while the knife is in use. */
    private GojiPick goji;
    /** The muddy oyster being scrubbed, or null once it is clean or for anything else. */
    private OysterScrub scrub;
    private final List<Floating> floats = new ArrayList<>();
    /** Splashed drops: {x, y, speed across, speed down, life}. */
    private final List<double[]> drops = new ArrayList<>();
    /** Rings on the soup: {x, y, age}. */
    private final List<double[]> ripples = new ArrayList<>();
    private final Random random = new Random();
    private boolean holdingVegetables;
    private boolean holdingSeasoning;
    /** True while the spoon has something on it. */
    private boolean loaded;
    /** True while the bottle is tipped. */
    private boolean tipped;
    /** Filled and let go like the sauces, only for soups that take something poured. */
    private final HoldTask bottle = new HoldTask(List.of(new double[] {POT_X, POT_Y}));
    private int spills;
    private double lastAngle;
    private boolean holdingPiece;
    private int heldVegetable = -1;
    private boolean stirring;
    private double lastX;
    private double lastY;
    private double stirred;
    private double shake;
    /** How long the vegetable boards still take to drop into place. */
    private double pop;
    private double time;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param seat seat whose order is cooked
     */
    public BoilScreen(Navigator navigator, GameState state, int seat) {
        super(navigator, state, seat);
        this.job = new BoilJob(recipe.species(), recipe.soup());
        if (recipe.species() == FishSpecies.OYSTER) {
            layStrips(SashimiArt.closedOyster(), 2);
            scrub = new OysterScrub();
            showMessage("Drag the brush over the shell until it is clean");
        } else {
            layLines(SashimiArt.block(recipe.species()), SLICES);
            boolean slices = SashimiJob.needsKnife(recipe.species())
                    || recipe.species() == FishSpecies.JELLYFISH;
            showMessage(slices ? "Drag the knife down a dashed line"
                    : "Slide the knife along the lines to free it from the shell");
        }
    }

    private void nextVegetable() {
        Ingredient next = job.getChops().get(job.getChopped());
        if (next == Ingredient.GOJI) {
            // goji is not cut: its berries are picked off the twig
            goji = new GojiPick();
            showMessage(IngredientArt.message(next));
        } else {
            layIngredient(next);
        }
    }

    private Ingredient ingredient(int index) {
        return job.getIngredients().get(index);
    }

    private Soup.Style style() {
        return recipe.soup().getStyle();
    }

    /** The colour of the seasoning and the short word on its tab. */
    private String[] seasoning() {
        return switch (recipe.soup()) {
            case TOM_YUM -> new String[] {"#e0481c", "TOM YUM"};
            case KAENG_SOM -> new String[] {"#e8601c", "KAENG SOM"};
            case MISO -> new String[] {"#c8903c", "MISO"};
            case CREAM -> new String[] {"#fffbe8", "MILK"};
            case SOY_HOTPOT -> new String[] {"#5a2c14", "SOY"};
            case MAEUNTANG -> new String[] {"#c01c12", "GOCHUJANG"};
            case CLEAR, HERBAL -> new String[] {"#ffffff", "SALT"};
            case SESAME -> new String[] {"#8a4a14", "SESAME"};
        };
    }

    /** The shaker, packet or bottle of this soup. */
    private Image seasoningImage() {
        return switch (recipe.soup()) {
            case CREAM -> SashimiArt.drawBottle("#3a6ac8", "#fffbe8", "#8cc0f0");
            case SOY_HOTPOT -> SashimiArt.SOY_BOTTLE;
            case TOM_YUM, KAENG_SOM, MISO, MAEUNTANG -> BoilArt.tub(seasoning()[0]);
            case CLEAR, HERBAL -> BoilArt.SALT_ICON;
            case SESAME -> SashimiArt.drawBottle("#d8a838", "#8a4a14", "#f0d890");
        };
    }

    private void seasonMessage() {
        showMessage(switch (style()) {
            case SHAKE -> "Click the salt, then shake it over the pot three times";
            case SPOON -> "Click the tub for a spoonful, then click the pot";
            case POUR -> "Take the bottle and hold it over the pot";
        });
    }

    private void simmerStarts() {
        holdingSeasoning = false;
        tipped = false;
        showMessage("Stir slowly, clockwise, without stopping");
    }

    private boolean cutting() {
        return job.getPhase() == BoilJob.Phase.CUT || job.getPhase() == BoilJob.Phase.CHOP;
    }

    @Override
    protected CookingJob job() {
        return job;
    }

    private static boolean overPot(double x, double y) {
        return Math.abs(x - POT_X) < 160 && y > 110 && y < 370;
    }

    private static boolean inTab(double x, double y, int row) {
        double top = TAB_Y + row * TAB_GAP;
        return x >= TAB_RIGHT && x <= TAB_RIGHT + TAB_W && y >= top && y <= top + TAB_H;
    }

    private static double[] pieceSpot(int index) {
        return new double[] {215 + index * 115, 160};
    }

    /** The nearest point on the soup, where the bowl of the ladle dips in. */
    private static double[] inSoup(double x, double y) {
        double far = Math.hypot((x - POT_X) / 130, (y - POT_Y) / 45);
        return far <= 1 ? new double[] {x, y}
                : new double[] {POT_X + (x - POT_X) / far, POT_Y + (y - POT_Y) / far};
    }

    @Override
    protected void press(double x, double y) {
        switch (job.getPhase()) {
            case CUT, CHOP -> {
                if (scrub != null) {
                    scrub.press(x, y);
                } else if (goji == null) {
                    knife.press(x, y);
                } else if (goji.press(x, y)) {
                    Audio.play(Audio.Sfx.PICK);
                }
            }
            case POT_IN -> {
                for (int i = 0; i < job.getPieces(); i++) {
                    double[] spot = pieceSpot(i);
                    holdingPiece |= Math.abs(x - spot[0]) < 55 && Math.abs(y - spot[1]) < 60;
                }
                if (holdingPiece) {
                    Audio.play(Audio.Sfx.PICK);
                }
            }
            case VEGETABLES -> pickVegetable(x, y);
            case SEASON -> pressSeason(x, y);
            case SIMMER -> {
                if (overPot(x, y)) {
                    stirring = true;
                    lastX = x;
                    lastY = y;
                    lastAngle = angle(x, y);
                }
            }
            case DONE -> {
            }
        }
    }

    private void pressSeason(double x, double y) {
        // The thing standing on the table is picked up by clicking it; the tab does the same.
        boolean onItem = Math.abs(x - PACKET_X) < 70 && Math.abs(y - PACKET_Y) < 70;
        if (inTab(x, y, 1) || onItem && (!holdingSeasoning || style() == Soup.Style.SPOON)) {
            holdingSeasoning = true;
            loaded = onItem && style() == Soup.Style.SPOON;
            Audio.play(Audio.Sfx.PICK);
            return;
        }
        if (!holdingSeasoning || !overBoard()) {
            return;
        }
        switch (style()) {
            case SHAKE -> {
                if (shake <= 0 && overPot(x, y + 70)) {
                    shake = SHAKE_SECONDS;
                    Audio.play(Audio.Sfx.SHAKE);
                }
            }
            case SPOON -> scoop(x, y);
            case POUR -> {
                if (linesUp(POT_X, POT_Y)) {
                    tipped = true;
                    bottle.press(POT_X, POT_Y);
                } else {
                    showMessage("Bring the bottle over the pot");
                }
            }
        }
    }

    /** Empties the spoon: into the pot is one spoonful, anywhere else is a mess. */
    private void scoop(double x, double y) {
        if (!loaded) {
            return;
        }
        loaded = false;
        if (overPot(x, y)) {
            double[] at = inSoup(x, y);
            ripples.add(new double[] {at[0], at[1], 0});
            splash(at[0], at[1], 5);
            Audio.play(Audio.Sfx.PLOP);
            job.addDose();
            if (job.getPhase() == BoilJob.Phase.SIMMER) {
                simmerStarts();
            }
        } else {
            job.addMistakes(1);
            spill(x, y);
        }
    }

    private void pickVegetable(double x, double y) {
        if (inTab(x, y, 0)) {
            if (!holdingVegetables) {
                holdingVegetables = true;
                pop = 0.25;
                Audio.play(Audio.Sfx.CLICK);
                showMessage("Pick them up and drop them in");
            }
            return;
        }
        for (int i = 0; holdingVegetables && i < BoilJob.VEGETABLE_COUNT; i++) {
            if (!job.isAdded(i) && Math.abs(x - VEG_PLACES[i]) < 46 && Math.abs(y - VEG_Y) < 42) {
                heldVegetable = i;
                Audio.play(Audio.Sfx.PICK);
            }
        }
    }

    @Override
    public void mouseDragged(double x, double y) {
        mouseMoved(x, y);
        if (scrub != null) {
            if (scrub.drag(x, y)) {
                Audio.play(Audio.Sfx.STIR);
            }
        } else if (cutting() && goji == null) {
            dragKnife(x, y);
        } else if (stirring && overPot(x, y)) {
            stir(x, y);
        }
    }

    /** How far round the pot the mouse is, the pot being a flattened circle. */
    private static double angle(double x, double y) {
        return Math.atan2((y - POT_Y) / BoilArt.POT_RY, (x - POT_X) / BoilArt.POT_RX);
    }

    private void stir(double x, double y) {
        double moved = Math.hypot(x - lastX, y - lastY);
        lastX = x;
        lastY = y;
        stirred += moved;
        if (stirred > 70) {
            stirred = 0;
            double[] at = inSoup(x, y);
            ripples.add(new double[] {at[0], at[1], 0});
            splash(at[0], at[1], 2);
            Audio.play(Audio.Sfx.STIR);
        }
        double now = angle(x, y);
        double turn = Math.IEEEremainder(now - lastAngle, 2 * Math.PI);
        lastAngle = now;
        // Right in the middle the angle jumps about and means nothing.
        if (Math.hypot((x - POT_X) / BoilArt.POT_RX, (y - POT_Y) / BoilArt.POT_RY) > 0.2) {
            react(job.stir(turn));
        }
    }

    /** Says what the pot did not like. */
    private void react(BoilJob.Stir result) {
        switch (result) {
            case FINE -> {
            }
            case TOO_FAST -> warn("Slower!");
            case WRONG_WAY -> warn("The other way, clockwise!");
            case STOPPED -> warn("Keep stirring!");
            case OVERCOOKED -> {
                stirring = false;
                warn("Overcooked! Stir again");
                for (int i = 0; i < 4; i++) {
                    splash(POT_X - 90 + i * 60, POT_Y - 20, 6);
                }
            }
        }
    }

    @Override
    public void mouseReleased(double x, double y) {
        mouseMoved(x, y);
        if (tipped) {
            tipped = false;
            boolean poured = bottle.getLevel() > 0;
            bottle.release();
            if (bottle.isDone()) {
                job.finishPour();
                simmerStarts();
            } else if (poured) {
                showMessage("A little more");
            }
        } else if (cutting()) {
            knife.release();
        } else if (holdingPiece) {
            holdingPiece = false;
            // The piece hangs below the tips of the chopsticks.
            if (overPot(x, y + 40)) {
                drop(-1, x, y + 40, random.nextInt(140) - 70);
                job.addPiece();
                if (job.getPhase() == BoilJob.Phase.VEGETABLES) {
                    showMessage("Now the rest of the pot");
                }
            } else {
                showMessage("Put it in the pot");
            }
        } else if (heldVegetable >= 0) {
            releaseVegetable(x, y);
        } else if (stirring) {
            stirring = false;
            if (job.finishStir()) {
                wait = 0;
                cheer();
            } else {
                showMessage("Stir a little more");
            }
        }
    }

    private void releaseVegetable(double x, double y) {
        if (overPot(x, y + 30)) {
            for (int i = 0; i < BITS; i++) {
                drop(heldVegetable, x + random.nextInt(160) - 80, y + 10 + random.nextInt(40),
                        random.nextInt(360));
            }
            job.addVegetable(heldVegetable);
            if (job.getPhase() == BoilJob.Phase.SEASON) {
                seasonMessage();
            }
        } else {
            showMessage("Put it in the pot");
        }
        heldVegetable = -1;
    }

    /** Lets something fall into the soup from where the mouse let go. */
    private void drop(int vegetable, double x, double y, double turn) {
        double across = (x - POT_X) / BoilArt.POT_RX;
        // Let go above the soup, it lands somewhere between the back and the front.
        double deep = Math.abs(y - POT_Y) > BoilArt.POT_RY ? random.nextDouble() * 1.6 - 0.7
                : (y - POT_Y) / BoilArt.POT_RY;
        double far = Math.max(1, Math.hypot(across, deep));
        floats.add(new Floating(vegetable, POT_X + BoilArt.POT_RX * across / far,
                POT_Y + BoilArt.POT_RY * deep / far, turn, Math.max(40, POT_Y - y + 40)));
    }

    private void splash(double x, double y, int count) {
        for (int i = 0; i < count; i++) {
            drops.add(new double[] {x, y, random.nextDouble() * 160 - 80,
                -70 - random.nextDouble() * 120, 0.5});
        }
    }

    @Override
    protected void update(double seconds) {
        time += seconds;
        if (job.getPhase() == BoilJob.Phase.VEGETABLES && !holdingVegetables) {
            // The boards come out by themselves; the tab is only needed to bring them back.
            holdingVegetables = true;
            pop = 0.25;
            showMessage("Pick them up and drop them in");
        }
        pop -= seconds;
        animate(seconds);
        Audio.hold(Audio.Sfx.BOIL, job.getPhase() == BoilJob.Phase.SIMMER);
        Audio.hold(Audio.Sfx.POUR, tipped);
        if (tipped) {
            pour(seconds);
        }
        react(job.simmer(seconds));
        if (shake > 0) {
            shake -= seconds;
            if (shake <= 0) {
                job.addDose();
                if (job.getPhase() == BoilJob.Phase.SIMMER) {
                    simmerStarts();
                }
            }
        }
        if (job.getPhase() == BoilJob.Phase.CHOP) {
            trimFalls(seconds);
        }
        if (scrub != null && scrub.isClean()) {
            scrub = null;
            showMessage("Slide the knife along the seam to pry it open");
        }
        if (scrub == null && cutting()
                && (goji == null ? cutDone(seconds, 0.8) : goji.tick(seconds))) {
            goji = null;
            job.finishCut();
            wait = 0;
            if (job.getPhase() == BoilJob.Phase.CHOP) {
                nextVegetable();
            } else {
                showMessage("Drop each piece in the pot");
            }
        } else if (job.isDone()) {
            wait += seconds;
            if (wait >= FINISH_SECONDS) {
                wait = 0;
                finish();
            }
        }
    }

    /** Fills while the bottle is over the pot; anywhere else it makes a mess. */
    private void pour(double seconds) {
        if (!linesUp(POT_X, POT_Y)) {
            tipped = false;
            bottle.spill();
            spills++;
            job.addMistakes(1);
            spill(mouseX, Math.max(mouseY + 30, 200));
            return;
        }
        bottle.update(seconds);
        if (bottle.getMistakes() > spills) {
            job.addMistakes(bottle.getMistakes() - spills);
            spills = bottle.getMistakes();
            tipped = false;
            warn("Too much! Pour again");
        }
    }

    private void animate(double seconds) {
        boolean landed = false;
        for (Floating each : floats) {
            if (each.height > 0) {
                each.speed += 900 * seconds;
                each.height = Math.max(0, each.height - each.speed * seconds);
                if (each.height == 0) {
                    ripples.add(new double[] {each.x, each.y, 0});
                    splash(each.x, each.y, 6);
                    landed = true;
                }
            }
        }
        // Once, however many bits hit the soup together.
        if (landed) {
            Audio.play(Audio.Sfx.PLOP);
        }
        drops.removeIf(d -> {
            d[4] -= seconds;
            d[3] += 600 * seconds;
            d[0] += d[2] * seconds;
            d[1] += d[3] * seconds;
            return d[4] <= 0;
        });
        ripples.removeIf(r -> (r[2] += seconds) > 0.6);
    }

    @Override
    public boolean hidesCursor() {
        BoilJob.Phase phase = job.getPhase();
        return overBoard() && (cutting() && goji == null || phase == BoilJob.Phase.POT_IN
                || phase == BoilJob.Phase.SIMMER
                || phase == BoilJob.Phase.VEGETABLES && holdingVegetables
                || phase == BoilJob.Phase.SEASON && holdingSeasoning);
    }

    @Override
    protected double messageY() {
        return cutting() ? 120 : job.getPhase() == BoilJob.Phase.SIMMER ? 146 : 466;
    }

    @Override
    protected String title() {
        return switch (job.getPhase()) {
            case CHOP -> (goji == null ? "Chop the " : "Pick the ") + job.getChops().get(job.getChopped()).getDisplayName()
                    .toLowerCase(Locale.ROOT);
            case POT_IN -> "Into the pot";
            case VEGETABLES -> "Fill the pot";
            case SEASON -> "Season it";
            case SIMMER -> "Stir the soup";
            case CUT, DONE -> recipe.name();
        };
    }

    @Override
    protected void drawWork(GraphicsContext g) {
        BoilJob.Phase phase = job.getPhase();
        if (!cutting()) {
            BoilArt.table(g);
        }
        boolean vegetables = phase == BoilJob.Phase.VEGETABLES;
        boolean salt = phase == BoilJob.Phase.SEASON;
        SashimiArt.shelfTab(g, BoilArt.VEG_ICON, "VEG", TAB_RIGHT, TAB_Y, vegetables,
                !vegetables);
        SashimiArt.shelfTab(g, seasoningImage(), seasoning()[1], TAB_RIGHT,
                TAB_Y + TAB_GAP, salt, !salt);
        if (phase == BoilJob.Phase.CHOP && goji != null) {
            PrepArt.bin(g, (int) job.getChops().stream().limit(job.getChopped())
                    .filter(IngredientArt::trims).count());
            goji.draw(g);
        } else if (phase == BoilJob.Phase.CHOP) {
            drawIngredient(g, job.getChops(), job.getChopped());
        } else if (phase == BoilJob.Phase.CUT && scrub != null) {
            scrub.draw(g);
        } else if (phase == BoilJob.Phase.CUT && recipe.species() == FishSpecies.OYSTER) {
            drawSliced(g, SashimiArt.closedOyster());
        } else if (phase == BoilJob.Phase.CUT) {
            drawSliced(g, SashimiArt.block(recipe.species()));
        } else if (job.isDone()) {
            BoilArt.served(g, recipe.soup(), recipe.species(), time);
            return;
        } else {
            drawPot(g);
        }
        drawHands(g);
    }

    private void drawPot(GraphicsContext g) {
        boolean hot = job.getPhase() == BoilJob.Phase.SIMMER;
        drawPuddles(g, Color.web(seasoning()[0], 0.9));
        BoilArt.potOnStove(g, hot, time);
        for (double[] r : ripples) {
            g.setStroke(Color.color(1, 1, 1, Math.max(0, 0.8 * (1 - r[2] / 0.6))));
            g.setLineWidth(3);
            g.strokeOval(r[0] - 10 - r[2] * 60, r[1] - 4 - r[2] * 20, 20 + r[2] * 120,
                    8 + r[2] * 40);
        }
        floats.stream().sorted(Comparator.comparingDouble(f -> f.y)).forEach(f -> {
            double bob = f.height > 0 ? 0 : Math.sin(time * 3 + f.x) * 3;
            boolean fish = f.vegetable < 0;
            if (fish) {
                SashimiArt.piece(g, recipe.species(), f.x, f.y - f.height + bob, 170, f.turn);
            } else {
                BoilArt.at(g, IngredientArt.bit(ingredient(f.vegetable)), f.x,
                        f.y - f.height + bob - 6, 150, f.turn);
            }
            if (f.height == 0) {
                BoilArt.submerge(g, f.x, f.y + (fish ? 14 : -2), fish ? 60 : 36);
            }
        });
        g.setFill(Color.web("#fdfbf2"));
        for (double[] d : drops) {
            g.fillRect(d[0], d[1], 6, 6);
        }
        if ((int) (time * 4) % 2 == 0) {
            BoilArt.bubbles(g, hot ? 3 + (int) (job.getLevel() * 7) : 2);
        }
    }

    /** What waits to be picked up, and what the player holds. */
    private void drawHands(GraphicsContext g) {
        switch (job.getPhase()) {
            case CUT, CHOP -> {
                if (hidesCursor() && scrub != null) {
                    SashimiArt.brush(g, mouseX, mouseY);
                } else if (hidesCursor()) {
                    SashimiArt.knife(g, mouseX, mouseY);
                }
            }
            case POT_IN -> drawPieces(g);
            case VEGETABLES -> drawBoards(g);
            case SEASON -> drawSeasoning(g);
            case SIMMER -> drawLadle(g);
            case DONE -> {
            }
        }
    }

    private void drawSeasoning(GraphicsContext g) {
        Soup.Style style = style();
        // A shaker or bottle in the hand is no longer on the table; a tub stays.
        if (style == Soup.Style.SPOON || !holdingSeasoning) {
            if (style == Soup.Style.SPOON) {
                BoilArt.packet(g, seasoning()[0], PACKET_X, PACKET_Y);
            } else if (style == Soup.Style.SHAKE) {
                BoilArt.shaker(g, PACKET_X, PACKET_Y, -1, seasoning()[0]);
            } else {
                SashimiArt.tip(g, seasoningImage(), Color.web(seasoning()[0]), PACKET_X,
                        PACKET_Y + 20, false, PACKET_Y);
            }
            PixelText.shadowed(g, seasoning()[1], PACKET_X, PACKET_Y + 58, 1.5, Color.WHITE,
                    TextAlignment.CENTER);
        }
        if (!holdingSeasoning) {
            drawArrow(g, PACKET_X, PACKET_Y - 56, time);
            return;
        }
        if (style == Soup.Style.POUR) {
            drawBottleAim(g, seasoningImage(), Color.web(seasoning()[0]), POT_X, POT_Y, tipped,
                    time);
            drawGauge(g, bottle.getLevel(), HoldTask.ENOUGH);
            return;
        }
        if (style == Soup.Style.SPOON && !loaded) {
            drawArrow(g, PACKET_X, PACKET_Y - 56, time);
        } else if (!overPot(mouseX, mouseY)) {
            drawArrow(g, POT_X, POT_Y - 60, time);
        }
        if (style == Soup.Style.SHAKE) {
            BoilArt.shaker(g, mouseX, mouseY, shake > 0 ? SHAKE_SECONDS - shake : -1,
                    seasoning()[0]);
        } else {
            BoilArt.spoon(g, loaded ? seasoning()[0] : null, mouseX, mouseY);
        }
        int count = job.getShakes() + (shake > 0 ? 1 : 0);
        PixelText.shadowed(g, count + "/" + BoilJob.SHAKES, mouseX + 40, mouseY - 70, 2,
                Color.WHITE, TextAlignment.CENTER);
    }

    private void drawPieces(GraphicsContext g) {
        for (int i = 0; i < job.getPieces() - (holdingPiece ? 1 : 0); i++) {
            double[] spot = pieceSpot(i);
            SashimiArt.piece(g, recipe.species(), spot[0], spot[1], 200, 0);
        }
        if (holdingPiece) {
            SashimiArt.piece(g, recipe.species(), mouseX, mouseY + 40, 220, 8);
        }
        if (hidesCursor()) {
            SashimiArt.chopsticks(g, mouseX, mouseY, !holdingPiece);
        }
    }

    private void drawBoards(GraphicsContext g) {
        if (!holdingVegetables) {
            return;
        }
        for (int i = 0; i < BoilJob.VEGETABLE_COUNT; i++) {
            if (job.isAdded(i)) {
                continue;
            }
            double x = VEG_PLACES[i];
            double y = VEG_Y - Math.max(0, pop) * 200;
            Hud.panel(g, x - 49, y - 40, 98, 82);
            if (i != heldVegetable) {
                IngredientArt.heap(g, ingredient(i), x, y - 4);
            }
            String name = ingredient(i).getDisplayName();
            PixelText.plain(g, name.toUpperCase(Locale.ROOT), x, y + 26,
                    name.length() > 10 ? 1 : 1.25, Hud.INK);
        }
        if (heldVegetable >= 0) {
            IngredientArt.heap(g, ingredient(heldVegetable), mouseX, mouseY + 30);
        }
        if (hidesCursor()) {
            SashimiArt.chopsticks(g, mouseX, mouseY, heldVegetable < 0);
        }
    }

    /** Three arrows going round the pot, slowly: which way to stir and how fast. */
    private void drawWayRound(GraphicsContext g) {
        g.setFill(Color.web("#ffd45a"));
        for (int i = 0; i < 3; i++) {
            double a = time * 1.6 + i * Math.PI * 2 / 3;
            double x = POT_X + Math.cos(a) * 190;
            double y = POT_Y + Math.sin(a) * 84;
            // Along the way it travels.
            g.save();
            g.translate(x, y);
            g.rotate(Math.toDegrees(Math.atan2(Math.cos(a) * 84, -Math.sin(a) * 190)));
            g.fillRect(-18, -4, 20, 8);
            g.fillPolygon(new double[] {2, 18, 2}, new double[] {-11, 0, 11}, 3);
            g.restore();
        }
    }

    private void drawLadle(GraphicsContext g) {
        // Steam over the pot, then the gauge and the ladle in front of it.
        g.setFill(Color.rgb(255, 255, 255, 0.6));
        for (int k = -1; k <= 1; k++) {
            for (int i = 0; i < 6; i++) {
                g.fillRect(480 + k * 60 + (i % 4 < 2 ? 0 : 8), 200 - i * 10, 8, 10);
            }
        }
        drawGauge(g, job.getLevel(), HoldTask.ENOUGH);
        drawWayRound(g);
        double[] at = overPot(mouseX, mouseY) ? inSoup(mouseX, mouseY)
                : new double[] {mouseX, mouseY};
        BoilArt.ladle(g, at[0], at[1]);
        if (overPot(mouseX, mouseY)) {
            BoilArt.submerge(g, at[0], at[1] - 2, 86);
        }
    }
}
