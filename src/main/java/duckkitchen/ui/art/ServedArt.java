package duckkitchen.ui.art;

import duckkitchen.logic.cooking.CookMethod;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.cooking.Soup;
import duckkitchen.logic.creature.FishSpecies;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Finished dishes with their flag and sauce cups, and single fried pieces. Each picture is made
 * once and kept. A dish drawn at unit 1 is about 160 points wide.
 */
public final class ServedArt {
    private static final int WIDE = 420;
    private static final int HIGH = 300;
    private static final int MIDDLE_X = 200;
    private static final int MIDDLE_Y = 192;
    private static final Map<String, Image> CACHE = new HashMap<>();
    /** The part of each picture that has something in it: left, top, right, bottom. */
    private static final Map<Image, int[]> FILLED = new HashMap<>();

    private ServedArt() {
    }

    /**
     * @param x middle of the food
     * @param y middle of the food; the flag stands above it
     * @param sauces true to set the dish's sauce cups beside it
     */
    public static void draw(GraphicsContext g, Recipe recipe, double x, double y, double unit,
            boolean sauces) {
        put(g, picture(recipe, unit, sauces), x, y, unit);
    }

    /**
     * The same dish with everything on it, flag and cups too, centred on the point.
     *
     * @param x middle of the whole picture
     * @param y middle of the whole picture
     */
    public static void centred(GraphicsContext g, Recipe recipe, double x, double y, double unit,
            boolean sauces) {
        centred(g, recipe, x, y, unit, sauces, false);
    }

    /** As above; {@code unfound} paints it in the dark tones of a creature not yet found. */
    public static void centred(GraphicsContext g, Recipe recipe, double x, double y, double unit,
            boolean sauces, boolean unfound) {
        Image image = picture(recipe, unit, sauces);
        int[] box = FILLED.computeIfAbsent(image, ServedArt::filled);
        put(g, unfound ? Silhouette.of(image) : image, x - ((box[0] + box[2]) / 2.0 - MIDDLE_X) * unit / 2,
                y - ((box[1] + box[3]) / 2.0 - MIDDLE_Y) * unit / 2, unit);
    }

    private static Image picture(Recipe recipe, double unit, boolean sauces) {
        FishSpecies f = recipe.species();
        if (recipe.method() == CookMethod.SASHIMI) {
            return made("sashimi" + f, () -> DishArt.sashimi(f), f, false, sauces, unit);
        } else if (recipe.method() == CookMethod.GRILL) {
            return made("grill" + f, () -> GrillArt.dish(f), f, false, sauces, unit);
        } else if (recipe.method() == CookMethod.TEMPURA) {
            return made("fried" + f, () -> DishArt.dish(f), f, false, sauces, unit);
        }
        Soup soup = recipe.soup();
        return made(soup.name() + f, () -> DishArt.soup(soup, f), f, true, true, unit);
    }

    static int[] filled(Image image) {
        int wide = (int) image.getWidth();
        int high = (int) image.getHeight();
        int[] box = {wide, high, 0, 0};
        for (int y = 0; y < high; y++) {
            for (int x = 0; x < wide; x++) {
                if (image.getPixelReader().getArgb(x, y) >>> 24 != 0) {
                    box[0] = Math.min(box[0], x);
                    box[1] = Math.min(box[1], y);
                    box[2] = Math.max(box[2], x + 1);
                    box[3] = Math.max(box[3], y + 1);
                }
            }
        }
        return box;
    }

    /**
     * A fried dish that did not come out golden, in the colour it did come out.
     *
     * @param done 0 raw, 2 too dark, 3 burnt
     */
    public static void spoiled(GraphicsContext g, FishSpecies f, double x, double y, int done) {
        FlagArt.draw(g, f, x - 165, y - 172, 28, 3);
        if (FriedDishArt.has(f)) {
            FriedDishArt.draw(g, f, x, y - 40, 4, done, 99);
            return;
        }
        Solid plate = new Solid(88, 40);
        plate.oval("#dfe6ea", 0.04, 44, 20, 41, 15);
        plate.oval("#f6f8fa", 0.04, 44, 19, 34, 11);
        plate.show(g, x, y + 26, 4);
        for (int i = 0; i < 4; i++) {
            piece(g, f, x - 99 + i * 66, y + 6 + i % 2 * 26, 84, i % 2 == 0 ? -14 : 10, done);
        }
    }

