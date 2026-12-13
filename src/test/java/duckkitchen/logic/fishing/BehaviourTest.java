package duckkitchen.logic.fishing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.creature.FishCategory;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.SeaCreature;
import duckkitchen.logic.game.Storage;
import duckkitchen.logic.game.StorageFullException;
import duckkitchen.logic.temperament.HookEffect;
import duckkitchen.logic.temperament.Inker;
import duckkitchen.logic.temperament.Temperament;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class BehaviourTest {

    private static void step(SeaCreature creature, double seconds) {
        for (double t = 0; t < seconds; t += 0.05) {
            creature.update(0.05, 5000);
        }
    }

    @Test
    void skittishFreezesThenDartsButPanickyZigzagsRightAway() {
        SeaCreature skittish = SeaCreature.create(FishSpecies.SEA_BASS, 500, 500);
        skittish.watch(450, 500);
        assertTrue(skittish.isAlerted());
        assertFalse(skittish.isSprinting());
        double frozenAt = skittish.getX();
        step(skittish, 0.3);
        assertEquals(frozenAt, skittish.getX(), 0.001, "frozen while alerted");
        step(skittish, 0.3);
        assertTrue(skittish.isSprinting());
        assertFalse(skittish.isZigzagging());

        SeaCreature panicky = SeaCreature.create(FishSpecies.SALMON, 500, 500);
        panicky.takeHit();
        panicky.provoked(450, 500);
        assertFalse(panicky.isAlerted());
        assertTrue(panicky.isZigzagging());
    }

    /** Lets a creature aim at a hook beside it and then lunge. */
    private static void lunge(SeaCreature creature, double hookX, double hookY) {
        creature.watch(hookX, hookY);
        step(creature, 1.1);
    }

    @Test
    void eachBiterSpeciesHasItsOwnBiteButOnlyWhileLunging() {
        for (FishSpecies species : List.of(FishSpecies.NEEDLEFISH, FishSpecies.BLUE_CRAB,
                FishSpecies.BARRACUDA)) {
            SeaCreature fish = SeaCreature.create(species, 500, 500);
            fish.takeHit();
            assertEquals(HookEffect.NONE, fish.provoked(450, 500), "harmless while resting");
        }
        HookEffect[] bites = {HookEffect.DRAG, HookEffect.SHORTEN, HookEffect.SNAP};
        FishSpecies[] species = {FishSpecies.NEEDLEFISH, FishSpecies.BLUE_CRAB, FishSpecies.BARRACUDA};
        for (int i = 0; i < 3; i++) {
            SeaCreature fish = SeaCreature.create(species[i], 500, 500);
            lunge(fish, 600, 500);
            assertTrue(fish.isSprinting());
            assertEquals(bites[i], fish.provoked(600, 500));
        }
    }

    @Test
    void aBiterGivesAWarningBeforeItLunges() {
        SeaCreature fish = SeaCreature.create(FishSpecies.NEEDLEFISH, 500, 500);
        fish.watch(600, 500);
        assertTrue(fish.isAiming(), "a red line shows the aim");
        double x = fish.getX();
        step(fish, 0.8);
        assertEquals(x, fish.getX(), 0.001, "frozen while aiming");
        assertFalse(fish.isSprinting());
        step(fish, 0.4);
        assertTrue(fish.isSprinting());
    }

    @Test
    void creaturesThatCanHurtTheHookCarryAWarning() {
        for (FishSpecies species : List.of(FishSpecies.NEEDLEFISH, FishSpecies.BLUE_CRAB,
                FishSpecies.BARRACUDA, FishSpecies.SWORDFISH)) {
            assertTrue(SeaCreature.create(species, 0, 0).hurtsHook(), species.name());
        }
        for (FishSpecies species : List.of(FishSpecies.SQUID, FishSpecies.PUFFERFISH,
                FishSpecies.OYSTER, FishSpecies.SALMON)) {
            assertFalse(SeaCreature.create(species, 0, 0).hurtsHook(), species.name());
        }
    }

    @Test
    void aHiderCannotBeHitUntilTheHookIsClose() throws StorageFullException {
        SeaCreature shrimp = SeaCreature.create(FishSpecies.SHRIMP, Dive.WIDTH / 2, 600);
        assertTrue(shrimp.isHidden());
        shrimp.watch(Dive.WIDTH / 2, 100);
        assertTrue(shrimp.isHidden());
        double x = shrimp.getX();
        step(shrimp, 1);
        assertEquals(x, shrimp.getX(), 0.001, "a hidden creature stays put");
        shrimp.watch(Dive.WIDTH / 2, 520);
        assertFalse(shrimp.isHidden());
        assertTrue(shrimp.isSprinting());
    }

    @Test
    void aPufferSwellsAndShovesTheHookUntilItDeflates() throws StorageFullException {
        SeaCreature puffer = SeaCreature.create(FishSpecies.PUFFERFISH, Dive.WIDTH / 2, 400);
        double normal = puffer.getRadius();
        puffer.takeHit();
        puffer.provoked(Dive.WIDTH / 2, 380);
        assertTrue(puffer.isInflated());
        assertTrue(puffer.getRadius() > normal);
        assertTrue(puffer.isGuarded());
        step(puffer, 4.5);
        assertFalse(puffer.isInflated());
        assertFalse(puffer.isGuarded());
        assertEquals(normal, puffer.getRadius(), 1e-9);
    }

    @Test
    void rammingAGuardedCreatureDoesNoDamageAndPushesTheHookAway() throws StorageFullException {
        SeaCreature puffer = SeaCreature.create(FishSpecies.PUFFERFISH, Dive.WIDTH / 2, 0);
        puffer.inflate(10);
        int health = puffer.getHealth();
        Dive dive = new Dive(new Storage<>(3), List.of(puffer));
        dive.update(0, false, 0, 0);
        assertEquals(health, puffer.getHealth());
        assertTrue(dive.getHookX() > Dive.WIDTH / 2, "pushed away from the puffer");
        assertEquals(HookEffect.SHOVE, dive.takeEffect());
    }

    @Test
    void onlyOneCloudOfInkPerTrip() throws StorageFullException {
        SeaCreature first = SeaCreature.create(FishSpecies.SQUID, Dive.WIDTH / 2, 0);
        SeaCreature second = SeaCreature.create(FishSpecies.CUTTLEFISH, Dive.WIDTH / 2, 0);
        Dive dive = new Dive(new Storage<>(3), List.of(first, second));
        dive.update(0, false, 0, 0);
        assertEquals(1, dive.getInkClouds().size());
        assertTrue(first.isHidden());
        dive.update(0.4, false, 0, 0);
        assertEquals(1, dive.getInkClouds().size(), "the second squid cannot squirt");
        assertFalse(second.isHidden(), "and it does not hide");
    }

    @Test
    void inkRadiusIs210() {
        assertEquals(210, Dive.inkRadius(10), 1e-9);
    }

    @Test
    void anInkerSquirtsInkWhenHitAndAnInkCloudFades() throws StorageFullException {
        SeaCreature squid = SeaCreature.create(FishSpecies.SQUID, Dive.WIDTH / 2, 0);
        Dive dive = new Dive(new Storage<>(3), List.of(squid));
        dive.update(0, false, 0, 0);
        assertEquals(1, dive.getInkClouds().size());
        assertEquals(HookEffect.INK, dive.takeEffect());
        for (int i = 0; i < 100; i++) {
            dive.update(0.05, false, 0, 0);
        }
        assertEquals(0, dive.getInkClouds().size());
    }

    @Test
    void aClamIsHurtOnlyWhileItsShellIsOpen() {
        SeaCreature oyster = SeaCreature.create(FishSpecies.OYSTER, Dive.WIDTH / 2, 1400);
        assertFalse(oyster.isGuarded(), "open at the start");
        step(oyster, 2);
        assertTrue(oyster.isGuarded(), "closed later");
        step(oyster, 2);
        assertFalse(oyster.isGuarded(), "open again");
    }

    @Test
    void aChargerWindsUpThenChargesTheHookAndShovesIt() {
        SeaCreature barracuda = SeaCreature.create(FishSpecies.SWORDFISH, 500, 500);
        barracuda.watch(700, 500);
        assertTrue(barracuda.isAlerted());
        assertTrue(barracuda.isAiming(), "a red line shows the aim");
        assertEquals(700, barracuda.getAimX());
        step(barracuda, 1.1);
        assertTrue(barracuda.isSprinting());
        assertEquals(1, barracuda.getDirection());
        assertEquals(HookEffect.SHOVE, barracuda.provoked(700, 500));
        step(barracuda, 3);
        barracuda.watch(barracuda.getX() + 100, barracuda.getY());
        assertTrue(barracuda.isAlerted(), "charges again after resting");
    }

    @Test
    void aBiteThatSnapsTheTheLineAndLosesTheCatch() throws StorageFullException {
        Storage<Catch> bag = new Storage<>(5);
        SeaCreature mackerel = SeaCreature.create(FishSpecies.ANCHOVY, Dive.WIDTH / 2, 0);
        // An oyster stays where it is, so the hook meets it.
        SeaCreature biter = SeaCreature.create(FishSpecies.OYSTER, Dive.WIDTH / 2, 400);
        biter.setTemperament(new Temperament() {
            @Override
            public HookEffect onHit(SeaCreature self, double hookX, double hookY) {
                return HookEffect.SNAP;
            }
        });
        Dive dive = new Dive(bag, List.of(mackerel, biter));
        dive.update(0, false, 0, 0);
        assertEquals(1, bag.size());
        for (int i = 0; i < 40 && dive.getHookY() < 360; i++) {
            dive.update(0.05, false, 0, 0);
        }
        assertEquals(0, bag.size(), "the catch is lost");
        assertTrue(dive.isRetracting());
    }

    @Test
    void aBiteThatShortensTheLineTakesTwentyPercentOfIt() throws StorageFullException {
        SeaCreature biter = SeaCreature.create(FishSpecies.NEEDLEFISH, Dive.WIDTH / 2, 0);
        biter.setTemperament(new Temperament() {
            @Override
            public HookEffect onHit(SeaCreature self, double hookX, double hookY) {
                return HookEffect.SHORTEN;
            }
        });
        Dive dive = new Dive(new Storage<>(3), List.of(biter));
        dive.update(0, false, 0, 0);
        assertEquals(Dive.LINE_LENGTH * 0.8, dive.getLineLeft(), 1);
    }

    @Test
    void aBiteThatDragsTakesControlOfTheHookForAMoment() throws StorageFullException {
        SeaCreature biter = SeaCreature.create(FishSpecies.NEEDLEFISH, Dive.WIDTH / 2, 0);
        biter.setTemperament(new Temperament() {
            @Override
            public HookEffect onHit(SeaCreature self, double hookX, double hookY) {
                return HookEffect.DRAG;
            }
        });
        Dive dive = new Dive(new Storage<>(3), List.of(biter), new Random(5));
        dive.update(0, false, 0, 0);
        dive.update(0.05, true, 0, 5000);
        double dragged = dive.getHeading();
        dive.update(0.05, true, 0, 5000);
        assertEquals(dragged, dive.getHeading(), 1e-9, "steering is ignored while dragged");
    }

    @Test
    void theHookCannotPassThroughRocks() throws StorageFullException {
        Solid ledge = Dive.SOLIDS.get(0);
        assertNotNull(ledge.pushOut(ledge.x() + 50, ledge.y() + 5, 10));
        assertNull(ledge.pushOut(ledge.x() + 50, ledge.y() - 100, 10));
        double[] push = ledge.pushOut(ledge.x() + 50, ledge.y() - 4, 10);
        assertTrue(push[1] < 0, "pushed up out of the top");
    }

    @Test
    void aHookCannotSinkThroughTheWreckDeck() throws StorageFullException {
        Dive dive = new Dive(new Storage<>(1), List.of());
        Solid deck = Dive.SOLIDS.get(3);
        for (int i = 0; i < 800; i++) {
            dive.update(0.05, true, 1180, Dive.DEPTH + 200);
            boolean overDeck = dive.getHookX() > deck.x() && dive.getHookX() < deck.x() + deck.width();
            if (overDeck && dive.getHookY() > deck.y() - 8) {
                assertTrue(dive.getHookY() <= deck.y() || dive.getHookY() >= deck.y() + deck.height(),
                        "inside the deck at " + dive.getHookX() + "," + dive.getHookY());
            }
        }
    }

    @Test
    void anInkerStaysHiddenInItsInkThenShowsAgain() {
        SeaCreature squid = SeaCreature.create(FishSpecies.SQUID, Dive.WIDTH / 2, 500);
        assertEquals(HookEffect.INK, squid.provoked(400, 500));
        assertFalse(squid.isHidden(), "the dive decides whether it hides");
        ((Inker) squid.getTemperament()).hide(squid);
        assertTrue(squid.isHidden());
        assertFalse(squid.isSprinting(), "it does not run away");
        step(squid, Dive.INK_SECONDS + 0.1);
        assertFalse(squid.isHidden());
    }

    @Test
    void aHiddenCreatureCannotBeHit() throws StorageFullException {
        SeaCreature squid = SeaCreature.create(FishSpecies.SQUID, Dive.WIDTH / 2, 0);
        ((Inker) squid.getTemperament()).hide(squid);
        Dive dive = new Dive(new Storage<>(3), List.of(squid));
        dive.update(0, false, 0, 0);
        assertEquals(FishCategory.SQUID_SHELL.getHealth(), squid.getHealth());
    }

    @Test
    void aHookThatSwimsIntoInkIsStunnedOnceAndCannotSteer() throws StorageFullException {
        Dive dive = new Dive(new Storage<>(3), List.of());
        dive.squirtInk(Dive.WIDTH / 2, 400);
        for (int i = 0; i < 100 && !dive.isStunned(); i++) {
            dive.update(0.05, false, 0, 0);
        }
        assertTrue(dive.isStunned(), "stunned when the hook enters the ink");
        assertTrue(dive.isGhost(), "and blinking");
        double heading = dive.getHeading();
        dive.update(0.05, true, 5000, 0);
        assertEquals(heading, dive.getHeading(), 1e-9, "no steering while stunned");
        for (int i = 0; i < 35; i++) {
            dive.update(0.05, false, 0, 0);
        }
        assertFalse(dive.isStunned(), "the stun wears off after 1.5 seconds");
        for (int i = 0; i < 20; i++) {
            dive.update(0.05, false, 0, 0);
            assertFalse(dive.isStunned(), "the same cloud stuns only once");
        }
    }

    @Test
    void aHookAlreadyInsideNewInkIsNotStunned() throws StorageFullException {
        Dive dive = new Dive(new Storage<>(3), List.of());
        dive.update(1, false, 0, 0);
        dive.squirtInk(dive.getHookX(), dive.getHookY());
        for (int i = 0; i < 10; i++) {
            dive.update(0.05, false, 0, 0);
        }
        assertFalse(dive.isStunned());
    }

    @Test
    void theHookCannotHitWhileItIsPulledBack() throws StorageFullException {
        Storage<Catch> bag = new Storage<>(3);
        Dive dive = new Dive(bag, List.of());
        dive.update(1, false, 0, 0);
        dive.retract();
        assertTrue(dive.isGhost());
    }

    @Test
    void aGhostHookPassesThroughFishWithoutHittingThem() throws StorageFullException {
        SeaCreature fish = SeaCreature.create(FishSpecies.OYSTER, Dive.WIDTH / 2, 300);
        Storage<Catch> bag = new Storage<>(3);
        Dive dive = new Dive(bag, List.of(fish));
        for (int i = 0; i < 40; i++) {
            dive.update(0.05, false, 0, 0);
        }
        dive.retract();
        int health = fish.getHealth();
        for (int i = 0; i < 80; i++) {
            dive.update(0.05, false, 0, 0);
        }
        assertEquals(health, fish.getHealth(), "no hits while pulled back");
    }

    @Test
    void ashoveBlinksTheHookForAMoment() throws StorageFullException {
        SeaCreature puffer = SeaCreature.create(FishSpecies.PUFFERFISH, Dive.WIDTH / 2, 0);
        puffer.inflate(10);
        Dive dive = new Dive(new Storage<>(3), List.of(puffer));
        dive.update(0, false, 0, 0);
        assertTrue(dive.isGhost());
        for (int i = 0; i < 20; i++) {
            dive.update(0.05, false, 0, 0);
        }
        assertFalse(dive.isGhost());
    }

    @Test
    void oystersSitOnTheSeaFloor() {
        Dive dive = new Dive(new Storage<>(1), new Random(2));
        for (SeaCreature creature : dive.getCreatures()) {
            if (creature.getSpecies() == FishSpecies.OYSTER) {
                assertEquals(Dive.DEPTH, creature.getY() + creature.getRadius(), 0.01);
            }
        }
    }
}
