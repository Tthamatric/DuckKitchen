package duckkitchen.logic.game;

/** Thrown when something is added to a container that has no room left. */
public class StorageFullException extends Exception {

    private static final long serialVersionUID = 1L;

    /** @param capacity size of the full container */
    public StorageFullException(int capacity) {
        super("Storage is full (" + capacity + ")");
    }
}
