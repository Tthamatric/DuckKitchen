package duckkitchen.ui.art;

import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/** The map is painted on a background thread while the screen paints too: brushes must not collide. */
class BrushThreadTest {

    @Test
    void twoThreadsCanPaintAtOnce() throws InterruptedException {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread[] painters = {painter(96, 76, failure), painter(20, 12, failure)};
        for (Thread painter : painters) {
            painter.start();
        }
        for (Thread painter : painters) {
            painter.join();
        }
        assertNull(failure.get());
    }

    private static Thread painter(int wide, int high, AtomicReference<Throwable> failure) {
        return new Thread(() -> {
            try {
                for (int i = 0; i < 3000; i++) {
                    CellGrid grid = new CellGrid(wide, high);
                    GearArt.slab3(grid, "#9a5c38", 1, 1, wide - 1, 1, wide - 1, high - 1, 1, high - 1);
                    GearArt.grain3(grid, true);
                }
            } catch (Throwable e) {
                failure.compareAndSet(null, e);
            }
        });
    }
}
