package duckkitchen.ui.art;

import duckkitchen.logic.creature.FishSpecies;
import duckkitchen.logic.fishing.Dive;
import duckkitchen.logic.game.GameClock;
import duckkitchen.ui.menu.Place;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;

/**
 * What moves in a sea behind everything that can be caught: light from above, bubbles, weeds on the
 * floor, schools of little fish, jellyfish and something big far away. None of it can be hooked.
 */
public final class SeaLife {

    private static final double VIEW_W = 960;
    private static final double VIEW_H = 540;
    /** The water begins just under the surface line painted on the sea. */
    private static final double SURFACE = 24;

    private SeaLife() {
    }

    /**
     * Draws the life of a sea, in the pixels of the whole sea.
     *
     * @param g where to draw, already moved by the camera
     * @param place which sea
     * @param phase time of day, which colours the light
     * @param camX left edge of the view
     * @param camY top edge of the view
     * @param time seconds passed, which moves everything
     */
    public static void draw(GraphicsContext g, Place place, GameClock.Phase phase, double camX,
            double camY, double time) {
        bigShadows(g, place, time);
        schools(g, place, camY, time);
        light(g, place, phase, camX, camY, time);
        jellyfish(g, place, camY, time);
        motes(g, place, camX, camY, time);
        weeds(g, place, camY, time);
    }

    private static void light(GraphicsContext g, Place place, GameClock.Phase phase, double camX,
            double camY, double time) {
        String hex = place == Place.GLOWING_DEEP ? "#8c78ff"
                : phase == GameClock.Phase.EVENING ? "#ffd0a0" : "#fff8d0";
        double strength = (phase == GameClock.Phase.NIGHT ? 0.45 : 1) * (1 - 0.5 * camY / Dive.DEPTH);
        double top = Math.max(SURFACE, camY);
        double bottom = camY + VIEW_H;
        for (int i = 0; i < 6; i++) {
            // the shafts slide past at half the speed of the view, so they look far off
            double x = camX - 100 + wrap(180 + i * 210 + Math.sin(time * 0.8 + i * 1.7) * 60 - camX * 0.5,
                    1260);
            g.setFill(Color.web(hex, (0.07 + 0.05 * Math.sin(time * 1.4 + i)) * strength));
            g.fillPolygon(new double[] {x, x + 50, x - 90, x - 170},
                    new double[] {top, top, bottom, bottom}, 4);
        }
    }

    /** A whale by the coral, a whale shark over the wreck, mantas in the glowing deep. */
    private static void bigShadows(GraphicsContext g, Place place, double time) {
        double[] depths = {260, 1250, 2300, 3200};
        BigShadow.Kind kind = switch (place) {
            case CORAL_ISLAND -> BigShadow.Kind.WHALE;
            case SHIPWRECK_BAY -> BigShadow.Kind.WHALE_SHARK;
            case GLOWING_DEEP -> BigShadow.Kind.MANTA;
        };
        g.save();
        g.setImageSmoothing(false);
        g.setGlobalAlpha(0.42);
        for (int i = 0; i < depths.length; i++) {
            double x = Dive.WIDTH + 100 - (time * 60 + i * 1300) % 2600;
            double y = depths[i] + Math.sin(time * 0.6 + i) * 14;
            Image art = BigShadow.image(kind, (int) (time * 5 + i * 2) % BigShadow.FRAMES,
                    place == Place.GLOWING_DEEP);
            // every other one swims farther off, so smaller
            double cell = i % 2 == 0 ? 3 : 2;
            g.drawImage(art, x, y - art.getHeight() * cell / 2, art.getWidth() * cell,
                    art.getHeight() * cell);
        }
        g.restore();
    }

    private static void schools(GraphicsContext g, Place place, double camY, double time) {
        double[] depths = {400, 1000, 1700, 2450, 3150};
        Image art = Sprites.creature(place == Place.SHIPWRECK_BAY ? FishSpecies.ANCHOVY : FishSpecies.SARDINE,
                0);
        double wide = 34;
        double high = wide * art.getHeight() / art.getWidth();
        g.save();
        g.setImageSmoothing(false);
        g.setGlobalAlpha(place == Place.GLOWING_DEEP ? 0.7 : 0.55);
        for (int s = 0; s < depths.length; s++) {
            if (Math.abs(depths[s] - camY - VIEW_H / 2) > VIEW_H) {
                continue;
            }
            boolean right = s % 2 == 0;
            for (int i = 0; i < 16; i++) {
                double swum = (time * 70 + i * 37 + i * i * 3 + s * 700) % 2200;
                double x = right ? swum - 140 : Dive.WIDTH + 140 - swum;
                double y = depths[s] + i % 5 * 22 + Math.sin(time * 2 + i) * 8;
                // the picture looks to the left
                g.drawImage(art, right ? x + wide : x, y, right ? -wide : wide, high);
            }
        }
        g.restore();
    }

