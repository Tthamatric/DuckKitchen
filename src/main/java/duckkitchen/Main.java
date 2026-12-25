package duckkitchen;

import duckkitchen.logic.game.GameSave;
import duckkitchen.logic.game.GameState;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Lang;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.dock.DockScreen;
import duckkitchen.ui.menu.Place;
import duckkitchen.ui.menu.TitleScreen;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** The window: runs the game loop and passes input to the screen that is showing. */
public class Main extends Application implements Navigator {

    /** The game is saved this often, in seconds, besides at every change of screen. */
    private static final double SAVE_EVERY = 5;
    private static final Path SAVE_FILE =
            Path.of(System.getProperty("user.home"), ".duckkitchen", "save.properties");

    private GameState state;
    private DockScreen dock;
    private TitleScreen title;
    private BaseScreen screen;

    /** Starts a fresh game, or the saved one when {@code save} is given. */
    private void begin(GameSave save) {
        state = new GameState(new Random());
        if (save != null) {
            save.applyTo(state);
        }
        dock = new DockScreen(this, state);
        title = new TitleScreen(this, state);
        screen = title;
    }

    private void saveGame() {
        if (state.getShopName().isEmpty()) {
            return;
        }
        try {
            GameSave.of(state, Audio.getMusicVolume(), Audio.getSfxVolume(), Place.selected().name(),
                    Lang.isThai() ? "th" : "en")
                    .write(SAVE_FILE);
        } catch (IOException e) {
            System.err.println("Could not save the game: " + e.getMessage());
        }
    }

    /** @return how many times the 960 x 540 picture fits inside a window of this size */
    static double fit(double width, double height) {
        return Math.min(width / BaseScreen.WIDTH, height / BaseScreen.HEIGHT);
    }

    private static double unscaled(Canvas canvas, double position) {
        return position * BaseScreen.WIDTH / canvas.getWidth();
    }

    @Override
    public void start(Stage stage) {
        GameSave save = GameSave.read(SAVE_FILE).orElse(null);
        if (save != null) {
            Audio.setMusicVolume(save.musicVolume());
            Audio.setSfxVolume(save.sfxVolume());
            Lang.setThai(save.language().equals("th"));
            try {
                Place.select(Place.valueOf(save.place()));
            } catch (IllegalArgumentException e) {
                // An unknown place keeps the default.
            }
        }
        begin(save);
        Canvas canvas = new Canvas(BaseScreen.WIDTH, BaseScreen.HEIGHT);
        StackPane root = new StackPane(canvas);
        root.setStyle("-fx-background-color: black;");
        root.setMinSize(0, 0); // or the window could grow but never shrink back
        Scene scene = new Scene(root, BaseScreen.WIDTH, BaseScreen.HEIGHT);
        // the picture grows with the window and keeps its shape; black fills the rest
        Runnable resize = () -> {
            double scale = fit(scene.getWidth(), scene.getHeight());
            canvas.setWidth(BaseScreen.WIDTH * scale);
            canvas.setHeight(BaseScreen.HEIGHT * scale);
        };
        scene.widthProperty().addListener(observed -> resize.run());
        scene.heightProperty().addListener(observed -> resize.run());
        scene.setOnKeyPressed(event -> screen.keyPressed(event.getCode()));
        scene.setOnKeyReleased(event -> screen.keyReleased(event.getCode()));
        canvas.setOnScroll(event -> screen.mouseScrolled(event.getDeltaY()));
        // screens work in 960 x 540, whatever size the window is
        canvas.setOnMouseMoved(event -> screen.mouseMoved(
                unscaled(canvas, event.getX()), unscaled(canvas, event.getY())));
        canvas.setOnMousePressed(event -> screen.mousePressed(
                unscaled(canvas, event.getX()), unscaled(canvas, event.getY())));
        canvas.setOnMouseDragged(event -> screen.mouseDragged(
                unscaled(canvas, event.getX()), unscaled(canvas, event.getY())));
        canvas.setOnMouseReleased(event -> screen.mouseReleased(
                unscaled(canvas, event.getX()), unscaled(canvas, event.getY())));

        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setImageSmoothing(false);
        new AnimationTimer() {
            private long last;
            private double unsaved;

            @Override
            public void handle(long now) {
                // Capped so a stalled window does not jump the game forward.
                double seconds = last == 0 ? 0 : Math.min((now - last) / 1e9, 0.05);
                last = now;
                if (!screen.pausesGame()) {
                    state.update(seconds);
                }
                screen.tick(seconds);
                // a game stopped from outside never gets to stop(), so it is saved as it goes
                unsaved += seconds;
                if (unsaved >= SAVE_EVERY) {
                    saveGame();
                    unsaved = 0;
                }
                double scale = canvas.getWidth() / BaseScreen.WIDTH;
                graphics.save();
                graphics.scale(scale, scale);
                screen.render(graphics);
                graphics.restore();
                scene.setCursor(screen.hidesCursor() ? Cursor.NONE : Cursor.DEFAULT);
            }
        }.start();

        Audio.play(Audio.Track.TOWN);
        stage.setTitle("DuckKitchen");
        stage.setScene(scene);
        stage.setMinWidth(BaseScreen.WIDTH / 2);
        stage.setMinHeight(BaseScreen.HEIGHT / 2);
        stage.show();
    }

    @Override
    public void stop() {
        saveGame();
    }

    @Override
    public void startNewGame(String shopName) {
        begin(null);
        state.setShopName(shopName);
        saveGame();
        showDock();
    }

    @Override
    public void show(BaseScreen next) {
        screen = next;
        Audio.stopLoops();
        Audio.play(next.pausesGame() ? Audio.Track.TOWN : Audio.Track.HAPPY);
        next.onShow();
        saveGame();
    }

    @Override
    public void showTitle() {
        title.rollSky();
        show(title);
    }

    @Override
    public void showDock() {
        show(dock);
    }
}
