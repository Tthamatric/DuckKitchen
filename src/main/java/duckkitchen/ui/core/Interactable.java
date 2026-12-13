package duckkitchen.ui.core;

/** Something on the dock the duck can walk up to and use with E. */
public interface Interactable {

    /** @return horizontal position of the object */
    double x();

    /** @return text that tells the player what E will do */
    String prompt();

    /** Does the action. */
    void interact();
}
