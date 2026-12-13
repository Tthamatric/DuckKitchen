package duckkitchen.ui.art;

import javafx.scene.image.Image;
import java.util.Map;
import java.util.HashMap;
import java.util.Arrays;
import static duckkitchen.ui.art.GearParts.*;

/** The tackle shop: a wooden cabinet with a lit recess for each thing on sale. */
public final class ShopArt {

    private ShopArt() {
    }

    static final int[][] BAYER = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};

    /** Puts a gear picture into the scene, so that the same light falls on it. */
    static void place(CellGrid scene, int k, int level, int left, int top) {
        CellGrid art = GEAR.computeIfAbsent(k * 100 + level, key -> GearArt.art(k, level));
        // the shelf front covers whatever reaches below it
        for (int x = 0; x < art.wide; x++) {
            for (int y = 0; y < art.high && top + y < SHELF; y++) {
                int argb = art.get(x, y);
                int a = argb >>> 24;
                if (a == 255) {
                    scene.put(left + x, top + y, argb);
                } else if (a > 0) {
                    scene.put(left + x, top + y,
                            mix(scene.get(left + x, top + y), 0xFF140c24, a / 255.0 * 1.3));
                }
            }
        }
    }

    /** Pulls a colour towards its own grey, which takes the toy brightness off. */
    static int dull(int argb, double by) {
        int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
        int grey = (r * 3 + g * 6 + b) / 10;
        return mix(argb, 0xFF000000 | grey << 16 | grey << 8 | grey, by);
    }

    interface Light {
        double at(int x, int y);
    }

    /** Lights every cell, in steps broken up by an ordered dither so it stays pixel art. */
    static void shine(CellGrid g, Light light, int warm, int cold, double grey) {
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (g.get(x, y) == 0) {
                    continue;
                }
                double step = 0.07;
                double l = Math.floor(light.at(x, y) / step + BAYER[y % 4][x % 4] / 16.0) * step;
                int col = dull(g.get(x, y), grey);
                g.put(x, y, l > 0 ? mix(col, warm, Math.min(0.4, l)) : mix(col, cold, Math.min(0.72, -l)));
            }
        }
    }

    static double pool(int x, int y, double cx, double cy, double rx, double ry) {
        double d = Math.hypot((x - cx) / rx, (y - cy) / ry);
        return Math.max(0, 1 - d);
    }

    /** The cabinet and everything hung on it, still unlit and with empty recesses. */
    private static CellGrid bare() {
        CellGrid g = new CellGrid(322, 182);
        for (int i = 0; i < 23; i++) {
            int x = i * 14;
            for (int y = 0; y < 182; y++) {
                for (int dx = 0; dx < 14; dx++) {
                    int col = c(i % 2 == 0 ? "#43302c" : "#3d2b29");
                    if (dx == 0) {
                        col = mix(col, 0xFF000000, 0.4);
                    } else if (noise(x + dx / 3, y / 11) > 0.72) {
                        col = mix(col, 0xFF000000, 0.18);
                    }
                    g.put(x + dx, y, col);
                }
            }
        }
        // the cabinet: a cornice, five bays and a base
        GearArt.face3(g, "#7c5438", 0.35, -0.35, 0, 42, 322, 42, 322, 50, 0, 50);
        GearArt.grain3(g, true);
        for (int k = 0; k < 5; k++) {
            int x = 1 + k * 64;
            GearArt.slab3(g, "#6c4830", x, 50, x + 64, 50, x + 64, 164, x, 164);
            GearArt.grain3(g, false);
        }
        for (int k = 0; k < 5; k++) {
            int x = 1 + k * 64;
            // recess: dark at the back, shaded under the top and beside the left wall
            for (int i = x + 4; i < x + 60; i++) {
                for (int y = 54; y < 108; y++) {
                    int col = c(y < 98 ? "#5c4844" : "#8c6a50");
                    if (y == 98) {
                        col = c("#a88464");
                    }
                    if (y >= 98 && noise(i / 6, y) > 0.55) {
                        col = mix(col, 0xFF000000, 0.15);
                    }
                    g.put(i, y, col);
                }
            }
            GearArt.face3(g, "#a87c54", 0.45, -0.25, x + 2, 108, x + 62, 108, x + 62, 113, x + 2, 113);
            GearArt.grain3(g, true);
            // brass name plate, chalk board, paper price tag on a string
            GearArt.slab3(g, "#b89050", x + 8, 116, x + 56, 116, x + 56, 127, x + 8, 127);
            GearArt.grit(g, 0.2, 0.1);
            g.put(x + 10, 121, c("#fff0b0"));
            g.put(x + 53, 121, c("#fff0b0"));
            GearArt.slab3(g, "#2c403a", x + 7, 135, x + 57, 135, x + 57, 147, x + 7, 147);
            GearArt.grit(g, 0.1, 0.08);
            g.line(x + 24, 148, x + 21, 151, 1, c("#d8c8a0"));
            g.line(x + 40, 148, x + 43, 151, 1, c("#d8c8a0"));
            GearArt.slab3(g, "#e4d4ac", x + 8, 151, x + 56, 151, x + 56, 162, x + 8, 162);
            GearArt.grit(g, 0.14, 0.12);
        }
        GearArt.face3(g, "#8c6040", 0.3, -0.4, 0, 164, 322, 164, 322, 170, 0, 170);
        GearArt.grain3(g, true);
        GearArt.face3(g, "#5c3c2c", 0.1, -0.5, 0, 170, 322, 170, 322, 182, 0, 182);
        GearArt.grain3(g, true);
        plank(g, "#7c5034", 108, 10, 106, 24, true);
        plank(g, "#6c4830", 266, 17, 50, 13, true);
        ball(g, "#d8a838", 273, 23, 4.5);
        ball(g, "#f0c860", 273, 23, 2.4);
        slab(g, "#e4d4ac", 141, 167, 181, 167, 181, 179, 141, 179);
        for (int x : new int[] {58, 264}) {
            tube(g, "#4c4448", x - 20, 8, 0.7, x - 20, 18, 0.7);
            slab(g, "#4c4448", x - 27, 18, x - 13, 18, x - 11, 22, x - 29, 22);
            tube(g, "#ffd070", x - 20, 25, 4.5, x - 20, 29, 4.5);
            slab(g, "#4c4448", x - 27, 33, x - 13, 33, x - 15, 36, x - 25, 36);
        }
        decor(g);
        return g;
    }

    /** C: no cards, a real wooden cabinet with a lit recess for every thing on sale. */
    private static CellGrid cabinet(int[] level) {
        CellGrid g = new CellGrid(WIDTH, HEIGHT);
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                g.put(x, y, BARE.get(x, y));
            }
        }
        for (int k = 0; k < 5; k++) {
            place(g, k, level[k], 4 + k * 64, 55);
        }
        g.outline(DARK);
        shine(g, (x, y) -> {
            double l = -0.2;
            l += 0.6 * pool(x, y, 38, 28, 70, 50) + 0.6 * pool(x, y, 244, 28, 70, 50);
            l += 0.35 * pool(x, y, 161, 24, 80, 34);
            if (y >= 54 && y < 108 && (x - 1) % 64 >= 4 && (x - 1) % 64 < 60) {
                double cx = 33 + 64 * ((x - 1) / 64);
                l += 0.55 * pool(x, y, cx, 60, 40, 62) - 0.02;
                if (y < 58) {
                    l -= 0.3;
                }
                if ((x - 1) % 64 < 9) {
                    l -= 0.22 * (1 - ((x - 1) % 64 - 4) / 5.0);
                }
            } else if (y >= 113 && y < 118) {
                l -= 0.3;
            } else if (y >= 108) {
                l += 0.25 * pool(x, y, 161, 112, 200, 70);
            }
            return l;
        }, 0xFFffd08c, 0xFF140c2c, 0.14);
        return g;
    }

    /** Lays outlined things on the wall, each throwing a shadow down and to the right. */
    static void hang(CellGrid g, CellGrid d) {
        d.outline(DARK);
        d = GearArt.soften(d);
        for (int x = g.wide - 1; x >= 0; x--) {
            for (int y = g.high - 1; y >= 0; y--) {
                if (d.get(x, y) == 0 && d.get(x - 3, y - 3) != 0) {
                    g.put(x, y, mix(g.get(x, y), 0xFF000000, 0.4));
                }
            }
        }
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (d.get(x, y) != 0) {
                    g.put(x, y, d.get(x, y));
                }
            }
        }
    }

    static CellGrid layer() {
        return new CellGrid(322, 182);
    }

    static void net(CellGrid g, int corner, int side, int deep) {
        CellGrid d = layer();
        for (int x = 0; x < 44; x++) {
            for (int y = 0; y < 40; y++) {
                double edge = 40 * (1 - x / 44.0) + 4 * Math.sin(x * 0.3);
                if (y < edge && y < deep && ((x + y) % 6 == 0 || Math.floorMod(x - y, 6) == 0)) {
                    d.put(corner + side * x, y, c("#a89470"));
                }
            }
        }
        for (int x = 3; x < 42; x += 9) {
            int y = Math.min(deep, (int) (40 * (1 - x / 44.0) + 4 * Math.sin(x * 0.3))) - 1;
            ball(d, "#8c5c38", corner + side * x, y, 2.2);
        }
        hang(g, d);
    }

    static void buoy(CellGrid g, int x, int y, int r) {
        CellGrid d = layer();
        GearArt.rod3(d, "#e8e0cc", false, circle(x, y, r, r, 3.2));
        for (double a = 0; a < 6; a += Math.PI / 2) {
            GearArt.rod3(d, "#b8443c", false, x + Math.cos(a - 0.2) * r, y + Math.sin(a - 0.2) * r, 3.3,
                    x + Math.cos(a + 0.2) * r, y + Math.sin(a + 0.2) * r, 3.3);
        }
        for (double a = 0.78; a < 6.2; a += Math.PI / 2) {
            d.line(x + Math.cos(a - 0.5) * (r + 3), y + Math.sin(a - 0.5) * (r + 3), x + Math.cos(a) * (r + 5),
                    y + Math.sin(a) * (r + 5), 1, c("#c8b48c"));
            d.line(x + Math.cos(a) * (r + 5), y + Math.sin(a) * (r + 5), x + Math.cos(a + 0.5) * (r + 3),
                    y + Math.sin(a + 0.5) * (r + 3), 1, c("#c8b48c"));
        }
        d.line(x, y - r - 3, x, 0, 1, c("#c8b48c"));
        hang(g, d);
    }

    static void anchor(CellGrid g, int x, int y) {
        CellGrid d = layer();
        GearArt.rod3(d, "#6c7480", true, circle(x, y - 12, 3, 3, 1.1));
        GearArt.rod3(d, "#6c7480", true, x, y - 9, 1.8, x, y + 14, 1.8);
        GearArt.rod3(d, "#8c6440", false, x - 8, y - 5, 1.5, x + 8, y - 5, 1.5);
        GearArt.rod3(d, "#6c7480", true, bez(1.6, 1.6, x - 12, y + 6, x - 10, y + 18, x + 10, y + 18, x + 12, y + 6));
        d.poly(c("#8c94a0"), x - 15, y + 8, x - 12, y + 1, x - 8, y + 8);
        d.poly(c("#8c94a0"), x + 9, y + 8, x + 12, y + 1, x + 16, y + 8);
        hang(g, d);
    }

    static void floats(CellGrid g, int x) {
        CellGrid d = layer();
        String[] glass = {"#4c9c90", "#5c80b0", "#6ca860"};
        for (int i = 0; i < 3; i++) {
            int bx = x + i * 7 - 7, by = 16 + i % 2 * 12 + i * 3;
            d.line(bx, 0, bx, by, 1, c("#c8b48c"));
            ball(d, glass[i], bx, by, 5 - i % 2);
            d.line(bx - 3, by, bx + 3, by, 1, c("#8c7850"));
            d.box(bx - 3, by - 3, 2, 2, c("#e8fcff"));
        }
        hang(g, d);
    }

    static void star(CellGrid g, int x, int y, int r, String hex) {
        CellGrid d = layer();
        double[] p = new double[20];
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double at = i % 2 == 0 ? r : r * 0.45;
            p[i * 2] = x + Math.cos(a) * at;
            p[i * 2 + 1] = y + Math.sin(a) * at * 0.85;
        }
        GearArt.slab3(d, hex, p);
        GearArt.grit(d, 0.4, 0.18);
        hang(g, d);
    }

    static void shellOn(CellGrid g, int x, int y, String hex) {
        CellGrid d = layer();
        GearArt.disc3(d, hex, x, y, 6, 4.5);
        for (int k = -4; k <= 4; k += 2) {
            mark(d, SHADOW, 0.35, x, y + 4, x + k, y - 4);
        }
        d.box(x - 3, y + 3, 6, 2, c(hex));
        hang(g, d);
    }

    static void jar(CellGrid g, int x, int y) {
        CellGrid d = layer();
        GearArt.slab3(d, "#9cc4c0", x - 5, y - 8, x + 5, y - 8, x + 6, y + 5, x - 6, y + 5);
        for (int i = 0; i < 9; i++) {
            ball(d, new String[] {"#d8c0a0", "#c89490", "#e4dcc0"}[i % 3], x - 3 + i % 3 * 3, y + 3 - i / 3 * 3, 1.6);
        }
        mark(d, SHINE, 0.8, x - 3, y - 6, x - 3, y + 3);
        GearArt.slab3(d, "#8c6440", x - 4, y - 11, x + 4, y - 11, x + 4, y - 8, x - 4, y - 8);
        hang(g, d);
    }

    static void pot(CellGrid g, int x, int y) {
        CellGrid d = layer();
        for (int[] leaf : new int[][] {{-8, -9}, {-4, -14}, {1, -16}, {6, -12}, {9, -7}}) {
            GearArt.rod3(d, "#4c8450", false, bez(1.8, 0.5, x, y - 2, x, y - 8, x + leaf[0] / 2.0, y + leaf[1],
                    x + leaf[0], y + leaf[1]));
        }
        GearArt.slab3(d, "#a8603c", x - 6, y - 3, x + 6, y - 3, x + 4, y + 6, x - 4, y + 6);
        GearArt.slab3(d, "#b8704c", x - 7, y - 4, x + 7, y - 4, x + 7, y - 1, x - 7, y - 1);
        hang(g, d);
    }

    static void coil(CellGrid g, int x, int y) {
        CellGrid d = layer();
        for (int i = 0; i < 3; i++) {
            GearArt.rod3(d, "#c0a878", false, circle(x, y - i * 2.5, 10 - i, 3.6 - i * 0.4, 1.5));
        }
        GearArt.rod3(d, "#c0a878", false, bez(1.4, 1.2, x + 8, y, x + 14, y + 4, x + 16, y - 2, x + 20, y + 2));
        GearArt.grit(d, 0.3, 0.2);
        hang(g, d);
    }

    static void decor(CellGrid g) {
        net(g, 0, 1, 40);
        net(g, 321, -1, 15);
        buoy(g, 72, 22, 10);
        anchor(g, 94, 22);
        floats(g, 224);
        star(g, 16, 40, 7, "#c8684c");
        shellOn(g, 52, 38, "#d8a49c");
        pot(g, 258, 36);
        shellOn(g, 286, 39, "#e4d4b0");
        star(g, 304, 39, 6, "#b86c80");
        coil(g, 20, 176);
        star(g, 60, 175, 7, "#c8804c");
        shellOn(g, 116, 175, "#d8a49c");
        jar(g, 208, 174);
        shellOn(g, 232, 176, "#e4d4b0");
        coil(g, 286, 176);
    }

    /** Cells across the cabinet picture. */
    public static final int WIDTH = 322;
    /** Cells down the cabinet picture. */
    public static final int HEIGHT = 182;

    /** First row of the shelf front under the recesses. */
    private static final int SHELF = 108;

    private static final Map<String, Image> CACHE = new HashMap<>();
    private static final Map<Integer, CellGrid> GEAR = new HashMap<>();
    // drawn once: painting it again on every purchase made buying stutter
    private static final CellGrid BARE = bare();

    /**
     * @param level the level of each piece of kit, in the order hook, rod, cable, fish box, seats
     * @return the shop with those pieces on show, one pixel for each cell
     */
    public static Image shop(int[] level) {
        return CACHE.computeIfAbsent(Arrays.toString(level), key -> cabinet(level).image());
    }
}
