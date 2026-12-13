package duckkitchen.ui.core;

import duckkitchen.logic.game.GameState;
import duckkitchen.logic.prep.DragTask;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/**
 * Full screen job on the cutting board: drag over the food until it is all covered. Preparing and
 * cooking both extend this.
 */
public abstract class DragScreen extends BaseScreen {

    private static final double CENTER_X = 500;
    private static final double CENTER_Y = 285;
    private static final double RADIUS_X = 270;
    private static final double RADIUS_Y = 110;
    private static final double CELL = 30;
    private static final double BRUSH = 34;

    private final List<double[]> cells = new ArrayList<>();
    private DragTask task;
    private double lastX;
    private double lastY;
    private long lastTime;
    private long lastScrape;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     */
    protected DragScreen(Navigator navigator, GameState state) {
        super(navigator, state);
        for (double y = CENTER_Y - RADIUS_Y; y <= CENTER_Y + RADIUS_Y; y += CELL) {
            for (double x = CENTER_X - RADIUS_X; x <= CENTER_X + RADIUS_X; x += CELL) {
                double u = (x - CENTER_X) / RADIUS_X;
                double v = (y - CENTER_Y) / RADIUS_Y;
                if (u * u + v * v <= 1) {
                    cells.add(new double[] {x, y});
                }
            }
        }
        restart();
    }

    /**
     * Gives the job a new shape, for food that is not the default oval.
     *
     * @param shape middle of each cell, drawn in this order
     */
    protected final void setCells(List<double[]> shape) {
        cells.clear();
        cells.addAll(shape);
        restart();
    }

    /**
     * Draws one cell that is still to be done.
     *
     * @param g where to draw
     * @param cell its middle
     */
    protected void drawCell(GraphicsContext g, double[] cell) {
        g.setFill(coverColor());
        g.fillOval(cell[0] - 12, cell[1] - 10, 24, 20);
    }

    /**
     * Called for each cell the first time it is dragged over.
     *
     * @param cell its middle
     */
    protected void scraped(double[] cell) {
    }

    /** @return the cells still to be done */
    protected final List<double[]> leftOver() {
        return java.util.stream.IntStream.range(0, cells.size())
                .filter(i -> !task.isCellDone(i))
                .mapToObj(cells::get)
                .toList();
    }

    /** Starts the job again, for the next fish. */
    protected final void restart() {
        task = new DragTask(cells.size());
    }

    /**
     * Called once when the food is covered.
     *
     * @param perfect true if the player was never too rough
     */
    protected abstract void complete(boolean perfect);

    /**
     * Draws the bar above the title.
     *
     * @param g where to draw
     */
    protected abstract void drawBar(GraphicsContext g);

    /** @return title shown above the board */
    protected abstract String title();

    /**
     * Draws the food under the cells.
     *
     * @param g where to draw
     * @param x middle of the board
     * @param y middle of the board
     */
    protected abstract void drawFood(GraphicsContext g, double x, double y);

    /** @return colour of the part still to be done */
    protected abstract Color coverColor();

    /** @return true while the part still to be done is drawn over the food */
    protected boolean showsCover() {
        return true;
    }

    /** @return share of the current job done, 0 to 1 */
    protected double progress() {
        return task.getProgress();
    }

    /** @return true while the current job has no mistake */
    protected boolean clean() {
        return task.isPerfect();
    }

    @Override
    public void mousePressed(double x, double y) {
        lastX = x;
        lastY = y;
        lastTime = System.nanoTime();
    }

    @Override
    public void mouseDragged(double x, double y) {
        long now = System.nanoTime();
        double seconds = Math.max((now - lastTime) / 1e9, 0.008);
        double speed = Math.hypot(x - lastX, y - lastY) / seconds;
        int damageBefore = task.getDamage();
        int[] under = touched(lastX, lastY, x, y);
        for (int cell : under) {
            if (!task.isCellDone(cell)) {
                scraped(cells.get(cell));
            }
        }
        task.drag(under, speed, seconds);
        lastX = x;
        lastY = y;
        lastTime = now;
        if (task.getDamage() > damageBefore) {
            showMessage("Easy! You are dragging too fast");
            Audio.play(Audio.Sfx.ERROR);
        } else if (now - lastScrape > 350_000_000L) {
            lastScrape = now;
            Audio.play(Audio.Sfx.SCRAPE);
        }
        if (task.isDone()) {
            boolean perfect = task.isPerfect();
            restart();
            complete(perfect);
        }
    }

    /** Cells near any point of the stroke, so a quick move does not skip over them. */
    private int[] touched(double x1, double y1, double x2, double y2) {
        int steps = 1 + (int) (Math.hypot(x2 - x1, y2 - y1) / (BRUSH / 2));
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < cells.size(); i++) {
            for (int s = 0; s <= steps; s++) {
                double x = x1 + (x2 - x1) * s / steps;
                double y = y1 + (y2 - y1) * s / steps;
                if (Math.hypot(cells.get(i)[0] - x, cells.get(i)[1] - y) <= BRUSH) {
                    result.add(i);
                    break;
                }
            }
        }
        return result.stream().mapToInt(Integer::intValue).toArray();
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ESCAPE) {
            leave();
        }
    }

    /** Goes back without finishing. */
    protected void leave() {
        navigator.showDock();
    }

    @Override
    protected void update(double seconds) {
    }

    /**
     * Draws what is behind the food: the room and the cutting board.
     *
     * @param g where to draw
     */
    protected void drawScene(GraphicsContext g) {
        Hud.planks(g, 0, 0, WIDTH, HEIGHT, "#7d5230", "#5f3d22", 60);
        Hud.board(g, 130, 90, 740, 390);
    }

    @Override
    protected void draw(GraphicsContext g) {
        drawScene(g);
        drawFood(g, CENTER_X, CENTER_Y);

        for (int i = 0; showsCover() && i < cells.size(); i++) {
            if (!task.isCellDone(i)) {
                drawCell(g, cells.get(i));
            }
        }

        drawBar(g);
        PixelText.shadowed(g, title(), CENTER_X, 57, 2.5, Color.WHITE, TextAlignment.CENTER);
    }
}
