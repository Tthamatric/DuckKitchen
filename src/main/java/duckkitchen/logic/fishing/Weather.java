package duckkitchen.logic.fishing;

import duckkitchen.logic.game.GameClock;
import java.util.Random;

/**
 * Rain and snow, decided at the start of every day. Rain: whether it rains today, then when it
 * starts and how long it lasts, within a fixed range; it fades in and out. Snow: a spell that lasts
 * two whole days. The two never share a day, and at least one day lies between two spells.
 */
public class Weather {

    /** Chance that a day has rain. */
    public static final double RAIN_CHANCE = 0.25;
    /** Shortest rain in a day, in seconds. */
    public static final double MIN_RAIN_SECONDS = 60;
    /** Longest rain in a day, in seconds. */
    public static final double MAX_RAIN_SECONDS = 180;
    /** Chance that a spell of snow starts on a day it is allowed to. */
    public static final double SNOW_CHANCE = 0.15;
    /** Days a spell of snow lasts. */
    public static final int SNOW_DAYS = 2;
    /** First day it may snow. */
    public static final int FIRST_SNOW_DAY = 3;

    private static final double FADE_SECONDS = 4;

    private final Random random;
    private final double chance;
    private final double snowChance;
    private boolean snowing;
    /** Days of the spell still to come after today. */
    private int snowDaysLeft;
    private int rolledDay = -1;
    private boolean rainyToday;
    private double start;
    private double end;
    private double intensity;

    /** @param random source of the daily dice */
    public Weather(Random random) {
        this(random, RAIN_CHANCE, SNOW_CHANCE);
    }

    /**
     * @param random source of the daily dice
     * @param chance chance that a day has rain, 0 to 1; it never snows
     */
    public Weather(Random random, double chance) {
        this(random, chance, 0);
    }

    /**
     * @param random source of the daily dice
     * @param chance chance that a day has rain, 0 to 1
     * @param snowChance chance that a spell of snow starts, 0 to 1
     */
    public Weather(Random random, double chance, double snowChance) {
        this.random = random;
        this.chance = chance;
        this.snowChance = snowChance;
    }

    /** @param elapsedSeconds game time since the start, so the weather follows the days */
    public void update(double elapsedSeconds) {
        int day = (int) (elapsedSeconds / GameClock.DAY_SECONDS);
        if (day != rolledDay) {
            rolledDay = day;
            rainyToday = random.nextDouble() < chance;
            double length = MIN_RAIN_SECONDS + random.nextDouble() * (MAX_RAIN_SECONDS - MIN_RAIN_SECONDS);
            start = random.nextDouble() * (GameClock.DAY_SECONDS - length);
            end = start + length;
            rollSnow(day);
        }
        double now = elapsedSeconds % GameClock.DAY_SECONDS;
        intensity = rainyToday ? Math.clamp(Math.min(now - start, end - now) / FADE_SECONDS, 0, 1) : 0;
    }

    /** Carries on a spell or starts one; a day that drew both rain and snow keeps only one. */
    private void rollSnow(int day) {
        if (snowDaysLeft > 0) {
            snowDaysLeft--;
            snowing = true;
            rainyToday = false;
            return;
        }
        // not straight after another spell
        boolean starts = !snowing && snowChance > 0 && day + 1 >= FIRST_SNOW_DAY
                && random.nextDouble() < snowChance;
        if (starts && rainyToday) {
            starts = random.nextBoolean();
            rainyToday = !starts;
        }
        snowing = starts;
        if (starts) {
            snowDaysLeft = SNOW_DAYS - 1;
        }
    }

    /** @return true all through a day of snow */
    public boolean isSnowing() {
        return snowing;
    }

    /** @return days of the spell still to come after today */
    public int getSnowDaysLeft() {
        return snowDaysLeft;
    }

    /**
     * Puts back the snow of a saved game.
     *
     * @param elapsedSeconds game time of the save
     * @param daysLeft days of the spell after that day
     */
    public void restoreSnow(double elapsedSeconds, int daysLeft) {
        rolledDay = (int) (elapsedSeconds / GameClock.DAY_SECONDS);
        rainyToday = false;
        snowing = true;
        snowDaysLeft = daysLeft;
    }

    /** @return true while it is raining or the rain is fading */
    public boolean isRaining() {
        return intensity > 0;
    }

    /** @return how hard it rains, 0 to 1 */
    public double getIntensity() {
        return intensity;
    }

    /** @return true if today has rain at some time, even if it has not started yet */
    public boolean isRainyDay() {
        return rainyToday;
    }

    /** @return how many seconds today's rain lasts, 0 on a dry day */
    public double getRainLength() {
        return rainyToday ? end - start : 0;
    }
}
