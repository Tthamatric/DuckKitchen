package duckkitchen.logic.cooking;

import static duckkitchen.logic.cooking.Ingredient.*;

import duckkitchen.logic.creature.FishSpecies;
import java.util.List;

/**
 * How one kind of fried dish is made.
 *
 * @param cut how the knife treats the creature
 * @param pieces how many things go into the oil
 * @param sides what else has to be chopped first
 * @param layers the order the plate is put together in; empty for plain tempura
 */
public record FryPlan(Cut cut, int pieces, List<Ingredient> sides, List<String> layers) {

    /** What the knife does to the creature. */
    public enum Cut {
        /** Fried whole, or nothing to slice. */
        NONE,
        /** Four pieces across. */
        PIECES,
        /** One cut to take off heads or joints. */
        TRIM,
        /** Long thin strips, cut lengthwise. */
        STRIPS
    }

    /** Four plain pieces, nothing beside them. */
    public static final FryPlan PLAIN = new FryPlan(Cut.PIECES, 4, List.of(), List.of());

    private static FryPlan plain(Cut cut) {
        return new FryPlan(cut, 4, List.of(), List.of());
    }

    private static FryPlan dish(Cut cut, List<Ingredient> sides, String... layers) {
        return new FryPlan(cut, 4, sides, List.of(layers));
    }

    /**
     * @param species a creature that can be fried
     * @return the steps of its dish
     */
    public static FryPlan of(FishSpecies species) {
        return switch (species) {
            case ANCHOVY -> dish(Cut.STRIPS, List.of(CHILI),
                    "Paper cone", "Fried fish", "Chili", "Dip");
            case SARDINE -> dish(Cut.NONE, List.of(CABBAGE, LEMON),
                    "Cabbage", "Fried fish", "Lemon", "Brown sauce");
            case SALMON -> dish(Cut.PIECES, List.of(CUCUMBER, LEMON),
                    "Cucumber", "Fried fish", "Lemon", "Brown sauce");
            case MACKEREL -> dish(Cut.PIECES, List.of(SCALLION),
                    "Rice", "Fried fish", "Egg yolk", "Scallion");
            // The whole fish and a heap of chips.
            case SEA_BASS -> new FryPlan(Cut.NONE, 2, List.of(POTATO, LEMON),
                    List.of("Chips", "Fried fish", "Tartar dip", "Lemon"));
            case EEL -> dish(Cut.PIECES, List.of(SCALLION),
                    "Fried fish", "Brown sauce", "Scallion");
            case BARRACUDA -> dish(Cut.PIECES, List.of(ONION),
                    "Fried fish", "Onion", "Brown sauce", "Dip");
            case NEEDLEFISH -> dish(Cut.STRIPS, List.of(LEMON),
                    "Bamboo cup", "Fried fish", "Lemon", "Chili sauce");
            case OCTOPUS -> dish(Cut.PIECES, List.of(SCALLION),
                    "Takoyaki", "Brown sauce", "Mayonnaise", "Scallion");
            // Thai fish cakes: chili and lime leaf in the mix, cucumber on the side.
            case CUTTLEFISH -> dish(Cut.PIECES, List.of(CHILI, LIME_LEAF, CUCUMBER),
                    "Banana leaf", "Fried fish", "Cucumber", "Chili sauce");
            case FLOUNDER -> dish(Cut.PIECES, List.of(PARSLEY, LEMON),
                    "Fried fish", "Cream sauce", "Parsley", "Lemon");
            case ANGLERFISH -> dish(Cut.PIECES, List.of(SHIITAKE),
                    "Paper", "Fried fish", "Shiitake", "Dip");
            case SPIDER_CRAB -> dish(Cut.TRIM, List.of(CABBAGE, LEMON),
                    "Cabbage", "Fried fish", "Lemon");
            case SWORDFISH -> dish(Cut.PIECES, List.of(POTATO, LETTUCE, TOMATO),
                    "Chips", "Bottom bun", "Lettuce", "Fried fish", "Cheese", "Tomato", "Top bun");
            case GROUPER -> dish(Cut.PIECES, List.of(LETTUCE, TOMATO, ONION),
                    "Tortillas", "Fried fish", "Lettuce", "Tomato", "Onion", "Fold over");
            case COBIA -> dish(Cut.PIECES, List.of(CUCUMBER, CARROT),
                    "Rice", "Fried fish", "Cucumber", "Pickles");
            case TUNA -> dish(Cut.PIECES, List.of(CABBAGE, LEMON),
                    "Cabbage", "Fried fish", "Brown sauce", "Lemon");
            case OYSTER -> dish(Cut.NONE, List.of(SCALLION, CHILI),
                    "Egg", "Oysters", "Garnish", "Red sauce");
            case SHRIMP, BLUE_CRAB -> plain(Cut.TRIM);
            default -> plain(Cut.PIECES);
        };
    }
}
