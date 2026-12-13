package duckkitchen.logic.temperament;

import duckkitchen.logic.creature.SeaCreature;

/**
 * Puffs up when hit. While puffed it is bigger, cannot be hurt and pushes the hook away, so the
 * player has to wait until it deflates.
 */
public class Puffer implements Temperament {

    private static final double PUFF_SECONDS = 4;

    @Override
    public HookEffect onHit(SeaCreature self, double hookX, double hookY) {
        self.inflate(PUFF_SECONDS);
        return HookEffect.NONE;
    }

    @Override
    public boolean guards(SeaCreature self) {
        return self.isInflated();
    }
}
