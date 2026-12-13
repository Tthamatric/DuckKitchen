package duckkitchen.logic.cooking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.creature.FishSpecies;
import java.util.List;
import org.junit.jupiter.api.Test;

class SashimiJobTest {

    @Test
    void thePlateIsMadeInOrder() {
        SashimiJob job = new SashimiJob(List.of(FishSpecies.SALMON));
        assertEquals(SashimiJob.Phase.CUT, job.getPhase());
        assertFalse(job.place(0, SashimiJob.PLATE_X, SashimiJob.PLATE_Y));
        job.finishCut();
        assertEquals(5, job.getWaiting().size());
        assertFalse(job.place(0, 0, 0), "off the plate");
        while (!job.getWaiting().isEmpty()) {
            assertTrue(job.place(0, SashimiJob.PLATE_X, SashimiJob.PLATE_Y));
        }
        assertTrue(job.addWasabi(300, 320));
        assertEquals(300, job.getWasabiX());
        job.finishSauce();
        assertEquals(SashimiJob.Phase.DONE, job.getPhase());
        assertEquals(3, job.stars());
    }

    @Test
    void shellsAndJellyfishSkipTheKnife() {
        assertEquals(SashimiJob.Phase.ARRANGE,
                new SashimiJob(List.of(FishSpecies.OYSTER)).getPhase());
        SashimiJob mixed = new SashimiJob(List.of(FishSpecies.TUNA, FishSpecies.SEA_URCHIN));
        assertEquals(FishSpecies.TUNA, mixed.cutting());
        mixed.finishCut();
        assertEquals(6, mixed.getWaiting().size());
    }

    @Test
    void everyRawDishHasTheCondimentThatSuitsIt() {
        assertEquals(Condiment.SOY, Condiment.of(FishSpecies.TUNA));
        assertEquals(Condiment.SEAFOOD, Condiment.of(FishSpecies.SQUID));
        assertEquals(Condiment.PONZU, Condiment.of(FishSpecies.FLOUNDER));
        assertEquals(Condiment.LEMON,
                new SashimiJob(List.of(FishSpecies.OYSTER)).getCondiment());
    }

    @Test
    void wasabiGoesOnlyWithSoyFishAndNeverOnTheFish() {
        SashimiJob squid = new SashimiJob(List.of(FishSpecies.SQUID));
        squid.finishCut();
        while (!squid.getWaiting().isEmpty()) {
            squid.place(0, SashimiJob.PLATE_X, SashimiJob.PLATE_Y);
        }
        assertEquals(SashimiJob.Phase.SAUCE, squid.getPhase());
        SashimiJob tuna = new SashimiJob(List.of(FishSpecies.TUNA));
        tuna.finishCut();
        while (!tuna.getWaiting().isEmpty()) {
            tuna.place(0, SashimiJob.PLATE_X, SashimiJob.PLATE_Y);
        }
        assertFalse(tuna.addWasabi(SashimiJob.PLATE_X, SashimiJob.PLATE_Y));
        assertTrue(tuna.addWasabi(SashimiJob.PLATE_X + 150, SashimiJob.PLATE_Y));
    }

    @Test
    void slipsCostStars() {
        SashimiJob job = new SashimiJob(List.of(FishSpecies.TUNA));
        job.addMistakes(1);
        assertEquals(2, job.stars());
        job.addMistakes(2);
        assertEquals(1, job.stars());
    }

    @Test
    void lemonIsLaidOnThePlateNotOnTheFish() {
        SashimiJob job = new SashimiJob(java.util.List.of(duckkitchen.logic.creature.FishSpecies.OYSTER));
        while (!job.getWaiting().isEmpty()) {
            job.place(0, SashimiJob.PLATE_X, SashimiJob.PLATE_Y);
        }
        assertTrue(job.laysLemon());
        assertFalse(job.addLemon(SashimiJob.PLATE_X, SashimiJob.PLATE_Y), "on the oysters");
        assertTrue(job.addLemon(SashimiJob.PLATE_X, SashimiJob.PLATE_Y - 100));
        assertTrue(job.isDone());
    }
}
