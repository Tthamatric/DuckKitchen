package duckkitchen.ui.fish;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.Flatfish;
import duckkitchen.logic.creature.SeaCreature;
import duckkitchen.logic.fishing.Dive;
import duckkitchen.logic.fishing.Plant;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.game.StorageFullException;
import duckkitchen.logic.temperament.HookEffect;
import duckkitchen.logic.fishing.Chest;
import duckkitchen.logic.game.GameClock;
import duckkitchen.ui.art.ChestArt;
import duckkitchen.ui.art.Landmarks;
import duckkitchen.ui.art.MapArt;
import duckkitchen.ui.art.Rain;
import duckkitchen.ui.art.SeaLife;
import duckkitchen.ui.art.SeaScene;
import duckkitchen.ui.art.Sprites;
import duckkitchen.ui.art.TurtleSwim;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.menu.Place;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/**
 * Underwater: the hook sinks by itself, holding the left mouse button turns it toward the mouse,
 * and R pulls it back. The view scrolls down with the hook.
 */
public class FishingScreen extends BaseScreen {

    private final Dive dive;
    private boolean steering;
    private double mouseX = WIDTH / 2;
    private double mouseY = HEIGHT / 2;
    private int bagBefore;
    private boolean wasRetracting;
    /** Seconds since the dive began, which keeps the water moving. */
    private double time;
    private Chest.Prize found;
    private Chest.Tier foundTier = Chest.Tier.WOOD;
    private double foundX;
    private double foundY;
    private double foundAt;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     */
    public FishingScreen(Navigator navigator, GameState state) {
        super(navigator, state);
        this.dive = new Dive(state.getBag(), new Random(), state.getWeather().isRaining());
        dive.equip(state.getGear());
        this.bagBefore = state.getBag().size();
        Audio.play(Audio.Sfx.SPLASH);
        if (state.getWeather().isRaining()) {
            showMessage("Rain! Fish rise near the surface and swim faster");
        }
    }

    private double camera() {
        // A little extra view below the floor, so creatures on it are not hidden by the hint strip.
        return Math.clamp(dive.getHookY() - HEIGHT / 2, 0, Dive.DEPTH - HEIGHT + 60);
    }

    /** The water is wider than the window, so the view also follows the hook sideways. */
    private double cameraX() {
        return Math.clamp(dive.getHookX() - WIDTH / 2, 0, Dive.WIDTH - WIDTH);
    }

    @Override
    protected void update(double seconds) {
        time += seconds;
        try {
            dive.update(seconds, steering, mouseX + cameraX(), mouseY + camera());
        } catch (StorageFullException full) {
            showMessage("The bucket is full, press R to reel in");
            Audio.play(Audio.Sfx.ERROR);
        }
        notice(dive.takeEffect());
        if (state.getBag().size() > bagBefore) {
            state.getFishLog().record(state.getBag().getItems().get(state.getBag().size() - 1));
            Audio.play(Audio.Sfx.CATCH);
        }
        bagBefore = state.getBag().size();
        openChest();
        if (dive.isRetracting() && !wasRetracting) {
            Audio.play(Audio.Sfx.RETRACT);
        }
        wasRetracting = dive.isRetracting();
        if (dive.isFinished()) {
            navigator.showDock();
        }
    }

    private void openChest() {
        Chest chest = dive.getChest();
        if (chest != null) {
            foundX = chest.x();
            foundY = chest.y();
            foundTier = chest.tier();
        }
        Chest.Prize prize = dive.takePrize();
        if (prize == null) {
            return;
        }
        state.collect(prize);
        state.getFishLog().recordChest(foundTier);
        found = prize;
        foundAt = time;
        showMessage(prize.loot().getTitle() + "!  +$" + prize.money());
        Audio.play(Audio.Sfx.CATCH);
    }

