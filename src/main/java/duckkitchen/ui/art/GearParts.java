package duckkitchen.ui.art;

import javafx.scene.image.Image;

/** Drawing helpers: tubes, slabs and balls lit cell by cell. */
final class GearParts {

    private GearParts() {
    }

    static final int DARK = 0xFF1d1420;
    static final int SHADOW = 0xFF241a46;
    static final int SHINE = 0xFFfff6d6;
    static final int W = 58, H = 50;

    static int c(String hex) {
        return CellGrid.argb(hex);
    }

    static int mix(int a, int b, double t) {
        return CellGrid.mix(a, b, t);
    }

    static double noise(int a, int b) {
        double v = Math.sin(a * 12.9898 + b * 78.233) * 43758.5453;
        return v - Math.floor(v);
    }

    // ---- brushes ----

    /** Lays a set of shaded cells, with a dark line where they lie over what is already there. */
    static void commit(CellGrid g, int[][] layer) {
        int[][] before = new int[g.wide][g.high];
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                before[x][y] = g.get(x, y);
            }
        }
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (layer[x][y] == 0) {
                    continue;
                }
                boolean over = false;
                int[][] near = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                for (int[] n : near) {
                    int i = x + n[0], j = y + n[1];
                    if (i >= 0 && j >= 0 && i < g.wide && j < g.high && layer[i][j] == 0 && before[i][j] != 0) {
                        over = true;
                    }
                }
                g.put(x, y, over && before[x][y] != 0 ? DARK : layer[x][y]);
            }
        }
    }

    static int lit(int base, double l, int x, int y) {
        boolean checker = (x + y) % 2 == 0;
        if (l > 0.62) {
            return mix(base, SHINE, 0.55);
        }
        if (l > 0.28) {
            return mix(base, SHINE, checker || l > 0.4 ? 0.26 : 0.1);
        }
        if (l > -0.18) {
            return base;
        }
        if (l > -0.55) {
            return mix(base, SHADOW, checker || l < -0.34 ? 0.24 : 0.08);
        }
        return mix(base, SHADOW, 0.42);
    }

    /** A round rod along x, y, radius points: lit from the upper left like a real cylinder. */
    static void tube(CellGrid g, String hex, double... p) {
        int base = c(hex);
        int[][] layer = new int[g.wide][g.high];
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                double best = 9, light = 0;
                for (int i = 0; i + 3 <= p.length; i += 3) {
                    int j = i + 6 <= p.length ? i + 3 : i;
                    double ax = p[i], ay = p[i + 1], bx = p[j], by = p[j + 1];
                    double len = (bx - ax) * (bx - ax) + (by - ay) * (by - ay);
                    double t = len == 0 ? 0 : Math.max(0, Math.min(1,
                            ((x + 0.5 - ax) * (bx - ax) + (y + 0.5 - ay) * (by - ay)) / len));
                    double r = p[i + 2] + (p[j + 2] - p[i + 2]) * t;
                    double dx = x + 0.5 - ax - (bx - ax) * t, dy = y + 0.5 - ay - (by - ay) * t;
                    double d = Math.hypot(dx, dy) / Math.max(0.3, r);
                    if (d < best) {
                        best = d;
                        light = (-0.6 * dx - 0.8 * dy) / Math.max(0.3, r);
                    }
                }
                if (best <= 1.05) {
                    layer[x][y] = lit(base, light, x, y);
                }
            }
        }
        commit(g, layer);
    }

    /** A cylinder lying on its side with flat ends, lit from above. */
    static void drum(CellGrid g, String hex, int x0, int x1, int cy, int r) {
        int[][] layer = new int[g.wide][g.high];
        for (int x = x0; x < x1; x++) {
            for (int y = cy - r; y < cy + r; y++) {
                layer[x][y] = lit(c(hex), (cy - y - 0.5) / r * 0.85, x, y);
            }
        }
        commit(g, layer);
    }

    static void bubble(CellGrid g, int x, int y) {
        for (int[] d : new int[][] {{0, -1}, {-1, 0}, {1, 0}, {0, 1}}) {
            g.put(x + d[0], y + d[1], c("#f4fdff"));
        }
    }

    static void ball(CellGrid g, String hex, double cx, double cy, double r) {
        tube(g, hex, cx, cy, r);
    }

    static double[] bez(double r0, double r1, double... b) {
        double[] p = new double[25 * 3];
        for (int i = 0; i <= 24; i++) {
            double t = i / 24.0, u = 1 - t;
            for (int k = 0; k < 2; k++) {
                p[i * 3 + k] = u * u * u * b[k] + 3 * u * u * t * b[2 + k] + 3 * u * t * t * b[4 + k]
                        + t * t * t * b[6 + k];
            }
            p[i * 3 + 2] = r0 + (r1 - r0) * t;
        }
        return p;
    }

    static double[] circle(double cx, double cy, double rx, double ry, double thick) {
        double[] p = new double[33 * 3];
        for (int i = 0; i <= 32; i++) {
            p[i * 3] = cx + Math.cos(i * Math.PI / 16) * rx;
            p[i * 3 + 1] = cy + Math.sin(i * Math.PI / 16) * ry;
            p[i * 3 + 2] = thick;
        }
        return p;
    }

    /** A flat piece with a bevel: light on the top and left edges, shadow under and right. */
    static void slab(CellGrid g, String hex, double... poly) {
        CellGrid m = new CellGrid(g.wide, g.high);
        m.poly(1, poly);
        shadeSlab(g, c(hex), m);
    }

    static void disc(CellGrid g, String hex, double cx, double cy, double rx, double ry) {
        CellGrid m = new CellGrid(g.wide, g.high);
        m.oval(cx, cy, rx, ry, 1);
        shadeSlab(g, c(hex), m);
    }

    static void shadeSlab(CellGrid g, int base, CellGrid m) {
        int[][] layer = new int[g.wide][g.high];
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (m.get(x, y) == 0) {
                    continue;
                }
                int col = base;
                if (m.get(x, y - 1) == 0 || m.get(x - 1, y) == 0) {
                    col = mix(base, SHINE, 0.34);
                } else if (m.get(x, y + 1) == 0 || m.get(x + 1, y) == 0) {
                    col = mix(base, SHADOW, 0.34);
                } else if (m.get(x, y + 2) == 0 && (x + y) % 2 == 0) {
                    col = mix(base, SHADOW, 0.18);
                } else if (x % 4 == (y / 2 % 2) * 2 && y % 2 == 0) {
                    col = mix(base, SHINE, 0.12);
                }
                layer[x][y] = col;
            }
        }
        commit(g, layer);
    }

    /** Darkens or lightens what is painted along a stroke. */
    static void mark(CellGrid g, int colour, double strength, double x0, double y0, double x1, double y1) {
        CellGrid m = new CellGrid(g.wide, g.high);
        m.line(x0, y0, x1, y1, 1, 1);
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (m.get(x, y) != 0 && g.get(x, y) != 0 && g.get(x, y) != DARK) {
                    g.put(x, y, mix(g.get(x, y), colour, strength));
                }
            }
        }
    }

    /** A wooden board with grain, knots and nails. */
    static void plank(CellGrid g, String hex, int x, int y, int w, int h, boolean nails) {
        slab(g, hex, x, y, x + w, y, x + w, y + h, x, y + h);
        for (int j = y + 2; j < y + h - 1; j += 3) {
            for (int i = x + 2; i < x + w - 2; i++) {
                double n = noise(i / 5, j);
                if (n > 0.45) {
                    g.put(i, j, mix(g.get(i, j), SHADOW, 0.2));
                }
            }
        }
        int knot = x + 4 + (int) (noise(x, y) * Math.max(1, w - 10));
        if (h > 5) {
            mark(g, SHADOW, 0.4, knot, y + h / 2, knot + 3, y + h / 2);
            mark(g, SHADOW, 0.25, knot, y + h / 2 + 1, knot + 2, y + h / 2 + 1);
        }
        if (nails) {
            for (int nx : new int[] {x + 2, x + w - 4}) {
                g.put(nx, y + h / 2 - 1, c("#e8eef4"));
                g.put(nx + 1, y + h / 2 - 1, c("#9aa4b0"));
                g.put(nx, y + h / 2, c("#9aa4b0"));
                g.put(nx + 1, y + h / 2, c("#4c5460"));
            }
        }
    }

    static void spark(CellGrid g, int x, int y, int arm) {
        for (int i = -arm; i <= arm; i++) {
            g.put(x + i, y, c("#fffbe0"));
            g.put(x, y + i, c("#fffbe0"));
        }
        for (int[] d : new int[][] {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
            g.put(x + d[0], y + d[1], c("#ffd94a"));
        }
    }

    /** The fish's own face: a tall black eye with a glint, pink cheeks and a small mouth. */
    static void face(CellGrid g, int x, int y) {
        for (int side : new int[] {-1, 1}) {
            int ex = side < 0 ? x - 6 : x + 3;
            g.box(ex, y, 3, 4, DARK);
            g.box(ex, y, 2, 2, c("#ffffff"));
            g.box(side < 0 ? x - 9 : x + 6, y + 4, 3, 2, c("#ff6490"));
        }
        g.put(x - 2, y + 4, DARK);
        g.box(x - 1, y + 5, 2, 1, DARK);
        g.put(x + 1, y + 4, DARK);
    }

    /** A creature from the game, cell for cell, cut to its edges. */
    static int[][] creature(String name, boolean headUp, boolean mirror) {
        Image image = FishArt.get(name, 0);
        int w = (int) image.getWidth() / FishArt.S, h = (int) image.getHeight() / FishArt.S;
        int x0 = w, y0 = h, x1 = 0, y1 = 0;
        int[][] all = new int[w][h];
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                int argb = image.getPixelReader().getArgb(x * FishArt.S + 2, y * FishArt.S + 2);
                if (argb >>> 24 > 128) {
                    all[x][y] = argb;
                    x0 = Math.min(x0, x);
                    x1 = Math.max(x1, x);
                    y0 = Math.min(y0, y);
                    y1 = Math.max(y1, y);
                }
            }
        }
        int cw = x1 - x0 + 1, ch = y1 - y0 + 1;
        int[][] out = new int[headUp ? ch : cw][headUp ? cw : ch];
        for (int x = 0; x < cw; x++) {
            for (int y = 0; y < ch; y++) {
                int argb = all[x0 + (mirror ? cw - 1 - x : x)][y0 + y];
                if (headUp) {
                    out[ch - 1 - y][x] = argb;
                } else {
                    out[x][y] = argb;
                }
            }
        }
        return out;
    }

    static void swim(CellGrid g, int[][] fish, int left, int top) {
        for (int x = 0; x < fish.length; x++) {
            for (int y = 0; y < fish[0].length; y++) {
                if (fish[x][y] != 0) {
                    g.put(left + x, top + y, fish[x][y]);
                }
            }
        }
    }

    static void thread(CellGrid g, double x0, double y0, double x1, double y1) {
        g.line(x0, y0, x1, y1, 1, c("#e8f2f8"));
    }

    // ---- hook ----

    static void wraps(CellGrid g, double x, int y, int rows, String a, String b) {
        for (int i = 0; i < rows; i++) {
            tube(g, i % 2 == 0 ? a : b, x - 3, y + i * 2, 1.2, x + 3, y + i * 2 + 1, 1.2);
        }
    }

    static void feather(CellGrid g, String hex, double x0, double y0, double x1, double y1, double wide) {
        double dx = x1 - x0, dy = y1 - y0, len = Math.hypot(dx, dy), nx = -dy / len, ny = dx / len;
        slab(g, hex, x0, y0,
                x0 + dx * 0.3 + nx * wide, y0 + dy * 0.3 + ny * wide,
                x0 + dx * 0.7 + nx * wide * 0.8, y0 + dy * 0.7 + ny * wide * 0.8,
                x1, y1,
                x0 + dx * 0.65 - nx * wide * 0.8, y0 + dy * 0.65 - ny * wide * 0.8,
                x0 + dx * 0.3 - nx * wide * 0.7, y0 + dy * 0.3 - ny * wide * 0.7);
        for (double t = 0.2; t < 0.85; t += 0.14) {
            for (int s : new int[] {-1, 1}) {
                mark(g, SHADOW, 0.3, x0 + dx * t, y0 + dy * t,
                        x0 + dx * (t + 0.14) + nx * wide * s, y0 + dy * (t + 0.14) + ny * wide * s);
            }
        }
        mark(g, SHINE, 0.75, x0, y0, x0 + dx * 0.9, y0 + dy * 0.9);
    }

    static CellGrid hook(int lv, boolean cute) {
        CellGrid g = new CellGrid(W, H);
        if (lv == 1) {
            thread(g, 33, 0, 33, 7);
            tube(g, "#a8764e", circle(33, 9, 2.6, 2.6, 1.1));
            tube(g, "#a8764e", 33, 12, 1.5, 33, 30, 1.5);
            tube(g, "#a8764e", bez(1.5, 1.4, 33, 30, 33, 46, 15, 46, 15, 33));
            tube(g, "#a8764e", 15, 33, 1.4, 16, 26, 0.4);
            for (int i = 0; i < 70; i++) {
                int x = (int) (noise(i, 3) * W), y = (int) (noise(i, 7) * H);
                if (g.get(x, y) != 0 && g.get(x, y) != DARK) {
                    g.put(x, y, c(i % 2 == 0 ? "#7a3a1a" : "#e0925c"));
                }
            }
            tube(g, "#e8809a", bez(3.4, 3.4, 20, 44, 26, 30, 36, 46, 42, 34));
            tube(g, "#e8809a", bez(3.4, 3.2, 42, 34, 48, 28, 42, 22, 44, 17));
            ball(g, "#e8809a", 43, 16, 6.2);
            for (int i = 0; i < 5; i++) {
                double x = 24 + i * 4.4;
                mark(g, c("#8a2a48"), 0.45, x, 34 + i % 2, x + 1, 44 - i);
            }
            for (int ex : new int[] {39, 45}) {
                g.box(ex, 13, 2, 3, DARK);
                g.put(ex, 13, c("#ffffff"));
            }
            g.box(38, 17, 2, 1, c("#ff5078"));
            g.box(47, 17, 2, 1, c("#ff5078"));
            g.box(42, 18, 2, 1, DARK);
        } else if (lv == 5) {
            thread(g, 32, 0, 32, 4);
            tube(g, "#aab4c4", circle(32, 7, 4, 4, 1.4));
            tube(g, "#aab4c4", 32, 11, 2.1, 32, 33, 2.1);
            tube(g, "#aab4c4", bez(2.1, 1.9, 32, 33, 32, 49, 10, 49, 10, 32));
            tube(g, "#aab4c4", 10, 32, 1.9, 11, 23, 0.4);
            slab(g, "#aab4c4", 11, 27, 18, 35, 12, 36);
            feather(g, "#f4ead8", 33, 20, 45, 47, 5);
            feather(g, "#e8483a", 34, 18, 53, 36, 5);
            feather(g, "#3a9ad0", 32, 22, 33, 44, 3.6);
            wraps(g, 32, 13, 5, "#d8343a", "#ffc83a");
            ball(g, "#ffd94a", 32, 13, 1.6);
        } else {
            thread(g, 29, 0, 29, 3);
            tube(g, "#f0b828", circle(29, 6, 4, 4, 1.4));
            tube(g, "#f0b828", 29, 10, 2.4, 29, 34, 2.4);
            for (int s : new int[] {-1, 1}) {
                double o = 29 + s * 20;
                tube(g, "#f0b828", bez(2.4, 2, 29, 34, 29, 50, o, 50, o, 32));
                tube(g, "#f0b828", o, 32, 2, o - s, 23, 0.4);
                slab(g, "#f0b828", o - s, 27, o - s * 8, 35, o - s * 2, 36);
            }
            slab(g, "#8fd8f4", 20, 14, 38, 14, 45, 22, 29, 40, 13, 22);
            slab(g, "#d8f6ff", 22, 16, 36, 16, 40, 21, 18, 21);
            slab(g, "#b8ecff", 18, 22, 24, 22, 29, 37);
            slab(g, "#5cb8e4", 34, 22, 40, 22, 29, 37);
            mark(g, SHINE, 0.9, 20, 18, 24, 17);
            for (int s : new int[] {-1, 1}) {
                tube(g, "#f0b828", 29 + s * 11, 14, 1.1, 29 + s * 14, 20, 1.1);
            }
            tube(g, "#f0b828", 29, 36, 2.2, 29, 41, 2.2);
            spark(g, 8, 8, 3);
            spark(g, 50, 11, 2);
            spark(g, 50, 44, 2);
            if (cute) {
                face(g, 29, 23);
            }
        }
        g.outline(DARK);
        return g;
    }

    // ---- rod ----

    static void bobber(CellGrid g, int x, int y, double r, String top, boolean cute) {
        ball(g, "#fff6ec", x, y, r);
        for (int j = (int) (y - r - 1); j < y; j++) {
            for (int i = (int) (x - r - 1); i <= x + r + 1; i++) {
                if (g.get(i, j) != 0 && g.get(i, j) != DARK && Math.hypot(i + 0.5 - x, j + 0.5 - y) <= r + 0.3) {
                    g.put(i, j, lit(c(top), (-0.6 * (i - x) - 0.8 * (j - y)) / r, i, j));
                }
            }
        }
        tube(g, "#4c5460", x, y - r - 3, 0.8, x, y - r, 0.8);
        if (cute) {
            for (int ex : new int[] {x - 3, x + 2}) {
                g.box(ex, y - 1, 2, 3, DARK);
                g.put(ex, y - 1, c("#ffffff"));
            }
            g.box(x - 5, y + 2, 2, 1, c("#ff6490"));
            g.box(x + 4, y + 2, 2, 1, c("#ff6490"));
            g.box(x - 1, y + 3, 2, 1, DARK);
        }
    }

    static void guide(CellGrid g, double x, double y, String hex, String wrap) {
        tube(g, hex, circle(x + 3, y + 3, 2.2, 2.2, 0.9));
        tube(g, wrap, x - 1.5, y - 1.5, 1.4, x + 1.5, y + 1.5, 1.4);
    }

    static CellGrid rod(int lv, boolean cute) {
        CellGrid g = new CellGrid(W, H);
        if (lv == 1) {
            tube(g, "#d8b850", 6, 46, 2.8, 48, 5, 1.2);
            for (double t : new double[] {0.28, 0.52, 0.74, 0.9}) {
                double x = 6 + 42 * t, y = 46 - 41 * t, r = 3.2 - 1.6 * t;
                tube(g, "#a8862c", x - r * 0.7, y - r * 0.7, 1.1, x + r * 0.7, y + r * 0.7, 1.1);
            }
            for (int i = 0; i < 5; i++) {
                tube(g, "#8a5a30", 7 + i * 2.2, 41 - i * 2.1, 1.2, 11 + i * 2.2, 45 - i * 2.1, 1.2);
            }
            feather(g, "#6ab44a", 28, 24, 19, 18, 3);
            thread(g, 48, 5, 49, 28);
            thread(g, 49, 36, 49, 40);
            bobber(g, 49, 31, 4.2, "#e8483a", false);
            tube(g, "#aab4c4", 49, 40, 0.8, 49, 45, 0.8);
            tube(g, "#aab4c4", bez(0.8, 0.5, 49, 45, 49, 49, 44, 49, 44, 45));
        } else {
            boolean top = lv == 10;
            String blank = top ? "#ece6fa" : "#3a86d8";
            String metal = top ? "#f0b828" : "#aab4c4";
            String wrap = top ? "#f0b828" : "#f4f4fa";
            tube(g, blank, 18, 35, 2.2, 51, 4, 0.9);
            guide(g, 28, 25.5, metal, wrap);
            guide(g, 38, 16.2, metal, wrap);
            guide(g, 46, 8.7, metal, wrap);
            tube(g, metal, 22, 36, 1.4, 21, 40, 1.4);
            tube(g, "#d8a868", 7, 45, 3.4, 17, 36, 3);
            for (int i = 0; i < 30; i++) {
                int x = 5 + (int) (noise(i, 1) * 14), y = 34 + (int) (noise(i, 2) * 14);
                if (g.get(x, y) != 0 && g.get(x, y) != DARK) {
                    g.put(x, y, c("#a87038"));
                }
            }
            tube(g, metal, 4.5, 43.5, 1.8, 8.5, 47.5, 1.8);
            tube(g, metal, 16, 33.5, 1.6, 19.5, 37.5, 1.6);
            tube(g, metal, 22, 41, 7);
            ball(g, top ? "#ece6fa" : "#2c5c9c", 22, 41, 4.4);
            for (int i = -2; i <= 2; i += 2) {
                mark(g, SHINE, 0.5, 18, 41 + i, 26, 41 + i);
            }
            tube(g, metal, 22, 41, 1.2, 31, 44, 1.2);
            ball(g, top ? "#e83a5a" : "#e8483a", 32, 44, 2.6);
            ball(g, top ? "#e83a5a" : "#4c5460", 22, 41, 1.8);
            thread(g, 25, 35, 31, 29);
            thread(g, 31, 29, 49, 12);
            thread(g, 49, 12, 52, 5);
            thread(g, 52, 5, 49, 28);
            bobber(g, 49, 32, top ? 6 : 4.6, top ? "#f0b828" : "#e8483a", cute);
            if (top) {
                spark(g, 11, 12, 3);
                spark(g, 28, 10, 2);
                spark(g, 40, 38, 2);
            }
        }
        g.outline(DARK);
        return g;
    }

    // ---- line spool ----

    static CellGrid cable(int lv, boolean cute) {
        CellGrid g = new CellGrid(W, H);
        if (lv == 1) {
            tube(g, "#a8723e", 5, 25, 2.6, 52, 25, 2.6);
            ball(g, "#8a5a30", 5, 25, 3.8);
            ball(g, "#8a5a30", 52, 25, 3.8);
            tube(g, "#ecd8a8", 19, 25, 11, 37, 25, 11);
            for (int i = -2; i < 10; i++) {
                mark(g, c("#8a5a30"), 0.55, 9 + i * 5, 12, 19 + i * 5, 39);
                if (i % 2 == 0) {
                    mark(g, SHINE, 0.6, 10 + i * 5, 12, 20 + i * 5, 39);
                }
            }
            tube(g, "#ecd8a8", bez(0.9, 0.9, 40, 32, 52, 40, 28, 40, 40, 47));
        } else if (lv == 5) {
            tube(g, "#8a929c", 3, 25, 1.8, 55, 25, 1.8);
            disc(g, "#c08850", 12, 24, 6, 18);
            disc(g, "#d8a868", 12, 24, 3.5, 14);
            drum(g, "#2cae94", 15, 42, 24, 13);
            for (int y = 13; y < 37; y += 3) {
                mark(g, SHADOW, 0.34, 15, y, 43, y + 1);
                mark(g, SHINE, 0.28, 15, y + 1, 43, y + 2);
            }
            disc(g, "#c08850", 44, 24, 6, 18);
            disc(g, "#d8a868", 44, 24, 3.5, 14);
            ball(g, "#8a929c", 44, 24, 3);
            thread(g, 30, 36, 33, 41);
            slab(g, "#fff3dc", 29, 40, 40, 40, 43, 44, 40, 48, 29, 48);
            mark(g, SHADOW, 0.6, 31, 43, 37, 43);
            mark(g, SHADOW, 0.6, 31, 45, 39, 45);
            tube(g, "#2cae94", bez(0.9, 0.9, 20, 36, 14, 40, 20, 46, 8, 46));
            tube(g, "#aab4c4", bez(0.8, 0.5, 8, 46, 4, 46, 3, 42, 6, 42));
            if (cute) {
                face(g, 28, 20);
            }
        } else {
            slab(g, "#d8941c", 9, 24, 14, 24, 9, 46, 3, 46);
            slab(g, "#d8941c", 40, 24, 45, 24, 51, 46, 45, 46);
            slab(g, "#f0b828", 1, 44, 53, 44, 53, 49, 1, 49);
            disc(g, "#f0b828", 12, 23, 6, 18);
            String[] rainbow = {"#e8483a", "#f08a2c", "#ffd23a", "#4cbc5c", "#3a86d8", "#9060d0"};
            drum(g, "#f4f4fa", 14, 40, 23, 13);
            for (int x = 15; x < 39; x++) {
                for (int y = 11; y < 35; y++) {
                    int band = Math.floorMod((x + y / 3) / 4, 6);
                    double l = (23 - y) / 13.0 - (y % 3 == 0 ? 0.3 : 0);
                    g.put(x, y, lit(c(rainbow[band]), l * 0.85, x, y));
                }
            }
            disc(g, "#f0b828", 42, 23, 6, 18);
            tube(g, "#f0b828", circle(46, 23, 8, 11, 1.4));
            for (int i = 0; i < 3; i++) {
                double a = i * Math.PI / 3;
                tube(g, "#f0b828", 46 - Math.cos(a) * 8, 23 - Math.sin(a) * 11, 0.8,
                        46 + Math.cos(a) * 8, 23 + Math.sin(a) * 11, 0.8);
            }
            ball(g, "#e83a5a", 46, 23, 3);
            ball(g, "#e83a5a", 54, 15, 2.6);
            spark(g, 4, 6, 3);
            spark(g, 33, 4, 2);
            spark(g, 52, 39, 2);
            if (cute) {
                face(g, 27, 19);
            }
        }
        g.outline(DARK);
        return g;
    }

    // ---- fish box ----

    static void ice(CellGrid g, int x, int y, int size) {
        slab(g, "#bfe4f4", x + 1, y, x + size, y + 1, x + size - 1, y + size, x, y + size - 1);
        g.box(x + 2, y + 1, 2, 1, c("#ffffff"));
        g.box(x + 2, y + 2, 1, 1, c("#ffffff"));
        mark(g, c("#5c9cc8"), 0.5, x + size - 3, y + size - 2, x + size - 2, y + size - 4);
    }

    static CellGrid box(int lv, boolean cute) {
        CellGrid g = new CellGrid(W, H);
        if (lv == 1) {
            tube(g, "#8a929c", bez(0.9, 0.9, 10, 25, 8, -2, 48, -2, 46, 25));
            disc(g, "#5c646c", 28, 25, 19, 6);
            disc(g, "#2c6c9c", 28, 26, 16, 4);
            int[][] sardine = creature("Sardine", true, false);
            for (int[] column : sardine) {
                java.util.Arrays.fill(column, Math.min(column.length, 30), column.length, 0);
            }
            swim(g, sardine, 28 - sardine.length / 2, 5);
            for (int x = 8; x <= 48; x++) {
                for (int y = 26; y <= 48; y++) {
                    double u = (x + 0.5 - 28) / (20 - (y - 26) * 0.22);
                    double front = 25 + 6 * Math.sqrt(Math.max(0, 1 - (x + 0.5 - 28) * (x + 0.5 - 28) / 361));
                    if (Math.abs(u) > 1 || y < front || y > 43 + 4 * Math.sqrt(Math.max(0, 1 - u * u))) {
                        continue;
                    }
                    int col = lit(c("#a8b4c0"), -u * 0.8 + 0.12, x, y);
                    if (y == 35 || y == 36) {
                        col = mix(col, y == 35 ? SHADOW : SHINE, 0.3);
                    }
                    g.put(x, y, y < front + 1 ? c("#e8eef4") : col);
                }
            }
            mark(g, SHINE, 0.7, 15, 33, 17, 43);
            for (int x : new int[] {10, 45}) {
                ball(g, "#5c646c", x, 28, 1.8);
            }
        } else if (lv == 5) {
            plank(g, "#8a5430", 3, 20, 52, 8, false);
            ice(g, 5, 18, 10);
            ice(g, 43, 17, 10);
            ice(g, 30, 14, 9);
            ice(g, 15, 15, 9);
            swim(g, creature("Salmon", false, false), 7, 8);
            ice(g, 6, 24, 8);
            ice(g, 17, 26, 7);
            ice(g, 27, 25, 8);
            ice(g, 38, 26, 7);
            ice(g, 45, 24, 8);
            plank(g, "#b87c46", 3, 30, 52, 9, true);
            plank(g, "#a86c3a", 3, 39, 52, 9, true);
            plank(g, "#7a4a28", 1, 28, 6, 21, false);
            plank(g, "#7a4a28", 51, 28, 6, 21, false);
        } else {
            slab(g, "#f0b828", 4, 1, 54, 1, 56, 8, 2, 8);
            for (int x = 4; x < 54; x++) {
                for (int y = 8; y < 43; y++) {
                    double t = (y - 8) / 35.0;
                    int col = mix(c("#c8f0fa"), c("#3c98c8"), t + ((x + y) % 2) * 0.04);
                    g.put(x, y, y == 11 ? c("#ffffff") : col);
                }
            }
            for (int i = 0; i < 22; i++) {
                ball(g, new String[] {"#d8c0a0", "#a88c70", "#e89090", "#e8d8b0"}[i % 4], 6 + i * 2.15,
                        40 + noise(i, 5) * 2, 2.2);
            }
            tube(g, "#3ca85c", bez(2, 0.6, 9, 39, 3, 30, 16, 26, 9, 16));
            tube(g, "#58c070", bez(1.8, 0.6, 12, 39, 18, 32, 9, 30, 15, 24));
            tube(g, "#3ca85c", bez(2, 0.6, 49, 39, 55, 32, 42, 28, 49, 20));
            int[][] clown = creature("Clownfish", false, false);
            swim(g, clown, 29 - clown.length / 2, 14);
            for (int[] at : new int[][] {{8, 16}, {11, 12}, {47, 15}, {44, 10}, {49, 22}}) {
                bubble(g, at[0], at[1]);
            }
            mark(g, SHINE, 0.55, 6, 10, 6, 36);
            slab(g, "#f0b828", 2, 42, 56, 42, 55, 49, 3, 49);
            ball(g, "#e83a5a", 29, 45, 2.4);
            for (int x = 7; x < 56; x += 44) {
                ball(g, "#ffd94a", x, 45, 1.8);
            }
            spark(g, 8, 4, 2);
            spark(g, 50, 4, 2);
        }
        g.outline(DARK);
        return g;
    }

    // ---- seats ----

    static CellGrid seat(int lv, boolean cute) {
        CellGrid g = new CellGrid(W, H);
        if (lv < 6) {
            tube(g, "#7a4a28", 28, 28, 2.8, 28, 43, 2.4);
            tube(g, "#a8723e", 18, 26, 3, 10, 47, 2.4);
            tube(g, "#a8723e", 38, 26, 3, 46, 47, 2.4);
            tube(g, "#8a5430", 14, 38, 1.7, 42, 38, 1.7);
            disc(g, "#8a5430", 28, 25, 23, 8);
            disc(g, "#c89058", 28, 21, 23, 8);
            for (double r : new double[] {0.72, 0.42, 0.16}) {
                for (int i = 0; i < 80; i++) {
                    double a = i * Math.PI / 40;
                    int x = (int) (28 + Math.cos(a) * 23 * r), y = (int) (21 + Math.sin(a) * 8 * r);
                    g.put(x, y, mix(g.get(x, y), c("#7a4a28"), 0.4));
                }
            }
            if (lv == 3) {
                tube(g, "#d8343a", 17, 18, 8, 39, 18, 8);
                for (int x = 12; x <= 44; x += 4) {
                    g.box(x, 22, 2, 1, c("#ffd94a"));
                }
                ball(g, "#ffd94a", 28, 15, 2);
                for (int i = -1; i <= 1; i += 2) {
                    mark(g, SHADOW, 0.3, 28 + i * 3, 15, 28 + i * 14, 18);
                    tube(g, "#ffc83a", 28 + i * 20, 20, 1, 28 + i * 22, 27, 1);
                    tube(g, "#ffc83a", 28 + i * 22, 28, 2, 28 + i * 22, 31, 2.4);
                }
                if (cute) {
                    face(g, 28, 16);
                }
            }
        } else {
            tube(g, "#f0b828", 12, 30, 3, 12, 7, 3, 20, 3, 3, 36, 3, 3, 44, 7, 3, 44, 30, 3);
            slab(g, "#b82c48", 15, 8, 21, 5, 35, 5, 41, 8, 41, 31, 15, 31);
            for (int x = 21; x <= 35; x += 7) {
                for (int y = 11; y <= 25; y += 7) {
                    ball(g, "#ffd94a", x, y, 1.2);
                }
            }
            slab(g, "#f0b828", 21, 5, 20, 0, 24, 3, 28, 0, 32, 3, 36, 0, 35, 5);
            ball(g, "#4a90e8", 28, 4, 2);
            tube(g, "#d8343a", 13, 33, 5, 43, 33, 5);
            slab(g, "#f0b828", 6, 36, 50, 36, 49, 41, 7, 41);
            tube(g, "#f0b828", bez(2.8, 1.8, 11, 40, 6, 43, 13, 45, 8, 47));
            tube(g, "#f0b828", bez(2.8, 1.8, 45, 40, 50, 43, 43, 45, 48, 47));
            ball(g, "#f0b828", 8, 47, 2.6);
            ball(g, "#f0b828", 48, 47, 2.6);
            for (int s : new int[] {-1, 1}) {
                tube(g, "#f0b828", 28 + s * 20, 24, 2.2, 28 + s * 20, 36, 2.2);
                tube(g, "#f0b828", 28 + s * 13, 24, 2.2, 28 + s * 22, 24, 2.6);
                ball(g, "#ffd94a", 28 + s * 23, 24, 3);
            }
            ball(g, "#e83a5a", 28, 38, 2.2);
            spark(g, 4, 8, 3);
            spark(g, 52, 10, 2);
            if (cute) {
                face(g, 28, 14);
            }
        }
        g.outline(DARK);
        return g;
    }

    static CellGrid art(int kind, int lv, boolean cute) {
        return switch (kind) {
            case 0 -> hook(lv, cute);
            case 1 -> rod(lv, cute);
            case 2 -> cable(lv, cute);
            case 3 -> box(lv, cute);
            default -> seat(lv, cute);
        };
    }
}
