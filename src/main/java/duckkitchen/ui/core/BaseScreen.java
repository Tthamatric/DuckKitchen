package duckkitchen.ui.core;

import duckkitchen.logic.game.GameState;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

/**
 * Common parts of every screen: the shared state, short messages and empty input handlers that
 * subclasses override when they need them.
 */
public abstract class BaseScreen {

    /** Width of the window in pixels. */
    public static final double WIDTH = 960;
    /** Height of the window in pixels. */
    public static final double HEIGHT = 540;

    private static final double MESSAGE_SECONDS = 2.2;

    /** Used to move to another screen. */
    protected final Navigator navigator;
    /** The player's game. */
    protected final GameState state;

    private String message = "";
    private double messageLeft;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     */
    protected BaseScreen(Navigator navigator, GameState state) {
        this.navigator = navigator;
        this.state = state;
    }

    /**
     * Called once per frame by the window.
     *
     * @param seconds time since the last frame
     */
    public final void tick(double seconds) {
        messageLeft -= seconds;
        update(seconds);
    }

    /**
     * Draws the screen and then any message on top of it.
     *
     * @param g where to draw
     */
    public final void render(GraphicsContext g) {
        draw(g);
        if (messageLeft > 0) {
            drawMessage(g, message);
        }
    }

    /**
     * Draws the message at the top of the screen. A screen can override this for its own style.
     *
     * @param g where to draw
     * @param text the message
     */
    protected void drawMessage(GraphicsContext g, String text) {
        Hud.centered(g, text, WIDTH / 2, 110);
    }

    /** @param text message to show for a moment */
    protected void showMessage(String text) {
        message = text;
        messageLeft = MESSAGE_SECONDS;
    }

    /**
     * Advances the screen.
     *
     * @param seconds time since the last frame
     */
    protected abstract void update(double seconds);

    /**
     * Draws the screen.
     *
     * @param g where to draw
     */
    protected abstract void draw(GraphicsContext g);

    /** @return true for menus, where the game clock stands still */
    public boolean pausesGame() {
        return false;
    }

    /** @return true while the screen draws its own pointer */
    public boolean hidesCursor() {
        return false;
    }

    /** Called when the screen becomes visible. */
    public void onShow() {
    }

    /** @param amount how far the wheel turned, positive away from the player */
    public void mouseScrolled(double amount) {
    }

    /** @param key key that went down */
    public void keyPressed(KeyCode key) {
    }

    /** @param key key that went up */
    public void keyReleased(KeyCode key) {
    }

    /**
     * @param x mouse position
     * @param y mouse position
     */
    public void mouseMoved(double x, double y) {
    }

    /**
     * @param x mouse position
     * @param y mouse position
     */
    public void mousePressed(double x, double y) {
    }

    /**
     * @param x mouse position
     * @param y mouse position
     */
    public void mouseDragged(double x, double y) {
    }

    /**
     * @param x mouse position
     * @param y mouse position
     */
    public void mouseReleased(double x, double y) {
    }
}
