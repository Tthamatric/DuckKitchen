package duckkitchen.ui.kitchen;

import duckkitchen.logic.cooking.Condiment;
import duckkitchen.logic.cooking.CookingJob;
import duckkitchen.logic.cooking.FryPlan;
import duckkitchen.logic.cooking.Ingredient;
import duckkitchen.logic.cooking.TempuraJob;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.prep.HoldTask;
import duckkitchen.ui.art.BoilArt;
import duckkitchen.ui.art.FriedDishArt;
import duckkitchen.ui.art.IngredientArt;
import duckkitchen.ui.art.SashimiArt;
import duckkitchen.ui.art.ServedArt;
import duckkitchen.ui.art.Sprites;
import duckkitchen.ui.art.TempuraArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Lang;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.stream.IntStream;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * Frying by hand: slice the fish, chop what goes beside it, turn each piece in flour, pour the iced
 * water, stir the batter without overdoing it, dip the pieces and drop them into the oil, turn them
 * and carry them to the tray golden. Then the dish is put together layer by layer, or plain tempura
 * gets seaweed and a cup of dipping sauce. Takoyaki are filled in their pan instead.
 */
public class TempuraScreen extends CookingScreen {

    private static final double FINISH_SECONDS = 3.2;
    private static final double FLIP_SECONDS = 0.45;
    private static final double SHAKE_SECONDS = 0.35;
    /** Seconds of pouring that empty the pitcher. */
    private static final double POUR_SECONDS = 2.2;
    private static final double BOWL_X = 530;
    private static final double BOWL_Y = 340;
    private static final double JUG_X = 244;
    private static final double JUG_Y = 304;
    private static final double[][] FLOUR_SPOTS = {{322, 322}, {428, 322}, {534, 322}, {640, 322}};
    private static final double[][] TRAY_SPOTS = {{192, 178}, {240, 178}, {192, 220}, {240, 220}};
    private static final double[][] OIL_SPOTS = {{405, 282}, {555, 282}, {416, 328}, {544, 328}};
    private static final double[][] BASKET_SPOTS = {{732, 286}, {748, 320}, {730, 354}, {746, 388}};
    private static final double[][] PLATE_SPOTS = {{404, 312, -18}, {550, 308, -8}, {418, 372, 4},
        {564, 368, 14}};
    private static final double DIP_X = 214;
    private static final double DIP_Y = 390;
    private static final double BASKET_X = 738;
    private static final double BASKET_Y = 336;
    /** Buttons for what still has to go on the dish. */
    private static final double TRAY_GAP = 104;
    private static final double TRAY_Y = 426;
    private static final double CUP_X = 690;
    private static final double CUP_Y = 298;

    /** A speck flying through the air. */
    private static final class Speck {
        private double x;
        private double y;
        private final double across;
        private double down;
        private double life;
        private final String color;

        Speck(double x, double y, double across, double down, double life, String color) {
            this.x = x;
            this.y = y;
            this.across = across;
            this.down = down;
            this.life = life;
            this.color = color;
        }
    }

    /** A word that floats up and fades. */
    private static final class Cheer {
        private final String text;
        private final double x;
        private final double y;
        private final String color;
        private double age;

        Cheer(String text, double x, double y, String color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }
    }

    private final TempuraJob job;
    /** Layers of the dish in the order their buttons stand. */
    private final List<Integer> tray = new ArrayList<>();
    private final Random random = new Random();
    private final List<Speck> specks = new ArrayList<>();
    private final List<Cheer> cheers = new ArrayList<>();
    /** Seaweed on the plate: {x, where it lands, how high it still is}. */
    private final List<double[]> flakes = new ArrayList<>();
    /** How many things go into the oil. */
    private final int count;
    /** Which place in the oil each piece took, or -1. */
    private final int[] slot;
    private final boolean[] dipped;
    private final boolean[] chimed;
    /** Time left of each piece's somersault. */
    private final double[] flipping;
    private final List<Integer> served = new ArrayList<>();
    private int held = -1;
    /** A piece in the oil that was pressed, and whether it has been dragged out. */
    private int touched = -1;
    private boolean carried;
    private boolean holdingJug;
    private boolean stirring;
    private boolean holdingNori;
    private double pressX;
    private double pressY;
    private double lastAngle;
    private double tilt;
    private double scraped;
    private double settle;
    private double mixed;
    private double shake;
    private double time;
    private int streak;
    private final HoldTask sauce = new HoldTask(List.of(new double[] {CUP_X, CUP_Y}));
    private boolean holdingSauce;
    private boolean pressing;
    /** True while the sauce bottle is tipped over the table. */
    private boolean tipped;
    private double sauceLevel;
    private int spills;
    /** How far the trimmed heads have flown off the board. */
    private double trimmed;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param seat seat whose order is cooked
     */
    public TempuraScreen(Navigator navigator, GameState state, int seat) {
        super(navigator, state, seat);
        job = new TempuraJob(recipe.species());
        count = job.getPieceCount();
        slot = new int[count];
        dipped = new boolean[count];
        chimed = new boolean[count];
        flipping = new double[count];
        java.util.Arrays.fill(slot, -1);
        for (int i = 0; i < job.getToppings().size(); i++) {
            tray.add(i);
        }
        Collections.shuffle(tray, random);
        startStep();
    }

    /** Sets the board for the creature, or for the next thing to chop, and says what to do. */
    private void startStep() {
        switch (job.getPhase()) {
            case CUT -> {
                if (trims()) {
                    layLines(board(), 0, recipe.species() == FishSpecies.SHRIMP ? 17.5 : 14.5);
                    showMessage(recipe.species() == FishSpecies.SHRIMP ? "Cut off the heads"
                            : "Trim off the joints");
                } else if (job.getPlan().cut() == FryPlan.Cut.STRIPS) {
                    layStrips(board(), 5);
                    showMessage("Cut it into long strips");
                } else {
                    layLines(board(), count);
                    showMessage("Cut it into four pieces");
                }
            }
            case CHOP -> {
                if (chips()) {
                    layStrips(IngredientArt.whole(chopping()), 5);
                    showMessage("Cut it into long chips");
                } else {
                    layIngredient(chopping());
                }
            }
            case BATTER -> showMessage("Now drag the pitcher over the bowl and pour it all");
            default -> showMessage("Click each piece to turn it in the flour");
        }
    }

