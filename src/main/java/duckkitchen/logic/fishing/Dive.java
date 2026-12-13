package duckkitchen.logic.fishing;

import duckkitchen.logic.creature.Crustacean;
import duckkitchen.logic.creature.FishCategory;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.creature.Flatfish;
import duckkitchen.logic.creature.SeaCreature;
import duckkitchen.logic.game.Storage;
import duckkitchen.logic.game.StorageFullException;
import duckkitchen.logic.temperament.Hider;
import duckkitchen.logic.temperament.HookEffect;
import duckkitchen.logic.temperament.Inker;
import duckkitchen.logic.temperament.Schooling;
import duckkitchen.logic.temperament.TemperamentKind;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * One fishing trip. The hook sinks by itself at a constant speed. While the player steers, the
 * hook turns toward a target point at a limited turn rate; when the player lets go it keeps its
 * heading. Paying out line shortens the line that is left. When the line runs out, the hook
 * touches the top limit, rests on the sea floor too long, or the player retracts, the hook crawls back along the
 * path it travelled. Fish are caught by ramming them; a hook that is retracting hits nothing.
 */
public class Dive {

    /** Width of the water in pixels. */
    public static final double WIDTH = 1920;
    /** Sea floor: the hook slides along it. */
    public static final double DEPTH = 3750;
    /** Pixels in one metre of water. */
    public static final double PIXELS_PER_METRE = 50;
    /** Length of line in pixels when no kit is fitted. */
    public static final double LINE_LENGTH = 6500;
    /** Hook speed in pixels per second. */
    public static final double SPEED = 200;
    /** How fast the hook turns, in radians per second. */
    public static final double TURN_RATE = 2.4;
    /** Speed of the hook while it is pulled back, in pixels per second. */
    public static final double RETRACT_SPEED = 900;

    /** Seconds the hook may rest on the sea floor before it is pulled back. */
    public static final double FLOOR_PATIENCE = 2.5;

    /** The rocks in the bay, then the wreck on the sea floor (mast and deck). */
    public static final List<Solid> SOLIDS = List.of(
            new Solid(520, 640, 230, 46),
            new Solid(1180, 1010, 230, 46),
            new Solid(1170, DEPTH - 740, 16, 540),
            new Solid(980, DEPTH - 200, 400, 36),
            new Solid(540, 1650, 260, 46),
            new Solid(1120, 2000, 260, 46),
            new Solid(520, 2450, 300, 46),
            new Solid(1100, 2850, 260, 46),
            new Solid(40, 900, 240, 46),
            new Solid(1640, 800, 240, 46),
            new Solid(60, 2150, 260, 46),
            new Solid(1600, 1450, 260, 46),
            new Solid(1620, 2650, 260, 46),
            new Solid(80, 3100, 260, 46),
            new Solid(1560, 3350, 300, 46),
            new Solid(1480, 430, 220, 46),
            new Solid(150, 520, 220, 46));
    /** Heights of the ledges that carry one of the sunken places, such as the conch house. */
    private static final Set<Double> DRESSED = Set.of(520.0, 800.0, 1010.0, 1450.0, 2150.0, 2450.0, 3100.0, 3350.0);
    /** A plant on every ledge; the mast is too tall to carry one. On a dressed ledge it keeps to the corner. */
    public static final List<Plant> PLANTS = SOLIDS.stream()
            .filter(solid -> solid.height() <= 60)
            .map(solid -> new Plant(solid, solid.x() + solid.width() * (DRESSED.contains(solid.y()) ? 0.97 : 0.3)))
            .toList();
    /** How long an ink cloud stays, in seconds. */
    public static final double INK_SECONDS = 4;
    /** Full radius of an ink cloud in pixels. */
    public static final double INK_RADIUS = 210;

