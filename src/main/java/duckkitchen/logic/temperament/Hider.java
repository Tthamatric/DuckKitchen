package duckkitchen.logic.temperament;

import duckkitchen.logic.creature.SeaCreature;

/**
 * Hides in a plant on a rock and cannot be hit. When the hook comes close most burst out and run;
 * some stay put in the plant and only run once they are hit.
 */
public class Hider implements Temperament {

    private static final double REVEAL_DISTANCE = 110;
    private static final double RUN = 220;
    private static final double RUN_FACTOR = 7;

    private boolean stays;
    private boolean revealed;

    /** A hider that runs as soon as it is found. */
    public Hider() {
        this(false);
    }

    /** @param stays true to keep hiding in the plant when the hook comes close */
    public Hider(boolean stays) {
        this.stays = stays;
    }

    @Override
    public void watch(SeaCreature self, double hookX, double hookY) {
        if (!revealed && Math.hypot(self.getX() - hookX, self.getY() - hookY) <= REVEAL_DISTANCE) {
            revealed = true;
            if (!stays) {
                self.sprint(RUN, hookX, hookY, RUN_FACTOR, false);
            }
        }
    }

    @Override
    public HookEffect onHit(SeaCreature self, double hookX, double hookY) {
        if (stays) {
            stays = false;
            self.sprint(RUN, hookX, hookY, RUN_FACTOR, false);
        }
        return HookEffect.NONE;
    }

    @Override
    public boolean isHidden(SeaCreature self) {
        return !revealed;
    }

    @Override
    public boolean isStill(SeaCreature self) {
        return !revealed || stays;
    }
}