    private Ingredient chopping() {
        return job.getChops().get(job.getChopped());
    }

    /** @return true while a potato is cut into chips */
    private boolean chips() {
        return job.getPhase() == TempuraJob.Phase.CHOP && chopping() == Ingredient.POTATO;
    }

    private boolean onBoard() {
        return job.getPhase() == TempuraJob.Phase.CUT || job.getPhase() == TempuraJob.Phase.CHOP;
    }

    /** @return true for a fish fried whole */
    private boolean whole() {
        return recipe.species() == FishSpecies.SARDINE || recipe.species() == FishSpecies.SEA_BASS;
    }

    /** @return true for creatures that come four at a time and only need one cut */
    private boolean trims() {
        FishSpecies fish = recipe.species();
        return fish == FishSpecies.SHRIMP || fish == FishSpecies.BLUE_CRAB
                || fish == FishSpecies.SPIDER_CRAB;
    }

    private javafx.scene.image.Image board() {
        return !trims() ? SashimiArt.block(recipe.species())
                : recipe.species() == FishSpecies.SHRIMP ? TempuraArt.SHRIMP_BOARD
                        : TempuraArt.CRAB_BOARD;
    }

    @Override
    protected CookingJob job() {
        return job;
    }

    private static boolean overPan(double x, double y) {
        return Math.hypot((x - 480) / 190, (y - 296) / 80) <= 1;
    }

    private static boolean overDip(double x, double y) {
        return Math.hypot((x - DIP_X) / 72, (y - DIP_Y) / 40) <= 1;
    }

    private static boolean overBasket(double x, double y) {
        return Math.hypot((x - BASKET_X) / 100, (y - BASKET_Y) / 130) <= 1;
    }

    private static boolean inNoriTab(double x, double y) {
        return x >= TAB_RIGHT && x <= TAB_RIGHT + TAB_W && y >= TAB_Y && y <= TAB_Y + TAB_H;
    }

    private boolean flouring() {
        return job.getPhase() == TempuraJob.Phase.FLOUR
                || job.getPhase() == TempuraJob.Phase.BATTER && settle > 0;
    }

    /** The bowl stays on screen for a moment after the batter is ready. */
    private boolean mixing() {
        return job.getPhase() == TempuraJob.Phase.BATTER
                || job.getPhase() == TempuraJob.Phase.FRY && mixed > 0;
    }

    @Override
    protected void press(double x, double y) {
        pressX = x;
        pressY = y;
        pressing = true;
        if (mixed > 0) {
            return;
        }
        switch (job.getPhase()) {
            case CUT, CHOP -> knife.press(x, y);
            case FLOUR -> flipInFlour(x, y);
            case BATTER -> {
                if (settle > 0) {
                    return;
                }
                if (job.getWater() < 1) {
                    holdingJug = Math.abs(x - JUG_X) < 90 && Math.abs(y - JUG_Y) < 100;
                    if (holdingJug) {
                        Audio.play(Audio.Sfx.PICK);
                    }
                } else if (Math.hypot((x - BOWL_X) / 190, (y - BOWL_Y) / 90) <= 1) {
                    stirring = true;
                    lastAngle = Math.atan2(y - BOWL_Y, x - BOWL_X);
                }
            }
            case FRY -> pressFry(x, y);
            case SPRINKLE -> {
                if (inNoriTab(x, y)) {
                    holdingNori = true;
                    Audio.play(Audio.Sfx.PICK);
                } else if (holdingNori && shake <= 0 && overBoard()) {
                    shakeNori(x, y);
                }
            }
            case ASSEMBLE -> {
                if (settle <= 0) {
                    pick(x, y);
                }
            }
            case SAUCE -> {
                if (x >= TAB_RIGHT && y >= TAB_Y + TAB_GAP && y <= TAB_Y + TAB_GAP + TAB_H) {
                    holdingSauce = true;
                    Audio.play(Audio.Sfx.PICK);
                } else if (holdingSauce && settle <= 0 && linesUp(CUP_X, CUP_Y)) {
                    tipped = true;
                    sauce.press(CUP_X, CUP_Y);
                } else if (holdingSauce && settle <= 0 && overBoard()) {
                    showMessage("Bring the bottle over the cup");
                }
            }
            case DONE -> {
            }
        }
    }

    /** Where a piece lies in the flour; a lone whole fish lies in the middle. */
    private double[] flourSpot(int piece) {
        return count < FLOUR_SPOTS.length ? new double[] {480, 322} : FLOUR_SPOTS[piece];
    }

    private void flipInFlour(double x, double y) {
        for (int i = 0; i < count; i++) {
            if (Math.abs(x - flourSpot(i)[0]) < 52 && Math.abs(y - flourSpot(i)[1]) < 90
                    && flipping[i] <= 0 && job.getCoat(i) < 1) {
                flipping[i] = FLIP_SECONDS;
                Audio.play(Audio.Sfx.FLIP);
            }
        }
    }

    private void pressFry(double x, double y) {
        if (job.isTakoyaki() && pressHole(x, y)) {
            return;
        }
        for (int i = count - 1; i >= 0; i--) {
            if (job.isFrying(i) && Math.abs(x - OIL_SPOTS[slot[i]][0]) < 62
                    && Math.abs(y - OIL_SPOTS[slot[i]][1]) < 30) {
                touched = i;
                carried = false;
                return;
            }
        }
        for (int i = 0; !job.isTakoyaki() && i < count; i++) {
            if (!job.isFrying(i) && !job.isRacked(i) && Math.abs(x - TRAY_SPOTS[i][0]) < 26
                    && Math.abs(y - TRAY_SPOTS[i][1]) < 28) {
                held = i;
                Audio.play(Audio.Sfx.PICK);
            }
        }
    }

    /** Puts the next thing into a hole of the takoyaki pan that is not full yet. */
    private boolean pressHole(double x, double y) {
        for (int i = 0; i < count; i++) {
            if (job.isRacked(i) || job.getFill(i) >= TempuraJob.FILLS
                    || Math.hypot(x - OIL_SPOTS[i][0], (y - OIL_SPOTS[i][1]) * 1.6) > 56) {
                continue;
            }
            job.fill(i);
            slot[i] = i;
            Audio.play(job.getFill(i) == 1 ? Audio.Sfx.PLOP : Audio.Sfx.PUT);
            splash(OIL_SPOTS[i][0], OIL_SPOTS[i][1], 6, "#fbf0c4");
            if (job.isFrying(i)) {
                Audio.play(Audio.Sfx.HISS);
                showMessage("Click to turn it over, drag it to the basket when golden");
            }
            return true;
        }
        return false;
    }

