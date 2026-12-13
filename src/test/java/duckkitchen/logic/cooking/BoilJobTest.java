package duckkitchen.logic.cooking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.creature.FishSpecies;
import org.junit.jupiter.api.Test;

class BoilJobTest {

    /** A job brought as far as the stirring. */
    private static BoilJob atTheStove(FishSpecies fish) {
        BoilJob job = new BoilJob(fish, Soup.of(fish).get(0));
        if (job.getPhase() == BoilJob.Phase.CUT) {
            job.finishCut();
        }
        for (int i = 0; i < BoilJob.VEGETABLE_COUNT; i++) {
            job.finishCut();
        }
        while (job.getPhase() == BoilJob.Phase.POT_IN) {
            job.addPiece();
        }
        for (int i = 0; i < BoilJob.VEGETABLE_COUNT; i++) {
            job.addVegetable(i);
        }
        job.finishPour();
        for (int i = 0; i < BoilJob.SHAKES; i++) {
            job.addDose();
        }
        return job;
    }

    /** Stirs clockwise at an easy four radians a second. */
    private static void stirFor(BoilJob job, double radians) {
        for (double done = 0; done < radians; done += 0.2) {
            job.stir(0.2);
            job.simmer(0.05);
        }
    }

    @Test
    void goesThroughEveryStepInOrder() {
        BoilJob job = new BoilJob(FishSpecies.SALMON, Soup.MISO);
        assertEquals(BoilJob.Phase.CUT, job.getPhase());
        job.addDose();
        assertEquals(0, job.getShakes(), "too early for seasoning");
        job = atTheStove(FishSpecies.SALMON);
        assertEquals(BoilJob.Phase.SIMMER, job.getPhase());
        assertFalse(job.finishStir(), "not cooked yet");
        stirFor(job, 28);
        assertTrue(job.finishStir());
        assertTrue(job.isDone());
        assertEquals(3, job.stars());
    }

    @Test
    void evenAnOysterIsCutLooseFirst() {
        assertEquals(BoilJob.Phase.CUT, new BoilJob(FishSpecies.OYSTER, Soup.CREAM).getPhase());
    }

    @Test
    void theSameVegetableDoesNotCountTwice() {
        BoilJob job = new BoilJob(FishSpecies.OYSTER, Soup.CREAM);
        // the oyster first, then each vegetable
        for (int i = 0; i <= BoilJob.VEGETABLE_COUNT; i++) {
            job.finishCut();
        }
        while (job.getPhase() == BoilJob.Phase.POT_IN) {
            job.addPiece();
        }
        for (int i = 0; i < 9; i++) {
            job.addVegetable(0);
        }
        assertEquals(BoilJob.Phase.VEGETABLES, job.getPhase());
    }

    @Test
    void gojiBerriesArePreparedToo() {
        assertEquals(4, Soup.HERBAL.getIngredients().size());
        assertEquals(4, new BoilJob(FishSpecies.SEAHORSE, Soup.HERBAL).getChops().size());
    }

    @Test
    void stirringTooLongOvercooks() {
        BoilJob job = atTheStove(FishSpecies.EEL);
        stirFor(job, 39);
        assertEquals(1, job.getMistakes());
        assertTrue(job.getLevel() < 0.2, "the gauge starts again");
        assertEquals(2, job.stars());
    }

    @Test
    void theLadleOnlyCooksClockwise() {
        BoilJob job = atTheStove(FishSpecies.EEL);
        BoilJob.Stir last = BoilJob.Stir.FINE;
        for (int i = 0; i < 4; i++) {
            last = job.stir(-0.5);
        }
        assertEquals(BoilJob.Stir.WRONG_WAY, last);
        assertEquals(0, job.getLevel(), 1e-9);
        assertEquals(1, job.getMistakes());
    }

    @Test
    void racingTheLadleCostsAMistake() {
        BoilJob job = atTheStove(FishSpecies.EEL);
        for (int i = 0; i < 20; i++) {
            job.stir(0.6);
            job.simmer(0.02);
        }
        assertEquals(1, job.getMistakes());
    }

    @Test
    void restingTheLadleCostsOneMistake() {
        BoilJob job = atTheStove(FishSpecies.EEL);
        assertEquals(BoilJob.Stir.FINE, job.simmer(5), "not started yet");
        job.stir(0.2);
        assertEquals(BoilJob.Stir.FINE, job.simmer(1.1));
        assertEquals(BoilJob.Stir.STOPPED, job.simmer(0.2));
        assertEquals(BoilJob.Stir.FINE, job.simmer(3));
        assertEquals(1, job.getMistakes());
    }

    @Test
    void somethingPouredIsNotShaken() {
        BoilJob job = new BoilJob(FishSpecies.OYSTER, Soup.CREAM);
        // the oyster first, then each vegetable
        for (int i = 0; i <= BoilJob.VEGETABLE_COUNT; i++) {
            job.finishCut();
        }
        while (job.getPhase() == BoilJob.Phase.POT_IN) {
            job.addPiece();
        }
        for (int i = 0; i < BoilJob.VEGETABLE_COUNT; i++) {
            job.addVegetable(i);
        }
        job.addDose();
        assertEquals(0, job.getShakes());
        job.finishPour();
        assertEquals(BoilJob.Phase.SIMMER, job.getPhase());
    }
}
