package duckkitchen.ui.art;

import duckkitchen.logic.cooking.Condiment;
import duckkitchen.logic.cooking.Ingredient;
import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.ui.core.Hud;
import duckkitchen.ui.core.PixelText;
import java.util.EnumMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Pictures for making sashimi: every creature before and after the knife, the plate and what
 * goes with it, the slicing knife, the chopsticks and the tabs at the sides.
 */
public final class SashimiArt {

    private static final Map<FishSpecies, Image> BLOCKS = new EnumMap<>(FishSpecies.class);
    private static final Map<FishSpecies, Image> PIECES = new EnumMap<>(FishSpecies.class);
    private static final Image DISH = UtensilArt.plate().sprite(62, 34, 0);
    private static final Image GARNISH = UtensilArt.shiso().sprite(26, 18, 0);
    private static final Image WASABI = UtensilArt.wasabi().sprite(14, 12, 0);
    private static final Image GINGER = UtensilArt.pickledGinger().sprite(19, 13, 0);
    private static final Image WASABI_BOWL = UtensilArt.wasabiBowl().sprite(56, 34, 0);
    /** The soy sauce bottle. */
    public static final Image SOY_BOTTLE = drawBottle("#d8483a", "#5a2c18", "#c83020");
    private static final Image SOY_DISH = UtensilArt.sauceDish(null).sprite(30, 20, 0);
    private static final Image SEAFOOD_BOTTLE = drawBottle("#e8ecf0", "#8cc43c", "#d8382a");
    private static final Image PONZU_BOTTLE = drawBottle("#2c6c34", "#e8a420", "#f4cc20");
    private static final Image LEMON = VegetableArt.bit(Ingredient.LEMON).sprite(22, 16, 0);
    private static final Image KNIFE = UtensilArt.knife().sprite(56, 34, 0);
    private static final Image OPEN_STICKS = UtensilArt.sticks(true).sprite(56, 34, 0);
    private static final Image SHUT_STICKS = UtensilArt.sticks(false).sprite(56, 34, 0);
    private static final Image[] METHODS = {drawMethod(0), drawMethod(1), drawMethod(2),
        drawMethod(3)};
    private static final String[] METHOD_NAMES = {"Sashimi", "Boil", "Grill", "Fry"};

    private SashimiArt() {
    }

    /** @return the creature as it lies on the board before the knife */
    private static Image closed;
    private static Image brush;

    public static Image block(FishSpecies species) {
        return BLOCKS.computeIfAbsent(species, s -> FilletArt.board(s).sprite(56, 34, 0));
    }

    /** @return an oyster still in its shell */
    public static Image closedOyster() {
        if (closed == null) {
            closed = FilletArt.shell().sprite(56, 34, 0);
        }
        return closed;
    }

    /** @return one piece of the creature as it goes on the plate */
    public static Image piece(FishSpecies species) {
        return PIECES.computeIfAbsent(species, s -> FilletArt.slice(s).sprite(56, 34, -90));
    }

    /** Draws a picture centred on a point, as wide as asked and turned by some degrees. */
    private static void at(GraphicsContext g, Image image, double x, double y, double width,
            double turn) {
        double height = width * image.getHeight() / image.getWidth();
        g.save();
        g.translate(x, y);
        g.rotate(turn);
        g.drawImage(image, -width / 2, -height / 2, width, height);
        g.restore();
    }

    /** Draws one slice of this species. */
    public static void piece(GraphicsContext g, FishSpecies species, double x, double y, double width,
            double turn) {
        at(g, piece(species), x, y, width, turn);
    }

    /** Draws the sashimi plate. */
    public static void plate(GraphicsContext g) {
        at(g, DISH, 425, 300, 496, 0);
        at(g, GARNISH, 300, 260, 208, -12);
    }

    /** Stands the flag with the fish's picture behind the food on the plate. */
    public static void flag(GraphicsContext g, FishSpecies species) {
        FlagArt.draw(g, species, 205, 110, 20, 3);
    }

