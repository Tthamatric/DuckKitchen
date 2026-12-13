package duckkitchen.logic.temperament;

import duckkitchen.logic.creature.SeaCreature;
import duckkitchen.logic.fishing.Dive;

/**
 * Squirts a big cloud of ink when hit. The dive allows one cloud per trip, and the creature that
 * squirts it stays hidden in the cloud for a while. It does not run away.
 */
public class Inker implements Temperament {

    private double hiddenUntil;

    @Override
    public HookEffect onHit(SeaCreature self, double hookX, double hookY) {
        return HookEffect.INK;
    }

    /**
     * Hides the creature in a cloud it has just squirted.
     *
     * @param self the creature
     */
    public void hide(SeaCreature self) {
        hiddenUntil = self.getAge() + Dive.INK_SECONDS;
    }

    @Override
    public boolean isHidden(SeaCreature self) {
        return self.getAge() < hiddenUntil;
    }

    @Override
    public boolean isStill(SeaCreature self) {
        return false;
    }
}
