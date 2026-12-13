package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.CellGrid.mix;

import duckkitchen.ui.art.DockArt.Look;
import java.util.function.Consumer;

/** The pause menu's pictures: soup, tea and a lunch box on a table by the water. */
public final class PauseArt {

    private static final int INK = DockArt.INK, SHADE = DockArt.SHADE, WHITE = 0xFFffffff;

    private PauseArt() {
    }

    private static int c(String hex) {
        return argb(hex);
    }

    /** Paints a part with its own dark outline, then lays it over the picture. */
    private static void piece(CellGrid under, Consumer<CellGrid> paint) {
        CellGrid m = new CellGrid(under.wide, under.high);
        paint.accept(m);
        m.outline(DockArt.INK);
        for (int y = 0; y < under.high; y++) {
            for (int x = 0; x < under.wide; x++) {
                if (m.get(x, y) != 0) {
                    under.put(x, y, m.get(x, y));
                }
            }
        }
    }

    private static void part(CellGrid g, String hex, Look look, Consumer<CellGrid> shape) {
        DockArt.part(g, hex, look, shape);
    }

    private static void glow(CellGrid g, int x, int y, int rgb, double a) {
        int under = g.get(x, y);
        g.put(x, y, under == 0 ? (int) (a * 255) << 24 | rgb & 0xFFFFFF : mix(under, rgb, a));
    }

    private static void steam(CellGrid g, int x, int y, int tall) {
        for (int k = -1; k <= 1; k++) {
            for (int i = 0; i < tall - Math.abs(k) * 5; i++) {
                int at = x + k * 11 + (int) Math.round(Math.sin(i * 0.38 + k) * 3);
                glow(g, at, y - i, WHITE, 0.75 - i * 0.6 / tall);
                glow(g, at + 1, y - i, WHITE, 0.5 - i * 0.4 / tall);
            }
        }
    }

    private static void shadow(CellGrid g, int x, int y, int rx, int ry) {
        for (int j = -ry; j <= ry; j++) {
            for (int i = -rx; i <= rx; i++) {
                if (i * i / (double) (rx * rx) + j * j / (double) (ry * ry) <= 1) {
                    g.put(x + i, y + j, mix(g.get(x + i, y + j), SHADE, 0.35));
                }
            }
        }
    }

    /** A deep soup bowl seen from a little above, with the fish in it. */
    private static void soup(CellGrid g, int x, int y) {
        shadow(g, x + 3, y + 22, 36, 8);
        piece(g, m -> {
            part(m, "#3c68b0", Look.ROUND, s -> {
                s.poly(1, x - 33, y, x + 33, y, x + 27, y + 14, x + 14, y + 22, x - 14, y + 22, x - 27, y + 14);
            });
            for (int i = -26; i <= 26; i += 8) {
                m.box(x + i, y + 10, 4, 2, c("#fbf0d4"));
                m.box(x + i + 1, y + 8, 2, 6, c("#fbf0d4"));
            }
        });
        piece(g, m -> part(m, "#fbf0d4", Look.ROUND, s -> s.oval(x, y, 34, 13, 1)));
        piece(g, m -> m.oval(x, y + 1, 29, 10, c("#e89c48")));
        g.oval(x - 8, y - 2, 14, 4, c("#f4b860"));
        piece(g, m -> part(m, "#ff9c6c", Look.ROUND, s -> {
            s.oval(x - 4, y - 2, 12, 6, 1);
            s.poly(1, x + 5, y - 2, x + 16, y - 9, x + 13, y - 2, x + 16, y + 4);
        }));
        g.box(x - 11, y - 4, 2, 2, INK);
        g.put(x - 11, y - 4, WHITE);
        piece(g, m -> part(m, "#fbf6e8", Look.ROUND, s -> s.oval(x + 17, y + 3, 7, 4, 1)));
        g.oval(x + 17, y + 3, 3, 2, c("#f4b840"));
        for (int[] leaf : new int[][] {{-20, 2}, {-15, 5}, {8, 7}, {-2, 6}}) {
            piece(g, m -> m.box(x + leaf[0], y + leaf[1], 4, 2, c("#6cb460")));
        }
    }

