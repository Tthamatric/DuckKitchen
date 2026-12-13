package duckkitchen.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StorageTest {

    @Test
    void refusesItemsWhenFull() throws StorageFullException {
        Storage<String> storage = new Storage<>(1);
        storage.add("a");
        assertTrue(storage.isFull());
        assertThrows(StorageFullException.class, () -> storage.add("b"));
        assertEquals(1, storage.size());
    }

    @Test
    void removeFreesSpace() throws StorageFullException {
        Storage<String> storage = new Storage<>(1);
        storage.add("a");
        assertTrue(storage.remove("a"));
        assertFalse(storage.isFull());
        assertFalse(storage.remove("a"));
    }

    @Test
    void itemsCannotBeChangedFromOutside() {
        Storage<String> storage = new Storage<>(1);
        assertThrows(UnsupportedOperationException.class, () -> storage.getItems().add("x"));
    }
}
