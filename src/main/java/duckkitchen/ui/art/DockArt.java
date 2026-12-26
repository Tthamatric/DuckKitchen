package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.CellGrid.mix;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

/**
 * The dock and bar at the three places, painted cell by cell in the fish's way of shading (dark top
 * edge, a band of light, dithered belly), with side faces, reflections and four distances. The
 * picture comes in two layers so that the guests can sit between them.
 */
public final class DockArt {

    /** Cells down the picture. */
    public static final int HEIGHT = 180;
    /** Cells added on the left of the first design, for the mermaid's rock. */
    public static final int LEFT = 40;
    private static final int BASE = 480, H = HEIGHT;
    static final int INK = 0xFF1d1420, SHADE = 0xFF241a46, SHINE = 0xFFfff6d6;
    private static final int HORIZON = 101;

    enum Look { ROUND, WALL, ROOF, DECK, CLOTH, FLAT }

    /** Sky from top to horizon for each place: noon, evening, night, early morning. */
    private static final String[][][] SKIES = {
        {{"#2c90e4", "#86cef6", "#c4ecfa", "#f0fbf4"}, {"#46387a", "#a4588c", "#ee7c70", "#ffb870", "#ffe4a8"},
         {"#080c24", "#121a40", "#24346a", "#405a9c"}, {"#7ca8e4", "#b4c4f0", "#f0ccd8", "#ffdcc0", "#fff4d4"}},
        {{"#6c88a4", "#92a8bc", "#b8c6cc", "#dce0d8"}, {"#33324e", "#6c4c68", "#b86c64", "#e49c74", "#f0c494"},
         {"#0a0c1c", "#141a30", "#222c48", "#344464"}, {"#7484a8", "#a4a8c0", "#d0b8c0", "#ecd0c0", "#f4e4d0"}},
        {{"#2c3c9c", "#4c64c4", "#7c8cdc", "#b4c0f0"}, {"#241458", "#5c2c80", "#a8488c", "#e47c90"},
         {"#04041c", "#0c0c34", "#18205c", "#2c3c80"}, {"#4c4c9c", "#8474c0", "#bc98d4", "#f0c4dc"}}};
    private static final String[][][] SEAS = {
        {{"#a0ece0", "#34c0c8", "#1890b0", "#106088"}, {"#f09880", "#9c5c88", "#554476", "#262a56"},
         {"#2c608c", "#16486c", "#0a2c4c", "#041428"}, {"#f4d8cc", "#9cc4d4", "#4c8cac", "#245478"}},
        {{"#9cb4b8", "#5c808c", "#3c6070", "#243e50"}, {"#c88478", "#74546c", "#40405c", "#1c2438"},
         {"#283c5c", "#182844", "#0c182c", "#040c18"}, {"#d8c8c4", "#8ca4b0", "#506c80", "#2c4458"}},
        {{"#6c84dc", "#344cac", "#202c7c", "#101450"}, {"#c064a0", "#64308c", "#341c64", "#14103c"},
         {"#1c3c84", "#101c5c", "#080c38", "#02041c"}, {"#d4a4dc", "#7478c4", "#40489c", "#1c2060"}}};

    /** The sheet being painted; each depth of the picture has one of its own. */
    private CellGrid back;
    private final CellGrid front;
    /** Everything standing in the water, kept for its reflection. */
    private final CellGrid things;
    private final int map;
    private final int phase;
    private final boolean wet;
    private final boolean snow;
    private boolean dawn;
    /** Set while painting a name board, which snow must not bury. */
    private boolean board;
    /** Cells the counter and pier are longer than in the first design. */
    private final int more;
    /** Cells across. */
    private final int wide;

    private DockArt(int map, int phase, boolean wet, boolean snow, int more) {
        this.map = map;
        this.phase = phase;
        this.wet = wet;
        this.snow = snow;
        this.more = more;
        this.wide = LEFT + BASE + more;
        back = new CellGrid(wide, H);
        front = new CellGrid(wide, H);
        things = new CellGrid(wide, H);
    }

    /**
     * @param map 0 Coral Island, 1 Shipwreck Bay, 2 Glowing Deep
     * @param time 0 noon, 1 evening, 2 night, 3 early morning
     * @param wet true while it rains
     * @param snow true on a day of snow
     * @param more cells to lengthen the counter and pier by, for extra chairs
     * @return from far to near: sky, clouds, far hills, sea, the place's own things, what stands
     *         behind the guests, the boat, and what stands before the guests
     */
    public static CellGrid[] scene(int map, int time, boolean wet, boolean snow, int more) {
        return scene(map, time, wet, snow, more, true);
    }

    /** @param mirror false to leave the dock's own things out of the water, as on the title screen */
    static CellGrid[] scene(int map, int time, boolean wet, boolean snow, int more, boolean mirror) {
        // early morning is the daytime picture under a low pink sun
        DockArt s = new DockArt(map, time == 3 ? 0 : time, wet, snow, more);
        s.dawn = time == 3;
        CellGrid sky = s.back;
        s.sky();
        CellGrid clouds = s.back;
        CellGrid far = s.fresh();
        // the bay's title has a lighthouse of its own, up close
        s.noTower = !mirror && map == 1;
        s.far();
        CellGrid sea = s.fresh();
        s.sea();
        CellGrid place = s.fresh();
        s.place();
        s.fade(place);
        CellGrid middle = s.fresh();
        s.mermaidRock();
        CellGrid boat = s.fresh();
        s.sailBoat();
        s.back = middle;
        s.hut();
        s.stall();
        s.yatai();
        s.pier();
        s.back = sea;
        if (mirror) {
            s.reflect();
        }
        s.near();
        if (mirror) {
            s.lamps();
        }
        if (snow) {
            s.snowman();
        }
        if (s.dawn) {
            s.mist();
        }
        return new CellGrid[] {sky, clouds, far, sea, place, middle, boat, s.front};
    }

    /** @return the place's own things as bold as they are painted, for the title screen */
    static CellGrid farPlace(int map, int time) {
        DockArt s = new DockArt(map, time, false, false, 0);
        s.forTitle = true;
        CellGrid sheet = s.fresh();
        s.place();
        return sheet;
    }

    private CellGrid fresh() {
        back = new CellGrid(wide, H);
        return back;
    }

    /** The place's own things take on the colour of the air, so the boat stands clear of them. */
    private void fade(CellGrid sheet) {
        double amount = map == 1 ? 0.55 : map == 0 ? 0.4 : 0.3;
        int haze = air();
        for (int y = 0; y < sheet.high; y++) {
            for (int x = 0; x < sheet.wide; x++) {
                int col = sheet.get(x, y);
                if (col != 0) {
                    sheet.put(x, y, col & 0xff000000 | mix(col | 0xff000000, haze, amount) & 0xffffff);
                }
            }
        }
    }

    private static int c(String hex) {
        return argb(hex);
    }

    private String[] by(String[] day, String[] evening, String[] night) {
        return phase == 0 ? day : phase == 1 ? evening : night;
    }

    private String by(String day, String evening, String night) {
        return phase == 0 ? day : phase == 1 ? evening : night;
    }

    private static void blend(CellGrid g, int x, int y, int col, double t) {
        int old = g.get(x, y);
        if (old != 0 && t > 0) {
            g.put(x, y, mix(old, col, Math.min(1, t)));
        }
    }

    private static boolean lit(int col) {
        return col == argb("#ffdc7c") || col == argb("#ffe8a0") || col == argb("#ffe070");
    }

    // ---- brushes ----

