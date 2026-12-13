package duckkitchen.ui.art;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

/**
 * The look of a creature that is not yet found: its own markings, painted in four flat tones of
 * dark grey-violet, so each look can still be told apart from the others.
 */
public final class Silhouette {

    private static final Map<Image, Image> CACHE = new HashMap<>();
    /** Cells at or below this brightness are the outline and stay darkest. */
    private static final double OUTLINE = 45;

    private Silhouette() {
    }

    /**
     * Greys out a picture, keeping its light and dark parts.
     *
     * @param art the finished picture
     * @return the same picture in grey, with the same size
     */
    public static Image of(Image art) {
        return CACHE.computeIfAbsent(art, Silhouette::build);
    }

    private static double brightness(int argb) {
        return 0.3 * (argb >> 16 & 255) + 0.59 * (argb >> 8 & 255) + 0.11 * (argb & 255);
    }

    private static int grey(double t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) (0x18 + t * (0xb4 - 0x18));
        int g = (int) (0x14 + t * (0xb0 - 0x14));
        int b = (int) (0x28 + t * (0xc0 - 0x28));
        return 0xff000000 | r << 16 | g << 8 | b;
    }

    private static Image build(Image art) {
        int w = (int) art.getWidth();
        int h = (int) art.getHeight();
        PixelReader in = art.getPixelReader();
        int[] px = new int[w * h];
        for (int i = 0; i < px.length; i++) {
            int c = in.getArgb(i % w, i / w);
            px[i] = c >>> 24 < 128 ? 0 : c;
        }
        double[] lit = Arrays.stream(px).filter(c -> c != 0 && brightness(c) > OUTLINE)
                .mapToDouble(Silhouette::brightness).sorted().toArray();
        WritableImage out = new WritableImage(w, h);
        if (lit.length == 0) {
            return out;
        }
        double low = lit[lit.length / 20];
        double high = lit[lit.length * 19 / 20];
        for (int i = 0; i < px.length; i++) {
            if (px[i] == 0) {
                continue;
            }
            double t = (brightness(px[i]) - low) / Math.max(1, high - low);
            int shade = brightness(px[i]) <= OUTLINE ? grey(0)
                    : grey(t < 0.3 ? 0.08 : t < 0.62 ? 0.22 : t < 0.9 ? 0.52 : 0.85);
            out.getPixelWriter().setArgb(i % w, i / w, shade);
        }
        return out;
    }
}
