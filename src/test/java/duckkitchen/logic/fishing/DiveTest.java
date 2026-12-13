package duckkitchen.logic.fishing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.creature.Crustacean;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.Flatfish;
import duckkitchen.logic.creature.SeaCreature;
import duckkitchen.logic.game.Storage;
import duckkitchen.logic.game.StorageFullException;
import duckkitchen.logic.temperament.TemperamentKind;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class DiveTest {

    private static Dive emptyDive() {
        return new Dive(new Storage<>(1), List.of());
    }

    private static void run(Dive dive, double seconds, boolean steering, double x, double y)
            throws StorageFullException {
        for (double t = 0; t < seconds; t += 0.05) {
            dive.update(0.05, steering, x, y);
        }
    }

    @Test
    void rammingASmallFishPutsItInTheBag() throws StorageFullException {
        Storage<Catch> bag = new Storage<>(2);
        Dive dive = new Dive(bag, List.of(SeaCreature.create(FishSpecies.ANCHOVY, Dive.WIDTH / 2, 0)));
        dive.update(0, false, 0, 0);
        assertEquals(List.of(new Catch(FishSpecies.ANCHOVY, 0)), bag.getItems());
        assertEquals(0, dive.getCreatures().size());
    }

    @Test
    void aFullBagKeepsTheFishInTheWater() throws StorageFullException {
        Storage<Catch> bag = new Storage<>(1);
        bag.add(new Catch(FishSpecies.TUNA, 0));
        Dive dive = new Dive(bag, List.of(SeaCreature.create(FishSpecies.ANCHOVY, Dive.WIDTH / 2, 0)));
        assertThrows(StorageFullException.class, () -> dive.update(0, false, 0, 0));
        assertEquals(1, dive.getCreatures().size());
    }

    @Test
    void hookSinksStraightDownByItself() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, 1, false, 0, 0);
        assertEquals(Dive.SPEED, dive.getHookY(), 1);
        assertEquals(Dive.WIDTH / 2, dive.getHookX(), 0.01);
    }

    @Test
    void steeringTurnsTheHookGraduallyNotAtOnce() throws StorageFullException {
        Dive dive = emptyDive();
        dive.update(0.05, true, 0, 0);
        double turned = Math.abs(dive.getHeading() - Math.PI / 2);
        assertEquals(Dive.TURN_RATE * 0.05, turned, 1e-9);
    }

    @Test
    void steeringEventuallyPointsTheHookAtTheTarget() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, 1, false, 0, 0);
        run(dive, 4, true, 900, 600);
        assertTrue(dive.getHookX() > Dive.WIDTH / 2);
    }

    @Test
    void releasingKeepsTheHeadingAndSpeed() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, 0.5, true, 900, 100);
        double heading = dive.getHeading();
        run(dive, 0.5, false, 0, 0);
        assertEquals(heading, dive.getHeading(), 1e-9);
    }

    @Test
    void payingOutLineShortensTheLineLeft() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, 1, false, 0, 0);
        assertEquals(Dive.LINE_LENGTH - Dive.SPEED, dive.getLineLeft(), 1);
    }

    @Test
    void runningOutOfLineRetractsTheHook() throws StorageFullException {
        Dive dive = emptyDive();
        // Steer sideways in the open water so the floor is not reached first.
        run(dive, 3, true, 0, 200);
        run(dive, 60, true, Dive.WIDTH / 2, 300);
        assertTrue(dive.isRetracting() || dive.isFinished());
    }

    @Test
    void touchingTheFloorBrieflyOnlySlides() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, Dive.DEPTH / Dive.SPEED + 0.5, false, 0, 0);
        assertEquals(Dive.DEPTH, dive.getHookY(), 0.01);
        assertFalse(dive.isRetracting());
        assertTrue(dive.getFloorWarning() > 0);
        run(dive, 1.0, true, 0, 0);
        assertEquals(0, dive.getFloorWarning(), 1e-9);
    }

    @Test
    void restingOnTheFloorTooLongRetracts() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, Dive.DEPTH / Dive.SPEED + 6, false, 0, 0);
        assertTrue(dive.isRetracting() || dive.isFinished());
    }

    @Test
    void theSpeedStaysConstantWhileSteering() throws StorageFullException {
        Dive dive = emptyDive();
        dive.update(0.05, true, Dive.WIDTH / 2, 300);
        double x = dive.getHookX();
        double y = dive.getHookY();
        dive.update(0.05, true, Dive.WIDTH / 2, 300);
        assertEquals(Dive.SPEED * 0.05, Math.hypot(dive.getHookX() - x, dive.getHookY() - y), 1e-6);
    }

    @Test
    void deadZoneIgnoresATargetRightOnTheHook() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, 1, false, 0, 0);
        double heading = dive.getHeading();
        dive.update(0.05, true, dive.getHookX() + 10, dive.getHookY());
        assertEquals(heading, dive.getHeading(), 1e-9);
    }

    @Test
    void fishNeverSpawnWhereTheHookCannotReachThemWithoutTheFloor() {
        Dive dive = new Dive(new Storage<>(1), new Random(7));
        for (SeaCreature creature : dive.getCreatures()) {
            if (creature.getSpecies() == FishSpecies.OYSTER || creature instanceof Crustacean
                    || creature instanceof Flatfish) {
                continue; // these sit on the floor
            }
            assertTrue(creature.getY() + creature.getRadius() <= Dive.DEPTH - 50);
        }
    }

    @Test
    void retractingFollowsTheTrailBackToTheBoat() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, 2, false, 0, 0);
        run(dive, 1, true, 900, 460);
        dive.retract();
        run(dive, 0.1, false, 0, 0);
        assertTrue(dive.isRetracting());
        run(dive, 5, false, 0, 0);
        assertTrue(dive.isFinished());
        assertEquals(Dive.WIDTH / 2, dive.getHookX(), 0.5);
        assertEquals(0, dive.getHookY(), 0.5);
    }

    @Test
    void touchingTheTopLimitAfterDivingRetracts() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, 1.5, false, 0, 0);
        run(dive, 8, true, Dive.WIDTH / 2, -500);
        assertTrue(dive.isRetracting() || dive.isFinished());
    }

    @Test
    void theTopLimitIsIgnoredAtTheStart() throws StorageFullException {
        Dive dive = emptyDive();
        dive.update(0.01, false, 0, 0);
        assertFalse(dive.isRetracting());
    }

    @Test
    void theHookSlidesAlongTheSideWall() throws StorageFullException {
        Dive dive = emptyDive();
        run(dive, 1, false, 0, 0);
        run(dive, 8, true, -5000, 2000);
        assertEquals(0, dive.getHookX(), 0.01);
        assertTrue(dive.getHookY() > 400);
        assertFalse(dive.isRetracting());
    }

    @Test
    void spawnsFiveOfEverySpeciesSevenTriggerfishAndTwoSchoolsOfSix() {
        Dive dive = new Dive(new Storage<>(1), new Random(1));
        for (FishSpecies species : FishSpecies.values()) {
            long count = dive.getCreatures().stream()
                    .filter(creature -> creature.getSpecies() == species).count();
            boolean school = species.getTemperament() == TemperamentKind.SCHOOLING;
            int usual = species == FishSpecies.TRIGGERFISH ? 7 : 5; // 5 shallow, 2 deep
            assertEquals(school ? 12 : usual, count, species.getDisplayName());
        }
    }
}
