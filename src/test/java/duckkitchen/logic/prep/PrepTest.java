package duckkitchen.logic.prep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.Flatfish;
import duckkitchen.logic.customer.Bar;
import duckkitchen.logic.customer.Customer;
import duckkitchen.logic.fishing.Catch;
import duckkitchen.logic.fishing.Solid;
import duckkitchen.logic.game.FishLog;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Preparing steps, tool gestures, prices and the fish log. */
class PrepTest {

    @Test
    void shellsAreNotScaled() {
        assertFalse(PrepStep.stepsFor(FishSpecies.OYSTER).contains(PrepStep.SCALE));
        assertTrue(PrepStep.stepsFor(FishSpecies.SALMON).contains(PrepStep.SCALE));
        for (FishSpecies species : FishSpecies.values()) {
            assertFalse(PrepStep.stepsFor(species).isEmpty(), species.getDisplayName());
        }
    }

    @Test
    void mistakesCostStars() {
        PrepJob job = new PrepJob(FishSpecies.SALMON);
        job.finish(PrepStep.SCALE, 0);
        job.finish(PrepStep.TRIM, 2);
        assertFalse(job.isFinished());
        job.finish(PrepStep.PICK, 1);
        assertTrue(job.isFinished());
        assertEquals(1, job.stars());
    }

    private static int starsAfter(FishSpecies species, int slips) {
        PrepJob job = new PrepJob(species);
        job.finish(PrepStep.TRIM, slips);
        return job.stars();
    }

    @Test
    void theStarRuleDependsOnTheSize() {
        assertEquals(2, starsAfter(FishSpecies.ANCHOVY, 1));
        assertEquals(1, starsAfter(FishSpecies.ANCHOVY, 2));
        assertEquals(3, starsAfter(FishSpecies.TUNA, 1));
        assertEquals(2, starsAfter(FishSpecies.TUNA, 3));
        assertEquals(1, starsAfter(FishSpecies.TUNA, 4));
        assertEquals(0, starsAfter(FishSpecies.ANCHOVY, 3));
        assertEquals(1, starsAfter(FishSpecies.TUNA, 5));
        assertEquals(0, starsAfter(FishSpecies.TUNA, 6));
        assertEquals(3, starsAfter(FishSpecies.EEL, 1));
        assertEquals(0, starsAfter(FishSpecies.EEL, 4));
    }

    @Test
    void aShellIsOpenedBeforeAnythingIsTakenOutOfIt() {
        PrepJob crab = new PrepJob(FishSpecies.BLUE_CRAB);
        assertTrue(crab.isBlocked(PrepStep.PICK));
        crab.finish(PrepStep.CUT, 0);
        assertFalse(crab.isBlocked(PrepStep.PICK));
        assertFalse(new PrepJob(FishSpecies.SALMON).isBlocked(PrepStep.PICK));
        assertFalse(crab.needs(PrepStep.TRIM), "legs and claws are eaten");
    }

    @Test
    void aRareLookIsWorthMore() {
        double usual = new PreparedFish(FishSpecies.TUNA, 2, 0).priceFactor();
        assertTrue(new PreparedFish(FishSpecies.TUNA, 2, 2).priceFactor() > usual);
    }

    @Test
    void eachToolHasItsGesture() {
        List<double[]> spot = List.of(new double[] {100, 100});
        SnipTask snip = new SnipTask(List.of(spot, List.of(new double[] {300, 300})));
        snip.press(300, 300);
        assertEquals(1, snip.getMistakes(), "the lines are snipped in order");
        snip.press(100, 100);
        snip.press(300, 300);
        assertTrue(snip.isDone());

        PullTask pull = new PullTask(spot, false);
        pull.press(100, 100);
        pull.drag(100 + PullTask.PULL, 100);
        assertEquals(1, pull.getMistakes(), "a yank snaps it");
        pull.press(100, 100);
        pull.drag(140, 100);
        pull.update(0.3);
        pull.drag(100 + PullTask.PULL, 100);
        assertTrue(pull.isDone());

        HoldTask hold = new HoldTask(spot);
        hold.press(100, 100);
        hold.update(3);
        assertEquals(1, hold.getMistakes());
        hold.press(100, 100);
        hold.update(1.6);
        hold.release();
        assertTrue(hold.isDone());
    }

