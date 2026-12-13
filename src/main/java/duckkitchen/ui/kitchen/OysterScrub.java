package duckkitchen.ui.kitchen;

import duckkitchen.ui.art.SashimiArt;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** An oyster in its shell, muddy: the brush is dragged over every patch of mud until it is gone. */
final class OysterScrub {

    /** Where the mud sits on the board. */
    static final double[][] MUD = {
        {330, 220}, {420, 170}, {530, 160}, {650, 190}, {710, 300}, {640, 400}, {520, 420},
        {390, 400}, {310, 330}, {500, 300}};
    private static final double REACH = 62;
    /** How far the brush must travel over a patch to clear it. */
    private static final double TRAVEL = 160;

    private final double[] clean = new double[MUD.length];
    private double lastX;
    private double lastY;
    private double stroke;

    /** The mouse went down: the next move is measured from here. */
    void press(double x, double y) {
        lastX = x;
        lastY = y;
    }

    /**
     * The brush moved with the button down.
     *
     * @return true if it rubbed some mud
     */
    boolean drag(double x, double y) {
        double moved = Math.hypot(x - lastX, y - lastY);
        lastX = x;
        lastY = y;
        boolean rubbed = false;
        for (int i = 0; i < MUD.length; i++) {
            if (clean[i] < 1 && Math.hypot(x - MUD[i][0], y - MUD[i][1]) < REACH) {
                clean[i] = Math.min(1, clean[i] + moved / TRAVEL);
                rubbed = true;
            }
        }
        stroke += rubbed ? moved : 0;
        if (stroke > 90) {
            stroke = 0;
            return true;
        }
        return false;
    }

    boolean isClean() {
        for (double each : clean) {
            if (each < 1) {
                return false;
            }
        }
        return true;
    }

    void draw(GraphicsContext g) {
        g.drawImage(SashimiArt.closedOyster(), CookingScreen.BLOCK_X, CookingScreen.BLOCK_Y,
                CookingScreen.BLOCK_W, CookingScreen.BLOCK_H);
        for (int i = 0; i < MUD.length; i++) {
            if (clean[i] >= 1) {
                continue;
            }
            g.setGlobalAlpha(1 - clean[i] * 0.9);
            double x = Math.round(MUD[i][0] / 10) * 10;
            double y = Math.round(MUD[i][1] / 10) * 10;
            for (int[] cell : new int[][] {{-2, 0, 4}, {-1, -1, 3}, {-1, 1, 3}, {-3, 0, 1}, {2, 0, 1}}) {
                g.setFill(Color.web("#4a3624"));
                g.fillRect(x + cell[0] * 10 - 3, y + cell[1] * 10 - 3, cell[2] * 10 + 6, 16);
                g.setFill(Color.web("#6a5034"));
                g.fillRect(x + cell[0] * 10, y + cell[1] * 10, cell[2] * 10, 10);
            }
            g.setGlobalAlpha(1);
        }
    }
}
