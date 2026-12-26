package duckkitchen.ui.menu;

import duckkitchen.logic.game.GameState;
import duckkitchen.ui.art.Lightning;
import duckkitchen.ui.art.TitleArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import java.util.Locale;
import java.util.Random;
import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

/** The first screen, also reached with Esc from the dock: play, settings or quit. */
public class TitleScreen extends BaseScreen {

    /** Name of the game, drawn on this screen. */
    public static final String TITLE = "DuckKitchen";

    private static final String[] BUTTONS = {"PLAY", "NEW GAME", "SETTINGS", "QUIT"};
    private static final Color CREAM = Color.web("#fff3dc");
    private static final Color DARK = Color.web("#2a1a18");
    private static final double BUTTON_X = 390;
    private static final double BUTTON_W = 180;
    private static final double BUTTON_H = 51;
    private static final double FIRST_Y = 210 + TitleArt.DROP;
    private static final double GAP = 60;

    private final Random random = new Random();
    private final Lightning lightning = new Lightning(true);
    private TitleArt.Sky sky;
    private int hover = -1;
    private double time;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     */
    public TitleScreen(Navigator navigator, GameState state) {
        super(navigator, state);
        rollSky();
    }

    /** Picks new weather; start with {@code -Dtitle.sky=snow} (or rain, storm, clear) to hold one. */
    public void rollSky() {
        String held = System.getProperty("title.sky");
        sky = held == null ? TitleArt.Sky.roll(random)
                : TitleArt.Sky.valueOf(held.toUpperCase(Locale.ROOT));
    }

    @Override
    public boolean pausesGame() {
        return true;
    }

    @Override
    protected void update(double seconds) {
        time += seconds;
    }

    /** Moves the scene's animation on; the name screen draws this scene behind itself. */
    void advance(double seconds) {
        time += seconds;
    }

    /** Draws the chosen place with the duck fishing, without the signs and their words. */
    void drawScene(GraphicsContext g) {
        int map = Place.selected().map();
        TitleArt.scene(g, map, time, sky);
        if (sky == TitleArt.Sky.STORM) {
            lightning.draw(g, time, map);
        }
    }

    @Override
    protected void draw(GraphicsContext g) {
        drawScene(g);
        // with the mouse elsewhere, the button that Enter would press is lit
        TitleArt.signs(g, Math.max(0, hover), time);
        double nod = TitleArt.nod(time);
        PixelText.draw(g, TITLE.toUpperCase(Locale.ROOT), WIDTH / 2, 99 + TitleArt.DROP + nod, 5, time);
        for (int i = 0; i < BUTTONS.length; i++) {
            PixelText.label(g, BUTTONS[i], WIDTH / 2, FIRST_Y + i * GAP + 36 + nod, 3, CREAM, DARK);
        }
        TitleArt.overlay(g, time, sky);
    }

    private int buttonAt(double x, double y) {
        for (int i = 0; i < BUTTONS.length; i++) {
            double top = FIRST_Y + i * GAP;
            if (x >= BUTTON_X && x <= BUTTON_X + BUTTON_W && y >= top && y <= top + BUTTON_H) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void mouseMoved(double x, double y) {
        hover = buttonAt(x, y);
    }

    @Override
    public void mousePressed(double x, double y) {
        int pressed = buttonAt(x, y);
        if (pressed >= 0) {
            Audio.play(Audio.Sfx.CLICK);
        }
        switch (pressed) {
            case 0 -> play();
            case 1 -> navigator.show(new NameScreen(navigator, state, this));
            case 2 -> navigator.show(new SettingsScreen(navigator, state, this));
            case 3 -> Platform.exit();
            default -> { }
        }
    }

    /** Carries on with the saved game, or asks for the shop's name when there is none yet. */
    private void play() {
        if (state.getShopName().isEmpty()) {
            navigator.show(new NameScreen(navigator, state, this));
        } else {
            navigator.showDock();
        }
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ENTER || key == KeyCode.SPACE) {
            play();
        }
    }
}
