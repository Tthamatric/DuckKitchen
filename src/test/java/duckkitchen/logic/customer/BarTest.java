package duckkitchen.logic.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.fishing.Gear;
import duckkitchen.logic.fishing.Upgrade;
import duckkitchen.logic.game.GameClock;
import java.util.Random;
import org.junit.jupiter.api.Test;

class BarTest {

    @Test
    void seatsOneCustomerAtATimeWithoutRepeats() {
        Bar bar = new Bar(3, new Random(1));
        bar.update(1);
        assertNotNull(bar.getCustomer(0));
        assertNull(bar.getCustomer(1));
        bar.update(1 + Bar.LONGEST_GAP);
        assertNotEquals(bar.getCustomer(0).kind(), bar.getCustomer(1).kind());
        assertEquals(3, bar.getSeatCount());
    }

    @Test
    void impatientCustomerLeaves() {
        Bar bar = new Bar(1, new Random(1));
        bar.update(1);
        Customer first = bar.getCustomer(0);
        first.order().accept(1);
        bar.update(400);
        assertNotEquals(first, bar.getCustomer(0));
    }

    @Test
    void aLeftChairStaysEmptyForAWhile() {
        Bar bar = new Bar(1, new Random(1));
        bar.update(1);
        bar.update(100);
        bar.leave(0);
        bar.update(99 + Bar.SHORTEST_GAP);
        assertNull(bar.getCustomer(0));
        bar.update(100 + Bar.LONGEST_GAP);
        assertNotNull(bar.getCustomer(0));
    }

    @Test
    void aFishWithOneDishIsStillOrdered() {
        Gear longLine = new Gear();
        for (int i = 1; i < Upgrade.CABLE.getMaxLevel(); i++) {
            longLine.raise(Upgrade.CABLE);
        }
        Random random = new Random(3);
        int jellyfish = 0;
        for (int i = 0; i < 4000; i++) {
            Bar bar = new Bar(1, random, longLine);
            bar.update(8 * GameClock.DAY_SECONDS + 1);
            if (bar.getCustomer(0).order().getRecipe().species() == FishSpecies.JELLYFISH) {
                jellyfish++;
            }
        }
        assertTrue(jellyfish > 4000 * 0.02, "jellyfish orders: " + jellyfish);
    }

    @Test
    void leaveEmptiesTheSeat() {
        Bar bar = new Bar(1, new Random(1));
        bar.update(1);
        bar.leave(0);
        assertNull(bar.getCustomer(0));
    }
}
