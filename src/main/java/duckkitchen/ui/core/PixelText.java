package duckkitchen.ui.core;

import java.util.Locale;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.Stop;
import javafx.scene.text.TextAlignment;

/** Big chunky pixel letters for the game's name, drawn from small bitmaps so no font is needed. */
public final class PixelText {

    private static final int ROWS = 7;
    private static final int COLS = 5;
    private static final Map<Character, String[]> GLYPHS = Map.ofEntries(
            Map.entry('D', new String[] {"####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####."}),
            Map.entry('K', new String[] {"#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#"}),
            Map.entry('u', new String[] {".....", ".....", "#...#", "#...#", "#...#", "#..##", ".##.#"}),
            Map.entry('c', new String[] {".....", ".....", ".###.", "#...#", "#....", "#...#", ".###."}),
            Map.entry('k', new String[] {"#....", "#....", "#..#.", "#.#..", "##...", "#.#..", "#..#."}),
            Map.entry('i', new String[] {"..#..", ".....", ".##..", "..#..", "..#..", "..#..", ".###."}),
            Map.entry('t', new String[] {".#...", ".#...", "####.", ".#...", ".#...", ".#..#", "..##."}),
            Map.entry('h', new String[] {"#....", "#....", "#.##.", "##..#", "#...#", "#...#", "#...#"}),
            Map.entry('e', new String[] {".....", ".....", ".###.", "#...#", "#####", "#....", ".###."}),
            Map.entry('n', new String[] {".....", ".....", "#.##.", "##..#", "#...#", "#...#", "#...#"}),
            Map.entry('P', new String[] {"####.", "#...#", "#...#", "####.", "#....", "#....", "#...."}),
            Map.entry('L', new String[] {"#....", "#....", "#....", "#....", "#....", "#....", "#####"}),
            Map.entry('A', new String[] {".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"}),
            Map.entry('Y', new String[] {"#...#", "#...#", ".#.#.", "..#..", "..#..", "..#..", "..#.."}),
            Map.entry('S', new String[] {".####", "#....", "#....", ".###.", "....#", "....#", "####."}),
            Map.entry('E', new String[] {"#####", "#....", "#....", "####.", "#....", "#....", "#####"}),
            Map.entry('T', new String[] {"#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."}),
            Map.entry('I', new String[] {".###.", "..#..", "..#..", "..#..", "..#..", "..#..", ".###."}),
            Map.entry('N', new String[] {"#...#", "##..#", "##..#", "#.#.#", "#..##", "#..##", "#...#"}),
            Map.entry('G', new String[] {".####", "#....", "#....", "#..##", "#...#", "#...#", ".###."}),
            Map.entry('Q', new String[] {".###.", "#...#", "#...#", "#...#", "#.#.#", "#..#.", ".##.#"}),
            Map.entry('U', new String[] {"#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."}),
            Map.entry('B', new String[] {"####.", "#...#", "#...#", "####.", "#...#", "#...#", "####."}),
            Map.entry('C', new String[] {".###.", "#...#", "#....", "#....", "#....", "#...#", ".###."}),
            Map.entry('F', new String[] {"#####", "#....", "#....", "####.", "#....", "#....", "#...."}),
            Map.entry('H', new String[] {"#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"}),
            Map.entry('M', new String[] {"#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#"}),
            Map.entry('O', new String[] {".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."}),
            Map.entry('R', new String[] {"####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#"}),
            Map.entry('V', new String[] {"#...#", "#...#", "#...#", "#...#", "#...#", ".#.#.", "..#.."}),
            Map.entry('W', new String[] {"#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#"}),
            Map.entry('J', new String[] {"..###", "...#.", "...#.", "...#.", "...#.", "#..#.", ".##.."}),
            Map.entry('X', new String[] {"#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#"}),
            Map.entry('Z', new String[] {"#####", "....#", "...#.", "..#..", ".#...", "#....", "#####"}),
            Map.entry('=', new String[] {".....", ".....", "#####", ".....", "#####", ".....", "....."}),
            Map.entry('-', new String[] {".....", ".....", ".....", "#####", ".....", ".....", "....."}),
            Map.entry('.', new String[] {".....", ".....", ".....", ".....", ".....", ".##..", ".##.."}),
            Map.entry('(', new String[] {"...#.", "..#..", ".#...", ".#...", ".#...", "..#..", "...#."}),
            Map.entry(')', new String[] {".#...", "..#..", "...#.", "...#.", "...#.", "..#..", ".#..."}),
            Map.entry(':', new String[] {".....", "..#..", "..#..", ".....", "..#..", "..#..", "....."}),
            Map.entry('/', new String[] {"....#", "....#", "...#.", "..#..", ".#...", "#....", "#...."}),
            Map.entry('$', new String[] {"..#..", ".####", "#.#..", ".###.", "..#.#", "####.", "..#.."}),
            Map.entry('+', new String[] {".....", "..#..", "..#..", "#####", "..#..", "..#..", "....."}),
            Map.entry('!', new String[] {"..#..", "..#..", "..#..", "..#..", "..#..", ".....", "..#.."}),
            Map.entry(',', new String[] {".....", ".....", ".....", ".....", ".##..", "..#..", ".#..."}),
            Map.entry('?', new String[] {".###.", "#...#", "....#", "...#.", "..#..", ".....", "..#.."}),
            Map.entry('\'', new String[] {"..#..", "..#..", ".#...", ".....", ".....", ".....", "....."}),
            Map.entry('~', new String[] {".....", ".....", ".##.#", "#..#.", ".....", ".....", "....."}),
            Map.entry('▸', new String[] {".#...", ".##..", ".###.", ".####", ".###.", ".##..", ".#..."}),
            Map.entry('☆', new String[] {"..#..", "..#..", "##.##", ".#.#.", ".#.#.", "#.#.#", "##.##"}),
            Map.entry('★', new String[] {"..#..", "..#..", "#####", ".###.", ".###.", "##.##", "#...#"}),
            Map.entry(' ', new String[] {".....", ".....", ".....", ".....", ".....", ".....", "....."}),
            Map.entry('%', new String[] {"##..#", "##.#.", "...#.", "..#..", ".#...", ".#.##", "#..##"}),
            Map.entry('<', new String[] {"...#.", "..#..", ".#...", "#....", ".#...", "..#..", "...#."}),
            Map.entry('>', new String[] {".#...", "..#..", "...#.", "....#", "...#.", "..#..", ".#..."}),
            Map.entry('0', new String[] {".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###."}),
            Map.entry('1', new String[] {"..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###."}),
            Map.entry('2', new String[] {".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"}),
            Map.entry('3', new String[] {"####.", "....#", "....#", ".###.", "....#", "....#", "####."}),
            Map.entry('4', new String[] {"...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#."}),
            Map.entry('5', new String[] {"#####", "#....", "####.", "....#", "....#", "#...#", ".###."}),
            Map.entry('6', new String[] {".###.", "#....", "#....", "####.", "#...#", "#...#", ".###."}),
            Map.entry('7', new String[] {"#####", "....#", "...#.", "..#..", ".#...", ".#...", ".#..."}),
            Map.entry('8', new String[] {".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###."}),
            Map.entry('9', new String[] {".###.", "#...#", "#...#", ".####", "....#", "....#", ".###."}));

