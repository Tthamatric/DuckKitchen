package duckkitchen.ui.kitchen;

import duckkitchen.logic.cooking.CookingJob;
import duckkitchen.logic.cooking.Ingredient;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.game.MissingFishException;
import duckkitchen.logic.game.StorageFullException;
import duckkitchen.logic.prep.CutTask;
import duckkitchen.ui.art.KitchenArt;
import duckkitchen.ui.art.FishArt;
import duckkitchen.ui.art.IngredientArt;
import duckkitchen.ui.art.PrepArt;
import duckkitchen.ui.art.SashimiArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import duckkitchen.ui.dock.OrderPanel;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * What the cooking screens share: the order being cooked and the list of orders, the board and
 * knife, the tabs of the ways to cook, and the finished plate going to the counter.
 */
public abstract class CookingScreen extends BaseScreen {

    /** Where the thing being cut lies on the board. */
    protected static final double BLOCK_X = 220;
    protected static final double BLOCK_Y = 135;
    protected static final double BLOCK_W = 560;
    protected static final double BLOCK_H = 340;
    /** The column of tools on the right. */
    protected static final double TAB_RIGHT = 844;
    protected static final double TAB_Y = 108;
    protected static final double TAB_W = 96;
    protected static final double TAB_H = 84;
    protected static final double TAB_GAP = 102;
    private static final double TAB_LEFT = 20;
    /** How near the mouse must be for a bottle to line up over what it pours into. */
    private static final double SNAP = 110;
    /** How high over its target a bottle pours from. */
    protected static final double POUR_HEIGHT = 70;

    /** The order being cooked. */
    protected final Recipe recipe;

    protected double mouseX;
    protected double mouseY;
    /** Time spent on a pause between steps. */
    protected double wait;
    protected CutTask knife;
    /** Left, right, top and bottom of the painted part of what is on the board. */
    private double[] bounds;
    private double[] cuts;
    /** True while the cut lines run along the thing instead of across it. */
    private boolean lengthwise;
    /** How far the trimmed end of an ingredient has flown to the bin, 0 to 1. */
    private double trimmed;
    private int slips;
    /** Where something was spilled: {x, y}. */
    private final List<double[]> puddles = new ArrayList<>();

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param seat seat whose order is cooked
     */
    protected CookingScreen(Navigator navigator, GameState state, int seat) {
        super(navigator, state);
        this.recipe = state.getBar().getCustomer(seat).order().getRecipe();
    }

    /**
     * @return the screen that cooks the order of that seat, the way it was ordered
     */
    static CookingScreen of(Navigator navigator, GameState state, int seat) {
        return switch (state.getBar().getCustomer(seat).order().getRecipe().method()) {
            case SASHIMI -> new SashimiScreen(navigator, state, seat);
            case BOIL -> new BoilScreen(navigator, state, seat);
            case TEMPURA -> new TempuraScreen(navigator, state, seat);
            case GRILL -> new GrillScreen(navigator, state, seat);
        };
    }

    /** @return the plate being made */
    protected abstract CookingJob job();

    /** @return title shown above the board */
    protected abstract String title();

    /**
     * Draws this screen's own part on top of the board and the tabs.
     *
     * @param g where to draw
     */
    protected abstract void drawWork(GraphicsContext g);

    /** @return how far down a short message goes */
    protected abstract double messageY();

    /**
     * @param x where the mouse went down
     * @param y where the mouse went down
     */
    protected abstract void press(double x, double y);

    /**
     * Puts something on the board and marks where the knife goes.
     *
     * @param image what lies on the board
     * @param pieces how many even pieces to cut it into, if no places are given
     * @param at places of the cuts, in squares of the picture from its left edge
     */
    protected final void layLines(Image image, int pieces, double... at) {
        lengthwise = false;
        bounds = painted(image);
        cuts = new double[at.length == 0 ? pieces - 1 : at.length];
        List<List<double[]>> lines = new ArrayList<>();
        for (int i = 0; i < cuts.length; i++) {
            cuts[i] = at.length == 0
                    ? bounds[0] + (i + 1) * (bounds[1] - bounds[0]) / pieces
                    : BLOCK_X + at[i] * FishArt.S * BLOCK_W / image.getWidth();
            List<double[]> points = new ArrayList<>();
            for (double y = bounds[2] - 10; y <= bounds[3] + 10; y += 10) {
                points.add(new double[] {cuts[i], y});
            }
            lines.add(points);
        }
        knife = new CutTask(lines);
        slips = 0;
        wait = 0;
    }

