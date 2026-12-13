package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * How one creature looks on the board while the shears, the tweezers and the extractor work on
 * it: the dashed lines to snip, what opens under them, what is pulled out and where the sac is.
 * Everything is painted on the pixel grid of {@link FishArt}, so a dashed line covers exactly the
 * cells that open.
 */
public final class Openings {

    private static final int W = FishArt.W;
    private static final int H = FishArt.H;
    private static final int DARK = FishArt.DARK;
    private static final int INK = 0xFF1b1830;
    private static final int VENOM = 0xFF7ac84a;
    /** How much of its colour a creature full of ink or venom takes on. */
    private static final double DULL = 0.28;

    private final FishSpecies species;
    private final int skin;
    /** The lines to snip, in order; each a run of cells {x, y}. */
    private final List<List<int[]>> cuts = new ArrayList<>();
    /** Where the tweezers grab each thing this class paints, {x, y} in cells. */
    private final List<double[]> picks = new ArrayList<>();
    /** Middle of the sac in cells, or null if there is none. */
    private double[] sac;
    /** Half width and half height of the crab shell or the squid body that opens. */
    private double[] shell;

    /**
     * @param species what lies on the board
     * @param skin which look it has
     */
    public Openings(FishSpecies species, int skin) {
        this.species = species;
        this.skin = skin;
        switch (species) {
            case BLUE_CRAB -> {
                shell = new double[] {28, 20, 11.5, 6.5};
                crabLines();
            }
            case SPIDER_CRAB -> {
                shell = new double[] {28, 18.5, 7, 4.2};
                crabLines();
            }
            case LOBSTER -> {
                thirds(path(26, 17.5, 45.5, 17.5));
                picks.add(new double[] {36, 17.5});
            }
            case SHRIMP -> {
                thirds(shrimpBack());
                picks.add(new double[] {27.5, 7.5});
            }
            case SQUID -> {
                thirds(path(23, 17.5, 45.5, 17.5));
                picks.add(new double[] {39, 16.5});
                sac = new double[] {29.5, 18.5};
            }
            case CUTTLEFISH -> {
                thirds(path(20, 17.5, 45.5, 17.5));
                picks.add(new double[] {37, 17});
                sac = new double[] {23.5, 18.5};
            }
            case OCTOPUS -> {
                int eye = skin == 2 ? 10 : 9;
                for (int x : new int[] {21, 30}) {
                    cuts.add(path(x + .5, eye - .5, x + 3.5, eye - .5, x + 3.5, eye + 3.5,
                            x + .5, eye + 3.5, x + .5, eye - .5));
                }
                cuts.add(path(25.5, 14.5, 28.5, 14.5, 28.5, 18.5, 25.5, 18.5, 25.5, 14.5));
                sac = new double[] {28, 7};
            }
            case PUFFERFISH -> {
                FishArt.B art = base();
                for (double[] range : new double[][] {{232, 308}, {152, 210}, {52, 128}}) {
                    cuts.add(arc(art.bcx, art.bcy, art.brx + .6, art.bry + .6, range[0], range[1]));
                }
                sac = new double[] {art.bcx, art.bcy + 1};
            }
            case LIONFISH -> {
                cuts.add(path(17, 13.5, 21, 10.8, 26.5, 9.2));
                cuts.add(path(28, 9.2, 34, 9.8, 39.5, 12.8));
                cuts.add(path(15, 21.5, 20, 24, 28, 25.4, 33, 24.8));
            }
            case SEA_URCHIN -> {
                for (int[] range : new int[][] {{18, 24}, {25, 31}, {32, 38}}) {
                    List<int[]> line = new ArrayList<>();
                    for (int x = range[0]; x <= range[1]; x++) {
                        line.add(new int[] {x, lidY(x)});
                    }
                    cuts.add(line);
                }
            }
            case OYSTER -> {
                for (int[] range : new int[][] {{13, 22}, {23, 32}, {33, 42}}) {
                    List<int[]> line = new ArrayList<>();
                    for (int x = range[0]; x <= range[1]; x++) {
                        line.add(new int[] {x, 17});
                    }
                    cuts.add(line);
                }
            }
            case NAUTILUS -> {
                for (double[] range : new double[][] {{183, 227}, {233, 287}, {293, 357}}) {
                    cuts.add(arc(35, 16, 9.5, 8.8, range[0], range[1]));
                }
            }
            default -> { }
        }
    }

