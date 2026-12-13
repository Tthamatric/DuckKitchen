package duckkitchen.logic.cooking;

import static duckkitchen.logic.cooking.Ingredient.*;
import static duckkitchen.logic.creature.FishSpecies.*;

import duckkitchen.logic.creature.FishSpecies;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** The soups of the house, and which creatures go in each. */
public enum Soup {
    TOM_YUM("Tom Yum", EnumSet.of(SHRIMP, SQUID, CUTTLEFISH, LOBSTER),
            "Tom yum powder", Style.SPOON, LEMONGRASS, LIME_LEAF, MUSHROOM, CHILI),
    KAENG_SOM("Kaeng Som", EnumSet.of(SEA_BASS, BARRACUDA, COBIA, TRIGGERFISH),
            "Kaeng som paste", Style.SPOON, MORNING_GLORY, CAULIFLOWER, SHALLOT, CHILI),
    MISO("Miso Soup", EnumSet.of(SALMON, SARDINE, MACKEREL, BLUE_CRAB, SPIDER_CRAB, TRIGGERFISH),
            "Miso", Style.SPOON, TOFU, WAKAME, SCALLION, DAIKON),
    CLEAR("Clear Soup", EnumSet.of(GROUPER, FLOUNDER, SEA_BASS, OCTOPUS, PUFFERFISH),
            "Salt", Style.SHAKE, GINGER, CELERY, DAIKON, SCALLION),
    CREAM("Cream Soup", EnumSet.of(OYSTER, LOBSTER, SALMON),
            "Milk", Style.POUR, POTATO, CARROT, ONION, PARSLEY),
    SOY_HOTPOT("Soy Hotpot", EnumSet.of(TUNA, ANGLERFISH, EEL, SUNFISH),
            "Soy sauce", Style.POUR, NAPA, LEEK, SHIITAKE, TOFU),
    MAEUNTANG("Maeuntang", EnumSet.of(GROUPER, FLOUNDER, ANGLERFISH),
            "Gochujang", Style.SPOON, DAIKON, SCALLION, CROWN_DAISY, CHILI),
    /** Seahorse stewed slowly with goji berries and ginseng, the Chinese way. */
    HERBAL("Herbal Stew", EnumSet.of(SEAHORSE),
            "Salt", Style.SHAKE, GINSENG, GINGER, JUJUBE, GOJI),
    /** Jellyfish scalded and tossed cold with sesame oil, as it is eaten in Thailand and China. */
    SESAME("Sesame Oil", EnumSet.of(JELLYFISH),
            "Sesame oil", Style.POUR, CARROT, CELERY, SCALLION, GINGER);

    /** How the seasoning gets into the pot. */
    public enum Style {
        /** Shaken from a shaker. */
        SHAKE,
        /** Taken from its packet by the spoonful. */
        SPOON,
        /** Poured from a bottle up to the mark. */
        POUR
    }

    private final String dishWord;
    private final Set<FishSpecies> species;

    private final String seasoning;
    private final Style style;
    private final List<Ingredient> ingredients;

    Soup(String dishWord, Set<FishSpecies> species, String seasoning, Style style,
            Ingredient... ingredients) {
        this.dishWord = dishWord;
        this.species = species;
        this.seasoning = seasoning;
        this.style = style;
        this.ingredients = List.of(ingredients);
    }

    /** @return what goes in with the fish, as in the real dish */
    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    /** @return how the seasoning gets into the pot */
    public Style getStyle() {
        return style;
    }

    /** @return the words after the fish's name on an order, as in "Eel Soy Hotpot" */
    public String getDishWord() {
        return dishWord;
    }

    /**
     * @param fish a creature
     * @return true if it goes in this soup
     */
    public boolean suits(FishSpecies fish) {
        return species.contains(fish);
    }

    /**
     * @param fish a creature
     * @return the soups it goes in, none for one that is never boiled
     */
    public static List<Soup> of(FishSpecies fish) {
        return Arrays.stream(values()).filter(soup -> soup.suits(fish)).toList();
    }
}