    /** A teapot with its cup. */
    private static void tea(CellGrid g, int x, int y) {
        shadow(g, x + 4, y + 22, 38, 8);
        piece(g, m -> part(m, "#5ca894", Look.ROUND, s -> {
            s.line(x + 15, y + 8, x + 33, y - 10, 7, 1);
        }));
        piece(g, m -> part(m, "#8c5c3c", Look.ROUND, s -> {
            for (int a = 0; a <= 30; a++) {
                double t = Math.PI + a * Math.PI / 30;
                s.box((int) Math.round(x + Math.cos(t) * 19) - 2, (int) Math.round(y - 10 + Math.sin(t) * 19) - 2, 4, 4, 1);
            }
        }));
        piece(g, m -> {
            part(m, "#5ca894", Look.ROUND, s -> s.oval(x, y + 3, 27, 21, 1));
            m.box(x - 20, y + 18, 40, 3, c("#3c7864"));
        });
        piece(g, m -> part(m, "#fbf0d4", Look.ROUND, s -> s.oval(x - 3, y + 4, 12, 11, 1)));
        piece(g, m -> part(m, "#e8786c", Look.ROUND, s -> {
            s.oval(x - 5, y + 4, 6, 4, 1);
            s.poly(1, x - 1, y + 4, x + 5, y, x + 5, y + 8);
        }));
        piece(g, m -> part(m, "#3c7864", Look.ROUND, s -> s.round(x - 13, y - 21, 26, 7, 3, 1)));
        piece(g, m -> part(m, "#f4d080", Look.ROUND, s -> s.oval(x, y - 23, 4, 3.5, 1)));
        piece(g, m -> part(m, "#fbf0d4", Look.ROUND, s -> s.poly(1, x - 39, y + 10, x - 24, y + 10, x - 27, y + 23, x - 36, y + 23)));
        piece(g, m -> m.oval(x - 31.5, y + 10, 7.5, 2.5, c("#b8c878")));
    }

    /** A lunch box with sides, wrapped and tied. */
    private static void box(CellGrid g, int x, int y) {
        shadow(g, x + 6, y + 22, 38, 8);
        piece(g, m -> part(m, "#c8483c", Look.ROUND, s -> s.round(x - 30, y - 8, 56, 31, 4, 1)));
        piece(g, m -> part(m, "#8c3030", Look.FLAT, s -> s.poly(1, x + 26, y - 6, x + 36, y - 14, x + 36, y + 13, x + 26, y + 22)));
        piece(g, m -> part(m, "#e0645c", Look.DECK, s -> s.poly(1, x - 30, y - 8, x - 18, y - 17, x + 36, y - 17, x + 26, y - 8)));
        for (int j : new int[] {y + 6, y + 7}) {
            g.box(x - 29, j, 55, 1, c(j == y + 6 ? "#5c1c24" : "#e0746c"));
        }
        piece(g, m -> part(m, "#f4d080", Look.ROUND, s -> {
            s.box(x - 6, y - 8, 9, 31, 1);
            s.poly(1, x - 6, y - 8, x + 4, y - 17, x + 13, y - 17, x + 3, y - 8);
        }));
        piece(g, m -> part(m, "#f4d080", Look.ROUND, s -> {
            s.oval(x - 8, y - 20, 11, 6, 1);
            s.oval(x + 14, y - 22, 10, 6, 1);
        }));
        piece(g, m -> part(m, "#d8a848", Look.ROUND, s -> s.oval(x + 3, y - 18, 5, 5, 1)));
        for (int i = -22; i <= 18; i += 13) {
            if (Math.abs(i) > 8) {
                g.oval(x + i, y + 15, 3, 3, c("#f4d080"));
                g.put(x + i, y + 15, c("#c8483c"));
            }
        }
    }

    /** A gold ring and sparkles round the choice under the pointer. */
    private static void chosen(CellGrid g, int x, int y) {
        for (int a = 0; a < 200; a++) {
            double t = a * Math.PI / 100;
            for (int k = 0; k < 7; k++) {
                int px = (int) Math.round(x + Math.cos(t) * (45 + k)), py = (int) Math.round(y + 4 + Math.sin(t) * (34 + k));
                glow(g, px, py, c("#ffe070"), 0.55 - k * 0.08);
            }
        }
        for (int[] s : new int[][] {{-44, -26, 4}, {46, -22, 3}, {38, 30, 2}, {-48, 20, 2}}) {
            for (int i = -s[2]; i <= s[2]; i++) {
                g.put(x + s[0] + i, y + s[1], c("#fff8d0"));
                g.put(x + s[0], y + s[1] + i, c("#fff8d0"));
            }
            g.box(x + s[0] - 1, y + s[1] - 1, 3, 3, c("#fff8d0"));
        }
    }

    /** A plank with pointed ends, as on the title's signpost. */
    private static void label(CellGrid g, int x, int y, boolean lit) {
        piece(g, m -> part(m, lit ? "#f4d080" : "#b8844c", Look.DECK,
                s -> s.poly(1, x - 38, y + 9, x - 31, y, x + 31, y, x + 38, y + 9, x + 31, y + 18, x - 31, y + 18)));
        for (int dx : new int[] {-30, 29}) {
            g.box(x + dx, y + 8, 2, 2, INK);
        }
    }

