package duckkitchen.ui.core;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;

/**
 * All the game's sound. Music comes from files in {@code resources/audio}; sound effects are
 * made from simple waves and noise when first needed, so the game ships no effect files.
 * If the computer has no sound device the game stays silent instead of failing.
 */
public final class Audio {

    /** Background music files. */
    public enum Track {
        /** Title screen. */
        TOWN("town3.mp3"),
        /** While playing. */
        HAPPY("happy.mp3");

        private final String file;

        Track(String file) {
            this.file = file;
        }
    }

    /** Short sound effects. */
    public enum Sfx {
        CLICK(() -> tone(820, 600, 0.05, 0.5, false)),
        SPLASH(() -> mix(noise(0.45, 0.5, 0.25), tone(320, 90, 0.4, 0.5, false))),
        CATCH(() -> join(tone(660, 660, 0.08, 0.5, false), tone(880, 880, 0.08, 0.5, false),
                tone(1320, 1320, 0.16, 0.5, false))),
        SHOVE(() -> mix(tone(180, 80, 0.2, 0.3, false), noise(0.12, 0.12, 0.3))),
        BITE(() -> join(tone(300, 160, 0.1, 0.25, true), tone(240, 120, 0.14, 0.25, true))),
        SNAP(() -> mix(noise(0.2, 0.35, 0.9), tone(1000, 200, 0.25, 0.25, false))),
        INK(() -> mix(noise(0.5, 0.2, 0.08), tone(240, 420, 0.45, 0.2, false))),
        RETRACT(() -> tone(300, 760, 0.3, 0.35, false)),
        SCRAPE(() -> tone(540, 380, 0.07, 0.15, false)),
        ERROR(() -> join(tone(220, 200, 0.12, 0.45, true), tone(160, 140, 0.18, 0.45, true))),
        BELL(() -> mix(tone(1320, 1320, 0.5, 0.18, false), tone(1980, 1980, 0.3, 0.08, false))),
        COIN(() -> join(tone(988, 988, 0.07, 0.2, false), tone(1319, 1319, 0.18, 0.2, false))),
        PERFECT(() -> join(tone(523, 523, 0.08, 0.45, false), tone(659, 659, 0.08, 0.45, false),
                tone(784, 784, 0.08, 0.45, false), tone(1047, 1047, 0.25, 0.45, false))),
        // Kitchen work.
        CHOP(() -> join(noise(0.05, 0.14, 0.45), tone(150, 95, 0.07, 0.2, false))),
        PICK(() -> tone(520, 740, 0.05, 0.3, false)),
        PUT(() -> mix(tone(260, 150, 0.09, 0.4, false), noise(0.05, 0.25, 0.2))),
        PLOP(() -> mix(tone(240, 520, 0.12, 0.5, false), noise(0.18, 0.3, 0.2))),
        FLIP(() -> join(noise(0.06, 0.2, 0.15), noise(0.1, 0.4, 0.45))),
        PUFF(() -> noise(0.22, 0.7, 0.08)),
        STIR(() -> mix(noise(0.16, 0.45, 0.12), tone(380, 250, 0.14, 0.12, false))),
        SHAKE(() -> noise(0.09, 0.2, 0.9)),
        SQUISH(() -> mix(tone(300, 110, 0.2, 0.3, false), noise(0.2, 0.3, 0.06))),
        HISS(() -> mix(noise(0.4, 0.2, 0.7), noise(0.2, 0.16, 0.3))),
        MISS(() -> tone(230, 180, 0.13, 0.16, false)),
        // These go round and round while something lasts; see hold.
        TRICKLE(() -> mix(hiss(1.5, 0.07, 0.2), blips(1.5, 18, 350, 700, 0.04, 0.07))),
        SIZZLE(() -> mix(hiss(2, 0.055, 0.8), blips(2, 60, 1800, 3000, 0.008, 0.16))),
        POUR(() -> mix(hiss(1.5, 0.22, 0.22), blips(1.5, 36, 350, 900, 0.04, 0.2))),
        BOIL(() -> mix(hiss(2, 0.07, 0.1), blips(2, 28, 130, 420, 0.07, 0.4)));

        private final Supplier<double[]> maker;
        private byte[] pcm;

        Sfx(Supplier<double[]> maker) {
            this.maker = maker;
        }

        /** Samples as 16-bit little-endian PCM, made once. */
        private byte[] pcm() {
            if (pcm == null) {
                double[] wave = maker.get();
                pcm = new byte[wave.length * 2];
                for (int i = 0; i < wave.length; i++) {
                    short sample = (short) (Math.clamp(wave[i], -1, 1) * 32000);
                    pcm[2 * i] = (byte) sample;
                    pcm[2 * i + 1] = (byte) (sample >> 8);
                }
            }
            return pcm;
        }
    }

