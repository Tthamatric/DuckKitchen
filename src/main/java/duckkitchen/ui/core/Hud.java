package duckkitchen.ui.core;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.game.GameClock;
import duckkitchen.logic.game.GameState;
import duckkitchen.ui.art.Sprites;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/** Drawing helpers for the panels, bars and labels shared by all screens. */
public final class Hud {

    /** Dark text colour. */
    public static final Color INK = Color.web("#2a1a18");
    static final Color CREAM = Color.web("#fff3dc");

    private Hud() {
    }

    /** Draws a panel box. */
    public static void panel(GraphicsContext g, double x, double y, double w, double h) {
        g.setFill(Color.rgb(0, 0, 0, 0.28));
        g.fillRect(x + 4, y + 4, w, h);
        g.setFill(CREAM);
        g.fillRect(x, y, w, h);
        g.setFill(Color.web("#ffffff", 0.7));
        g.fillRect(x + 3, y + 3, w - 6, 3);
        g.setFill(Color.web("#e8d2a8"));
        g.fillRect(x + 3, y + h - 6, w - 6, 3);
        g.setStroke(INK);
        g.setLineWidth(3);
        g.strokeRect(x, y, w, h);
    }

    /** Wooden planks: a base colour, seams between planks and a little grain. */
    public static void planks(GraphicsContext g, double x, double y, double w, double h, String base,
            String seam, double plank) {
        g.setFill(Color.web(base));
        g.fillRect(x, y, w, h);
        int row = 0;
        for (double top = y; top < y + h; top += plank, row++) {
            g.setFill(Color.web(seam));
            g.fillRect(x, top, w, 3);
            double offset = row % 2 == 0 ? 0 : 130;
            for (double left = x + offset; left < x + w; left += 260) {
                g.fillRect(left, top, 3, Math.min(plank, y + h - top));
            }
            g.setFill(Color.web("#ffffff", 0.07));
            for (int i = 0; i < 7; i++) {
                double gx = x + (row * 97 + i * 151) % Math.max(1, (int) w - 60);
                g.fillRect(gx, top + 8 + i * 5 % (int) (plank - 14), 46, 2);
            }
        }
    }

    /** A cutting board: light wood with a darker rim and a shadow. */
    public static void board(GraphicsContext g, double x, double y, double w, double h) {
        g.setFill(Color.rgb(0, 0, 0, 0.3));
        g.fillRect(x + 8, y + 10, w, h);
        g.setFill(Color.web("#b98652"));
        g.fillRect(x - 10, y - 10, w + 20, h + 20);
        g.setFill(Color.web("#e8d8c0"));
        g.fillRect(x, y, w, h);
        g.setFill(Color.web("#d8c4a4"));
        for (double gy = y + 14; gy < y + h; gy += 38) {
            g.fillRect(x + 6, gy, w - 12, 2);
        }
        g.setStroke(INK);
        g.setLineWidth(3);
        g.strokeRect(x - 10, y - 10, w + 20, h + 20);
    }

    /** A blocky cloud. */
    public static void cloud(GraphicsContext g, double x, double y, double size, double alpha) {
        g.setFill(Color.web("#ffffff", alpha));
        g.fillRect(x, y + size * 0.4, size * 2.2, size * 0.5);
        g.fillRect(x + size * 0.3, y + size * 0.15, size * 0.9, size * 0.5);
        g.fillRect(x + size * 1.0, y, size * 0.8, size * 0.6);
        g.setFill(Color.web("#bcd8ea", alpha));
        g.fillRect(x, y + size * 0.8, size * 2.2, size * 0.1);
    }

    /** Draws text with its letters standing on y. Size is what an ordinary font would be given. */
    public static void text(GraphicsContext g, String value, double x, double y, double size, Color color,
            TextAlignment align) {
        PixelText.line(g, Lang.t(value), x, y, cell(size), color, align);
    }

    /** @return size of one pixel of a letter, for text of this font size */
    public static double cell(double size) {
        return Math.max(1, Math.round(size / 11 * 4) / 4.0);
    }

    /** Draws a small label. */
    public static void label(GraphicsContext g, String value, double x, double y, double size) {
        text(g, value, x, y, size, INK, TextAlignment.LEFT);
    }

