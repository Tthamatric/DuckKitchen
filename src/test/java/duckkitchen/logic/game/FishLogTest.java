package duckkitchen.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import duckkitchen.logic.fishing.Chest;
import org.junit.jupiter.api.Test;

class FishLogTest {

    @Test
    void openedChestsSurviveSaveAndLoad() {
        FishLog log = new FishLog();
        log.recordChest(Chest.Tier.GOLD);
        log.recordChest(Chest.Tier.GOLD);
        log.recordChest(Chest.Tier.WOOD);
        FishLog loaded = new FishLog();
        loaded.load(log.encode());
        assertEquals(2, loaded.chestCount(Chest.Tier.GOLD));
        assertEquals(1, loaded.chestCount(Chest.Tier.WOOD));
        assertEquals(0, loaded.chestCount(Chest.Tier.SILVER));
        assertEquals(0, loaded.speciesFound());
    }
}
