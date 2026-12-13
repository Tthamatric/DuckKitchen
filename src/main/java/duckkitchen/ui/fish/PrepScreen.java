package duckkitchen.ui.fish;

import duckkitchen.logic.cooking.CookMethod;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.fishing.Catch;
import duckkitchen.logic.game.GameState;
import duckkitchen.logic.game.StorageFullException;
import duckkitchen.logic.prep.CutTask;
import duckkitchen.logic.prep.HoldTask;
import duckkitchen.logic.prep.PrepJob;
import duckkitchen.logic.prep.PrepStep;
import duckkitchen.logic.prep.PreparedFish;
import duckkitchen.logic.prep.PullTask;
import duckkitchen.logic.prep.SnipTask;
import duckkitchen.logic.prep.ToolTask;
import duckkitchen.ui.art.KitchenArt;
import duckkitchen.ui.art.FishArt;
import duckkitchen.ui.art.FishParts;
import duckkitchen.ui.art.Openings;
import duckkitchen.ui.art.PrepArt;
import duckkitchen.ui.art.ToolArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.DragScreen;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * Preparing the fish in the bag, one after another. The player picks a tool on the left and does
 * its job on the food; each creature needs its own set of jobs.
 */
public class PrepScreen extends DragScreen {

    /** Middle of the cutting board. */
    private static final double BOARD_X = 500;
    private static final double BOARD_Y = 285;

    private static final double TOOL_X = 18;
    private boolean bucketFolded;
    private boolean preparedFolded;
    /** Page of the prepared fish list. */
    private int preparedPage;
    /** A prepared fish laid on the board to look at or throw away, or null. */
    private PreparedFish viewed;
    /** The meat of a prepared fish on its way to the bin, or null. */
    private Image tossed;
    private double tossedAge;
    private static final double TOOL_Y = 98;
    private static final double TOOL_W = PrepArt.CARD_W;
    private static final double TOOL_H = PrepArt.CARD_H;
    private static final double TOOL_GAP = 82;
    /** How long a thrown piece is in the air, in seconds. */
    private static final double FLIGHT = 0.7;
    /** Share of the scales gone before what is left starts to shine. */
    private static final double HUNT = 0.85;
    /** Side of one square of scales, in half pixels of the picture. */
    private static final int SCALE_SIDE = 4;
    /** Seconds a fresh catch flops on the board. */
    private static final double FLOP = 0.9;
    /** Pause after the last job, so its piece can be seen landing. */
    private static final double LEAVING = 0.9;

    /** Species on one page of the bucket list, which is what fits above the tools. */
    private static final int ROWS = 3;
    private static final double LIST_TOP = 38;
    private static final double ROW_H = 18;
    /** Width of the button that turns the page of the list. */
    private static final double MORE_W = 34;
    private static final double BIN_LEFT = 870;
    private static final double BIN_TOP = 384;
    private static final double BIN_W = 84;
    private static final double BIN_H = 114;
    /** Seconds the bin waits for the second click. */
    private static final double SURE = 3;

    /** How long the splash of a burst sac stays, in seconds. */
    private static final double BURST = 2.5;
    private static final String INK_COLOR = "#1b1830";
    private static final String VENOM_COLOR = "#5ab030";

    /** A cut part or a pulled worm on its way to the bin, or to the garnish tray. */
    private static final class Flying {
        private final Image image;
        private final double fromX;
        private final double fromY;
        /** The point of the picture that travels along the path. */
        private final double anchorX;
        private final double anchorY;
        private double age;
        private double toX = PrepArt.BIN_X;
        private double toY = PrepArt.BIN_Y;
        /** True for a head or a tail, kept to decorate the plate. */
        private boolean garnish;
        private double endScale = 0.4;

        Flying(Image image, double fromX, double fromY) {
            this(image, fromX, fromY, fromX, fromY);
        }

        Flying(Image image, double fromX, double fromY, double anchorX, double anchorY) {
            this.image = image;
            this.fromX = fromX;
            this.fromY = fromY;
            this.anchorX = anchorX;
            this.anchorY = anchorY;
        }
    }

    private final List<Flying> flying = new ArrayList<>();
    /** Heads and tails that have landed on the garnish tray. */
    private final List<Flying> tray = new ArrayList<>();
    /** Loose scales: {x, y, speed across, speed down, age}. */
    private final List<double[]> flakes = new ArrayList<>();
    private final Set<Integer> gone = new HashSet<>();
    private final Random random = new Random();
    /** Each tool keeps its task, so switching tools does not undo the work. */
    private final Map<PrepStep, ToolTask> tasks = new EnumMap<>(PrepStep.class);
    /** Ink or venom on its way from the extractor to the bin, each {x, y, age}. */
    private final List<double[]> drops = new ArrayList<>();
    /** Splashes of a burst sac, each {x, y, side} from the sac. */
    private final List<double[]> splats = new ArrayList<>();
    /** Where the tweezers grab what is painted on the creature, on the board. */
    private List<double[]> painted = List.of();
    private Openings opening;
    private int[] bounds;
    private double burst;
    /** Seconds this fish has been on the board; it flops about when first put down. */
    private double settled;
    /** The "Snip!" word: {x, y, time left}. */
    private final double[] snipWord = new double[3];

    private Catch fish;
    private PrepJob job;
    private PrepStep tool;
    private ToolTask task;
    private FishParts parts;
    private Image rest;
    /** Part number of each line the knife has to cut, in the order given to the task. */
    private final List<Integer> lineParts = new ArrayList<>();
    private final List<double[]> cutLines = new ArrayList<>();
    /** Which of the two kinds of worm this fish has. */
    private boolean greenWorms;
    private int scaleSlips;
    private int binned;
    private double leaving;
    /** Seconds left to click the bin again, 0 when it has not been asked. */
    private double armed;
    /** True while the creature is on its way to the bin. */
    private boolean thrown;
    /** Page of the bucket list. */
    private int page;
    private double mouseX;
    private double mouseY;
    private boolean down;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     */
    public PrepScreen(Navigator navigator, GameState state) {
        super(navigator, state);
        if (state.getBag().size() > 0) {
            newJob(state.getBag().getItems().get(0));
        }
    }