    private double trayX(int button) {
        return 480 + (button - (tray.size() - 1) / 2.0) * TRAY_GAP;
    }

    private void pick(double x, double y) {
        for (int i = 0; i < tray.size(); i++) {
            int layer = tray.get(i);
            if (layer < job.getPlaced() || Math.abs(x - trayX(i)) > TRAY_GAP / 2 - 4
                    || Math.abs(y - TRAY_Y) > 40) {
                continue;
            }
            if (job.place(job.getToppings().get(layer))) {
                Audio.play(Audio.Sfx.PLOP);
                splash(480, 260, 8, "#fff6dc");
            } else {
                streak = 0;
                Audio.play(Audio.Sfx.ERROR);
                warn("Not that one yet");
            }
            return;
        }
    }

    private void shakeNori(double x, double y) {
        shake = SHAKE_SECONDS;
        job.sprinkle();
        if (job.getPhase() == TempuraJob.Phase.SAUCE) {
            // The shaker goes back once the last shake is over.
            holdingNori = false;
            settle = 0.6;
            showMessage("Take the bottle and hold it over the cup");
        }
        Audio.play(Audio.Sfx.SHAKE);
        for (int i = 0; i < 16; i++) {
            double[] piece = PLATE_SPOTS[i % PLATE_SPOTS.length];
            double land = piece[1] + random.nextInt(36) - 18;
            flakes.add(new double[] {piece[0] + random.nextInt(100) - 50, land,
                Math.max(20, land - y - 20)});
        }
    }

    @Override
    public void mouseDragged(double x, double y) {
        double oldX = mouseX;
        double oldY = mouseY;
        mouseMoved(x, y);
        if (onBoard()) {
            dragKnife(x, y);
        } else if (stirring) {
            stir(x, y);
        } else if (held >= 0 && !dipped[held] && overDip(x, y)) {
            dipped[held] = true;
            Audio.play(Audio.Sfx.PLOP);
            splash(x, y, 8, "#fbf0c4");
        } else if (touched >= 0 && !carried && Math.hypot(x - pressX, y - pressY) > 14) {
            carried = true;
            job.pickUp(touched);
            Audio.play(Audio.Sfx.PICK);
            splash(oldX, oldY, 6, "#ffe08a");
        }
    }

    private void stir(double x, double y) {
        double angle = Math.atan2(y - BOWL_Y, x - BOWL_X);
        double turn = Math.IEEEremainder(angle - lastAngle, 2 * Math.PI);
        lastAngle = angle;
        scraped += Math.abs(turn);
        if (scraped > 2) {
            scraped = 0;
            Audio.play(Audio.Sfx.STIR);
            splash(x, y, 3, "#fbf0c4");
        }
        if (!job.stir(Math.abs(turn))) {
            stirring = false;
            warn("Too much! The batter is heavy");
            mixed = 1.8;
        }
    }

    @Override
    public void mouseReleased(double x, double y) {
        mouseMoved(x, y);
        if (onBoard()) {
            knife.release();
        } else if (stirring) {
            stirring = false;
            if (job.finishStir()) {
                mixed = 1.8;
                Audio.play(Audio.Sfx.CATCH);
                cheers.add(new Cheer("SMOOTH!", BOWL_X, BOWL_Y - 70, "#8fe06a"));
            } else {
                showMessage("Stir a little more");
            }
        } else if (held >= 0) {
            release(held, x, y);
            held = -1;
        } else if (touched >= 0) {
            releaseFrying(touched, x, y);
            touched = -1;
        }
        holdingJug = false;
        pressing = false;
        if (job.getPhase() == TempuraJob.Phase.SAUCE && tipped) {
            pourEnds();
        }
        tipped = false;
    }

    private void pourEnds() {
        boolean poured = sauce.getLevel() > 0;
        sauceLevel = sauce.getLevel();
        sauce.release();
        if (sauce.isDone()) {
            holdingSauce = false;
            wait = 0;
            job.finishSauce();
        } else if (poured) {
            showMessage("A little more");
        }
    }

    private void release(int piece, double x, double y) {
        if (!overPan(x, y)) {
            return;
        }
        slot[piece] = freeSlot(x, y);
        boolean right = job.drop(piece, dipped[piece]);
        Audio.play(Audio.Sfx.HISS);
        splash(OIL_SPOTS[slot[piece]][0], OIL_SPOTS[slot[piece]][1], 18, "#ffe08a");
        if (right) {
            showMessage("Click to turn it over, drag it to the basket when golden");
        } else {
            streak = 0;
            warn(job.isChips(piece) ? "Chips take no batter!" : "You forgot the batter!");
        }
    }

    private void releaseFrying(int piece, double x, double y) {
        if (!carried) {
            job.flip(piece);
            flipping[piece] = FLIP_SECONDS;
            chimed[piece] = false;
            Audio.play(Audio.Sfx.FLIP);
            return;
        }
        if (!overBasket(x, y)) {
            job.putBack(piece);
            splash(OIL_SPOTS[slot[piece]][0], OIL_SPOTS[slot[piece]][1], 10, "#ffe08a");
            Audio.play(Audio.Sfx.HISS);
            return;
        }
        boolean golden = job.lift(piece);
        slot[piece] = -1;
        served.add(piece);
        double[] at = BASKET_SPOTS[served.size() - 1];
        if (golden) {
            streak++;
            Audio.play(Audio.Sfx.CATCH);
            cheers.add(new Cheer(streak > 1 ? "PERFECT x" + streak : "PERFECT!", at[0], at[1] - 30,
                    "#8fe06a"));
            splash(at[0], at[1], 12, "#ffd45a");
        } else {
            streak = 0;
            Audio.play(Audio.Sfx.ERROR);
            boolean burnt = job.getDoneness(piece, 0) == TempuraJob.Doneness.BURNT
                    || job.getDoneness(piece, 1) == TempuraJob.Doneness.BURNT;
            boolean raw = job.getDoneness(piece, 0) == TempuraJob.Doneness.RAW
                    || job.getDoneness(piece, 1) == TempuraJob.Doneness.RAW;
            cheers.add(new Cheer(burnt ? "BURNT..." : raw ? "STILL RAW" : "TOO DARK", at[0],
                    at[1] - 30, "#ff8a70"));
        }
        if (job.getPhase() == TempuraJob.Phase.SPRINKLE) {
            settle = 1.1;
        } else if (job.getPhase() == TempuraJob.Phase.ASSEMBLE) {
            settle = 1.1;
            showMessage("Click what goes on next");
        }
    }

