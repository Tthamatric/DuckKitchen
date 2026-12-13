package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.ui.art.DockArt.Look;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/** The charcoal stove, the pieces on its grate and the grilled plates. */
public final class GrillArt {

    /** Fish that lie on the grate as the whole creature; the rest are cut meat. */
    private static final Set<FishSpecies> WHOLE = EnumSet.of(FishSpecies.ANCHOVY, FishSpecies.SARDINE,
            FishSpecies.GROUPER, FishSpecies.TRIGGERFISH);
    private static final Map<String, Image> CACHE = new HashMap<>();

    private GrillArt() {
    }


    private static int c(String hex) {
        return CellGrid.argb(hex);
    }

    private static void part(CellGrid g, String hex, Look look, java.util.function.Consumer<CellGrid> shape) {
        DockArt.piece(g, m -> DockArt.part(m, hex, look, shape));
    }

    private static void box(CellGrid g, String hex, Look look, int x, int y, int w, int h, int r) {
        part(g, hex, look, s -> s.round(x, y, w, h, r, 1));
    }

    private static void oval(CellGrid g, String hex, Look look, double x, double y, double rx, double ry) {
        part(g, hex, look, s -> s.oval(x, y, rx, ry, 1));
    }

    /** The charcoal grill in the game's own brush: iron tub, glowing coals, a steel grate. */
    private static Solid stoveSolid(int frame) {
        Solid p = new Solid(230, 120);
        p.round("#3c3a44", 4, 0.1, 44, 102, 18, 16, 3);
        p.round("#3c3a44", 4, 0.1, 168, 102, 18, 16, 3);
        p.round("#a86c40", 9, 0.25, 0, 52, 22, 16, 5);
        p.round("#a86c40", 9, 0.25, 208, 52, 22, 16, 5);
        p.round("#6c6a7a", 14, 0.1, 12, 18, 206, 90, 12);
        p.round("#a4a2b8", 5, 0.1, 14, 16, 202, 12, 6);
        p.round("#2a1c1e", 3, 0.05, 22, 30, 186, 72, 8);
        p.round("#e0602a", 4, 0.25, 26, 34, 178, 64, 6);
        String[] glow = {"#fa9a30", "#ffd060", "#ff7a28"};
        String[] lump = {"#34282c", "#c83a24", "#f08a2a", "#f6c838"};
        for (int i = 0; i < 30; i++) {
            double x = 34 + (i % 10) * 17.5 + Solid.noise(i, 3) * 8;
            double y = 42 + (i / 10) * 20 + Solid.noise(i, 7) * 7;
            double r = 9 + i % 3;
            String base = lump[(i + frame * (i % 2)) % 4];
            p.oval(base, 0.3, x, y, r, r * 0.72);
            if (i % 4 == 0) {
                p.tint(glow[(i / 4 + frame) % 3], 0.85, m -> m.oval(x - r * 0.2, y + r * 0.35, r * 0.55, 1.2, 1));
            } else {
                p.tint("#fff0a0", 0.55, m -> m.oval(x - r * 0.3, y - r * 0.3, r * 0.4, 1.3, 1));
            }
        }
        for (int x = 32; x <= 200; x += 24) {
            p.chain("#c4ccd4", 1.5, 0.1, x, 32, 1.3, x, 100, 1.3);
        }
        p.chain("#9aa2b0", 1.5, 0.1, 24, 50, 1.3, 206, 50, 1.3);
        p.chain("#9aa2b0", 1.5, 0.1, 24, 84, 1.3, 206, 84, 1.3);
        return p;
    }

    /**
     * The stove, its coals flickering.
     *
     * @param time seconds, to move the glow
     * @param heat 0 cold to 1 hot
     */
    public static void stove(GraphicsContext g, double time, double heat) {
        Solid.keep(g, "grillstove" + (int) (time * 4) % 2, () -> stoveSolid((int) (time * 4) % 2), 480, 318, 2.3);
        g.setFill(Color.web("#ffd070"));
        for (int i = 0; i < 10; i++) {
            double life = (time * 0.5 + i * 0.173) % 1;
            g.setGlobalAlpha((1 - life) * heat);
            g.fillRect(250 + i * 53 % 460 + Math.sin(time * 3 + i) * 8, 308 - life * 120, 4, 4);
        }
        g.setGlobalAlpha(1);
    }

    /** A burst of flame, for something burning. */
    public static void flare(GraphicsContext g, double x, double y, double time) {
        double s = 1 + 0.25 * Math.sin(time * 14 + x);
        g.setFill(Color.web("#f07c30"));
        g.fillPolygon(new double[] {x - 26, x, x + 26, x}, new double[] {y, y - 80 * s, y, y + 12}, 4);
        g.setFill(Color.web("#ffd45a"));
        g.fillPolygon(new double[] {x - 12, x, x + 12}, new double[] {y, y - 42 * s, y}, 3);
    }

    // ----- the pieces on the grate -------------------------------------------------

    private static String raw(FishSpecies f) {
        return switch (f) {
            case SQUID -> "#f2e4e4";
            case OCTOPUS -> "#e8b8c8";
            case SHRIMP -> "#f4c4b0";
            case LOBSTER -> "#f0b8a0";
            case BLUE_CRAB -> "#f0d8c8";
            case OYSTER -> "#e8dcc8";
            case MACKEREL -> "#c8a090";
            case SARDINE -> "#cc9c98";
            case ANCHOVY -> "#d8b4a4";
            case EEL -> "#e8dcb8";
            case SALMON -> "#f27a3a";
            case TUNA -> "#a81e34";
            case SWORDFISH -> "#eeb49c";
            case GROUPER -> "#f0e0d4";
            case TRIGGERFISH -> "#eedfc8";
            default -> "#eed6cc";
        };
    }

    /**
     * One piece on the grate.
     *
     * @param tone 0 raw, 1 grilled right, 2 burnt
     * @return a picture 280 points wide
     */
    public static Image piece(FishSpecies f, int tone) {
        return CACHE.computeIfAbsent("piece" + f + tone, k -> {
            String colour = tone == 0 ? raw(f) : tone == 1 ? "#d09844" : "#2c1c14";
            double mix = tone == 0 ? 0.35 : tone == 1 ? 0.62 : 0.88;
            if (!WHOLE.contains(f)) {
                return GrillItems.piece(f, tone);
            }
            Solid s = GrillParts.cooked(Sprites.creature(f), colour, mix);
            if (tone > 0) {
                GrillParts.bars(s, tone == 1 ? "#3a1406" : "#120a06", s.w * 0.25, s.w * 0.8, 12, s.h - 12, 14, 1);
            }
            return s.sprite(56, 34, 0);
        });
    }

    // ----- the plate ------------------------------------------------------------

    /** The finished plate. */
    public static Solid dish(FishSpecies f) {
        return GrillDishes.draw(f, null);
    }

    /**
     * The plate as far as it is put together: the finished plate with the later layers left off.
     *
     * @param placed layers on so far
     * @return the dish at 150 x 100 points
     */
    public static Image stage(FishSpecies f, int placed) {
        return CACHE.computeIfAbsent("stage" + f + placed,
                k -> GrillDishes.draw(f, layer -> layer < placed).sprite(75, 50, 0));
    }

    /**
     * One layer of the plate on its own, as it looks on the finished dish.
     *
     * @param layer its place in the plan
     * @return the layer at 150 x 100 points
     */
    public static Image only(FishSpecies f, int layer) {
        return CACHE.computeIfAbsent("only" + f + layer,
                k -> GrillDishes.draw(f, each -> each == layer).sprite(75, 50, 0));
    }
}
