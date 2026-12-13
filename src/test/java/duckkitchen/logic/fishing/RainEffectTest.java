package duckkitchen.logic.fishing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.cooking.CookMethod;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishCategory;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.SeaCreature;
import duckkitchen.logic.customer.Bar;
import duckkitchen.logic.customer.Customer;
import duckkitchen.logic.game.GameClock;
import duckkitchen.logic.game.Storage;
import java.util.Random;
import org.junit.jupiter.api.Test;

class RainEffectTest {

    private static int soupOrders(boolean raining) {
        int soups = 0;
        Random random = new Random(5);
        Gear longLine = new Gear();
        longLine.raise(Upgrade.CABLE);
        for (int i = 0; i < 400; i++) {
            Bar bar = new Bar(3, random, longLine);
            bar.update(1000.0 * i + 2 * GameClock.DAY_SECONDS + 1, raining);
            for (int seat = 0; seat < bar.getSeatCount(); seat++) {
                Customer customer = bar.getCustomer(seat);
                if (customer != null && customer.order().getRecipe().isBoiled()) {
                    soups++;
                }
            }
        }
        return soups;
    }

    @Test
    void customersAskForSoupMoreOftenInRain() {
        assertTrue(soupOrders(true) > soupOrders(false) * 1.5);
    }

    private static java.util.List<Recipe> orders(int day, boolean raining) {
        Gear longLine = new Gear();
        longLine.raise(Upgrade.CABLE);
        return orders(day, raining, longLine);
    }

    private static java.util.List<Recipe> orders(int day, boolean raining, Gear gear) {
        java.util.List<Recipe> result = new java.util.ArrayList<>();
        Random random = new Random(3);
        for (int i = 0; i < 600; i++) {
            Bar bar = new Bar(1, random, gear);
            bar.update((day - 1) * GameClock.DAY_SECONDS + 1, raining);
            result.add(bar.getCustomer(0).order().getRecipe());
        }
        return result;
    }

    private static double share(java.util.List<Recipe> orders, FishCategory kind) {
        return orders.stream().filter(dish -> dish.species().getCategory() == kind).count()
                / (double) orders.size();
    }

    @Test
    void theFirstDayAsksOnlyForSmallAndMediumFish() {
        java.util.List<Recipe> first = orders(1, false);
        assertEquals(0.8, share(first, FishCategory.SMALL), 0.06);
        assertEquals(0.2, share(first, FishCategory.MEDIUM), 0.06);
    }

    @Test
    void laterDaysBringInTheHarderFish() {
        assertEquals(0, share(orders(3, false), FishCategory.SQUID_SHELL));
        java.util.List<Recipe> late = orders(12, false);
        assertEquals(0.25, share(late, FishCategory.SMALL), 0.06);
        assertEquals(0.10, share(late, FishCategory.LARGE), 0.04);
    }

    @Test
    void fromDayFiveSomeOrdersAskForFishAlreadyCaught() {
        Random random = new Random(3);
        int tuna = 0;
        for (int i = 0; i < 600; i++) {
            Bar bar = new Bar(1, random, new Gear());
            bar.setStock(() -> java.util.List.of(FishSpecies.TUNA));
            bar.update(8 * GameClock.DAY_SECONDS + 1);
            tuna += bar.getCustomer(0).order().getRecipe().species() == FishSpecies.TUNA ? 1 : 0;
        }
        assertEquals(0.4, tuna / 600.0, 0.06);
    }

    @Test
    void nobodyAsksForFishTheShortLineCannotReach() {
        assertTrue(orders(4, false, new Gear()).stream()
                .map(dish -> dish.species().getCategory())
                .noneMatch(fish -> fish == FishCategory.LARGE
                        || fish == FishCategory.SHRIMP_CRAB));
    }

    @Test
    void customersAskForAllThreeWaysOfCooking() {
        java.util.List<Recipe> asked = orders(1, false);
        for (CookMethod way : CookMethod.values()) {
            assertTrue(asked.stream().anyMatch(dish -> dish.method() == way), way.name());
        }
    }

    @Test
    void theMenuFollowsWhatEachFishIsGoodFor() {
        assertEquals(17, Recipe.MENU.stream()
                .filter(dish -> dish.method() == CookMethod.SASHIMI).count());
        assertEquals(23, Recipe.MENU.stream()
                .filter(dish -> dish.method() == CookMethod.TEMPURA).count());
        assertEquals(31, Recipe.MENU.stream().filter(Recipe::isBoiled).count());
        assertEquals("Eel Soy Hotpot", new Recipe(FishSpecies.EEL, CookMethod.BOIL).name());
        assertTrue(!CookMethod.SASHIMI.suits(FishSpecies.EEL));
    }

    @Test
    void creaturesSwimHigherAndFasterInRain() {
        double dry = averageDepth(new Dive(new Storage<>(1), new Random(2), false));
        double wet = averageDepth(new Dive(new Storage<>(1), new Random(2), true));
        assertTrue(wet < dry, "rain brings them up");
        SeaCreature salmon = SeaCreature.create(FishSpecies.SALMON, Dive.WIDTH / 2, 500);
        SeaCreature lively = SeaCreature.create(FishSpecies.SALMON, Dive.WIDTH / 2, 500);
        lively.setLiveliness(1.3);
        for (int i = 0; i < 20; i++) {
            salmon.update(0.05, 960);
            lively.update(0.05, 960);
        }
        assertTrue(Math.abs(lively.getX() - Dive.WIDTH / 2) > Math.abs(salmon.getX() - Dive.WIDTH / 2));
    }

    private static double averageDepth(Dive dive) {
        return dive.getCreatures().stream().mapToDouble(SeaCreature::getY).average().orElse(0);
    }
}
