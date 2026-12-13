package duckkitchen.logic.customer;

/**
 * One visit by one animal.
 *
 * @param kind which animal
 * @param look which of its looks it has this time, 0 to {@value #LOOKS} - 1
 * @param order what it wants
 * @param talk which of its stories it tells this visit, 0 to {@value #TALKS} - 1
 */
public record Customer(CustomerKind kind, int look, Order order, int talk) {

    /** How many looks each kind of customer has. */
    public static final int LOOKS = 3;

    /** How many things each kind of customer has to say. */
    public static final int TALKS = 3;
}
