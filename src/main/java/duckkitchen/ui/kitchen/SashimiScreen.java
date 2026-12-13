package duckkitchen.ui.kitchen;

import duckkitchen.logic.cooking.Condiment;
import duckkitchen.logic.cooking.CookingJob;
import duckkitchen.logic.cooking.SashimiJob;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.prep.HoldTask;
import duckkitchen.ui.art.SashimiArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.Navigator;
import java.util.Comparator;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Making sashimi by hand: slice the fish, arrange it, add wasabi and the condiment. */
public class SashimiScreen extends CookingScreen {

    private static final int SLICES = 5;
    private static final double DISH_X = 760;
    private static final double DISH_Y = 420;
    private static final double FINISH_SECONDS = 1.8;

    private final SashimiJob job;

    private HoldTask sauce;
    private int slips;
    private int held = -1;
    private boolean holding;
    private boolean down;
    private double sauceLevel;
    /** True while the bottle is tipped over the table. */
    private boolean tipped;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param seat seat whose order is cooked
     */
    public SashimiScreen(Navigator navigator, GameState state, int seat) {
        super(navigator, state, seat);
        this.job = new SashimiJob(List.of(recipe.species()));
        if (job.getPhase() == SashimiJob.Phase.CUT) {
            layLines(SashimiArt.block(job.cutting()), SLICES);
            showMessage("Drag the knife down a dashed line");
        } else {
            showMessage("Carry each piece to the plate");
        }
    }

    @Override
    protected CookingJob job() {
        return job;
    }

    /** Where a piece waits to be picked up. */
    private double[] waitingSpot(int index) {
        double gap = job.getWaiting().contains(FishSpecies.OYSTER) ? 115 : 78;
        return new double[] {215 + index * gap, 160};
    }

    private static boolean inTab(double x, double y, int row) {
        double top = TAB_Y + row * TAB_GAP;
        return x >= TAB_RIGHT && x <= TAB_RIGHT + TAB_W && y >= top && y <= top + TAB_H;
    }

    @Override
    protected void press(double x, double y) {
        down = true;
        switch (job.getPhase()) {
            case CUT -> knife.press(x, y);
            case ARRANGE -> pickUp(x, y);
            case WASABI -> {
                if (inTab(x, y, 0)) {
                    holding = true;
                    Audio.play(Audio.Sfx.PICK);
                } else {
                    dropWasabi(x, y);
                }
            }
            case SAUCE -> pressSauce(x, y);
            case DONE -> {
            }
        }
    }

    /** Puts the wasabi that is held on the plate, if the spot is free. */
    private void dropWasabi(double x, double y) {
        if (holding && job.addWasabi(x, y)) {
            holding = false;
            Audio.play(Audio.Sfx.SQUISH);
            startSauce();
        } else if (holding && SashimiJob.onPlate(x, y)) {
            showMessage("Not on the fish");
        }
    }

    private void pickUp(double x, double y) {
        for (int i = 0; i < job.getWaiting().size(); i++) {
            double[] spot = waitingSpot(i);
            if (Math.abs(x - spot[0]) < 36 && Math.abs(y - spot[1]) < 70) {
                held = i;
                Audio.play(Audio.Sfx.PICK);
                return;
            }
        }
    }

    private void startSauce() {
        sauce = new HoldTask(List.of(new double[] {DISH_X, DISH_Y}));
        slips = 0;
        showMessage(job.laysLemon() ? "Now lay a slice of lemon on the plate"
                : "Take the bottle and hold it over the dish");
    }

    private boolean lemon() {
        return job.getCondiment() == Condiment.LEMON;
    }

    private void pressSauce(double x, double y) {
        if (inTab(x, y, 1)) {
            holding = true;
            Audio.play(Audio.Sfx.PICK);
        } else if (holding && job.laysLemon()) {
            if (job.addLemon(x, y)) {
                holding = false;
                wait = 0;
                Audio.play(Audio.Sfx.PUT);
                cheer();
            } else if (SashimiJob.onPlate(x, y)) {
                showMessage("Not on the fish");
            }
        } else if (holding && linesUp(DISH_X, DISH_Y)) {
            tipped = true;
            sauce.press(DISH_X, DISH_Y);
        } else if (holding) {
            showMessage("Bring the bottle over the dish");
        }
    }

    @Override
    public void mouseDragged(double x, double y) {
        mouseMoved(x, y);
        if (job.getPhase() == SashimiJob.Phase.CUT) {
            dragKnife(x, y);
        }
    }

    @Override
    public void mouseReleased(double x, double y) {
        mouseMoved(x, y);
        boolean poured = tipped;
        down = false;
        tipped = false;
        if (job.getPhase() == SashimiJob.Phase.CUT) {
            knife.release();
        } else if (held >= 0) {
            // The piece hangs below the tips of the chopsticks.
            if (!job.place(held, x, y + 40)) {
                showMessage("Put it on the plate");
            } else {
                Audio.play(Audio.Sfx.PUT);
                if (job.getPhase() == SashimiJob.Phase.WASABI) {
                    showMessage("Now the wasabi");
                } else if (job.getPhase() == SashimiJob.Phase.SAUCE) {
                    startSauce();
                }
            }
            held = -1;
        } else if (job.getPhase() == SashimiJob.Phase.SAUCE && poured) {
            pourEnds();
        } else if (job.getPhase() == SashimiJob.Phase.WASABI && !inTab(x, y, 0)) {
            // Wasabi can be dragged from its bowl and let go on the plate.
            dropWasabi(x, y);
        }
    }

    private void pourEnds() {
        boolean poured = sauce.getLevel() > 0;
        sauceLevel = sauce.getLevel();
        sauce.release();
        if (sauce.isDone()) {
            holding = false;
            wait = 0;
            job.finishSauce();
            cheer();
        } else if (poured) {
            showMessage("A little more");
        }
    }

