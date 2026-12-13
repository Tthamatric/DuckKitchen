package duckkitchen.logic.game;

import duckkitchen.logic.customer.ServeLog;
import duckkitchen.logic.fishing.Gear;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.Properties;

/**
 * What is kept between runs: the whole shop (name, money, days, kit, fish, plates and customers) and
 * the settings. Only a new game starts again from nothing.
 *
 * @param shopName name the player gave the shop
 * @param money money the player had
 * @param elapsedSeconds game time that had passed
 * @param musicVolume music volume from 0 to 1
 * @param sfxVolume sound effects volume from 0 to 1
 * @param place name of the place the player picked
 * @param fishLog what has been caught, as {@link FishLog#encode()} writes it
 * @param gear kit levels, as {@link Gear#encode()} writes them
 * @param served customers and dishes, as {@link ServeLog#encode()} writes them
 * @param language "th" for Thai, anything else for English
 * @param snow days of snow still to come after the saved day, or -1 if it was not snowing
 * @param bag fish in the bucket
 * @param prepared fish ready to cook
 * @param dishes plates waiting to be served
 * @param guests customers at the bar and their orders
 */
public record GameSave(String shopName, int money, double elapsedSeconds, double musicVolume,
        double sfxVolume, String place, String fishLog, String gear,
        String served, String language, int snow, String bag, String prepared, String dishes,
        String guests) {

    /**
     * Takes a snapshot of a game.
     *
     * @param state the game to keep
     * @param musicVolume music volume from 0 to 1
     * @param sfxVolume sound effects volume from 0 to 1
     * @param place name of the place the player picked
     * @return the snapshot
     */
    public static GameSave of(GameState state, double musicVolume, double sfxVolume, String place,
            String language) {
        return new GameSave(state.getShopName(), state.getMoney(),
                state.getClock().getElapsedSeconds(), musicVolume, sfxVolume, place,
                state.getFishLog().encode(), state.getGear().encode(),
                state.getServeLog().encode(), language,
                state.getWeather().isSnowing() ? state.getWeather().getSnowDaysLeft() : -1,
                StockText.bag(state), StockText.prepared(state), StockText.dishes(state),
                StockText.guests(state));
    }

    /** @param state a new game to bring back to what this save kept */
    public void applyTo(GameState state) {
        state.setShopName(shopName);
        state.restore(money, elapsedSeconds);
        if (snow >= 0) {
            state.getWeather().restoreSnow(elapsedSeconds, snow);
        }
        state.getFishLog().load(fishLog);
        state.loadGear(gear);
        state.getServeLog().load(served);
        // after the kit, which says how much fits and how many chairs there are
        StockText.loadBag(state, bag);
        StockText.loadPrepared(state, prepared);
        StockText.loadDishes(state, dishes);
        StockText.loadGuests(state, guests);
    }

    /**
     * Writes the save, making the folder if needed.
     *
     * @param file where to write
     * @throws IOException if the file cannot be written
     */
    public void write(Path file) throws IOException {
        Properties values = new Properties();
        values.setProperty("shopName", shopName);
        values.setProperty("money", Integer.toString(money));
        values.setProperty("elapsedSeconds", Double.toString(elapsedSeconds));
        values.setProperty("musicVolume", Double.toString(musicVolume));
        values.setProperty("sfxVolume", Double.toString(sfxVolume));
        values.setProperty("place", place);
        values.setProperty("fishLog", fishLog);
        values.setProperty("gear", gear);
        values.setProperty("served", served);
        values.setProperty("language", language);
        values.setProperty("snow", Integer.toString(snow));
        values.setProperty("bag", bag);
        values.setProperty("prepared", prepared);
        values.setProperty("dishes", dishes);
        values.setProperty("guests", guests);
        Files.createDirectories(file.toAbsolutePath().getParent());
        // Written beside the save and then swapped in, so a game killed half way keeps the old one.
        Path next = file.resolveSibling(file.getFileName() + ".tmp");
        try (Writer out = Files.newBufferedWriter(next)) {
            values.store(out, "DuckKitchen save");
        }
        Files.move(next, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /**
     * Reads a save.
     *
     * @param file where to read
     * @return the save, or empty if there is no file or it is damaged
     */
    public static Optional<GameSave> read(Path file) {
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        Properties values = new Properties();
        try (Reader in = Files.newBufferedReader(file)) {
            values.load(in);
            String name = values.getProperty("shopName", "").strip();
            if (name.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(new GameSave(name,
                    Math.max(0, Integer.parseInt(values.getProperty("money", "0"))),
                    Math.max(0, Double.parseDouble(values.getProperty("elapsedSeconds", "0"))),
                    Math.clamp(Double.parseDouble(values.getProperty("musicVolume", "0.5")), 0, 1),
                    Math.clamp(Double.parseDouble(values.getProperty("sfxVolume", "0.8")), 0, 1),
                    values.getProperty("place", ""),
                    values.getProperty("fishLog", ""),
                    values.getProperty("gear", ""),
                    values.getProperty("served", ""),
                    values.getProperty("language", "en"),
                    Integer.parseInt(values.getProperty("snow", "-1")),
                    values.getProperty("bag", ""),
                    values.getProperty("prepared", ""),
                    values.getProperty("dishes", ""),
                    values.getProperty("guests", "")));
        } catch (IOException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
