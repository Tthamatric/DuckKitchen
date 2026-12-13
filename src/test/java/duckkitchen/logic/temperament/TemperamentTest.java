package duckkitchen.logic.temperament;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.cooking.CookMethod;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishCategory;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.SeaCreature;
import duckkitchen.logic.fishing.Dive;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.game.Storage;
import duckkitchen.logic.game.StorageFullException;
import duckkitchen.logic.prep.PreparedFish;
import java.util.List;
import org.junit.jupiter.api.Test;

class TemperamentTest {

    private static double runOff(SeaCreature creature, double fromX) {
        double start = creature.getX();
        for (int i = 0; i < 100 && (creature.isSprinting() || creature.isAlerted()); i++) {
            creature.update(0.05, 5000);
        }
        return Math.abs(creature.getX() - start);
    }

    @Test
    void calmFishNeverRuns() {
        SeaCreature fish = SeaCreature.create(FishSpecies.MACKEREL, 500, 500);
        fish.watch(500, 500);
        fish.provoked(500, 500);
        assertFalse(fish.isSprinting());
    }

    @Test
    void panickyFishRunsWhenHitButNotKilled() {
        SeaCreature fish = SeaCreature.create(FishSpecies.SALMON, 500, 500);
        fish.takeHit();
        fish.provoked(400, 500);
        assertTrue(fish.isSprinting());
        assertEquals(1, fish.getDirection());
    }

    @Test
    void aNearlyDeadPanickyFishRunsAboutAThirdOfTheWater() {
        // "Fresh" still has two hits left, "weak" only one, whatever the category's health is.
        int health = FishCategory.MEDIUM.getHealth();
        SeaCreature fresh = SeaCreature.create(FishSpecies.SALMON, 200, 500);
        for (int i = 0; i < health - 2; i++) {
            fresh.takeHit();
        }
        fresh.provoked(100, 500);
        SeaCreature weak = SeaCreature.create(FishSpecies.SALMON, 200, 500);
        for (int i = 0; i < health - 1; i++) {
            weak.takeHit();
        }
        weak.provoked(100, 500);
        double shortRun = runOff(fresh, 100);
        double longRun = runOff(weak, 100);
        assertTrue(longRun > shortRun * 1.5, shortRun + " vs " + longRun);
        assertTrue(longRun >= 320 - 1);
    }

    @Test
    void sprintingIsMuchFasterThanSwimming() {
        SeaCreature calm = SeaCreature.create(FishSpecies.SALMON, 300, 500);
        SeaCreature scared = SeaCreature.create(FishSpecies.SALMON, 300, 500);
        scared.sprint(500, 100, 500);
        calm.update(0.1, 5000);
        scared.update(0.1, 5000);
        assertTrue(Math.abs(scared.getX() - 300) > Math.abs(calm.getX() - 300) * 3);
    }

    @Test
    void skittishFishRunsOnceWhenTheHookComesNear() {
        SeaCreature fish = SeaCreature.create(FishSpecies.SEA_BASS, 500, 500);
        fish.watch(900, 500);
        assertFalse(fish.isSprinting());
        fish.watch(450, 500);
        assertTrue(fish.isAlerted(), "freezes first");
        runOff(fish, 450);
        fish.watch(fish.getX() - 20, fish.getY());
        assertFalse(fish.isSprinting());
    }

    @Test
    void aTunaRunsTwice() {
        SeaCreature eel = SeaCreature.create(FishSpecies.TUNA, 500, 500);
        int runs = 0;
        for (int i = 0; i < 6; i++) {
            eel.watch(eel.getX() - 20, eel.getY());
            if (eel.isSprinting() || eel.isAlerted()) {
                runs++;
                runOff(eel, 0);
            }
        }
        assertEquals(2, runs);
    }

    @Test
    void theWholeSchoolScattersWhenOneIsHit() {
        Schooling school = new Schooling();
        SeaCreature first = SeaCreature.create(FishSpecies.ANCHOVY, 500, 300);
        SeaCreature second = SeaCreature.create(FishSpecies.ANCHOVY, 540, 300);
        school.add(first);
        school.add(second);
        first.provoked(450, 300);
        assertTrue(first.isSprinting());
        assertTrue(second.isSprinting());
        assertEquals(2, school.getMembers().size());
    }

    @Test
    void hardFishGivesAHigherDishPriceThanEasyFish() throws Exception {
        assertTrue(FishSpecies.TUNA.getPriceFactor() > FishSpecies.GROUPER.getPriceFactor());
        assertTrue(FishSpecies.GROUPER.getPriceFactor() > FishSpecies.ANCHOVY.getPriceFactor());
        GameState state = new GameState(new java.util.Random(1));
        state.getPreparedFish().add(new PreparedFish(FishSpecies.TUNA, true));
        Recipe large = new Recipe(FishSpecies.TUNA, CookMethod.SASHIMI);
        state.cook(large, 3);
        assertEquals(Math.round(large.price() * 1.8 * 1.25), state.getDishes().getItems().get(0).value());
    }

    @Test
    void divePassesTheHitOnToTheFish() throws StorageFullException {
        SeaCreature salmon = SeaCreature.create(FishSpecies.SALMON, Dive.WIDTH / 2, 0);
        Dive dive = new Dive(new Storage<>(3), List.of(salmon));
        dive.update(0, false, 0, 0);
        assertTrue(salmon.isSprinting());
    }
}
