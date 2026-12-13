package duckkitchen.logic.fishing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.cooking.CookMethod;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishCategory;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.SeaCreature;
import duckkitchen.logic.customer.CustomerKind;
import duckkitchen.logic.customer.ServeLog;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.game.Storage;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class UpgradeTest {

    @Test
    void everyKitHasRisingLevels() {
        for (Upgrade upgrade : Upgrade.values()) {
            for (int level = 2; level <= upgrade.getMaxLevel(); level++) {
                assertTrue(upgrade.value(level) > upgrade.value(level - 1), upgrade + " " + level);
            }
        }
        assertTrue(Upgrade.CABLE.value(3) < Dive.DEPTH / Dive.PIXELS_PER_METRE,
                "the first three cables stop short of the floor");
    }

    @Test
    void buyingTakesMoneyAndMakesTheBoxBigger() {
        GameState state = new GameState(new Random(1));
        assertFalse(state.buy(Upgrade.BOX), "no money yet");
        state.restore(1000, 0);
        assertTrue(state.buy(Upgrade.BOX));
        assertEquals(1000 - Upgrade.BOX.price(1), state.getMoney());
        assertEquals(5, state.getBag().getCapacity());
        assertEquals(5, state.getPreparedFish().getCapacity());
    }

    @Test
    void aBoughtSeatAddsAChairAtTheBar() {
        GameState state = new GameState(new Random(1));
        state.restore(1000, 0);
        assertTrue(state.buy(Upgrade.SEATS));
        assertEquals(4, state.getBar().getSeatCount());
        assertEquals(1000 - Upgrade.SEATS.price(1), state.getMoney());
    }

    @Test
    void theKitSurvivesSaving() {
        Gear gear = new Gear();
        gear.raise(Upgrade.HOOK);
        gear.raise(Upgrade.HOOK);
        Gear loaded = new Gear();
        loaded.load(gear.encode() + ";BROKEN;ROD:x");
        assertEquals(3, loaded.level(Upgrade.HOOK));
        assertEquals(1, loaded.level(Upgrade.ROD));
    }

    @Test
    void aBetterHookNeedsFewerHitsAndABetterCableReachesFurther() {
        Gear gear = new Gear();
        Dive starter = new Dive(new Storage<>(1), List.of());
        starter.equip(gear);
        for (int i = 1; i < Upgrade.CABLE.getMaxLevel(); i++) {
            gear.raise(Upgrade.CABLE);
        }
        Dive best = new Dive(new Storage<>(1), List.of());
        best.equip(gear);
        assertTrue(best.getLineLeft() > starter.getLineLeft());
        SeaCreature salmon = SeaCreature.create(FishSpecies.SALMON, 500, 500);
        salmon.takeHit((int) Upgrade.HOOK.value(1));
        assertEquals(FishCategory.MEDIUM.getHealth() - 3, salmon.getHealth());
    }

    @Test
    void theGuestBookSurvivesSaving() {
        ServeLog log = new ServeLog();
        Recipe soup = new Recipe(FishSpecies.EEL, CookMethod.BOIL);
        log.record(CustomerKind.CAT, 0, new Recipe(FishSpecies.SARDINE, CookMethod.SASHIMI), 40, 2);
        log.record(CustomerKind.CAT, 2, soup, 90, 3);
        ServeLog loaded = new ServeLog();
        loaded.load(log.encode() + ";D:Nothing:3;G:DRAGON:1;x");
        assertEquals(2, loaded.count(CustomerKind.CAT));
        assertEquals(130, loaded.paid(CustomerKind.CAT));
        assertTrue(loaded.hasSeen(CustomerKind.CAT, 2));
        assertEquals(3, loaded.bestStars(soup));
        assertEquals(CustomerKind.CAT, loaded.topGuest(soup).orElseThrow());
        assertEquals(1, loaded.count(soup));
        assertEquals(1, loaded.guestsMet());
        assertEquals(2, loaded.dishesSold());
    }
}
