package duckkitchen.ui.core;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

/**
 * Thai text in Athiti SemiBold (SIL Open Font License, see Athiti-OFL.txt), smooth rather than
 * pixel. It stands on the same line as the pixel letters and is sized by the same "cell".
 */
final class ThaiFont {

    /** Points of font for each cell of a pixel letter, so Thai and English letters match in height. */
    static final double PER_CELL = 11.0;

    private static final Map<Integer, Font> FONTS = new HashMap<>();
    private static final Map<String, Double> WIDTHS = new HashMap<>();
    private static Font loaded;

    private ThaiFont() {
    }

    /** @return true for a character of the Thai block */
    static boolean isThai(char c) {
        return c >= 0x0E01 && c <= 0x0E5B;
    }

    private static Font at(double cell) {
        int tenths = (int) Math.round(cell * PER_CELL * 10);
        return FONTS.computeIfAbsent(tenths, key -> {
            if (loaded == null) {
                try (InputStream in = ThaiFont.class.getResourceAsStream("/duckkitchen/Athiti-SemiBold.ttf")) {
                    loaded = in == null ? null : Font.loadFont(in, 12);
                } catch (java.io.IOException e) {
                    loaded = null;
                }
            }
            double size = key / 10.0;
            return loaded == null ? Font.font("Tahoma", size) : new Font(loaded.getName(), size);
        });
    }

    /** @return how wide the Thai text is, in pixels */
    static double width(String text, double cell) {
        String key = (int) Math.round(cell * 100) + text;
        Double known = WIDTHS.get(key);
        if (known != null) {
            return known;
        }
        double width;
        try {
            Text probe = new Text(text);
            probe.setFont(at(cell));
            width = probe.getLayoutBounds().getWidth();
        } catch (RuntimeException e) {
            width = text.length() * cell * PER_CELL * 0.42; // no screen yet, as in a test
        }
        if (WIDTHS.size() > 4000) {
            WIDTHS.clear();
        }
        WIDTHS.put(key, width);
        return width;
    }

    /**
     * Draws Thai text standing on a baseline.
     *
     * @param grow 0 to fill the letters, or the width of a line to draw round them instead
     */
    static void draw(GraphicsContext g, String text, double left, double baseline, double cell,
            Paint paint, double grow) {
        g.save();
        g.setFont(at(cell));
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.BASELINE);
        if (grow > 0) {
            g.setStroke(paint);
            g.setLineWidth(grow);
            g.setLineJoin(StrokeLineJoin.ROUND);
            g.strokeText(text, left, baseline);
        } else {
            g.setFill(paint);
            g.fillText(text, left, baseline);
        }
        g.restore();
    }
}
