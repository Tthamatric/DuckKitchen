package duckkitchen.ui.kitchen;

import duckkitchen.logic.cooking.CookingJob;
import duckkitchen.logic.cooking.GrillJob;
import duckkitchen.logic.cooking.GrillPlan;
import duckkitchen.logic.cooking.Ingredient;
import duckkitchen.logic.game.GameState;
import duckkitchen.ui.art.BoilArt;
import duckkitchen.ui.art.GrillArt;
import duckkitchen.ui.art.IngredientArt;
import duckkitchen.ui.art.SashimiArt;
import duckkitchen.ui.art.ServedArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * Grilling: cut the fish and chop what goes with it, then turn each piece over the coals by
 * stopping a marker in the green, then put the plate together and pour the sauce.
 */
public class GrillScreen extends CookingScreen {

    private static final double FINISH_SECONDS = 3.2;
    /** How long the result of a stop stays up while the piece turns over. */
    private static final double TURN_SECONDS = 0.75;
    private static final double BAR_X = 300;
    private static final double BAR_Y = 150;
    private static final double BAR_W = 360;
    private static final double PIECE_Y = 292;
    private static final double TRAY_Y = 430;
    private static final double PLATE_X = 454;
    private static final double PLATE_Y = 268;
    /** Where the stream lands: on the food, as the fryer's sauce does, so the bottle stays below the gauge. */
    private static final double POUR_Y = 298;
    private static final double POUR_SECONDS = 2.2;
    private static final double ENOUGH = 0.7;

    private final GrillJob job;
    private final Random random = new Random();
    /** The plate's layers in the order their buttons stand. */
    private final List<Integer> tray = new ArrayList<>();
    private final int[] tone;
    private double time;
    private double marker;
    private double direction = 1;
    private double target = 0.5;
    /** Seconds left of the pause after a stop, and what it was. */
    private double turning;
    private GrillJob.Verdict last;
    private int pouring = -1;
    private boolean pressing;
    private double level;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param seat seat whose order is cooked
     */
    public GrillScreen(Navigator navigator, GameState state, int seat) {
        super(navigator, state, seat);
        job = new GrillJob(recipe.species());
        tone = new int[Math.max(1, job.getPlan().pieces())];
        for (int i = 0; i < job.getPlan().layers().size(); i++) {
            tray.add(i);
        }
        Collections.shuffle(tray, random);
        startStep();
    }

    private void startStep() {
        switch (job.getPhase()) {
            case CUT -> {
                layLines(SashimiArt.block(recipe.species()), job.getPlan().pieces());
                showMessage("Cut it into " + job.getPlan().pieces() + " pieces");
            }
            case CHOP -> layIngredient(chopping());
            case GRILL -> {
                newTarget();
                showMessage("Click or press SPACE to stop the marker in the green");
            }
            default -> showMessage("Put the plate together, bottom first");
        }
    }

    private Ingredient chopping() {
        return job.getChops().get(job.getChopped());
    }

    private boolean onBoard() {
        return job.getPhase() == GrillJob.Phase.CUT || job.getPhase() == GrillJob.Phase.CHOP;
    }

    @Override
    protected CookingJob job() {
        return job;
    }

    private void newTarget() {
        target = 0.3 + 0.4 * random.nextDouble();
        marker = random.nextBoolean() ? 0 : 1;
        direction = marker == 0 ? 1 : -1;
    }

    // ----- play ------------------------------------------------------------------

    private void stopMarker() {
        if (job.getPhase() != GrillJob.Phase.GRILL || turning > 0) {
            return;
        }
        int stop = job.getStopped();
        last = job.stop(marker, target);
        turning = TURN_SECONDS;
        int piece = job.pieceOf(stop);
        tone[piece] = last == GrillJob.Verdict.RAW ? 0 : last == GrillJob.Verdict.BURNT ? 2 : 1;
        Audio.play(switch (last) {
            case PERFECT -> Audio.Sfx.BELL;
            case GOOD -> Audio.Sfx.HISS;
            default -> Audio.Sfx.ERROR;
        });
    }

    @Override
    protected void press(double x, double y) {
        pressing = true;
        switch (job.getPhase()) {
            case CUT, CHOP -> knife.press(x, y);
            case GRILL -> stopMarker();
            case ASSEMBLE -> {
                if (turning > 0) {
                    return;
                }
                if (pouring >= 0) {
                    if (!linesUp(PLATE_X, POUR_Y)) {
                        showMessage("Bring the bottle over the plate, then hold");
                    }
                } else {
                    pick(x, y);
                }
            }
            default -> {
            }
        }
    }

    private double trayGap() {
        return Math.min(112, 640.0 / tray.size());
    }

