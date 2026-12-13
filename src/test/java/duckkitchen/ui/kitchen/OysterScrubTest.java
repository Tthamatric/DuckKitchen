package duckkitchen.ui.kitchen;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OysterScrubTest {

    @Test
    void cleanOnlyAfterTheBrushWorkedOverEveryPatch() {
        OysterScrub scrub = new OysterScrub();
        assertFalse(scrub.isClean());
        for (double[] mud : OysterScrub.MUD) {
            scrub.press(mud[0] - 30, mud[1]);
            assertFalse(scrub.isClean());
            for (int i = 0; i < 12; i++) {
                scrub.drag(mud[0] + 30, mud[1]);
                scrub.drag(mud[0] - 30, mud[1]);
            }
        }
        assertTrue(scrub.isClean());
    }

    @Test
    void aBrushAwayFromTheMudCleansNothing() {
        OysterScrub scrub = new OysterScrub();
        scrub.press(5, 5);
        for (int i = 0; i < 50; i++) {
            scrub.drag(5 + i % 2 * 40, 5);
        }
        assertFalse(scrub.isClean());
    }
}