    /** A soup in its pot. */
    public static void soup(GraphicsContext g, Soup soup, FishSpecies f, double x, double y,
            double unit) {
        put(g, made(soup.name() + f, () -> DishArt.soup(soup, f), f, true, true, unit), x, y, unit);
    }

    private static Image made(String name, Supplier<Solid> food, FishSpecies f, boolean pot,
            boolean sauces, double unit) {
        boolean small = unit < 1.5;
        return CACHE.computeIfAbsent(name + small + sauces,
                key -> paint(food.get(), f, pot, sauces, small));
    }

    private static void put(GraphicsContext g, Image image, double x, double y, double unit) {
        double scale = unit / 2;
        g.drawImage(image, x - MIDDLE_X * scale, y - MIDDLE_Y * scale, WIDE * scale, HIGH * scale);
    }

    private static Image paint(Solid dish, FishSpecies f, boolean pot, boolean sauces, boolean small) {
        Canvas canvas = new Canvas(WIDE, HIGH);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setImageSmoothing(false);
        double x = MIDDLE_X - (sauces && !dish.sauces.isEmpty() ? 20 : 0);
        int points = small ? 2 : 3;
        if (!pot) {
            // Behind the food on a plate.
            FlagArt.draw(g, f, x - 122, MIDDLE_Y - 172, 28, points);
        }
        dish.show(g, x, MIDDLE_Y, 2);
        if (pot) {
            // Stuck down into the broth.
            FlagArt.draw(g, f, x - 110, MIDDLE_Y - 156, 18, points);
        }
        for (int i = 0; sauces && i < dish.sauces.size(); i++) {
            Solid cup = new Solid(30, 20);
            cup.oval("#e8ecf0", 0.04, 15, 10, 13, 8);
            cup.oval(dish.sauces.get(i), 0.1, 15, 9, 9, 5);
            cup.show(g, x + 180, MIDDLE_Y + 64 - i * 52, 2);
        }
        SnapshotParameters clear = new SnapshotParameters();
        clear.setFill(Color.TRANSPARENT);
        return canvas.snapshot(clear, null);
    }

    /**
     * A single piece in its batter.
     *
     * @param tone 0 raw batter, 1 golden, 2 deep, 3 burnt
     * @param length points across
     */
    static void piece(GraphicsContext g, FishSpecies f, double x, double y, double length, double turn,
            int tone) {
        Image image = CACHE.computeIfAbsent("piece" + f + tone, key -> toned(DishArt.fried(f).img(), tone));
        // Five points a cell; the width in cells of a piece is 46.
        double size = length * 1.2 / 46;
        double wide = image.getWidth() * size;
        double high = image.getHeight() * size;
        g.save();
        g.translate(x, y);
        g.rotate(turn);
        g.drawImage(image, -wide / 2, -high / 2, wide, high);
        g.restore();
    }

    /** The golden picture washed towards raw batter, deep fried or burnt. */
    private static Image toned(Image golden, int tone) {
        if (tone == 1) {
            return golden;
        }
        int wash = CellGrid.argb(tone == 0 ? "#fff0c0" : tone == 2 ? "#8c4408" : "#241408");
        double much = tone == 0 ? 0.6 : tone == 2 ? 0.4 : 0.75;
        int wide = (int) golden.getWidth();
        int high = (int) golden.getHeight();
        WritableImage out = new WritableImage(wide, high);
        PixelWriter writer = out.getPixelWriter();
        for (int x = 0; x < wide; x++) {
            for (int y = 0; y < high; y++) {
                int argb = golden.getPixelReader().getArgb(x, y);
                writer.setArgb(x, y, argb == 0 || argb == Solid.DARK ? argb : CellGrid.mix(argb, wash, much));
            }
        }
        return out;
    }
}