    /** Draws the pickled ginger. */
    public static void ginger(GraphicsContext g) {
        at(g, GINGER, 560, 395, 95, 0);
    }

    /** Draws a dab of wasabi. */
    public static void wasabi(GraphicsContext g, double x, double y) {
        at(g, WASABI, x, y, 70, 0);
    }

    /** The little dish with a sauce filled to a level from 0 to 1. */
    public static void sauceDish(GraphicsContext g, Condiment sauce, double x, double y,
            double level) {
        at(g, SOY_DISH, x, y, 120, 0);
        if (level > 0) {
            double r = 34 * Math.sqrt(Math.min(1, level));
            g.setFill(liquid(sauce));
            g.fillOval(x - r, y + 4 - r * 0.54, 2 * r, 1.08 * r);
            if (sauce == Condiment.SEAFOOD && r > 18) {
                // Chopped chilli floating in it.
                g.setFill(Color.web("#d8382a"));
                for (int i = 0; i < 5; i++) {
                    g.fillRect(x - r * 0.6 + i * r * 0.3, y + (i % 2) * 8 - 2, 5, 5);
                }
            }
        }
    }

    /** @return the colour of a condiment as it pours */
    public static Color liquid(Condiment sauce) {
        return Color.web(switch (sauce) {
            case SOY -> "#4a2a18";
            case SEAFOOD -> "#8cc03c";
            case PONZU -> "#c8801c";
            case LEMON -> "#f4e060";
        });
    }

    /** The bottle, or half a lemon, as it stands on its tab and in the hand. */
    public static Image bottle(Condiment sauce) {
        return switch (sauce) {
            case SOY -> SOY_BOTTLE;
            case SEAFOOD -> SEAFOOD_BOTTLE;
            case PONZU -> PONZU_BOTTLE;
            case LEMON -> LEMON;
        };
    }

    /** A bottle in the hand, tipped over while it pours down to a height. */
    public static void tip(GraphicsContext g, Image bottle, Color stream, double x, double y,
            boolean pouring, double until) {
        if (pouring) {
            g.setFill(stream);
            for (double drop = y; drop < until; drop += 8) {
                g.fillRect(x - 4, drop, 8, 8);
            }
        }
        at(g, bottle, x + (pouring ? 42 : 0), y - (pouring ? 62 : 20), 190, pouring ? -125 : 0);
    }

    /** Half a lemon lying on the plate. */
    public static void lemon(GraphicsContext g, double x, double y) {
        at(g, LEMON, x, y, 110, 0);
    }


    /** The slicing knife with its point at the mouse. */
    public static void knife(GraphicsContext g, double x, double y) {
        g.save();
        g.translate(x, y);
        g.rotate(60);
        // The point of the blade is 7 across and 90 down in the picture.
        g.drawImage(KNIFE, -7, -90);
        g.restore();
    }

    /** The scrubbing brush with the middle of its bristles at the mouse. */
    public static void brush(GraphicsContext g, double x, double y) {
        if (brush == null) {
            brush = UtensilArt.brush().sprite(56, 34, 0);
        }
        g.save();
        g.translate(x, y);
        g.rotate(-60);
        g.drawImage(brush, -7, -85);
        g.restore();
    }

    /** Chopsticks with the point between their tips at the mouse. */
    public static void chopsticks(GraphicsContext g, double x, double y, boolean open) {
        g.save();
        g.translate(x, y);
        g.rotate(30);
        g.drawImage(open ? OPEN_STICKS : SHUT_STICKS, -35, -70, 230, 140);
        g.restore();
    }

    /** @return the little picture of a way to cook, by its tab */
    public static Image methodIcon(int method) {
        return METHODS[method];
    }

    /** The shelf on the right with the wasabi. */
    public static void wasabiTab(GraphicsContext g, double x, double y, boolean chosen,
            boolean washedOut) {
        shelfTab(g, WASABI_BOWL, "WASABI", x, y, chosen, washedOut);
    }

