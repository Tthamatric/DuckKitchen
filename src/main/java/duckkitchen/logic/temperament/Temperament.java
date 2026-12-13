package duckkitchen.logic.temperament;

import duckkitchen.logic.creature.SeaCreature;

/**
 * How a creature reacts to the hook. Every temperament answers the same questions, so the dive
 * treats all creatures alike and each one behaves in its own way.
 */
public interface Temperament {

    /**
     * Called every frame, so a creature can react to a hook that comes close.
     *
     * @param self the creature
     * @param hookX horizontal position of the hook
     * @param hookY depth of the hook
     */
    default void watch(SeaCreature self, double hookX, double hookY) {
    }

    /**
     * Called when the hook rams the creature and it survives.
     *
     * @param self the creature
     * @param hookX horizontal position of the hook
     * @param hookY depth of the hook
     * @return what happens to the hook or the dive
     */
    default HookEffect onHit(SeaCreature self, double hookX, double hookY) {
        return HookEffect.NONE;
    }

    /**
     * @param self the creature
     * @return true while the creature cannot be hurt and pushes the hook away instead
     */
    default boolean guards(SeaCreature self) {
        return false;
    }

    /**
     * @param self the creature
     * @return true while the creature is hidden and cannot be hit
     */
    default boolean isHidden(SeaCreature self) {
        return false;
    }

    /**
     * @param self the creature
     * @return true while the creature stays where it is, instead of swimming
     */
    default boolean isStill(SeaCreature self) {
        return isHidden(self);
    }

    /** @return true if this creature can hurt the hook, so the player sees a warning sign on it */
    default boolean hurtsHook() {
        return false;
    }
}
