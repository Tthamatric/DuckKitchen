package duckkitchen.logic.cooking;

import static org.junit.jupiter.api.Assertions.assertEquals;

import duckkitchen.logic.creature.FishSpecies;
import org.junit.jupiter.api.Test;

class PriceTest {

    @Test
    void priceGoesBySizeOfFishAndWayOfCooking() {
        assertEquals(30, new Recipe(FishSpecies.SARDINE, CookMethod.SASHIMI).price());
        assertEquals(40, new Recipe(FishSpecies.SARDINE, CookMethod.BOIL).price());
        assertEquals(55, new Recipe(FishSpecies.SARDINE, CookMethod.TEMPURA).price());
        assertEquals(235, new Recipe(FishSpecies.TUNA, CookMethod.TEMPURA).price());
    }

    @Test
    void sashimiIsMostlyThePreparing() {
        // 80% of the preparing and 20% of the plate.
        assertEquals(1.1, CookMethod.SASHIMI.starFactor(3, 0), 1e-9);
        assertEquals(0.64 + 0.16 * 0.6, CookMethod.SASHIMI.starFactor(0, 3), 1e-9);
    }

    @Test
    void cookedDishesWeighBothAndFillTheGapsBetweenStars() {
        assertEquals(1.0, CookMethod.BOIL.starFactor(2, 2), 1e-9);
        // Half of three stars and half of two stars is 2.5 stars.
        assertEquals(1.125, CookMethod.BOIL.starFactor(3, 2), 1e-9);
        assertEquals(0.64 + 0.16 * 0.75, CookMethod.TEMPURA.starFactor(3, 0), 1e-9);
    }
}
