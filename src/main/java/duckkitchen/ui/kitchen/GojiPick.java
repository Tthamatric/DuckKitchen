package duckkitchen.ui.kitchen;

import duckkitchen.logic.cooking.Ingredient;
import duckkitchen.ui.art.IngredientArt;
import duckkitchen.ui.art.TempuraArt;
import javafx.scene.canvas.GraphicsContext;

/** The goji twig on the board: every berry is picked off by hand and drops into a dish. */
final class GojiPick {

    /** Where the berries hang on the board, in the order of the twig. */
    static final double[][] BERRIES = {
        {320, 335}, {405, 385}, {480, 325}, {555, 390}, {630, 330}, {705, 375}};
    private static final double REACH = 34;
    private static final double DISH_X = 740;
    private static final double DISH_Y = 451;

    /** How far each berry has flown to the dish, 0 to 1; negative while it hangs. */
    private final double[] flown = {-1, -1, -1, -1, -1, -1};
    private double rest;

    /** @return true if a berry came off */
    boolean press(double x, double y) {
        for (int i = 0; i < BERRIES.length; i++) {
            if (flown[i] < 0 && Math.hypot(x - BERRIES[i][0], y - BERRIES[i][1]) < REACH) {
                flown[i] = 0;
                return true;
            }
        }
        return false;
    }

    /** @return true once every berry is in the dish and has been looked at for a moment */
    boolean tick(double seconds) {
        boolean all = true;
        for (int i = 0; i < flown.length; i++) {
            if (flown[i] >= 0) {
                flown[i] = Math.min(1, flown[i] + seconds * 2.5);
            }
            all &= flown[i] == 1;
        }
        rest = all ? rest + seconds : 0;
        return rest > 0.8;
    }

    void draw(GraphicsContext g) {
        g.drawImage(IngredientArt.whole(Ingredient.GOJI), CookingScreen.BLOCK_X,
                CookingScreen.BLOCK_Y, CookingScreen.BLOCK_W, CookingScreen.BLOCK_H);
        TempuraArt.oval(g, "#2a1c28", DISH_X, DISH_Y, 84, 28);
        TempuraArt.oval(g, "#f4ead0", DISH_X, DISH_Y, 80, 24);
        TempuraArt.oval(g, "#c8b894", DISH_X, DISH_Y, 64, 16);
        for (int i = 0; i < BERRIES.length; i++) {
            double t = Math.max(0, flown[i]);
            double x = BERRIES[i][0] + (DISH_X - 45 + i * 18 - BERRIES[i][0]) * t;
            double y = BERRIES[i][1] + (DISH_Y - 8 + i % 2 * 8 - BERRIES[i][1]) * t
                    - Math.sin(t * Math.PI) * 70;
            double wide = CookingScreen.BLOCK_W * (1 - 0.45 * t);
            double high = CookingScreen.BLOCK_H * (1 - 0.45 * t);
            g.drawImage(IngredientArt.berry(), x - wide / 2, y - high / 2, wide, high);
        }
    }
}
