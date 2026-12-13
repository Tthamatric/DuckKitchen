package duckkitchen.ui.art;

import static duckkitchen.ui.art.BayMap.*;
import static duckkitchen.ui.art.DeepMap.finish;
import static duckkitchen.ui.art.GearArt.*;
import static duckkitchen.ui.art.GearParts.*;
import static duckkitchen.ui.art.PlaceProps.egg;
import static duckkitchen.ui.art.PlaceProps.gloss;

import duckkitchen.logic.fishing.Chest;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;

/** The lucky chests and what comes out of them. */
public final class ChestArt {

    private static final Map<Object, Image> CACHE = new HashMap<>();

    private ChestArt() {
    }

    /**
     * @param tier how fine the chest is
     * @return the closed chest, one pixel for each cell
     */
    public static Image closed(Chest.Tier tier) {
        return CACHE.computeIfAbsent(tier, key -> chest(tier).image());
    }

    /**
     * @param loot what was inside
     * @return the thing itself, one pixel for each cell
     */
    public static Image loot(Chest.Loot loot) {
        return CACHE.computeIfAbsent(loot, key -> thing(loot).image());
    }

    private static CellGrid chest(Chest.Tier tier) {
        String body = switch (tier) {
            case WOOD -> "#9c5838";
            case SILVER -> "#7488a4";
            case GOLD -> "#d89428";
        };
        String lid = switch (tier) {
            case WOOD -> "#8c4c34";
            case SILVER -> "#647894";
            case GOLD -> "#c4801c";
        };
        String trim = tier == Chest.Tier.SILVER ? "#e4ecf4" : tier == Chest.Tier.GOLD
                ? "#fff094" : "#f0c040";
        CellGrid g = new CellGrid(56, 52);
        egg(g, lid, 28, 28, 22, 16);
        grain3(g, true);
        for (int x : new int[] {13, 43}) {
            rod3(g, trim, true,
                    bez(2, 2, x, 28, x, 20, x + (28 - x) / 6, 15, x + (28 - x) / 4, 15));
        }
        slab3(g, body, 7, 28, 49, 28, 47, 48, 9, 48);
        grain3(g, true);
        mark(g, SHADOW, 0.6, 9, 38, 47, 38);
        slab3(g, trim, 6, 27, 50, 27, 50, 31, 6, 31);
        for (int x : new int[] {11, 41}) {
            slab3(g, trim, x, 29, x + 4, 29, x + 4, 49, x, 49);
        }
        egg(g, "#ffe880", 28, 33, 5, 6);
        g.box(27, 32, 2, 5, c("#4c2c14"));
        finish(g, "#241010");
        glint(g, 14, 18);
        return g;
    }

    private static CellGrid thing(Chest.Loot loot) {
        CellGrid g = new CellGrid(30, 30);
        switch (loot) {
            case COINS -> {
                for (int[] at : new int[][] {{11, 21}, {19, 22}, {15, 17}}) {
                    egg(g, "#f0bc30", at[0], at[1], 7, 5);
                    egg(g, "#ffe478", at[0], at[1], 4, 2.6);
                }
            }
            case PEARL, BLACK_PEARL -> {
                egg(g, "#c89cb0", 15, 22, 12, 5);
                egg(g, loot == Chest.Loot.PEARL ? "#f4ecf0" : "#46406c", 15, 15, 8.5, 8.5);
                gloss(g, 12, 12, 3, 3);
            }
            case GEM -> {
                slab3(g, "#38b8e8", 5, 13, 10, 6, 20, 6, 25, 13, 15, 26);
                mark(g, SHINE, 0.7, 10, 8, 7, 13);
                mark(g, SHADOW, 0.4, 20, 8, 15, 23);
                mark(g, SHINE, 0.4, 6, 13, 24, 13);
            }
            case CROWN -> {
                rod3(g, "#f0bc30", true, bez(2.4, 2.4, 6, 22, 4, 12, 12, 8, 15, 8));
                rod3(g, "#f0bc30", true, bez(2.4, 2.4, 24, 22, 26, 12, 18, 8, 15, 8));
                rod3(g, "#f0bc30", true, 6, 23, 2.4, 24, 23, 2.4);
                for (int[] at : new int[][] {{8, 11}, {15, 7}, {22, 11}}) {
                    egg(g, "#f06c80", at[0], at[1], 3, 3);
                }
            }
        }
        finish(g, "#241c34");
        return g;
    }
}