    /** One piece of an object, shaded by its kind. */
    static void part(CellGrid g, String hex, Look look, Consumer<CellGrid> shape) {
        CellGrid m = new CellGrid(g.wide, g.high);
        int W = g.wide, H = g.high;
        shape.accept(m);
        int base = c(hex);
        int left = W, right = 0, top = H;
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                if (m.get(x, y) != 0) {
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                    top = Math.min(top, y);
                }
            }
        }
        for (int x = left; x <= right; x++) {
            int start = 0, end = -1;
            for (int y = 0; y < H; y++) {
                if (m.get(x, y) == 0) {
                    continue;
                }
                if (y > end) {
                    start = y;
                    end = y;
                    while (end < H - 1 && m.get(x, end + 1) != 0) {
                        end++;
                    }
                }
                double t = (y - start + 0.5) / (end - start + 1);
                boolean check = (x + y) % 2 == 0;
                int col = base;
                switch (look) {
                    case ROUND -> {
                        if (y == start) {
                            col = mix(base, SHADE, 0.3);
                        } else if (t < 0.2) {
                            col = check || t < 0.12 ? mix(base, SHADE, 0.18) : base;
                        } else if (t < 0.42) {
                            col = mix(base, SHINE, check && t > 0.33 ? 0.1 : 0.34);
                        } else if (t > 0.84) {
                            col = mix(base, SHADE, 0.36);
                        } else if (t > 0.62) {
                            col = mix(base, SHADE, check || t > 0.73 ? 0.22 : 0.06);
                        } else if (x % 4 == (y / 2 % 2) * 2 && y % 2 == 0) {
                            col = mix(base, SHINE, 0.2);
                        }
                        if (m.get(x - 1, y) == 0 || m.get(x - 2, y) == 0) {
                            col = mix(col, SHINE, 0.16);
                        }
                        if (m.get(x + 1, y) == 0 || m.get(x + 3, y) == 0 && check) {
                            col = mix(col, SHADE, 0.28);
                        }
                    }
                    case WALL -> {
                        int seam = (x - left) % 7;
                        if (seam == 0) {
                            col = mix(base, SHADE, 0.26);
                        } else if (seam == 1) {
                            col = mix(base, SHINE, 0.2);
                        } else if ((x * 13 + y / 3 * 7) % 29 == 0) {
                            col = mix(base, SHADE, 0.16);
                        }
                        // shadow under whatever hangs over it, then light from the left
                        int down = y - start;
                        if (down < 7) {
                            col = mix(col, SHADE, down < 3 ? 0.42 : down < 5 || check ? 0.24 : 0);
                        } else if (end - y < 3) {
                            col = mix(col, SHADE, 0.22);
                        }
                        if (x - left < 3) {
                            col = mix(col, SHINE, 0.2);
                        } else if (right - x < 4) {
                            col = mix(col, SHADE, 0.2);
                        }
                    }
                    case ROOF -> {
                        int row = (y - top) / 5, ox = (x + row % 2 * 4) % 8, oy = (y - top) % 5;
                        if (oy == 4 && ox > 0 && ox < 7 || oy == 3 && (ox == 0 || ox == 7)) {
                            col = mix(base, SHADE, 0.45);
                        } else if (oy == 4 || ox == 0) {
                            col = mix(base, SHADE, 0.22);
                        } else if (oy == 0 || ox == 1 && oy < 3) {
                            col = mix(base, SHINE, 0.28);
                        } else if (oy == 1 && check) {
                            col = mix(base, SHINE, 0.14);
                        }
                        double across = (x - left) / (double) Math.max(1, right - left);
                        col = mix(col, across < 0.5 ? SHINE : SHADE, Math.abs(across - 0.5) * 0.36);
                    }
                    case DECK -> {
                        if (y == start) {
                            col = mix(base, SHINE, 0.42);
                        } else if ((x + y / 3 * 11) % 17 < 6 && y % 2 == 0) {
                            col = mix(base, SHADE, 0.12);
                        } else if (y == end) {
                            col = mix(base, SHADE, 0.3);
                        }
                    }
                    case CLOTH -> {
                        double fold = Math.sin(x * 0.42 + y * 0.05);
                        col = fold > 0.35 ? mix(base, SHINE, check || fold > 0.7 ? 0.3 : 0.1)
                                : fold < -0.35 ? mix(base, SHADE, check || fold < -0.7 ? 0.24 : 0.08) : base;
                        if (t > 0.86) {
                            col = mix(col, SHADE, 0.2);
                        }
                    }
                    default -> {
                    }
                }
                g.put(x, y, col);
            }
        }
    }

    /** One object: painted alone, inked once round the outside, tinted by the hour, laid over. */
    private void thing(CellGrid under, Consumer<CellGrid> paint) {
        CellGrid m = new CellGrid(BASE + more, H);
        paint.accept(m);
        m.outline(INK);
        if (snow && !board) {
            cap(m);
        }
        int tint = c(dawn ? "#c8a0d0" : by("#ffffff", "#c85c6c", "#0e1640"));
        double t = dawn ? 0.13 : phase == 0 ? 0 : phase == 1 ? 0.14 : forTitle ? 0.16 : 0.42;
        if (wet) {
            tint = mix(tint, c("#40546c"), phase == 2 ? 0.2 : 0.8);
            t = Math.max(t, 0.18);
        }
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < m.wide; x++) {
                int col = m.get(x, y);
                if (col != 0) {
                    int shown = t == 0 || lit(col) ? col : mix(col, tint, t);
                    under.put(x + LEFT, y, shown);
                    things.put(x + LEFT, y, shown);
                }
            }
        }
    }

    /** One piece of another screen's picture: painted alone, inked once round the outside, laid over. */
    static void piece(CellGrid under, Consumer<CellGrid> paint) {
        CellGrid alone = new CellGrid(under.wide, under.high);
        paint.accept(alone);
        alone.outline(INK);
        for (int y = 0; y < under.high; y++) {
            for (int x = 0; x < under.wide; x++) {
                if (alone.get(x, y) != 0) {
                    under.put(x, y, alone.get(x, y));
                }
            }
        }
    }

    /** Snow lying along the top of whatever is thick enough to hold it. */
    private void cap(CellGrid m) {
        CellGrid top = new CellGrid(m.wide, H);
        for (int x = 0; x < m.wide; x++) {
            for (int y = 1; y < H - 5; y++) {
                if (m.get(x, y) != 0 && m.get(x, y - 1) == 0 && m.get(x, y + 5) != 0) {
                    int deep = 4 + (int) Math.round(Math.sin(x * 0.55) + Math.sin(x * 0.23));
                    for (int k = 0; k < deep; k++) {
                        top.put(x, y + k, c(k == deep - 1 ? "#a8c0e4" : k == 0 ? "#ffffff" : "#e8f2ff"));
                    }
                    top.put(x, y - 1, INK);
                }
            }
        }
        for (int x = 0; x < m.wide; x++) {
            for (int y = 0; y < H; y++) {
                if (top.get(x, y) != 0) {
                    m.put(x, y, top.get(x, y));
                }
            }
        }
    }

    /** A duck snowman by the kitchen door. */
    private void snowman() {
        thing(front, m -> {
            m.oval(238, 132, 12, 11, c("#c4d4f0"));
            m.oval(236, 131, 11, 10, c("#f6faff"));
            m.oval(238, 115, 9, 9, c("#c4d4f0"));
            m.oval(237, 114, 8, 8, c("#f6faff"));
            m.box(231, 111, 2, 3, INK);
            m.box(240, 111, 2, 3, INK);
            m.oval(236.5, 117, 4, 2, c("#ff9c3c"));
            m.box(228, 122, 19, 4, c("#e0584c"));
            m.box(241, 126, 4, 9, c("#c43c38"));
            m.box(235, 130, 2, 2, c("#3c3050"));
            m.box(235, 135, 2, 2, c("#3c3050"));
        });
    }

    private static void box(CellGrid g, String hex, double x, double y, double w, double h) {
        g.box(x, y, w, h, c(hex));
    }

    private static void ring(CellGrid m, double x, double y) {
        part(m, "#e0584c", Look.ROUND, s -> s.oval(x, y, 7, 7, 1));
        box(m, "#fbf4e4", x - 1.5, y - 7, 3, 4);
        box(m, "#fbf4e4", x - 1.5, y + 3, 3, 4);
        box(m, "#fbf4e4", x - 7, y - 1.5, 4, 3);
        box(m, "#fbf4e4", x + 3, y - 1.5, 4, 3);
        m.oval(x, y, 3.4, 3.4, INK);
        m.oval(x, y, 2.2, 2.2, c("#3c2c40"));
    }

    private static void bands(CellGrid g, int top, int bottom, String... hex) {
        for (int y = top; y < bottom; y++) {
            double at = (y - top) / (double) (bottom - top) * (hex.length - 1);
            int i = Math.min((int) at, hex.length - 2);
            double f = at - i;
            for (int x = 0; x < g.wide; x++) {
                double d = ((x % 2) * 2 + (y % 2) * 3) % 4 / 4.0 + 0.125;
                double step = Math.floor(f * 4 + d) / 4.0;
                g.put(x, y, mix(c(hex[i]), c(hex[i + 1]), Math.min(1, step)));
            }
        }
    }

    /** Early on, mist still lies in strips on the water behind everything. */
    private void mist() {
        for (int[] band : new int[][] {{99, 7}, {112, 3}, {126, 2}}) {
            for (int y = band[0] - band[1]; y <= band[0] + band[1]; y++) {
                for (int x = 0; x < wide; x++) {
                    if (things.get(x, y) == 0) {
                        double drift = Math.sin(x * 0.035 + band[0]) * 0.5 + 0.5;
                        blend(back, x, y, c("#fff0ee"),
                                (1 - Math.abs(y - band[0]) / (double) (band[1] + 1)) * (0.2 + 0.35 * drift));
                    }
                }
            }
        }
    }

    // ---- sky and far away ----

    private void sky() {
        CellGrid g = back;
        if (wet) {
            if (phase == 2) {
                bands(g, 0, HORIZON, "#080c1c", "#101830", "#1c2844", "#2c3c58");
            } else {
                bands(g, 0, HORIZON, "#46546c", "#627490", "#8497ac", "#a9b9c4");
            }
        } else if (snow) {
            bands(g, 0, HORIZON, by(new String[] {"#8c9cc0", "#b4c0dc", "#dce4f4", "#f8f4fc"},
                    new String[] {"#585888", "#9484ac", "#d8a8bc", "#f8d4c8"},
                    new String[] {"#101834", "#222c54", "#38467c", "#586898"}));
        } else {
            bands(g, 0, HORIZON, SKIES[map][dawn ? 3 : phase]);
        }
        if (phase == 2 && !wet) {
            for (int i = 0; i < 110; i++) {
                int x = i * 97 % wide, y = i * 53 % 80;
                blend(g, x, y, c("#fff8e0"), i % 4 == 0 ? 1 : 0.5);
                if (i % 13 == 0) {
                    for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        blend(g, x + d[0], y + d[1], c("#fff8e0"), 0.45);
                    }
                }
            }
        }
        if (!wet) {
            int sx = LEFT + (dawn ? 30 : phase == 1 ? 262 : phase == 0 ? 256 : 300);
            int sy = dawn ? 74 : phase == 1 ? 78 : phase == 0 ? 16 : 24;
            int light = c(dawn ? "#ffe0b8" : by("#fffbd0", "#fff0b0", "#f4f0d0"));
            for (int y = 0; y < HORIZON; y++) {
                for (int x = sx - 46; x <= sx + 46; x++) {
                    double d = Math.hypot(x - sx, y - sy);
                    if (d < 44) {
                        blend(g, x, y, light, d < 15 ? 0.4 : d < 22 ? 0.24 : d < 32 ? 0.12 : 0.05);
                    }
                }
            }
            g.oval(sx, sy, 11, 11, light);
            g.oval(sx - 1.5, sy - 1.5, 8, 8, mix(light, c("#ffffff"), 0.45));
            g.oval(sx - 3, sy - 3, 4, 4, mix(light, c("#ffffff"), 0.8));
            if (phase == 2) {
                g.oval(sx + 4, sy + 2, 2.5, 2.5, c("#cfc8a0"));
                g.oval(sx - 3, sy + 5, 1.5, 1.5, c("#cfc8a0"));
            }
        }
        // high thin clouds far off, then the big ones nearer
        back = new CellGrid(wide, H);
        for (int[] s : new int[][] {{20, 88, 26}, {86, 92, 40}, {204, 86, 30}, {330, 90, 52}, {436, 84, 34}}) {
            int haze = c(wet ? by("#b8c6d0", "#b8c6d0", "#34466a")
                    : dawn ? "#ffe4e0" : by("#ffffff", "#ffc8a8", "#4a5c94"));
            for (int k = 0; k < s[2]; k++) {
                soft(s[0] + k, s[1], haze, 0.5);
                if (k > 4 && k < s[2] - 7) {
                    soft(s[0] + k, s[1] - 1, haze, 0.35);
                    soft(s[0] + k + 3, s[1] + 1, haze, 0.28);
                }
            }
        }
        if (wet) {
            int[] across = {30, 118, 176, 262, 318, 414, 468};
            int[] down = {34, 44, 30, 47, 36, 42, 32};
            for (int i = 0; i < across.length; i++) {
                cloud(across[i], down[i], 0.55 + i * 5 % 4 * 0.09);
            }
            int[] near = {6, 92, 214, 296, 380, 482};
            double[] size = {1.9, 1.35, 2.1, 1.1, 1.8, 1.4};
            for (int i = 0; i < near.length; i++) {
                cloud(near[i], 6 + i * 7 % 11, size[i]);
            }
        } else {
            cloud(44, 32, 1.25);
            cloud(228, 24, 0.85);
            cloud(362, 48, 1.4);
            for (int[] b : new int[][] {{118, 28}}) {
                if (phase != 2) {
                    for (int[] d : new int[][] {{-4, -1}, {-3, -2}, {-2, -2}, {-1, -1}, {0, 0}, {1, -1}, {2, -2},
                            {3, -2}, {4, -1}}) {
                        back.put(b[0] + d[0], b[1] + d[1], c("#4a3c58"));
                    }
                }
            }
        }
    }

    /** Lays a see-through colour on a sheet that has nothing there yet. */
    private void soft(int x, int y, int col, double a) {
        back.put(x, y, (int) (a * 255) << 24 | col & 0xFFFFFF);
    }

    /** Puffs lit from the upper left, flat underneath, with a soft rim and no black line. */
    private void cloud(int cx, int cy, double s) {
        double[][] puffs = {{-19, 1, 9}, {-7, -6, 13}, {9, -3, 11}, {21, 2, 8}, {1, 2, 13}};
        int body = c(wet ? (phase == 2 ? "#252f4a" : "#8e9cb0") : dawn ? "#ffe8e4" : by("#ffffff", "#ffd2ba", "#566698"));
        int shade = c(wet ? (phase == 2 ? "#141b30" : "#64728a") : dawn ? "#c8a4d0" : by("#b4d6f2", "#cc789c", "#33427a"));
        int rim = c(wet ? (phase == 2 ? "#3c4a6c" : "#b6c2d0") : by("#ffffff", "#fff2d4", "#93a4d6"));
        int floor = (int) (cy + 7 * s);
        for (double[] p : puffs) {
            double px = cx + p[0] * s, py = cy + p[1] * s, r = p[2] * s;
            for (int y = (int) (py - r); y <= Math.min(floor, py + r); y++) {
                for (int x = (int) (px - r - 1); x <= px + r + 1; x++) {
                    double nx = (x + 0.5 - px) / r, ny = (y + 0.5 - py) / (r * 0.85);
                    double d = nx * nx + ny * ny;
                    if (d > 1 || y < 0) {
                        continue;
                    }
                    double light = -0.55 * nx - 0.8 * ny;
                    int col = body;
                    if (d > 0.72 && light > 0.5) {
                        col = rim;
                    } else if (light < -0.45 || y > floor - 2 * s) {
                        col = shade;
                    } else if ((light < -0.15 || y > floor - 5 * s) && (x + y) % 2 == 0) {
                        col = shade;
                    }
                    back.put(x, y, col);
                }
            }
        }
    }

    /** @return the colour of the air at the horizon */
    private int air() {
        return c(wet ? (phase == 2 ? "#2c3c58" : "#a9b9c4") : dawn ? new String[] {"#fbe0d8", "#e8d0cc", "#ecc8e4"}[map]
                : by(new String[] {"#e4f6f4", "#d4dcd8", "#b8c4f0"}[map], new String[] {"#ffcc98", "#e0a884", "#d878a0"}[map],
                        new String[] {"#3c5490", "#34445c", "#28387c"}[map]));
    }

    private void far() {
        int air = air();
        int land = c(dawn ? new String[] {"#4c6088", "#5c5c74", "#4c3c84"}[map]
                : by(new String[] {"#2c7868", "#4c5c68", "#2c2468"}[map], new String[] {"#4c2c58", "#3c2c44", "#2c1450"}[map],
                        new String[] {"#0c1430", "#0c1020", "#0c0830"}[map]));
        // three ridges: the farther, the paler
        double[][] ridge = {{92, 14, 0.031, 1.2, 0.74}, {97, 11, 0.047, 4.0, 0.52}, {101, 9, 0.071, 2.2, 0.24}};
        for (double[] r : ridge) {
            int col = mix(land, air, wet ? Math.min(0.9, r[4] + 0.2) : r[4]);
            for (int x = 0; x < wide; x++) {
                double h = r[1] * Math.max(0, Math.sin(x * r[2] + r[3]) + 0.5 * Math.sin(x * r[2] * 2.7));
                if (map == 1) {
                    h = h * 1.5 + (h > 3 ? Math.floor((x + r[0]) / 9 % 3) * 3 : 0);
                } else if (map == 2) {
                    h = h * 1.1 + Math.pow(Math.abs(Math.sin(x * r[2] * 2.3 + r[3])), 8) * 22;
                }
                if (r[4] < 0.3 && map == 0) {
                    h += h > 2 ? Math.abs(Math.sin(x * 1.1)) * 1.6 : 0;
                }
                for (int y = (int) (r[0] - h); y < HORIZON; y++) {
                    back.put(x, y, y == (int) (r[0] - h) ? mix(col, air, 0.35) : col);
                }
            }
        }
        // two tiny boats out at sea
        for (int[] at : new int[][] {{206, 100}, {136, 99}}) {
            int col = mix(c("#fbf4e4"), air, 0.35);
            int x = at[0] + LEFT;
            back.poly(col, x, at[1] - 8, x + 5, at[1] - 1, x, at[1] - 1);
            back.box(x - 3, at[1], 10, 2, mix(land, air, 0.2));
        }
        // lighthouse on its own rock, a little nearer than the hills
        CellGrid m = new CellGrid(wide, H);
        part(m, "#8c8498", Look.ROUND, s -> s.oval(156, 99, 15, 5, 1));
        part(m, "#9c98ac", Look.ROUND, s -> s.oval(148, 97, 6, 3, 1));
        part(m, "#f4ecdc", Look.ROUND, s -> s.poly(1, 150, 97, 153, 76, 159, 76, 162, 97));
        m.poly(c("#d8544c"), 152.4, 80, 159.6, 80, 160.2, 84, 151.8, 84);
        m.poly(c("#d8544c"), 151, 88, 161, 88, 161.6, 92, 150.4, 92);
        m.box(154, 92, 4, 6, c("#7c4c30"));
        m.box(155, 77, 2, 2, c("#6cb8d8"));
        m.box(155, 85, 2, 2, c("#6cb8d8"));
        box(m, "#4a4060", 150, 74, 12, 2);
        box(m, phase == 0 && !wet ? "#bcecf8" : "#ffe070", 152, 69, 8, 5);
        m.poly(c("#d8544c"), 150, 69, 153, 66, 156, 64, 159, 66, 162, 69);
        m.box(156, 61, 1, 3, c("#f0bc30"));
        m.outline(mix(INK, air, 0.3));
        for (int y = 0; y < H && map != 2 && !noTower; y++) {
            for (int x = 0; x < m.wide; x++) {
                int col = m.get(x, y);
                if (col != 0) {
                    back.put(x + LEFT, y, lit(col) ? col : mix(col, air, 0.22));
                }
            }
        }
        if ((phase == 2 || wet) && map != 2) {
            for (int i = 0; i < 80; i++) {
                for (int j = -i / 13; j <= i / 13; j++) {
                    blend(back, LEFT + 160 + i, 73 + j, c("#fff0b0"), 0.3 - i / 290.0);
                }
            }
        }
        // haze lying on the horizon
        for (int y = HORIZON - 7; y < HORIZON; y++) {
            for (int x = 0; x < wide; x++) {
                blend(back, x, y, air, (y - HORIZON + 8) * (wet ? 0.07 : 0.035));
            }
        }
    }

    private void sea() {
        CellGrid g = back;
        if (wet) {
            if (phase == 2) {
                bands(g, HORIZON, H, "#22324e", "#162440", "#0c1830", "#060e20");
            } else {
                bands(g, HORIZON, H, "#8ca2ae", "#58748a", "#3c5870", "#283e56");
            }
        } else if (snow) {
            bands(g, HORIZON, H, by(new String[] {"#cce0ec", "#84acc8", "#5884a8", "#345478"},
                    new String[] {"#e0b4c0", "#8c84ac", "#545884", "#2c3458"},
                    new String[] {"#34507c", "#1c3458", "#102040", "#081024"}));
        } else {
            bands(g, HORIZON, H, SEAS[map][dawn ? 3 : phase]);
        }
        // waves: a light crest and the dark under it, longer and further apart as they come near
        int crest = c(wet ? (phase == 2 ? "#6c84ac" : "#c4d4dc") : by("#e8fffa", "#ffd8a0", "#8cacdc"));
        Random random = new Random(7);
        for (int y = HORIZON + 1; y < H; y += 1 + (y - HORIZON) / 22) {
            double near = (y - HORIZON) / (double) (H - HORIZON);
            int len = 3 + (int) (near * 16);
            for (int x = random.nextInt(18); x < wide; x += len + 26 + random.nextInt(60)) {
                for (int k = 0; k < len; k++) {
                    int lift = near > 0.35 && k > len / 4 && k < len * 3 / 4 ? 1 : 0;
                    blend(g, x + k, y - lift, crest, 0.3);
                    blend(g, x + k, y + 1, SHADE, 0.1 + near * 0.08);
                }
            }
        }
        if (wet) {
            // rings where drops land, flat and small far off, wide close by
            for (int i = 0; i < 150; i++) {
                int y = HORIZON + 4 + random.nextInt(H - HORIZON - 5);
                int x = random.nextInt(wide);
                double rx = 1.5 + (y - HORIZON) / 11.0 * (0.5 + random.nextDouble() * 0.7);
                double ry = Math.max(1, rx * 0.3);
                for (int a = 0; a < 40; a++) {
                    double angle = a * Math.PI / 20;
                    blend(g, (int) Math.round(x + Math.cos(angle) * rx), (int) Math.round(y + Math.sin(angle) * ry),
                            crest, angle > Math.PI ? 0.55 : 0.3);
                }
                if (i % 5 == 0) {
                    blend(g, x, y - 1, crest, 0.9);
                    blend(g, x, y - 2, crest, 0.6);
                }
            }
        }
    }

    /** The mermaid's rock, left of the boat. */
    private void mermaidRock() {
        CellGrid m = new CellGrid(wide, H);
        part(m, "#6c7488", Look.ROUND, s -> s.poly(1, 0, 162, 4, 150, 14, 144, 26, 143, 36, 150, 40, 162));
        part(m, "#848ca0", Look.ROUND, s -> s.oval(18, 146, 13, 5, 1));
        m.outline(INK);
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < wide; x++) {
                if (m.get(x, y) != 0) {
                    back.put(x, y, mix(m.get(x, y), SHADE, phase == 2 ? 0.5 : 0));
                    things.put(x, y, back.get(x, y));
                }
            }
        }
        for (int x = 0; x < 46; x++) {
            blend(back, x, 162 + (x % 5 == 0 ? 1 : 0), c("#ffffff"), 0.6);
        }
    }

    /** What only one place has. */
    private void place() {
        if (map == 0) {
            coral();
        } else if (map == 1) {
            wreck();
        } else {
            deep();
        }
    }

    /** A picture from the title screen, smaller and so plainer, its middle and foot where given. */
    private void small(CellGrid into, CellGrid art, double scale, int middle, int foot) {
        CellGrid less = shrink(art, scale);
        for (int x = 0; x < less.wide; x++) {
            for (int y = 0; y < less.high; y++) {
                int at = middle + LEFT - less.wide / 2 + x;
                int down = foot - less.high + y;
                if (less.get(x, y) != 0 && at >= 0 && at < into.wide && down >= 0 && down < into.high) {
                    into.put(at, down, less.get(x, y));
                }
            }
        }
    }

    /** Each new cell takes the colour most of its old cells had, so the flat colours stay flat. */
    private static CellGrid shrink(CellGrid art, double scale) {
        CellGrid less = new CellGrid((int) (art.wide * scale), (int) (art.high * scale));
        Map<Integer, Integer> seen = new HashMap<>();
        for (int x = 0; x < less.wide; x++) {
            for (int y = 0; y < less.high; y++) {
                seen.clear();
                for (int i = (int) (x / scale); i < Math.min(art.wide, (x + 1) / scale); i++) {
                    for (int j = (int) (y / scale); j < Math.min(art.high, (y + 1) / scale); j++) {
                        int col = art.get(i, j);
                        // dark lines count for little, or thin leaves and spars turn to ink
                        seen.merge(col, col != 0 && dark(col) ? 1 : 3, Integer::sum);
                    }
                }
                less.put(x, y, seen.entrySet().stream().max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey).orElse(0));
            }
        }
        return less;
    }

    private static boolean dark(int argb) {
        return (argb >> 16 & 255) + (argb >> 8 & 255) + (argb & 255) < 180;
    }

    /** Coral Island: sand islets with palms, and the reef showing through the shallows. */
    private void coral() {
        thing(back, m -> small(m, CoralTitleArt.island(true, 0), 0.7, 22, 106));
        thing(back, m -> small(m, CoralTitleArt.island(false, 0), 0.7, 134, 106));
        String[] hues = {"#ff7c8c", "#ffb04c", "#c47ce0", "#6cd8b0", "#ff9ac4"};
        Random random = new Random(5);
        for (int i = 0; i < 34; i++) {
            // clumps, thicker along the bottom edge
            int x = 24 + random.nextInt(132), y = 178 - random.nextInt(8) - (i % 4 == 0 ? random.nextInt(18) : 0);
            int kind = random.nextInt(3);
            int col = c(hues[random.nextInt(hues.length)]);
            double through = phase == 2 ? 0.34 : 0.62;
            for (int dx = -6; dx <= 6; dx++) {
                for (int dy = -9; dy <= 3; dy++) {
                    boolean on = kind == 0 ? dx * dx / 30.0 + dy * dy / 9.0 < 1
                            : kind == 1 ? Math.abs(dx) % 3 == 0 && dy > -8 + Math.abs(dx) && dy < 3
                            : dx * dx + dy * dy < 30 && dy < 1 && (dx + dy & 1) == 0;
                    if (on) {
                        blend(back, LEFT + x + dx, y + dy, dy < -2 ? mix(col, SHINE, 0.3) : col, through);
                    }
                }
            }
        }
    }

    /** Shipwreck Bay: the broken ship, black rocks and gulls over a grey sea. */
    private void wreck() {
        thing(back, m -> small(m, WreckTitleArt.wreck(0), 0.75, 122, 112));
        for (int[] rock : new int[][] {{16, 100, 20, 11}, {40, 104, 12, 6}, {182, 106, 10, 5}}) {
            thing(back, m -> part(m, "#58607c", Look.ROUND,
                    s -> s.oval(rock[0], rock[1], rock[2], rock[3], 1)));
        }
        for (int[] band : new int[][] {{101, 4}, {118, 2}}) {
            for (int y = band[0] - band[1]; y <= band[0] + band[1]; y++) {
                for (int x = 0; x < wide; x++) {
                    blend(back, x, y, c("#dce4e0"), (phase == 2 ? 0.14 : 0.3) * (Math.sin(x * 0.04 + y) * 0.5 + 0.5));
                }
            }
        }
    }

    private boolean forTitle;
    private boolean noTower;

    /** A rock in the sea with cut crystals standing on it and small glowing mushrooms. */
    private static void islet(CellGrid into, int x, int y) {
        // left, width, height, and its three tones
        crystal(into, x - 13, y + 2, 6, 15, "#c070f0", "#e0b0ff", "#8048b8");
        crystal(into, x - 5, y + 2, 9, 28, "#38d0d8", "#98f8f0", "#1c8ca8");
        crystal(into, x + 5, y + 2, 6, 19, "#7888f8", "#b8c8ff", "#4854b0");
        crystal(into, x + 11, y + 3, 4, 10, "#f078c8", "#ffb8e8", "#a84890");
        CellGrid rock = new CellGrid(40, 12);
        GearArt.slab3(rock, "#3c3470", 2, 10, 5, 4, 11, 2, 19, 4, 26, 1, 34, 3, 38, 10);
        rock.outline(c("#1d1430"));
        rock.line(7, 4, 13, 3, 1, c("#8880c8"));
        rock.line(23, 4, 31, 3, 1, c("#8880c8"));
        rock.line(16, 6, 18, 9, 1, c("#241c48"));
        lay(into, rock, x - 20, y - 2);
        for (int[] at : new int[][] {{-14, 2}, {14, 3}, {-2, 5}}) {
            into.box(x + at[0], y + at[1], 1, 3, c("#d8ccf0"));
            into.box(x + at[0] - 2, y + at[1] - 1, 5, 2, c("#48e8d0"));
            into.box(x + at[0] - 1, y + at[1] - 1, 1, 1, c("#ffffff"));
        }
    }

    /** A wider rock carrying crystals of many kinds: spires, leaning blades, needles and cut gems. */
    private static void isle(CellGrid into, int x, int y) {
        // across, foot, width, height, how far the tip leans, then lit, middle and shaded faces
        shard(into, x - 22, y + 1, 7, 22, -6, "#ffc8ec", "#f078c8", "#a84890");
        shard(into, x - 11, y + 2, 10, 30, -2, "#e0b0ff", "#b068f0", "#7040b0");
        shard(into, x + 1, y + 2, 12, 45, 1, "#b0fff8", "#38d0d8", "#1c84a4");
        shard(into, x + 13, y + 2, 8, 34, 4, "#c0d0ff", "#7080f8", "#4050b0");
        shard(into, x + 23, y + 3, 6, 24, 9, "#c8ffd0", "#48d890", "#208860");
        // a spray of fine needles, clear of the whale's tail
        for (int[] n : new int[][] {{14, 20, -5}, {19, 27, -1}, {24, 18, 3}}) {
            shard(into, x + n[0], y + 4, 3, n[1], n[2], "#fff0b0", "#f8c848", "#b88820");
        }
        CellGrid rock = new CellGrid(68, 14);
        GearArt.slab3(rock, "#3c3470", 2, 12, 6, 6, 14, 3, 24, 5, 34, 1, 48, 4, 58, 3, 66, 12);
        rock.outline(c("#1d1430"));
        rock.line(9, 6, 18, 4, 1, c("#8880c8"));
        rock.line(30, 5, 42, 3, 1, c("#8880c8"));
        rock.line(50, 6, 58, 5, 1, c("#8880c8"));
        rock.line(22, 7, 25, 11, 1, c("#241c48"));
        rock.line(46, 7, 43, 11, 1, c("#241c48"));
        lay(into, rock, x - 34, y - 2);
        // cut gems half sunk in the front of the rock
        gem(into, x + 9, y + 9, 9, "#ffc8e4", "#f0609c", "#a83470");
        gem(into, x + 25, y + 9, 7, "#c8fff0", "#38d0c0", "#1c7ca0");
        for (int[] at : new int[][] {{-26, 2}, {-10, 6}, {14, 5}, {28, 3}}) {
            into.box(x + at[0], y + at[1], 1, 3, c("#d8ccf0"));
            into.box(x + at[0] - 2, y + at[1] - 1, 5, 2, c("#48e8d0"));
            into.box(x + at[0] - 1, y + at[1] - 1, 1, 1, c("#ffffff"));
        }
    }

    /** A crystal that may lean: its foot stays put and its tip is pushed aside. */
    private static void shard(CellGrid into, int middle, int foot, int wide, int high, int lean, String lit,
            String mid, String dim) {
        int pad = Math.abs(lean) + 2;
        CellGrid g = new CellGrid(wide + pad * 2, high + 3);
        double left = pad;
        double cap = Math.max(2, wide * 0.75);
        double shoulder = lean * (1 - cap / high);
        GearArt.slab3(g, mid, left, high + 1, left + shoulder, cap + 1, left + wide / 2.0 + lean, 1,
                left + wide + shoulder, cap + 1, left + wide, high + 1);
        g.outline(c("#1d1430"));
        for (int y = 1; y <= high + 1; y++) {
            double middleHere = left + wide / 2.0 + lean * (1 - (double) y / high);
            for (int x = 0; x < g.wide; x++) {
                int col = g.get(x, y);
                if (col != 0 && col != c("#1d1430")) {
                    String face = x + 0.5 < middleHere - 1 ? lit : x + 0.5 > middleHere + 1 ? dim : mid;
                    g.put(x, y, c(face));
                }
            }
        }
        g.line((int) (left + wide / 2.0 + lean), 2, (int) (left + wide / 2.0), high - 1, 1, c("#ffffff"));
        g.box((int) left + 2, (int) (high * 0.55), 1, 3, c("#ffffff"));
        lay(into, g, middle - pad - wide / 2, foot - high - 1);
    }

    /** A cut gem: table and crown facets above, three facets running down to the point below. */
    private static void gem(CellGrid into, int middle, int foot, int r, String lit, String mid, String dim) {
        int ink = c("#1d1430");
        double girdle = r * 0.75 + 1;
        CellGrid g = new CellGrid(r * 2 + 3, r * 2 + 3);
        GearArt.slab3(g, mid, 1, girdle, r * 0.5 + 1, 1, r * 1.5 + 1, 1, r * 2 + 1, girdle, r + 1, r * 2 + 1);
        g.outline(ink);
        for (int y = 1; y <= r * 2; y++) {
            // how far down the point, and how far the two front edges have closed in
            double down = Math.max(0, (y - girdle) / (r * 2 + 1 - girdle));
            double edge = y < girdle ? r * (0.5 + 0.2 * (y - 1) / girdle) : r * 0.55 * (1 - down);
            for (int x = 1; x <= r * 2 + 1; x++) {
                int col = g.get(x, y);
                if (col == 0 || col == ink) {
                    continue;
                }
                double across = x - r - 1;
                String face = across < -edge ? (y < girdle ? lit : mid) : across > edge ? dim
                        : y < girdle ? lit : mid;
                int tone = c(face);
                if (y < girdle && Math.abs(across) <= edge) {
                    tone = CellGrid.mix(tone, c("#ffffff"), 0.18);
                } else if (y >= girdle && across < -edge) {
                    tone = CellGrid.mix(c(mid), c(lit), 0.6);
                }
                g.put(x, y, tone);
            }
        }
        // the bright ridge and glint every crystal has
        g.line((int) Math.round(r * 0.5) + 2, (int) girdle, r + 1, r * 2 - 1, 1, c("#ffffff"));
        g.box((int) (r * 0.6) + 2, 2, 2, 1, c("#ffffff"));
        g.box(3, (int) girdle, 1, 2, c("#ffffff"));
        lay(into, g, middle - r - 1, foot - r * 2);
        // a lip of rock over the point, so that it sits in the stone
        CellGrid lip = new CellGrid(r * 2 + 3, 5);
        GearArt.slab3(lip, "#3c3470", 1, 4, r * 0.6, 1, r + 2, 2, r * 1.5 + 1, 1, r * 2 + 1, 4);
        lip.outline(ink);
        lay(into, lip, middle - r - 1, foot - 3);
    }

    /** A cut crystal: a lit face, a shaded face, a bright ridge between them. */
    private static void crystal(CellGrid into, int left, int foot, int wide, int high, String mid, String lit,
            String dim) {
        CellGrid g = new CellGrid(wide + 2, high + 2);
        double m = wide / 2.0 + 1;
        double cap = wide * 0.7 + 1;
        GearArt.slab3(g, mid, 1, high, 1, cap, m, 1, wide, cap, wide, high);
        g.outline(c("#1d1430"));
        for (int y = 2; y <= high; y++) {
            for (int x = 1; x <= wide; x++) {
                if (g.get(x, y) != 0 && g.get(x, y) != c("#1d1430")) {
                    g.put(x, y, c(x < m - 1 ? lit : x > m ? dim : mid));
                }
            }
        }
        g.line((int) m, 2, (int) m, high - 1, 1, c("#ffffff"));
        lay(into, g, left, foot - high);
    }

    private static void lay(CellGrid into, CellGrid part, int left, int top) {
        for (int x = 0; x < part.wide; x++) {
            for (int y = 0; y < part.high; y++) {
                if (part.get(x, y) != 0 && x + left >= 0 && y + top >= 0 && x + left < into.wide
                        && y + top < into.high) {
                    into.put(x + left, y + top, part.get(x, y));
                }
            }
        }
    }

    /** Glowing Deep: crystals on dark rocks and drifting sparks. */
    private void deep() {
        // the title's signs stand in the middle, so there the two far islets move out to the right
        // on the title: one a little out from behind the duck, and the other two grown into one
        int[][] spots = forTitle ? new int[][] {{63, 103}, {246, 106}}
                : new int[][] {{18, 103}, {146, 104}, {176, 106}};
        for (int[] at : spots) {
            glow(back, at[0], at[1] - 12, 26, "#7ce8ff", phase == 2 ? 0.45 : 0.24);
            thing(back, m -> {
                if (at[0] == 246) {
                    isle(m, at[0], at[1]);
                } else {
                    islet(m, at[0], at[1]);
                }
            });
        }
        String[] hues = {"#7cf0e0", "#d49cff", "#ff9cdc"};
        Random random = new Random(21);
        for (int i = 0; i < 90; i++) {
            int x = random.nextInt(wide), y = HORIZON - 26 + random.nextInt(H - HORIZON + 24);
            int col = c(hues[i % 3]);
            blend(back, x, y, mix(col, SHINE, 0.5), phase == 2 ? 1 : 0.7);
            if (i % 6 == 0) {
                for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    blend(back, x + d[0], y + d[1], col, 0.5);
                }
            }
        }
        if (phase == 2 && !wet) {
            for (int x = 0; x < wide; x++) {
                int top = (int) (22 + Math.sin(x * 0.021) * 13 + Math.sin(x * 0.057) * 6);
                for (int k = 0; k < 24; k++) {
                    blend(back, x, top + k, c(x % 190 < 95 ? "#5cf0c0" : "#a87cf0"),
                            0.26 * (1 - k / 24.0) * (0.55 + 0.45 * Math.sin(x * 0.3)));
                }
            }
        }
    }

    /** What stands in the water, upside down, broken into strips. */
    private void reflect() {
        for (int[] span : new int[][] {{0, LEFT + 156, 150}, {LEFT + 156, wide, 170}}) {
            for (int x = span[0]; x < span[1]; x++) {
                for (int y = span[2] + 1; y < H; y++) {
                    int src = 2 * span[2] - y;
                    int sway = (int) Math.round(Math.sin(y * 1.15) * (1 + (y - span[2]) / 9.0));
                    int col = things.get(x + sway, src);
                    if (col != 0 && y % 4 != 3 && front.get(x, y) == 0 && things.get(x, y) == 0) {
                        blend(back, x, y, mix(col, SHADE, 0.35), 0.6 - (y - span[2]) / 70.0);
                    }
                }
            }
        }
    }

    // ---- boats and buildings ----

    private void bunting(CellGrid under, double x0, double y0, double x1, double y1) {
        String[] cols = {"#ff8ab8", "#ffd45a", "#6cd8c0", "#ff9a5a", "#9ab8ff"};
        int n = (int) (Math.abs(x1 - x0) / 9);
        for (int i = 0; i <= 90; i++) {
            double t = i / 90.0;
            under.put(LEFT + (int) (x0 + (x1 - x0) * t), (int) (y0 + (y1 - y0) * t + Math.sin(t * Math.PI) * 5), INK);
        }
        for (int i = 0; i < n; i++) {
            double t = (i + 0.5) / n;
            int x = LEFT + (int) (x0 + (x1 - x0) * t), y = (int) (y0 + (y1 - y0) * t + Math.sin(t * Math.PI) * 5) + 1;
            int col = c(cols[i % cols.length]);
            for (int j = 0; j < 5; j++) {
                int half = 2 - j / 2;
                for (int k = -half; k <= half; k++) {
                    under.put(x + k, y + j, k < 0 ? mix(col, SHINE, 0.3) : k == half ? mix(col, SHADE, 0.3) : col);
                }
            }
        }
    }

    private void sailBoat() {
        thing(back, m -> part(m, "#9c6844", Look.ROUND, s -> s.box(72, 30, 5, 98, 1)));
        for (int[] to : new int[][] {{12, 118}, {146, 118}}) {
            back.line(LEFT + 74, 32, LEFT + to[0], to[1], 1, INK);
        }
        thing(back, m -> {
            part(m, "#fbf0d4", Look.CLOTH, s -> s.poly(1, 78, 36, 100, 45, 116, 66, 123, 94, 112, 101, 78, 99));
            for (int y = 48; y < 100; y += 17) {
                for (int yy = y; yy < y + 8; yy++) {
                    for (int x = 78; x < 126; x++) {
                        int under = m.get(x, yy);
                        if (under != 0) {
                            // the stripe keeps the folds of the cloth
                            m.put(x, yy, mix(under, c("#e0585c"), yy == y + 7 ? 0.9 : 0.72));
                        }
                    }
                }
            }
            for (int y = 36; y < 100; y++) {
                for (int x = 78; x < 86; x++) {
                    blend(m, x, y, SHADE, 0.28 - (x - 78) / 32.0);
                }
            }
        });
        thing(back, m -> {
            part(m, "#6cd8c0", Look.CLOTH, s -> s.poly(1, 77, 30, 98, 35, 77, 41));
            m.oval(83, 35, 2, 2, c("#fbf4e4"));
        });
        // galley: a front, a side in shadow and a roof with its own two slopes
        thing(back, m -> {
            part(m, "#e8b878", Look.WALL, s -> s.box(30, 102, 34, 28, 1));
            part(m, "#b88860", Look.FLAT, s -> s.poly(1, 64, 102, 74, 106, 74, 128, 64, 130));
            part(m, "#4c8cc0", Look.ROOF, s -> s.poly(1, 23, 104, 33, 89, 60, 89, 68, 104));
            part(m, "#33608c", Look.ROOF, s -> s.poly(1, 60, 89, 68, 89, 79, 107, 68, 104));
            box(m, "#2c5480", 23, 104, 45, 2);
            m.oval(41, 115, 6.5, 6.5, c("#6c4430"));
            part(m, phase == 0 && !wet ? "#bcecf8" : "#ffdc7c", Look.FLAT, s -> s.oval(41, 115, 4.5, 4.5, 1));
            m.put(39, 113, c("#ffffff"));
            part(m, "#9c6844", Look.WALL, s -> s.round(51, 108, 11, 22, 4, 1));
            m.put(53, 120, c("#ffd45a"));
        });
        // hull: the deck seen from above, then the round side
        thing(back, m -> {
            part(m, "#e0a870", Look.DECK, s -> s.poly(1, 14, 122, 36, 120, 128, 119, 150, 116, 146, 126, 22, 128));
            part(m, "#b8703c", Look.ROUND,
                    s -> s.poly(1, 12, 123, 30, 127, 120, 126, 151, 117, 147, 134, 133, 151, 36, 151, 19, 139));
            for (int y = 134; y < 150; y += 5) {
                for (int x = 10; x < 152; x++) {
                    blend(m, x, y, SHADE, 0.34);
                    blend(m, x, y + 1, SHINE, 0.18);
                }
            }
            for (int x = 14; x < 150; x++) {
                for (int y = 118; y < 133; y++) {
                    if (y >= 126 - (x > 126 ? (x - 126) / 3 : 0)
                            && y < 129 - (x > 126 ? (x - 126) / 3 : 0) && m.get(x, y) != 0) {
                        m.put(x, y, y == 126 - (x > 126 ? (x - 126) / 3 : 0) ? c("#ffffff") : c("#ecdcb8"));
                    }
                }
            }
            for (int x = 44; x < 130; x += 24) {
                int at = x;
                part(m, "#e8c060", Look.ROUND, s -> s.oval(at, 140, 4.5, 4.5, 1));
                m.oval(at, 140, 2.8, 2.8, c(phase == 0 && !wet ? "#bcecf8" : "#ffdc7c"));
            }
        });
        thing(back, m -> {
            part(m, "#fbf6e8", Look.ROUND, s -> {
                s.poly(1, 8, 123, 10, 108, 18, 108, 19, 125);
                s.oval(13, 105, 8.5, 8.5, 1);
            });
            part(m, "#f89c34", Look.ROUND, s -> s.poly(1, 6, 104, -1, 107, 1, 111, 8, 110));
            m.box(9, 101, 2, 3, INK);
            m.put(9, 101, c("#ffffff"));
            m.box(11, 108, 3, 2, c("#ffa0b0"));
        });
        thing(back, m -> ring(m, 128, 139));
        thing(back, m -> {
            part(m, "#c89458", Look.WALL, s -> s.box(92, 114, 18, 12, 1));
            part(m, "#e8b878", Look.DECK, s -> s.poly(1, 92, 114, 96, 110, 114, 110, 110, 114));
            part(m, "#9c6c40", Look.FLAT, s -> s.poly(1, 110, 114, 114, 110, 114, 121, 110, 126));
            part(m, "#6cb4e0", Look.ROUND, s -> {
                s.oval(102, 111, 7, 3.4, 1);
                s.poly(1, 107, 111, 113, 106, 113, 116);
            });
            m.put(98, 110, INK);
        });
        bunting(back, 74, 34, 14, 100);
        gangway();
    }

    /** The plank from the rail of the boat down to the pier, with its posts and hand rope. */
    private void gangway() {
        int from = LEFT + 136;
        int to = LEFT + 161;
        int rail = 126;
        int pier = 143;
        thing(back, m -> {
            part(m, "#9c6844", Look.ROUND, s -> s.box(136 + 2, rail - 10, 2, 11, 1));
            part(m, "#9c6844", Look.ROUND, s -> s.box(161 - 4, pier - 10, 2, 11, 1));
        });
        thing(back, m -> part(m, "#d49864", Look.DECK,
                s -> s.poly(1, 136, rail, 161, pier, 161, pier + 4, 136, rail + 4)));
        for (int x = from + 3; x < to; x += 4) {
            back.box(x, rail + (pier - rail) * (x - from) / (to - from), 1, 4, c("#7c5034"));
        }
        for (int x = from + 3; x < to - 3; x++) {
            double t = (x - from - 3) / (double) (to - from - 6);
            back.put(x, (int) Math.round(rail - 9 + (pier - rail) * t + Math.sin(t * Math.PI) * 4),
                    c("#e4cc94"));
        }
    }

    /** The kitchen: a hut whose roof is a duck's head. */
    private void hut() {
        thing(back, m -> {
            part(m, "#c89464", Look.FLAT, s -> s.poly(1, 230, 102, 240, 106, 240, 140, 230, 142));
            part(m, "#e8bc80", Look.WALL, s -> s.box(170, 100, 60, 42, 1));
            door(m, "#9c6844");
            porthole(m, 179, 126, 7.5);
            porthole(m, 220, 126, 7.5);
        });
        thing(back, m -> {
            part(m, "#fbf6ea", Look.ROUND, s -> {
                s.poly(1, 196, 62, 190, 50, 200, 58, 205, 46, 206, 61);
                s.oval(200, 88, 31, 27, 1);
                s.round(163, 90, 74, 18, 9, 1);
            });
            for (int x : new int[] {186, 214}) {
                m.oval(x, 80, 4, 5, INK);
                m.oval(x - 1.2, 78, 1.6, 1.8, c("#ffffff"));
                m.oval(x + (x < 200 ? -8 : 8), 89, 4.5, 2.6, c("#ffb0bc"));
            }
            part(m, "#f4a038", Look.ROUND, s -> s.oval(200, 92, 13, 5.5, 1));
            box(m, "#c87420", 189, 92, 23, 1);
        });
        signBoard();
        thing(back, m -> {
            for (int i = 0; i < 5; i++) {
                int at = 184 + i * 6;
                part(m, i % 2 == 0 ? "#f4a038" : "#fbf4e4", Look.ROUND, s -> {
                    s.box(at, 111, 6, 4, 1);
                    s.oval(at + 3, 115, 3, 2.6, 1);
                });
            }
        });
    }

    /** The board over the door, left clear of snow; the shop's name is written on it. */
    private void signBoard() {
        board = true;
        thing(back, m -> part(m, "#8c5c3c", Look.DECK, s -> s.round(174, 100, 50, 11, 2, 1)));
        board = false;
    }

    /** The round-topped double door. */
    private void door(CellGrid m, String hex) {
        part(m, hex, Look.WALL, s -> s.round(188, 114, 22, 28, 10, 1));
        m.box(198.5, 115, 1, 27, c("#5c3a28"));
        m.put(194, 128, c("#ffd45a"));
        m.put(204, 128, c("#ffd45a"));
    }

    /** A round window in a brass ring, lit from inside after noon. */
    private void porthole(CellGrid m, double x, double y, double r) {
        part(m, "#e8b848", Look.ROUND, s -> s.oval(x, y, r, r, 1));
        part(m, phase == 0 && !wet ? "#bcecf8" : "#ffdc7c", Look.FLAT, s -> s.oval(x, y, r - 2.4, r - 2.4, 1));
        m.put((int) x - 2, (int) y - 2, c("#ffffff"));
    }

    private void stall() {
        thing(back, m -> {
            part(m, "#9c6844", Look.ROUND, s -> {
                s.box(248, 104, 3, 38, 1);
                s.box(279, 104, 3, 38, 1);
            });
            part(m, "#c89458", Look.WALL, s -> s.box(250, 124, 30, 18, 1));
            part(m, "#e8b878", Look.DECK, s -> s.poly(1, 249, 124, 253, 120, 285, 120, 281, 124));
            part(m, "#9c6c40", Look.FLAT, s -> s.poly(1, 281, 124, 285, 120, 285, 137, 281, 142));
            m.line(256, 121, 262, 101, 1, c("#e8c060"));
            m.line(264, 121, 268, 103, 1, c("#d8a048"));
            part(m, "#fbf0d4", Look.ROUND, s -> s.oval(274, 117, 4.5, 4.5, 1));
            m.box(269, 116, 10, 1, c("#c8a878"));
        });
        thing(back, m -> {
            for (int i = 0; i < 6; i++) {
                int at = i;
                part(m, i % 2 == 0 ? "#4c8cc0" : "#fbf0d4", Look.ROUND, s -> {
                    s.box(244 + at * 7, 94, 7, 9, 1);
                    s.oval(247.5 + at * 7, 103, 3.5, 3, 1);
                });
            }
        });
        board = true;
        thing(back, m -> part(m, "#8c5c3c", Look.DECK, s -> s.round(252, 84, 26, 9, 2, 1)));
        board = false;
    }

    private void counter() {
        // the shade of the roof over the seats
        for (int y = 72; y < 122; y++) {
            for (int x = 296; x < 470 + more; x++) {
                blend(back, LEFT + x, y, SHADE, y < 92 ? 0.26 : y < 94 && (x + y) % 2 == 0 ? 0.26 : 0.1);
            }
        }
    }

    private void yatai() {
        counter();
        thing(back, m -> {
            for (int x : new int[] {294, 468 + more}) {
                part(m, "#9c6844", Look.ROUND, s -> s.box(x, 66, 6, 62, 1));
            }
            part(m, "#6c4430", Look.DECK, s -> s.box(294, 68, 180 + more, 4, 1));
        });
        thing(back, m -> {
            for (int i = 0; i < 6 + more / 28; i++) {
                int x = 300 + i * 28;
                part(m, "#33589c", Look.CLOTH, s -> s.poly(1, x, 72, x + 26, 72, x + 26, 85, x + 13, 83, x, 85));
                if (i % 2 == 0) {
                    m.oval(x + 11, 77, 6, 3.2, c("#fbf0d4"));
                    m.poly(c("#fbf0d4"), x + 16, 77, x + 21, 73, x + 21, 81);
                    m.put(x + 8, 76, c("#2c4c84"));
                } else {
                    part(m, "#e8786c", Look.ROUND, s -> s.oval(x + 13, 77.5, 4, 4, 1));
                }
            }
        });
        thing(back, m -> {
            part(m, "#9c5c48", Look.ROOF, s -> s.poly(1, 282, 70, 298, 47, 466 + more, 47, 478 + more, 70));
            part(m, "#6c3834", Look.ROOF, s -> s.poly(1, 466 + more, 47, 474 + more, 47, 488 + more, 72, 478 + more, 70));
            part(m, "#5c342c", Look.ROUND, s -> s.round(292, 41, 180 + more, 8, 3, 1));
            part(m, "#6c4430", Look.DECK, s -> s.box(280, 69, 200 + more, 3, 1));
        });
        thing(front, m -> {
            part(m, "#f0c488", Look.DECK, s -> s.poly(1, 288, 122, 296, 117, 478 + more, 117, 478 + more, 122));
            part(m, "#f0c488", Look.DECK, s -> s.box(288, 122, 190 + more, 5, 1));
            part(m, "#b4743c", Look.WALL, s -> s.box(296, 127, 176 + more, 18, 1));
            for (int i = 0; i < 3 + more / 52; i++) {
                int at = i;
                part(m, "#fbf0d4", Look.ROUND, s -> s.round(318 + at * 52, 130, 22, 11, 1, 1));
                for (int y = 133; y < 140; y += 3) {
                    m.box(322 + i * 52, y, 14, 1, c("#6c5444"));
                }
            }
        });
        thing(front, m -> {
            part(m, "#6cb48c", Look.ROUND, s -> s.round(300, 109, 6, 11, 2, 1));
            box(m, "#4c8c6c", 301, 105, 3, 4);
            part(m, "#fbf0d4", Look.ROUND, s -> s.round(456 + more, 112, 10, 8, 3, 1));
            box(m, "#a86c40", 458 + more, 108, 1, 5);
            box(m, "#a86c40", 461 + more, 107, 1, 6);
        });
    }

    private void pier() {
        thing(front, m -> {
            // a second row of posts behind, shorter and darker
            for (int post = 178; post < 478 + more; post += 30) {
                int x = post;
                part(m, "#5c3c30", Look.ROUND, s -> s.box(x, 150, 4, 16, 1));
            }
        });
        thing(front, m -> {
            for (int post = 164; post < 478 + more; post += 30) {
                int x = post;
                part(m, "#9c6844", Look.ROUND, s -> s.box(x, 148, 6, 24, 1));
                box(m, "#4c7c5c", x, 164, 6, 8);
                box(m, "#6ca07c", x, 164, 2, 8);
            }
        });
        for (int x = 167; x + 30 < 478 + more; x += 30) {
            for (int i = 0; i <= 30; i++) {
                front.put(LEFT + x + i, (int) (154 + Math.sin(i / 30.0 * Math.PI) * 5), c("#e4cc94"));
                front.put(LEFT + x + i, (int) (155 + Math.sin(i / 30.0 * Math.PI) * 5), c("#a88c54"));
                blend(front, LEFT + x + i, (int) (156 + Math.sin(i / 30.0 * Math.PI) * 5), SHADE, 0.4);
            }
        }
        thing(front, m -> {
            // planks seen from above, then the thick front edge
            for (int x = 156, i = 0; x < BASE + more; x += 13, i++) {
                int at = x, odd = i % 2;
                part(m, odd == 0 ? "#d49864" : "#dca874", Look.DECK,
                        s -> s.poly(1, at + 4, 138, at + 16, 138, at + 12, 144, at, 144));
                part(m, odd == 0 ? "#a86c40" : "#b4784c", Look.ROUND, s -> s.box(at, 144, 12, 6, 1));
                m.put(x + 2, 146, c("#5c3a28"));
                m.put(x + 9, 146, c("#5c3a28"));
            }
        });
        // under the deck it is dark, and the water breaks round every post
        for (int x = LEFT + 156; x < wide; x++) {
            for (int y = 151; y < 156; y++) {
                if (front.get(x, y) == 0) {
                    blend(back, x, y, SHADE, 0.45 - (y - 151) * 0.08);
                }
            }
        }
        for (int x = LEFT + 164; x < LEFT + 478 + more; x += 30) {
            for (int k = -5; k < 12; k++) {
                blend(front, x + k, 171 + (k % 3 == 0 ? 1 : 0), c("#ffffff"), 0.6);
                blend(back, x + k, 171, c("#ffffff"), 0.5);
                blend(back, x + k + 2, 174, c("#ffffff"), 0.25);
            }
        }
    }

    /** Things right in front of the eye: bigger and darker, cut by the frame. */
    private void near() {
        CellGrid m = new CellGrid(BASE + more, H);
        part(m, "#7c5034", Look.ROUND, s -> s.round(2, 150, 17, 40, 5, 1));
        part(m, "#c89458", Look.DECK, s -> s.oval(10.5, 152, 8, 3, 1));
        for (int y = 158; y < 170; y += 4) {
            int at = y;
            part(m, "#c8ac74", Look.ROUND, s -> s.round(1, at, 20, 4, 2, 1));
        }
        for (int x = 20; x < 62; x++) {
            int y = (int) (164 + Math.sin((x - 20) / 42.0 * Math.PI) * 9 - (x - 20) / 8.0);
            m.box(x, y, 1, 3, c("#c8ac74"));
            m.put(x, y + 2, c("#8c744c"));
        }
        part(m, "#8c5c3c", Look.ROUND, s -> s.round(446 + more, 158, 24, 30, 6, 1));
        box(m, "#4c4448", 446 + more, 163, 24, 3);
        box(m, "#4c4448", 446 + more, 175, 24, 3);
        part(m, "#b8844c", Look.DECK, s -> s.oval(458 + more, 160, 11, 3.5, 1));
        for (int[] leaf : new int[][] {{26, -6}, {31, 3}, {36, 8}, {473 + more, -7}, {478 + more, 2}}) {
            m.line(leaf[0], 182, leaf[0] + leaf[1], 166 + Math.abs(leaf[1]) % 5, 2, c("#3c7c54"));
        }
        m.outline(INK);
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < m.wide; x++) {
                if (m.get(x, y) != 0) {
                    front.put(x + LEFT, y, mix(m.get(x, y), SHADE, phase == 2 ? 0.55 : 0.22));
                }
            }
        }
    }

    private void glow(CellGrid g, int x, int y, int r, String hex, double strength) {
        for (int j = -r; j <= r; j++) {
            for (int i = -r; i <= r; i++) {
                double d = Math.hypot(i, j);
                if (d < r) {
                    blend(g, LEFT + x + i, y + j, c(hex), strength * (d < r * 0.4 ? 1 : d < r * 0.7 ? 0.55 : 0.25));
                }
            }
        }
    }

    private void lamps() {
        double s = phase == 2 ? 0.42 : phase == 1 || wet ? 0.24 : 0;
        for (int x : new int[] {289, 473 + more}) {
                glow(back, x, 84, 20, "#ffb060", s);
                thing(back, m -> {
                    m.box(x - 3, 71, 6, 3, INK);
                    part(m, "#e8584c", Look.ROUND, p -> p.oval(x, 84, 8, 10, 1));
                    m.box(x - 7, 79, 14, 1, c("#a83430"));
                    m.box(x - 8, 83, 16, 1, c("#a83430"));
                    m.box(x - 7, 88, 14, 1, c("#a83430"));
                    m.box(x - 2, 81, 4, 7, c("#ffe8a0"));
                    m.box(x - 3, 94, 6, 3, INK);
                });
        }
        if (s == 0) {
            return;
        }
        // windows and lamps spill onto the walls, the planks and the water
        for (int[] at : new int[][] {{41, 115}, {179, 124}, {219, 124}, {199, 83}, {320, 118}, {420, 118}}) {
            glow(back, at[0], at[1], 15, "#ffc870", s * 0.7);
            glow(front, at[0], 142, 13, "#ffc870", s * 0.5);
        }
        for (int[] at : new int[][] {{41, 154}, {180, 172}, {219, 172}, {289, 172}, {384, 172}, {472 + more, 172}}) {
            for (int y = at[1]; y < H; y++) {
                int half = 2 + (y * 5 % 4);
                for (int x = LEFT + at[0] - half; x < LEFT + at[0] + half; x++) {
                    if (y % 3 != 0 && front.get(x, y) == 0) {
                        blend(back, x, y, c("#ffc870"), s * 1.1);
                    }
                }
            }
        }
    }
}
