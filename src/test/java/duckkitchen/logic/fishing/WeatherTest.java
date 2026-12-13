package duckkitchen.logic.fishing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import duckkitchen.logic.game.GameClock;
import java.util.Random;
import org.junit.jupiter.api.Test;

class WeatherTest {

    private static double rainSeconds(Weather weather, int day) {
        double wet = 0;
        for (double t = 0; t < GameClock.DAY_SECONDS; t += 0.5) {
            weather.update(day * GameClock.DAY_SECONDS + t);
            wet += weather.isRaining() ? 0.5 : 0;
        }
        return wet;
    }

    @Test
    void aDryDayHasNoRainAndARainyDayRainsWithinTheRange() {
        Weather never = new Weather(new Random(1), 0);
        assertEquals(0, rainSeconds(never, 0));
        assertFalse(never.isRainyDay());

        Weather always = new Weather(new Random(1), 1);
        for (int day = 0; day < 20; day++) {
            double wet = rainSeconds(always, day);
            assertTrue(always.isRainyDay());
            assertTrue(always.getRainLength() >= Weather.MIN_RAIN_SECONDS
                    && always.getRainLength() <= Weather.MAX_RAIN_SECONDS);
            assertEquals(always.getRainLength(), wet, 8, "fade makes the visible rain a little off");
        }
    }

    @Test
    void aQuarterOfDaysHaveRainAndTheLengthVaries() {
        Weather weather = new Weather(new Random(7), Weather.RAIN_CHANCE);
        int rainy = 0;
        double shortest = 1e9;
        double longest = 0;
        for (int day = 0; day < 400; day++) {
            weather.update(day * GameClock.DAY_SECONDS);
            if (weather.isRainyDay()) {
                rainy++;
                shortest = Math.min(shortest, weather.getRainLength());
                longest = Math.max(longest, weather.getRainLength());
            }
        }
        assertTrue(rainy > 70 && rainy < 130, "about 100 of 400, was " + rainy);
        assertTrue(longest - shortest > 60, "the length varies");
    }

    @Test
    void snowComesTwoDaysRunningNeverWithRainAndNeverBackToBack() {
        Weather weather = new Weather(new Random(5), Weather.RAIN_CHANCE, Weather.SNOW_CHANCE);
        StringBuilder days = new StringBuilder();
        for (int day = 0; day < 600; day++) {
            weather.update(day * GameClock.DAY_SECONDS);
            assertFalse(weather.isSnowing() && weather.isRainyDay(), "both on day " + day);
            days.append(weather.isSnowing() ? 'S' : '.');
        }
        assertTrue(days.indexOf("S") >= Weather.FIRST_SNOW_DAY - 1);
        assertTrue(days.toString().matches("(\\.+|SS(?=\\.|$))+S{0,2}"), days.toString());
        long snowy = days.chars().filter(day -> day == 'S').count();
        assertTrue(snowy > 60 && snowy < 220, "about a fifth of the days, was " + snowy);
    }

    @Test
    void theRainEndsBeforeTheDayEnds() {
        Weather weather = new Weather(new Random(3), 1);
        for (int day = 0; day < 100; day++) {
            weather.update(day * GameClock.DAY_SECONDS + GameClock.DAY_SECONDS - 0.01);
            assertEquals(0, weather.getIntensity(), 1e-9, "dry at the end of day " + day);
        }
    }
}
