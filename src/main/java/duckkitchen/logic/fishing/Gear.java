package duckkitchen.logic.fishing;

import java.util.EnumMap;
import java.util.Map;
import java.util.StringJoiner;

/** The levels of the player's kit. Everything starts at level 1. */
public class Gear {

    private final Map<Upgrade, Integer> levels = new EnumMap<>(Upgrade.class);

    /**
     * @param upgrade piece of kit
     * @return its level, from 1
     */
    public int level(Upgrade upgrade) {
        return levels.getOrDefault(upgrade, 1);
    }

    /**
     * @param upgrade piece of kit
     * @return how strong it is now
     */
    public double value(Upgrade upgrade) {
        return upgrade.value(level(upgrade));
    }

    /**
     * @param upgrade piece of kit
     * @return true when it cannot go higher
     */
    public boolean isMax(Upgrade upgrade) {
        return level(upgrade) >= upgrade.getMaxLevel();
    }

    /** @param upgrade piece of kit to move up one level, unless it is at the top */
    public void raise(Upgrade upgrade) {
        levels.put(upgrade, Math.min(upgrade.getMaxLevel(), level(upgrade) + 1));
    }

    /** @return the levels as one line of text */
    public String encode() {
        StringJoiner text = new StringJoiner(";");
        levels.forEach((upgrade, level) -> text.add(upgrade.name() + ":" + level));
        return text.toString();
    }

    /** @param text what {@link #encode()} wrote; damaged parts are skipped */
    public void load(String text) {
        levels.clear();
        for (String entry : text.split(";")) {
            String[] parts = entry.split(":");
            try {
                Upgrade upgrade = Upgrade.valueOf(parts[0]);
                levels.put(upgrade,
                        Math.clamp(Integer.parseInt(parts[1]), 1, upgrade.getMaxLevel()));
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException damaged) {
                // A damaged entry leaves that piece of kit at level 1.
            }
        }
    }
}
