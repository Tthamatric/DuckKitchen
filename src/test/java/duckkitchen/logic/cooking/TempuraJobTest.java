package duckkitchen.logic.cooking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.creature.FishSpecies;
import org.junit.jupiter.api.Test;

class TempuraJobTest {

    private static TempuraJob atBatter() {
        TempuraJob job = new TempuraJob();
        job.finishCut();
        for (int i = 0; i < TempuraJob.PIECES; i++) {
            job.flour(i);
            job.flour(i);
        }
        job.pour(1);
        return job;
    }

    private static void fryBothSides(TempuraJob job, int piece, double first, double second) {
        job.drop(piece, !job.isChips(piece));
        job.fry(first);
        job.flip(piece);
        job.fry(second);
        job.lift(piece);
    }

    @Test
    void goldenOnBothSidesIsPerfect() {
        TempuraJob job = atBatter();
        job.stir(7 * Math.PI);
        assertTrue(job.finishStir());
        for (int i = 0; i < TempuraJob.PIECES; i++) {
            fryBothSides(job, i, 6, 6);
        }
        assertEquals(TempuraJob.Phase.SPRINKLE, job.getPhase());
        for (int i = 0; i < TempuraJob.SHAKES; i++) {
            job.sprinkle();
        }
        assertEquals(TempuraJob.Phase.SAUCE, job.getPhase());
        job.finishSauce();
        assertTrue(job.isDone());
        assertEquals(3, job.stars());
    }

    @Test
    void rawOrBurntSidesCostOneMistakeAPiece() {
        TempuraJob job = atBatter();
        job.stir(7 * Math.PI);
        job.finishStir();
        fryBothSides(job, 0, 1, 1);
        fryBothSides(job, 1, 20, 6);
        assertEquals(2, job.getMistakes());
    }

    @Test
    void aPieceHeldOutOfTheOilStopsCooking() {
        TempuraJob job = atBatter();
        job.stir(7 * Math.PI);
        job.finishStir();
        job.drop(0, true);
        job.fry(6);
        job.pickUp(0);
        job.fry(20);
        job.putBack(0);
        assertEquals(TempuraJob.Doneness.GOLD, job.getDoneness(0, 0));
    }

    @Test
    void stirringTooLongCostsAMistakeAndMovesOn() {
        TempuraJob job = atBatter();
        assertFalse(job.finishStir());
        assertFalse(job.stir(9 * Math.PI));
        assertEquals(1, job.getMistakes());
        assertEquals(TempuraJob.Phase.FRY, job.getPhase());
    }

    /** A dish brought from the board as far as the frying pan. */
    private static TempuraJob atPan(FishSpecies fish) {
        TempuraJob job = new TempuraJob(fish);
        while (job.getPhase() == TempuraJob.Phase.CUT || job.getPhase() == TempuraJob.Phase.CHOP) {
            job.finishCut();
        }
        for (int i = 0; job.getPhase() == TempuraJob.Phase.FLOUR; i++) {
            job.flour(i);
            job.flour(i);
        }
        job.pour(1);
        job.stir(7 * Math.PI);
        job.finishStir();
        return job;
    }

    @Test
    void aBurgerIsPutTogetherInOrderAfterFrying() {
        TempuraJob job = atPan(FishSpecies.SWORDFISH);
        for (int i = 0; i < job.getPieceCount(); i++) {
            fryBothSides(job, i, 6, 6);
        }
        assertEquals(TempuraJob.Phase.ASSEMBLE, job.getPhase());
        assertFalse(job.place("Top bun"));
        assertEquals(1, job.getMistakes());
        for (String topping : job.getToppings()) {
            assertTrue(job.place(topping));
        }
        assertEquals(TempuraJob.Phase.DONE, job.getPhase());
    }

    @Test
    void theBoardComesBeforeTheFlour() {
        TempuraJob job = new TempuraJob(FishSpecies.SWORDFISH);
        job.finishCut();
        for (Ingredient side : job.getPlan().sides()) {
            assertEquals(TempuraJob.Phase.CHOP, job.getPhase(), side.getDisplayName());
            job.finishCut();
        }
        assertEquals(TempuraJob.Phase.FLOUR, job.getPhase());
    }

    @Test
    void aWholeSeaBassIsFriedBesideItsChips() {
        TempuraJob job = atPan(FishSpecies.SEA_BASS);
        assertEquals(2, job.getPieceCount());
        assertTrue(job.isChips(1));
        assertEquals(TempuraJob.Phase.FRY, job.getPhase());
        fryBothSides(job, 0, 6, 6);
        fryBothSides(job, 1, 6, 6);
        assertEquals(TempuraJob.Phase.ASSEMBLE, job.getPhase());
    }

    @Test
    void takoyakiCookOnceTheHoleIsFilled() {
        TempuraJob job = atPan(FishSpecies.OCTOPUS);
        job.drop(0, true);
        assertFalse(job.isFrying(0), "nothing to drop into a takoyaki pan");
        job.fill(0);
        job.fill(0);
        assertFalse(job.isFrying(0));
        job.fill(0);
        assertTrue(job.isFrying(0));
    }

    @Test
    void fishGoesInBatteredAndChipsGoInBare() {
        TempuraJob job = atPan(FishSpecies.SEA_BASS);
        assertFalse(job.drop(0, false), "the fish was not dipped");
        assertFalse(job.drop(1, true), "the chips were");
        assertEquals(2, job.getMistakes());
        assertTrue(job.isFrying(0) && job.isFrying(1));
    }

    @Test
    void nothingIsChoppedForPlainTempura() {
        assertTrue(new TempuraJob(FishSpecies.SQUID).getChops().isEmpty());
    }
}
