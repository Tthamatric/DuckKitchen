package duckkitchen.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.cooking.Dish;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.customer.Customer;
import duckkitchen.logic.customer.CustomerKind;
import duckkitchen.logic.customer.Order;
import duckkitchen.logic.fishing.Catch;
import duckkitchen.logic.prep.PreparedFish;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameSaveTest {

    @Test
    void savedGameComesBackWithNameMoneyAndTime(@TempDir Path dir) throws IOException {
        GameState state = new GameState(new Random(1));
        state.setShopName("SALTY DUCK");
        state.restore(120, 400);
        Path file = dir.resolve("deep/save.properties");
        GameSave.of(state, 0.3, 0.6, "WRECK_BAY", "th").write(file);

        GameSave read = GameSave.read(file).orElseThrow();
        GameState fresh = new GameState(new Random(2));
        read.applyTo(fresh);

        assertEquals("SALTY DUCK", fresh.getShopName());
        assertEquals(120, fresh.getMoney());
        assertEquals(400, fresh.getClock().getElapsedSeconds(), 0.001);
        assertEquals(0.3, read.musicVolume(), 0.001);
        assertEquals("WRECK_BAY", read.place());
    }

    @Test
    void aSpellOfSnowSurvivesSavingAndLoading(@TempDir Path dir) throws IOException {
        GameState state = new GameState(new Random(1));
        state.setShopName("SNOWY");
        state.restore(0, 3 * GameClock.DAY_SECONDS);
        state.getWeather().restoreSnow(3 * GameClock.DAY_SECONDS, 1);
        Path file = dir.resolve("snow");
        GameSave.of(state, 0.5, 0.5, "WRECK_BAY", "en").write(file);

        GameState fresh = new GameState(new Random(2));
        GameSave.read(file).orElseThrow().applyTo(fresh);
        assertTrue(fresh.getWeather().isSnowing());
        fresh.update(GameClock.DAY_SECONDS);
        assertTrue(fresh.getWeather().isSnowing(), "the second day of the spell");
    }

    @Test
    void fishPlatesAndCustomersSurviveSavingAndLoading(@TempDir Path dir)
            throws IOException, StorageFullException {
        GameState state = new GameState(new Random(1));
        state.setShopName("FULL HOUSE");
        state.restore(0, 400);
        state.getBag().add(new Catch(FishSpecies.SARDINE, 1));
        state.getPreparedFish().add(new PreparedFish(FishSpecies.SALMON, 3, 2));
        state.getDishes().add(new Dish(Recipe.MENU.get(0), true, 45, 3));
        Order order = new Order(Recipe.MENU.get(0));
        order.accept(390);
        state.getBar().restore(Map.of(
                0, new Customer(CustomerKind.CAT, 1, order, 2),
                2, new Customer(CustomerKind.FROG, 0, new Order(Recipe.MENU.get(1)), 0)));
        Path file = dir.resolve("stock");
        GameSave.of(state, 0.5, 0.5, "WRECK_BAY", "en").write(file);

        GameState fresh = new GameState(new Random(2));
        GameSave.read(file).orElseThrow().applyTo(fresh);

        assertEquals(state.getBag().getItems(), fresh.getBag().getItems());
        assertEquals(state.getPreparedFish().getItems(), fresh.getPreparedFish().getItems());
        assertEquals(state.getDishes().getItems(), fresh.getDishes().getItems());
        Customer cat = fresh.getBar().getCustomer(0);
        assertEquals(CustomerKind.CAT, cat.kind());
        assertEquals(Recipe.MENU.get(0), cat.order().getRecipe());
        assertEquals(390, cat.order().getAcceptedAt(), 0.001);
        assertNull(fresh.getBar().getCustomer(1));
        assertFalse(fresh.getBar().getCustomer(2).order().isAccepted());
    }

    @Test
    void missingOrDamagedFileGivesNoSave(@TempDir Path dir) throws IOException {
        assertEquals(Optional.empty(), GameSave.read(dir.resolve("none")));
        Path bad = dir.resolve("bad");
        Files.writeString(bad, "shopName=X\nmoney=abc\n");
        assertTrue(GameSave.read(bad).isEmpty());
        Path unnamed = dir.resolve("unnamed");
        Files.writeString(unnamed, "money=5\n");
        assertTrue(GameSave.read(unnamed).isEmpty());
    }

    @Test
    void volumesAreKeptInRange(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("v");
        Files.writeString(file, "shopName=A\nmusicVolume=7\nsfxVolume=-2\n");
        GameSave read = GameSave.read(file).orElseThrow();
        assertEquals(1, read.musicVolume(), 0.001);
        assertEquals(0, read.sfxVolume(), 0.001);
    }
}
