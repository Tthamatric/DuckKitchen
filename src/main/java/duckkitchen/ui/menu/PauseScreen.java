package duckkitchen.ui.menu;

import duckkitchen.logic.game.GameState;
import duckkitchen.ui.art.CellGrid;
import duckkitchen.ui.art.PauseArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * The pause menu: a table of dishes over the frozen dock. The soup is RESUME, the tea SETTINGS and
 * the lunch box QUIT, which asks "QUIT THE GAME?" before it goes back to the title screen.
 */
public class PauseScreen extends BaseScreen {

    private static final Color CREAM = Color.web("#fff3dc");
    private static final Color INK = Color.web("#5c2410");
    private static final int CELL = 3;
    /** The table and the sign over it are drawn this much smaller than they are painted. */
    private static final double SMALL = 0.85;
    /** Where the shrunken table lands: it shrinks about a point under the middle of the screen. */
    private static final double TABLE_X = WIDTH / 2 * (1 - SMALL);
    private static final double TABLE_Y = 330 * (1 - SMALL);
    /** Row of the sign's upper edge, so how long its ropes are. */
    private static final int SIGN_TOP = 40;

    /** One thing the player can pick: its name, where the name is written and the area to click. */
    private record Sign(String label, double x, double top, double width,
            double fromY, double toY) {

        boolean contains(double px, double py) {
            return Math.abs(px - x) <= width / 2 && py >= fromY && py <= toY;
        }
    }

    private static final Sign[] MENU = {
        new Sign("RESUME", 210, 457, 240, 216, 498),
        new Sign("SETTINGS", 480, 457, 240, 216, 498),
        new Sign("QUIT", 756, 457, 240, 216, 498)
    };
    private static final Sign[] ASK = {
        new Sign("YES", 360, 322, 228, 303, 357),
        new Sign("NO", 600, 322, 228, 303, 357)
    };
    private static final int NO = 1;

    private static final Map<String, Image> PICTURES = new HashMap<>();

    private final BaseScreen background;
    private boolean asking;
    private int selected;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param background screen to draw, frozen, behind the signs
     */
    public PauseScreen(Navigator navigator, GameState state, BaseScreen background) {
        super(navigator, state);
        this.background = background;
    }

    @Override
    public boolean pausesGame() {
        return true;
    }

    @Override
    public void onShow() {
        asking = false;
        selected = 0;
    }

    @Override
    protected void update(double seconds) {
        // Nothing moves while the game is paused.
    }

    /** Draws the frozen game under a dark veil, for screens opened from the pause menu. */
    void drawBackdrop(GraphicsContext g) {
        background.render(g);
        g.setFill(Color.web("#06223e", 0.55));
        g.fillRect(0, 0, WIDTH, HEIGHT);
    }

    @Override
    protected void draw(GraphicsContext g) {
        drawBackdrop(g);
        if (asking) {
            drawAsk(g);
        } else {
            drawMenu(g);
        }
    }

    private void drawMenu(GraphicsContext g) {
        stamp(g, "lamps", PauseArt::lamps);
        g.save();
        g.translate(TABLE_X, TABLE_Y);
        g.scale(SMALL, SMALL);
        stamp(g, "menu" + selected, () -> PauseArt.table(selected));
        names(g, MENU);
        g.restore();
        // the sign shrinks about its top, so that its ropes still reach the edge of the screen
        g.save();
        g.translate(TABLE_X, 0);
        g.scale(SMALL, SMALL);
        stamp(g, "sign", () -> PauseArt.sign(SIGN_TOP));
        PixelText.shadowed(g, "PAUSED", WIDTH / 2, 64 + (SIGN_TOP - 12) * CELL, 4.5, CREAM,
                TextAlignment.CENTER);
        g.restore();
    }

    private void drawAsk(GraphicsContext g) {
        stamp(g, "ask" + selected, () -> PauseArt.ask(selected));
        PixelText.shadowed(g, "QUIT THE GAME?", WIDTH / 2, 215, 3.5, CREAM, TextAlignment.CENTER);
        names(g, ASK);
    }

    private static void stamp(GraphicsContext g, String key, Supplier<CellGrid> paint) {
        CellGrid.stamp(g, PICTURES.computeIfAbsent(key, k -> paint.get().image()), 0, 0, CELL);
    }

    private void names(GraphicsContext g, Sign[] signs) {
        for (int i = 0; i < signs.length; i++) {
            PixelText.plain(g, signs[i].label(), signs[i].x(), signs[i].top(), 2.6,
                    i == selected ? INK : CREAM);
        }
    }

    private Sign[] signs() {
        return asking ? ASK : MENU;
    }

    private int signAt(double x, double y) {
        Sign[] signs = signs();
        // the menu's signs are given where they were painted, before the table was shrunk
        double paintedX = asking ? x : (x - TABLE_X) / SMALL;
        double paintedY = asking ? y : (y - TABLE_Y) / SMALL;
        for (int i = 0; i < signs.length; i++) {
            if (signs[i].contains(paintedX, paintedY)) {
                return i;
            }
        }
        return -1;
    }

    /** Does what the picked sign says. */
    private void choose() {
        Audio.play(Audio.Sfx.CLICK);
        if (asking) {
            if (selected == NO) {
                asking = false;
                selected = 2;
            } else {
                navigator.showTitle();
            }
            return;
        }
        switch (selected) {
            case 0 -> navigator.showDock();
            case 1 -> navigator.show(new SettingsScreen(navigator, state, this));
            default -> {
                asking = true;
                selected = NO;
            }
        }
    }

    @Override
    public void mouseMoved(double x, double y) {
        int hit = signAt(x, y);
        if (hit >= 0) {
            selected = hit;
        }
    }

    @Override
    public void mousePressed(double x, double y) {
        int hit = signAt(x, y);
        if (hit >= 0) {
            selected = hit;
            choose();
        }
    }

    @Override
    public void keyPressed(KeyCode key) {
        int count = signs().length;
        switch (key) {
            case UP, LEFT, W, A -> selected = (selected + count - 1) % count;
            case DOWN, RIGHT, S, D -> selected = (selected + 1) % count;
            case ENTER, SPACE -> choose();
            case ESCAPE -> {
                if (asking) {
                    asking = false;
                    selected = 2;
                } else {
                    navigator.showDock();
                }
            }
            default -> { }
        }
    }
}
