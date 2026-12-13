package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Ingredient;
import java.util.EnumMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/** Every ingredient whole on the board, and one chopped bit of it. */
public final class IngredientArt {

    private static final Map<Ingredient, Image> WHOLE = new EnumMap<>(Ingredient.class);
    private static final Map<Ingredient, Image> BIT = new EnumMap<>(Ingredient.class);

    private static Image berry;

    private IngredientArt() {
    }

    /** @return the whole thing, as it lies on the board */
    public static Image whole(Ingredient ingredient) {
        return WHOLE.computeIfAbsent(ingredient, key -> VegetableArt.whole(key).sprite(56, 34, 0));
    }

    /** @return one goji berry, drawn as big as the whole twig so it lines up with it */
    public static Image berry() {
        if (berry == null) {
            berry = VegetableArt.berry().sprite(56, 34, 0);
        }
        return berry;
    }

    /** @return one chopped bit */
    public static Image bit(Ingredient ingredient) {
        return BIT.computeIfAbsent(ingredient, key -> VegetableArt.bit(key).sprite(56, 34, 0));
    }

    /**
     * @return true if one end is root, stalk or peel that goes in the bin; the rest are used
     *         from end to end
     */
    public static boolean trims(Ingredient ingredient) {
        return switch (ingredient) {
            case TOFU, WAKAME, LIME_LEAF, MUSHROOM, SHIITAKE, NAPA, CABBAGE, LETTUCE, GINGER,
                    GINSENG, POTATO, JUJUBE, GOJI -> false;
            default -> true;
        };
    }

    /** @return where the knife goes, in grid squares: three cuts, the first off the end */
    public static double[] cuts(Ingredient ingredient) {
        return switch (ingredient) {
            case CHILI, TOMATO -> new double[] {19, 30, 40};
            case ONION -> new double[] {17, 27, 37};
            case POTATO, SHALLOT, TOFU, LIME_LEAF, JUJUBE -> new double[] {18, 28, 38};
            case MUSHROOM, SHIITAKE, CAULIFLOWER -> new double[] {19, 29, 39};
            case NAPA, CABBAGE, LETTUCE -> new double[] {21, 30, 39};
            default -> new double[] {16, 28, 40};
        };
    }

    /** @return what to tell the player when it lands on the board */
    public static String message(Ingredient ingredient) {
        if (ingredient == Ingredient.GOJI) {
            return "Click each berry to pick it off";
        }
        if (ingredient == Ingredient.TOFU) {
            return "Cut it into cubes";
        }
        if (!trims(ingredient)) {
            return "Slice it, all of it is used";
        }
        return switch (ingredient) {
            case CAULIFLOWER, CROWN_DAISY, CELERY, PARSLEY, MORNING_GLORY, SCALLION, LEEK ->
                    "Cut off the root, then chop";
            case CHILI, TOMATO -> "Cut off the stem, then slice";
            default -> "Trim the end, then slice";
        };
    }

    /** A small heap of one chopped ingredient. */
    public static void heap(GraphicsContext g, Ingredient ingredient, double x, double y) {
        BoilArt.at(g, bit(ingredient), x - 14, y + 4, 130, -20);
        BoilArt.at(g, bit(ingredient), x + 15, y + 6, 130, 30);
        BoilArt.at(g, bit(ingredient), x, y - 12, 130, 5);
    }
}
