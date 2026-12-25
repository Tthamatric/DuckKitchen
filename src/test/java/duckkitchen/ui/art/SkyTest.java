package duckkitchen.ui.art;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class SkyTest {

    @Test
    void weatherOfTheTitleComesInItsShares() {
        Random random = new Random(1);
        Map<TitleArt.Sky, Integer> seen = new EnumMap<>(TitleArt.Sky.class);
        int rolls = 100_000;
        for (int i = 0; i < rolls; i++) {
            seen.merge(TitleArt.Sky.roll(random), 1, Integer::sum);
        }
        assertEquals(0.56, seen.get(TitleArt.Sky.CLEAR) / (double) rolls, 0.01);
        assertEquals(0.192, seen.get(TitleArt.Sky.RAIN) / (double) rolls, 0.01);
        assertEquals(0.128, seen.get(TitleArt.Sky.STORM) / (double) rolls, 0.01);
        assertEquals(0.12, seen.get(TitleArt.Sky.SNOW) / (double) rolls, 0.01);
    }
}