    /** How high the sea floor's surface is above the deepest point. */
    private static final double FLOOR_TOP = 22;
    private static final double RAIN_RISE = 0.75;
    private static final double RAIN_LIVELINESS = 1.3;
    private static final double STUN_SECONDS = 1.5;
    private static final double SHOVE_GHOST_SECONDS = 0.8;
    private static final double SHOVE_DISTANCE = 90;
    private static final double DRAG_SECONDS = 1.5;
    private static final double DRAG_SPEED = 1.5;
    private static final double SHORTEN_SHARE = 0.2;
    private static final int SCHOOL_SIZE = 6;
    private static final int SCHOOLS = 2;
    private static final int PER_SPECIES = 5;
    /** Triggerfish in the deep layer: 45 in 100 of the usual number, rounded down. */
    private static final int DEEP_TRIGGERFISH = 2;
    /** Triggerfish swim 25 to 32 metres down, and some 60 to 66 metres down. */
    private static final double[] TRIGGERFISH_SHALLOW = {25 * 50.0, 32 * 50.0};
    private static final double[] TRIGGERFISH_DEEP = {60 * 50.0, 66 * 50.0};
    private static final double LEDGE_SHARE = 0.65;
    private static final double STAY_SHARE = 0.4;
    private static final double SHALLOWEST = 0;
    private static final double DEAD_ZONE = 30;
    private static final double FLOOR_MARGIN = 50;
    private static final double TOP_LIMIT = 40;
    private static final double TOP_ARMED_DEPTH = 150;
    private static final double TRAIL_STEP = 6;
    private static final double HOOK_RADIUS = 10;
    private static final double HIT_COOLDOWN = 0.35;
    /** How near the hook has to come to open a chest. */
    private static final double CHEST_REACH = 55;

    private final Storage<Catch> bag;
    private final List<SeaCreature> creatures;
    private final List<double[]> trail = new ArrayList<>();
    private final List<double[]> ink = new ArrayList<>();
    private final List<Catch> caught = new ArrayList<>();
    private final Random random;
    private double hookX = WIDTH / 2;
    private double hookY;
    private double heading = Math.PI / 2;
    private double lineLength = LINE_LENGTH;
    private double lineLeft = LINE_LENGTH;
    private double turnRate = TURN_RATE;
    private int damage = (int) Upgrade.HOOK.value(1);
    private double deepest;
    private double cooldown;
    private double floorTime;
    private double dragLeft;
    private double stunLeft;
    private double ghostLeft;
    private double dragHeading;
    private HookEffect lastEffect = HookEffect.NONE;
    private boolean inkSpent;
    private boolean retracting;
    private boolean finished;
    private SeaCreature dragger;
    private Chest chest;
    private Chest.Prize prize;

    /**
     * Starts a dive with a random set of creatures.
     *
     * @param bag where caught fish go
     * @param random source of spawn positions
     */
    public Dive(Storage<Catch> bag, Random random) {
        this(bag, random, false);
    }

    /**
     * Starts a dive with a random set of creatures. In rain they swim nearer the surface and
     * faster.
     *
     * @param bag where caught fish go
     * @param random source of spawn positions
     * @param raining true if it rains
     */
    public Dive(Storage<Catch> bag, Random random, boolean raining) {
        this(bag, spawn(random, raining), random);
    }

    /**
     * Starts a dive with a given set of creatures.
     *
     * @param bag where caught fish go
     * @param creatures creatures in the water
     */
    public Dive(Storage<Catch> bag, List<SeaCreature> creatures) {
        this(bag, creatures, new Random());
    }

    Dive(Storage<Catch> bag, List<SeaCreature> creatures, Random random) {
        this.random = random;
        this.bag = bag;
        this.creatures = new ArrayList<>(creatures);
        trail.add(new double[] {hookX, hookY});
    }

