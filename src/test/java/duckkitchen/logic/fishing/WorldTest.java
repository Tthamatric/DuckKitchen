package duckkitchen.logic.fishing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.creature.Crustacean;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.SeaCreature;
import duckkitchen.logic.game.Storage;
import duckkitchen.logic.game.StorageFullException;
import duckkitchen.logic.temperament.Hider;
import duckkitchen.logic.temperament.HookEffect;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Rocks, plants, crawlers and what the bucket remembers. */
class WorldTest {

    private final Solid rock = new Solid(100, 100, 200, 40);

    @Test
    void theWayAroundARockStaysOutsideIt() {
        for (double s = 0; s < 700; s += 3) {
            double[] point = rock.along(s, 20);
            assertNull(rock.pushOut(point[0], point[1], 19.9), "at " + s);
        }
        assertEquals(0, rock.along(50, 20)[2], 1e-9);
        assertEquals(180, rock.along(200 + 40 + 20 * Math.PI + 100, 20)[2], 1e-9);
    }

    @Test
    void aBoxOverlappingARockIsPushedOutTheShortWay() {
        double[] push = rock.pushOutBox(200, 90, 30, 20);
        assertNotNull(push);
        assertEquals(-10, push[1], 1e-9);
        assertNull(rock.pushOutBox(200, 50, 30, 20));
    }

    @Test
    void aCrabStaysOnItsRock() {
        Crustacean crab = (Crustacean) SeaCreature.create(FishSpecies.LOBSTER, 0, 0);
        crab.crawlOn(rock, 0, 1);
        for (int i = 0; i < 2000; i++) {
            crab.update(0.016, Dive.WIDTH);
            assertNull(rock.pushOut(crab.getX(), crab.getY(),
                    crab.getRadius() * SeaCreature.HALF_HEIGHT - 6), "step " + i);
        }
    }

    @Test
    void someHidersStayInTheirPlant() {
        SeaCreature stayer = SeaCreature.create(FishSpecies.SEAHORSE, 500, 500);
        stayer.setTemperament(new Hider(true));
        stayer.watch(500, 520);
        stayer.update(0.5, Dive.WIDTH);
        assertFalse(stayer.isHidden());
        assertEquals(500, stayer.getX(), 1e-9);
        stayer.provoked(500, 520);
        assertTrue(stayer.isSprinting());
    }

    @Test
    void theBucketRemembersTheSkin() throws StorageFullException {
        SeaCreature fish = SeaCreature.create(FishSpecies.ANCHOVY, Dive.WIDTH / 2, 0);
        fish.setSkin(2);
        Storage<Catch> bag = new Storage<>(1);
        new Dive(bag, List.of(fish)).update(0.001, false, 0, 0);
        assertEquals(List.of(new Catch(FishSpecies.ANCHOVY, 2)), bag.getItems());
    }

    @Test
    void aBiterKeepsTheHookInItsMouth() throws StorageFullException {
        SeaCreature biter = SeaCreature.create(FishSpecies.NEEDLEFISH, Dive.WIDTH / 2, 40);
        biter.dash(0, 40, 300, 4);
        Dive dive = new Dive(new Storage<>(3), List.of(biter), new Random(5));
        dive.update(0.016, false, 0, 0);
        assertEquals(HookEffect.DRAG, dive.takeEffect());
        for (int i = 0; i < 20; i++) {
            dive.update(0.016, false, 0, 0);
        }
        assertEquals(biter.getRadius() * SeaCreature.HALF_WIDTH,
                Math.abs(biter.getX() - dive.getHookX()), 1e-6);
        assertEquals(dive.getHookY(), biter.getY(), 1e-6);
    }
}
