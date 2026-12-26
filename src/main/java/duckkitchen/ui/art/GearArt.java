package duckkitchen.ui.art;

import static duckkitchen.ui.art.GearParts.*;

/** The five pieces of kit at every level, built from the helpers in {@link GearParts}. */
final class GearArt {

    private GearArt() {
    }


    // ---- materials ----

    /** The cells of a rod along x, y, radius points, each with its light from -1 to 1. */
    static void rod3(CellGrid g, String hex, boolean metal, double... p) {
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
                if (best <= 1.08) {
                    int col = lit(base, light, x, y);
                    if (metal) {
                        col = light > 0.3 ? mix(base, c("#ffffff"), 0.7) : light > 0.05 ? mix(base, SHINE, 0.18)
                                : light > -0.4 ? base : light > -0.72 ? mix(base, SHADOW, 0.42) : mix(base, SHINE, 0.1);
                    }
                    layer[x][y] = col;
                }
            }
        }
        commit(g, layer);
        last.set(layer);
    }

    /** The piece last laid, one for each thread: the maps are painted in the background. */
    static final ThreadLocal<int[][]> last = new ThreadLocal<>();

    static void slab3(CellGrid g, String hex, double... poly) {
        CellGrid m = new CellGrid(g.wide, g.high);
        m.poly(1, poly);
        keep(m);
        shadeSlab(g, c(hex), m);
    }

    static void disc3(CellGrid g, String hex, double cx, double cy, double rx, double ry) {
        CellGrid m = new CellGrid(g.wide, g.high);
        m.oval(cx, cy, rx, ry, 1);
        keep(m);
        shadeSlab(g, c(hex), m);
    }

    static void keep(CellGrid m) {
        last.set(new int[m.wide][m.high]);
        for (int x = 0; x < m.wide; x++) {
            for (int y = 0; y < m.high; y++) {
                last.get()[x][y] = m.get(x, y);
            }
        }
    }

    /** A flat face of one colour that darkens from left to right, for the sides of containers. */
    static void face3(CellGrid g, String hex, double from, double to, double... poly) {
        CellGrid m = new CellGrid(g.wide, g.high);
        m.poly(1, poly);
        keep(m);
        double lo = 99, hi = -1;
        for (int i = 0; i < poly.length; i += 2) {
            lo = Math.min(lo, poly[i]);
            hi = Math.max(hi, poly[i]);
        }
        int[][] layer = new int[g.wide][g.high];
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (m.get(x, y) != 0) {
                    double t = (x - lo) / Math.max(1, hi - lo);
                    int col = lit(c(hex), from + (to - from) * t, x, y);
                    layer[x][y] = m.get(x, y - 1) == 0 ? mix(col, SHINE, 0.3)
                            : m.get(x, y + 1) == 0 ? mix(col, SHADOW, 0.3) : col;
                }
            }
        }
        commit(g, layer);
    }

    static boolean painted(CellGrid g, int x, int y) {
        return x >= 0 && y >= 0 && x < g.wide && y < g.high && last.get()[x][y] != 0 && g.get(x, y) != DARK;
    }

    /** The scatter of light and dark crumbs that the food has, on the last piece laid. */
    static void grit(CellGrid g, double strength, double density) {
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                double n = noise(x, y);
                if (painted(g, x, y) && (n < density || n > 1 - density)) {
                    g.put(x, y, mix(g.get(x, y), n > 0.5 ? SHINE : SHADOW, strength));
                }
            }
        }
    }

    /** Streaks of wood along the last piece; along is true for level grain, false for upright. */
    static void grain3(CellGrid g, boolean level) {
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                int a = level ? x : y, b = level ? y : x;
                if (painted(g, x, y) && b % 3 == 1) {
                    double n = noise(a / 6 + b, b);
                    if (n > 0.4) {
                        g.put(x, y, mix(g.get(x, y), n > 0.82 ? SHINE : SHADOW, 0.2));
                    }
                }
            }
        }
    }

    static void weave(CellGrid g) {
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                if (painted(g, x, y)) {
                    boolean across = (x / 3 + y / 3) % 2 == 0;
                    int along = across ? y % 3 : x % 3;
                    if (along == 0) {
                        g.put(x, y, mix(g.get(x, y), SHADOW, 0.38));
                    } else if (along == 1) {
                        g.put(x, y, mix(g.get(x, y), SHINE, 0.22));
                    }
                }
            }
        }
    }

    static void wrap3(CellGrid g, String hex, double x, double y, double dx, double dy, int turns, double half) {
        double len = Math.hypot(dx, dy), nx = -dy / len, ny = dx / len;
        for (int i = 0; i < turns; i++) {
            for (int k = 0; k < 2; k++) {
                double px = x + dx / len * (i * 2 + k), py = y + dy / len * (i * 2 + k);
                g.line(px - nx * half, py - ny * half, px + nx * half, py + ny * half, 1,
                        k == 0 ? c(hex) : mix(c(hex), SHADOW, 0.45));
            }
        }
    }

    static void line3(CellGrid g, String hex, double... p) {
        for (int i = 0; i + 3 < p.length; i += 2) {
            g.line(p[i], p[i + 1], p[i + 2], p[i + 3], 1, c(hex));
        }
    }

    static void glint(CellGrid g, int x, int y) {
        for (int i = -2; i <= 2; i++) {
            g.put(x + i, y, c("#fffbe0"));
            g.put(x, y + i, c("#fffbe0"));
        }
    }

    static void shade(CellGrid g, double cx, double cy, double rx, double ry) {
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                double d = Math.hypot((x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry);
                if (g.get(x, y) == 0 && d < 1) {
                    g.put(x, y, d < 0.7 || (x + y) % 2 == 0 ? 0x50241a46 : 0x28241a46);
                }
            }
        }
    }

    // ---- hooks ----

    /** One real hook: shank down from (x, y0), a round bend to the side, a thin point and its barb. */
    static void jay(CellGrid g, String hex, double x, double y0, double bottom, int side, double reach,
            double r, boolean barb) {
        double tip = x + side * reach;
        double[] curve = bez(r, r, x, bottom - 12, x, bottom + 3, tip, bottom + 3, tip, bottom - 12);
        double[] wire = new double[curve.length + 9];
        wire[0] = x;
        wire[1] = y0;
        wire[2] = r;
        System.arraycopy(curve, 0, wire, 3, curve.length);
        double[] point = {tip, bottom - 12, r, tip - side * 0.8, bottom - 20, 0.4};
        System.arraycopy(point, 0, wire, curve.length + 3, 6);
        rod3(g, hex, true, wire);
        if (barb) {
            slab3(g, hex, tip - side * 0.5, bottom - 18, tip - side * 6.5, bottom - 11, tip - side * 2.5,
                    bottom - 11, tip - side * 0.5, bottom - 13);
        }
    }

    static void eye(CellGrid g, String hex, double x, double y, double r) {
        rod3(g, hex, true, circle(x, y, r, r, 1.1));
    }

    static void leader(CellGrid g, double x, double y) {
        line3(g, "#7c8c9c", x, 0, x, y);
        rod3(g, "#8a929c", false, x, y - 2, 1.3, x, y, 1.3);
    }

    static void blade(CellGrid g, String hex, double cx, double cy, double rx, double ry) {
        disc3(g, hex, cx, cy, rx, ry);
        mark(g, SHINE, 0.9, cx - rx * 0.45, cy - ry * 0.5, cx - rx * 0.45, cy + ry * 0.35);
        mark(g, SHADOW, 0.3, cx + rx * 0.4, cy - ry * 0.4, cx + rx * 0.4, cy + ry * 0.5);
    }

    static void treble(CellGrid g, String hex, double x, double y, double drop, double reach, double r) {
        rod3(g, "#5c646c", true, x, y + drop - 10, r, x, y + drop + 2, 0.5);
        jay(g, hex, x, y, y + drop, -1, reach, r, true);
        jay(g, hex, x, y, y + drop, 1, reach, r, true);
    }

    static void minnow(CellGrid g, String belly, String back) {
        double[] body = {7, 20, 15, 14, 28, 11, 42, 13, 50, 18, 57, 13, 56, 20, 57, 29, 49, 23, 40, 27, 26, 28, 14, 26};
        slab3(g, belly, body);
        slab3(g, back, 8, 20, 15, 14, 28, 11, 42, 13, 50, 18, 38, 17, 24, 17, 14, 19);
        grit(g, 0.3, 0.12);
        for (int x = 20; x < 46; x += 4) {
            mark(g, SHADOW, 0.18, x, 18, x - 2, 25);
        }
        mark(g, SHINE, 0.85, 17, 21, 40, 20);
        disc3(g, "#e8c030", 15, 20, 2.6, 2.6);
        g.box(14, 19, 2, 2, DARK);
        mark(g, SHADOW, 0.45, 21, 16, 20, 25);
        slab3(g, back, 6, 21, 2, 29, 5, 31, 10, 24);
    }

    static CellGrid hook(int lv) {
        CellGrid g = new CellGrid(W, H);
        if (lv == 1) {
            leader(g, 33, 8);
            rod3(g, "#9a6c48", true, circle(33, 11, 2.4, 2.8, 0.9));
            rod3(g, "#9a6c48", true, circle(36, 12, 1.6, 2, 0.8));
            rod3(g, "#9a6c48", true, 33, 14, 1.1, 34, 24, 1.1, 32, 33, 1.1);
            rod3(g, "#9a6c48", true, bez(1.1, 1.1, 32, 33, 30, 46, 14, 46, 15, 32));
            rod3(g, "#9a6c48", true, 15, 32, 1.1, 18, 24, 0.3);
            for (int i = 0; i < 260; i++) {
                int x = (int) (noise(i, 3) * W), y = (int) (noise(i, 7) * H);
                if (y > 8 && g.get(x, y) != 0 && g.get(x, y) != DARK) {
                    g.put(x, y, c(i % 3 == 0 ? "#6a3418" : i % 3 == 1 ? "#b86830" : "#d89868"));
                }
            }
        } else if (lv <= 4) {
            String m = lv == 2 ? "#6c727c" : lv == 3 ? "#9aa6b4" : "#a8703c";
            leader(g, 33, 6);
            eye(g, m, 33, 9, 3.4);
            jay(g, m, 33, 13, 46, -1, 19, lv == 2 ? 2 : 2.2, lv >= 3);
            if (lv == 2) {
                grit(g, 0.4, 0.1);
                for (int i = 0; i < 40; i++) {
                    int x = (int) (noise(i, 5) * W), y = 14 + (int) (noise(i, 9) * 34);
                    if (g.get(x, y) != 0 && g.get(x, y) != DARK) {
                        g.put(x, y, c("#8a5434"));
                    }
                }
            } else {
                wrap3(g, lv == 3 ? "#c8bc98" : "#5c3c24", 33, 15, 0, 1, 4, 2.8);
            }
            if (lv == 4) {
                for (int y = 26; y < 34; y += 6) {
                    slab3(g, m, 34, y, 40, y - 4, 35, y + 4);
                }
            }
        } else if (lv == 5) {
            leader(g, 32, 5);
            eye(g, "#aab4c4", 32, 8, 3.2);
            jay(g, "#aab4c4", 32, 12, 46, -1, 20, 1.9, true);
            feather(g, "#d8c8a8", 33, 18, 46, 46, 4.6);
            feather(g, "#b04438", 34, 17, 54, 36, 4.6);
            feather(g, "#6a5038", 33, 19, 54, 47, 3.4);
            wrap3(g, "#8c2c30", 32, 12, 0, 1, 5, 3);
            wrap3(g, "#d8a830", 32, 15, 0, 1, 1, 3);
        } else if (lv == 6) {
            leader(g, 29, 4);
            eye(g, "#aab4c4", 29, 6, 2.4);
            blade(g, "#b4c0cc", 29, 18, 8, 11);
            rod3(g, "#8a929c", true, 29, 28, 1.4, 29, 33, 1.4);
            ball(g, "#b04438", 29, 31, 2.4);
            jay(g, "#aab4c4", 29, 33, 48, -1, 16, 1.6, true);
            jay(g, "#aab4c4", 29, 33, 48, 1, 16, 1.6, true);
        } else if (lv == 7) {
            leader(g, 29, 4);
            eye(g, "#aab4c4", 29, 6, 2.4);
            rod3(g, "#8a929c", true, 29, 8, 0.8, 29, 32, 0.8);
            blade(g, "#c89848", 38, 17, 6.5, 10);
            line3(g, "#5c646c", 29, 9, 36, 8);
            ball(g, "#b04438", 29, 14, 3);
            ball(g, "#e8d8b0", 29, 20, 3.4);
            ball(g, "#b04438", 29, 26, 3);
            treble(g, "#aab4c4", 29, 29, 19, 17, 1.6);
        } else if (lv == 8) {
            leader(g, 7, 18);
            eye(g, "#aab4c4", 7, 20, 1.8);
            minnow(g, "#e8e4ee", "#7c8cb0");
            for (int x : new int[] {22, 42}) {
                eye(g, "#aab4c4", x, 30, 1.6);
                jay(g, "#aab4c4", x, 31, 45, -1, 6, 0.8, false);
                jay(g, "#aab4c4", x, 31, 45, 1, 6, 0.8, false);
            }
        } else if (lv == 9) {
            leader(g, 29, 3);
            eye(g, "#c8a040", 29, 5, 2.4);
            blade(g, "#d0a438", 29, 20, 10, 14);
            grit(g, 0.3, 0.1);
            disc3(g, "#a82840", 29, 18, 3.6, 4.4);
            mark(g, SHINE, 0.9, 27, 16, 28, 15);
            eye(g, "#c8a040", 29, 35, 2);
            treble(g, "#c8a040", 29, 36, 12, 13, 1.4);
        } else {
            leader(g, 29, 3);
            eye(g, "#c8d0dc", 29, 5, 2.4);
            slab3(g, "#c8d0dc", 29, 8, 39, 20, 35, 32, 29, 37, 23, 32, 19, 20);
            mark(g, SHINE, 0.9, 28, 10, 21, 20);
            mark(g, SHADOW, 0.3, 30, 10, 37, 20);
            slab3(g, "#9cd4e8", 25, 17, 33, 17, 36, 21, 29, 30, 22, 21);
            slab3(g, "#e0f6ff", 25, 18, 33, 18, 34, 21, 24, 21);
            slab3(g, "#6cb0d4", 31, 22, 34, 22, 29, 29);
            eye(g, "#c8a040", 29, 39, 1.8);
            treble(g, "#c8a040", 29, 40, 9, 12, 1.3);
            glint(g, 46, 11);
        }
        g.outline(DARK);
        return g;
    }

    // ---- rods ----

    static void pencilFloat(CellGrid g, double x, double y, String top) {
        line3(g, "#7c8c9c", x, y - 7, x, y - 3);
        rod3(g, top, false, x, y - 5, 0.8, x, y, 2.4);
        rod3(g, "#e8e0d0", false, x, y + 1, 2.6, x, y + 5, 1.8);
        rod3(g, "#5c4c40", false, x, y + 6, 1, x, y + 9, 0.6);
        line3(g, "#7c8c9c", x, y + 10, x, y + 13);
        rod3(g, "#8a929c", true, x, y + 13, 0.7, x, y + 16, 0.7);
        rod3(g, "#8a929c", true, bez(0.7, 0.4, x, y + 16, x, y + 19, x - 4, y + 19, x - 4, y + 15));
    }

    static void spinReel(CellGrid g, String body, String spool) {
        rod3(g, body, true, 20, 35, 1.3, 26, 41, 1.6);
        rod3(g, spool, true, 29, 39, 3.2, 34, 34.6, 3.2);
        for (int i = 0; i < 3; i++) {
            mark(g, SHADOW, 0.35, 28 + i * 2, 36.5 - i * 1.7, 32 + i * 2, 41 - i * 1.7);
        }
        rod3(g, body, true, 34, 34.6, 3.6, 35, 33.7, 3.6);
        disc3(g, body, 27, 43, 4.4, 4);
        line3(g, "#8a929c", 24, 45, 31, 47, 37, 40, 36, 31);
        rod3(g, body, true, 27, 43, 0.9, 19, 46, 0.9);
        rod3(g, "#3c3438", false, 17, 46, 2, 19, 47, 2);
        disc(g, "#3c3438", 27, 43, 1.4, 1.4);
    }

    static CellGrid rodArt(int lv) {
        CellGrid g = new CellGrid(W, H);
        String[] blank = {"#b89858", "#b89858", "#8c6440", "#5c8048", "#44689c", "#98403c", "#403c48",
            "#403c48", "#5c3c74", "#dcd4e4"};
        String metal = lv >= 8 ? "#c8a040" : "#9aa4b0";
        if (lv <= 2) {
            rod3(g, blank[0], false, 5, 46, 2.6, 52, 5, 1.1);
            grit(g, 0.35, 0.14);
            for (double t : new double[] {0.2, 0.42, 0.64, 0.84}) {
                double x = 5 + 47 * t, y = 46 - 41 * t, r = 3 - 1.5 * t;
                rod3(g, "#7c5c30", false, x - r * 0.66, y - r * 0.75, 0.8, x + r * 0.66, y + r * 0.75, 0.8);
            }
            wrap3(g, "#c8b48c", 7.5, 43.8, 47, -41, 7, 3);
            if (lv == 2) {
                slab3(g, "#8c6440", 15, 38, 19, 35, 31, 45, 27, 48);
                grain3(g, true);
                for (int i = 0; i < 5; i++) {
                    rod3(g, "#d8d0b8", false, 18 + i * 2, 44 + i * 1.6 - 3, 0.9, 23 + i * 2, 38 + i * 1.6, 0.9);
                }
            }
        } else {
            rod3(g, blank[lv - 1], lv >= 4, 17, 36, lv >= 7 ? 1.8 : 2, 52, 5, 0.8);
            if (lv == 3) {
                grain3(g, false);
            }
            if (lv >= 7 && lv <= 8) {
                for (int x = 18; x < 50; x++) {
                    for (int y = 6; y < 37; y++) {
                        if (g.get(x, y) != 0 && g.get(x, y) != DARK && (x + y * 2) % 5 == 0) {
                            g.put(x, y, mix(g.get(x, y), c("#a8a4b8"), 0.4));
                        }
                    }
                }
            }
            int guides = lv == 3 ? 2 : 4;
            for (int i = 1; i <= guides; i++) {
                double t = i / (guides + 0.35);
                double x = 17 + 35 * t, y = 36 - 31 * t;
                rod3(g, metal, true, circle(x + 2.2, y + 2.4, 1.8 - t * 0.6, 1.8 - t * 0.6, 0.7));
                wrap3(g, lv >= 8 ? "#c8a040" : "#2c2830", x - 1, y + 0.9, 35, -31, 2, 1.8 - t);
            }
            rod3(g, lv == 3 ? "#7c5434" : lv == 9 ? "#3c2840" : "#c09868", false, 5, 46.5, 3.2, 16, 37, 2.8);
            if (lv == 3) {
                grain3(g, false);
            } else {
                grit(g, 0.45, 0.16);
            }
            rod3(g, metal, true, 3.5, 44.5, 1.6, 7.5, 49, 1.6);
            rod3(g, metal, true, 15, 34.5, 1.5, 18.5, 38.5, 1.5);
            if (lv == 6 || lv == 10) {
                rod3(g, metal, true, 9, 40, 1.2, 12.5, 44, 1.2);
            }
            if (lv == 3) {
                rod3(g, "#7c848c", true, 20, 36, 1.4, 22, 41, 1.4);
                disc3(g, "#7c848c", 23, 42, 7, 7);
                disc3(g, "#4c545c", 23, 42, 4.6, 4.6);
                for (int i = 0; i < 4; i++) {
                    double a = i * Math.PI / 4;
                    line3(g, "#b8c0c8", 23 - Math.cos(a) * 4, 42 - Math.sin(a) * 4, 23 + Math.cos(a) * 4,
                            42 + Math.sin(a) * 4);
                }
                ball(g, "#5c3c24", 27, 38, 1.8);
            } else if (lv == 9) {
                rod3(g, metal, true, 20, 36, 1.4, 23, 41, 1.4);
                disc3(g, metal, 24, 42, 7.5, 7.5);
                disc3(g, "#5c3c74", 24, 42, 5, 5);
                for (int i = 0; i < 4; i++) {
                    double a = i * Math.PI / 4;
                    line3(g, "#e8d080", 24 - Math.cos(a) * 4, 42 - Math.sin(a) * 4, 24 + Math.cos(a) * 4,
                            42 + Math.sin(a) * 4);
                }
                disc3(g, metal, 24, 42, 2, 2);
                ball(g, "#3c2840", 30, 36, 2);
                ball(g, "#3c2840", 31, 46, 2);
            } else {
                String[] body = {"#6c747c", "#5c6c84", "#8c4444", "#8a929c", "#c8a040", "", "#e4e0ec"};
                spinReel(g, body[lv - 4].isEmpty() ? "#8a929c" : body[lv - 4], lv >= 8 ? "#c8a040" : "#b8c0cc");
                if (lv == 10) {
                    ball(g, "#7cb8d8", 25, 42, 2);
                }
            }
        }
        line3(g, "#7c8c9c", 52, 5, 51, 22);
        pencilFloat(g, 51, 28, lv >= 8 ? "#c8a040" : "#c8503c");
        if (lv == 10) {
            glint(g, 30, 8);
        }
        g.outline(DARK);
        return g;
    }

    // ---- line spools ----

    /** A spool of line standing up, seen a little from above. */
    static void spool(CellGrid g, String flange, String line, double rx, double top, double low, boolean braid) {
        double cx = 29, ry = rx * 0.32;
        disc3(g, flange, cx, low + 2.5, rx, ry);
        disc3(g, flange, cx, low, rx, ry);
        face3(g, line, 0.55, -0.7, cx - rx * 0.76, top, cx + rx * 0.76, top, cx + rx * 0.76, low - 1,
                cx + rx * 0.3, low + ry * 0.5, cx - rx * 0.3, low + ry * 0.5, cx - rx * 0.76, low - 1);
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                if (painted(g, x, y)) {
                    double sag = Math.sqrt(Math.max(0, 1 - Math.pow((x - cx) / (rx * 0.9), 2))) * 2.5;
                    boolean groove = braid ? Math.floorMod(x + (int) (y - sag), 4) == 0
                            || Math.floorMod(x - (int) (y - sag), 4) == 0 : Math.floorMod((int) (y - sag), 3) == 0;
                    if (groove) {
                        g.put(x, y, mix(g.get(x, y), SHADOW, 0.32));
                    }
                }
            }
        }
        disc3(g, flange, cx, top + 1.5, rx, ry);
        disc3(g, flange, cx, top - 1, rx, ry);
        grit(g, 0.14, 0.1);
        disc3(g, flange, cx, top - 1, rx * 0.5, ry * 0.5);
        disc(g, "#3c2c28", cx, top - 1, rx * 0.18, ry * 0.2);
    }

    static void tail3(CellGrid g, String hex) {
        rod3(g, hex, false, bez(0.7, 0.7, 14, 34, 2, 38, 12, 46, 5, 47));
        rod3(g, "#8a929c", true, bez(0.7, 0.4, 5, 47, 1, 47, 1, 43, 4, 43));
    }

    static void winch(CellGrid g, String frame, String iron, String line, boolean woodGrain) {
        slab3(g, frame, 10, 18, 15, 18, 10, 45, 4, 45);
        slab3(g, frame, 38, 18, 43, 18, 49, 45, 43, 45);
        slab3(g, frame, 2, 43, 52, 43, 52, 49, 2, 49);
        if (woodGrain) {
            grain3(g, true);
        }
        disc3(g, frame, 12, 22, 5, 14);
        drum(g, line, 14, 39, 22, 11);
        for (int x = 14; x < 39; x += 2) {
            mark(g, SHADOW, 0.3, x, 11, x + 2, 32);
        }
        disc3(g, frame, 41, 22, 5, 14);
        if (woodGrain) {
            grain3(g, false);
        }
        rod3(g, iron, true, circle(46, 22, 7, 10, 1.1));
        for (int i = 0; i < 3; i++) {
            double a = i * Math.PI / 3 + 0.3;
            rod3(g, iron, true, 46 - Math.cos(a) * 7, 22 - Math.sin(a) * 10, 0.6, 46 + Math.cos(a) * 7,
                    22 + Math.sin(a) * 10, 0.6);
        }
        ball(g, iron, 46, 22, 2.6);
        rod3(g, "#7c5434", false, 50, 13, 2, 55, 12, 2);
        for (int x : new int[] {6, 46}) {
            ball(g, iron, x, 46, 1.4);
        }
    }

    static CellGrid cable(int lv) {
        CellGrid g = new CellGrid(W, H);
        if (lv == 1) {
            rod3(g, "#8c6440", false, 5, 25, 2.2, 53, 25, 2.2);
            grain3(g, true);
            disc3(g, "#d0bc90", 29, 25, 17, 12);
            grit(g, 0.3, 0.16);
            for (int i = -3; i < 9; i++) {
                mark(g, SHADOW, 0.3, 8 + i * 5, 12, 22 + i * 5, 39);
                mark(g, SHINE, 0.4, 9 + i * 5, 12, 23 + i * 5, 39);
                if (i % 2 == 0) {
                    mark(g, SHADOW, 0.25, 36 + i * 4, 12, 18 + i * 4, 39);
                }
            }
            rod3(g, "#d0bc90", false, bez(0.7, 0.7, 40, 33, 50, 40, 30, 40, 40, 48));
        } else if (lv <= 5 || lv == 7) {
            String[] line = {"#c8b898", "#c4d4d8", "#5c9464", "#4c8c7c", "", "#44607c"};
            String flange = lv == 2 ? "#a87848" : lv == 3 ? "#8a8c98" : lv == 7 ? "#3c3c48" : "#c0a478";
            double rx = lv == 2 ? 14 : lv == 3 ? 17 : 19;
            spool(g, flange, line[lv - 2], rx, lv == 2 ? 11 : 15, lv == 2 ? 39 : 35, lv == 7);
            if (lv == 2) {
                grit(g, 0.2, 0.1);
            }
            tail3(g, line[lv - 2]);
            if (lv == 3) {
                slab3(g, "#e8dcc0", 20, 22, 38, 22, 38, 30, 20, 30);
                grit(g, 0.12, 0.1);
                mark(g, SHADOW, 0.7, 23, 24, 34, 24);
                mark(g, SHADOW, 0.45, 23, 27, 31, 27);
            }
            if (lv == 5) {
                line3(g, "#7c5434", 45, 15, 50, 26);
                slab3(g, "#e8dcc0", 46, 26, 52, 24, 56, 38, 50, 41);
                grit(g, 0.14, 0.12);
                mark(g, SHADOW, 0.6, 49, 30, 52, 29);
                mark(g, SHADOW, 0.6, 50, 34, 53, 33);
                ball(g, "#7c5434", 49, 27, 1);
            }
        } else if (lv == 6) {
            disc3(g, "#8c6440", 27, 27, 21, 21);
            grain3(g, true);
            disc3(g, "#6c4c30", 27, 27, 17, 17);
            disc3(g, "#98443c", 27, 27, 14, 14);
            for (double r = 6; r < 14; r += 2.5) {
                for (int i = 0; i < 120; i++) {
                    double a = i * Math.PI / 60;
                    int x = (int) (27 + Math.cos(a) * r), y = (int) (27 + Math.sin(a) * r);
                    g.put(x, y, mix(g.get(x, y), SHADOW, 0.3));
                }
            }
            disc3(g, "#8c6440", 27, 27, 5, 5);
            rod3(g, "#8a929c", true, 27, 27, 1.8, 46, 12, 1.8);
            rod3(g, "#5c3c24", false, 46, 12, 2.6, 53, 12, 2.6);
            ball(g, "#8a929c", 27, 27, 2.6);
            rod3(g, "#98443c", false, bez(0.7, 0.7, 14, 36, 4, 42, 14, 48, 6, 48));
        } else if (lv == 8) {
            winch(g, "#8c6440", "#5c646c", "#5c8c84", true);
        } else if (lv == 9) {
            winch(g, "#b89040", "#c8a040", "#3c6c8c", false);
            disc3(g, "#c8a040", 14, 38, 6, 6);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4;
                ball(g, "#c8a040", 14 + Math.cos(a) * 6, 38 + Math.sin(a) * 6, 1.4);
            }
            disc(g, "#6c5020", 14, 38, 2, 2);
        } else {
            winch(g, "#b89040", "#c8a040", "#e8e4ee", false);
            String[] rainbow = {"#b8484c", "#c8803c", "#c8ac48", "#58905c", "#48709c", "#78589c"};
            for (int x = 17; x < 37; x++) {
                for (int y = 12; y < 32; y++) {
                    if (g.get(x, y) != DARK) {
                        int band = Math.floorMod((x + y / 3) / 4, 6);
                        double l = (22 - y) / 11.0 - (Math.floorMod(x + y / 2, 3) == 0 ? 0.35 : 0);
                        g.put(x, y, lit(c(rainbow[band]), l * 0.85, x, y));
                    }
                }
            }
            glint(g, 5, 8);
        }
        g.outline(DARK);
        shade(g, 29, 47.5, 24, 3);
        return g;
    }

    // ---- fish boxes ----

    /** Puts a fish in a box; one too big for the box is made smaller, and centred, so none of it is cut off. */
    static void swimIn(CellGrid g, int[][] fish, int left, int top, int x0, int x1, int y1) {
        double fit = Math.min((x1 - x0 + 1.0) / fish.length, (y1 - top + 1.0) / fish[0].length);
        if (fit < 1) {
            int wide = (int) (fish.length * fit);
            int high = (int) (fish[0].length * fit);
            int[][] small = new int[wide][high];
            for (int x = 0; x < wide; x++) {
                for (int y = 0; y < high; y++) {
                    small[x][y] = fish[(int) (x / fit)][(int) (y / fit)];
                }
            }
            fish = small;
            left = x0 + (x1 - x0 + 1 - wide) / 2;
        }
        for (int x = 0; x < fish.length; x++) {
            for (int y = 0; y < fish[0].length; y++) {
                if (fish[x][y] != 0 && left + x >= x0 && left + x <= x1 && top + y <= y1) {
                    g.put(left + x, top + y, fish[x][y]);
                }
            }
        }
    }

    static void fishUp(CellGrid g, String name, int centre, int top, int rows, boolean mirror) {
        int[][] fish = creature(name, true, mirror);
        for (int[] column : fish) {
            java.util.Arrays.fill(column, Math.min(column.length, rows), column.length, 0);
        }
        swim(g, fish, centre - fish.length / 2, top);
    }

    /** A round vessel: rim, dark inside, then the front drawn over whatever is put in. */
    static void mouth(CellGrid g, String rim, double rx, double y) {
        disc3(g, rim, 29, y, rx, rx * 0.3);
        disc(g, "#2c3844", 29, y + 1, rx - 3, rx * 0.3 - 2);
    }

    static void belly(CellGrid g, String hex, double topR, double lowR, double y0, double y1) {
        double ry = topR * 0.3;
        CellGrid m = new CellGrid(W, H);
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                double dx = x + 0.5 - 29;
                double r = topR + (lowR - topR) * Math.max(0, Math.min(1, (y - y0) / (y1 - y0)));
                double u = dx / r;
                if (Math.abs(u) <= 1) {
                    double front = y0 + ry * Math.sqrt(Math.max(0, 1 - dx * dx / (topR * topR)));
                    double base = y1 + lowR * 0.28 * Math.sqrt(Math.max(0, 1 - u * u));
                    if (y >= front && y <= base) {
                        m.put(x, y, 1);
                    }
                }
            }
        }
        int[][] layer = new int[W][H];
        for (int x = 0; x < W; x++) {
            for (int y = 0; y < H; y++) {
                if (m.get(x, y) != 0) {
                    double u = (x + 0.5 - 29) / topR;
                    int col = lit(c(hex), -u * 0.85 + 0.08, x, y);
                    layer[x][y] = m.get(x, y - 1) == 0 ? mix(col, SHINE, 0.45) : col;
                }
            }
        }
        commit(g, layer);
        last.set(layer);
    }

    static void hoop(CellGrid g, String hex, double r, double y) {
        for (int x = (int) (29 - r); x <= 29 + r; x++) {
            double u = (x + 0.5 - 29) / r;
            if (Math.abs(u) <= 1) {
                int at = (int) (y + r * 0.28 * Math.sqrt(Math.max(0, 1 - u * u)));
                for (int k = 0; k < 3; k++) {
                    if (g.get(x, at + k) != 0 && g.get(x, at + k) != DARK) {
                        g.put(x, at + k, lit(c(hex), -u * 0.8 + (k == 0 ? 0.4 : k == 2 ? -0.5 : 0), x, at + k));
                    }
                }
            }
        }
    }

    static void ice3(CellGrid g, int y, int x0, int x1) {
        for (int x = x0, i = 0; x < x1 - 5; x += 6, i++) {
            ice(g, x, y + (int) (noise(x, y) * 3), 7 + i % 2);
        }
    }

    static void cooler(CellGrid g, String hex, String lid, int x0, int x1, boolean wheels) {
        slab3(g, lid, x0 + 2, 4, x1 - 2, 4, x1, 20, x0, 20);
        slab3(g, "#e4e8ec", x0 + 5, 7, x1 - 5, 7, x1 - 4, 18, x0 + 4, 18);
        face3(g, "#dce4ec", 0.2, -0.4, x0 - 1, 22, x0 + 5, 16, x1 - 3, 16, x1 + 3, 22);
        slab3(g, "#38505c", x0 + 4, 21, x0 + 7, 18, x1 - 6, 18, x1 - 3, 21);
        ice3(g, 15, x0 + 4, x1 - 2);
        swimIn(g, creature("Salmon", false, false), 29 - 22, 7, x0 + 5, x1 - 5, 22);
        ice3(g, 19, x0 + 3, x1 - 1);
        face3(g, hex, 0.35, -0.5, x0, 24, x1, 24, x1 - 2, 45, x0 + 2, 45);
        grit(g, 0.12, 0.08);
        mark(g, SHINE, 0.7, x0 + 3, 28, x0 + 4, 41);
        slab3(g, lid, x0 - 1, 23, x1 + 1, 23, x1 + 1, 27, x0 - 1, 27);
        slab3(g, "#c8ccd4", 25, 25, 33, 25, 33, 31, 25, 31);
        rod3(g, "#5c646c", true, 28, 28, 1, 30, 28, 1);
        if (wheels) {
            for (int x : new int[] {x0 + 8, x1 - 8}) {
                ball(g, "#3c3438", x, 45, 4);
                ball(g, "#8a929c", x, 45, 1.6);
            }
            rod3(g, "#8a929c", true, x1, 30, 1.2, 56, 30, 1.2, 56, 12, 1.2);
            rod3(g, "#3c3438", false, 53, 11, 1.6, 57, 11, 1.6);
        }
    }

    static void tank(CellGrid g, String frame, boolean gold) {
        face3(g, frame, 0.4, -0.4, 4, 10, 12, 4, 56, 4, 52, 10);
        face3(g, "#6c9cb0", -0.2, -0.5, 52, 10, 56, 5, 56, 38, 52, 44);
        for (int x = 5; x < 52; x++) {
            for (int y = 10; y < 43; y++) {
                g.put(x, y, mix(c("#b8dce4"), c("#386c8c"), (y - 10) / 33.0 + ((x + y) % 2) * 0.04));
            }
        }
        line3(g, "#e8f8fc", 6, 13, 51, 13);
        for (int i = 0; i < 40; i++) {
            ball(g, new String[] {"#b8a488", "#7c6c58", "#a08070", "#c8bca0"}[i % 4], 7 + noise(i, 2) * 43,
                    39.5 + noise(i, 5) * 3, 1.6);
        }
        rod3(g, "#3c7c4c", false, bez(1.4, 0.4, 10, 39, 5, 30, 16, 26, 10, 17));
        rod3(g, "#58985c", false, bez(1.2, 0.4, 13, 39, 19, 32, 9, 28, 15, 23));
        rod3(g, "#3c7c4c", false, bez(1.4, 0.4, 47, 39, 52, 31, 40, 29, 47, 20));
        swim(g, creature("Clownfish", false, false), 29 - creature("Clownfish", false, false).length / 2, 14);
        for (int[] at : new int[][] {{9, 16}, {47, 17}, {45, 13}}) {
            g.box(at[0], at[1], 2, 2, c("#e8fbff"));
        }
        mark(g, SHINE, 0.45, 8, 15, 8, 36);
        mark(g, SHINE, 0.25, 11, 15, 11, 28);
        face3(g, frame, 0.5, -0.4, 3, 8, 53, 8, 53, 11, 3, 11);
        face3(g, frame, 0.4, -0.5, 3, 42, 53, 42, 53, 47, 3, 47);
        face3(g, frame, -0.4, -0.7, 53, 42, 57, 37, 57, 42, 53, 47);
        slab3(g, frame, 3, 8, 6, 8, 6, 47, 3, 47);
        slab3(g, frame, 50, 8, 53, 8, 53, 47, 50, 47);
        if (gold) {
            for (int x = 8; x < 50; x += 6) {
                g.put(x, 44, c("#fff4b0"));
                g.put(x + 1, 45, c("#6c5020"));
            }
            ball(g, "#a82840", 29, 44.5, 1.8);
            glint(g, 51, 5);
        }
    }

    static CellGrid fishBox(int lv) {
        CellGrid g = new CellGrid(W, H);
        if (lv == 1) {
            rod3(g, "#7c848c", true, bez(0.7, 0.7, 11, 22, 9, -4, 49, -4, 47, 22));
            mouth(g, "#9aa4ac", 19, 22);
            fishUp(g, "Sardine", 29, 5, 27, false);
            belly(g, "#9aa4ac", 19, 15, 22, 42);
            grit(g, 0.18, 0.1);
            hoop(g, "#7c848c", 17, 33);
            mark(g, SHINE, 0.7, 14, 30, 16, 42);
        } else if (lv == 2) {
            rod3(g, "#c0a470", false, bez(1.1, 1.1, 9, 23, 6, -4, 52, -4, 49, 23));
            wrap3(g, "#7c6038", 26, 3, 1, 0, 4, 2.2);
            mouth(g, "#a87848", 21, 22);
            fishUp(g, "Sardine", 23, 6, 25, false);
            fishUp(g, "Anchovy", 37, 8, 22, true);
            belly(g, "#8c6440", 21, 17, 22, 42);
            grain3(g, false);
            for (int x = 13; x < 48; x += 6) {
                mark(g, SHADOW, 0.4, x, 26, x, 48);
            }
            hoop(g, "#5c646c", 20, 27);
            hoop(g, "#5c646c", 18, 39);
        } else if (lv == 3) {
            slab3(g, "#a8845c", 12, 3, 46, 3, 50, 16, 8, 16);
            weave(g);
            mouth(g, "#b89064", 23, 24);
            fishUp(g, "Sardine", 22, 9, 24, false);
            fishUp(g, "Mackerel", 37, 7, 26, true);
            belly(g, "#b08c60", 23, 17, 24, 41);
            weave(g);
            hoop(g, "#8c6440", 22, 24);
            hoop(g, "#8c6440", 18, 39);
        } else if (lv == 4 || lv == 5) {
            face3(g, "#6c4c30", -0.3, -0.5, 6, 22, 12, 15, 54, 15, 48, 22);
            if (lv == 5) {
                ice3(g, 13, 9, 52);
            }
            swimIn(g, creature(lv == 5 ? "Salmon" : "Mackerel", false, false), 7, lv == 5 ? 7 : 8, 7, 50, 21);
            if (lv == 5) {
                ice3(g, 18, 7, 49);
            }
            face3(g, "#8c6440", -0.4, -0.7, 48, 22, 54, 15, 54, 37, 48, 46);
            for (int y = 22; y < 46; y += 8) {
                face3(g, lv == 4 ? "#b0845c" : "#9c7450", 0.15, -0.2, 5, y, 49, y, 49, y + 8, 5, y + 8);
                grain3(g, true);
                for (int x : new int[] {8, 45}) {
                    ball(g, "#8a929c", x, y + 3.5, 1.1);
                }
            }
            for (int x : new int[] {3, 47}) {
                slab3(g, "#7c5434", x, 20, x + 4, 20, x + 4, 47, x, 47);
                grain3(g, false);
            }
        } else if (lv == 6) {
            cooler(g, "#d8e0e4", "#7ca8b8", 10, 48, false);
        } else if (lv == 7) {
            cooler(g, "#44709c", "#38587c", 5, 53, false);
            rod3(g, "#c8ccd4", true, 3, 28, 1, 1.5, 33, 1, 3, 37, 1);
        } else if (lv == 8) {
            cooler(g, "#a0443c", "#7c342c", 4, 50, true);
        } else if (lv == 9) {
            tank(g, "#6c7884", false);
        } else {
            tank(g, "#b89040", true);
        }
        g.outline(DARK);
        shade(g, 29, 47.5, 27, 3.5);
        return g;
    }

    // ---- seats ----

    static void legs(CellGrid g, String hex, boolean bamboo) {
        rod3(g, hex, false, 36, 24, 2, 38, 40, 1.8);
        rod3(g, hex, false, 22, 24, 2, 20, 40, 1.8);
        rod3(g, hex, false, 18, 26, 2.8, 11, 46, 2.2);
        rod3(g, hex, false, 40, 26, 2.8, 47, 46, 2.2);
        rod3(g, hex, false, 14, 38, 1.5, 44, 38, 1.5);
        if (bamboo) {
            for (double[] k : new double[][] {{16, 32}, {13.5, 40}, {42, 32}, {44.5, 40}, {29, 38}}) {
                rod3(g, "#7c5c30", false, k[0] - 2, k[1], 0.8, k[0] + 2, k[1], 0.8);
            }
        } else {
            grain3(g, false);
        }
    }

    static void top3(CellGrid g, String hex, double y) {
        disc3(g, hex, 29, y + 4, 22, 7.5);
        grain3(g, false);
        disc3(g, hex, 29, y, 22, 7.5);
        grit(g, 0.2, 0.12);
    }

    static CellGrid seat(int lv) {
        CellGrid g = new CellGrid(W, H);
        if (lv == 1 || lv == 3) {
            legs(g, "#8c6440", false);
            top3(g, "#b08860", 20);
            if (lv == 1) {
                for (double r : new double[] {0.75, 0.5, 0.24}) {
                    for (int i = 0; i < 90; i++) {
                        double a = i * Math.PI / 45;
                        int x = (int) (29 + Math.cos(a) * 22 * r), y = (int) (20 + Math.sin(a) * 7.5 * r);
                        g.put(x, y, mix(g.get(x, y), SHADOW, noise(i, 4) > 0.3 ? 0.24 : 0));
                    }
                }
                mark(g, SHADOW, 0.4, 36, 18, 46, 21);
            } else {
                disc3(g, "#7c302c", 29, 19, 17, 5.5);
                disc3(g, "#a8443c", 29, 16, 17, 5.5);
                grit(g, 0.16, 0.16);
                for (int x = 13; x <= 45; x += 3) {
                    g.put(x, 22, c("#d0a850"));
                }
                mark(g, SHADOW, 0.35, 29, 15, 18, 20);
                mark(g, SHADOW, 0.35, 29, 15, 40, 20);
                ball(g, "#d0a850", 29, 15, 1.6);
            }
        } else if (lv == 2) {
            legs(g, "#b89858", true);
            top3(g, "#b89858", 20);
            for (int x = 10; x < 50; x += 4) {
                mark(g, SHADOW, 0.4, x, 12, x, 27);
                mark(g, SHINE, 0.35, x + 1, 12, x + 1, 27);
            }
        } else if (lv == 4) {
            belly(g, "#8c6440", 17, 17, 20, 40);
            grain3(g, false);
            for (int x = 16; x < 44; x += 5) {
                mark(g, SHADOW, 0.4, x, 24, x, 47);
            }
            hoop(g, "#5c646c", 17, 24);
            hoop(g, "#5c646c", 17, 37);
            top3(g, "#a87c54", 16);
            disc3(g, "#34506c", 29, 15, 17, 5.5);
            disc3(g, "#4c6c8c", 29, 12, 17, 5.5);
            grit(g, 0.16, 0.16);
            ball(g, "#c8a860", 29, 12, 1.4);
        } else if (lv == 5) {
            for (int i = 0; i < 7; i++) {
                double a = Math.PI * (1.02 + i * 0.16);
                ball(g, i % 2 == 0 ? "#d8a4a0" : "#e4bcb0", 29 + Math.cos(a) * 17, 21 + Math.sin(a) * 15, 6.5);
            }
            disc3(g, "#e4c0b4", 29, 18, 17, 15);
            grit(g, 0.18, 0.14);
            for (int i = -3; i <= 3; i++) {
                mark(g, SHADOW, 0.3, 29, 33, 29 + i * 7, 3);
                mark(g, SHINE, 0.4, 30, 33, 31 + i * 7, 3);
            }
            legs(g, "#b08860", false);
            disc3(g, "#d8ccb8", 29, 34, 19, 6);
            disc3(g, "#c89490", 29, 31, 19, 6);
            grit(g, 0.18, 0.14);
        } else {
            for (int s : new int[] {-1, 1}) {
                rod3(g, "#b89040", true, 29 + s * 17, 30, 2.4, 29 + s * 18, 46, 2);
                ball(g, "#b89040", 29 + s * 19, 47, 2.4);
            }
            rod3(g, "#b89040", true, 14, 30, 2.8, 14, 9, 2.8, 21, 5, 2.8, 37, 5, 2.8, 44, 9, 2.8, 44, 30, 2.8);
            slab3(g, "#8c3040", 17, 9, 23, 7, 35, 7, 41, 9, 41, 30, 17, 30);
            grit(g, 0.14, 0.14);
            for (int x = 23; x <= 35; x += 6) {
                for (int y = 13; y <= 25; y += 6) {
                    ball(g, "#b89040", x, y, 1);
                    mark(g, SHADOW, 0.3, x + 1, y + 1, x + 3, y + 3);
                }
            }
            slab3(g, "#b89040", 23, 6, 22, 1, 26, 4, 29, 0, 32, 4, 36, 1, 35, 6);
            ball(g, "#4870a0", 29, 5, 1.8);
            rod3(g, "#98403c", false, 15, 32, 4.5, 43, 32, 4.5);
            grit(g, 0.14, 0.14);
            face3(g, "#b89040", 0.4, -0.4, 10, 35, 48, 35, 47, 41, 11, 41);
            for (int x = 15; x < 46; x += 4) {
                g.put(x, 38, c("#fff4b0"));
                g.put(x + 1, 39, c("#6c5020"));
            }
            ball(g, "#a82840", 29, 38, 2);
            for (int s : new int[] {-1, 1}) {
                rod3(g, "#b89040", true, 29 + s * 18, 22, 2, 29 + s * 19, 34, 2);
                rod3(g, "#b89040", true, 29 + s * 12, 22, 2, 29 + s * 20, 22, 2.4);
                ball(g, "#c8a040", 29 + s * 21, 22, 2.8);
            }
            glint(g, 50, 7);
        }
        g.outline(DARK);
        shade(g, 29, 47.5, 23, 3.5);
        return g;
    }

    /** Off only to draw the "before" side of a comparison. */
    static boolean softLines = true;

    /** As on the fish: one dark line round the outside, lines inside a thing turn soft. Eyes stay. */
    static CellGrid soften(CellGrid g) {
        CellGrid out = new CellGrid(g.wide, g.high);
        for (int x = 0; x < g.wide; x++) {
            for (int y = 0; y < g.high; y++) {
                int col = g.get(x, y);
                out.put(x, y, col);
                if (!softLines || col != DARK || g.get(x - 1, y) == 0 || g.get(x + 1, y) == 0
                        || g.get(x, y - 1) == 0 || g.get(x, y + 1) == 0) {
                    continue;
                }
                // an eye is a crowd of dark cells, a line is not
                int crowd = 0;
                for (int i = -2; i <= 2; i++) {
                    for (int j = -2; j <= 2; j++) {
                        crowd += g.get(x + i, y + j) == DARK ? 1 : 0;
                    }
                }
                int r = 0, green = 0, b = 0, n = 0;
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        int near = g.get(x + i, y + j);
                        if (near != 0 && near != DARK) {
                            r += near >> 16 & 255;
                            green += near >> 8 & 255;
                            b += near & 255;
                            n++;
                        }
                    }
                }
                if (crowd < 8 && n > 0) {
                    out.put(x, y, mix(0xFF000000 | r / n << 16 | green / n << 8 | b / n, 0xFF241a46, 0.32));
                }
            }
        }
        return out;
    }

    static CellGrid art(int kind, int lv) {
        return soften(switch (kind) {
            case 0 -> hook(lv);
            case 1 -> rodArt(lv);
            case 2 -> cable(lv);
            case 3 -> fishBox(lv);
            default -> seat(lv);
        });
    }
}
