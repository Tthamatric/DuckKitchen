package duckkitchen.logic.temperament;

import duckkitchen.logic.creature.SeaCreature;

/**
 * Spots the hook coming, freezes for a moment, then darts away in a straight line. It does this a
 * limited number of times.
 */
public class Skittish implements Temperament {

    private static final double ALERT_DISTANCE = 80;
    private static final double FREEZE_SECONDS = 0.45;
    private static final double RUN = 180;
    private static final double DART_FACTOR = 3;

    private int sprintsLeft;

    /** @param sprints how many times it darts from the hook */
    public Skittish(int sprints) {
        this.sprintsLeft = sprints;
    }

    @Override
    public void watch(SeaCreature self, double hookX, double hookY) {
        double away = Math.hypot(self.getX() - hookX, self.getY() - hookY);
        if (sprintsLeft > 0 && !self.isSprinting() && !self.isAlerted() && away <= ALERT_DISTANCE) {
            sprintsLeft--;
            self.alert(FREEZE_SECONDS, RUN, hookX, hookY, DART_FACTOR, false);
        }
    }
}
