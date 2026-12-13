package duckkitchen.ui.art;

import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

/**
 * Makes a scene look a little less blocky: the checkered shading becomes flat colour and the picture
 * gets twice the pixels, with the stairs along slanted edges rounded off (the Scale2x rule). Draw
 * the result with cells half the size.
 */
public final class Soften {

    private Soften() {
    }

    /**
     * @param cells the painted scene
     * @return the same scene, twice as wide and twice as high
     */
    public static Image image(CellGrid cells) {
        int w = cells.wide;
        int h = cells.high;
        int[] flat = flatten(cells);
        int[] out = new int[w * h * 4];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int me = flat[y * w + x];
                int up = y > 0 ? flat[(y - 1) * w + x] : me;
                int down = y < h - 1 ? flat[(y + 1) * w + x] : me;
                int left = x > 0 ? flat[y * w + x - 1] : me;
                int right = x < w - 1 ? flat[y * w + x + 1] : me;
                boolean turns = up != down && left != right;
                int at = y * w * 4 + x * 2;
                out[at] = turns && left == up ? up : me;
                out[at + 1] = turns && up == right ? right : me;
                out[at + w * 2] = turns && down == left ? left : me;
                out[at + w * 2 + 1] = turns && right == down ? down : me;
            }
        }
        WritableImage image = new WritableImage(w * 2, h * 2);
        image.getPixelWriter().setPixels(0, 0, w * 2, h * 2, PixelFormat.getIntArgbInstance(), out, 0, w * 2);
        return image;
    }

    /** A cell that differs only slightly from a checkered pattern round it takes the colour between. */
    private static int[] flatten(CellGrid cells) {
        int w = cells.wide;
        int h = cells.high;
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int me = cells.get(x, y);
                out[y * w + x] = me;
                if (x == 0 || y == 0 || x == w - 1 || y == h - 1) {
                    continue;
                }
                int beside = cells.get(x - 1, y);
                if (me == beside) {
                    continue;
                }
                boolean checker = beside == cells.get(x + 1, y) && beside == cells.get(x, y - 1)
                        && beside == cells.get(x, y + 1);
                boolean faint = beside == cells.get(x + 1, y) || cells.get(x, y - 1) == cells.get(x, y + 1);
                if (checker && apart(me, beside) < 90 || faint && apart(me, beside) < 40) {
                    out[y * w + x] = (me >>> 1 & 0x7f7f7f7f) + (beside >>> 1 & 0x7f7f7f7f);
                }
            }
        }
        return out;
    }

    private static int apart(int a, int b) {
        return Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255))
                + Math.abs((a & 255) - (b & 255));
    }
}