    private static List<SeaCreature> spawn(Random random, boolean raining) {
        List<SeaCreature> result = new ArrayList<>();
        for (FishSpecies species : FishSpecies.values()) {
            if (species.getTemperament() == TemperamentKind.SCHOOLING) {
                for (int i = 0; i < SCHOOLS; i++) {
                    result.addAll(spawnSchool(species, random, raining));
                }
                continue;
            }
            for (int i = 0; i < countOf(species); i++) {
                SeaCreature creature = spawnOne(species, i, random, raining);
                creature.setSkin(SeaCreature.rollSkin(random.nextDouble()));
                result.add(creature);
            }
        }
        if (raining) {
            result.forEach(creature -> creature.setLiveliness(RAIN_LIVELINESS));
        }
        return result;
    }

    /** Triggerfish also live in a second, deeper layer, where there are fewer of them. */
    private static int countOf(FishSpecies species) {
        return species == FishSpecies.TRIGGERFISH ? PER_SPECIES + DEEP_TRIGGERFISH : PER_SPECIES;
    }

    private static double[] layerOf(FishSpecies species, int index, boolean raining) {
        if (species != FishSpecies.TRIGGERFISH) {
            return layerOf(species.getCategory(), raining);
        }
        double[] layer = index < PER_SPECIES ? TRIGGERFISH_SHALLOW : TRIGGERFISH_DEEP;
        return raining ? new double[] {layer[0] * RAIN_RISE, layer[1] * RAIN_RISE} : layer;
    }

    private static SeaCreature spawnOne(FishSpecies species, int index, Random random,
            boolean raining) {
        double[] layer = layerOf(species, index, raining);
        double radius = species.getCategory().getRadius();
        double x = 60 + random.nextDouble() * (WIDTH - 120);
        double y = layer[0] + random.nextDouble() * (layer[1] - layer[0]);
        int way = random.nextBoolean() ? 1 : -1;
        if (species == FishSpecies.OYSTER) {
            return SeaCreature.create(species, x, DEPTH - radius);
        }
        if (species == FishSpecies.FLOUNDER) {
            Flatfish flat = (Flatfish) SeaCreature.create(species, x,
                    DEPTH - FLOOR_TOP - radius * Flatfish.LIE_HEIGHT);
            if (random.nextBoolean()) {
                Solid ledge = ledgeIn(layer, random);
                flat.lieOn(ledge);
            }
            flat.setTemperament(new Hider(random.nextDouble() < STAY_SHARE));
            return flat;
        }
        if (species.getTemperament() == TemperamentKind.HIDER) {
            List<Plant> near = PLANTS.stream().filter(plant -> within(plant.y(), layer)).toList();
            Plant plant = near.get(random.nextInt(near.size()));
            SeaCreature hider = SeaCreature.create(species, plant.x(),
                    plant.y() - radius * SeaCreature.HALF_HEIGHT);
            hider.setTemperament(new Hider(random.nextDouble() < STAY_SHARE));
            if (hider instanceof Crustacean crawler) {
                crawler.crawlOn(plant.rock(), plant.x() - plant.rock().x(), way);
            }
            return hider;
        }
        if (species == FishSpecies.SEA_URCHIN) {
            Solid ledge = ledgeIn(layer, random);
            return SeaCreature.create(species, ledge.x() + random.nextDouble() * ledge.width(),
                    ledge.y() - radius * SeaCreature.HALF_HEIGHT);
        }
        if (species.getCategory() == FishCategory.SHRIMP_CRAB) {
            boolean floorInReach = layer[1] >= DEPTH - 200;
            if (floorInReach && random.nextDouble() >= LEDGE_SHARE) {
                return SeaCreature.create(species, x, onFloor(radius));
            }
            Solid ledge = ledgeIn(layer, random);
            Crustacean crawler = (Crustacean) SeaCreature.create(species, x, y);
            crawler.crawlOn(ledge, random.nextDouble() * ledge.width(), way);
            return crawler;
        }
        return SeaCreature.create(species, x, clearOfFloor(y, species));
    }

    private static Solid ledgeIn(double[] layer, Random random) {
        List<Solid> near = PLANTS.stream().map(Plant::rock)
                .filter(rock -> within(rock.y(), layer))
                .toList();
        return near.get(random.nextInt(near.size()));
    }

