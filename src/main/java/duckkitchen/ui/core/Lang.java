package duckkitchen.ui.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The language of the game's words. The code is written in English; for Thai, each text is
 * translated as it is drawn, phrase by phrase. Fish names stay English in both.
 */
public final class Lang {

    private record Phrase(Pattern english, String thai) {
    }

    private static final List<Phrase> PHRASES = load();
    private static final Map<String, String> CACHE = new HashMap<>();
    private static boolean thai;

    private Lang() {
    }

    /** @return true while the game is shown in Thai */
    public static boolean isThai() {
        return thai;
    }

    /** @param on true for Thai, false for English */
    public static void setThai(boolean on) {
        thai = on;
    }

    /**
     * @param text text as written in the code
     * @return the text in the chosen language
     */
    static String t(String text) {
        if (!thai) {
            return text;
        }
        if (CACHE.size() > 2000) {
            CACHE.clear();
        }
        return CACHE.computeIfAbsent(text, Lang::translate);
    }

    /** @return true if the text has Thai letters, which the pixel font cannot draw */
    static boolean hasThai(String text) {
        return text.chars().anyMatch(c -> c >= '฀' && c <= '๿');
    }

    private static String translate(String text) {
        String result = text;
        for (Phrase phrase : PHRASES) {
            result = phrase.english().matcher(result)
                    .replaceAll(Matcher.quoteReplacement(phrase.thai()));
        }
        return result;
    }

    private static List<Phrase> load() {
        List<String[]> pairs = new ArrayList<>();
        try (InputStream in = Lang.class.getResourceAsStream("/duckkitchen/thai.txt")) {
            if (in != null) {
                new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines()
                        .filter(line -> !line.startsWith("#") && line.contains("|"))
                        .forEach(line -> pairs.add(line.split("\\|", 2)));
            }
        } catch (IOException e) {
            System.err.println("Could not read the Thai text: " + e.getMessage());
        }
        // Longest first, so "Small Fish Sashimi" is matched before "Fish".
        pairs.sort(Comparator.comparingInt((String[] pair) -> pair[0].length()).reversed());
        return pairs.stream()
                // A single letter is a unit such as "m" and counts only after a number, so a shop
                // name like "M" stays as typed.
                .map(pair -> new Phrase(Pattern.compile(
                        (pair[0].length() == 1 ? "(?<=\\d\\s?)" : "(?<![A-Za-z])")
                                + Pattern.quote(pair[0]) + "(?![A-Za-z])",
                        Pattern.CASE_INSENSITIVE), pair[1]))
                .toList();
    }
}