    /** The shelf under it with the condiment of this plate. */
    public static void sauceTab(GraphicsContext g, Condiment sauce, double x, double y,
            boolean chosen, boolean washedOut) {
        shelfTab(g, bottle(sauce), sauce.getLabel().toUpperCase(java.util.Locale.ROOT), x, y,
                chosen, washedOut);
    }

    /** How high a hanging board is. */
    public static final double BOARD_HIGH = 84;

    /**
     * A wooden board hanging by two ropes, with a thing on it and its name below. The chosen one
     * is lit and pushed a little towards the middle of the screen.
     *
     * @param icon what is on the board
     * @param x left of the column of boards
     * @param y top of the board
     */
    public static void shelfTab(GraphicsContext g, Image icon, String name, double x, double y,
            boolean chosen, boolean washedOut) {
        double mid = x + 48;
        double sway = chosen ? (mid < 480 ? 4 : -4) : 0;
        for (double rope : new double[] {mid - 34, mid + 32}) {
            g.setFill(Hud.INK);
            g.fillRect(rope - 2, y - 16, 7, 18);
            g.setFill(Color.web("#d4b078"));
            g.fillRect(rope, y - 16, 3, 18);
        }
        if (chosen) {
            g.setFill(Color.web("#ffd45a"));
            g.fillRect(mid - 56 + sway, y - 6, 112, BOARD_HIGH + 12);
        }
        plank(g, mid - 50 + sway, y, 100, BOARD_HIGH, "#d8a870", "#f0c894", "#a87448");
        g.setFill(Color.web("#c4925c"));
        g.fillRect(mid - 50 + sway, y + 28, 100, 3);
        g.setFill(Hud.INK);
        g.fillRect(mid - 44 + sway, y + 5, 4, 4);
        g.fillRect(mid + 41 + sway, y + 5, 4, 4);
        g.setGlobalAlpha(washedOut && !chosen ? 0.6 : 1);
        standing(g, icon, mid + sway, y + 62, 82, 52);
        g.setGlobalAlpha(1);
        PixelText.plain(g, name, mid + sway, y + 69, 1.5, Hud.INK);
    }

    /** The beam a column of boards hangs from. */
    public static void beam(GraphicsContext g, double x, double y) {
        plank(g, x - 10, y - 20, 116, 9, "#6a3c24", "#8c5836", "#4a281a");
    }

    private static void plank(GraphicsContext g, double x, double y, double w, double h,
            String fill, String light, String dark) {
        g.setFill(Hud.INK);
        g.fillRect(x - 3, y, w + 6, h);
        g.fillRect(x, y - 3, w, h + 6);
        g.setFill(Color.web(fill));
        g.fillRect(x, y, w, h);
        g.setFill(Color.web(light));
        g.fillRect(x, y, w, 3);
        g.setFill(Color.web(dark));
        g.fillRect(x, y + h - 3, w, 3);
    }

    /**
     * Draws only the painted part of a picture, as big as fits the box, standing on a line.
     *
     * @param midX middle of it, across
     * @param bottom the line it stands on
     */
    static void standing(GraphicsContext g, Image icon, double midX, double bottom, double wide,
            double high) {
        int[] box = ServedArt.filled(icon);
        double across = box[2] - box[0];
        double down = box[3] - box[1];
        double scale = Math.min(wide / across, high / down);
        g.drawImage(icon, box[0], box[1], across, down, midX - across * scale / 2,
                bottom - down * scale, across * scale, down * scale);
    }

    private static FishArt.B grid() {
        return new FishArt.B("#000000", null, "#000000");
    }

    private static int c(String hex) {
        return FishArt.c(hex);
    }

    /** @return a bottle with a cap, glass and label of these colours */
    public static Image drawBottle(String cap, String glass, String label) {
        return UtensilArt.bottle(glass, cap, "#fbf4dc", label).sprite(56, 34, 0);
    }

