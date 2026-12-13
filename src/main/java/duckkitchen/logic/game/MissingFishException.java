package duckkitchen.logic.game;

/** Thrown when a recipe is cooked without the fish it needs. */
public class MissingFishException extends Exception {

    private static final long serialVersionUID = 1L;

    /** @param recipeName recipe that could not be cooked */
    public MissingFishException(String recipeName) {
        super("Not enough fish for " + recipeName);
    }
}