    private static void jellyfish(GraphicsContext g, Place place, double camY, double time) {
        boolean glow = place == Place.GLOWING_DEEP;
        for (int i = 0; i < 9; i++) {
            double x = 60 + (i * 701 + 240) % 1800 + Math.sin(time * 0.7 + i) * 30;
            double y = 300 + i * 390 + Math.sin(time * 1.6 + i * 2) * 26;
            if (y < camY - 80 || y > camY + VIEW_H + 40) {
                continue;
            }
            double squeeze = Math.sin(time * 3.2 + i * 2) * 6;
            g.setFill(Color.web(glow ? "#70f0e0" : "#ffb8e0", 0.8));
            g.fillArc(x - 24 - squeeze, y - 20, 48 + squeeze * 2, 44, 0, 180, ArcType.ROUND);
            for (int leg = -2; leg <= 2; leg++) {
                for (int k = 0; k < 8; k++) {
                    dot(g, x + leg * 9 + Math.sin(time * 3 + k * 0.7 + leg) * 5, y + 4 + k * 6, 3,
                            glow ? "#b8fff4" : "#ffd8ee", 0.8);
                }
            }
        }
    }

    private static void motes(GraphicsContext g, Place place, double camX, double camY, double time) {
        boolean glow = place == Place.GLOWING_DEEP;
        for (int i = 0; i < 60; i++) {
            double x = camX + wrap(i * 167 + Math.sin(time + i) * 20 - camX, VIEW_W);
            double y = camY + wrap(i * 97 - time * (18 + i % 4 * 9) - camY, VIEW_H + 20);
            if (y < SURFACE) {
                continue;
            }
            if (i % 3 == 0) {
                int size = 6 + i % 2 * 3;
                g.setStroke(Color.web("#e8fcff", 0.8));
                g.setLineWidth(3);
                g.strokeOval(x, y, size, size);
            } else {
                dot(g, x, y, 3, glow ? i % 2 == 0 ? "#80ffe8" : "#e0a8ff" : "#f0fcff",
                        0.4 + 0.5 * Math.sin(time * 3 + i));
            }
        }
    }

    /** Weeds that sway on the floor of the sea. */
    private static void weeds(GraphicsContext g, Place place, double camY, double time) {
        // just above the hint strip when the view is at its lowest
        double floor = Dive.DEPTH + 30;
        if (camY + VIEW_H < floor - 160) {
            return;
        }
        String[] colours = switch (place) {
            case CORAL_ISLAND -> new String[] {"#ec6c9c", "#48b070", "#f89850"};
            case SHIPWRECK_BAY -> new String[] {"#4c8c58", "#7c9c48", "#3c7868"};
            case GLOWING_DEEP -> new String[] {"#5ce0d0", "#c48cff", "#6c9cf8"};
        };
        for (int w = 0; w < 14; w++) {
            double x = 50 + w * 137 + w * 37 % 60;
            String hex = colours[w % colours.length];
            // the whole outline first, so no joint cuts the green above it
            for (int ink = 1; ink >= 0; ink--) {
                for (int i = 0; i < 9 + w * 5 % 6; i++) {
                    double sway = x + Math.sin(time * 1.6 + w + i * 0.3) * i * 0.45;
                    double y = floor - i * 6;
                    String colour = ink == 1 ? "#1d1420" : hex;
                    dot(g, sway - ink * 3, y - ink * 3, 6 + ink * 6, colour, 1);
                    if (i % 3 == 2) {
                        double leaf = sway + (i % 2 == 0 ? 6 : -6);
                        dot(g, leaf - ink * 3, y - ink * 3, 6 + ink * 6, colour, 1);
                    }
                }
            }
        }
    }

    /** One square on the pixel grid of the sea. */
    private static void dot(GraphicsContext g, double x, double y, double size, String hex, double alpha) {
        g.setFill(Color.web(hex, Math.clamp(alpha, 0, 1)));
        g.fillRect(Math.floor(x / 3) * 3, Math.floor(y / 3) * 3, size, size);
    }

    private static double wrap(double value, double span) {
        return (value % span + span) % span;
    }
}
