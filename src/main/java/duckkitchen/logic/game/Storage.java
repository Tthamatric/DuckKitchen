package duckkitchen.logic.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A container with limited space, used for the fish bag, the prepared fish and the finished dishes.
 *
 * @param <T> what is stored
 */
public class Storage<T> {

    private final List<T> items = new ArrayList<>();
    private int capacity;

    /** @param capacity maximum number of items */
    public Storage(int capacity) {
        this.capacity = capacity;
    }

    /** @param capacity new maximum number of items */
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    /**
     * @param item item to store
     * @throws StorageFullException if there is no room
     */
    public void add(T item) throws StorageFullException {
        if (isFull()) {
            throw new StorageFullException(capacity);
        }
        items.add(item);
    }

    /**
     * @param item item to take out
     * @return true if it was there
     */
    public boolean remove(T item) {
        return items.remove(item);
    }

    /** @return a read-only view of the stored items, oldest first */
    public List<T> getItems() {
        return Collections.unmodifiableList(items);
    }

    /** @return number of stored items */
    public int size() {
        return items.size();
    }

    /** @return maximum number of items */
    public int getCapacity() {
        return capacity;
    }

    /** @return true when nothing more fits */
    public boolean isFull() {
        return items.size() >= capacity;
    }
}
