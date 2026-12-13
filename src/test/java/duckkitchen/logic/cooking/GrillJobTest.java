package duckkitchen.logic.cooking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.creature.FishSpecies;
import org.junit.jupiter.api.Test;

class GrillJobTest {

    /** Cuts and chops everything, then stops the marker dead on the green every time. */
    private static GrillJob grilled(FishSpecies species) {
        GrillJob job = new GrillJob(species);
        while (job.getPhase() == GrillJob.Phase.CUT || job.getPhase() == GrillJob.Phase.CHOP) {
            job.finishCut();
        }
        while (job.getPhase() == GrillJob.Phase.GRILL) {
            job.stop(0.5, 0.5);
        }
        return job;
    }

    @Test
    void everyGrilledFishHasAPlateThatStartsWithItsVesselAndHasTheFish() {
        for (FishSpecies species : FishSpecies.values()) {
            if (CookMethod.GRILL.suits(species)) {
                GrillPlan plan = GrillPlan.of(species);
                assertEquals(GrillPlan.Kind.VESSEL, plan.layers().get(0).kind(), species.name());
                assertTrue(plan.layers().stream().anyMatch(layer -> layer.kind() == GrillPlan.Kind.FISH),
                        species.name());
            }
        }
    }

    @Test
    void theGrillIsOneStopForEachSideOfEachPiece() {
        assertEquals(6, GrillPlan.of(FishSpecies.TUNA).presses());
        assertEquals(4, GrillPlan.of(FishSpecies.SALMON).presses(), "one big piece is turned twice as often");
        assertEquals(grilled(FishSpecies.TUNA).getStopCount(), grilled(FishSpecies.TUNA).getStopped());
    }

    @Test
    void theMarkerGetsFasterWithEveryStop() {
        GrillJob job = new GrillJob(FishSpecies.SARDINE);
        double first = job.speed();
        job.finishCut();
        job.stop(0.5, 0.5);
        assertEquals(first + GrillJob.FASTER, job.speed(), 1e-9);
    }

    @Test
    void theGreenIsPerfectNearIsHalfASlipAndFarIsASlip() {
        GrillJob job = new GrillJob(FishSpecies.TUNA);
        while (job.getPhase() != GrillJob.Phase.GRILL) {
            job.finishCut();
        }
        assertEquals(GrillJob.Verdict.PERFECT, job.stop(0.5, 0.5));
        assertEquals(GrillJob.Verdict.RAW, job.stop(0.1, 0.5));
        assertEquals(1, job.getMistakes());
        assertEquals(GrillJob.Verdict.BURNT, job.stop(0.9, 0.5));
        assertEquals(2, job.getMistakes());
        assertEquals(GrillJob.Verdict.GOOD, job.stop(0.5 + GrillJob.GREEN + 0.01, 0.5));
        assertEquals(GrillJob.Verdict.GOOD, job.stop(0.5 - GrillJob.GREEN - 0.01, 0.5));
        assertEquals(3, job.getMistakes(), "two near misses add up to one slip");
    }

    @Test
    void thePlateGoesOnInOrderAndAWrongOneCostsAMistake() {
        GrillJob job = grilled(FishSpecies.SARDINE);
        assertEquals(GrillJob.Phase.ASSEMBLE, job.getPhase());
        assertFalse(job.place(1));
        assertEquals(1, job.getMistakes());
        for (int layer = 0; layer < job.getPlan().layers().size(); layer++) {
            assertTrue(job.place(layer));
        }
        assertTrue(job.isDone());
    }

    @Test
    void aStopOutsideTheGrillingStepChangesNothing() {
        GrillJob job = new GrillJob(FishSpecies.EEL);
        assertEquals(GrillJob.Phase.CUT, job.getPhase());
        job.stop(0.9, 0.1);
        assertEquals(0, job.getStopped());
        assertEquals(0, job.getMistakes());
    }
}
