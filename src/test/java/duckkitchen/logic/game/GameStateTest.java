package duckkitchen.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.cooking.CookMethod;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.customer.Order;
import duckkitchen.logic.prep.PreparedFish;
import java.util.Random;
import org.junit.jupiter.api.Test;

class GameStateTest {

    private final GameState state = new GameState(new Random(1));

    private static final Recipe SARDINE = new Recipe(FishSpecies.SARDINE, CookMethod.SASHIMI);

    private void stock(Recipe recipe, boolean perfect) throws StorageFullException {
        state.getPreparedFish().add(new PreparedFish(recipe.species(), perfect));
    }

    @Test
    void cookingUsesTheFishThatWasOrderedAndNoOther() throws Exception {
        state.getPreparedFish().add(new PreparedFish(FishSpecies.ANCHOVY, true));
        assertThrows(MissingFishException.class, () -> state.cook(SARDINE, 3));
        stock(SARDINE, true);
        state.cook(SARDINE, 3);
        assertEquals(FishSpecies.ANCHOVY, state.getPreparedFish().getItems().get(0).species());
        assertTrue(state.getDishes().getItems().get(0).perfect());
    }

    @Test
    void cookingWithoutFishFails() {
        assertThrows(MissingFishException.class, () -> state.cook(SARDINE, 3));
    }

    @Test
    void takenOrdersWaitUntilTheirPlateIsMade() throws Exception {
        state.update(1);
        Order order = state.getBar().getCustomer(0).order();
        assertTrue(state.pendingSeats().isEmpty(), "not taken yet");
        order.accept(1);
        assertEquals(java.util.List.of(0), state.pendingSeats());
        stock(order.getRecipe(), true);
        state.cook(order.getRecipe(), 3);
        assertTrue(state.pendingSeats().isEmpty());
    }

    @Test
    void aPlateNobodyWaitsForIsCleared() throws Exception {
        state.update(1);
        Order order = state.getBar().getCustomer(0).order();
        stock(order.getRecipe(), true);
        state.cook(order.getRecipe(), 3);
        state.update(1);
        assertEquals(1, state.getDishes().size(), "its customer is still there");
        state.getBar().leave(0);
        state.update(1);
        assertEquals(0, state.getDishes().size());
    }

    @Test
    void servingTheRightDishEarnsMoneyAndFreesTheSeat() throws Exception {
        state.update(1);
        Order order = state.getBar().getCustomer(0).order();
        stock(order.getRecipe(), false);
        state.cook(order.getRecipe(), 3);
        int worth = state.getDishes().getItems().get(0).value();

        assertEquals(0, state.serve(0), "order not accepted yet");
        order.accept(state.getClock().getElapsedSeconds());

        assertEquals(worth, state.serve(0));
        assertEquals(worth, state.getMoney());
        assertEquals(null, state.getBar().getCustomer(0));
        assertEquals(0, state.getDishes().size());
    }

    @Test
    void emptySeatCannotBeServed() {
        assertEquals(0, state.serve(2));
    }
}