    /** Like {@link #layLines} but with level cuts, for long thin strips. */
    protected final void layStrips(Image image, int strips) {
        lengthwise = true;
        bounds = painted(image);
        cuts = new double[strips - 1];
        List<List<double[]>> lines = new ArrayList<>();
        for (int i = 0; i < cuts.length; i++) {
            cuts[i] = bounds[2] + (i + 1) * (bounds[3] - bounds[2]) / strips;
            List<double[]> points = new ArrayList<>();
            for (double x = bounds[0] - 10; x <= bounds[1] + 10; x += 10) {
                points.add(new double[] {x, cuts[i]});
            }
            lines.add(points);
        }
        knife = new CutTask(lines);
        slips = 0;
        wait = 0;
    }

    /** Puts an ingredient on the board, with its end to trim and two cuts. */
    protected final void layIngredient(Ingredient item) {
        trimmed = 0;
        layLines(IngredientArt.whole(item), 0, IngredientArt.cuts(item));
        showMessage(IngredientArt.message(item));
    }

    /** Lets the trimmed end of the ingredient fly once it is off. */
    protected final void trimFalls(double seconds) {
        if (knife.isCut(0)) {
            trimmed = Math.min(1, trimmed + seconds * 1.8);
        }
    }

    /** The ingredient on the board; its end spins away into the bin once cut off. */
    protected final void drawIngredient(GraphicsContext g, List<Ingredient> chops, int done) {
        Ingredient item = chops.get(done);
        Image image = IngredientArt.whole(item);
        int inBin = (int) chops.stream().limit(done).filter(IngredientArt::trims).count();
        boolean keeps = !IngredientArt.trims(item);
        PrepArt.bin(g, inBin + (!keeps && trimmed == 1 ? 1 : 0));
        for (int i = 0; i <= cutCount(); i++) {
            if (i == 0 && knife.isCut(0) && !keeps) {
                if (trimmed < 1) {
                    flyingEnd(g, image);
                }
                continue;
            }
            double shift = 0;
            for (int line = keeps ? 0 : 1; (keeps || i > 0) && line < cutCount(); line++) {
                if (knife.isCut(line)) {
                    shift += line < i ? 14 : -14;
                }
            }
            drawPiece(g, image, i, shift);
        }
        drawCutLines(g);
    }

    private void flyingEnd(GraphicsContext g, Image image) {
        double left = pieceLeft(0);
        double width = pieceLeft(1) - left;
        double mid = left + width / 2;
        double size = 1 - 0.7 * trimmed;
        g.save();
        g.translate(mid + (PrepArt.BIN_X - mid) * trimmed,
                305 + (PrepArt.BIN_Y - 305) * trimmed - Math.sin(trimmed * Math.PI) * 150);
        g.rotate(trimmed * 360);
        g.drawImage(image, 0, 0, width * image.getWidth() / BLOCK_W, image.getHeight(),
                -width * size / 2, -BLOCK_H * size / 2, width * size, BLOCK_H * size);
        g.restore();
    }

