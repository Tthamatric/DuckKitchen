package duckkitchen.logic.temperament;

import duckkitchen.logic.creature.SeaCreature;

/**
 * Ambushes the hook. When the hook comes close the creature freezes and aims at it, shown by a red
 * line, which gives the player time to swim away. Then it lunges along the line. Only a lunging
 * creature hurts the hook, in the way of its species; one that is resting can be caught safely.
 */
public class Ambusher implements Temperament {

    private static final double REST_SECONDS = 3;

    private final HookEffect effect;
    private final double trigger;
    private final double windup;
    private final double distance;
    private final double factor;
    private double readyAt;

    /**
     * @param effect what a lunge does to the hook or the dive
     * @param trigger how close the hook must come before the creature aims, in pixels
     * @param windup seconds between aiming and lunging
     * @param distance how far the lunge goes, in pixels
     * @param factor how many times faster than swimming the lunge is
     */
    public Ambusher(HookEffect effect, double trigger, double windup, double distance,
            double factor) {
        this.effect = effect;
        this.trigger = trigger;
        this.windup = windup;
        this.distance = distance;
        this.factor = factor;
    }

    @Override
    public void watch(SeaCreature self, double hookX, double hookY) {
        double gap = Math.hypot(self.getX() - hookX, self.getY() - hookY);
        if (self.getAge() >= readyAt && !self.isSprinting() && !self.isAlerted() && gap <= trigger) {
            readyAt = self.getAge() + REST_SECONDS;
            self.alert(windup, distance, hookX, hookY, factor, true);
        }
    }

    @Override
    public HookEffect onHit(SeaCreature self, double hookX, double hookY) {
        return self.isSprinting() ? effect : HookEffect.NONE;
    }

    @Override
    public boolean hurtsHook() {
        return true;
    }

    /** @return what a lunge does */
    public HookEffect getEffect() {
        return effect;
    }
}
