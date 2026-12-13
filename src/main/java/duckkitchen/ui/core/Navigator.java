package duckkitchen.ui.core;

/** Lets a screen switch to another screen without knowing about the window. */
public interface Navigator {

    /** @param screen screen to show next */
    void show(BaseScreen screen);

    /** Shows the title screen, which doubles as the pause menu. */
    void showTitle();

    /**
     * Throws away the current game and starts a new one.
     *
     * @param shopName name the player chose for the shop
     */
    void startNewGame(String shopName);

    /** Goes back to the dock, which keeps the duck where it was. */
    void showDock();
}
