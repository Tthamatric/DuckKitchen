package duckkitchen.logic.customer;

import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.game.GameClock;

/** What one customer asked for, and how long they will wait. */
public class Order {

    /** Seconds after which an accepted order is abandoned. */
    public static final double PATIENCE_SECONDS = GameClock.DAY_SECONDS;

    private static final double NOT_ACCEPTED = -1;

    private final Recipe recipe;
    private double acceptedAt = NOT_ACCEPTED;

    /** @param recipe dish the customer wants */
    public Order(Recipe recipe) {
        this.recipe = recipe;
    }

    /** @param now current game time in seconds */
    public void accept(double now) {
        if (!isAccepted()) {
            acceptedAt = now;
        }
    }

    /** @return true once the player has taken the order */
    public boolean isAccepted() {
        return acceptedAt != NOT_ACCEPTED;
    }

    /** @return game time at which the order was taken; only meaningful once it is accepted */
    public double getAcceptedAt() {
        return acceptedAt;
    }

    /**
     * @param now current game time in seconds
     * @return true if the customer has waited too long
     */
    public boolean isExpired(double now) {
        return isAccepted() && now - acceptedAt > PATIENCE_SECONDS;
    }

    /** @return dish the customer wants */
    public Recipe getRecipe() {
        return recipe;
    }
}