    private static double[] painted(Image image) {
        PixelReader pixels = image.getPixelReader();
        double left = image.getWidth();
        double right = 0;
        double top = image.getHeight();
        double bottom = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (pixels.getArgb(x, y) >>> 24 > 0) {
                    left = Math.min(left, x);
                    right = Math.max(right, x + 1);
                    top = Math.min(top, y);
                    bottom = Math.max(bottom, y + 1);
                }
            }
        }
        double across = BLOCK_W / image.getWidth();
        double down = BLOCK_H / image.getHeight();
        return new double[] {BLOCK_X + left * across, BLOCK_X + right * across,
            BLOCK_Y + top * down, BLOCK_Y + bottom * down};
    }

    /** @return how many cut lines are on the board */
    protected final int cutCount() {
        return cuts.length;
    }

    /** @return left edge of a piece on the board; the piece after the last gives the right edge */
    protected final double pieceLeft(int piece) {
        return piece == 0 ? BLOCK_X : piece > cuts.length ? BLOCK_X + BLOCK_W : cuts[piece - 1];
    }

    /**
     * Draws the part of the picture between two cut lines.
     *
     * @param g where to draw
     * @param image what lies on the board
     * @param piece which piece, from the left
     * @param shift how far it has moved apart from its neighbours
     */
    protected final void drawPiece(GraphicsContext g, Image image, int piece, double shift) {
        double left = pieceLeft(piece);
        double width = pieceLeft(piece + 1) - left;
        double scale = image.getWidth() / BLOCK_W;
        g.drawImage(image, (left - BLOCK_X) * scale, 0, width * scale, image.getHeight(),
                left + shift, BLOCK_Y, width, BLOCK_H);
    }

    /** Draws the dashed lines that are still to be cut. */
    protected final void drawCutLines(GraphicsContext g) {
        for (int i = 0; i < cuts.length; i++) {
            if (!knife.isCut(i)) {
                PrepArt.cutLine(g, lengthwise
                        ? new double[] {bounds[0] - 10, cuts[i], bounds[1] + 10, cuts[i]}
                        : new double[] {cuts[i], bounds[2] - 10, cuts[i], bounds[3] + 10});
            }
        }
    }

    /** The fish on the board, its slices moving apart as each cut is finished. */
    protected final void drawSliced(GraphicsContext g, Image image) {
        for (int i = 0; i <= cuts.length; i++) {
            double shift = 0;
            for (int line = 0; line < cuts.length; line++) {
                if (knife.isCut(line)) {
                    shift += line < i ? 12 : -12;
                }
            }
            if (lengthwise) {
                drawStrip(g, image, i, shift);
            } else {
                drawPiece(g, image, i, shift);
            }
        }
        drawCutLines(g);
    }

    /** The part of the picture between two level cut lines. */
    private void drawStrip(GraphicsContext g, Image image, int strip, double shift) {
        double top = strip == 0 ? BLOCK_Y : cuts[strip - 1];
        double high = (strip == cuts.length ? BLOCK_Y + BLOCK_H : cuts[strip]) - top;
        double scale = image.getHeight() / BLOCK_H;
        g.drawImage(image, 0, (top - BLOCK_Y) * scale, image.getWidth(), high * scale,
                BLOCK_X, top + shift, BLOCK_W, high);
    }

    /** Drags the knife and counts the times it left its line. */
    protected final void dragKnife(double x, double y) {
        long before = cutLines();
        knife.drag(x, y);
        if (cutLines() > before) {
            Audio.play(Audio.Sfx.CHOP);
        }
        if (knife.getMistakes() > slips) {
            job().addMistakes(knife.getMistakes() - slips);
            slips = knife.getMistakes();
            warn("Easy! Stay on the line");
        }
    }

    private long cutLines() {
        return IntStream.range(0, cuts.length).filter(knife::isCut).count();
    }

    /** @return true once everything is cut and has been looked at for a moment */
    protected final boolean cutDone(double seconds, double pause) {
        if (!knife.isDone()) {
            return false;
        }
        wait += seconds;
        return wait > pause;
    }

    /** Says what went wrong. */
    protected final void warn(String text) {
        showMessage(text);
        Audio.play(Audio.Sfx.ERROR);
    }

    /** Leaves a puddle where something missed. */
    protected final void spill(double x, double y) {
        puddles.add(new double[] {x, y});
        warn("Spilled! Mind where you pour");
    }

    /** The puddles of this colour, drawn on the table. */
    protected final void drawPuddles(GraphicsContext g, Color liquid) {
        g.setFill(liquid);
        for (double[] at : puddles) {
            g.fillOval(at[0] - 22, at[1] - 8, 44, 16);
            g.fillOval(at[0] + 16, at[1] + 2, 16, 8);
            g.fillOval(at[0] - 34, at[1] - 4, 10, 6);
        }
    }

    /** Plays the sound of a finished plate. */
    protected final void cheer() {
        Audio.play(job().getMistakes() == 0 ? Audio.Sfx.PERFECT : Audio.Sfx.BELL);
    }

    /** @return true if a bottle held at the mouse would line up over the target */
    protected final boolean linesUp(double x, double y) {
        return Math.abs(mouseX - x) < SNAP && mouseY > y - POUR_HEIGHT - SNAP && mouseY < y + 60;
    }

    /** A bobbing arrow whose point is just above the thing to click. */
    protected static void drawArrow(GraphicsContext g, double x, double point, double time) {
        double top = point - 54 + Math.abs(Math.sin(time * 4)) * 10;
        for (int row = 0; row < 4; row++) {
            g.setFill(Hud.INK);
            g.fillRect(x - 28 + row * 6, top + 16 + row * 6, 56 - row * 12, 10);
        }
        g.setFill(Hud.INK);
        g.fillRect(x - 12, top - 4, 24, 24);
        g.setFill(Color.web("#ffd45a"));
        g.fillRect(x - 8, top, 16, 20);
        for (int row = 0; row < 4; row++) {
            g.fillRect(x - 22 + row * 6, top + 18 + row * 6, 44 - row * 12, 6);
        }
    }

    /**
     * A bottle in the hand. Near what it pours into it lines up over the middle, so the stream
     * cannot miss; farther off an arrow shows where to take it.
     *
     * @param x middle of the target
     * @param y where the stream lands
     */
    protected final void drawBottleAim(GraphicsContext g, Image bottle, Color stream, double x,
            double y, boolean pouring, double time) {
        if (linesUp(x, y)) {
            SashimiArt.tip(g, bottle, stream, x, y - POUR_HEIGHT, pouring, y);
        } else {
            drawArrow(g, x, y - 20, time);
            SashimiArt.tip(g, bottle, stream, mouseX, mouseY, false, y);
        }
    }

    /** A bar showing how far the soy or the soup has got, with the good part marked. */
    protected static void drawGauge(GraphicsContext g, double level, double enough) {
        g.setFill(Hud.INK);
        g.fillRect(376, 96, 208, 22);
        g.setFill(Color.web("#5c9a52"));
        g.fillRect(380 + 200 * enough, 100, 200 * (1 - enough), 14);
        g.setFill(Color.WHITE);
        g.fillRect(380, 103, 200 * Math.min(1, level), 8);
    }

    /** Puts the finished plate on the counter. */
    protected final void finish() {
        try {
            state.cook(recipe, job().stars());
            navigator.showDock();
        } catch (MissingFishException | StorageFullException problem) {
            showMessage(problem.getMessage());
        }
    }

    @Override
    public final void mousePressed(double x, double y) {
        mouseMoved(x, y);
        if (OrderPanel.over(state, OrderPanel.Place.KITCHEN, x, y)) {
            OrderPanel.click(state, OrderPanel.Place.KITCHEN, x, y);
        } else {
            press(x, y);
        }
    }

    @Override
    public void mouseMoved(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ESCAPE) {
            navigator.show(new KitchenScreen(navigator, state, recipe.method()));
        }
    }

    /** @return true if the mouse is over the board, between the two columns of tabs */
    protected final boolean overBoard() {
        return mouseX > TAB_LEFT + TAB_W + 8 && mouseX < TAB_RIGHT - 8
                && !OrderPanel.over(state, OrderPanel.Place.KITCHEN, mouseX, mouseY);
    }

    @Override
    protected void drawMessage(GraphicsContext g, String text) {
        if (!job().isDone()) {
            Hud.pixelPanel(g, text, WIDTH / 2, messageY());
        }
    }

    @Override
    protected final void draw(GraphicsContext g) {
        KitchenArt.room(g, recipe.method().getTab(), state.getClock().getPhase(),
                System.nanoTime() / 1_000_000 % 600_000 / 1000.0);
        Hud.board(g, 130, 90, 700, 390);
        Hud.starBar(g, WIDTH / 2, job().progress(), job().getMistakes(), job().limits(),
                job().isDone());
        OrderPanel.draw(g, state, OrderPanel.Place.KITCHEN, recipe::equals);
        SashimiArt.beam(g, TAB_RIGHT, TAB_Y);
        KitchenArt.plaque(g, WIDTH / 2, 46, PixelText.width(title(), 2.5) + 36);
        PixelText.shadowed(g, title(), WIDTH / 2, 57, 2.5, Color.WHITE, TextAlignment.CENTER);
        drawWork(g);
        if (job().isDone()) {
            int stars = job().stars();
            Hud.panel(g, 340, 100, 280, 50);
            PixelText.plain(g, (stars == 0 ? "0★" : "★".repeat(stars)) + (stars == 3 ? " PERFECT!" : " DONE!"),
                    WIDTH / 2, 118, 2.5, Color.web("#c8881a"));
        }
    }
}
