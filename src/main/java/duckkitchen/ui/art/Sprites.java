package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Builds the pixel art in code. A sprite is a list of ellipses and boxes on a 100-unit grid; each
 * pixel takes the colour of the last shape covering it, and the silhouette gets a dark outline.
 */
public final class Sprites {

    private record Part(double x, double y, double rx, double ry, Color color, double angle,
            boolean box) {

        boolean covers(double px, double py) {
            double dx = px - x;
            double dy = py - y;
            double u = (dx * Math.cos(angle) + dy * Math.sin(angle)) / rx;
            double v = (dy * Math.cos(angle) - dx * Math.sin(angle)) / ry;
            return box ? Math.abs(u) <= 1 && Math.abs(v) <= 1 : u * u + v * v <= 1;
        }
    }

    /** Collects parts with short method names so a sprite reads like a drawing. */
    private static final class Art {
        private final List<Part> parts = new ArrayList<>();

        Art oval(double x, double y, double rx, double ry, String color) {
            return oval(x, y, rx, ry, color, 0);
        }

        Art oval(double x, double y, double rx, double ry, String color, double angle) {
            parts.add(new Part(x, y, rx, ry, Color.web(color), angle, false));
            return this;
        }

        Art box(double x, double y, double rx, double ry, String color) {
            parts.add(new Part(x, y, rx, ry, Color.web(color), 0, true));
            return this;
        }

        /** Oval with its own outline, for parts lying on a part of the same colour. */
        Art edged(double x, double y, double rx, double ry, String color, double angle) {
            oval(x, y, rx + 1.5, ry + 1.5, LINE, angle);
            return oval(x, y, rx, ry, color, angle);
        }

        Art edgedBox(double x, double y, double rx, double ry, String color) {
            box(x, y, rx + 1.4, ry + 1.4, LINE);
            return box(x, y, rx, ry, color);
        }

        /** The same oval mirrored around the middle. */
        Art pair(double y, double offset, double rx, double ry, String color, double angle) {
            oval(50 - offset, y, rx, ry, color, -angle);
            return oval(50 + offset, y, rx, ry, color, angle);
        }

        Image render(int width, int height, double unitsWide) {
            WritableImage image = new WritableImage(width, height);
            PixelWriter pixels = image.getPixelWriter();
            double k = unitsWide / width;
            Color line = Color.web(LINE);
            for (int j = 0; j < height; j++) {
                for (int i = 0; i < width; i++) {
                    double x = (i + 0.5) * k;
                    double y = (j + 0.5) * k;
                    Color color = at(x, y);
                    if (color == null) {
                        continue;
                    }
                    boolean edge = at(x - k, y) == null || at(x + k, y) == null
                            || at(x, y - k) == null || at(x, y + k) == null;
                    pixels.setColor(i, j, edge ? line : color);
                }
            }
            return image;
        }

        private Color at(double x, double y) {
            for (int i = parts.size() - 1; i >= 0; i--) {
                if (parts.get(i).covers(x, y)) {
                    return parts.get(i).color();
                }
            }
            return null;
        }
    }

    private static final String LINE = "#2a1a18";
    private static final String WHITE = "#fffdf6";
    private static final String ORANGE = "#f5902a";
    private static final String SHIRT = "#454f61";
    private static final String SHIRT_DARK = "#323b4b";

    private static final Map<String, Image> CACHE = new HashMap<>();

    private Sprites() {
    }

    /** @return the duck seen from the front */
    public static Image duckFront() {
        return CACHE.computeIfAbsent("duckFront", key -> {
            Art art = new Art().edged(76, 82, 12, 6, WHITE, -0.55)
                    .oval(39, 95, 9, 4, ORANGE).oval(61, 95, 9, 4, ORANGE)
                    .edged(50, 77, 21, 17, WHITE, 0)
                    .oval(50, 65, 22, 10, LINE).edgedBox(50, 76, 20, 12, SHIRT)
                    .oval(50, 65, 21, 9, SHIRT).box(50, 74, 7, 15, "#f1eee6")
                    .oval(39.5, 66, 3.5, 9, SHIRT_DARK, 0.55)
                    .oval(60.5, 66, 3.5, 9, SHIRT_DARK, -0.55)
                    .edgedBox(63, 74, 5.5, 7, SHIRT);
            logo(art, 63, 72);
            art.oval(42, 70, 1.2, 1.2, LINE).oval(42, 76, 1.2, 1.2, LINE)
                    .oval(42, 82, 1.2, 1.2, LINE);
            arm(art, 28, 23, 27, 0.3, -0.6);
            arm(art, 72, 77, 73, -0.3, 0.6);
            return headed(art.render(80, 80, 100), false);
        });
    }