    private double trayX(int button) {
        return 480 + (button - (tray.size() - 1) / 2.0) * trayGap();
    }

    private void pick(double x, double y) {
        for (int i = 0; i < tray.size(); i++) {
            int layer = tray.get(i);
            if (layer < job.getPlaced() || Math.abs(x - trayX(i)) > trayGap() / 2 - 4
                    || Math.abs(y - TRAY_Y) > 44) {
                continue;
            }
            if (layer != job.getPlaced()) {
                job.place(layer);
                Audio.play(Audio.Sfx.ERROR);
                warn("Not that one yet");
            } else if (job.getPlan().layers().get(layer).kind() == GrillPlan.Kind.POUR) {
                pouring = layer;
                level = 0;
                Audio.play(Audio.Sfx.PICK);
                showMessage("Hold the mouse over the plate to pour, let go in the green");
            } else {
                job.place(layer);
                Audio.play(Audio.Sfx.PLOP);
            }
            return;
        }
    }

    @Override
    public void mouseDragged(double x, double y) {
        mouseMoved(x, y);
        if (onBoard()) {
            dragKnife(x, y);
        }
    }

    @Override
    public void mouseReleased(double x, double y) {
        mouseMoved(x, y);
        if (onBoard()) {
            knife.release();
        } else if (pouring >= 0 && pressing) {
            if (level >= ENOUGH) {
                job.place(pouring);
                pouring = -1;
                Audio.play(Audio.Sfx.PLOP);
            } else if (level > 0) {
                showMessage("A bit more");
            }
            level = Math.max(0, pouring >= 0 ? 0 : level);
        }
        pressing = false;
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.SPACE) {
            stopMarker();
        } else {
            super.keyPressed(key);
        }
    }

    @Override
    protected void update(double seconds) {
        time += seconds;
        Audio.hold(Audio.Sfx.SIZZLE, job.getPhase() == GrillJob.Phase.GRILL);
        if (job.getPhase() == GrillJob.Phase.CHOP) {
            trimFalls(seconds);
        }
        if (onBoard() && cutDone(seconds, 0.8)) {
            job.finishCut();
            wait = 0;
            startStep();
        } else if (job.getPhase() == GrillJob.Phase.GRILL) {
            if (turning > 0) {
                turning -= seconds;
                if (turning <= 0 && job.getPhase() == GrillJob.Phase.GRILL) {
                    newTarget();
                } else if (turning <= 0) {
                    startStep();
                }
            } else {
                marker += direction * job.speed() * seconds;
                if (marker >= 1 || marker <= 0) {
                    marker = Math.clamp(marker, 0, 1);
                    direction = -direction;
                }
            }
        } else if (job.getPhase() == GrillJob.Phase.ASSEMBLE) {
            if (turning > 0) {
                turning -= seconds;
            }
            if (pouring >= 0 && pressing && linesUp(PLATE_X, POUR_Y)) {
                level += seconds / POUR_SECONDS;
                if (level > 1) {
                    job.addMistakes(1);
                    level = 0;
                    pressing = false;
                    warn("Too much! Pour again");
                }
            }
        } else if (job.isDone()) {
            if (wait == 0) {
                cheer();
            }
            wait += seconds;
            if (wait >= FINISH_SECONDS) {
                wait = 0;
                finish();
            }
        }
        if (turning <= 0 && job.getPhase() == GrillJob.Phase.ASSEMBLE && last != null) {
            last = null;
            startStep();
        }
        Audio.hold(Audio.Sfx.TRICKLE, pouring >= 0 && pressing && linesUp(PLATE_X, POUR_Y));
    }

    @Override
    public boolean hidesCursor() {
        return overBoard() && !job.isDone() && job.getPhase() != GrillJob.Phase.GRILL
                && job.getPhase() != GrillJob.Phase.ASSEMBLE || pouring >= 0;
    }

    @Override
    protected double messageY() {
        if (job.getPhase() == GrillJob.Phase.ASSEMBLE && pouring >= 0) {
            return 466; // below the plate, so the gauge above stays in view
        }
        return job.getPhase() == GrillJob.Phase.ASSEMBLE ? 112 : onBoard() ? 120 : 112;
    }

    @Override
    protected String title() {
        return switch (job.getPhase()) {
            case CUT -> "Cut the " + recipe.species().getDisplayName().toLowerCase(Locale.ROOT);
            case CHOP -> "Chop the " + chopping().getDisplayName().toLowerCase(Locale.ROOT);
            case GRILL -> "Grill";
            case ASSEMBLE -> "Put it together";
            case DONE -> recipe.name();
        };
    }

    // ----- drawing ------------------------------------------------------------------

    @Override
    protected void drawWork(GraphicsContext g) {
        if (onBoard()) {
            if (job.getPhase() == GrillJob.Phase.CUT) {
                drawSliced(g, SashimiArt.block(recipe.species()));
            } else {
                drawIngredient(g, job.getChops(), job.getChopped());
            }
            if (overBoard()) {
                SashimiArt.knife(g, mouseX, mouseY);
            }
            return;
        }
        BoilArt.table(g);
        switch (job.getPhase()) {
            case GRILL -> drawGrill(g);
            case ASSEMBLE -> {
                if (turning > 0 && last != null) {
                    drawGrill(g);
                } else {
                    drawAssemble(g);
                }
            }
            default -> ServedArt.draw(g, recipe, 450, 336, 2, false);
        }
    }

    private double pieceX(int i) {
        int n = job.getPlan().big() ? 1 : job.getPlan().pieces();
        return 480 + (i - (n - 1) / 2.0) * (n >= 3 ? 170 : 200);
    }

    private void drawPiece(GraphicsContext g, int i, double x, double y, double turn) {
        boolean big = job.getPlan().big();
        double w = big ? 250 : 150;
        double h = w * 34 / 56;
        Image image = GrillArt.piece(recipe.species(), tone[i]);
        g.drawImage(image, x - w * turn / 2, y - h / 2, w * turn, h);
    }

    private void drawGrill(GraphicsContext g) {
        GrillArt.stove(g, time, 1);
        int count = job.getPlan().big() ? 1 : job.getPlan().pieces();
        int stop = Math.min(job.getStopped(), job.getStopCount() - 1);
        int now = job.pieceOf(turning > 0 ? Math.max(0, job.getStopped() - 1) : stop);
        for (int i = 0; i < count; i++) {
            double turn = 1;
            if (i == now && turning > 0) {
                turn = Math.max(0.08, Math.abs(Math.cos(turning / TURN_SECONDS * Math.PI)));
            }
            drawPiece(g, i, pieceX(i), PIECE_Y, turn);
            if (tone[i] == 2 && job.getStopped() > 0) {
                GrillArt.flare(g, pieceX(i), PIECE_Y - 26, time);
            }
        }
        // Smoke over the piece being grilled.
        g.setFill(Color.web("#ffffff", 0.4));
        for (int k = 0; k < 4; k++) {
            double r = 7 + k * 3 + Math.sin(time * 3 + k) * 2;
            g.fillOval(pieceX(now) + (k % 2) * 14 - r, PIECE_Y - 56 - k * 18 - r, r * 2, r * 1.5);
        }
        drawArrow(g, pieceX(now), PIECE_Y - 56, time);
        drawMeter(g);
        String step = job.getPlan().big() ? "TURN " + (Math.min(job.getStopped() + 1, job.getStopCount())) + "/"
                + job.getStopCount() : "PIECE " + (now + 1) + "/" + count + "  SIDE "
                + (job.getStopped() % GrillPlan.SIDES + 1);
        PixelText.shadowed(g, step, BAR_X, 178, 2, Color.WHITE, TextAlignment.LEFT);
        if (turning > 0 && last != null) {
            String word = switch (last) {
                case PERFECT -> "PERFECT!";
                case GOOD -> "GOOD";
                case RAW -> "TOO RAW";
                case BURNT -> "BURNT!";
            };
            Color colour = switch (last) {
                case PERFECT -> Color.web("#8fe06a");
                case GOOD -> Color.web("#ffd45a");
                default -> Color.web("#ff6a5a");
            };
            PixelText.shadowed(g, word, BAR_X + BAR_W, 176, 3, colour, TextAlignment.RIGHT);
        }
    }

    private void drawMeter(GraphicsContext g) {
        g.setFill(Hud.INK);
        g.fillRect(BAR_X - 6, BAR_Y - 6, BAR_W + 12, 36);
        double raw = target - GrillJob.YELLOW;
        double done = target + GrillJob.YELLOW;
        g.setFill(Color.web("#f0b0a8"));
        g.fillRect(BAR_X, BAR_Y, BAR_W * Math.max(0, raw), 24);
        g.setFill(Color.web("#7c3c14"));
        g.fillRect(BAR_X + BAR_W * Math.min(1, done), BAR_Y, BAR_W * (1 - Math.min(1, done)), 24);
        g.setFill(Color.web("#f4c454"));
        g.fillRect(BAR_X + BAR_W * Math.max(0, raw), BAR_Y, BAR_W * (Math.min(1, done) - Math.max(0, raw)), 24);
        g.setFill(Color.web("#58c048"));
        g.fillRect(BAR_X + BAR_W * (target - GrillJob.GREEN), BAR_Y, BAR_W * 2 * GrillJob.GREEN, 24);
        g.setFill(Color.WHITE);
        g.fillRect(BAR_X + BAR_W * marker - 4, BAR_Y - 12, 8, 48);
        g.setFill(Hud.INK);
        g.fillRect(BAR_X + BAR_W * marker - 1, BAR_Y - 12, 2, 48);
    }

    private void drawAssemble(GraphicsContext g) {
        Image stage = GrillArt.stage(recipe.species(), job.getPlaced());
        double w = stage.getWidth() * 0.9;
        double h = stage.getHeight() * 0.9;
        g.drawImage(stage, PLATE_X - w / 2, PLATE_Y - h / 2, w, h);
        drawPlan(g);
        if (pouring < 0) {
            drawTray(g);
        } else {
            GrillPlan.Layer layer = job.getPlan().layers().get(pouring);
            drawBottleAim(g, SashimiArt.SOY_BOTTLE, Color.web(layer.colour()), PLATE_X, POUR_Y,
                    pressing && linesUp(PLATE_X, POUR_Y), time);
            drawGauge(g, level, ENOUGH); // last, so the bottle never covers it
        }
    }

    private void drawTray(GraphicsContext g) {
        for (int i = 0; i < tray.size(); i++) {
            int layer = tray.get(i);
            GrillPlan.Layer each = job.getPlan().layers().get(layer);
            double x = trayX(i);
            double gap = trayGap();
            Hud.panel(g, x - gap / 2 + 4, TRAY_Y - 40, gap - 8, 80);
            g.setGlobalAlpha(layer < job.getPlaced() ? 0.3 : 1);
            drawIcon(g, layer, x, TRAY_Y - 12, 84, 56);
            String name = each.name().toUpperCase(Locale.ROOT);
            PixelText.plain(g, name, x, TRAY_Y + 22, name.length() > 12 ? 0.95 : name.length() > 9 ? 1.1 : 1.4, Hud.INK);
            g.setGlobalAlpha(1);
        }
    }

    /** What is being made, top left, and what lies on what, level with the middle of the plate. */
    private void drawPlan(GraphicsContext g) {
        Hud.panel(g, 138, 134, 160, 128);
        PixelText.plain(g, "FINISHED DISH", 218, 141, 1.25, Hud.INK);
        ServedArt.draw(g, recipe, 214, 216, 0.75, false);
        List<GrillPlan.Layer> layers = job.getPlan().layers();
        double high = Math.min(40, 231.0 / layers.size());
        for (int i = 0; i < layers.size(); i++) {
            double top = PLATE_Y + layers.size() * high / 2 - (i + 1) * high;
            Hud.panel(g, 622, top, 208, high - 3);
            g.setGlobalAlpha(i < job.getPlaced() ? 0.35 : 1);
            String place = i == 0 ? "BOTTOM" : i == layers.size() - 1 ? "TOP" : String.valueOf(i);
            PixelText.plain(g, place, 650, top + high / 2 - 7, place.length() > 2 ? 1.25 : 1.5, Hud.INK);
            drawIcon(g, i, 706, top + high / 2 - 1.5, 52, high - 6);
            String name = layers.get(i).name().toUpperCase(Locale.ROOT);
            PixelText.plain(g, name, 778, top + high / 2 - 7, name.length() > 11 ? 0.95 : name.length() > 8 ? 1.1 : 1.25, Hud.INK);
            g.setGlobalAlpha(1);
        }
    }

    /** One layer as it looks on the finished plate, fitted into a box centred here. */
    private void drawIcon(GraphicsContext g, int index, double x, double y, double w, double h) {
        GrillPlan.Layer layer = job.getPlan().layers().get(index);
        switch (layer.kind()) {
            case POUR -> {
                g.drawImage(SashimiArt.SOY_BOTTLE, x - h / 2, y - h / 2, h, h);
                g.setFill(Color.web(layer.colour()));
                g.fillOval(x + h * 0.15, y + h * 0.2, h * 0.34, h * 0.22);
            }
            case SPRINKLE -> {
                for (int k = 0; k < 14; k++) { // each speck outlined, so white salt shows on the card
                    double sx = x - w * 0.3 + k * 37 % (w * 0.6);
                    double sy = y - h * 0.25 + k * 19 % (h * 0.5);
                    g.setFill(Color.web("#8a7048"));
                    g.fillRect(sx - 1, sy - 1, 6, 6);
                    g.setFill(Color.web(layer.colour()));
                    g.fillRect(sx, sy, 4, 4);
                }
            }
            default -> {
                if (layer.item() != null) {
                    g.drawImage(IngredientArt.bit(layer.item()), x - h * 0.8, y - h / 2, h * 1.6, h);
                } else {
                    g.drawImage(GrillArt.only(recipe.species(), index), x - w / 2, y - w * 2 / 3 / 2, w, w * 2 / 3);
                }
            }
        }
    }
}