    @Override
    public void onShow() {
        if (state.getPreparedFish().isFull()) {
            showMessage("Storage is full, throw a fish away or cook first");
        } else if (fish == null) {
            showMessage("No fish to scale yet");
        }
    }

    /** @return true while the fish of the bucket is the one on the board */
    private boolean showsJob() {
        return viewed == null && fish != null;
    }

    /** @return true while the tools can be used: a fish to work on and a place to put it */
    private boolean canWork() {
        return showsJob() && !state.getPreparedFish().isFull();
    }

    private FishSpecies current() {
        return fish.species();
    }

    private void newJob(Catch next) {
        fish = next;
        armed = 0;
        thrown = false;
        job = new PrepJob(current());
        opening = new Openings(current(), fish.skin());
        tool = null;
        task = null;
        tasks.clear();
        drops.clear();
        burst = 0;
        settled = 0;
        snipWord[2] = 0;
        bounds = FishParts.bounds(opening.art(0, Set.of(), 0, 0),
                opening.art(opening.cuts().size(), Set.of(), 0, 0));
        picture();
        painted = opening.picks().stream().map(this::spot).toList();
        scaleSlips = 0;
        greenWorms = random.nextBoolean();
        PrepArt.sizeWorms(parts.cell);
        binned = 0;
        leaving = 0;
        gone.clear();
        flying.clear();
        tray.clear();
        flakes.clear();
        if (job.needs(PrepStep.SCALE)) {
            setCells(scaleSpots());
        } else {
            restart();
        }
    }

    /** Builds the creature again after something about it changed. */
    private void picture() {
        parts = new FishParts(current(), art(snips(), pulled()), bounds);
        rest = null;
    }

    /** @return the creature with this many lines snipped and these things pulled out */
    private FishArt.B art(int snips, Set<Integer> pulled) {
        boolean full = job.needs(PrepStep.SQUEEZE) && !job.isDone(PrepStep.SQUEEZE);
        double level = level();
        double fill = full && (opening.sacInside() || tool == PrepStep.SQUEEZE)
                ? 1 - 0.65 * level : 0;
        return opening.art(snips, pulled, fill, full ? 1 - level : 0);
    }

    /** @return how many dashed lines the shears have snipped */
    private int snips() {
        if (job.isDone(PrepStep.CUT)) {
            return opening.cuts().size();
        }
        return tasks.get(PrepStep.CUT) instanceof SnipTask snip ? snip.getDone() : 0;
    }

    /** @return how full the extractor is, 0 to 1 */
    private double level() {
        return tasks.get(PrepStep.SQUEEZE) instanceof HoldTask hold ? hold.getLevel() : 0;
    }

    /** @return numbers of the painted things that are out, or held by the tweezers */
    private Set<Integer> pulled() {
        Set<Integer> out = new HashSet<>();
        if (tasks.get(PrepStep.PICK) instanceof PullTask pull) {
            for (int i = 0; i < painted.size(); i++) {
                if (!pull.getTargets().contains(painted.get(i))
                        || pull.getHeld() == painted.get(i)) {
                    out.add(i);
                }
            }
        }
        return out;
    }

    /** @return the picture of one painted thing on its own */
    private Image paintedThing(int index) {
        Set<Integer> with = pulled();
        with.add(index);
        Set<Integer> without = new HashSet<>(with);
        without.remove(index);
        return FishParts.taken(art(snips(), without), art(snips(), with), true);
    }

    /** @return the place on the board of a point {x, y} of the pixel grid */
    private double[] spot(double[] grid) {
        return new double[] {parts.left + grid[0] * parts.cell, parts.top + grid[1] * parts.cell};
    }

    private boolean venomous() {
        return current() == FishSpecies.PUFFERFISH || current() == FishSpecies.JELLYFISH;
    }

    /** Fish worms come and go; everything else waits to be pulled. */
    private boolean worms() {
        return painted.isEmpty() && current() != FishSpecies.OYSTER;
    }

    /**
     * The scales are scraped off in small squares over the meat, each {x, y} on the board followed
     * by its corner in half pixels of the picture.
     */
    private List<double[]> scaleSpots() {
        List<double[]> spots = new ArrayList<>();
        double half = parts.cell / 2;
        for (int u = 0; u < FishArt.W * 2; u += SCALE_SIDE) {
            for (int v = 0; v < FishArt.H * 2; v += SCALE_SIDE) {
                int meat = 0;
                for (int x = u; x < u + SCALE_SIDE; x++) {
                    for (int y = v; y < v + SCALE_SIDE; y++) {
                        meat += parts.isMeatCell(x / 2, y / 2) ? 1 : 0;
                    }
                }
                // A square that barely overlaps the fish would be too small to see.
                if (meat > SCALE_SIDE) {
                    spots.add(new double[] {parts.left + (u + SCALE_SIDE / 2) * half,
                        parts.top + (v + SCALE_SIDE / 2) * half, u, v});
                }
            }
        }
        return spots;
    }

    @Override
    protected String title() {
        return "Prepare " + current().getDisplayName();
    }

    @Override
    protected Color coverColor() {
        return Color.web(FishArt.color(current().getDisplayName(), fish.skin()));
    }

    @Override
    protected void drawCell(GraphicsContext g, double[] cell) {
        PrepArt.scales(g, parts, coverColor(), (int) cell[2], (int) cell[3], SCALE_SIDE);
    }

    @Override
    protected void scraped(double[] cell) {
        flakes.add(new double[] {cell[0], cell[1], random.nextDouble() * 260 - 130,
            -120 - random.nextDouble() * 160, 0});
    }