    private PixelText() {
    }

    private static boolean lit(String[] glyph, int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS && glyph[row].charAt(col) == '#';
    }

    /**
     * @param word text to measure
     * @param cell size of one pixel of a letter
     * @return width of the word when drawn
     */
    /** Small white text with a soft shadow and no frame, for the prompts and the HUD. */
    public static void shadowed(GraphicsContext g, String text, double x, double top, double cell,
            Color color, TextAlignment align) {
        String shown = Lang.t(text);
        String word = Lang.hasThai(shown) ? shown : text.toUpperCase(Locale.ROOT);
        double width = measure(word, cell);
        double left = align == TextAlignment.CENTER ? x - width / 2
                : align == TextAlignment.RIGHT ? x - width : x;
        fill(g, word, left + cell, top + cell, cell, Color.web("#000000", 0.4));
        fill(g, word, left, top, cell, color);
    }

    private static void fill(GraphicsContext g, String word, double left, double top, double cell,
            Color color) {
        paint(g, word, left, top, cell, color, 0);
    }

    private static double measure(String word, double cell) {
        return paint(null, word, 0, 0, cell, null, 0);
    }

    /**
     * Lays out a line: Thai stretches in the smooth Athiti font, everything else in pixel letters.
     *
     * @param g where to draw, or null just to measure
     * @param grow 0 for the letters themselves, or how much wider to draw each letter, for an edge
     * @return how wide the line is
     */
    private static double paint(GraphicsContext g, String word, double left, double top, double cell,
            Paint paint, double grow) {
        boolean thai = Lang.hasThai(word);
        double x = left;
        int from = 0;
        while (from < word.length()) {
            boolean here = ThaiFont.isThai(word.charAt(from));
            int to = from + 1;
            while (to < word.length() && (ThaiFont.isThai(word.charAt(to)) == here
                    || !ThaiFont.isThai(word.charAt(to)) && !Character.isLetterOrDigit(word.charAt(to)))) {
                to++;
            }
            String part = word.substring(from, to);
            if (here) {
                if (g != null) {
                    ThaiFont.draw(g, part, x, top + ROWS * cell, cell, paint, grow);
                }
                x += ThaiFont.width(part, cell);
            } else {
                double at = x;
                x += ThaiLetters.walk(thai ? part.toUpperCase(Locale.ROOT) : part, GLYPHS, cell,
                        (col, row, size) -> {
                            if (g != null) {
                                g.setFill(paint);
                                g.fillRect(at + col * cell - grow / 2, top + row * cell - grow / 2,
                                        size * cell + grow, size * cell + grow);
                            }
                        }) * cell;
            }
            from = to;
        }
        return x - left;
    }

