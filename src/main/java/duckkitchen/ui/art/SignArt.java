package duckkitchen.ui.art;

import static duckkitchen.ui.art.CellGrid.argb;
import static duckkitchen.ui.art.CellGrid.mix;

import java.util.function.Consumer;

/** Signs and cards in the restaurant's own wood and cloth, shaded like the fish. */
public final class SignArt {

    /** How a piece takes the light. */
    private enum Look { ROUND, WALL, ROOF, DECK, CLOTH, FLAT }

    private static final int INK = 0xFF1d1420, SHADE = 0xFF241a46, SHINE = 0xFFfff6d6;

    private SignArt() {
    }

    private static int c(String hex) {
        return argb(hex);
    }

    /** One thing with its own outline, laid over what is there. */
    private static void piece(CellGrid under, Consumer<CellGrid> paint) {
        CellGrid m = new CellGrid(under.wide, under.high);
        paint.accept(m);
        m.outline(INK);
        for (int y = 0; y < under.high; y++) {
            for (int x = 0; x < under.wide; x++) {
                if (m.get(x, y) != 0) {
                    under.put(x, y, m.get(x, y));
                }
            }
        }
    }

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

    /**
     * The shop's card: a sign hung on two ropes with a brass name plate, a pinned note, a chalk strip
     * like the ones on the cabinet and brass studs for the levels. Cells of three, 78 by 86.
     *
     * @param level the player's level, from 1
     * @param most the highest level
     * @return the card without its words
     */
    public static CellGrid shopCard() {
        CellGrid g = new CellGrid(90, 92);
        for (int x : new int[] {21, 67}) {
            piece(g, m -> {
                for (int y = 0; y < 12; y++) {
                    m.box(x, y, 2, 1, c(y % 4 < 2 ? "#e4cc94" : "#b89458"));
                }
            });
        }
        piece(g, m -> part(m, "#8c5c3c", Look.DECK, s -> s.round(2, 9, 86, 81, 5, 1)));
        piece(g, m -> part(m, "#fbeccb", Look.FLAT, s -> s.round(4, 23, 82, 47, 2, 1)));
        // the pins that hold the note
        for (int x : new int[] {7, 82}) {
            piece(g, m -> part(m, "#e8685c", Look.ROUND, s -> s.oval(x + 0.5, 67.5, 2, 2, 1)));
        }
        piece(g, m -> part(m, "#c89c58", Look.ROUND, s -> s.round(12, 5, 66, 14, 3, 1)));
        piece(g, m -> part(m, "#2c403a", Look.FLAT, s -> s.round(4, 72, 82, 15, 2, 1)));
        return g;
    }
}
