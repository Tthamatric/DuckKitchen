package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.prep.PrepStep;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.image.PixelReader;

/**
 * One creature split into the meat and the parts that are cut away. Works on the pixel grid of
 * {@link FishArt}: part 0 is kept, parts 1 and up come off.
 */
public final class FishParts {

    /** The room the creature may fill in the middle of the cutting board. */
    private static final double ROOM_W = 700;
    private static final double ROOM_H = 360;
    private static final double MIDDLE_X = 500;
    private static final double MIDDLE_Y = 285;

    private static final int FLESH = 0xFFf7cdbd;
    private static final int DULL = 0xFF8c8278;
    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    /** True where a pixel belongs to a part. */
    private interface Cut {
        boolean has(int x, int y, boolean body);
    }

    private static final Map<String, Image> PREPARED = new HashMap<>();

    private final FishArt.B art;
    private final int[] ids = new int[FishArt.W * FishArt.H];
    private final int parts;
    /** Where the picture is drawn on the board: zoomed so the creature itself fills it. */
    public final double left;
    /** Top edge of the part. */
    public final double top;
    /** Size of one pixel of the picture on the board. */
    public final double cell;
    /** Width of the part. */
    public final double width;
    /** Height of the part. */
    public final double height;

    /**
     * @param species what lies on the board
     * @param art how it looks now
     * @param bounds what has to fit on the board, from {@link #bounds}; the same for every look
     *     of one creature, so it does not jump about when it is opened
     */
    public FishParts(FishSpecies species, FishArt.B art, int[] bounds) {
        this.art = art;
        List<Cut> cuts = cuts(species, art);
        parts = cuts.size();
        for (int y = 0; y < FishArt.H; y++) {
            for (int x = 0; x < FishArt.W; x++) {
                int at = y * FishArt.W + x;
                ids[at] = -1;
                if (art.px[at] != 0) {
                    ids[at] = 0;
                    for (int i = 0; i < cuts.size(); i++) {
                        if (cuts.get(i).has(x, y, art.body[at])) {
                            ids[at] = i + 1;
                            break;
                        }
                    }
                }
            }
        }
        int minX = bounds[0];
        int maxX = bounds[1];
        int minY = bounds[2];
        int maxY = bounds[3];
        // One pixel of margin each side, so the cut lines can stick out past the creature.
        cell = Math.min(ROOM_W / (maxX - minX + 4), ROOM_H / (maxY - minY + 4));
        left = MIDDLE_X - (minX + maxX + 1) / 2.0 * cell;
        top = MIDDLE_Y - (minY + maxY + 1) / 2.0 * cell;
        width = FishArt.W * cell;
        height = FishArt.H * cell;
    }

    /** @return the creature as it leaves the prep board: cut, cleaned and trimmed */
    public static Image prepared(FishSpecies species, int skin) {
        return PREPARED.computeIfAbsent(species.name() + skin, key -> {
            Openings opening = new Openings(species, skin);
            Set<Integer> pulled = new HashSet<>();
            for (int i = 0; i < opening.picks().size(); i++) {
                pulled.add(i);
            }
            FishArt.B done = opening.art(opening.cuts().size(), pulled, 0, 0);
            FishParts whole = new FishParts(species, done, bounds(done));
            Set<Integer> gone = new HashSet<>();
            if (PrepStep.stepsFor(species).contains(PrepStep.TRIM)) {
                for (int part = 1; part <= whole.parts(); part++) {
                    gone.add(part);
                }
            }
            return trimmed(whole.rest(gone, false));
        });
    }

    /** @return the picture without the empty space around it, so it can be shown as large as fits */
    private static Image trimmed(Image picture) {
        int left = (int) picture.getWidth();
        int top = (int) picture.getHeight();
        int right = 0;
        int bottom = 0;
        PixelReader pixels = picture.getPixelReader();
        for (int y = 0; y < picture.getHeight(); y++) {
            for (int x = 0; x < picture.getWidth(); x++) {
                if (pixels.getArgb(x, y) >>> 24 != 0) {
                    left = Math.min(left, x);
                    right = Math.max(right, x + 1);
                    top = Math.min(top, y);
                    bottom = Math.max(bottom, y + 1);
                }
            }
        }
        return new WritableImage(pixels, left, top, right - left, bottom - top);
    }

