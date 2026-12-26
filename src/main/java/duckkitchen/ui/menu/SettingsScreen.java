package duckkitchen.ui.menu;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.game.GameState;
import duckkitchen.ui.art.SettingsArt;
import duckkitchen.ui.core.Audio;
import duckkitchen.ui.core.BaseScreen;
import duckkitchen.ui.core.Lang;
import duckkitchen.ui.core.Navigator;
import duckkitchen.ui.core.PixelText;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

/** Volume of the music and of the sound effects, the place, and the language. */
public class SettingsScreen extends BaseScreen {

    private static final double LABEL_X = 240;
    private static final double SLIDER_FROM = 390;
    private static final double SLIDER_TO = 650;
    /** Middle of the first row, and the distance from each row to the next. */
    private static final double ROW_Y = 175;
    private static final double ROW_GAP = 69;
    private static final double PLACE_Y = 312;
    private static final double LANGUAGE_Y = 381;
    private static final double LEFT_ARROW = 402;
    private static final double RIGHT_ARROW = 696;
    private static final double ARROW_REACH = 27;
    private static final double VALUE_X = (LEFT_ARROW + RIGHT_ARROW) / 2;
    /** Widest a value may be and still keep clear of both arrows. */
    private static final double VALUE_ROOM = RIGHT_ARROW - LEFT_ARROW - 2 * ARROW_REACH - 12;
    private static final Color CREAM = Color.web("#fff3dc");
    private static final Color GOLD = Color.web("#ffd757");
    private static final Color DARK = Color.web("#2a1a18");

    /** One slider that edits a value from 0 to 1, with a fish of its own. */
    private record Slider(double y, int row, DoubleSupplier get, DoubleConsumer set) {
    }

    private final BaseScreen previous;
    /** The fish on the music and sound sliders of each place, in map order. */
    private static final FishSpecies[][] SLIDER_FISH = {
        {FishSpecies.CLOWNFISH, FishSpecies.PUFFERFISH},
        {FishSpecies.GROUPER, FishSpecies.SEA_BASS},
        {FishSpecies.JELLYFISH, FishSpecies.ANGLERFISH}
    };

    private final Slider[] sliders = {
        new Slider(ROW_Y, 0, Audio::getMusicVolume, Audio::setMusicVolume),
        new Slider(ROW_Y + ROW_GAP, 1, Audio::getSfxVolume, Audio::setSfxVolume)
    };
    private Slider dragging;
    private boolean overBack;
    private double time;

    /**
     * @param navigator used to move to another screen
     * @param state the player's game
     * @param previous screen to go back to
     */
    public SettingsScreen(Navigator navigator, GameState state, BaseScreen previous) {
        super(navigator, state);
        this.previous = previous;
    }

    @Override
    public boolean pausesGame() {
        return true;
    }

    @Override
    protected void update(double seconds) {
        time += seconds;
    }

    @Override
    protected void draw(GraphicsContext g) {
        SettingsArt.board(g, Place.selected().map(), overBack, time);
        PixelText.label(g, "SETTINGS", WIDTH / 2, 93, 3.5, GOLD, DARK);
        String[] names = {"MUSIC", "SOUND", "PLACE", "LANGUAGE"};
        for (int i = 0; i < names.length; i++) {
            label(g, names[i], 184 + i * ROW_GAP);
        }
        for (Slider slider : sliders) {
            double value = slider.get().getAsDouble();
            SettingsArt.slider(g, SLIDER_FROM, SLIDER_TO, slider.y(), value,
                    SLIDER_FISH[Place.selected().map()][slider.row()], time);
            PixelText.plain(g, Math.round(value * 100) + "%", 692, slider.y() - 7, 2, CREAM);
        }
        // a long name, as the Thai ones can be, is drawn smaller so that it stays between the arrows
        String place = Place.selected().label();
        double cell = Math.min(2.5, 2.5 * VALUE_ROOM / PixelText.width(place, 2.5));
        PixelText.label(g, place, VALUE_X, PLACE_Y + 10, cell, CREAM, DARK);
        PixelText.label(g, Lang.isThai() ? "ไทย" : "English", VALUE_X, LANGUAGE_Y + 10, 2.5, CREAM, DARK);
        PixelText.label(g, "BACK", WIDTH / 2, 501, 2.5, CREAM, DARK);
    }

    /** A row's name, starting at the left edge of the planks. */
    private void label(GraphicsContext g, String text, double baseline) {
        double half = PixelText.width(text, 2.5) / 2;
        PixelText.label(g, text, LABEL_X + half, baseline, 2.5, CREAM, DARK);
    }

    private Slider sliderAt(double x, double y) {
        for (Slider slider : sliders) {
            if (x >= SLIDER_FROM - 20 && x <= SLIDER_TO + 20 && Math.abs(y - slider.y()) <= 28) {
                return slider;
            }
        }
        return null;
    }

    /** @return -1 on the left arrow of the row, 1 on the right one, 0 elsewhere */
    private static int arrowAt(double x, double y, double row) {
        if (Math.hypot(x - LEFT_ARROW, y - row) <= ARROW_REACH) {
            return -1;
        }
        return Math.hypot(x - RIGHT_ARROW, y - row) <= ARROW_REACH ? 1 : 0;
    }

    private static boolean onBack(double x, double y) {
        return x >= 408 && x <= 552 && y >= 465 && y <= 516;
    }

    private void drag(double x) {
        dragging.set().accept(Math.clamp((x - SLIDER_FROM) / (SLIDER_TO - SLIDER_FROM), 0, 1));
    }

    @Override
    public void mouseMoved(double x, double y) {
        overBack = onBack(x, y);
    }

    @Override
    public void mousePressed(double x, double y) {
        int place = arrowAt(x, y, PLACE_Y);
        if (place != 0) {
            Place[] places = Place.values();
            Place.select(places[Math.floorMod(Place.selected().ordinal() + place, places.length)]);
            Audio.play(Audio.Sfx.CLICK);
        } else if (arrowAt(x, y, LANGUAGE_Y) != 0) {
            // there are two languages, so either arrow goes to the other one
            Lang.setThai(!Lang.isThai());
            Audio.play(Audio.Sfx.CLICK);
        } else if (onBack(x, y)) {
            Audio.play(Audio.Sfx.CLICK);
            navigator.show(previous);
        } else {
            dragging = sliderAt(x, y);
            if (dragging != null) {
                drag(x);
            }
        }
    }

    @Override
    public void mouseDragged(double x, double y) {
        mouseMoved(x, y);
        if (dragging != null) {
            drag(x);
        }
    }

    @Override
    public void mouseReleased(double x, double y) {
        if (dragging != null) {
            // Lets the player hear the new effects volume.
            Audio.play(Audio.Sfx.CATCH);
        }
        dragging = null;
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ESCAPE) {
            navigator.show(previous);
        }
    }
}