    /** @return the lines to snip, in order */
    public List<List<int[]>> cuts() {
        return cuts;
    }

    /** @return where to grab each thing painted here; empty for creatures with none */
    public List<double[]> picks() {
        return picks;
    }

    /** @return middle of the sac in cells, or null */
    public double[] sac() {
        return sac;
    }

    /** @return true if the sac shows once the creature is open, before the extractor is picked */
    public boolean sacInside() {
        return species == FishSpecies.SQUID || species == FishSpecies.CUTTLEFISH;
    }

    /**
     * The creature as it looks now.
     *
     * @param snips how many lines are snipped
     * @param pulled numbers of the things already pulled out, or in the tweezers
     * @param fill how big the sac is drawn, 0 for none and 1 for full
     * @param dull how much ink or venom still clouds its colour, 0 to 1
     * @return the picture on its pixel grid
     */
    public FishArt.B art(int snips, Set<Integer> pulled, double fill, double dull) {
        boolean open = !cuts.isEmpty() && snips >= cuts.size();
        FishArt.B b = switch (species) {
            case BLUE_CRAB, SPIDER_CRAB -> crab(snips, pulled);
            case LOBSTER -> lobster(snips, pulled);
            case SHRIMP -> shrimp(snips, pulled);
            case SQUID, CUTTLEFISH -> mantle(snips, pulled, fill);
            case OCTOPUS -> octopus(snips);
            case PUFFERFISH -> puffer(snips);
            case LIONFISH -> lionfish(snips);
            case SEA_URCHIN -> urchin(snips);
            case OYSTER -> open ? openOyster() : shutOyster(snips);
            case NAUTILUS -> nautilus(snips);
            default -> base();
        };
        int liquid = species == FishSpecies.PUFFERFISH || species == FishSpecies.JELLYFISH
                ? VENOM : INK;
        if (dull > 0) {
            for (int i = 0; i < b.px.length; i++) {
                if (b.px[i] != 0 && b.px[i] != DARK) {
                    b.px[i] = FishArt.mixc(b.px[i], liquid, DULL * dull);
                }
            }
        }
        if (fill > 0 && sac != null && !sacInside()) {
            b.ell(sac[0], sac[1], 5 * fill + 0.5, 3.6 * fill + 0.5, liquid, false);
        }
        return b;
    }

    /** @return the part that flies off whole after the last snip, or null */
    public FishArt.B lid() {
        if (species == FishSpecies.BLUE_CRAB || species == FishSpecies.SPIDER_CRAB) {
            FishArt.B lid = base();
            for (int y = 0; y < H; y++) {
                for (int x = 0; x < W; x++) {
                    if (!in(x, y, shell[0], shell[1], shell[2], shell[3])) {
                        put(lid, x, y, 0);
                    }
                }
            }
            return lid;
        }
        if (species == FishSpecies.SEA_URCHIN) {
            FishArt.B lid = thornyUrchin();
            for (int y = 0; y < H; y++) {
                for (int x = 0; x < W; x++) {
                    if (y >= lidY(x) - 1) {
                        put(lid, x, y, 0);
                    }
                }
            }
            return lid;
        }
        return null;
    }

    private FishArt.B base() {
        return FishArt.build(species.getDisplayName(), skin);
    }

    // ---------- shapes ----------

    private static void put(FishArt.B b, int x, int y, int color) {
        b.set(x, y, color, false);
    }

