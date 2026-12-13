package duckkitchen.logic.cooking;

/**
 * A finished plate waiting to be served.
 *
 * @param recipe what was cooked
 * @param perfect true if every fish and the cooking were without damage
 * @param value base price of this plate: the recipe's price scaled by how hard the fish were to catch
 * @param stars how well it was cooked, 0 to 3
 */
public record Dish(Recipe recipe, boolean perfect, int value, int stars) {

    /**
     * A plate whose cooking was not scored.
     *
     * @param recipe what was cooked
     * @param perfect true if every fish and the cooking were without damage
     * @param value price of this plate
     */
    public Dish(Recipe recipe, boolean perfect, int value) {
        this(recipe, perfect, value, 0);
    }

    /**
     * A plate worth the recipe's plain price.
     *
     * @param recipe what was cooked
     * @param perfect true if every fish and the cooking were without damage
     */
    public Dish(Recipe recipe, boolean perfect) {
        this(recipe, perfect, recipe.price());
    }
}