    private int freeSlot(double x, double y) {
        int best = -1;
        double nearest = Double.MAX_VALUE;
        for (int s = 0; s < OIL_SPOTS.length; s++) {
            boolean taken = false;
            for (int other : slot) {
                taken |= other == s;
            }
            double far = Math.hypot(x - OIL_SPOTS[s][0], y - OIL_SPOTS[s][1]);
            if (!taken && far < nearest) {
                nearest = far;
                best = s;
            }
        }
        return best;
    }

    private void splash(double x, double y, int count, String color) {
        for (int i = 0; i < count; i++) {
            specks.add(new Speck(x + random.nextInt(40) - 20, y, random.nextInt(200) - 100,
                    -60 - random.nextInt(160), 0.35 + random.nextDouble() * 0.3, color));
        }
    }

    @Override
    protected void update(double seconds) {
        time += seconds;
        settle -= seconds;
        if (mixed > 0) {
            mixed -= seconds;
            if (mixed <= 0) {
                showMessage(job.isTakoyaki() ? "Click each hole: batter, octopus, then scallion"
                        : "Dip a piece, then drop it in the oil");
            }
        }
        if (job.getPhase() == TempuraJob.Phase.SAUCE && tipped && !linesUp(CUP_X, CUP_Y)) {
            tipped = false;
            sauce.spill();
            spills++;
            job.addMistakes(1);
            spill(mouseX, Math.max(mouseY + 30, 200));
        }
        if (job.getPhase() == TempuraJob.Phase.SAUCE && tipped) {
            sauce.update(seconds);
            sauceLevel = sauce.getLevel();
            if (sauce.getMistakes() > spills) {
                job.addMistakes(sauce.getMistakes() - spills);
                spills = sauce.getMistakes();
                sauceLevel = 0;
                tipped = false;
                warn("Too much! Pour again");
            }
        }
        if (trims() && job.getPhase() == TempuraJob.Phase.CUT && knife.isCut(0)) {
            trimmed = Math.min(1, trimmed + seconds * 1.6);
        }
        if (job.getPhase() == TempuraJob.Phase.CHOP && !chips()) {
            trimFalls(seconds);
        }
        shake -= seconds;
        job.fry(seconds);
        animate(seconds);
        pourWater(seconds);
        sounds();
        if (onBoard() && cutDone(seconds, 0.8)) {
            job.finishCut();
            wait = 0;
            startStep();
        } else if (job.isDone() && shake <= 0) {
            if (wait == 0) {
                cheer();
            }
            wait += seconds;
            if (wait >= FINISH_SECONDS) {
                wait = 0;
                finish();
            }
        }
    }

    private void animate(double seconds) {
        for (int i = 0; i < count; i++) {
            if (flipping[i] > 0) {
                flipping[i] -= seconds;
                if (flipping[i] <= 0) {
                    land(i);
                }
            }
            if (job.isFrying(i) && !chimed[i]
                    && job.getDoneness(i, job.isFlipped(i) ? 1 : 0) == TempuraJob.Doneness.GOLD) {
                chimed[i] = true;
                Audio.play(Audio.Sfx.BELL);
            }
        }
        specks.removeIf(s -> {
            s.life -= seconds;
            s.down += 520 * seconds;
            s.x += s.across * seconds;
            s.y += s.down * seconds;
            return s.life <= 0;
        });
        cheers.removeIf(c -> (c.age += seconds) > 1.4);
        for (double[] flake : flakes) {
            flake[2] = Math.max(0, flake[2] - 420 * seconds);
        }
    }

    private void land(int piece) {
        if (flouring()) {
            job.flour(piece);
            splash(flourSpot(piece)[0], flourSpot(piece)[1] + 30, 10, "#ffffff");
            Audio.play(Audio.Sfx.PUFF);
            if (job.getPhase() == TempuraJob.Phase.BATTER) {
                settle = 1.3;
                showMessage("Now drag the pitcher over the bowl and pour it all");
            }
        } else if (job.isFrying(piece)) {
            splash(OIL_SPOTS[slot[piece]][0], OIL_SPOTS[slot[piece]][1] + 8, 10, "#ffe08a");
            Audio.play(Audio.Sfx.HISS);
        }
    }

    /** The oil and whatever is being poured are heard for as long as they go on. */
    private void sounds() {
        Audio.hold(Audio.Sfx.SIZZLE, IntStream.range(0, count).anyMatch(job::isFrying));
        Audio.hold(Audio.Sfx.POUR, pouring() && tilt > 40);
        Audio.hold(Audio.Sfx.TRICKLE, job.getPhase() == TempuraJob.Phase.SAUCE && tipped);
    }

    private boolean pouring() {
        return holdingJug && job.getWater() < 1 && mouseX > 300 && mouseX < 500 && mouseY > 130
                && mouseY < 320;
    }

    private void pourWater(double seconds) {
        double lean = pouring() ? 48 + 20 * job.getWater() : 0;
        tilt += Math.clamp(lean - tilt, -220 * seconds, 220 * seconds);
        if (pouring() && tilt > 40) {
            job.pour(seconds / POUR_SECONDS);
            if (random.nextInt(4) == 0) {
                splash(spoutDrop(), BOWL_Y, 1, "#bfe8ff");
            }
            if (job.getWater() >= 1) {
                holdingJug = false;
                Audio.play(Audio.Sfx.CATCH);
                showMessage("Stir in circles, stop in the green");
            }
        }
        if (specks.size() > 300) {
            specks.subList(0, specks.size() - 300).clear();
        }
    }

    /** Where the stream of water meets the bowl. */
    private double spoutDrop() {
        return Math.clamp(mouseX + 140, BOWL_X - 100, BOWL_X + 40);
    }

    @Override
    public boolean hidesCursor() {
        boolean reaching = job.getPhase() == TempuraJob.Phase.BATTER && settle <= 0
                && job.getWater() < 1 && !holdingJug;
        return overBoard() && !job.isDone() && !reaching
                && job.getPhase() != TempuraJob.Phase.ASSEMBLE
                && (job.getPhase() != TempuraJob.Phase.SPRINKLE || holdingNori)
                && (job.getPhase() != TempuraJob.Phase.SAUCE || holdingSauce);
    }