    private void drawChest(GraphicsContext g) {
        g.setImageSmoothing(false);
        Chest chest = dive.getChest();
        if (chest != null) {
            double bob = Math.round(Math.sin(time * 2) * 3) * 2;
            Image image = ChestArt.closed(chest.tier());
            g.drawImage(image, chest.x() - image.getWidth(), chest.y() - image.getHeight() + bob,
                    image.getWidth() * 2, image.getHeight() * 2);
        }
        // What was inside floats up for a moment.
        if (found != null && time - foundAt < 2) {
            Image image = ChestArt.loot(found.loot());
            g.drawImage(image, foundX - image.getWidth() * 1.5, foundY - 60 - (time - foundAt) * 50,
                    image.getWidth() * 3, image.getHeight() * 3);
        }
        g.setImageSmoothing(true);
    }

    private void notice(HookEffect effect) {
        switch (effect) {
            case SHOVE -> hurt("Bump! Pushed back", Audio.Sfx.SHOVE);
            case DRAG -> hurt("Bite! The hook is dragged away", Audio.Sfx.BITE);
            case SHORTEN -> hurt("Bite! The cable is 20% shorter", Audio.Sfx.BITE);
            case SNAP -> hurt("Cable snapped! Fish caught this trip are lost", Audio.Sfx.SNAP);
            case INK -> hurt("Ink!", Audio.Sfx.INK);
            case NONE -> { }
        }
    }

