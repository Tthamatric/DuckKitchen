package duckkitchen.logic.fishing;

/**
 * A plant growing on a rock, where shy creatures hide.
 *
 * @param rock the rock it grows on
 * @param x horizontal position of its root
 */
public record Plant(Solid rock, double x) {

    /** @return depth of its root, the top of the rock */
    public double y() {
        return rock.y();
    }
}