    /** @return {left, right, top, bottom} pixel that any of these pictures reaches */
    public static int[] bounds(FishArt.B... pictures) {
        int[] found = {FishArt.W, 0, FishArt.H, 0};
        for (FishArt.B picture : pictures) {
            for (int i = 0; i < picture.px.length; i++) {
                if (picture.px[i] != 0) {
                    found[0] = Math.min(found[0], i % FishArt.W);
                    found[1] = Math.max(found[1], i % FishArt.W);
                    found[2] = Math.min(found[2], i / FishArt.W);
                    found[3] = Math.max(found[3], i / FishArt.W);
                }
            }
        }
        return found;
    }

    /**
     * @param changed true to take recoloured pixels too, false for only those that are gone
     * @return what is in the first picture and no longer in the second, or null if nothing
     */
    public static Image taken(FishArt.B before, FishArt.B after, boolean changed) {
        int[] out = new int[before.px.length];
        boolean any = false;
        for (int i = 0; i < out.length; i++) {
            if (before.px[i] != 0
                    && (after.px[i] == 0 || changed && after.px[i] != before.px[i])) {
                out[i] = before.px[i];
                any = true;
            }
        }
        return any ? image(out) : null;
    }

    private static Cut left(double edge) {
        return (x, y, body) -> x < edge;
    }

    private static Cut right(double edge) {
        return (x, y, body) -> x >= edge;
    }

    private static Cut area(int x0, int y0, int x1, int y1) {
        return (x, y, body) -> x >= x0 && x <= x1 && y >= y0 && y <= y1;
    }

    /** Head, tail, top fin and bottom fin of an ordinary side-on fish. */
    private static List<Cut> fish(FishArt.B art) {
        double tail = Math.round(art.bcx + art.brx - 1);
        return List.of(left(art.bcx - art.brx * 0.5), right(tail),
                (x, y, body) -> !body && y < art.bcy - art.bry * 0.5,
                (x, y, body) -> !body && y > art.bcy + art.bry * 0.5);
    }

    private static List<Cut> cuts(FishSpecies species, FishArt.B art) {
        return switch (species) {
            case ANCHOVY, SARDINE, CLOWNFISH, SALMON, MACKEREL, SEA_BASS, BARRACUDA, NEEDLEFISH,
                    TUNA, SWORDFISH, GROUPER, COBIA, FLOUNDER, TRIGGERFISH -> fish(art);
            // The spines are the shears' job.
            case PUFFERFISH -> fish(art).subList(0, 2);
            case EEL -> List.of(left(14), right(45));
            case SUNFISH -> List.of(left(17), (x, y, body) -> !body && y < 17 && x >= 26,
                    (x, y, body) -> !body && y >= 17 && x >= 31, right(41));
            case MANTA_RAY -> List.of(left(12), right(46));
            case ANGLERFISH -> List.of((x, y, body) -> y < 9 || x < 15 && y < 13, left(26),
                    right(41));
            case SEAHORSE -> List.of(area(0, 0, 55, 2), left(15), area(30, 10, 55, 22));
            case JELLYFISH -> List.of((x, y, body) -> y >= 15);
            // Shelled and soft creatures are opened with the shears instead.
            case SQUID, CUTTLEFISH, OCTOPUS, OYSTER, SHRIMP, SEA_URCHIN, BLUE_CRAB,
                    SPIDER_CRAB -> List.of();
            // The spines are the shears' job.
            case LIONFISH -> List.of(left(18), right(42));
            case NAUTILUS -> List.of(area(0, 15, 15, 33));
            case LOBSTER -> List.of(area(17, 0, 30, 11), area(17, 23, 30, 33), right(48));
        };
    }

    private int id(int x, int y) {
        return x < 0 || y < 0 || x >= FishArt.W || y >= FishArt.H ? -1 : ids[y * FishArt.W + x];
    }

    /** @return how many parts can come off, numbered from 1 */
    public int parts() {
        return parts;
    }

    /**
     * The edges where a part joins what stays, as short strokes {x1, y1, x2, y2} on the board.
     * A part that does not touch the meat is given its whole outline, so it can still be cut.
     */
    List<double[]> edges(int part) {
        List<double[]> edges = new ArrayList<>();
        for (int reach = 1; reach <= 2 && edges.isEmpty(); reach++) {
            collect(part, reach, 0, edges);
        }
        if (edges.isEmpty()) {
            collect(part, 1, -1, edges);
        }
        return edges;
    }