    @Override
    protected void drawFood(GraphicsContext g, double x, double y) {
        if (thrown) {
            return;
        }
        if (rest == null) {
            rest = parts.rest(gone, tool == PrepStep.TRIM);
        }
        // A puffer full of venom is puffed up, and goes down as it empties.
        double scale = tool == PrepStep.SQUEEZE && current() == FishSpecies.PUFFERFISH
                ? 1.18 - 0.18 * level() : 1;
        double[] middle = opening.sac() == null ? new double[] {x, y} : spot(opening.sac());
        double flop = Math.max(0, 1 - settled / FLOP);
        double middleX = parts.left + parts.width / 2;
        double middleY = parts.top + parts.height / 2;
        g.save();
        // Fresh from the bucket: it hops and twists until it lies still.
        g.translate(middleX, middleY - Math.abs(Math.sin(settled * 11)) * 34 * flop);
        g.rotate(Math.sin(settled * 17) * 7 * flop);
        g.translate(-middleX, -middleY);
        g.drawImage(rest, middle[0] + (parts.left - middle[0]) * scale,
                middle[1] + (parts.top - middle[1]) * scale, parts.width * scale,
                parts.height * scale);
        g.restore();
        if (flop > 0) {
            splash(g, middleX, middleY, flop);
        } else {
            glints(g);
        }
    }

    /** Drops of water shaken off. */
    private void splash(GraphicsContext g, double x, double y, double flop) {
        g.setFill(Color.web("#d8f4ff", 0.9 * flop));
        for (int i = 0; i < 18; i++) {
            double angle = i * Math.PI / 9 + 0.4;
            double far = 150 + i % 4 * 40 + (1 - flop) * 130;
            double side = 6 + i % 3 * 3;
            g.fillRect(x + Math.cos(angle) * far * 1.4, y + Math.sin(angle) * far * 0.6, side, side);
        }
    }

    /** The wet shine of a fresh catch, twinkling here and there on the meat. */
    private void glints(GraphicsContext g) {
        double[] meat = parts.middle(0);
        for (int i = 0; i < 4; i++) {
            double shine = Math.sin(settled * 2.2 + i * 1.7);
            double x = meat[0] + new int[] {-120, 40, 130, -30}[i];
            double y = meat[1] + new int[] {-34, -62, -10, 30}[i];
            if (shine < 0.6 || !parts.isMeat(x, y)) {
                continue;
            }
            g.setFill(Color.web("#ffffff", (shine - 0.6) * 2.4));
            g.fillRect(x - 9, y, 24, 6);
            g.fillRect(x, y - 9, 6, 24);
        }
    }

    @Override
    protected boolean showsCover() {
        // The scales are held back until the creature lies still.
        return !thrown && settled >= FLOP && job.needs(PrepStep.SCALE) && !job.isDone(PrepStep.SCALE);
    }

    @Override
    protected double progress() {
        if (task != null) {
            return task.getProgress();
        }
        return tool == PrepStep.SCALE ? super.progress() : 0;
    }

    /** The bar covers the whole creature: every job it needs, and every slip made on them. */
    @Override
    protected void drawBar(GraphicsContext g) {
        double done = 0;
        int mistakes = job.getMistakes();
        int needed = 0;
        for (PrepStep step : PrepStep.values()) {
            if (!job.needs(step)) {
                continue;
            }
            needed++;
            if (job.isDone(step)) {
                done++;
            } else if (step == PrepStep.SCALE) {
                done += super.progress();
                mistakes += clean() ? 0 : 1;
            } else if (tasks.get(step) != null) {
                done += tasks.get(step).getProgress();
                mistakes += tasks.get(step).getMistakes();
            }
        }
        Hud.starBar(g, 500, done / needed, mistakes, job.limits(), job.isFinished());
    }

    /** Called by the board when the scales are all gone. */
    @Override
    protected void complete(boolean perfect) {
        scaleSlips = perfect ? 0 : 1;
        finish(PrepStep.SCALE, scaleSlips);
    }

    private void finish(PrepStep step, int slips) {
        if (leaving > 0 || job.isFinished()) {
            // This fish is done and on its way; a second finish must not store another one.
            return;
        }
        job.finish(step, slips);
        tool = null;
        task = null;
        picture();
        if (!job.isFinished()) {
            Audio.play(Audio.Sfx.CATCH);
            return;
        }
        int stars = job.stars();
        try {
            state.getPreparedFish().add(new PreparedFish(fish.species(), stars, fish.skin()));
        } catch (StorageFullException full) {
            showMessage("Storage is full, cook something first");
            Audio.play(Audio.Sfx.ERROR);
            return;
        }
        Audio.play(stars == 3 ? Audio.Sfx.PERFECT : Audio.Sfx.CATCH);
        state.getBag().remove(fish);
        showMessage((stars == 0 ? "0★" : "★".repeat(stars)) + "  " + fish.species().getDisplayName());
        leaving = LEAVING;
    }

    private void moveOn() {
        if (state.getBag().size() == 0 || state.getPreparedFish().isFull()) {
            navigator.showDock();
        } else {
            newJob(state.getBag().getItems().get(0));
        }
    }

    private void pick(PrepStep step) {
        if (!job.needs(step)) {
            showMessage("This one does not need the " + step.getTool().toLowerCase());
        } else if (job.isBlocked(step)) {
            complain("Use the shears first");
        } else if (!job.isDone(step) && tool != step) {
            if (task != null) {
                task.release();
            }
            tool = step;
            task = step == PrepStep.SCALE ? null : tasks.computeIfAbsent(step, this::newTask);
            picture();
        }
    }

    private ToolTask newTask(PrepStep step) {
        return switch (step) {
            case SCALE -> null;
            case TRIM -> cutTask();
            case CUT -> new SnipTask(opening.cuts().stream()
                    .map(line -> line.stream()
                            .map(c -> spot(new double[] {c[0] + 0.5, c[1] + 0.5}))
                            .toList())
                    .toList());
            case PICK -> new PullTask(painted.isEmpty() ? pickSpots() : painted, worms());
            case SQUEEZE -> new HoldTask(List.of(spot(opening.sac())));
        };
    }