    /** Side view facing right; draw mirrored to face left. */
    public static Image duckSide() {
        return CACHE.computeIfAbsent("duckSide", key -> {
            Art art = new Art().edged(25, 76, 13, 7, WHITE, 0.6).edged(18, 68, 6, 3, WHITE, 0.9)
                    .oval(46, 95, 9, 4, ORANGE).oval(60, 95, 9, 4, ORANGE)
                    .edged(48, 77, 23, 17, WHITE, 0)
                    .oval(50, 65, 19, 10, LINE).edgedBox(50, 76, 17, 12, SHIRT)
                    .oval(50, 65, 18, 9, SHIRT).box(64, 74, 3.5, 14, "#f1eee6")
                    .oval(59, 66, 3, 9, SHIRT_DARK, -0.4).edgedBox(57, 73, 4.5, 7, SHIRT);
            logo(art, 57, 71);
            arm(art, 44, 45, 48.5, -0.12, -0.55);
            return headed(art.render(80, 80, 100), true);
        });
    }

    /**
     * Lays the head over the body, at the size the duck stands on the dock: 112 points square,
     * two to a cell of the head.
     */
    private static Image headed(Image body, boolean side) {
        WritableImage out = new WritableImage(112, 112);
        PixelReader under = body.getPixelReader();
        Image headImage = (side ? DuckHead.side() : DuckHead.front()).img();
        PixelReader head = headImage.getPixelReader();
        int headSize = (int) headImage.getWidth();
        for (int y = 0; y < 112; y++) {
            for (int x = 0; x < 112; x++) {
                int hx = (x + 2) / 2;
                int hy = (y + 2) / 2;
                int argb = hx < headSize && hy < headSize ? head.getArgb(hx, hy) : 0;
                if (argb == 0) {
                    argb = under.getArgb((int) ((x + 0.5) * 80 / 112), (int) ((y + 0.5) * 80 / 112));
                }
                out.getPixelWriter().setArgb(x, y, argb);
            }
        }
        return out;
    }

    /** A mermaid sitting with her tail curled, facing front; she is drawn over a rock. */
    public static Image mermaid() {
        return CACHE.computeIfAbsent("mermaid", key -> GuestArt.mermaid().image());
    }

    private static void logo(Art art, double x, double y) {
        art.oval(x, y, 4.2, 4.2, "#d8342f").oval(x, y, 2, 2.4, "#f5c93b")
                .box(x, y + 6, 4.5, 0.8, "#ffffff");
    }

    private static void arm(Art art, double shoulder, double middle, double thumb, double angle,
            double thumbAngle) {
        art.edged(thumb, 83, 2, 4, WHITE, thumbAngle).edged(middle, 79, 4, 12, WHITE, angle)
                .edged(shoulder, 68, 6.5, 7, SHIRT, angle);
    }

    /** A shellfish with its lid shut, or open and ready to be hit. */
    public static Image shell(FishSpecies species, int skin, boolean shut) {
        String name = species.getDisplayName();
        // The plain picture of an oyster is shut; the plain ones of the others differ.
        String art = switch (species) {
            case OYSTER -> shut ? name : name + " open";
            case NAUTILUS -> shut ? name + " shut" : name;
            case SEA_URCHIN -> shut ? name : name + " open";
            default -> name;
        };
        return FishArt.get(art, skin);
    }

    /** A red warning triangle with an exclamation mark, worn by creatures that hurt the hook. */
    public static Image warning() {
        return CACHE.computeIfAbsent("warning", key -> {
            Art art = new Art();
            for (int i = 0; i < 12; i++) {
                art.box(50, 12 + i * 6.5, 8 + i * 3.4, 3.3, "#e8332a");
            }
            art.box(50, 50, 4, 14, WHITE).oval(50, 76, 5, 5, WHITE);
            return art.render(20, 20, 100);
        });
    }

    /** A creature facing left at one step of its swimming cycle. */
    public static Image swimming(FishSpecies species, int skin, int frame) {
        return FishArt.swimming(species.getDisplayName(), skin, frame);
    }

    /** A creature facing left, in its common skin. */
    public static Image creature(FishSpecies species) {
        return creature(species, 0);
    }

    /** A creature facing left, in one of its three skins. */
    public static Image creature(FishSpecies species, int skin) {
        return FishArt.get(species.getDisplayName(), skin);
    }
}
