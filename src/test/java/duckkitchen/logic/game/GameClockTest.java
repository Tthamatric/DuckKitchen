package duckkitchen.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class GameClockTest {

    @Test
    void startsOnDayOneInTheMorning() {
        GameClock clock = new GameClock();
        assertEquals(1, clock.getDay());
        assertEquals(GameClock.Phase.MORNING, clock.getPhase());
    }

    @Test
    void changesPhaseEveryMinuteAndAHalf() {
        GameClock clock = new GameClock();
        clock.advance(90);
        assertEquals(GameClock.Phase.NOON, clock.getPhase());
        clock.advance(90);
        assertEquals(GameClock.Phase.EVENING, clock.getPhase());
        clock.advance(90);
        assertEquals(GameClock.Phase.NIGHT, clock.getPhase());
    }

    @Test
    void startsANewDayAfterSixMinutes() {
        GameClock clock = new GameClock();
        clock.advance(360);
        assertEquals(2, clock.getDay());
        assertEquals(GameClock.Phase.MORNING, clock.getPhase());
    }

    @Test
    void rejectsNegativeTime() {
        assertThrows(IllegalArgumentException.class, () -> new GameClock().advance(-1));
    }
}
