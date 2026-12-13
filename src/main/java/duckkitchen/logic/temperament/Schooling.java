package duckkitchen.logic.temperament;

import duckkitchen.logic.creature.SeaCreature;
import java.util.ArrayList;
import java.util.List;

/** Swims with a school. When the hook hits one member, the whole school scatters. */
public class Schooling implements Temperament {

    private static final double RUN = 200;

    private final List<SeaCreature> members = new ArrayList<>();

    /** @param member a creature to add to the school */
    public void add(SeaCreature member) {
        members.add(member);
        member.setTemperament(this);
    }

    /** @return the creatures in the school */
    public List<SeaCreature> getMembers() {
        return List.copyOf(members);
    }

    @Override
    public HookEffect onHit(SeaCreature self, double hookX, double hookY) {
        members.forEach(member -> member.sprint(RUN, hookX, hookY));
        return HookEffect.NONE;
    }
}
