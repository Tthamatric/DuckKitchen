package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Soup;
import duckkitchen.logic.creature.FishSpecies;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/** The pictures of the soup: pot, charcoal stove, ladle, salt and the served bowl. */
public final class BoilArt {

    /** Middle of the soup in the pot, and its two radii. */
    public static final double POT_X = 480;
    /** Screen height of the pot mouth. */
    public static final double POT_Y = 244;
    /** Half width of the pot mouth. */
    public static final double POT_RX = 95;
    /** Half height of the pot mouth. */
    public static final double POT_RY = 32;
    private static final Color BROTH = Color.web("#e4dcc6");

    private static final Image SALT = UtensilArt.saltShaker().sprite(56, 34, 0);
    /** Vegetable tab icon. */
    public static final Image VEG_ICON = vegIcon();
    /** Salt tab icon. */
    public static final Image SALT_ICON = SALT;

    private BoilArt() {
    }

    private static FishArt.B grid() {
        return new FishArt.B("#000000", null, "#000000");
    }

    private static int c(String hex) {
        return FishArt.c(hex);
    }

    private static Image vegIcon() {
        FishArt.B b = grid();
        b.ell(15, 20, 9, 8, c("#e83a28"));
        b.ell(12, 17, 3, 2, c("#ff8a68"));
        b.poly(c("#3f8f34"), 15, 15, 10, 11, 15, 12, 16, 8, 18, 12, 21, 12);
        b.poly(c("#ff8c1a"), 24, 9, 31, 8, 36, 27, 32, 27);
        b.line(26, 11, 32, 22, c("#ffc060"), 1);
        b.line(27, 9, 23, 3, c("#5cb040"), 2);
        b.line(28, 8, 30, 2, c("#3f8f34"), 2);
        b.poly(c("#e0281c"), 40, 13, 46, 16, 50, 26, 43, 22);
        b.line(40, 13, 38, 9, c("#3f8f34"), 2);
        return b.render();
    }

    /** Draws a picture by its middle, turned. */
    public static void at(GraphicsContext g, Image image, double x, double y, double width, double turn) {
        double height = width * 34 / 56;
        g.save();
        g.translate(x, y);
        g.rotate(turn);
        g.drawImage(image, -width / 2, -height / 2, width, height);
        g.restore();
    }

    /** A wooden table inside the board's frame. */
    public static void table(GraphicsContext g) {
        String[] wood = {"#c4935e", "#bb8954", "#c99a66", "#b8864f"};
        for (int row = 0, y = 98; y < 472; y += 54, row++) {
            int height = Math.min(54, 472 - y);
            rect(g, wood[row % 4], 138, y, 684, height);
            rect(g, "#dcb07a", 138, y, 684, 4);
            rect(g, "#86592f", 138, y + height - 4, 684, 4);
            rect(g, "#86592f", 138 + (row * 263 + 150) % 640, y, 4, height);
            for (int k = 0; k < 6; k++) {
                rect(g, "#a97a48", 150 + (row * 97 + k * 131) % 620,
                        y + 12 + (k * 19 + row * 7) % 30, 20 + k * 8, 4);
            }
        }
    }

    private static void rect(GraphicsContext g, String color, double x, double y, double w,
            double h) {
        g.setFill(Color.web(color));
        g.fillRect(x, y, w, h);
    }

    /** Rounds to the large square pixels of the stove and bowl. */
    static double px(double value) {
        return Math.round(value / 4) * 4;
    }

    /** A filled oval built from square pixels. */
    private static void oval(GraphicsContext g, String color, double x, double y, double rx,
            double ry) {
        for (double row = -ry; row < ry; row += 4) {
            double half = px(rx * Math.sqrt(Math.max(0, 1 - Math.pow((row + 2) / ry, 2))));
            if (half > 0) {
                rect(g, color, x - half, y + row, 2 * half, 4);
            }
        }
    }

