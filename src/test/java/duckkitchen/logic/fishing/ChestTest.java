package duckkitchen.logic.fishing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ChestTest {

    @Test
    void eachChestHoldsOnlyItsOwnThings() {
        Random random = new Random(1);
        Set<Chest.Loot> wood = EnumSet.noneOf(Chest.Loot.class);
        for (int i = 0; i < 2000; i++) {
            Chest.Prize prize = new Chest(0, 0, Chest.Tier.WOOD).open(random);
            wood.add(prize.loot());
            assertTrue(prize.money() >= 60 && prize.money() <= 150, prize.toString());
        }
        assertEquals(EnumSet.of(Chest.Loot.COINS, Chest.Loot.PEARL, Chest.Loot.GEM), wood);
    }

    @Test
    void goldChestsAreRare() {
        Random random = new Random(2);
        int gold = 0;
        for (int i = 0; i < 5000; i++) {
            gold += Chest.rollTier(random) == Chest.Tier.GOLD ? 1 : 0;
        }
        assertEquals(0.06, gold / 5000.0, 0.01);
    }

    @Test
    void theHookOpensAChestByTouchingIt() throws Exception {
        Dive dive = new Dive(new duckkitchen.logic.game.Storage<>(4), java.util.List.of());
        dive.placeChest(new Chest(dive.getHookX(), 60, Chest.Tier.GOLD));
        for (int i = 0; i < 40; i++) {
            dive.update(0.05, false, 0, 0);
        }
        assertEquals(null, dive.getChest());
        assertTrue(dive.takePrize() != null);
        assertEquals(null, dive.takePrize(), "paid only once");
    }
}
