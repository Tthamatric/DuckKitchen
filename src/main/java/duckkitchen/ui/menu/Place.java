package duckkitchen.ui.menu;

/** A place the player can pick in the settings; it decides the scenery of the dock and the title screen. */
public enum Place {
    /** The shipwreck bay, the only place with an underwater scene so far. */
    SHIPWRECK_BAY("SHIPWRECK BAY", 1),
    /** The glowing deep sea. */
    GLOWING_DEEP("GLOWING DEEP", 2),
    /** The coral island. */
    CORAL_ISLAND("CORAL ISLAND", 0);

    private static Place selected = SHIPWRECK_BAY;

    private final String label;
    private final int map;

    Place(String label, int map) {
        this.label = label;
        this.map = map;
    }

    /** @return name shown in the settings */
    public String label() {
        return label;
    }

    /** @return the number the painters know this place by */
    public int map() {
        return map;
    }

    /** @return the place the player picked */
    public static Place selected() {
        return selected;
    }

    /** @param place the place to pick; the scenery follows at once */
    public static void select(Place place) {
        selected = place;
    }
}
