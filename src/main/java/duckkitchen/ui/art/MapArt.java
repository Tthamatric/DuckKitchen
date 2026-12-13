package duckkitchen.ui.art;

import duckkitchen.logic.game.GameClock;
import duckkitchen.ui.menu.Place;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javafx.scene.image.Image;

/**
 * The whole sea of each place as one picture, {@value #CELL} world pixels to a cell: water, far
 * rock, the ledges the hook bumps into, the little places on them and what lies on the sand.
 */
public final class MapArt {

    /** World pixels along one side of a cell of the picture. */
    public static final int CELL = 3;

    private static final Map<String, Image> CACHE = new ConcurrentHashMap<>();
    /** Seas already ordered from the spare thread; only the window's thread touches this. */
    private static final Set<String> ORDERED = new HashSet<>();
    /** A daemon, so a sea still being painted never keeps the game from closing. */
    private static final ExecutorService SPARE = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().daemon().factory());

    private MapArt() {
    }

    /**
     * @param place which sea
     * @param phase the time of day, which sets the light
     * @return the sea from the surface to below the floor
     */
    public static Image world(Place place, GameClock.Phase phase) {
        Image done = CACHE.get(place.name() + phase);
        return done != null ? done : make(place, phase);
    }

    /**
     * Paints a sea ahead of time on a spare thread, so that the dive starts without a pause.
     *
     * @param place which sea
     * @param phase the time of day
     */
    public static void prepare(Place place, GameClock.Phase phase) {
        if (ORDERED.add(place.name() + phase)) {
            SPARE.execute(() -> world(place, phase));
        }
    }

    /** One painting at a time, because the painters share their colours. */
    private static synchronized Image make(Place place, GameClock.Phase phase) {
        return CACHE.computeIfAbsent(place.name() + phase, key -> paint(place, phase).image());
    }

    private static CellGrid paint(Place place, GameClock.Phase phase) {
        BayMap.resetColours();
        CellGrid map = switch (place) {
            case SHIPWRECK_BAY -> BayMap.world();
            case CORAL_ISLAND -> ReefMap.coralIsland();
            case GLOWING_DEEP -> {
                DeepMap.DEPTH = true;
                yield DeepMap.glowingDeep();
            }
        };
        int light = switch (phase) {
            case MORNING -> 0;
            case NOON -> 1;
            case EVENING -> 2;
            case NIGHT -> 3;
        };
        return ReefMap.light(map, light, place == Place.GLOWING_DEEP);
    }
}
