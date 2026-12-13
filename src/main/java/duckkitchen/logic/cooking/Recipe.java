package duckkitchen.logic.cooking;

import duckkitchen.logic.creature.FishSpecies;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * A dish on the menu: one kind of fish, cooked one way.
 *
 * @param species the fish it needs
 * @param method how it is cooked
 * @param soup which soup, null for a dish that is not boiled
 */
public record Recipe(FishSpecies species, CookMethod method, Soup soup) {

    /** Every dish the kitchen can make, sashimi first. */
    public static final List<Recipe> MENU = Arrays.stream(CookMethod.values())
            .flatMap(method -> Arrays.stream(FishSpecies.values())
                    .filter(method::suits)
                    .flatMap(species -> method == CookMethod.BOIL
                            ? Soup.of(species).stream()
                                    .map(soup -> new Recipe(species, method, soup))
                            : Stream.of(new Recipe(species, method))))
            .toList();

    /**
     * A dish that needs no choice of soup; a boiled one gets the first soup of its fish.
     *
     * @param species the fish it needs
     * @param method how it is cooked
     */
    public Recipe(FishSpecies species, CookMethod method) {
        this(species, method, method == CookMethod.BOIL
                ? Soup.of(species).stream().findFirst().orElse(null) : null);
    }

    /** @return the English name, as in "Sardine Sashimi" or "Shrimp Tom Yum" */
    public String name() {
        return species.getDisplayName() + " "
                + (soup == null ? method.getDishWord() : soup.getDishWord());
    }

    /** @return what a plate of this kind is worth at two stars, before the species of fish */
    public int price() {
        int base = switch (species.getCategory()) {
            case SMALL -> 30;
            case SLENDER -> 55;
            case MEDIUM -> 60;
            case SQUID_SHELL -> 70;
            case SHRIMP_CRAB -> 85;
            case LARGE -> 130;
        };
        return (int) Math.round(base * method.getPriceFactor() / 5) * 5;
    }

    /** @return true for a dish that is boiled instead of sliced raw */
    public boolean isBoiled() {
        return method == CookMethod.BOIL;
    }
}