    private void hurt(String message, Audio.Sfx sound) {
        showMessage(message);
        Audio.play(sound);
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.R || key == KeyCode.ESCAPE) {
            dive.retract();
        }
    }

    @Override
    public void mouseMoved(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    @Override
    public void mousePressed(double x, double y) {
        steering = true;
        mouseMoved(x, y);
    }

    @Override
    public void mouseDragged(double x, double y) {
        mouseMoved(x, y);
    }

    @Override
    public void mouseReleased(double x, double y) {
        steering = false;
    }

    @Override
    protected void draw(GraphicsContext g) {
        double camera = camera();
        Image sea = MapArt.world(Place.selected(), state.getClock().getPhase());
        g.setImageSmoothing(false);
        g.drawImage(sea, cameraX() / MapArt.CELL, camera / MapArt.CELL, WIDTH / MapArt.CELL,
                HEIGHT / MapArt.CELL, 0, 0, WIDTH, HEIGHT);
        g.setImageSmoothing(true);
        g.save();
        g.translate(-cameraX(), -camera);
        Rain.surface(g, Dive.WIDTH, state.getWeather().getIntensity());
        SeaLife.draw(g, Place.selected(), state.getClock().getPhase(), cameraX(), camera, time);
        if (Place.selected() == Place.CORAL_ISLAND) {
            TurtleSwim.reef(g, time, state.getClock().getPhase());
        }
        Landmarks.draw(g, Place.selected() == Place.GLOWING_DEEP, time, dive.getHookX(), dive.getHookY());
        SeaScene.bubbles(g, cameraX(), camera, time);
        if (state.getClock().getPhase() == GameClock.Phase.NIGHT) {
            // A small lamp on the hook, so the fish can still be seen at night.
            g.setFill(new RadialGradient(0, 0, dive.getHookX(), dive.getHookY(), 190, false,
                    CycleMethod.NO_CYCLE, new Stop(0, Color.web("#ffe8b0", 0.45)),
                    new Stop(1, Color.web("#ffe8b0", 0))));
            g.fillOval(dive.getHookX() - 190, dive.getHookY() - 190, 380, 380);
        }
        drawChest(g);
        drawLine(g);
        for (SeaCreature creature : dive.getCreatures()) {
            if (!creature.isHidden()) {
                drawCreature(g, creature);
            } else if (creature instanceof Flatfish) {
                // A resting flatfish is camouflaged, not gone.
                g.setGlobalAlpha(0.55);
                drawCreature(g, creature);
                g.setGlobalAlpha(1);
            }
        }
        // Plants go on top, so a creature that stays in one is half covered.
        drawPlants(g);
        for (double[] cloud : dive.getInkClouds()) {
            // Every cloud grows quickly, stays dark, then fades at the end.
            double age = cloud[2] / Dive.INK_SECONDS;
            SeaScene.ink(g, cloud[0], cloud[1], Dive.inkRadius(cloud[2]),
                    age < 0.75 ? 1 : (1 - age) / 0.25);
        }
        g.restore();

        Hud.bar(g, 12, 12, "Cable left", (int) (dive.getLineLeft() / 50), (int) (dive.getLineLength() / 50),
                Color.web("#d99b2b"));
        Hud.bar(g, 12, 40, "Fish in bucket", state.getBag().size(), state.getBag().getCapacity(),
                Color.web("#378add"));
        Hud.text(g, "Depth " + (int) (dive.getHookY() / 50) + " / " + (int) (Dive.DEPTH / 50) + " m",
                14, 86, 16, Color.WHITE, javafx.scene.text.TextAlignment.LEFT);
        Hud.status(g, state);
        if (dive.getFloorWarning() > 0) {
            g.setFill(Color.web("#e8554a", 0.35 + 0.5 * dive.getFloorWarning()));
            g.fillRect(0, HEIGHT - 8, WIDTH * dive.getFloorWarning(), 8);
            Hud.centered(g, "Hit the bottom! Lift the hook", WIDTH / 2, 70);
        } else if (dive.isRetracting()) {
            Hud.centered(g, "Reeling in...", WIDTH / 2, 70);
        }
        Hud.hint(g, "Hold left mouse = hook turns toward mouse (release = keep going straight)    R reel in");
    }

    private void drawPlants(GraphicsContext g) {
        for (Plant plant : Dive.PLANTS) {
            // A plant with something hiding in it shakes.
            boolean busy = dive.getCreatures().stream().anyMatch(creature -> creature.isHidden()
                    && Math.abs(creature.getX() - plant.x()) < 20
                    && Math.abs(creature.getY() - plant.y()) < 50);
            SeaScene.kelp(g, plant, busy, time);
        }
    }

    /** The hook blinks while it cannot hit anything. */
    private double blink() {
        return !dive.isGhost() || System.currentTimeMillis() / 90 % 2 == 0 ? 1 : 0.25;
    }

    private void drawLine(GraphicsContext g) {
        g.setGlobalAlpha(blink());
        g.setStroke(Color.web("#f4fdff", 0.85));
        g.setLineWidth(2.5);
        g.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        g.beginPath();
        g.moveTo(Dive.WIDTH / 2, 0);
        for (double[] point : dive.getTrail()) {
            g.lineTo(point[0], point[1]);
        }
        g.lineTo(dive.getHookX(), dive.getHookY());
        g.stroke();

        // The hook points where it travels; while pulling back it points up the path.
        double angle = dive.isRetracting() ? dive.getHeading() + Math.PI : dive.getHeading();
        g.save();
        g.translate(dive.getHookX(), dive.getHookY());
        g.rotate(Math.toDegrees(angle));
        SeaScene.hook(g);
        g.restore();
        g.setGlobalAlpha(1);
    }

    /** A star that winks beside a look which has never been caught. */
    private void sparkle(GraphicsContext g, double x, double y, double w, double h, int own) {
        double[][] places = {{-0.55, -0.5}, {0.52, 0.45}, {0.5, -0.5}, {-0.45, 0.5}};
        double turn = time * 1.1 + own * 0.37;
        double part = turn % 1;
        if (part > 0.65) {
            return;
        }
        double[] place = places[(int) (turn % places.length)];
        double arm = 3 + Math.round(Math.sin(part / 0.65 * Math.PI) * 2) * 3;
        double left = x + place[0] * w;
        double top = y + place[1] * h;
        g.setFill(Color.web("#c87810"));
        g.fillRect(left - 3, top - arm - 1, 6, arm * 2 + 2);
        g.fillRect(left - arm - 1, top - 3, arm * 2 + 2, 6);
        g.setFill(Color.web("#fff4a0"));
        g.fillRect(left - 2, top - arm, 4, arm * 2);
        g.fillRect(left - arm, top - 2, arm * 2, 4);
        g.setFill(Color.WHITE);
        g.fillRect(left - 2, top - 2, 4, 4);
    }

    private void drawCreature(GraphicsContext g, SeaCreature creature) {
        double w = creature.getRadius() * 2.8;
        // A flatfish lies flat.
        double h = w * (creature instanceof Flatfish ? 0.45 : 0.6);
        // Sprites face left, so a negative width mirrors the ones swimming right.
        double facing = creature.getDirection() > 0 ? -1 : 1;
        // Shellfish show that they cannot be hurt by shutting their lid, others by a ring.
        boolean shell = creature.getSpecies() == FishSpecies.OYSTER
                || creature.getSpecies() == FishSpecies.NAUTILUS
                || creature.getSpecies() == FishSpecies.SEA_URCHIN;
        // Each one beats its tail at its own moment, faster when it flees.
        int own = System.identityHashCode(creature) % 97;
        int frame = (int) (time * (creature.isSprinting() ? 20 : 9)) + own;
        Image image = shell && (creature.getSpecies() != FishSpecies.NAUTILUS || creature.isGuarded())
                ? Sprites.shell(creature.getSpecies(), creature.getSkin(), creature.isGuarded())
                : Sprites.swimming(creature.getSpecies(), creature.getSkin(), frame);
        double bob = shell ? 0 : Math.round(Math.sin(time * 2 + own) * 2);
        g.save();
        g.translate(creature.getX(), creature.getY() + bob);
        g.rotate(creature.getTilt());
        g.drawImage(image, -w / 2 * facing, -h / 2, w * facing, h);
        g.restore();
        if (creature.isAiming()) {
            // A red line shows where the creature is about to charge.
            g.setStroke(Color.web("#ff3b30", 0.85));
            g.setLineWidth(3);
            g.strokeLine(creature.getX(), creature.getY(), creature.getAimX(), creature.getAimY());
        }
        if (creature.isSprinting()) {
            // A trail of bubbles behind a fish that is running away.
            for (int i = 0; i < 4; i++) {
                double behind = w * 0.55 + (time * 90 + i * 23) % 80;
                SeaScene.bubble(g, creature.getX() - creature.getDirection() * behind,
                        creature.getY() + Math.sin(i * 2.4 + time * 9) * h * 0.3, 1 + i % 2);
            }
        }
        if (creature.isGuarded() && !shell) {
            // A ring shows that the creature cannot be hurt right now.
            g.setStroke(Color.web("#ffe08a"));
            g.setLineWidth(3);
            g.strokeOval(creature.getX() - creature.getRadius(), creature.getY() - creature.getRadius(),
                    creature.getRadius() * 2, creature.getRadius() * 2);
        }
        if (!creature.isHidden()
                && !state.getFishLog().hasSeen(creature.getSpecies(), creature.getSkin())) {
            sparkle(g, creature.getX(), creature.getY(), w, h, own);
        }
        if (creature.isAiming()) {
            Hud.text(g, "!", creature.getX() + 20, creature.getY() - h / 2 - 12, 26,
                    Color.web("#ff3b30"), javafx.scene.text.TextAlignment.CENTER);
        } else if (creature.isAlerted()) {
            Hud.text(g, "?", creature.getX(), creature.getY() - h / 2 - 14, 22,
                    Color.web("#ffd84a"), javafx.scene.text.TextAlignment.CENTER);
        } else if (creature.isZigzagging()) {
            Hud.text(g, "!", creature.getX(), creature.getY() - h / 2 - 14, 22,
                    Color.web("#ff5a4a"), javafx.scene.text.TextAlignment.CENTER);
        }
        if (creature.hurtsHook()) {
            // A red warning sign over every creature that can hurt the hook.
            g.drawImage(Sprites.warning(), creature.getX() - 10, creature.getY() - h / 2 - 26, 20, 20);
        }
        int max = creature.getSpecies().getCategory().getHealth();
        if (creature.getHealth() < max) {
            g.setFill(Hud.INK);
            g.fillRect(creature.getX() - 24, creature.getY() - h / 2 - 10, 48, 6);
            g.setFill(Color.web("#e8554a"));
            g.fillRect(creature.getX() - 23, creature.getY() - h / 2 - 9,
                    46.0 * creature.getHealth() / max, 4);
        }
    }
}
