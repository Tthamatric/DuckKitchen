package duckkitchen.logic.temperament;

/** What a creature does to the hook or the dive when the hook hits it. */
public enum HookEffect {
    /** Nothing. */
    NONE,
    /** The hook is pushed away. */
    SHOVE,
    /** The creature bites and drags the hook off in a random direction for a moment. */
    DRAG,
    /** The creature bites the line, which becomes shorter for the rest of the dive. */
    SHORTEN,
    /** The creature bites through the line: everything caught in this dive is lost. */
    SNAP,
    /** The creature squirts a cloud of ink. */
    INK
}