    /** Icon of a way of cooking: 0 sashimi, 1 boil, 2 grill, 3 fry. */
    private static Image drawMethod(int method) {
        FishArt.B b = grid();
        switch (method) {
            case 0 -> sashimiIcon(b);
            case 1 -> potIcon(b);
            case 2 -> grillIcon(b);
            default -> tempuraIcon(b);
        }
        return b.render();
    }

    private static void sashimiIcon(FishArt.B b) {
        b.ell(28, 23, 20, 5, c("#8fb0c8"));
        b.ell(28, 22, 17, 3, c("#f4f8fc"));
        for (int i = 0; i < 3; i++) {
            int x = 17 + i * 7;
            b.poly(c("#f08850"), x + 2, 11, x + 8, 12, x + 6, 23, x, 22);
            b.line(x + 3, 14, x + 6, 13, c("#ffd2b0"), 1);
            b.line(x + 2, 18, x + 6, 17, c("#ffd2b0"), 1);
        }
        b.poly(c("#4f9a3c"), 9, 21, 11, 15, 15, 17, 17, 13, 17, 22);
        b.ell(41, 21, 4, 3, c("#8ccc50"));
    }

    private static void potIcon(FishArt.B b) {
        int steam = c("#e8f4ff");
        int handle = c("#a82e28");
        b.line(22, 4, 20, 7, steam, 1);
        b.line(20, 7, 22, 10, steam, 1);
        b.line(33, 4, 31, 7, steam, 1);
        b.line(31, 7, 33, 10, steam, 1);
        b.poly(c("#c8463a"), 16, 15, 40, 15, 38, 25, 35, 27, 21, 27, 18, 25);
        b.line(18, 18, 19, 24, c("#ff8a70"), 2);
        b.poly(handle, 16, 15, 12, 16, 12, 19, 16, 19);
        b.poly(handle, 40, 15, 44, 16, 44, 19, 40, 19);
        b.ell(28, 14, 13, 3, c("#8a949e"));
        b.ell(28, 11, 2, 1.5, c("#4a3228"));
    }

    private static void grillIcon(FishArt.B b) {
        for (int x = 17; x < 40; x += 8) {
            b.poly(c("#ff8a2a"), x, 28, x + 3, 20, x + 6, 28);
            b.poly(c("#ffe45a"), x + 2, 28, x + 3, 24, x + 5, 28);
        }
        b.line(12, 19, 44, 19, c("#9aa4ae"), 2);
        b.poly(c("#d8803a"), 15, 14, 21, 10, 33, 10, 38, 13, 43, 9, 43, 18, 38, 15, 32, 17, 20, 17);
        for (int x = 23; x < 36; x += 5) {
            b.line(x, 11, x - 3, 16, c("#7a3a1a"), 1);
        }
        b.ell(18, 13, 1, 1, c("#2a1a18"));
    }

    private static void tempuraIcon(FishArt.B b) {
        // Two prawns in ragged batter, one behind the other, red tails up.
        for (int i = 0; i < 2; i++) {
            int x = 9 + i * 7;
            int y = 18 + i * 10;
            b.line(x + 23, y - 9, x + 31, y - 15, c("#e8402c"), 2);
            b.line(x + 24, y - 8, x + 33, y - 9, c("#e8402c"), 2);
            for (int step = 0; step <= 7; step++) {
                double px = x + step * 3.2;
                double py = y - step * 1.2;
                double r = step == 0 ? 2 : 3.2;
                b.ell(px, py, r, r, c("#d8901e"));
                b.ell(px, py + (step % 2 == 0 ? 3 : -3), 1.2, 1.2, c("#d8901e"));
            }
            for (int step = 1; step <= 6; step++) {
                double px = x + step * 3.2;
                double py = y - step * 1.2;
                b.ell(px, py - 0.5, 2.2, 1.8, c("#f8c448"));
                if (step % 2 == 1) {
                    b.ell(px, py - 1, 1, 1, c("#ffe898"));
                }
            }
        }
    }
}