    /** Splits text into lines at word breaks, which Thai needs a dictionary for. */
    public static List<String> wrap(String text, double width, double size) {
        BreakIterator breaks = BreakIterator.getLineInstance(Locale.forLanguageTag("th"));
        breaks.setText(text);
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        int start = breaks.first();
        for (int end = breaks.next(); end != BreakIterator.DONE; start = end, end = breaks.next()) {
            String word = text.substring(start, end);
            if (PixelText.lineWidth(line + word.stripTrailing(), cell(size)) > width && !line.isEmpty()) {
                lines.add(line.toString());
                line.setLength(0);
            }
            line.append(word);
        }
        lines.add(line.toString());
        return lines;
    }

    /** A panel just wide enough for its text, centred on x. */
    public static void centered(GraphicsContext g, String value, double x, double y) {
        double width = PixelText.lineWidth(Lang.t(value), cell(16)) + 28;
        panel(g, x - width / 2, y - 22, width, 32);
        text(g, value, x, y, 16, INK, TextAlignment.CENTER);
    }

    /**
     * The bar over the board. Blue is the work done and red grows from the right with every
     * mistake. A thin line marks each number of stars: once the red passes it, those are lost.
     *
     * @param g where to draw
     * @param centerX middle of the bar
     * @param progress share of the work done, 0 to 1
     * @param mistakes mistakes so far
     * @param limits most mistakes that still give three stars, two stars and one star
     * @param done true once the work is finished
     */
    public static void starBar(GraphicsContext g, double centerX, double progress, int mistakes,
            int[] limits, boolean done) {
        double left = centerX - 192;
        double right = centerX + 192;
        double each = 160.0 / (limits[2] + 1);
        double red = Math.min(mistakes, limits[2] + 1) * each;
        boolean perfect = done && mistakes == 0;

        g.setFill(Color.rgb(0, 0, 0, 0.3));
        g.fillRect(left, 24, 392, 28);
        g.setFill(INK);
        g.fillRect(left - 4, 16, 392, 28);
        g.fillRect(left - 8, 20, 400, 20);
        g.setFill(Color.web("#b07c46"));
        g.fillRect(left - 4, 20, 392, 20);
        g.setFill(Color.web("#4a2c18"));
        g.fillRect(left, 22, 384, 16);

        double filled = Math.round(Math.clamp(progress, 0, 1) * (384 - red));
        g.setFill(Color.web(perfect ? "#ffc23a" : "#3b8ae8"));
        g.fillRect(left, 22, filled, 16);
        g.setFill(Color.web("#e8453a"));
        g.fillRect(right - red, 22, red, 16);
        g.setFill(Color.web("#ffffff", 0.4));
        g.fillRect(left, 22, filled, 4);
        g.fillRect(right - red, 22, red, 4);

        for (int i = 0; i < limits.length; i++) {
            double x = Math.round(right - (limits[i] + 0.5) * each);
            boolean lost = mistakes > limits[i];
            g.setFill(Color.web("#fff3dc", lost ? 0.45 : 0.95));
            g.fillRect(x - 1, 14, 2, 24);
            PixelText.shadowed(g, (3 - i) + "★", x, 3, 1.5,
                    Color.web(lost ? "#8a8078" : "#ffd45a"), TextAlignment.CENTER);
        }
        if (perfect) {
            PixelText.shadowed(g, "PERFECT!", centerX - 40, 23, 2, Color.WHITE, TextAlignment.CENTER);
        }
    }

    /** Draws a named level bar. */
    public static void bar(GraphicsContext g, double x, double y, String name, int value, int max,
            Color color) {
        barBody(g, x, y, value, max, color);
        String label = name + " " + value + "/" + max;
        text(g, label, x + 96, y + 18, 16, Color.web("#000000", 0.7), TextAlignment.CENTER);
        text(g, label, x + 95, y + 17, 16, Color.WHITE, TextAlignment.CENTER);
    }

    /** One line of a storage list: what it is, what to call it and how many there are. */
    public record Row(FishSpecies species, String name, int count, boolean onPlate, Image icon) {
        /** A line drawn with the creature itself. */
        public Row(FishSpecies species, String name, int count, boolean onPlate) {
            this(species, name, count, onPlate, null);
        }
    }

    /** A storage: its title in the pixel letters with a thin meter below. */
    public static void storage(GraphicsContext g, double top, String title, int value, int max,
            Color color) {
        PixelText.shadowed(g, title + " " + value + "/" + max, 12, top, 2, Color.WHITE,
                TextAlignment.LEFT);
        double cell = 176.0 / max;
        for (int i = 0; i < max; i++) {
            g.setFill(Color.web("#2a1a18", 0.6));
            g.fillRect(12 + i * cell, top + 16, cell - 2, 5);
            if (i < value) {
                g.setFill(color);
                g.fillRect(12 + i * cell, top + 16, cell - 2, 5);
            }
        }
    }