    @Override
    protected double messageY() {
        return switch (job.getPhase()) {
            case CUT, CHOP -> 120;
            case FLOUR, BATTER -> 150;
            case FRY, ASSEMBLE, SPRINKLE, DONE -> 110;
            case SAUCE -> 456;
        };
    }

    @Override
    protected String title() {
        if (flouring()) {
            return "Flour them";
        }
        if (mixing() && job.getPhase() == TempuraJob.Phase.FRY) {
            return "Mix the batter";
        }
        return switch (job.getPhase()) {
            case CHOP -> "Chop the " + chopping().getDisplayName().toLowerCase(Locale.ROOT);
            case SAUCE -> "Pour the sauce";
            case BATTER -> job.getWater() < 1 ? "Pour the water" : "Mix the batter";
            case FRY -> job.isTakoyaki() ? "Takoyaki pan" : "Fry them";
            case SPRINKLE -> "Seaweed flakes";
            case ASSEMBLE -> "Put it together";
            case FLOUR -> "Flour them";
            case CUT, DONE -> recipe.name();
        };
    }

    @Override
    protected void drawWork(GraphicsContext g) {
        boolean sprinkle = job.getPhase() == TempuraJob.Phase.SPRINKLE && settle <= 0;
        SashimiArt.shelfTab(g, TempuraArt.NORI_ICON, "NORI", TAB_RIGHT, TAB_Y,
                holdingNori && job.getPhase() == TempuraJob.Phase.SPRINKLE, !sprinkle);
        SashimiArt.shelfTab(g, SashimiArt.SOY_BOTTLE, "SAUCE", TAB_RIGHT,
                TAB_Y + TAB_GAP, holdingSauce, job.getPhase() != TempuraJob.Phase.SAUCE);
        if (onBoard()) {
            if (job.getPhase() == TempuraJob.Phase.CUT) {
                drawBoard(g);
            } else if (chips()) {
                drawSliced(g, IngredientArt.whole(chopping()));
            } else {
                drawIngredient(g, job.getChops(), job.getChopped());
            }
            if (overBoard()) {
                SashimiArt.knife(g, mouseX, mouseY);
            }
            return;
        }
        BoilArt.table(g);
        if (flouring()) {
            drawFlour(g);
        } else if (mixing()) {
            drawBatter(g);
        } else if (job.getPhase() == TempuraJob.Phase.FRY
                || (job.getPhase() == TempuraJob.Phase.SPRINKLE
                        || job.getPhase() == TempuraJob.Phase.ASSEMBLE) && settle > 0) {
            if (job.isTakoyaki()) {
                drawTakoyaki(g);
            } else {
                drawFry(g);
            }
        } else {
            drawServed(g);
        }
        drawSpecks(g);
        for (Cheer each : cheers) {
            g.setGlobalAlpha(Math.min(1, 2 * (1.4 - each.age)));
            double wide = PixelText.width(each.text, 3) + 20;
            double middle = Math.min(each.x, 818 - wide / 2);
            g.setFill(Color.web("#2a1a18", 0.85));
            g.fillRect(middle - wide / 2, each.y - each.age * 34 - 6, wide, 32);
            PixelText.shadowed(g, each.text, middle, each.y - each.age * 34, 3,
                    Color.web(each.color), TextAlignment.CENTER);
            g.setGlobalAlpha(1);
        }
    }

    private void drawBoard(GraphicsContext g) {
        if (!trims()) {
            drawSliced(g, board());
            return;
        }
        drawPiece(g, board(), 1, 0);
        // The heads slide off the board once they are cut.
        g.setGlobalAlpha(1 - trimmed);
        drawPiece(g, board(), 0, -150 * trimmed);
        g.setGlobalAlpha(1);
        drawCutLines(g);
    }

    private void drawSpecks(GraphicsContext g) {
        for (Speck each : specks) {
            g.setFill(Color.web(each.color));
            g.fillRect(Math.round(each.x / 4) * 4, Math.round(each.y / 4) * 4, 4, 4);
        }
    }

    /** A piece not yet battered: a slice, a strip, or the whole small fish. */
    private void slice(GraphicsContext g, double x, double y, double width, double coat, int salt) {
        if (whole()) {
            double wide = width * (count < FLOUR_SPOTS.length ? 1.3 : 0.55);
            g.drawImage(Sprites.creature(recipe.species()), x - wide / 2, y - wide * 0.3, wide,
                    wide * 0.6);
        } else if (job.getPlan().cut() == FryPlan.Cut.STRIPS) {
            TempuraArt.sticks(g, x, y, width * 0.8, 70, "#f4c8c0");
        } else {
            SashimiArt.piece(g, recipe.species(), x, y, width, 0);
        }
        TempuraArt.dusting(g, x, y, width * 0.3, width * 0.46, coat, salt);
    }

    /** A piece in its batter, or the chips, which only change colour. */
    private void fried(GraphicsContext g, int piece, double x, double y, double length,
            double turn, int top, int rim) {
        if (job.isChips(piece)) {
            TempuraArt.sticks(g, x, y, length, turn,
                    new String[] {"#f8e49c", "#ffd04a", "#d8901e", "#4a2a14"}[top]);
        } else {
            TempuraArt.piece(g, recipe.species(), x, y,
                    recipe.species() == FishSpecies.SEA_BASS ? length * 1.7 : length, turn, top,
                    rim);
        }
    }