    /** One row of a round body, shaded from a light on the left, with a dark edge. */
    /** The gas stove, flames flickering while the fire is on. */
    public static void stove(GraphicsContext g, boolean hot, double time) {
        int flame = hot ? (int) (time * 8) % 2 : -1;
        Solid.keep(g, "stove" + flame, () -> UtensilArt.stove(flame), 480, 414, 2.5);
    }

    /** The pot of stock on the stove; its mouth is at {@link #POT_X}, {@link #POT_Y}. */
    public static void potOnStove(GraphicsContext g, boolean hot, double time) {
        stove(g, hot, time);
        Solid.keep(g, "pot", () -> UtensilArt.pot("#8c9cac", "#e4dcc6"), 480, 280, 3);
    }

    /** Broth washing over the bottom of something floating in it. */
    public static void submerge(GraphicsContext g, double x, double y, double width) {
        g.setFill(Color.color(BROTH.getRed(), BROTH.getGreen(), BROTH.getBlue(), 0.6));
        g.fillOval(x - width / 2, y, width, width * 0.28);
    }

    /** Small bubbles breaking on the surface. */
    public static void bubbles(GraphicsContext g, int count) {
        int[][] spots = {{398, 252}, {420, 232}, {540, 250}, {520, 262}, {440, 266}, {505, 224},
            {462, 268}, {552, 238}, {408, 266}, {480, 228}};
        for (int i = 0; i < count && i < spots.length; i++) {
            int side = 8 + 4 * (i % 2);
            rect(g, "#c9b98a", spots[i][0], spots[i][1], side, side);
            rect(g, "#fffcf0", spots[i][0] + 2, spots[i][1] + 2, side - 4, side - 4);
        }
    }

    /** The ladle with its bowl at a point. */
    public static void ladle(GraphicsContext g, double x, double y) {
        Solid.keep(g, "ladle", UtensilArt::ladle, x + 54, y - 18, 3);
    }

    /**
     * The salt shaker held at the mouse, giving two puffs.
     *
     * @param since seconds into a shake, or -1 when it is not shaking
     */
    public static void shaker(GraphicsContext g, double x, double y, double since,
            String grains) {
        double dip = since >= 0 && (since < 0.1 || (since > 0.3 && since < 0.4)) ? 12 : 0;
        at(g, SALT, x, y - 20 + dip, 150, -130);
        g.setFill(Color.web(grains));
        for (int puff = 0; puff < 2; puff++) {
            double age = since - puff * 0.3;
            if (since < 0 || age < 0 || age > 0.36) {
                continue;
            }
            for (int i = 0; i < 4; i++) {
                g.fillRect(x - 62 + i * 11, y + (i % 2) * 9 + age * 220, 6, 6);
            }
        }
    }

    private static final Map<String, Image> TUBS = new HashMap<>();

    /** @return an open tub of seasoning with its paste this colour */
    public static Image tub(String paste) {
        return TUBS.computeIfAbsent(paste, key -> UtensilArt.tub(key).img());
    }

    /** The open tub standing on the table. */
    public static void packet(GraphicsContext g, String paste, double x, double y) {
        Image image = tub(paste);
        CellGrid.stamp(g, image, x - image.getWidth() * 1.5, y - image.getHeight() * 1.5, 3);
    }

    /** The spoon with its bowl at the point; empty if no colour is given. */
    public static void spoon(GraphicsContext g, String heap, double x, double y) {
        Solid.keep(g, "spoon" + heap, () -> UtensilArt.spoon(heap), x + 52, y - 12, 2.5);
    }

    /** The finished soup in its pot on the table, steam curling up. */
    public static void served(GraphicsContext g, Soup soup, FishSpecies fish, double time) {
        ServedArt.soup(g, soup, fish, 480, 326, 2);
        for (int k = -1; k <= 1; k++) {
            for (int i = 0; i < 11; i++) {
                double x = 480 + k * 62 + Math.sin(i * 0.65 + time * 2.5 + k * 2) * 12;
                double y = 288 - i * 8 + Math.abs(k) * 12;
                g.setFill(Color.color(1, 1, 1, 0.75 * (1 - i / 12.0)));
                g.fillRect(px(x), px(y), i < 7 ? 8 : 4, 8);
            }
        }
    }
}