    /** @return how wide the box of {@link #storageRows} is for these rows */
    public static double rowsWidth(List<Row> rows) {
        double width = 176;
        for (Row row : rows) {
            width = Math.max(width, 52 + PixelText.width(row.name().toUpperCase(Locale.ROOT), 2) + 46);
        }
        return width;
    }

    /**
     * The grey box under a storage, with a line for each kind in it.
     *
     * @return the height just below the last line
     */
    public static double storageRows(GraphicsContext g, double top, List<Row> rows) {
        return storageRows(g, top, rows, rowsWidth(rows));
    }

    /**
     * The same box at a width given, so that a list of several pages does not change size.
     *
     * @return the height just below the last line
     */
    public static double storageRows(GraphicsContext g, double top, List<Row> rows, double width) {
        double y = top;
        g.setFill(Color.web("#2a1a18", 0.5));
        g.fillRect(12, y, width, rows.size() * 18 + 4);
        y += 2;
        for (Row row : rows) {
            if (row.onPlate()) {
                g.setFill(Color.web("#aeb9c0"));
                g.fillOval(15, y + 3, 28, 13);
                g.setFill(Color.WHITE);
                g.fillOval(16, y + 3, 26, 11);
                g.drawImage(Sprites.creature(row.species()), 19, y + 4, 20, 12);
            } else if (row.icon() == null) {
                g.drawImage(Sprites.creature(row.species()), 16, y + 4, 22, 13);
            } else {
                double fit = Math.min(22 / row.icon().getWidth(), 13 / row.icon().getHeight());
                g.drawImage(row.icon(), 27 - row.icon().getWidth() * fit / 2,
                        y + 10 - row.icon().getHeight() * fit / 2, row.icon().getWidth() * fit,
                        row.icon().getHeight() * fit);
            }
            PixelText.shadowed(g, row.name(), 48, y + 3, 2, Color.WHITE, TextAlignment.LEFT);
            PixelText.shadowed(g, "x" + row.count(), 12 + width - 6, y + 3, 2,
                    Color.web("#ffd45a"), TextAlignment.RIGHT);
            y += 18;
        }
        return y;
    }

    /** Like {@link #centered}, with the pixel letters. */
    public static void pixelPanel(GraphicsContext g, String value, double x, double y) {
        double width = PixelText.width(value, 2) + 28;
        panel(g, x - width / 2, y - 22, width, 32);
        PixelText.plain(g, value.toUpperCase(Locale.ROOT), x, y - 13, 2, INK);
    }

    private static void barBody(GraphicsContext g, double x, double y, int value, int max,
            Color color) {
        g.setFill(Color.rgb(0, 0, 0, 0.25));
        g.fillRect(x + 2, y + 3, 190, 22);
        g.setFill(INK);
        g.fillRect(x, y, 190, 22);
        g.setFill(Color.web("#4a3228"));
        g.fillRect(x + 2, y + 2, 186, 18);
        if (max <= 16) {
            // One block for each place, so the player counts what is left.
            double cell = 182.0 / max;
            for (int i = 0; i < value; i++) {
                g.setFill(color);
                g.fillRect(x + 4 + i * cell, y + 4, cell - 2, 14);
                g.setFill(Color.web("#ffffff", 0.35));
                g.fillRect(x + 4 + i * cell, y + 4, cell - 2, 4);
            }
        } else {
            g.setFill(color);
            g.fillRect(x + 4, y + 4, 182.0 * value / max, 14);
            g.setFill(Color.web("#ffffff", 0.35));
            g.fillRect(x + 4, y + 4, 182.0 * value / max, 4);
        }
    }

    /** Draws a button. */
    public static void button(GraphicsContext g, String value, double x, double y, double w, double h,
            boolean hover) {
        g.setFill(Color.rgb(0, 0, 0, 0.3));
        g.fillRect(x + 4, y + 5, w, h);
        g.setFill(hover ? Color.web("#ffd98a") : CREAM);
        g.fillRect(x, y, w, h);
        g.setFill(Color.web("#ffffff", 0.7));
        g.fillRect(x + 3, y + 3, w - 6, 3);
        g.setFill(hover ? Color.web("#e8b455") : Color.web("#e8d2a8"));
        g.fillRect(x + 3, y + h - 7, w - 6, 4);
        g.setStroke(INK);
        g.setLineWidth(3);
        g.strokeRect(x, y, w, h);
        text(g, value, x + w / 2, y + h / 2 + 7, 22, INK, TextAlignment.CENTER);
    }