    @Test
    void aFlatfishStartsOnItsRock() {
        Flatfish flat = new Flatfish(FishSpecies.FLOUNDER, 100, 900);
        flat.lieOn(new Solid(500, 600, 200, 40));
        assertTrue(flat.getX() >= 500 && flat.getX() <= 700);
        assertTrue(flat.getY() < 600);
    }

    @Test
    void theLogSurvivesSaving() {
        FishLog log = new FishLog();
        log.record(new Catch(FishSpecies.EEL, 0));
        log.record(new Catch(FishSpecies.EEL, 2));
        FishLog loaded = new FishLog();
        loaded.load(log.encode() + "NOT_A_FISH:1:1;junk");
        assertEquals(2, loaded.count(FishSpecies.EEL));
        assertTrue(loaded.hasSeen(FishSpecies.EEL, 2));
        assertFalse(loaded.hasSeen(FishSpecies.EEL, 1));
        assertEquals(1, loaded.speciesFound());
    }

    @Test
    void aCutNeedsTheKnifeAlongTheWholeLine() {
        List<double[]> line = new ArrayList<>();
        for (int y = 100; y <= 220; y += 12) {
            line.add(new double[] {300, y});
        }
        CutTask half = new CutTask(List.of(line));
        half.press(300, 100);
        half.drag(300, 150);
        assertFalse(half.isDone());
        half.drag(420, 150);
        assertEquals(1, half.getMistakes(), "wandering off a half cut line");

        CutTask whole = new CutTask(List.of(line));
        whole.press(300, 90);
        whole.drag(300, 230);
        assertTrue(whole.isDone());
        assertEquals(0, whole.getMistakes());
    }

    @Test
    void oneStrokeCutsOnlyOneOfTwoCloseLines() {
        List<double[]> top = new ArrayList<>();
        List<double[]> next = new ArrayList<>();
        for (int x = 100; x <= 220; x += 12) {
            top.add(new double[] {x, 100});
            next.add(new double[] {x, 125});
        }
        CutTask task = new CutTask(List.of(top, next));
        task.press(90, 100);
        task.drag(230, 100);
        assertTrue(task.isCut(0));
        assertFalse(task.isCut(1), "the second line lies inside the knife's reach but was not drawn along");
        assertEquals(0, task.getMistakes());
    }

    @Test
    void aWormCanOnlyBeGrabbedWhileItIsOut() {
        PullTask worms = new PullTask(List.of(new double[] {0, 0}), true);
        worms.update(2);
        worms.press(0, 0);
        assertEquals(1, worms.getMistakes(), "it was hiding");
        worms.update(1.2);
        worms.press(0, 0);
        assertEquals(1, worms.getMistakes());
        assertTrue(worms.getHeld() != null);
    }

    @Test
    void eachVisitHasOneOfThreeThingsToSay() {
        Bar bar = new Bar(1, new Random(1));
        Set<Integer> heard = new HashSet<>();
        for (int visit = 1; visit <= 60; visit++) {
            bar.update(visit * 50);
            Customer customer = bar.getCustomer(0);
            assertEquals(customer.talk(), bar.getCustomer(0).talk(), "the same until they leave");
            heard.add(customer.talk());
            bar.leave(0);
        }
        assertEquals(Set.of(0, 1, 2), heard);
    }

    @Test
    void biggerFishHaveMoreWorms() {
        assertEquals(0, PrepStep.picksFor(FishSpecies.SARDINE));
        assertEquals(2, PrepStep.picksFor(FishSpecies.TUNA));
        assertEquals(3, PrepStep.picksFor(FishSpecies.SALMON));
        assertEquals(4, PrepStep.picksFor(FishSpecies.SUNFISH));
        for (FishSpecies species : FishSpecies.values()) {
            assertEquals(PrepStep.stepsFor(species).contains(PrepStep.PICK),
                    PrepStep.picksFor(species) > 0, species.getDisplayName());
        }
    }

}