    /** True if a surface at this depth is in or just above a creature's layer. */
    private static boolean within(double depth, double[] layer) {
        return depth >= layer[0] - 200 && depth <= layer[1];
    }

    private static List<SeaCreature> spawnSchool(FishSpecies species, Random random,
            boolean raining) {
        double[] layer = layerOf(species.getCategory(), raining);
        double x = 120 + random.nextDouble() * (WIDTH - 240);
        double y = layer[0] + random.nextDouble() * (layer[1] - layer[0]);
        int direction = random.nextBoolean() ? 1 : -1;
        Schooling school = new Schooling();
        int skin = SeaCreature.rollSkin(random.nextDouble());
        List<SeaCreature> members = new ArrayList<>();
        for (int i = 0; i < SCHOOL_SIZE; i++) {
            SeaCreature fish = SeaCreature.create(species, x + (i - 2) * 38 * direction,
                    clearOfFloor(y + (i % 2 == 0 ? -22 : 22), species));
            fish.direction = direction;
            fish.setSkin(skin);
            school.add(fish);
            members.add(fish);
        }
        return members;
    }

    /** Keeps a creature clear of the floor, so the hook can reach it without touching the floor. */
    private static double clearOfFloor(double y, FishSpecies species) {
        return Math.min(y, lowest(species.getCategory().getRadius()));
    }

    private static double lowest(double radius) {
        return DEPTH - FLOOR_MARGIN - HOOK_RADIUS - radius;
    }

    private static double[] layerOf(FishCategory category, boolean raining) {
        double[] layer = layerOf(category);
        if (!raining) {
            return layer;
        }
        // Rain stirs the water: creatures come up toward the surface.
        return new double[] {layer[0] * RAIN_RISE, layer[1] * RAIN_RISE};
    }

    /** True if a line this long gets down to where the group swims on a dry day. */
    public static boolean reaches(FishCategory category, double cableMetres) {
        return layerOf(category)[0] < cableMetres * PIXELS_PER_METRE;
    }

    private static double[] layerOf(FishCategory category) {
        return switch (category) {
            case SMALL -> new double[] {220, 700};
            case MEDIUM, SLENDER, SQUID_SHELL -> new double[] {800, 2400};
            case SHRIMP_CRAB, LARGE -> new double[] {2500, 3600};
        };
    }

    /**
     * Advances the dive by one frame.
     *
     * @param seconds time since the last frame
     * @param steering true while the player holds the steering button
     * @param targetX where the player points to, in water coordinates
     * @param targetY where the player points to, in water coordinates
     * @throws StorageFullException if a fish would be caught but the bag is full
     */
    public void update(double seconds, boolean steering, double targetX, double targetY)
            throws StorageFullException {
        if (finished) {
            return;
        }
        for (SeaCreature creature : creatures) {
            creature.watch(hookX, hookY);
            creature.update(seconds, WIDTH);
            creature.confine(SHALLOWEST, bottomFor(creature));
            keepOutOfRocks(creature);
        }
        ink.forEach(cloud -> cloud[2] += seconds);
        ink.removeIf(cloud -> cloud[2] > INK_SECONDS);
        stunLeft = Math.max(0, stunLeft - seconds);
        ghostLeft = Math.max(0, ghostLeft - seconds);
        if (retracting) {
            pullBack(seconds);
        } else {
            sail(seconds, steering, targetX, targetY);
        }
        drag();
        stunInInk();
        if (chest != null && Math.hypot(hookX - chest.x(), hookY - chest.y()) < CHEST_REACH) {
            prize = chest.open(random);
            chest = null;
        }
        cooldown = Math.max(0, cooldown - seconds);
        if (cooldown > 0 || finished || isGhost()) {
            return;
        }
        for (SeaCreature creature : creatures) {
            if (!creature.isHidden() && touches(creature)) {
                ram(creature);
                return;
            }
        }
    }

