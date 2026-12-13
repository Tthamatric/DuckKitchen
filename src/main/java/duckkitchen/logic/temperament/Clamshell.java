package duckkitchen.logic.temperament;

import duckkitchen.logic.creature.SeaCreature;

/** Opens and closes its shell on a rhythm. It can only be hurt while the shell is open. */
public class Clamshell implements Temperament {

    private static final double CYCLE_SECONDS = 3.5;
    private static final double OPEN_SECONDS = 1.6;

    @Override
    public boolean guards(SeaCreature self) {
        return self.getAge() % CYCLE_SECONDS >= OPEN_SECONDS;
    }
}
