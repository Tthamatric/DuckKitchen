package duckkitchen.ui.kitchen;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GojiPickTest {

    @Test
    void doneOnlyWhenEveryBerryIsPickedAndInTheDish() {
        GojiPick pick = new GojiPick();
        assertFalse(pick.press(10, 10));
        for (int i = 0; i < GojiPick.BERRIES.length; i++) {
            assertFalse(pick.tick(2));
            assertTrue(pick.press(GojiPick.BERRIES[i][0], GojiPick.BERRIES[i][1]));
            assertFalse(pick.press(GojiPick.BERRIES[i][0], GojiPick.BERRIES[i][1]));
        }
        assertFalse(pick.tick(0.5));
        assertTrue(pick.tick(0.5));
    }
}