    /**
     * Draws a line of running text in one flat colour, its letters standing on the baseline. The
     * words are drawn as given, so translate them first.
     *
     * @param g where to draw
     * @param words text to draw
     * @param x left end, middle or right end, as align says
     * @param baseline foot of the letters
     * @param cell size of one pixel of a letter
     * @param color colour of the letters
     * @param align which part of the line sits at x
     */
    public static void line(GraphicsContext g, String words, double x, double baseline, double cell,
            Color color, TextAlignment align) {
        words = Lang.t(words);
        double width = lineWidth(words, cell);
        double left = align == TextAlignment.CENTER ? x - width / 2
                : align == TextAlignment.RIGHT ? x - width : x;
        fill(g, capitals(words), left, baseline - ROWS * cell, cell, color);
    }

    /**
     * Light letters with a dark edge, for the signs of the title screen.
     *
     * @param g where to draw
     * @param word text to draw
     * @param centerX middle of the word
     * @param baseline foot of the letters
     * @param cell size of one pixel of a letter
     * @param face colour of the letters
     * @param edge colour round them
     */
    public static void label(GraphicsContext g, String word, double centerX, double baseline, double cell,
            Color face, Color edge) {
        String shown = Lang.t(word);
        double left = centerX - lineWidth(shown, cell) / 2;
        double top = baseline - ROWS * cell;
        paint(g, capitals(shown), left, top, cell, edge, 4);
        fill(g, capitals(shown), left, top, cell, face);
    }

    /** @return how wide line() draws the words */
    public static double lineWidth(String words, double cell) {
        return measure(capitals(words), cell);
    }

    /** @return true if there is a letter to draw for this character of a line */
    static boolean knows(char c) {
        return ThaiLetters.knows(c) || GLYPHS.containsKey(Character.toUpperCase(c));
    }

    private static String capitals(String words) {
        return Lang.hasThai(words) ? words : words.toUpperCase(Locale.ROOT);
    }

    /** @return how wide the word is drawn */
    public static double width(String word, double cell) {
        String translated = Lang.t(word);
        if (Lang.hasThai(translated)) {
            return measure(translated, cell);
        }
        return word.length() * (COLS + 1) * cell - cell;
    }

