package duckkitchen.ui.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import duckkitchen.logic.creature.FishSpecies;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class LangTest {

    @AfterEach
    void english() {
        Lang.setThai(false);
    }

    @Test
    void longPhrasesWinAndFishNamesStayEnglish() {
        assertEquals("Fish in bucket", Lang.t("Fish in bucket"));
        Lang.setThai(true);
        assertEquals("ปลาในถัง", Lang.t("Fish in bucket"));
        assertEquals("แมว สั่ง Sardine ซาชิมิ", Lang.t("Cat orders Sardine Sashimi"));
        assertEquals("แมว สั่ง Eel ซุป", Lang.t("Cat orders Eel Soup"));
        assertEquals("Clownfish  เลเวล 2", Lang.t("Clownfish  Level 2"));
        assertEquals("45 ม.", Lang.t("45 m"));
        assertEquals("M", Lang.t("M"), "a shop called M keeps its name");
    }

    @Test
    void englishDictionaryHasNoThai() throws IOException {
        Properties fish = new Properties();
        try (var in = new InputStreamReader(
                getClass().getResourceAsStream("/duckkitchen/fishdex.properties"),
                StandardCharsets.UTF_8)) {
            fish.load(in);
        }
        for (FishSpecies species : FishSpecies.values()) {
            for (String key : new String[] {species.name() + ".en", species.name() + ".where.en"}) {
                String text = fish.getProperty(key, "");
                assertFalse(text.isEmpty() || Lang.hasThai(text), key);
            }
        }
    }
}