    private static final float RATE = 22050;
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);
    private static final Random NOISE = new Random(1);
    private static final Map<Track, Path> EXTRACTED = new EnumMap<>(Track.class);

    private static double musicVolume = 0.5;
    private static double sfxVolume = 0.8;
    private static final Map<Sfx, Clip> LOOPS = new EnumMap<>(Sfx.class);
    private static MediaPlayer music;
    private static Track current;

    private Audio() {
    }

    /** @return music volume, 0 to 1 */
    public static double getMusicVolume() {
        return musicVolume;
    }

    /** @param volume music volume, 0 to 1 */
    public static void setMusicVolume(double volume) {
        musicVolume = Math.clamp(volume, 0, 1);
        if (music != null) {
            music.setVolume(musicVolume);
        }
    }

    /** @return effects volume, 0 to 1 */
    public static double getSfxVolume() {
        return sfxVolume;
    }

    /** @param volume effects volume, 0 to 1 */
    public static void setSfxVolume(double volume) {
        sfxVolume = Math.clamp(volume, 0, 1);
    }

    /**
     * Plays a track in a loop, replacing the one before. Does nothing if it already plays.
     *
     * @param track what to play
     */
    public static void play(Track track) {
        if (track == current) {
            return;
        }
        current = track;
        if (music != null) {
            music.dispose();
            music = null;
        }
        try {
            // Media cannot read from inside a jar, so the file is copied out once.
            Path file = EXTRACTED.get(track);
            if (file == null) {
                file = extract(track);
                EXTRACTED.put(track, file);
            }
            music = new MediaPlayer(new Media(file.toUri().toString()));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            music.setVolume(musicVolume);
            music.play();
        } catch (IOException | MediaException | IllegalArgumentException problem) {
            music = null;
        }
    }

    private static Path extract(Track track) throws IOException {
        try (InputStream in = Audio.class.getResourceAsStream("/audio/" + track.file)) {
            if (in == null) {
                throw new IOException("missing " + track.file);
            }
            Path file = Files.createTempFile("duckkitchen-", ".mp3");
            file.toFile().deleteOnExit();
            Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
            return file;
        }
    }

    /**
     * Plays a sound effect once.
     *
     * @param sfx which one
     */
    public static void play(Sfx sfx) {
        start(sfx, false);
    }

    /**
     * Keeps a sound going round while something lasts. Call it every tick.
     *
     * @param sfx which one
     * @param on true while it should be heard
     */
    public static void hold(Sfx sfx, boolean on) {
        if (on && !LOOPS.containsKey(sfx)) {
            Clip clip = start(sfx, true);
            if (clip != null) {
                LOOPS.put(sfx, clip);
            }
        } else if (!on && LOOPS.containsKey(sfx)) {
            LOOPS.remove(sfx).close();
        }
    }

    /** Silences every sound that was going round, for when the screen changes. */
    public static void stopLoops() {
        LOOPS.values().forEach(Clip::close);
        LOOPS.clear();
    }

    /** @return the sound that was started, or null if nothing can be heard */
    private static Clip start(Sfx sfx, boolean round) {
        if (sfxVolume == 0) {
            return null;
        }
        try {
            byte[] pcm = sfx.pcm();
            Clip clip = AudioSystem.getClip();
            clip.open(FORMAT, pcm, 0, pcm.length);
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float decibels = (float) (20 * Math.log10(sfxVolume));
                gain.setValue(Math.clamp(decibels, gain.getMinimum(), gain.getMaximum()));
            }
            if (round) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            }
            return clip;
        } catch (LineUnavailableException | IllegalArgumentException | IllegalStateException none) {
            // No sound device: stay silent.
            return null;
        }
    }

    // ---- tiny synthesiser ----

    /** A sine (or square) wave sliding from one pitch to another, fading out. */
    private static double[] tone(double from, double to, double seconds, double volume,
            boolean square) {
        double[] wave = new double[(int) (seconds * RATE)];
        double phase = 0;
        for (int i = 0; i < wave.length; i++) {
            double t = (double) i / wave.length;
            phase += 2 * Math.PI * (from + (to - from) * t) / RATE;
            double value = square ? Math.signum(Math.sin(phase)) * 0.6 : Math.sin(phase);
            wave[i] = value * volume * envelope(t);
        }
        return wave;
    }

    /** Noise, smoothed more when {@code brightness} is lower (a dull splash instead of a hiss). */
    private static double[] noise(double seconds, double volume, double brightness) {
        double[] wave = new double[(int) (seconds * RATE)];
        double last = 0;
        for (int i = 0; i < wave.length; i++) {
            last += (NOISE.nextDouble() * 2 - 1 - last) * brightness;
            wave[i] = last * volume * envelope((double) i / wave.length);
        }
        return wave;
    }

    /** Noise that does not fade, for sounds that go round. */
    private static double[] hiss(double seconds, double volume, double brightness) {
        double[] wave = new double[(int) (seconds * RATE)];
        double last = 0;
        for (int i = 0; i < wave.length; i++) {
            last += (NOISE.nextDouble() * 2 - 1 - last) * brightness;
            wave[i] = last * volume;
        }
        return wave;
    }

    /** Many tiny rising notes at random moments: crackles, gurgles or bubbles. */
    private static double[] blips(double seconds, int count, double low, double high,
            double length, double volume) {
        double[] wave = new double[(int) (seconds * RATE)];
        for (int i = 0; i < count; i++) {
            double pitch = low + NOISE.nextDouble() * (high - low);
            double[] blip = tone(pitch, pitch * 1.4, length,
                    volume * (0.3 + 0.7 * NOISE.nextDouble()), false);
            int at = NOISE.nextInt(wave.length - blip.length);
            for (int k = 0; k < blip.length; k++) {
                wave[at + k] += blip[k];
            }
        }
        return wave;
    }

    /** Quick fade in, then fade out. */
    private static double envelope(double t) {
        return Math.min(t / 0.03, 1) * (1 - t) * (1 - t);
    }

    private static double[] mix(double[]... waves) {
        int length = 0;
        for (double[] wave : waves) {
            length = Math.max(length, wave.length);
        }
        double[] result = new double[length];
        for (double[] wave : waves) {
            for (int i = 0; i < wave.length; i++) {
                result[i] += wave[i];
            }
        }
        return result;
    }

    private static double[] join(double[]... waves) {
        int length = 0;
        for (double[] wave : waves) {
            length += wave.length;
        }
        double[] result = new double[length];
        int at = 0;
        for (double[] wave : waves) {
            System.arraycopy(wave, 0, result, at, wave.length);
            at += wave.length;
        }
        return result;
    }
}