    private static boolean in(int x, int y, double cx, double cy, double rx, double ry) {
        double dx = (x + .5 - cx) / rx;
        double dy = (y + .5 - cy) / ry;
        return dx * dx + dy * dy <= 1;
    }

    /** Cells along a line through the points {x, y, x, y, ...}, each once. */
    private static List<int[]> path(double... p) {
        List<int[]> out = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i + 3 < p.length; i += 2) {
            int steps = 1 + (int) Math.ceil(
                    Math.max(Math.abs(p[i + 2] - p[i]), Math.abs(p[i + 3] - p[i + 1])) * 3);
            for (int s = 0; s <= steps; s++) {
                int x = (int) Math.floor(p[i] + (p[i + 2] - p[i]) * s / steps);
                int y = (int) Math.floor(p[i + 1] + (p[i + 3] - p[i + 1]) * s / steps);
                if (seen.add(y * W + x)) {
                    out.add(new int[] {x, y});
                }
            }
        }
        return out;
    }

    private static List<int[]> arc(double cx, double cy, double rx, double ry, double from,
            double to) {
        double[] p = new double[26];
        for (int i = 0; i < 13; i++) {
            double a = Math.toRadians(from + (to - from) * i / 12.0);
            p[i * 2] = cx + rx * Math.cos(a);
            p[i * 2 + 1] = cy + ry * Math.sin(a);
        }
        return path(p);
    }

    /** A rounded shape with a dark side and a glint, or 0 outside it. */
    private static int blob(int x, int y, double cx, double cy, double rx, double ry, int dark,
            int mid, int light) {
        if (!in(x, y, cx, cy, rx, ry)) {
            return 0;
        }
        if (in(x, y, cx - rx * .35, cy - ry * .4, rx * .3, ry * .3)) {
            return light;
        }
        return in(x, y, cx - rx * .15, cy - ry * .2, rx * .85, ry * .8) ? mid : dark;
    }

    private static int c(String hex) {
        return FishArt.c(hex);
    }

    private void thirds(List<int[]> line) {
        int n = line.size();
        for (int k = 0; k < 3; k++) {
            cuts.add(line.subList(n * k / 3, n * (k + 1) / 3));
        }
    }

    /**
     * Which third of an opening a cell belongs to: that of the nearest point of the dashed line.
     */
    private int third(int x, int y) {
        int best = 0;
        double far = Double.MAX_VALUE;
        for (int k = 0; k < cuts.size(); k++) {
            for (int[] cell : cuts.get(k)) {
                double distance = Math.hypot(cell[0] - x, cell[1] - y);
                if (distance < far) {
                    far = distance;
                    best = k;
                }
            }
        }
        return best;
    }

    // ---------- crabs ----------

    private void crabLines() {
        for (int k = 0; k < 4; k++) {
            cuts.add(arc(shell[0], shell[1], shell[2], shell[3], -133 + 90 * k, -47 + 90 * k));
        }
        picks.add(new double[] {shell[0] - shell[2] * .6, shell[1]});
        picks.add(new double[] {shell[0] + shell[2] * .6, shell[1]});
    }

    /** A short opening along a line: dark lips and two tones of flesh. */
    private static void slit(FishArt.B b, List<int[]> line, int light, int shade) {
        for (int i = 0; i < line.size(); i++) {
            int[] p = line.get(i);
            int[] next = line.get(Math.min(line.size() - 1, i + 1));
            int[] last = line.get(Math.max(0, i - 1));
            boolean level = Math.abs(next[0] - last[0]) >= Math.abs(next[1] - last[1]);
            boolean end = i == 0 || i == line.size() - 1;
            int dx = level ? 0 : 1;
            int dy = level ? 1 : 0;
            put(b, p[0], p[1], end ? DARK : light);
            if (!end) {
                put(b, p[0] + dx, p[1] + dy, shade);
                put(b, p[0] - dx, p[1] - dy, DARK);
                put(b, p[0] + 2 * dx, p[1] + 2 * dy, DARK);
            }
        }
    }

    private FishArt.B crab(int snips, Set<Integer> pulled) {
        FishArt.B b = base();
        if (snips < 4) {
            for (int k = 0; k < snips; k++) {
                slit(b, cuts.get(k), c("#fdf1e2"), c("#e8bfa0"));
            }
            return b;
        }
        double cx = shell[0];
        double cy = shell[1];
        double rx = shell[2];
        double ry = shell[3];
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                if (!in(x, y, cx, cy, rx + .6, ry + .6)) {
                    continue;
                }
                if (!in(x, y, cx, cy, rx - .4, ry - .4)) {
                    put(b, x, y, DARK);
                    continue;
                }
                double dx = x + .5 - cx;
                double dy = y + .5 - cy;
                int color;
                if (!in(x, y, cx, cy, rx - 1.4, ry - 1.4)) {
                    color = dy < 0 ? c("#fff6ea") : c("#e8c8ae");
                } else if (pulled.contains(dx < 0 ? 0 : 1)) {
                    color = c("#fff6ea");
                } else {
                    // Gills lie in slanted leaves.
                    int leaf = (int) Math.floor((dy + ry - Math.abs(dx) * 0.55) / 2.0);
                    color = Math.floorMod(leaf, 2) == 0 ? c("#f3e9ee")
                            : dy > ry * .3 ? c("#a8909e") : c("#c9b4c0");
                }
                int fat = blob(x, y, cx, cy, 3.1, ry * .72, c("#c86c14"), c("#f4a22c"),
                        c("#ffe07a"));
                if (fat != 0) {
                    color = fat;
                } else if (in(x, y, cx, cy, 4.2, ry * .9)) {
                    color = c("#fff6ea");
                }
                put(b, x, y, color);
            }
        }
        return b;
    }

    // ---------- things cut open along the back ----------

    private FishArt.B lobster(int snips, Set<Integer> pulled) {
        FishArt.B b = base();
        for (int y = 0; y < H; y++) {
            for (int x = 26; x <= 45; x++) {
                int half = x < 28 || x > 43 ? 1 : x > 39 ? 2 : 3;
                int d = y - 17;
                if (Math.abs(d) > half || b.get(x, y) == 0 || third(x, y) >= snips) {
                    continue;
                }
                int color;
                if (Math.abs(d) == half) {
                    color = c("#6a1c14");
                } else if (d == 0 && !pulled.contains(0)) {
                    color = c("#5e3640");
                } else if ((x - 26) % 4 == 3) {
                    color = c("#eeb49c");
                } else {
                    color = d <= 0 ? c("#fff7f0") : c("#fbdac8");
                }
                put(b, x, y, color);
            }
        }
        return b;
    }

    private static List<int[]> shrimpBack() {
        return path(18, 10.5, 22, 8, 27, 7, 32.5, 9, 36.5, 13, 38.5, 18, 38, 23);
    }

    private FishArt.B shrimp(int snips, Set<Integer> pulled) {
        FishArt.B b = base();
        List<int[]> back = shrimpBack();
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                double far = Double.MAX_VALUE;
                int at = 0;
                for (int i = 0; i < back.size(); i++) {
                    double distance = Math.hypot(back.get(i)[0] - x, back.get(i)[1] - y);
                    if (distance < far) {
                        far = distance;
                        at = i;
                    }
                }
                if (far > 2.3 || at == 0 && far > 0.5 || b.get(x, y) == 0 || third(x, y) >= snips) {
                    continue;
                }
                int color;
                if (far > 1.4) {
                    color = c("#a8442c");
                } else if (far < 0.5 && !pulled.contains(0)) {
                    color = c("#6a4048");
                } else {
                    color = at % 9 > 6 ? c("#f6c8b4") : c("#fff4ec");
                }
                put(b, x, y, color);
            }
        }
        return b;
    }

    /** Squid and cuttlefish: the body opens on the ink sac and the pen or bone. */
    private FishArt.B mantle(int snips, Set<Integer> pulled, double fill) {
        boolean squid = species == FishSpecies.SQUID;
        FishArt.B b = base();
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int color = squid ? squidInside(x, y, pulled, fill)
                        : cuttleInside(x, y, pulled, fill);
                if (color != 0 && b.get(x, y) != 0 && third(x, y) < snips) {
                    put(b, x, y, color);
                }
            }
        }
        return b;
    }

    private static int inkSac(int x, int y, int cx, int cy, double fill) {
        if (fill <= 0) {
            return 0;
        }
        if (x == cx - 1 && y == cy - 1) {
            return c("#8a80c0");
        }
        if (in(x, y, cx, cy, 3 * fill, 2.4 * fill)
                || in(x, y, cx + 2.5 * fill, cy - 1, 2 * fill, 1.4 * fill)) {
            return y > cy ? c("#161028") : c("#2c2250");
        }
        return 0;
    }

    private static int squidInside(int x, int y, Set<Integer> pulled, double fill) {
        if (!in(x, y, 34, 17, 12.5, 5.4)) {
            return 0;
        }
        if (!in(x, y, 34, 17, 11.2, 4)) {
            return flap(x, y, 17, c("#fbd8e2"), c("#c4748e"));
        }
        int ink = inkSac(x, y, 29, 18, fill);
        if (ink != 0) {
            return ink;
        }
        if (!pulled.contains(0)) {
            // The clear pen.
            if (y == 16 && x > 25) {
                return x % 4 == 0 ? c("#ffffff") : c("#bfe0ee");
            }
            if (y == 17 && x > 33 && x < 44) {
                return c("#8fb8d0");
            }
        }
        return flesh(x, y, 17, c("#d9a0b4"), c("#f0c8d6"), c("#fce6ee"));
    }

    private static int cuttleInside(int x, int y, Set<Integer> pulled, double fill) {
        if (!in(x, y, 32, 17, 13.5, 7)) {
            return 0;
        }
        if (!in(x, y, 32, 17, 12.2, 5.6)) {
            return flap(x, y, 17, c("#ecd4f2"), c("#8a64a0"));
        }
        int ink = inkSac(x, y, 23, 18, fill);
        if (ink != 0) {
            return ink;
        }
        int bone = pulled.contains(0) ? 0
                : blob(x, y, 35.5, 17, 8, 3.6, c("#d8c8b0"), c("#f6ecd8"), c("#ffffff"));
        if (bone != 0) {
            return y == 17 && x % 3 != 0 ? c("#d8c8b0") : bone;
        }
        return flesh(x, y, 17, c("#c8a0d4"), c("#e2c8ea"), c("#f6e8fa"));
    }

    /** The edge of the slit: the upper lip is folded back to the light, the lower one in shade. */
    private static int flap(int x, int y, int middle, int lit, int shade) {
        return y < middle ? (x + y) % 5 == 0 ? shade : lit : shade;
    }

    /** The inside of an opened body: a hollow, shaded under the upper lip, with muscle lines. */
    private static int flesh(int x, int y, int middle, int deep, int mid, int light) {
        if (y <= middle - 3 || y == middle - 2 && x % 2 == 0) {
            return deep;
        }
        if ((x + 2 * Math.abs(y - middle)) % 6 == 0) {
            return deep;
        }
        return y >= middle + 1 ? light : mid;
    }

    /** Eyes close into a smile and the beak comes away. */
    private FishArt.B octopus(int snips) {
        FishArt.B b = base();
        int eye = skin == 2 ? 10 : 9;
        for (int y = 15; y < 18; y++) {
            for (int x = 26; x < 28; x++) {
                put(b, x, y, snips >= 3 ? b.main : y == 15 ? c("#7a4a30") : c("#2a1a14"));
            }
        }
        for (int k = 0; k < Math.min(snips, 2); k++) {
            int x0 = k == 0 ? 22 : 31;
            // Skin from between the eyes, row by row, so the shading carries over.
            for (int y = eye - 2; y < eye + 5; y++) {
                for (int x = x0 - 2; x < x0 + 5; x++) {
                    if (b.get(x, y) != 0) {
                        put(b, x, y, b.get(27, y));
                    }
                }
            }
            b.happy(x0, eye + 1);
            int cheek = k == 0 ? x0 - 2 : x0 + 3;
            b.blush(cheek, eye + 3).blush(cheek + 1, eye + 3);
        }
        if (snips >= 3) {
            put(b, 25, 16, DARK);
            put(b, 26, 17, DARK);
            put(b, 27, 17, DARK);
            put(b, 28, 16, DARK);
        }
        return b;
    }

    // ---------- spines ----------

    /** A tapered thorn: wide dull root, bright tip; the picture's own outline frames it. */
    private static void thorn(FishArt.B b, double x, double y, double dx, double dy, int length,
            int root, int mid, int tip) {
        for (int t = 0; t < length; t++) {
            int color = t == length - 1 ? tip : t < length / 2 ? root : mid;
            put(b, (int) Math.floor(x + dx * t), (int) Math.floor(y + dy * t), color);
            if (t == 0) {
                put(b, (int) Math.floor(x - dy), (int) Math.floor(y + dx), root);
            }
        }
    }

    private FishArt.B puffer(int snips) {
        FishArt.B b = base();
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < b.bcx + b.brx - 1; x++) {
                if (!b.isBody(x, y) && !in(x, y, b.bcx, b.bcy, b.brx, b.bry)) {
                    put(b, x, y, 0);
                }
            }
        }
        double[][] groups = {{232, 308}, {152, 210}, {52, 128}};
        int root = FishArt.mixc(b.accent, DARK, 0.1);
        int mid = FishArt.mixc(b.accent, FishArt.WHITE, 0.4);
        int tip = FishArt.mixc(b.accent, FishArt.WHITE, 0.85);
        for (int k = 0; k < groups.length; k++) {
            for (int i = 0; i < 4; i++) {
                double a = Math.toRadians(groups[k][0] + (groups[k][1] - groups[k][0]) * i / 3.0);
                if (k < snips) {
                    // A little stump is left.
                    put(b, (int) Math.floor(b.bcx + (b.brx - 1) * Math.cos(a)),
                            (int) Math.floor(b.bcy + (b.bry - 1) * Math.sin(a)), root);
                } else {
                    thorn(b, b.bcx + (b.brx + .4) * Math.cos(a), b.bcy + (b.bry + .4) * Math.sin(a),
                            Math.cos(a), Math.sin(a), 5, root, mid, tip);
                }
            }
        }
        return b;
    }

    private FishArt.B lionfish(int snips) {
        FishArt.B b = base();
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < 45; x++) {
                if (!b.isBody(x, y) && (y < 11 || y > 23)) {
                    put(b, x, y, 0);
                }
            }
        }
        int dark = FishArt.mixc(b.accent, DARK, 0.1);
        int pale = FishArt.mixc(b.accent, FishArt.WHITE, 0.65);
        // Two sets of banded spines on the back, one under the belly.
        for (int k = snips; k < 2; k++) {
            for (int i = 0; i < 3; i++) {
                double x0 = (k == 0 ? 18 : 29) + i * 4;
                double lean = (k == 0 ? -0.55 : 0.25) + i * 0.12;
                int length = 8 + (k == 0 ? i : 2 - i);
                for (int t = 0; t < length; t++) {
                    int x = (int) Math.floor(x0 + lean * t);
                    int y = (int) Math.floor((k == 0 && i == 0 ? 11 : 9.5) - t);
                    if (y >= 0 && !b.isBody(x, y)) {
                        put(b, x, y, t == length - 1 ? FishArt.WHITE
                                : (t / 3) % 2 == 0 ? dark : pale);
                    }
                }
            }
        }
        for (int i = 0; snips < 3 && i < 4; i++) {
            for (int t = 0; t < 7; t++) {
                int x = (int) Math.floor(17 + i * 5 - t * 0.6);
                int y = 24 + t;
                if (!b.isBody(x, y) && y < H - 1) {
                    put(b, x, y, t == 6 ? FishArt.WHITE : (t / 3) % 2 == 0 ? dark : pale);
                }
            }
        }
        return b;
    }

    // ---------- shells ----------

    private static int lidY(int x) {
        double d = (x + .5 - 28) / 11;
        return (int) Math.round(18 + 2.2 * d * d);
    }

    private FishArt.B thornyUrchin() {
        FishArt.B colors = base();
        int main = colors.main;
        int deep = colors.accent;
        FishArt.B b = new FishArt.B("#000000", null, "#000000");
        for (int i = 0; i < 17; i++) {
            double a = Math.toRadians(150 + i * 15.0);
            thorn(b, 28 + 9 * Math.cos(a), 22 + 7.5 * Math.sin(a), Math.cos(a), Math.sin(a),
                    i % 2 == 0 ? 8 : 6, deep, FishArt.mixc(main, FishArt.WHITE, 0.1),
                    FishArt.mixc(main, FishArt.WHITE, 0.6));
        }
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int color = blob(x, y, 28, 23, 11, 9, FishArt.mixc(main, DARK, 0.25), main,
                        FishArt.mixc(main, FishArt.WHITE, 0.25));
                if (color != 0) {
                    b.set(x, y, color, true);
                }
            }
        }
        b.spots(FishArt.mixc(main, FishArt.WHITE, 0.45), 22, 24, 26, 27, 31, 25, 35, 22, 24, 29,
                33, 28, 20, 21);
        // The red one has a face.
        if (skin == 1) {
            b.eye(22, 23, 2);
            b.eye(30, 23, 2);
        }
        return b;
    }

    private FishArt.B urchin(int snips) {
        FishArt.B b = thornyUrchin();
        if (snips < 3) {
            for (int k = 0; k < snips; k++) {
                for (int[] p : cuts.get(k)) {
                    put(b, p[0], p[1] - 1, DARK);
                    put(b, p[0], p[1], c("#ffa422"));
                    put(b, p[0], p[1] + 1, DARK);
                }
            }
            return b;
        }
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                if (y < lidY(x) - 1) {
                    put(b, x, y, 0);
                }
            }
        }
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                if (in(x, y, 28, 20.5, 11, 5.5)) {
                    put(b, x, y, !in(x, y, 28, 20.5, 9.8, 4.4) ? c("#e8d4f4") : c("#3a0f26"));
                }
            }
        }
        // Five tongues of golden roe, the part that is eaten.
        for (int k = 0; k < 5; k++) {
            double a = Math.toRadians(-90 + 72 * k);
            for (int y = 0; y < H; y++) {
                for (int x = 0; x < W; x++) {
                    int color = blob(x, y, 28 + 5.2 * Math.cos(a), 20.6 + 2.4 * Math.sin(a), 3.1,
                            1.7, c("#d86c0c"), c("#ffa422"), c("#ffe084"));
                    if (color != 0) {
                        b.set(x, y, color, true);
                    }
                }
            }
        }
        return b;
    }

    private FishArt.B shutOyster(int snips) {
        FishArt.B b = base();
        if (snips == 0) {
            return b;
        }
        // The lid lifts along what has been cut, widest in the middle, pink flesh at the lip.
        int from = cuts.get(0).get(0)[0];
        List<int[]> last = cuts.get(snips - 1);
        int to = last.get(last.size() - 1)[0];
        for (int x = from; x <= to; x++) {
            int lift = 1 + (int) Math.round(2.4 * Math.sin(Math.PI * (x - from + 0.5) / (to - from + 1)));
            put(b, x, 19 - lift, DARK);
            for (int y = 20 - lift; y <= 19; y++) {
                put(b, x, y, c(y == 20 - lift ? "#f8eee8" : "#4a2c3c"));
            }
            put(b, x, 20, c(x % 3 == 0 ? "#c8788c" : "#f0a8b8"));
        }
        return b;
    }

    /** The lid stands open behind, mother-of-pearl inside, with the meat and a pearl below. */
    private FishArt.B openOyster() {
        FishArt.B colors = base();
        int shellColor = colors.main;
        int shade = colors.accent;
        FishArt.B b = new FishArt.B("#000000", null, "#000000");
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                if (in(x, y, 28, 13, 15, 8) && y < 18) {
                    put(b, x, y, !in(x, y, 28, 13.4, 13.5, 6.8) ? shellColor
                            : in(x, y, 24, 11, 7, 2.5) ? c("#fdf8f4")
                            : in(x, y, 28, 15, 11, 3.4) ? c("#e4d8ec") : c("#f2eae6"));
                }
                if (in(x, y, 28, 20, 17, 10) && y >= 17) {
                    put(b, x, y, y > 25 ? shade : (x / 3 + y) % 3 == 0
                            ? FishArt.mixc(shellColor, shade, 0.5) : shellColor);
                }
                if (in(x, y, 28, 20, 14.5, 5)) {
                    boolean frill = !in(x, y, 28, 20, 12.5, 3.8);
                    b.set(x, y, frill ? x % 3 == 0 ? c("#8a6a78") : c("#c8a0a8")
                            : y < 20 ? c("#fbe0d4") : c("#efc0b4"), true);
                }
            }
        }
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int pearl = blob(x, y, 31, 19, 4, 4, c("#c4bcd8"), c("#f4f0ea"), FishArt.WHITE);
                if (pearl != 0) {
                    put(b, x, y, pearl);
                }
            }
        }
        return b;
    }

    /** Wedge by wedge the shell opens on the chambers inside: a spiral and its walls. */
    private FishArt.B nautilus(int snips) {
        FishArt.B b = base();
        Set<Integer> walls = new HashSet<>();
        for (double t = 0; t < Math.PI * 4; t += 0.04) {
            double r = 1.1 * Math.exp(0.16 * t);
            walls.add((int) Math.floor(16 + r * Math.sin(t)) * W
                    + (int) Math.floor(35 + r * Math.cos(t)));
        }
        for (int k = 0; k < 7; k++) {
            double t = Math.PI * 2.2 + k * 0.9;
            double r = 1.1 * Math.exp(0.16 * t);
            for (int[] q : path(35 + r * Math.cos(t), 16 + r * Math.sin(t),
                    35 + r * 1.35 * Math.cos(t + 0.15), 16 + r * 1.35 * Math.sin(t + 0.15),
                    35 + r * 1.75 * Math.cos(t - 0.05), 16 + r * 1.75 * Math.sin(t - 0.05))) {
                walls.add(q[1] * W + q[0]);
            }
        }
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                if (!in(x, y, 35, 16, 9.8, 9.1) || !b.isBody(x, y)) {
                    continue;
                }
                double angle = Math.atan2(y + .5 - 16, x + .5 - 35);
                double degrees = (Math.toDegrees(angle) + 360) % 360;
                // The half under the spiral comes open with the last wedge.
                int wedge = degrees >= 180 && degrees < 230 ? 0
                        : degrees >= 230 && degrees < 290 ? 1 : degrees >= 290 ? 2
                        : snips >= 3 ? 0 : 3;
                if (wedge >= snips) {
                    continue;
                }
                double r = Math.hypot(x + .5 - 35, y + .5 - 16);
                int color = r > 8.4 ? DARK : r > 5 ? c("#fdf4e8")
                        : r > 2.5 ? c("#f8e2d4") : c("#eec4b0");
                if (r <= 8.4 && walls.contains(y * W + x)) {
                    color = FishArt.mixc(b.accent, DARK, 0.1);
                }
                put(b, x, y, color);
            }
        }
        return b;
    }

}