    private void drawFlour(GraphicsContext g) {
        TempuraArt.tray(g, 244, 200, 472, 240);
        // The chips go into the oil as they are.
        for (int i = 0; i < count && !job.isChips(i); i++) {
            double done = flipping[i] > 0 ? 1 - flipping[i] / FLIP_SECONDS : 0;
            // Turned over from right to left where it lies; it stays that way round afterwards.
            double side = Math.round(job.getCoat(i) * TempuraJob.FLOUR_FLIPS) % 2 == 0 ? 1 : -1;
            double flat = side * Math.cos(Math.PI * done);
            double up = Math.sin(Math.PI * done) * 28;
            if (up > 0) {
                g.setFill(Color.color(0, 0, 0, 0.14));
                g.fillOval(flourSpot(i)[0] - 28, flourSpot(i)[1] + 42, 56, 12);
            }
            g.save();
            g.translate(flourSpot(i)[0], flourSpot(i)[1] - up);
            g.scale(Math.abs(flat) < 0.12 ? 0.12 : flat, 1);
            slice(g, 0, 0, 190, job.getCoat(i), 30 + i * 3);
            g.restore();
            if (job.getCoat(i) >= 1) {
                for (int star = 0; star < 3; star++) {
                    TempuraArt.sparkle(g, flourSpot(i)[0] + new int[] {-44, 40, 28}[star],
                            flourSpot(i)[1] + new int[] {-34, -56, 46}[star], time, i + star * 3);
                }
            }
        }
        if (overBoard()) {
            SashimiArt.chopsticks(g, mouseX, mouseY, true);
        }
    }

    private void drawBatter(GraphicsContext g) {
        double water = job.getWater();
        TempuraArt.mixingBowl(g, BOWL_X, BOWL_Y, 1.6, water);
        if (pouring() && tilt > 40) {
            drawStream(g);
        }
        if (water < 1) {
            double x = holdingJug ? mouseX : JUG_X;
            double y = holdingJug ? mouseY : JUG_Y;
            TempuraArt.pitcher(g, x, y, tilt, 1 - water);
            PixelText.shadowed(g, Math.round((1 - water) * 100) + "%", x, y + 106, 2, Color.WHITE,
                    TextAlignment.CENTER);
            if (!holdingJug) {
                drawArrow(g, JUG_X, JUG_Y - 80, time);
            }
            return;
        }
        TempuraArt.pitcher(g, 238, 320, 0, 0);
        drawBatterGauge(g);
        drawStirring(g);
    }

    /** Dry lumps that melt away, ripples at the chopsticks, and sparkles once it is smooth. */
    private void drawStirring(GraphicsContext g) {
        double smooth = Math.min(1, job.getBatter() / TempuraJob.MIXED);
        for (int i = 0; i < 9; i++) {
            double size = (1 - smooth) * (8 + i % 3 * 3);
            TempuraArt.oval(g, i % 2 == 0 ? "#fffdf0" : "#ead9a4",
                    BOWL_X - 84 + i * 67 % 170, BOWL_Y - 4 + i * 29 % 28, size, size * 0.6);
        }
        // The tips go with the mouse; while stirring they stay in the batter.
        double x = overBoard() ? mouseX : BOWL_X + 40;
        double y = overBoard() ? mouseY : BOWL_Y + 6;
        double far = stirring ? Math.max(1, Math.hypot((x - BOWL_X) / 104, (y - BOWL_Y - 8) / 26))
                : 1;
        double tipX = BOWL_X + (x - BOWL_X) / far;
        double tipY = BOWL_Y + 8 + (y - BOWL_Y - 8) / far;
        if (stirring) {
            for (int i = 0; i < 2; i++) {
                double age = (time * 2.2 + i * 0.5) % 1;
                g.setStroke(Color.color(0.82, 0.68, 0.36, 1 - age));
                g.setLineWidth(3);
                g.strokeOval(tipX - 44 * age, tipY - 14 * age, 88 * age, 28 * age);
            }
        }
        SashimiArt.chopsticks(g, tipX, tipY, false);
        if (smooth >= 1 || mixed > 0 && job.getBatter() <= TempuraJob.OVERMIXED) {
            for (int i = 0; i < 4; i++) {
                TempuraArt.sparkle(g, BOWL_X - 110 + i * 72, BOWL_Y - 34 - i % 2 * 18, time, i);
            }
        }
    }

    private void drawStream(GraphicsContext g) {
        double turn = Math.toRadians(tilt);
        double fromX = mouseX + 68 * Math.cos(turn) + 80 * Math.sin(turn);
        double fromY = mouseY + 68 * Math.sin(turn) - 80 * Math.cos(turn);
        double toX = spoutDrop();
        for (int i = 0; i < 26; i++) {
            double p = (i / 26.0 + time * 2.4) % 1;
            g.setFill(Color.web(i % 4 == 0 ? "#ffffff" : "#8fd0f8"));
            g.fillRect(Math.round((fromX + (toX - fromX) * p) / 4) * 4,
                    Math.round((fromY + (BOWL_Y + 6 - fromY) * p * p) / 4) * 4, 8, 12);
        }
        double ring = time * 3 % 1;
        g.setStroke(Color.color(1, 1, 1, 1 - ring));
        g.setLineWidth(3);
        g.strokeOval(toX - 30 * ring, BOWL_Y + 8 - 9 * ring, 60 * ring, 18 * ring);
    }

    private void drawBatterGauge(GraphicsContext g) {
        g.setFill(Hud.INK);
        g.fillRect(376, 96, 208, 22);
        g.setFill(Color.web("#5c9a52"));
        g.fillRect(380 + 200 * TempuraJob.MIXED, 100,
                200 * (TempuraJob.OVERMIXED - TempuraJob.MIXED), 14);
        g.setFill(Color.web("#c8463a"));
        g.fillRect(380 + 200 * TempuraJob.OVERMIXED, 100, 200 * (1 - TempuraJob.OVERMIXED), 14);
        g.setFill(Color.WHITE);
        g.fillRect(380, 103, 200 * Math.min(1, job.getBatter()), 8);
    }

    private void drawFry(GraphicsContext g) {
        BoilArt.stove(g, true, time);
        TempuraArt.pan(g);
        TempuraArt.woodPlate(g, 216, 200);
        TempuraArt.bowl(g, DIP_X, DIP_Y - 6, 0.66, true);
        TempuraArt.basket(g, BASKET_X, BASKET_Y, 78, 104);
        for (int i = 0; i < served.size(); i++) {
            int piece = served.get(i);
            fried(g, piece, BASKET_SPOTS[i][0], BASKET_SPOTS[i][1], 72,
                    i % 2 == 0 ? -14 : 10, job.getDoneness(piece, 1).ordinal(),
                    job.getDoneness(piece, 0).ordinal());
        }
        for (int i = 0; i < count; i++) {
            if (!job.isFrying(i) && !job.isRacked(i) && held != i) {
                drawWaiting(g, i, TRAY_SPOTS[i][0], TRAY_SPOTS[i][1], false);
            }
        }
        drawCrumbs(g);
        for (int i = 0; i < count; i++) {
            if (job.isFrying(i) && !(touched == i && carried)) {
                drawFrying(g, i);
            }
        }
        int inHand = touched >= 0 && carried ? touched : -1;
        if (inHand >= 0) {
            int down = job.isFlipped(inHand) ? 1 : 0;
            fried(g, inHand, mouseX, mouseY, 92, -12,
                    job.getDoneness(inHand, 1 - down).ordinal(),
                    job.getDoneness(inHand, down).ordinal());
            g.setFill(Color.web("#ffd45a"));
            g.fillRect(mouseX - 24, mouseY + 28 + time * 70 % 26, 4, 8);
            g.fillRect(mouseX + 16, mouseY + 24 + (time * 70 + 13) % 26, 4, 8);
        }
        if (held >= 0) {
            drawWaiting(g, held, mouseX, mouseY, true);
        }
        if (overBoard() && settle <= 0) {
            SashimiArt.chopsticks(g, mouseX, mouseY, held < 0 && inHand < 0);
        }
    }