    /** One straight line for each part still on the creature. */
    private CutTask cutTask() {
        lineParts.clear();
        cutLines.clear();
        List<List<double[]>> lines = new ArrayList<>();
        for (int part = 1; part <= parts.parts(); part++) {
            double[] line = parts.line(part);
            if (!gone.contains(part) && line != null) {
                lineParts.add(part);
                cutLines.add(line);
                int steps = 1 + (int) (Math.hypot(line[2] - line[0], line[3] - line[1]) / 12);
                List<double[]> points = new ArrayList<>();
                for (int i = 0; i <= steps; i++) {
                    points.add(new double[] {line[0] + (line[2] - line[0]) * i / steps,
                        line[1] + (line[3] - line[1]) * i / steps});
                }
                lines.add(points);
            }
        }
        return new CutTask(lines);
    }

    /** @return true for a fish whose head and tail go on its sashimi plate */
    private boolean keepsGarnish() {
        // A lobster's first parts are its claws, not a head and a tail.
        return CookMethod.SASHIMI.suits(current()) && current() != FishSpecies.LOBSTER;
    }

    /** Takes a part off: a head or tail to keep goes on the tray, the rest in the bin. */
    private void drop(int part) {
        if (part <= parts.parts() && gone.add(part)) {
            double[] middle = parts.middle(part);
            Flying piece = new Flying(parts.piece(part), middle[0], middle[1]);
            // Parts 1 and 2 of a fin fish are its head and its tail.
            if (part <= 2 && keepsGarnish()) {
                piece.garnish = true;
                piece.endScale = fitScale(piece.image);
                piece.toX = PrepArt.TRAY_X;
                piece.toY = PrepArt.TRAY_Y + (part == 1 ? -28 : 24);
            }
            flying.add(piece);
            rest = null;
        }
    }