    /** Draws the key hint at the bottom. */
    public static void hint(GraphicsContext g, String value) {
        g.setFill(Color.rgb(42, 26, 24, 0.82));
        g.fillRect(0, BaseScreen.HEIGHT - 30, BaseScreen.WIDTH, 30);
        text(g, value, BaseScreen.WIDTH - 14, BaseScreen.HEIGHT - 10, 14, Color.WHITE,
                TextAlignment.RIGHT);
    }

    /** Small white text with no frame, centred on x with its bottom at y. */
    public static void pixelCentered(GraphicsContext g, String value, double x, double y) {
        PixelText.shadowed(g, value, x, y - 16, 2, Color.WHITE, TextAlignment.CENTER);
    }

    private static String today(GameClock clock) {
        String phase = switch (clock.getPhase()) {
            case MORNING -> "Morning";
            case NOON -> "Noon";
            case EVENING -> "Evening";
            case NIGHT -> "Night";
        };
        return "Day " + clock.getDay() + " " + phase;
    }

    /** @return left edge of the day and money box, which widens so a long sum never covers the day */
    public static double statusLeft(GameState state) {
        double needed = 36 + PixelText.width(today(state.getClock()), 2) + 20
                + PixelText.width("$" + state.getMoney(), 2) + 10;
        return Math.min(700, 948 - needed);
    }

    /** Day and money, top right, in a dark box like the bars and with the pixel letters. */
    public static void pixelStatus(GraphicsContext g, GameState state) {
        GameClock clock = state.getClock();
        double left = statusLeft(state);
        g.setFill(Color.rgb(0, 0, 0, 0.25));
        g.fillRect(left + 2, 15, 948 - left, 28);
        g.setFill(INK);
        g.fillRect(left, 12, 948 - left, 28);
        g.setFill(Color.web("#4a3228"));
        g.fillRect(left + 2, 14, 944 - left, 24);
        boolean night = clock.getPhase() == GameClock.Phase.NIGHT;
        g.setFill(Color.web(night ? "#f6edc3" : clock.getPhase() == GameClock.Phase.EVENING
                ? "#ff9a5a" : "#ffd45a"));
        g.fillOval(left + 12, 19, 14, 14);
        if (night) {
            g.setFill(Color.web("#4a3228"));
            g.fillOval(left + 16, 18, 12, 12);
        }
        PixelText.shadowed(g, today(clock), left + 36, 19, 2, Color.WHITE, TextAlignment.LEFT);
        PixelText.shadowed(g, "$" + state.getMoney(), 938, 19, 2, Color.web("#ffd45a"),
                TextAlignment.RIGHT);
    }

    /** Money and day, top right. */
    public static void status(GraphicsContext g, GameState state) {
        GameClock clock = state.getClock();
        String phase = switch (clock.getPhase()) {
            case MORNING -> "Morning";
            case NOON -> "Noon";
            case EVENING -> "Evening";
            case NIGHT -> "Night";
        };
        // The box widens leftwards, so a long sum never covers the day.
        String day = "Day " + clock.getDay() + "  " + phase;
        double needed = 32 + PixelText.lineWidth(Lang.t(day), cell(15)) + 20
                + PixelText.lineWidth("$ " + state.getMoney(), cell(16)) + 10;
        double left = Math.min(752, 948 - needed);
        panel(g, left, 12, 948 - left, 30);
        // A small sun or moon for the time of day.
        boolean night = clock.getPhase() == GameClock.Phase.NIGHT;
        g.setFill(Color.web(night ? "#f6edc3" : clock.getPhase() == GameClock.Phase.EVENING
                ? "#ff9a5a" : "#ffd45a"));
        g.fillOval(left + 10, 20, 14, 14);
        if (night) {
            g.setFill(CREAM);
            g.fillOval(left + 14, 18, 12, 12);
        }
        label(g, day, left + 32, 33, 15);
        text(g, "$ " + state.getMoney(), 938, 33, 16, INK, TextAlignment.RIGHT);
    }
}