    /** Little bits of batter drifting in the oil, and steam over it. */
    private void drawCrumbs(GraphicsContext g) {
        g.setFill(Color.web("#fff2b8"));
        for (int i = 0; i < 26; i++) {
            double angle = i * 2.39 + time * 0.12 * (i % 2 == 0 ? 1 : -1);
            double far = 0.2 + i * 0.37 % 0.75;
            double bob = (time * 2 + i * 0.31) % 1;
            if (bob < 0.7) {
                g.fillRect(Math.round((480 + Math.cos(angle) * 168 * far) / 4) * 4,
                        Math.round((298 + Math.sin(angle) * 44 * far) / 4) * 4, 4, 4);
            }
        }
        for (int i = 0; i < 4; i++) {
            double age = (time * 0.45 + i * 0.25) % 1;
            g.setFill(Color.color(1, 1, 1, 0.3 * (1 - age)));
            double x = 390 + i * 60 + Math.sin(time * 2 + i) * 8;
            g.fillRect(Math.round(x / 4) * 4, Math.round((244 - age * 90) / 4) * 4, 12, 12);
            g.fillRect(Math.round(x / 4) * 4 + 8, Math.round((228 - age * 90) / 4) * 4, 8, 8);
        }
    }

    /** The takoyaki pan: each hole fills up, then its ball browns and is turned. */
    private void drawTakoyaki(GraphicsContext g) {
        BoilArt.stove(g, true, time);
        TempuraArt.oval(g, "#2a1410", 480, 306, 172, 70);
        TempuraArt.oval(g, "#4a4650", 480, 302, 166, 64);
        TempuraArt.basket(g, BASKET_X, BASKET_Y, 78, 104);
        for (int i = 0; i < served.size(); i++) {
            ball(g, served.get(i), BASKET_SPOTS[i][0], BASKET_SPOTS[i][1], 0.8);
        }
        for (int i = 0; i < count; i++) {
            double x = OIL_SPOTS[i][0];
            double y = OIL_SPOTS[i][1];
            TempuraArt.oval(g, "#1e1a22", x, y, 50, 24);
            if (job.isRacked(i)) {
                continue;
            }
            if (job.isFrying(i)) {
                if (!(touched == i && carried)) {
                    double done = flipping[i] > 0 ? 1 - flipping[i] / FLIP_SECONDS : 1;
                    ball(g, i, x, y - 8 - Math.sin(Math.PI * done) * 40, 1);
                    int down = job.isFlipped(i) ? 1 : 0;
                    TempuraArt.meter(g, x, y < 300 ? y - 54 : y + 34, job.getSideSeconds(i, down),
                            job.isFlipped(i) ? job.getDoneness(i, 0).ordinal() : -1, time);
                }
                continue;
            }
            if (job.getFill(i) > 0) {
                TempuraArt.oval(g, "#f4e0a8", x, y, 42, 19);
            }
            if (job.getFill(i) > 1) {
                TempuraArt.oval(g, "#8a6a3a", x, y - 2, 14, 9);
            }
            PixelText.shadowed(g, job.getFill(i) + "/" + TempuraJob.FILLS, x, y - 6, 1.5,
                    Color.WHITE, TextAlignment.CENTER);
        }
        if (touched >= 0 && carried) {
            ball(g, touched, mouseX, mouseY, 1);
        }
        if (overBoard() && settle <= 0) {
            SashimiArt.chopsticks(g, mouseX, mouseY, !(touched >= 0 && carried));
        }
    }

    /** One takoyaki, its top showing the side that is not on the iron. */
    private void ball(GraphicsContext g, int piece, double x, double y, double size) {
        int down = job.isFlipped(piece) ? 1 : 0;
        String[] tones = {"#f4e0a8", "#e8a030", "#b86414", "#3a2010"};
        TempuraArt.oval(g, "#2a1410", x, y, 38 * size, 28 * size);
        TempuraArt.oval(g, tones[job.getDoneness(piece, down).ordinal()], x, y, 34 * size,
                24 * size);
        TempuraArt.oval(g, tones[job.getDoneness(piece, 1 - down).ordinal()], x, y - 6 * size,
                26 * size, 14 * size);
        TempuraArt.oval(g, "#fff0c0", x - 10 * size, y - 12 * size, 8 * size, 4 * size);
    }

    private void drawWaiting(GraphicsContext g, int piece, double x, double y, boolean lifted) {
        if (job.isChips(piece)) {
            TempuraArt.sticks(g, x, y, 84, -8, dipped[piece] ? "#fbf3c8" : "#f8e49c");
        } else if (dipped[piece]) {
            fried(g, piece, x, y, 84, -8, 0, 0);
            g.setFill(Color.web("#f4e8c0"));
            g.fillRect(x - 20, y + 24 + time * 40 % 20, 8, 12);
        } else {
            slice(g, x, y, lifted ? 104 : 82, 1, 50 + piece * 3);
        }
    }