    private void sail(double seconds, boolean steering, double targetX, double targetY) {
        double speed = SPEED;
        if (dragLeft > 0) {
            // A fish has the hook in its mouth and carries it off.
            dragLeft -= seconds;
            heading = dragHeading;
            speed = SPEED * DRAG_SPEED;
        } else if (stunLeft <= 0 && steering
                && Math.hypot(targetX - hookX, targetY - hookY) >= DEAD_ZONE) {
            // A target right on the hook is ignored, so the hook does not spin around it.
            double wanted = Math.atan2(targetY - hookY, targetX - hookX);
            double diff = Math.IEEEremainder(wanted - heading, 2 * Math.PI);
            double most = turnRate * seconds;
            heading += Math.clamp(diff, -most, most);
        }
        double fromX = hookX;
        double fromY = hookY;
        double distance = Math.min(speed * seconds, lineLeft);
        // Walls, rocks and the sea floor only stop the hook; it keeps its heading, so it slides
        // along them and steering away works at once.
        hookX = Math.clamp(hookX + Math.cos(heading) * distance, 0, WIDTH);
        hookY = Math.min(hookY + Math.sin(heading) * distance, DEPTH);
        keepHookOutOfRocks();
        lineLeft -= Math.hypot(hookX - fromX, hookY - fromY);
        floorTime = hookY >= DEPTH ? floorTime + seconds : 0;
        deepest = Math.max(deepest, hookY);
        record();
        boolean topReached = deepest >= TOP_ARMED_DEPTH && hookY <= TOP_LIMIT;
        if (lineLeft < 1 || topReached || floorTime >= FLOOR_PATIENCE) {
            retract();
        }
    }

    /** A biter that dragged the hook off keeps it in its mouth until it lets go. */
    private void drag() {
        if (dragger == null) {
            return;
        }
        if (dragLeft > 0 && !retracting) {
            dragger.carry(hookX, hookY, Math.cos(dragHeading) >= 0 ? 1 : -1);
        } else {
            dragger = null;
        }
    }

    /** A hook that swims into a cloud of ink is stunned. */
    private void stunInInk() {
        if (retracting) {
            return;
        }
        for (double[] cloud : ink) {
            if (cloud[3] == 0 && Math.hypot(hookX - cloud[0], hookY - cloud[1]) <= inkRadius(cloud[2])) {
                cloud[3] = 1;
                stunLeft = STUN_SECONDS;
            }
        }
    }

    /**
     * @param age seconds since the cloud was squirted
     * @return radius of the cloud, which grows quickly and then stays
     */
    public static double inkRadius(double age) {
        return INK_RADIUS * Math.min(1, 0.4 + age / INK_SECONDS * 2);
    }

    private double bottomFor(SeaCreature creature) {
        // Shellfish and crawlers sit on the sea floor; everything else keeps clear of it.
        if (creature.getSpecies() == FishSpecies.OYSTER) {
            return DEPTH - creature.getRadius();
        }
        if (creature instanceof Flatfish) {
            return DEPTH - FLOOR_TOP - creature.getRadius() * Flatfish.LIE_HEIGHT;
        }
        return creature instanceof Crustacean ? onFloor(creature.getRadius())
                : lowest(creature.getRadius());
    }

    /** Depth of a crawler walking on the sea floor. */
    private static double onFloor(double radius) {
        return DEPTH - FLOOR_TOP - radius * SeaCreature.HALF_HEIGHT;
    }

    private void keepHookOutOfRocks() {
        // A hook in a fish's mouth needs room for the whole fish.
        double radius = dragger == null ? HOOK_RADIUS
                : dragger.getRadius() * SeaCreature.HALF_HEIGHT;
        for (Solid solid : SOLIDS) {
            double[] push = solid.pushOut(hookX, hookY, radius);
            if (push != null) {
                hookX += push[0];
                hookY += push[1];
            }
        }
    }

