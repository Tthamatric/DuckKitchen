package duckkitchen.logic.cooking;

import static duckkitchen.logic.cooking.Ingredient.*;

import duckkitchen.logic.creature.FishSpecies;
import java.util.List;

/**
 * How one kind of grilled dish is made: how the knife treats the creature, what else is chopped,
 * and what goes on the plate, in order.
 *
 * @param cut how the knife treats the creature
 * @param pieces how many things lie on the grate
 * @param big true for one large piece, which is turned twice as often
 * @param sides what else has to be chopped first
 * @param layers what goes on the plate, bottom first
 */
public record GrillPlan(FryPlan.Cut cut, int pieces, boolean big, List<Ingredient> sides, List<Layer> layers) {

    /** What kind of step a layer of the plate is. */
    public enum Kind {
        /** The dish the food is served on. */
        VESSEL,
        /** The grilled food itself. */
        FISH,
        /** A sauce poured from the bottle. */
        POUR,
        /** Something sprinkled on top. */
        SPRINKLE,
        /** A chopped side, or foil, set down beside the food. */
        SIDE
    }

    /**
     * One thing put on the plate.
     *
     * @param name what the button says
     * @param kind how it goes on
     * @param item the chopped side it is made of, or null
     * @param colour the colour of a sauce or sprinkle
     */
    public record Layer(String name, Kind kind, Ingredient item, String colour) {
    }

    /** Presses of the stop button for a piece: one for each side. */
    public static final int SIDES = 2;

    private static Layer vessel(String name) {
        return new Layer(name, Kind.VESSEL, null, null);
    }

    private static Layer fish() {
        return new Layer("Grilled fish", Kind.FISH, null, null);
    }

    private static Layer pour(String name, String colour) {
        return new Layer(name, Kind.POUR, null, colour);
    }

    private static Layer sprinkle(String name, String colour) {
        return new Layer(name, Kind.SPRINKLE, null, colour);
    }

    private static Layer side(Ingredient item) {
        return new Layer(item.getDisplayName(), Kind.SIDE, item, null);
    }

    private static Layer foil() {
        return new Layer("Foil", Kind.SIDE, null, "#c4cad4");
    }

    private static GrillPlan of(FryPlan.Cut cut, int pieces, boolean big, List<Ingredient> sides, Layer... layers) {
        return new GrillPlan(cut, pieces, big, sides, List.of(layers));
    }

    /**
     * @param species a creature that can be grilled
     * @return the steps of its dish
     */
    public static GrillPlan of(FishSpecies species) {
        FryPlan.Cut none = FryPlan.Cut.NONE;
        FryPlan.Cut cut = FryPlan.Cut.PIECES;
        return switch (species) {
            case ANCHOVY -> of(none, 2, false, List.of(LEMON), vessel("Tray"), fish(),
                    sprinkle("Salt", "#ffffff"), side(LEMON));
            case SARDINE -> of(none, 2, false, List.of(LEMON), vessel("Plate"), fish(), side(LEMON));
            case MACKEREL -> of(none, 1, true, List.of(GINGER, LEMON), vessel("Plate"), fish(),
                    pour("Miso glaze", "#c8841c"), side(GINGER), side(LEMON));
            case SALMON -> of(none, 1, true, List.of(LEMON), vessel("Plate"), fish(),
                    pour("Honey soy glaze", "#a8501c"), sprinkle("Sesame", "#fff4d8"), side(LEMON));
            case EEL -> of(cut, 3, false, List.of(SCALLION), vessel("Box"), fish(),
                    pour("Kabayaki sauce", "#4c1a08"), side(SCALLION));
            case SEA_BASS -> of(none, 1, true, List.of(CHILI, LEMON), vessel("Plate"), fish(),
                    pour("Seafood sauce", "#c0dc58"), side(CHILI), side(LEMON));
            case GROUPER -> of(none, 1, true, List.of(LEMON), vessel("Plate"), foil(), fish(),
                    sprinkle("Salt", "#f8f4ea"), side(LEMON));
            case SQUID -> of(none, 1, true, List.of(CHILI, ONION), vessel("Plate"), fish(),
                    pour("Mala sauce", "#c4281c"), side(CHILI), side(ONION));
            case OCTOPUS -> of(cut, 3, false, List.of(LEMON), vessel("Plate"), fish(),
                    pour("Gochujang sauce", "#b8180c"), side(LEMON));
            case SHRIMP -> of(none, 3, false, List.of(LEMON), vessel("Tray"), fish(),
                    pour("Garlic butter", "#f8dc50"), side(LEMON));
            case LOBSTER -> of(none, 1, true, List.of(LEMON), vessel("Slate"), fish(),
                    sprinkle("Cheese", "#f8cc48"), side(LEMON));
            case BLUE_CRAB -> of(none, 1, true, List.of(), vessel("Plate"), fish(),
                    pour("Curry", "#e89a1c"));
            case OYSTER -> of(none, 3, false, List.of(SCALLION, LEMON), vessel("Tray"), fish(),
                    sprinkle("Garlic cheese", "#f8cc48"), side(LEMON));
            case TUNA -> of(cut, 3, false, List.of(PINEAPPLE, ONION, TOMATO), vessel("Board"), fish(),
                    pour("BBQ sauce", "#4a1808"), side(PINEAPPLE), side(TOMATO));
            case SWORDFISH -> of(none, 1, true, List.of(TOMATO, LEMON), vessel("Plate"), fish(),
                    sprinkle("Pepper", "#1c1210"), side(TOMATO), side(LEMON));
            case TRIGGERFISH -> of(none, 1, true, List.of(CHILI), vessel("Basket"), fish(),
                    sprinkle("Chilli salt", "#d82818"), side(CHILI));
            default -> of(none, 1, true, List.of(LEMON), vessel("Plate"), fish(), side(LEMON));
        };
    }

    /** @return how many times the stop button is pressed for the whole grill */
    public int presses() {
        return big ? 2 * SIDES : pieces * SIDES;
    }
}
