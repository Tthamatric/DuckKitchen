package duckkitchen.logic.prep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DragTaskTest {

    @Test
    void coveringEveryCellSlowlyIsPerfect() {
        DragTask task = new DragTask(2);
        task.drag(new int[] {0}, 100, 0.1);
        assertFalse(task.isDone());
        task.drag(new int[] {0, 1}, 100, 0.1);
        assertTrue(task.isDone());
        assertTrue(task.isPerfect());
        assertEquals(1, task.getProgress());
    }

    @Test
    void notDoneWhileACellIsLeft() {
        DragTask task = new DragTask(20);
        task.drag(java.util.stream.IntStream.range(0, 19).toArray(), 100, 0.1);
        assertFalse(task.isDone());
        task.drag(new int[] {19}, 100, 0.1);
        assertTrue(task.isDone());
    }

    @Test
    void draggingTooFastDamagesOncePerCooldown() {
        DragTask task = new DragTask(5);
        task.drag(new int[] {0}, DragTask.MAX_SPEED + 1, 0.01);
        task.drag(new int[] {1}, DragTask.MAX_SPEED + 1, 0.01);
        assertEquals(1, task.getDamage());
        assertFalse(task.isPerfect());
    }

    @Test
    void fastMovesAwayFromTheFoodDoNoHarm() {
        DragTask task = new DragTask(1);
        task.drag(new int[0], 99999, 0.01);
        assertTrue(task.isPerfect());
    }

    @Test
    void needsAtLeastOneCell() {
        assertThrows(IllegalArgumentException.class, () -> new DragTask(0));
    }
}