    private static void keepOutOfRocks(SeaCreature creature) {
        if (creature.isClinging()) {
            return;
        }
        for (Solid solid : SOLIDS) {
            double[] push = solid.pushOutBox(creature.getX(), creature.getY(),
                    creature.getRadius() * SeaCreature.HALF_WIDTH,
                    creature.getRadius() * SeaCreature.HALF_HEIGHT);
            if (push != null) {
                creature.nudge(push[0], push[1]);
            }
        }
    }

    private void record() {
        double[] last = trail.get(trail.size() - 1);
        if (Math.hypot(hookX - last[0], hookY - last[1]) >= TRAIL_STEP) {
            trail.add(new double[] {hookX, hookY});
        }
    }

    private void pullBack(double seconds) {
        double left = RETRACT_SPEED * seconds;
        while (left > 0 && !trail.isEmpty()) {
            double[] last = trail.get(trail.size() - 1);
            double gap = Math.hypot(hookX - last[0], hookY - last[1]);
            if (gap <= left) {
                hookX = last[0];
                hookY = last[1];
                left -= gap;
                trail.remove(trail.size() - 1);
            } else {
                hookX += (last[0] - hookX) / gap * left;
                hookY += (last[1] - hookY) / gap * left;
                left = 0;
            }
        }
        if (trail.isEmpty()) {
            finished = true;
        }
    }

    /**
     * Fits the player's kit, before the dive begins.
     *
     * @param gear what the player has bought
     */
    public void equip(Gear gear) {
        damage = (int) gear.value(Upgrade.HOOK);
        turnRate = TURN_RATE * gear.value(Upgrade.ROD);
        lineLength = gear.value(Upgrade.CABLE) * PIXELS_PER_METRE;
        lineLeft = lineLength;
        if (random.nextDouble() < Chest.CHANCE) {
            chest = hideChest();
        }
    }

    /** A spot in open water that the line can get to. */
    private Chest hideChest() {
        double deepestSpot = Math.min(DEPTH - 300, lineLength * 0.7);
        double x;
        double y;
        do {
            x = 100 + random.nextDouble() * (WIDTH - 200);
            y = 400 + random.nextDouble() * (deepestSpot - 400);
        } while (nearRock(x, y));
        return new Chest(x, y, Chest.rollTier(random));
    }

    private static boolean nearRock(double x, double y) {
        return SOLIDS.stream().anyMatch(rock -> x > rock.x() - 80 && x < rock.x() + rock.width() + 80
                && y > rock.y() - 80 && y < rock.y() + rock.height() + 80);
    }

    void placeChest(Chest chest) {
        this.chest = chest;
    }

    /** @return the chest waiting in the water, or null if there is none */
    public Chest getChest() {
        return chest;
    }

    /** @return what a chest just gave, only once; null if none was opened */
    public Chest.Prize takePrize() {
        Chest.Prize taken = prize;
        prize = null;
        return taken;
    }

    /** @return total length of this dive's line in pixels */
    public double getLineLength() {
        return lineLength;
    }

    /** Starts pulling the hook back along the path it travelled. */
    public void retract() {
        retracting = true;
    }

    private boolean touches(SeaCreature creature) {
        return Math.hypot(creature.getX() - hookX, creature.getY() - hookY)
                <= creature.getRadius() + HOOK_RADIUS;
    }

    private void ram(SeaCreature creature) throws StorageFullException {
        cooldown = HIT_COOLDOWN;
        if (creature.isGuarded()) {
            apply(HookEffect.SHOVE, creature);
            return;
        }
        if (creature.getHealth() <= damage && bag.isFull()) {
            cooldown = 2;
            throw new StorageFullException(bag.getCapacity());
        }
        creature.takeHit(damage);
        creature.knockAwayFrom(hookX);
        if (creature.isDefeated()) {
            Catch fish = new Catch(creature.getSpecies(), creature.getSkin());
            bag.add(fish);
            caught.add(fish);
            creatures.remove(creature);
        } else {
            apply(creature.provoked(hookX, hookY), creature);
        }
    }