    /**
     * Draws a word in one flat colour with a light edge below, for the buttons.
     *
     * @param g where to draw
     * @param word text to draw
     * @param centerX middle of the word
     * @param top top of the letters
     * @param cell size of one pixel of a letter
     * @param color colour of the letters
     */
    public static void plain(GraphicsContext g, String word, double centerX, double top, double cell,
            Color color) {
        String shown = Lang.t(word);
        if (Lang.hasThai(shown)) {
            word = shown;
        } else if (word.chars().anyMatch(letter -> !GLYPHS.containsKey((char) letter))) {
            // Only the title has small letters; a name that needs any other is written in capitals.
            word = word.toUpperCase(Locale.ROOT);
        }
        double left = centerX - measure(word, cell) / 2;
        fill(g, word, left, top + cell * 0.6, cell, Color.web("#ffffff", 0.8));
        fill(g, word, left, top, cell, color);
    }

    /**
     * A heading in pixel capitals, made smaller if it would not fit. Thai keeps its own words, so
     * that they can still be looked up.
     *
     * @param g where to draw
     * @param words text to draw
     * @param centerX middle of the heading
     * @param top top of the letters
     * @param cell size of one pixel of a letter, at most
     * @param room width it has to fit in
     * @param color colour of the letters
     */
    public static void heading(GraphicsContext g, String words, double centerX, double top,
            double cell, double room, Color color) {
        String shown = Lang.hasThai(Lang.t(words)) ? words : words.toUpperCase(Locale.ROOT);
        plain(g, shown, centerX, top, Math.min(cell, cell * room / width(shown, cell)), color);
    }

    /**
     * Draws a word with a dark outline, a drop shadow and a golden bevel. The letters bob a little.
     *
     * @param g where to draw
     * @param word text to draw; only the letters of the game's name exist
     * @param centerX middle of the word
     * @param top top of the letters
     * @param cell size of one pixel of a letter
     * @param time seconds, for the bobbing
     */
    public static void draw(GraphicsContext g, String word, double centerX, double top, double cell,
            double time) {
        String shown = Lang.t(word);
        if (Lang.hasThai(shown)) {
            // Thai letters join, so the whole word bobs together, with a dark edge round it.
            double left = centerX - measure(shown, cell) / 2;
            double y = top + Math.sin(time * 2.2) * 4;
            paint(g, shown, left, y, cell, Color.web("#2a1a18"), 8);
            paint(g, shown, left, y, cell, new LinearGradient(0, y, 0, y + ROWS * cell, false,
                    CycleMethod.NO_CYCLE, new Stop(0, Color.web("#fff3c4")), new Stop(0.45, Color.web("#ffd757")),
                    new Stop(1, Color.web("#ffb52e"))), 0);
            return;
        }
        double advance = (COLS + 1) * cell;
        double left = centerX - (word.length() * advance - cell) / 2;
        // Shadow and outline first, so no outline covers a neighbouring letter's face.
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < word.length(); i++) {
                String[] glyph = GLYPHS.getOrDefault(word.charAt(i), GLYPHS.get(' '));
                double x = left + i * advance;
                double y = top + Math.sin(time * 2.2 + i * 0.55) * 4;
                for (int r = 0; r < ROWS; r++) {
                    for (int c = 0; c < COLS; c++) {
                        if (!lit(glyph, r, c)) {
                            continue;
                        }
                        if (pass == 0) {
                            g.setFill(Color.web("#1a1030", 0.45));
                            g.fillRect(x + c * cell - 3, y + r * cell + 6, cell + 6, cell + 6);
                        } else {
                            g.setFill(Color.web("#2a1a18"));
                            g.fillRect(x + c * cell - 4, y + r * cell - 4, cell + 8, cell + 8);
                        }
                    }
                }
            }
        }
        for (int i = 0; i < word.length(); i++) {
            String[] glyph = GLYPHS.getOrDefault(word.charAt(i), GLYPHS.get(' '));
            double x = left + i * advance;
            double y = top + Math.sin(time * 2.2 + i * 0.55) * 4;
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (!lit(glyph, r, c)) {
                        continue;
                    }
                    g.setFill(Color.web(r < 3 ? "#fff3c4" : r < 5 ? "#ffd757" : "#ffb52e"));
                    g.fillRect(x + c * cell, y + r * cell, cell, cell);
                    if (!lit(glyph, r + 1, c)) {
                        g.setFill(Color.web("#c9701c"));
                        g.fillRect(x + c * cell, y + r * cell + cell * 0.7, cell, cell * 0.3);
                    }
                }
            }
        }
    }
}