    @Override
    protected void update(double seconds) {
        boolean pouring = job.getPhase() == SashimiJob.Phase.SAUCE && tipped;
        Audio.hold(Audio.Sfx.TRICKLE, pouring && linesUp(DISH_X, DISH_Y));
        if (pouring && !linesUp(DISH_X, DISH_Y)) {
            tipped = false;
            sauce.spill();
            job.addMistakes(1);
            slips++;
            spill(mouseX, Math.max(mouseY + 30, 200));
        }
        switch (job.getPhase()) {
            case CUT -> afterCuts(seconds);
            case SAUCE -> {
                if (down && !job.laysLemon()) {
                    sauce.update(seconds);
                    sauceLevel = sauce.getLevel();
                    if (sauce.getMistakes() > slips) {
                        job.addMistakes(sauce.getMistakes() - slips);
                        slips = sauce.getMistakes();
                        tipped = false;
                        warn("Too much! Pour again");
                    }
                }
            }
            case DONE -> {
                wait += seconds;
                if (wait >= FINISH_SECONDS) {
                    finish();
                }
            }
            default -> {
            }
        }
    }

    /** A short pause to look at the slices before they move on. */
    private void afterCuts(double seconds) {
        if (cutDone(seconds, 0.7)) {
            job.finishCut();
            wait = 0;
            showMessage("Carry each piece to the plate");
        }
    }

    @Override
    public boolean hidesCursor() {
        return overBoard() && (job.getPhase() == SashimiJob.Phase.CUT
                || job.getPhase() == SashimiJob.Phase.ARRANGE);
    }

    /** Below the plate when the top is taken by the pieces or by the gauge. */
    @Override
    protected double messageY() {
        boolean below = job.getPhase() == SashimiJob.Phase.ARRANGE
                || job.getPhase() == SashimiJob.Phase.SAUCE;
        return below ? 466 : 120;
    }

    @Override
    protected String title() {
        return switch (job.getPhase()) {
            case ARRANGE -> "Arrange it";
            case WASABI -> "Add wasabi";
            case SAUCE -> "Add " + job.getCondiment().getWords();
            case CUT, DONE -> recipe.name();
        };
    }

    @Override
    protected void drawWork(GraphicsContext g) {
        boolean wasabiTurn = job.getPhase() == SashimiJob.Phase.WASABI;
        boolean sauceTurn = job.getPhase() == SashimiJob.Phase.SAUCE;
        SashimiArt.wasabiTab(g, TAB_RIGHT, TAB_Y, wasabiTurn, !wasabiTurn);
        SashimiArt.sauceTab(g, job.getCondiment(), TAB_RIGHT, TAB_Y + TAB_GAP, sauceTurn,
                !sauceTurn);
        if (job.getPhase() == SashimiJob.Phase.CUT) {
            drawSliced(g, SashimiArt.block(job.cutting()));
            if (hidesCursor()) {
                SashimiArt.knife(g, mouseX, mouseY);
            }
        } else {
            drawPlate(g);
            drawHands(g);
        }
    }

    private void drawPlate(GraphicsContext g) {
        SashimiArt.plate(g);
        drawPuddles(g, Color.web("#4a2a18", 0.85));
        if (job.getPhase() == SashimiJob.Phase.DONE) {
            SashimiArt.flag(g, recipe.species());
            if (!job.laysLemon()) {
                SashimiArt.ginger(g);
            }
        }
        // Left to right, so each piece leans on the one before.
        job.getPlaced().stream().sorted(Comparator.comparingDouble(SashimiJob.Placed::x))
                .forEach(p -> SashimiArt.piece(g, p.species(), p.x(), p.y(), 290, 14));
        for (int i = 0; i < job.getWaiting().size(); i++) {
            if (i != held) {
                double[] spot = waitingSpot(i);
                SashimiArt.piece(g, job.getWaiting().get(i), spot[0], spot[1], 250, 0);
            }
        }
        if (job.getPhase().ordinal() >= SashimiJob.Phase.SAUCE.ordinal()) {
            if (job.needsWasabi()) {
                SashimiArt.wasabi(g, job.getWasabiX(), job.getWasabiY() - 8);
            }
            if (!job.laysLemon()) {
                SashimiArt.sauceDish(g, job.getCondiment(), DISH_X, DISH_Y, sauceLevel);
            } else if (job.isDone()) {
                SashimiArt.lemon(g, job.getLemonX(), job.getLemonY());
            }
        }
    }

    /** What the player holds, and the gauge or the stars above the plate. */
    private void drawHands(GraphicsContext g) {
        if (job.getPhase() == SashimiJob.Phase.ARRANGE) {
            if (held >= 0) {
                SashimiArt.piece(g, job.getWaiting().get(held), mouseX, mouseY + 40, 290, 6);
            }
            if (hidesCursor()) {
                SashimiArt.chopsticks(g, mouseX, mouseY, held < 0);
            }
        } else if (job.getPhase() == SashimiJob.Phase.WASABI && holding) {
            SashimiArt.wasabi(g, mouseX, mouseY - 8);
            SashimiArt.chopsticks(g, mouseX + 5, mouseY - 5, false);
        } else if (job.getPhase() == SashimiJob.Phase.SAUCE && holding) {
            if (job.laysLemon()) {
                SashimiArt.lemon(g, mouseX, mouseY);
            } else {
                drawGauge(g, sauce.getLevel(), HoldTask.ENOUGH);
                drawBottleAim(g, SashimiArt.bottle(job.getCondiment()),
                        SashimiArt.liquid(job.getCondiment()), DISH_X, DISH_Y, tipped,
                        System.nanoTime() / 1e9);
            }
        }
    }
}