    private void drawFrying(GraphicsContext g, int i) {
        double[] at = OIL_SPOTS[slot[i]];
        int down = job.isFlipped(i) ? 1 : 0;
        int rim = job.getDoneness(i, down).ordinal();
        int top = job.getDoneness(i, 1 - down).ordinal();
        TempuraArt.bubbles(g, at[0], at[1], time, 60 + i * 5);
        double done = flipping[i] > 0 ? 1 - flipping[i] / FLIP_SECONDS : 1;
        double up = Math.sin(Math.PI * done) * 54;
        double flat = Math.cos(Math.PI * 2 * done);
        g.save();
        g.translate(at[0], at[1] - up + Math.sin(time * 6 + i) * 2);
        g.rotate(Math.sin(time * 3 + i * 2) * 3);
        g.scale(1, Math.abs(flat) < 0.12 ? 0.12 : flat);
        fried(g, i, 0, 0, 92, i % 2 == 0 ? -8 : 8, top, rim);
        g.restore();
        if (rim == TempuraJob.Doneness.GOLD.ordinal()) {
            TempuraArt.sparkle(g, at[0] - 52, at[1] - 16, time, i);
            TempuraArt.sparkle(g, at[0] + 52, at[1] + 8, time, i + 2);
        }
        double y = at[1] < 300 ? at[1] - 52 : at[1] + 36;
        TempuraArt.meter(g, at[0], y, job.getSideSeconds(i, down),
                job.isFlipped(i) ? top : -1, time);
    }

    /** The worst-looking side settles the colour of a whole dish: burnt, then raw, then deep. */
    private int crust() {
        int[] seen = new int[4];
        for (int i = 0; i < count; i++) {
            seen[job.getDoneness(i, 0).ordinal()]++;
            seen[job.getDoneness(i, 1).ordinal()]++;
        }
        for (TempuraJob.Doneness each : new TempuraJob.Doneness[] {TempuraJob.Doneness.BURNT,
                TempuraJob.Doneness.RAW, TempuraJob.Doneness.DEEP}) {
            if (seen[each.ordinal()] > count / 2) {
                return each.ordinal();
            }
        }
        return TempuraJob.Doneness.GOLD.ordinal();
    }

    private void drawDish(GraphicsContext g) {
        FriedDishArt.draw(g, recipe.species(), 454, 268, 4, crust(),
                job.getToppings().isEmpty() ? 9 : job.getPlaced());
        drawPlan(g);
        for (int i = 0; i < tray.size(); i++) {
            int layer = tray.get(i);
            double x = trayX(i);
            Hud.panel(g, x - TRAY_GAP / 2 + 4, TRAY_Y - 40, TRAY_GAP - 8, 80);
            g.setGlobalAlpha(layer < job.getPlaced() ? 0.3 : 1);
            FriedDishArt.ingredient(g, recipe.species(), layer, x, TRAY_Y - 8, TRAY_GAP - 24, 44);
            String name = job.getToppings().get(layer);
            PixelText.plain(g, caps(name), x, TRAY_Y + 22, name.length() > 9 ? 1.25 : 1.5,
                    Hud.INK);
            g.setGlobalAlpha(1);
        }
    }

    /** What is being made, top left, and what lies on what: the stack stays level with the middle of the plate. */
    private void drawPlan(GraphicsContext g) {
        Hud.panel(g, 138, 134, 160, 128);
        PixelText.plain(g, caps("Finished dish"), 218, 141, 1.25, Hud.INK);
        ServedArt.draw(g, recipe, 214, 216, 0.75, false);
        List<String> toppings = job.getToppings();
        int layers = toppings.size();
        double high = Math.min(33, 231.0 / layers);
        for (int i = 0; i < layers; i++) {
            double top = 268 + layers * high / 2 - (i + 1) * high;
            Hud.panel(g, 610, top, 214, high - 3);
            g.setGlobalAlpha(i < job.getPlaced() ? 0.35 : 1);
            // the ends are named; only what goes between them is numbered, from the bottom up
            String place = i == 0 ? caps("Bottom") : i == layers - 1 ? caps("Top")
                    : String.valueOf(i);
            PixelText.plain(g, place, 636, top + high / 2 - 7, place.length() > 2 ? 1.25 : 1.5,
                    Hud.INK);
            FriedDishArt.ingredient(g, recipe.species(), i, 682, top + high / 2 - 1.5, 40,
                    high - 8);
            PixelText.plain(g, caps(toppings.get(i)), 764, top + high / 2 - 7,
                    toppings.get(i).length() > 11 ? 1 : 1.25, Hud.INK);
            g.setGlobalAlpha(1);
        }
    }

    /** Capitals in English; the Thai word list is matched as written. */
    private static String caps(String name) {
        return Lang.isThai() ? name : name.toUpperCase(Locale.ROOT);
    }

    private void drawServed(GraphicsContext g) {
        drawPuddles(g, Color.web("#7a4018", 0.85));
        if (job.getPhase() == TempuraJob.Phase.ASSEMBLE) {
            drawDish(g);
        } else {
            int done = crust();
            if (done == TempuraJob.Doneness.GOLD.ordinal()) {
                ServedArt.draw(g, recipe, 450, 336, 2, false);
            } else {
                ServedArt.spoiled(g, recipe.species(), 450, 336, done);
            }
            TempuraArt.cup(g);
        }
        for (int i = 0; i < flakes.size(); i++) {
            double[] flake = flakes.get(i);
            g.setFill(Color.web(i % 2 == 0 ? "#3f8a3a" : "#6cbc58"));
            g.fillRect(Math.round(flake[0] / 4) * 4, Math.round((flake[1] - flake[2]) / 4) * 4,
                    i % 3 == 0 ? 8 : 4, 4);
        }
        if (holdingNori || shake > 0) {
            double swing = shake > 0 ? Math.sin(shake * 40) * 18 : 0;
            TempuraArt.noriShaker(g, mouseX, mouseY - 20 + swing, 150 + swing);
        }
        if (job.getPhase() == TempuraJob.Phase.SPRINKLE) {
            PixelText.shadowed(g, job.getShakes() + "/" + TempuraJob.SHAKES, 480, 160, 3,
                    Color.WHITE, TextAlignment.CENTER);
        }
        if (sauceLevel > 0) {
            double r = Math.sqrt(Math.min(1, sauceLevel));
            TempuraArt.oval(g, "#7a4018", CUP_X, CUP_Y, 34 * r, 12 * r);
        }
        if (job.getPhase() == TempuraJob.Phase.SAUCE && holdingSauce) {
            drawGauge(g, sauce.getLevel(), HoldTask.ENOUGH);
            drawBottleAim(g, SashimiArt.SOY_BOTTLE, SashimiArt.liquid(Condiment.SOY), CUP_X, CUP_Y,
                    tipped, time);
        }
    }
}
