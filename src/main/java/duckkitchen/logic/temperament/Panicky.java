package duckkitchen.logic.temperament;

import duckkitchen.logic.creature.SeaCreature;

/**
 * Bolts away in a wild zigzag when hit but not killed. A nearly dead one runs about a third of the
 * water.
 */
public class Panicky implements Temperament {

    private static final double SHORT_RUN = 120;
    private static final double LONG_RUN = 320;

    @Override
    public HookEffect onHit(SeaCreature self, double hookX, double hookY) {
        self.sprint(self.isNearlyDefeated() ? LONG_RUN : SHORT_RUN, hookX, hookY, 5, true);
        return HookEffect.NONE;
    }
}
