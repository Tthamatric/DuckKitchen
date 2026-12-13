package duckkitchen.logic.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.cooking.CookMethod;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishSpecies;
import org.junit.jupiter.api.Test;

class OrderTest {

    private final Order order =
            new Order(new Recipe(FishSpecies.TUNA, CookMethod.SASHIMI));

    @Test
    void expiresOnlyAfterBeingAccepted() {
        assertFalse(order.isExpired(10_000));
        order.accept(0);
        assertTrue(order.isExpired(361));
    }

    @Test
    void acceptingTwiceKeepsTheFirstTime() {
        order.accept(0);
        order.accept(300);
        assertEquals(0, order.getAcceptedAt());
    }
}
