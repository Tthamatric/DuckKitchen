package duckkitchen.logic.creature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SeaCreatureTest {

    @Test
    void factoryPicksTheSubclassForTheCategory() {
        assertInstanceOf(Fish.class, SeaCreature.create(FishSpecies.TUNA, 0, 0));
        assertInstanceOf(Squid.class, SeaCreature.create(FishSpecies.SQUID, 0, 0));
        assertInstanceOf(Crustacean.class, SeaCreature.create(FishSpecies.SHRIMP, 0, 0));
    }

    @Test
    void skinsAreSplitSixtyThirtyTen() {
        int[] counts = new int[3];
        for (int i = 0; i < 100; i++) {
            counts[SeaCreature.rollSkin(i / 100.0)]++;
        }
        assertEquals(60, counts[0]);
        assertEquals(30, counts[1]);
        assertEquals(10, counts[2]);
    }

    @Test
    void isDefeatedAfterAsManyHitsAsItsHealth() {
        SeaCreature salmon = SeaCreature.create(FishSpecies.SALMON, 100, 100);
        for (int i = 0; i < FishCategory.MEDIUM.getHealth(); i++) {
            salmon.takeHit();
        }
        assertTrue(salmon.isDefeated());
        salmon.takeHit();
        assertEquals(0, salmon.getHealth());
    }

    @Test
    void turnsAroundAtTheEdge() {
        SeaCreature fish = SeaCreature.create(FishSpecies.SALMON, 950, 100);
        fish.update(1, 960);
        assertEquals(-1, fish.getDirection());
        assertTrue(fish.getX() <= 960 - fish.getRadius());
    }

    @Test
    void eachKindMovesItsOwnWay() {
        SeaCreature squid = SeaCreature.create(FishSpecies.SQUID, 100, 500);
        SeaCreature crab = SeaCreature.create(FishSpecies.BLUE_CRAB, 100, 500);
        squid.update(0.1, 960);
        crab.update(0.1, 960);
        assertTrue(squid.getX() > crab.getX());
        assertTrue(crab.getY() < 500);
    }

    @Test
    void everyCategoryHasAtLeastThreeSpecies() {
        for (FishCategory category : FishCategory.values()) {
            long count = Arrays.stream(FishSpecies.values())
                    .filter(species -> species.getCategory() == category)
                    .count();
            assertTrue(count >= 3, category.name());
        }
    }
}
