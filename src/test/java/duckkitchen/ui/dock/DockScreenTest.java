package duckkitchen.ui.dock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DockScreenTest {

    @Test
    void duckWalksFromTheDeckToThePierWithoutJumps() {
        double last = DockScreen.duckFloor(110);
        assertEquals(399, last);
        for (int x = 111; x <= 600; x++) {
            double floor = DockScreen.duckFloor(x);
            assertTrue(Math.abs(floor - last) < 3, "jump at " + x);
            last = floor;
        }
        assertEquals(430, last);
    }
}
