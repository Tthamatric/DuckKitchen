package duckkitchen.ui.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class ThaiLettersTest {

    @Test
    void everyThaiCharacterOfTheTranslationHasBeenDrawn() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/duckkitchen/thai.txt")) {
            String missing = new String(in.readAllBytes(), StandardCharsets.UTF_8).chars()
                    .filter(c -> c >= 0x0E01 && c <= 0x0E5B && !ThaiLetters.knows((char) c))
                    .distinct()
                    .mapToObj(Character::toString)
                    .collect(Collectors.joining());
            assertEquals("", missing);
        }
    }

    @Test
    void everyCharacterOfTheStoriesHasALetter() throws IOException {
        for (String file : new String[] {"fishdex", "guestdex"}) {
            Properties stories = new Properties();
            try (Reader in = new InputStreamReader(getClass().getResourceAsStream(
                    "/duckkitchen/" + file + ".properties"), StandardCharsets.UTF_8)) {
                stories.load(in);
            }
            String missing = String.join("", stories.stringPropertyNames().stream()
                    .map(stories::getProperty).toList()).chars()
                    .filter(c -> !PixelText.knows((char) c))
                    .distinct()
                    .mapToObj(Character::toString)
                    .collect(Collectors.joining());
            assertEquals("", missing, file);
        }
    }

    @Test
    void vowelsAndToneMarksTakeNoRoom() {
        assertEquals(ThaiLetters.walk("ก", Map.of(), 3, (col, row, size) -> { }),
                ThaiLetters.walk("กี้", Map.of(), 3, (col, row, size) -> { }));
    }
}
