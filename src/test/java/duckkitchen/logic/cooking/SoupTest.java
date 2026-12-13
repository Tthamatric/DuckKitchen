package duckkitchen.logic.cooking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import duckkitchen.logic.creature.FishSpecies;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SoupTest {

    @Test
    void everyBoiledFishHasASoupAndNoOtherFishDoes() {
        for (FishSpecies fish : FishSpecies.values()) {
            assertEquals(CookMethod.BOIL.suits(fish), !Soup.of(fish).isEmpty(), fish.name());
        }
    }

    @Test
    void aFishWithTwoSoupsIsTwoDishes() {
        Recipe miso = new Recipe(FishSpecies.SALMON, CookMethod.BOIL, Soup.MISO);
        Recipe cream = new Recipe(FishSpecies.SALMON, CookMethod.BOIL, Soup.CREAM);
        assertFalse(miso.equals(cream));
        assertEquals("Salmon Miso Soup", miso.name());
        assertEquals(31, Arrays.stream(Soup.values())
                .mapToLong(soup -> Arrays.stream(FishSpecies.values()).filter(soup::suits).count())
                .sum());
    }
}
