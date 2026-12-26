package duckkitchen.ui.menu;

import duckkitchen.logic.game.GameState;
import duckkitchen.ui.art.NameArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/** Where the player types the shop's name before a new game starts. */
public class NameScreen extends BaseScreen {

    /** Longest name that fits on the signs. */
    public static final int MAX_LENGTH = 12;

    private static final Color WHITE = Color.web("#fff3dc");
    private static final Color GOLD = Color.web("#ffd45a");

    private final BaseScreen previous;
    private final boolean erases;
    private final StringBuilder name = new StringBuilder();
    private int hover = -1;
    private double time;

    /**
     * @param navigator used to move to another screen
     * @param state the current game; if it already has a shop, the player is warned
     * @param previous screen to go back to
     */
    public NameScreen(Navigator navigator, GameState state, BaseScreen previous) {
        super(navigator, state);
        this.previous = previous;
        this.erases = !state.getShopName().isEmpty();
    }

    @Override
    public boolean pausesGame() {
        return true;
    }

    @Override
    protected void update(double seconds) {
        time += seconds;
        if (previous instanceof TitleScreen title) {
            title.advance(seconds);
        }
    }

    /**
     * Turns a key into the letter it types, if the shop's name can hold it.
     *
     * @param key the key that was pressed
     * @return the letter, or 0 if the key does not type anything
     */
    static char letterFor(KeyCode key) {
        if (key.isLetterKey() || key.isDigitKey()) {
            return key.getName().charAt(0);
        }
        return switch (key) {
            case SPACE -> ' ';
            case MINUS -> '-';
            case PERIOD -> '.';
            default -> 0;
        };
    }

    private int buttonAt(double x, double y) {
        for (int i = 0; i < NameArt.BUTTON_X.length; i++) {
            if (x >= NameArt.BUTTON_X[i] && x <= NameArt.BUTTON_X[i] + NameArt.BUTTON_W
                    && y >= NameArt.BUTTON_Y && y <= NameArt.BUTTON_Y + NameArt.BUTTON_H) {
                return i;
            }
        }
        return -1;
    }

    private void confirm() {
        String chosen = name.toString().strip();
        if (!chosen.isEmpty()) {
            Audio.play(Audio.Sfx.BELL);
            navigator.startNewGame(chosen);
        } else {
            Audio.play(Audio.Sfx.ERROR);
        }
    }

    @Override
    protected void draw(GraphicsContext g) {
        if (previous instanceof TitleScreen title) {
            title.drawScene(g);
        } else {
            g.setFill(Color.web("#2c7cb0"));
            g.fillRect(0, 0, WIDTH, HEIGHT);
        }
        NameArt.sign(g, time);
        String text = name.toString();
        // a long name is written smaller so that it stays between the duck's hands
        double cell = text.isEmpty() ? 5 : Math.min(5, 5 * 310 / PixelText.width(text, 5));
        double width = text.isEmpty() ? 0 : PixelText.width(text, cell);
        double left = WIDTH / 2 - (width + 12) / 2;
        if (!text.isEmpty()) {
            PixelText.shadowed(g, text, left + width / 2, 296, cell, WHITE, TextAlignment.CENTER);
        }
        if ((int) (time * 2) % 2 == 0) {
            g.setFill(GOLD);
            g.fillRect(left + width + 4, 294, 8, 34);
        }
        PixelText.plain(g, "NAME YOUR SHOP", WIDTH / 2, 348, 2.5, Hud.INK);
        String[] labels = {"START", "BACK"};
        for (int i = 0; i < labels.length; i++) {
            NameArt.button(g, i, i == hover);
            PixelText.plain(g, labels[i], NameArt.BUTTON_X[i] + NameArt.BUTTON_W / 2,
                    NameArt.BUTTON_Y + 10, 3, Hud.INK);
        }
        if (erases) {
            String warning = "THIS WILL RESET YOUR SAVED GAME";
            double wide = PixelText.width(warning, 2) + 24;
            g.setFill(Color.web("#0a2438", 0.85));
            g.fillRect(WIDTH / 2 - wide / 2, 462, wide, 30);
            PixelText.plain(g, warning, WIDTH / 2, 470, 2, WHITE);
        }
    }

    @Override
    public void mouseMoved(double x, double y) {
        hover = buttonAt(x, y);
    }

    @Override
    public void mousePressed(double x, double y) {
        int pressed = buttonAt(x, y);
        if (pressed == 0) {
            confirm();
        } else if (pressed == 1) {
            Audio.play(Audio.Sfx.CLICK);
            navigator.show(previous);
        }
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ENTER) {
            confirm();
        } else if (key == KeyCode.ESCAPE) {
            navigator.show(previous);
        } else if (key == KeyCode.BACK_SPACE) {
            if (!name.isEmpty()) {
                name.deleteCharAt(name.length() - 1);
            }
        } else {
            char letter = letterFor(key);
            boolean doubleSpace = letter == ' ' && (name.isEmpty() || name.charAt(name.length() - 1) == ' ');
            if (letter != 0 && !doubleSpace && name.length() < MAX_LENGTH) {
                name.append(letter);
            }
        }
    }
}