    /** A wooden sign on two ropes from the top of the screen, its upper edge at the given row. */
    private static void hanging(CellGrid g, int cx, int top) {
        for (int x : new int[] {cx - 52, cx + 50}) {
            for (int y = 0; y < top; y++) {
                g.box(x, y, 2, 1, c(y % 4 < 2 ? "#e4cc94" : "#8c744c"));
            }
        }
        piece(g, m -> part(m, "#a86c40", Look.DECK, s -> s.round(cx - 66, top, 132, 30, 5, 1)));
        for (int x : new int[] {cx - 62, cx + 59}) {
            for (int y : new int[] {top + 4, top + 24}) {
                g.box(x, y, 3, 3, c("#f4d080"));
            }
        }
    }

    private static void lantern(CellGrid g, int x, int y) {
        for (int j = -26; j <= 26; j++) {
            for (int i = -26; i <= 26; i++) {
                double d = Math.hypot(i, j);
                if (d < 26) {
                    glow(g, x + i, y + j, c("#ffc870"), d < 14 ? 0.34 : 0.15);
                }
            }
        }
        g.line(x, 0, x, y - 14, 1, INK);
        piece(g, m -> {
            part(m, "#e8584c", Look.ROUND, s -> s.oval(x, y, 11, 14, 1));
            for (int j : new int[] {-7, 0, 7}) {
                m.box(x - 10, y + j, 20, 1, c("#a83430"));
            }
            m.box(x - 3, y - 4, 6, 9, c("#ffe8a0"));
            m.box(x - 5, y - 16, 10, 3, INK);
            m.box(x - 5, y + 13, 10, 3, INK);
        });
    }

    /**
     * A low table on the pier with the three dishes. The frozen game shows through everywhere
     * else.
     *
     * @param chosenIndex which dish glows, 0 soup, 1 tea, 2 lunch box
     * @return the picture, 320 by 260 cells of three: the legs run on below the screen, so that
     *         the table can be drawn smaller
     */
    public static CellGrid table(int chosenIndex) {
        CellGrid g = new CellGrid(320, 260);
        piece(g, m -> {
            part(m, "#7c5034", Look.ROUND, s -> {
                s.box(30, 142, 12, 110, 1);
                s.box(278, 142, 12, 110, 1);
            });
        });
        piece(g, m -> part(m, "#c88c54", Look.DECK, s -> s.poly(1, 12, 128, 34, 78, 286, 78, 308, 128)));
        for (int y : new int[] {90, 104, 118}) {
            for (int x = 20; x < 300; x++) {
                if (g.get(x, y) != 0) {
                    g.put(x, y, mix(g.get(x, y), SHADE, 0.2));
                }
            }
        }
        piece(g, m -> part(m, "#a86c40", Look.WALL, s -> s.box(12, 128, 297, 14, 1)));
        piece(g, m -> {
            part(m, "#33589c", Look.CLOTH, s -> s.poly(1, 34, 124, 46, 88, 274, 88, 286, 124));
            for (int x = 46; x < 276; x += 4) {
                m.put(x, 91, c("#fbf0d4"));
                m.put(x, 121, c("#fbf0d4"));
            }
        });
        int[] at = {70, 160, 252};
        if (chosenIndex >= 0) {
            chosen(g, at[chosenIndex], 96);
        }
        soup(g, 70, 90);
        steam(g, 70, 82, 30);
        tea(g, 164, 92);
        steam(g, 198, 78, 18);
        box(g, 246, 92);
        for (int i = 0; i < 3; i++) {
            label(g, at[i], 146, i == chosenIndex);
        }
        // chopsticks resting by the soup
        for (int k = 0; k < 2; k++) {
            int off = k * 4;
            piece(g, m -> part(m, "#e4b878", Look.ROUND, s -> s.line(108 + off, 126, 126 + off, 96, 3, 1)));
        }
        return g;
    }

    /**
     * @param top row of the sign's upper edge
     * @return the wooden sign on its two ropes, in the middle of the screen
     */
    public static CellGrid sign(int top) {
        CellGrid g = new CellGrid(320, 180);
        hanging(g, 160, top);
        return g;
    }

    /** @return the two lanterns in the upper corners */
    public static CellGrid lamps() {
        CellGrid g = new CellGrid(320, 180);
        lantern(g, 36, 34);
        lantern(g, 284, 34);
        return g;
    }

    /**
     * The sign and lanterns alone, for the question before quitting.
     *
     * @param chosenIndex which answer is lit, 0 yes, 1 no
     * @return the picture, 320 by 180 cells of three
     */
    public static CellGrid ask(int chosenIndex) {
        CellGrid g = new CellGrid(320, 180);
        for (int i = 0; i < 2; i++) {
            int x = 120 + i * 80;
            g.line(x - 22, 89, x - 22, 103, 1, c("#e4cc94"));
            g.line(x + 22, 89, x + 22, 103, 1, c("#e4cc94"));
            label(g, x, 101, i == chosenIndex);
        }
        hanging(g, 160, 61);
        lantern(g, 36, 34);
        lantern(g, 284, 34);
        return g;
    }
}