    /** Spread from head to tail, high and low in turn. */
    private List<double[]> pickSpots() {
        List<double[]> meat = new ArrayList<>();
        for (double x = parts.left; x < parts.left + parts.width; x += 8) {
            for (double y = parts.top; y < parts.top + parts.height; y += 8) {
                if (parts.isMeat(x, y)) {
                    meat.add(new double[] {x, y});
                }
            }
        }
        int count = PrepStep.picksFor(current());
        double from = meat.stream().mapToDouble(spot -> spot[0]).min().orElse(400);
        double slice = (meat.stream().mapToDouble(spot -> spot[0]).max().orElse(600) - from) / count;
        List<double[]> spots = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            double wanted = from + slice * (i + 0.3 + random.nextDouble() * 0.4);
            List<double[]> column = meat.stream()
                    .filter(spot -> Math.abs(spot[0] - wanted) < 8)
                    .toList();
            if (!column.isEmpty()) {
                double height = (i % 2 == 0 ? 0.15 : 0.75) + random.nextDouble() * 0.15;
                spots.add(column.get((int) (height * (column.size() - 1))));
            }
        }
        return spots;
    }

    @Override
    public boolean hidesCursor() {
        return canWork() && tool != null && mouseX > TOOL_X + TOOL_W + 8;
    }

    @Override
    public void mouseMoved(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    @Override
    public void mousePressed(double x, double y) {
        mouseMoved(x, y);
        down = true;
        if (leaving > 0) {
            return;
        }
        // The title of the bucket list folds it, as on the dock.
        if (x >= 12 && x <= 250 && y >= 10 && y <= 34) {
            bucketFolded = !bucketFolded;
            return;
        }
        if (x >= preparedLeft() && y >= 10 && y <= 34) {
            preparedFolded = !preparedFolded;
            return;
        }
        if (pickFromBucket(x, y) || pickFromPrepared(x, y)) {
            return;
        }
        if (onBin(x, y)) {
            askOrThrow();
            return;
        }
        armed = 0;
        if (!canWork()) {
            if (showsJob()) {
                showMessage("Storage is full, throw a fish away or cook first");
            }
            return;
        }
        PrepStep[] shown = PrepStep.values();
        for (int i = 0; i < shown.length; i++) {
            double top = TOOL_Y + i * TOOL_GAP;
            if (x >= TOOL_X && x <= TOOL_X + TOOL_W && y >= top && y <= top + TOOL_H) {
                pick(shown[i]);
                // So a stroke starting here does not begin where the last one ended.
                super.mousePressed(x, y);
                return;
            }
        }
        if (tool == PrepStep.SCALE) {
            super.mousePressed(x, y);
        } else if (task != null) {
            int before = task.getMistakes();
            int snipped = snips();
            task.press(x, y);
            if (task instanceof PullTask && task.getMistakes() > before) {
                complain(worms() ? "Missed! Wait for it to come out" : "Missed!");
            } else if (task instanceof SnipTask && task.getMistakes() > before) {
                complain("Snip on the flashing line");
            } else if (task instanceof SnipTask snip && snip.getDone() > snipped) {
                snipped(snip.getDone(), x, y);
            }
            picture();
            checkTask();
        } else {
            showMessage("Pick a tool first");
        }
    }

    /** Scraps fly, and whatever the snip took off goes to the bin. */
    private void snipped(int done, double x, double y) {
        List<int[]> line = opening.cuts().get(done - 1);
        int[] middle = line.get(line.size() / 2);
        double[] at = spot(new double[] {middle[0] + 0.5, middle[1] + 0.5});
        for (int i = 0; i < 10; i++) {
            flakes.add(new double[] {at[0], at[1], random.nextDouble() * 320 - 160,
                -140 - random.nextDouble() * 180, 0});
        }
        Image off = null;
        // An oyster only swings open, so nothing comes off it.
        if (opening.lid() == null && current() != FishSpecies.OYSTER) {
            off = FishParts.taken(art(done - 1, Set.of()), art(done, Set.of()),
                    current() == FishSpecies.OCTOPUS);
        } else if (opening.lid() != null && done == opening.cuts().size()) {
            off = opening.lid().render();
        }
        if (off != null) {
            flying.add(new Flying(off, at[0], at[1]));
        }
        snipWord[0] = x - 40;
        snipWord[1] = y - 30;
        snipWord[2] = 0.5;
        Audio.play(Audio.Sfx.SCRAPE);
    }

    @Override
    protected void drawMessage(GraphicsContext g, String text) {
        Hud.pixelPanel(g, text, WIDTH / 2, 110);
    }

    private void complain(String text) {
        showMessage(text);
        Audio.play(Audio.Sfx.MISS);
    }

    @Override
    public void mouseDragged(double x, double y) {
        mouseMoved(x, y);
        if (leaving > 0 || !canWork()) {
            return;
        }
        if (tool == PrepStep.SCALE) {
            super.mouseDragged(x, y);
        } else if (task != null) {
            int before = task.getMistakes();
            double[] held = task instanceof PullTask pull ? pull.getHeld() : null;
            int left = task.getTargets().size();
            task.drag(x, y);
            if (task.getMistakes() > before) {
                complain(task instanceof CutTask ? "Easy! Stay on the line"
                        : "It snapped! Pull gently");
            } else if (held != null && task.getTargets().size() < left) {
                int index = painted.indexOf(held);
                if (index >= 0) {
                    flying.add(new Flying(paintedThing(index), x, y, held[0], held[1]));
                } else if (current() == FishSpecies.OYSTER) {
                    binned++;
                } else {
                    flying.add(new Flying(null, x, y));
                }
            }
            if (task instanceof CutTask cut) {
                for (int i = 0; i < lineParts.size(); i++) {
                    if (cut.isCut(i) && !gone.contains(lineParts.get(i))) {
                        drop(lineParts.get(i));
                        Audio.play(Audio.Sfx.SCRAPE);
                    }
                }
            }
            if (task instanceof PullTask) {
                picture();
            }
            checkTask();
        }
    }

    @Override
    public void mouseReleased(double x, double y) {
        down = false;
        if (task != null && leaving <= 0 && canWork()) {
            task.release();
            if (task instanceof HoldTask && task.isDone()) {
                // The extractor squirts into the bin.
                for (int i = 0; i < 14; i++) {
                    drops.add(new double[] {x, y, -i * 0.03});
                }
            }
            picture();
            checkTask();
        }
    }

    private void checkTask() {
        if (task != null && task.isDone()) {
            finish(tool, task.getMistakes());
        }
    }

    @Override
    protected void update(double seconds) {
        settled += seconds;
        armed = Math.max(0, armed - seconds);
        for (Flying piece : flying) {
            piece.age += seconds;
        }
        for (Flying piece : flying) {
            if (piece.age < FLIGHT) {
                continue;
            }
            if (piece.garnish) {
                tray.add(piece);
            } else {
                binned++;
            }
        }
        flying.removeIf(piece -> piece.age >= FLIGHT);
        for (double[] flake : flakes) {
            flake[3] += 700 * seconds;
            flake[0] += flake[2] * seconds;
            flake[1] += flake[3] * seconds;
            flake[4] += seconds;
        }
        flakes.removeIf(flake -> flake[4] >= 0.6);
        drops.forEach(drop -> drop[2] += seconds);
        drops.removeIf(drop -> drop[2] >= FLIGHT);
        burst = Math.max(0, burst - seconds);
        if (tossed != null) {
            tossedAge += seconds;
            if (tossedAge >= FLIGHT) {
                tossed = null;
                binned++;
            }
        }
        snipWord[2] = Math.max(0, snipWord[2] - seconds);
        if (leaving > 0) {
            leaving -= seconds;
            if (leaving <= 0) {
                moveOn();
            }
        } else if (task != null && canWork()) {
            int before = task.getMistakes();
            double level = level();
            task.update(seconds);
            if (task instanceof HoldTask && task.getMistakes() > before) {
                complain("It burst! Let go sooner");
                splash();
            }
            if (level() != level) {
                picture();
            }
        }
    }

    private void splash() {
        burst = BURST;
        splats.clear();
        for (int i = 0; i < 70; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double far = Math.sqrt(random.nextDouble());
            splats.add(new double[] {Math.cos(angle) * far * 240, Math.sin(angle) * far * 130,
                parts.cell * (1 + random.nextInt(2)) * 0.8});
        }
    }

    @Override
    protected void drawScene(GraphicsContext g) {
        PrepArt.kitchen(g, state.getClock().getPhase());
    }

    @Override
    protected void draw(GraphicsContext g) {
        if (showsJob()) {
            super.draw(g);
            if (tool == PrepStep.SCALE && showsCover() && progress() >= HUNT) {
                leftOver().forEach(cell -> PrepArt.glint(g, cell[0], cell[1], settled));
            }
            drawSplash(g);
            if (settled >= FLOP) {
                drawTargets(g);
            }
        } else {
            drawScene(g);
            drawViewed(g);
        }
        drawTools(g);
        PrepArt.bin(g, binned);
        if (showsJob()) {
            if (keepsGarnish()) {
                PrepArt.tray(g);
                tray.forEach(piece -> drawPiece(g, piece, 1));
            }
            drawFlying(g);
        }
        drawBucket(g);
        drawPrepared(g);
        drawTossed(g);
        if (armed > 0) {
            drawBinQuestion(g);
        }
        if (hidesCursor()) {
            // The extractor stays open in the hand; what it draws up shows in its glass.
            boolean extracting = tool == PrepStep.SQUEEZE;
            ToolArt.cursor(g, tool, mouseX, mouseY, down && !extracting);
            if (extracting) {
                ToolArt.fill(g, mouseX, mouseY, level(), liquid());
            }
        }
        if (snipWord[2] > 0) {
            PixelText.shadowed(g, "Snip!", snipWord[0],
                    snipWord[1] - (0.5 - snipWord[2]) * 40 - 21, 3, Color.web("#c8481a"),
                    TextAlignment.CENTER);
        }
    }

    /** What is still in the bucket, shown the way the dock shows a storage. */
    private void drawBucket(GraphicsContext g) {
        Hud.storage(g, 12, (bucketFolded ? "+ " : "- ") + "Left in bucket", state.getBag().size(),
                state.getBag().getCapacity(), Color.web("#378add"));
        if (bucketFolded) {
            return;
        }
        Map<FishSpecies, Integer> kinds = kinds();
        if (kinds.isEmpty()) {
            return;
        }
        double width = listWidth(kinds);
        Hud.storageRows(g, LIST_TOP, rows(kinds, shown(kinds)), width);
        int onBoard = showsJob() ? shown(kinds).indexOf(current()) : -1;
        if (onBoard >= 0 && leaving <= 0) {
            g.setStroke(Color.web("#ffd757"));
            g.setLineWidth(2);
            g.strokeRect(13, LIST_TOP + 2 + onBoard * ROW_H, width - 2, ROW_H);
        }
        if (kinds.size() > ROWS) {
            g.setFill(Color.web("#2a1a18", 0.5));
            double high = shown(kinds).size() * ROW_H + 4;
            g.fillRect(16 + width, LIST_TOP, MORE_W, high);
            PixelText.shadowed(g, ">>", 16 + width + MORE_W / 2, LIST_TOP + high / 2 - 7, 2,
                    Color.WHITE, TextAlignment.CENTER);
        }
    }

    private static List<Hud.Row> rows(Map<FishSpecies, Integer> kinds, List<FishSpecies> names) {
        return names.stream()
                .map(kind -> new Hud.Row(kind, kind.getDisplayName(), kinds.get(kind), false))
                .toList();
    }

    /** @return width of the list, wide enough for the longest name on any page */
    private static double listWidth(Map<FishSpecies, Integer> kinds) {
        return Hud.rowsWidth(rows(kinds, List.copyOf(kinds.keySet())));
    }

    /** @return how many of each species are prepared, in the order they were finished */
    private Map<FishSpecies, Integer> preparedKinds() {
        Map<FishSpecies, Integer> kinds = new LinkedHashMap<>();
        state.getPreparedFish().getItems()
                .forEach(each -> kinds.merge(each.species(), 1, Integer::sum));
        return kinds;
    }

    private List<Hud.Row> preparedRows(Map<FishSpecies, Integer> kinds, List<FishSpecies> names) {
        return names.stream()
                .map(kind -> new Hud.Row(kind, kind.getDisplayName(), kinds.get(kind), false,
                        FishParts.prepared(kind, 0)))
                .toList();
    }

    private static List<FishSpecies> paged(Map<FishSpecies, Integer> kinds, int page) {
        List<FishSpecies> all = List.copyOf(kinds.keySet());
        int pages = Math.max(1, (all.size() + ROWS - 1) / ROWS);
        int from = page % pages * ROWS;
        return all.subList(from, Math.min(all.size(), from + ROWS));
    }

    private String preparedTitle() {
        return (preparedFolded ? "+ " : "- ") + "Prepared fish";
    }

    /** @return left edge of the prepared list, which ends at the right of the screen */
    private double preparedLeft() {
        Map<FishSpecies, Integer> kinds = preparedKinds();
        String title = preparedTitle() + " " + state.getPreparedFish().size() + "/"
                + state.getPreparedFish().getCapacity();
        double width = Math.max(PixelText.width(title, 2),
                Hud.rowsWidth(preparedRows(kinds, List.copyOf(kinds.keySet()))));
        return WIDTH - 10 - width;
    }

    /** The prepared fish, listed at the top right the way the bucket is at the top left. */
    private void drawPrepared(GraphicsContext g) {
        double left = preparedLeft();
        Map<FishSpecies, Integer> kinds = preparedKinds();
        double width = WIDTH - 10 - left;
        g.save();
        // The HUD draws its storages 12 from the left.
        g.translate(left - 12, 0);
        Hud.storage(g, 12, preparedTitle(), state.getPreparedFish().size(),
                state.getPreparedFish().getCapacity(), Color.web("#e8913a"));
        if (!preparedFolded && !kinds.isEmpty()) {
            List<FishSpecies> names = paged(kinds, preparedPage);
            Hud.storageRows(g, LIST_TOP, preparedRows(kinds, names), width);
            int onBoard = viewed == null ? -1 : names.indexOf(viewed.species());
            if (onBoard >= 0) {
                g.setStroke(Color.web("#ffd757"));
                g.setLineWidth(2);
                g.strokeRect(13, LIST_TOP + 2 + onBoard * ROW_H, width - 2, ROW_H);
            }
        }
        g.restore();
        if (!preparedFolded && kinds.size() > ROWS) {
            double high = paged(kinds, preparedPage).size() * ROW_H + 4;
            g.setFill(Color.web("#2a1a18", 0.5));
            g.fillRect(left - 4 - MORE_W, LIST_TOP, MORE_W, high);
            PixelText.shadowed(g, ">>", left - 4 - MORE_W / 2, LIST_TOP + high / 2 - 7, 2,
                    Color.WHITE, TextAlignment.CENTER);
        }
    }

    /**
     * A click on the prepared list: a name lays that fish on the board, the arrows turn the page.
     *
     * @return true if the click was on the list
     */
    private boolean pickFromPrepared(double x, double y) {
        if (preparedFolded || y < LIST_TOP + 2 || y >= LIST_TOP + 2 + ROWS * ROW_H) {
            return false;
        }
        Map<FishSpecies, Integer> kinds = preparedKinds();
        List<FishSpecies> names = paged(kinds, preparedPage);
        double left = preparedLeft();
        if (kinds.size() > ROWS && x >= left - 4 - MORE_W && x < left) {
            preparedPage++;
            Audio.play(Audio.Sfx.CLICK);
            return true;
        }
        int row = (int) ((y - LIST_TOP - 2) / ROW_H);
        if (x < left || row >= names.size()) {
            return false;
        }
        if (task != null) {
            task.release();
        }
        // the one with the fewest stars is the one worth throwing away
        viewed = state.getPreparedFish().getItems().stream()
                .filter(each -> each.species() == names.get(row))
                .min(Comparator.comparingInt(PreparedFish::stars))
                .orElse(null);
        armed = 0;
        Audio.play(Audio.Sfx.CLICK);
        return true;
    }

    /** The prepared fish picked from the list, or an empty board. */
    private void drawViewed(GraphicsContext g) {
        if (viewed == null) {
            PixelText.shadowed(g, "Prepared fish", BOARD_X, 57, 2.5, Color.WHITE,
                    TextAlignment.CENTER);
            return;
        }
        Image meat = FishParts.prepared(viewed.species(), viewed.skin());
        double scale = Math.min(360 / meat.getWidth(), 200 / meat.getHeight());
        g.drawImage(meat, BOARD_X - meat.getWidth() * scale / 2,
                BOARD_Y - meat.getHeight() * scale / 2, meat.getWidth() * scale,
                meat.getHeight() * scale);
        PixelText.shadowed(g, "Prepared fish: " + viewed.species().getDisplayName(), BOARD_X, 57,
                2.5, Color.WHITE, TextAlignment.CENTER);
    }

    private void drawTossed(GraphicsContext g) {
        if (tossed == null) {
            return;
        }
        double t = tossedAge / FLIGHT;
        double wide = 200 * (1 - 0.9 * t);
        double high = wide * tossed.getHeight() / tossed.getWidth();
        g.drawImage(tossed, BOARD_X + (PrepArt.BIN_X - BOARD_X) * t - wide / 2,
                BOARD_Y + (PrepArt.BIN_Y - BOARD_Y) * t - Math.sin(t * Math.PI) * 120 - high / 2,
                wide, high);
    }

    /** The first press asks, the second throws away what is on the board. */
    private void askOrThrow() {
        if (thrown || tossed != null || viewed == null && fish == null) {
            return;
        }
        if (armed <= 0) {
            armed = SURE;
        } else if (viewed == null) {
            throwAway();
        } else {
            tossed = FishParts.prepared(viewed.species(), viewed.skin());
            tossedAge = 0;
            state.getPreparedFish().remove(viewed);
            viewed = null;
            armed = 0;
            Audio.play(Audio.Sfx.SCRAPE);
        }
    }

    /** @return how many of each species are in the bucket, in the order they were caught */
    private Map<FishSpecies, Integer> kinds() {
        Map<FishSpecies, Integer> kinds = new LinkedHashMap<>();
        state.getBag().getItems().forEach(each -> kinds.merge(each.species(), 1, Integer::sum));
        return kinds;
    }

    /** @return the species on the page of the list that is showing */
    private List<FishSpecies> shown(Map<FishSpecies, Integer> kinds) {
        List<FishSpecies> all = List.copyOf(kinds.keySet());
        int pages = Math.max(1, (all.size() + ROWS - 1) / ROWS);
        int from = page % pages * ROWS;
        return all.subList(from, Math.min(all.size(), from + ROWS));
    }

    /**
     * A click on the bucket list: a name puts that species on the board, the arrows turn the page.
     *
     * @return true if the click was on the list
     */
    private boolean pickFromBucket(double x, double y) {
        if (bucketFolded || y < LIST_TOP + 2 || y >= LIST_TOP + 2 + ROWS * ROW_H) {
            return false;
        }
        Map<FishSpecies, Integer> kinds = kinds();
        List<FishSpecies> names = shown(kinds);
        double width = listWidth(kinds);
        if (kinds.size() > ROWS && x >= 16 + width && x <= 16 + width + MORE_W) {
            page++;
            Audio.play(Audio.Sfx.CLICK);
            return true;
        }
        int row = (int) ((y - LIST_TOP - 2) / ROW_H);
        if (x < 12 || x > 12 + width || row >= names.size()) {
            return false;
        }
        viewed = null;
        armed = 0;
        // the one already on the board keeps the work done on it
        if (fish == null || names.get(row) != current()) {
            state.getBag().getItems().stream()
                    .filter(each -> each.species() == names.get(row))
                    .findFirst()
                    .ifPresent(this::newJob);
            Audio.play(Audio.Sfx.CLICK);
        }
        return true;
    }

    /** X does what a click on the bin does: the first press asks, the second throws the creature away. */
    @Override
    public void keyPressed(javafx.scene.input.KeyCode key) {
        if (key == javafx.scene.input.KeyCode.X && leaving <= 0) {
            askOrThrow();
            return;
        }
        super.keyPressed(key);
    }

    private static boolean onBin(double x, double y) {
        return x >= BIN_LEFT && x <= BIN_LEFT + BIN_W && y >= BIN_TOP && y <= BIN_TOP + BIN_H;
    }

    /** The creature on the board goes in the bin: nothing is made of it and nothing is paid. */
    private void throwAway() {
        if (rest == null) {
            rest = parts.rest(gone, false);
        }
        double middleX = parts.left + parts.width / 2;
        double middleY = parts.top + parts.height / 2;
        Flying whole = new Flying(rest, middleX, middleY);
        whole.endScale = 0.08;
        flying.add(whole);
        state.getBag().remove(fish);
        thrown = true;
        tool = null;
        task = null;
        armed = 0;
        leaving = LEAVING;
        Audio.play(Audio.Sfx.SCRAPE);
    }

    /** A ring round the bin and the question, between the first click on it and the second. */
    private void drawBinQuestion(GraphicsContext g) {
        g.setLineWidth(3);
        g.setStroke(Color.web("#e8554a"));
        g.strokeRoundRect(BIN_LEFT, BIN_TOP, BIN_W, BIN_H, 18, 18);
        KitchenArt.bubble(g, BIN_LEFT + BIN_W / 2, BIN_TOP);
        PixelText.heading(g, "Throw it away?", 861, 331, 1.75, 164, Color.web("#c8341c"));
        PixelText.heading(g, "Click or press X again = yes", 861, 350, 1.25, 164, Color.web("#4a2416"));
    }

    private Color liquid() {
        return Color.web(venomous() ? VENOM_COLOR : INK_COLOR);
    }

    private void drawSplash(GraphicsContext g) {
        if (burst <= 0) {
            return;
        }
        double[] middle = spot(opening.sac());
        g.save();
        g.setGlobalAlpha(Math.min(1, burst / 1.2));
        g.setFill(liquid());
        for (double[] splat : splats) {
            g.fillRect(middle[0] + splat[0], middle[1] + splat[1], splat[2], splat[2]);
        }
        g.restore();
    }

    private void drawFlying(GraphicsContext g) {
        for (double[] flake : flakes) {
            g.save();
            g.setGlobalAlpha(1 - flake[4] / 0.6);
            PrepArt.flake(g, flake[0], flake[1], 7, coverColor(), flake[2] > 0);
            g.restore();
        }
        for (Flying piece : flying) {
            drawPiece(g, piece, piece.age / FLIGHT);
        }
        g.setFill(liquid());
        for (double[] drop : drops) {
            double t = drop[2] / FLIGHT;
            if (t >= 0) {
                g.fillRect(drop[0] + (PrepArt.BIN_X - drop[0]) * t,
                        drop[1] + (PrepArt.BIN_Y - drop[1]) * t - Math.sin(t * Math.PI) * 120,
                        9, 9);
            }
        }
    }

    /** How much to shrink a cut part so that it fits its place on the garnish plate. */
    private double fitScale(Image image) {
        PixelReader pixels = image.getPixelReader();
        int left = (int) image.getWidth();
        int right = 0;
        int top = (int) image.getHeight();
        int bottom = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (pixels.getArgb(x, y) >>> 24 > 0) {
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                    top = Math.min(top, y);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        double width = (right - left + 1) * parts.width / image.getWidth();
        double height = (bottom - top + 1) * parts.height / image.getHeight();
        return Math.min(0.4, Math.min(70 / width, 56 / height));
    }

    /** One thrown piece, {@code t} of the way from where it was cut off to where it lands. */
    private void drawPiece(GraphicsContext g, Flying piece, double t) {
        double x = piece.fromX + (piece.toX - piece.fromX) * t;
        double y = piece.fromY + (piece.toY - piece.fromY) * t - Math.sin(t * Math.PI) * 120;
        double shrink = 1 - (1 - piece.endScale) * t;
        g.save();
        g.translate(x, y);
        g.rotate(t * 360);
        g.scale(shrink, shrink);
        if (piece.image == null) {
            PrepArt.looseWorm(g, greenWorms);
        } else {
            // The picture covers the whole creature, so shift the part to the middle.
            g.drawImage(piece.image, parts.left - piece.anchorX, parts.top - piece.anchorY,
                    parts.width, parts.height);
        }
        g.restore();
    }

    private void drawTargets(GraphicsContext g) {
        if (task instanceof CutTask cut) {
            for (int i = 0; i < cutLines.size(); i++) {
                if (!cut.isCut(i)) {
                    PrepArt.cutLine(g, cutLines.get(i));
                }
            }
        } else if (task instanceof SnipTask snip) {
            drawDashes(g, snip.getDone());
        } else if (task instanceof PullTask pull) {
            for (double[] spot : pull.getTargets()) {
                drawPick(g, pull, spot);
            }
        } else if (task instanceof HoldTask hold && !hold.isDone()) {
            // Above the food, where the tool in the hand does not cover it.
            g.setFill(Hud.INK);
            g.fillRect(396, 96, 208, 22);
            g.setFill(Color.web("#5c9a52"));
            g.fillRect(400 + 200 * HoldTask.ENOUGH, 100, 200 * (1 - HoldTask.ENOUGH), 14);
            g.setFill(Color.web("#fff4e0"));
            g.fillRect(400, 103, 200 * hold.getLevel(), 8);
        }
    }

    /** Dashes on the creature's own pixel grid, exactly where it will open. */
    private void drawDashes(GraphicsContext g, int done) {
        boolean flash = System.currentTimeMillis() / 300 % 2 == 0;
        double cell = parts.cell;
        double in = Math.max(1, Math.floor(cell * 0.16));
        for (int k = done; k < opening.cuts().size(); k++) {
            List<int[]> line = opening.cuts().get(k);
            for (int i = 0; i < line.size(); i++) {
                if (i % 3 == 2) {
                    continue;
                }
                double x = parts.left + line.get(i)[0] * cell;
                double y = parts.top + line.get(i)[1] * cell;
                g.setFill(Color.web("#8a5200"));
                g.fillRect(x + in, y + in, cell - 2 * in, cell - 2 * in);
                g.setFill(Color.web(k > done ? "#c89a2a" : flash ? "#ffe94a" : "#fff7b0"));
                g.fillRect(x + in, y + in, cell - 2 * in, cell - 3 * in);
            }
        }
    }

    private void drawPick(GraphicsContext g, PullTask pull, double[] spot) {
        boolean held = pull.getHeld() == spot;
        double x = held ? mouseX : spot[0];
        double y = held ? mouseY : spot[1];
        int index = painted.indexOf(spot);
        if (index >= 0) {
            if (held) {
                // The thing itself comes out with the tweezers.
                g.drawImage(paintedThing(index), parts.left + mouseX - spot[0],
                        parts.top + mouseY - spot[1], parts.width, parts.height);
            } else if (System.currentTimeMillis() / 300 % 2 == 0) {
                g.setFill(Color.web("#ffe94a"));
                g.fillRect(spot[0] - 4, spot[1] - 4, 8, 8);
            }
            return;
        }
        switch (current()) {
            case OYSTER -> PrepArt.shellBit(g, x, y);
            default -> {
                if (held) {
                    PrepArt.pulledWorm(g, greenWorms, spot[0], spot[1], mouseX, mouseY);
                } else {
                    PrepArt.worm(g, greenWorms, x, y, pull.outness(spot));
                }
            }
        }
    }

    private void drawTools(GraphicsContext g) {
        PrepStep[] shown = PrepStep.values();
        for (int i = 0; i < shown.length; i++) {
            PrepStep step = shown[i];
            double y = TOOL_Y + i * TOOL_GAP;
            boolean on = canWork();
            PrepArt.toolCard(g, step, TOOL_X, y, on && step == tool, on && job.needs(step),
                    on && job.isDone(step));
        }
    }
}