    private void apply(HookEffect effect, SeaCreature creature) {
        boolean onTheTrail = retracting;
        switch (effect) {
            case SHOVE -> {
                if (onTheTrail) {
                    return;
                }
                shoveFrom(creature.getX(), creature.getY());
            }
            case DRAG -> {
                if (onTheTrail) {
                    return;
                }
                dragLeft = DRAG_SECONDS;
                dragger = creature;
                dragHeading = random.nextDouble() * 2 * Math.PI;
            }
            case SHORTEN -> lineLeft = Math.max(0, lineLeft - SHORTEN_SHARE * lineLength);
            case SNAP -> {
                caught.forEach(bag::remove);
                caught.clear();
                retract();
            }
            case INK -> {
                // One cloud per trip: later squirts do nothing.
                if (inkSpent) {
                    return;
                }
                inkSpent = true;
                squirtInk(creature.getX(), creature.getY());
                if (creature.getTemperament() instanceof Inker inker) {
                    inker.hide(creature);
                }
            }
            case NONE -> {
                return;
            }
        }
        lastEffect = effect;
    }

    private void shoveFrom(double fromX, double fromY) {
        double away = Math.atan2(hookY - fromY, hookX - fromX);
        hookX = Math.clamp(hookX + Math.cos(away) * SHOVE_DISTANCE, 0, WIDTH);
        hookY = Math.clamp(hookY + Math.sin(away) * SHOVE_DISTANCE, 0, DEPTH);
        keepHookOutOfRocks();
        heading = away;
        ghostLeft = SHOVE_GHOST_SECONDS;
        record();
    }

    /** Puts a cloud of ink in the water. A hook already inside it is not stunned by it. */
    void squirtInk(double x, double y) {
        boolean inside = Math.hypot(hookX - x, hookY - y) <= inkRadius(0);
        ink.add(new double[] {x, y, 0, inside ? 1 : 0});
    }

    /** @return the latest effect on the hook or the dive, once; NONE if nothing happened since */
    public HookEffect takeEffect() {
        HookEffect effect = lastEffect;
        lastEffect = HookEffect.NONE;
        return effect;
    }

    /** @return true while the hook is pulled back, dragged, stunned or knocked away and so cannot hit anything */
    public boolean isGhost() {
        return retracting || dragLeft > 0 || stunLeft > 0 || ghostLeft > 0;
    }

    /** @return true while the hook is stunned by ink */
    public boolean isStunned() {
        return stunLeft > 0;
    }

    /** @return ink clouds as {x, y, seconds since squirted, 1 if the hook was stunned by it} */
    public List<double[]> getInkClouds() {
        return Collections.unmodifiableList(ink);
    }

    /** @return the creatures still in the water */
    public List<SeaCreature> getCreatures() {
        return Collections.unmodifiableList(creatures);
    }

    /** @return the points the hook has passed, from the boat to the hook */
    public List<double[]> getTrail() {
        return Collections.unmodifiableList(trail);
    }

    /** @return horizontal position of the hook */
    public double getHookX() {
        return hookX;
    }

    /** @return depth of the hook */
    public double getHookY() {
        return hookY;
    }

    /** @return direction the hook moves in, in radians (0 is right, pi/2 is down) */
    public double getHeading() {
        return heading;
    }

    /** @return line that can still be paid out, in pixels */
    public double getLineLeft() {
        return lineLeft;
    }

    /** @return how close the hook is to being pulled back for resting on the floor, 0 to 1 */
    public double getFloorWarning() {
        return Math.min(1, floorTime / FLOOR_PATIENCE);
    }

    /** @return true while the hook is on its way back */
    public boolean isRetracting() {
        return retracting;
    }

    /** @return true once the hook is back at the boat */
    public boolean isFinished() {
        return finished;
    }
}