    private void collect(int part, int reach, int other, List<double[]> edges) {
        for (int y = 0; y < FishArt.H; y++) {
            for (int x = 0; x < FishArt.W; x++) {
                for (int[] side : SIDES) {
                    if (id(x, y) == part && id(x + side[0] * reach, y + side[1] * reach) == other) {
                        double atX = left + (x + Math.max(0, side[0])) * cell;
                        double atY = top + (y + Math.max(0, side[1])) * cell;
                        edges.add(side[0] != 0
                                ? new double[] {atX, atY, atX, atY + cell}
                                : new double[] {atX, atY, atX + cell, atY});
                    }
                }
            }
        }
    }

    /**
     * The line the knife follows to take a part off: straight, upright or level, along the joint
     * and sticking out a little at both ends.
     *
     * @param part a part number
     * @return {x1, y1, x2, y2} on the board, or null if the part has no pixels
     */
    public double[] line(int part) {
        List<double[]> edges = edges(part);
        if (edges.isEmpty()) {
            return null;
        }
        boolean upright = edges.stream().filter(e -> e[0] == e[2]).count() * 2 >= edges.size();
        double across = edges.stream().filter(e -> (e[0] == e[2]) == upright)
                .mapToDouble(e -> upright ? e[0] : e[1]).average().orElse(0);
        double from = edges.stream().mapToDouble(e -> upright ? e[1] : e[0]).min().orElse(0)
                - 1.5 * cell;
        double to = edges.stream().mapToDouble(e -> upright ? e[3] : e[2]).max().orElse(0)
                + 1.5 * cell;
        return upright
                ? new double[] {across, from, across, to}
                : new double[] {from, across, to, across};
    }

    /** @return the middle of a part on the board, {x, y} */
    public double[] middle(int part) {
        double sumX = 0;
        double sumY = 0;
        int count = 0;
        for (int i = 0; i < ids.length; i++) {
            if (ids[i] == part) {
                sumX += i % FishArt.W + 0.5;
                sumY += i / FishArt.W + 0.5;
                count++;
            }
        }
        return new double[] {left + sumX / Math.max(1, count) * cell,
            top + sumY / Math.max(1, count) * cell};
    }

    /**
     * @param gone parts already cut off
     * @param marked true to dull the parts still to be cut
     * @return the creature as it lies on the board, with flesh showing where it was cut
     */
    public Image rest(Set<Integer> gone, boolean marked) {
        int[] out = new int[ids.length];
        for (int y = 0; y < FishArt.H; y++) {
            for (int x = 0; x < FishArt.W; x++) {
                int part = id(x, y);
                if (part < 0 || gone.contains(part)) {
                    continue;
                }
                int color = art.px[y * FishArt.W + x];
                if (marked && part > 0) {
                    color = blend(color, DULL);
                }
                for (int[] side : SIDES) {
                    if (gone.contains(id(x + side[0], y + side[1]))) {
                        color = FLESH;
                    }
                }
                out[y * FishArt.W + x] = color;
            }
        }
        return image(out);
    }

    /** @return one part on its own, drawn on a canvas the size of the whole creature */
    public Image piece(int part) {
        int[] out = new int[ids.length];
        for (int y = 0; y < FishArt.H; y++) {
            for (int x = 0; x < FishArt.W; x++) {
                if (id(x, y) != part) {
                    continue;
                }
                int color = art.px[y * FishArt.W + x];
                for (int[] side : SIDES) {
                    int next = id(x + side[0], y + side[1]);
                    if (next >= 0 && next != part) {
                        color = FLESH;
                    }
                }
                out[y * FishArt.W + x] = color;
            }
        }
        return image(out);
    }

    /** @return true where the meat that stays has a body pixel under this point of the board */
    public boolean isMeat(double x, double y) {
        return isMeatCell((int) Math.floor((x - left) / cell), (int) Math.floor((y - top) / cell));
    }

    /** @return true if this pixel of the picture is meat that stays */
    public boolean isMeatCell(int x, int y) {
        return id(x, y) == 0 && art.body[y * FishArt.W + x]
                && art.px[y * FishArt.W + x] != FishArt.WHITE
                && art.px[y * FishArt.W + x] != FishArt.DARK;
    }

    private static int blend(int a, int b) {
        int mixed = 0xFF000000;
        for (int shift = 0; shift < 24; shift += 8) {
            mixed |= (((a >> shift) & 255) + ((b >> shift) & 255)) / 2 << shift;
        }
        return mixed;
    }

    /** Pictures on the board are drawn big, so their corners are rounded on a finer grid. */
    private static Image image(int[] pixels) {
        return FishArt.fine(pixels);
    }
}
