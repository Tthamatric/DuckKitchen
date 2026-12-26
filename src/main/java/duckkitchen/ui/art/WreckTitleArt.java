package duckkitchen.ui.art;

import static duckkitchen.ui.art.DeepMap.finish;
import static duckkitchen.ui.art.GearArt.rod3;
import static duckkitchen.ui.art.GearArt.slab3;
import static duckkitchen.ui.art.GearParts.SHADOW;
import static duckkitchen.ui.art.GearParts.bez;
import static duckkitchen.ui.art.GearParts.mark;
import static duckkitchen.ui.art.PlaceProps.egg;
import static duckkitchen.ui.art.TitleArt.dab;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

/**
 * The Shipwreck Bay title: a lighthouse with its sweeping beam, a wreck with a sailor's bones
 * waving from the rail, and a small ghost that keeps the duck company.
 */
final class WreckTitleArt {

    private static final String INK = "#241c34";

    private WreckTitleArt() {
    }

    /** Where the sun stands and where the sea begins, in screen pixels. */
    private static final int SUN = 876;
    private static final int HORIZON = 294;

    /** The sea, the lighthouse and the wreck, drawn before the pier. */
    static void behind(GraphicsContext g, double t, boolean snowy) {
        sea(g, t);
        fog(g, t, 270, 0.30, 7);
        dutchman(g, t);
        far(g, t);
        beam(g, t);
        double ride = Math.round(TitleArt.wave(t, 1, 0));
        TitleArt.seat(g, TitleArt.frame("far wreck", snowy, t, WreckTitleArt::farWreck), 221, 139 + ride, 5, t,
                false);
        g.drawImage(TitleArt.frame("far bones", false, t, WreckTitleArt::farBones).image(),
                (221 + 5) * 3, (80 + ride + 12) * 3, 78, 102);
        perched(g, t, (221 + 31) * 3, (80 + ride + 3) * 3 + 6, t % 4 > 2.6);
        perched(g, t + 1.7, (221 + 72) * 3, (80 + ride + 32) * 3 + 3, true);
        gulls(g, t);
        fog(g, t, 414, 0.20, 3);
    }

    /** What floats, lurks and haunts, drawn in front of everything on the pier. */
    static void front(GraphicsContext g, double t) {
        TitleArt.seat(g, TitleArt.frame("tentacle a", false, t, at -> tentacle(at, 1)), 197, 165, 5, t, false);
        catcher(g, t);
        double lift = Math.round(TitleArt.wave(t, 1, 4) * 2) * 2;
        afloat(g, t, TitleArt.frame("sea bottle", false, 0, at -> bottle()).image(), 318, 520 + lift, 3, 3);
        haunt(g, 70, 158, t);
    }

    /**
     * The kraken's second arm. Once in a while a fish leaps past it: the arm curls over the fish, drags
     * it far down under the water until it is lost to sight, and comes back up alone.
     */
    private static void catcher(GraphicsContext g, double t) {
        double u = SettingsSea.strike(t, 10, 0.5);
        boolean on = u >= 0 && u < 4.9;
        double pulled = !on ? 0 : u < 3.8 ? SettingsSea.ease((u - 1.5) / 2.0) : 1 - SettingsSea.ease((u - 3.8));
        int down = (int) Math.round(pulled * 52); // cells
        SettingsSea.Prey prey = SettingsSea.prey(t, 10);
        TitleArt.Frame arm = TitleArt.frame("tentacle b", false, t, at -> tentacle(at, -1));
        double leap = Math.min(1, u / 0.9);
        int grip = 837 + sway(t, -1);
        double x = 758 + leap * (grip - prey.middle() - 758);
        double y = u < 0.9 ? 515 - 131 * leap - Math.sin(leap * Math.PI) * 46
                : 384 + down * 3 + (int) (u * 9) % 2 * 3; // it struggles
        boolean fish = on && u < 3.7;
        TitleArt.seat(g, arm, 268, 170, 5 + down, t, false);
        if (fish) {
            g.save();
            g.beginPath();
            g.rect(0, 0, 960, 510); // above the water
            g.clip();
            SettingsSea.swimmer(g, prey.species(), prey.skin(), x, y, prey.wide(), true, 1, t);
            g.restore();
        }
        Image band = TitleArt.frame("grip left", false, 0, at -> grip(-1)).image();
        boolean held = fish && u > 0.9;
        if (held) {
            g.save();
            g.beginPath();
            g.rect(0, 0, 960, 510);
            g.clip();
            CellGrid.stamp(g, band, grip - 24, 354 + down * 3, 3);
            g.restore();
        }
        if (!on) {
            return;
        }
        // under the surface the arm and the fish still show, dimmer the deeper they go
        double dim = 1 - SettingsSea.ease((u - 2.9) / 0.8);
        if (dim > 0) {
            g.save();
            g.beginPath();
            g.rect(0, 510, 960, 30);
            g.clip();
            g.setGlobalAlpha(0.4 * dim);
            g.drawImage(arm.image(), 804, 351 + down * 3, arm.grid().wide * 3, arm.grid().high * 3);
            g.setGlobalAlpha(1);
            if (fish) {
                SettingsSea.swimmer(g, prey.species(), prey.skin(), x, y, prey.wide(), true, 0.7 * dim, t);
            }
            if (held) {
                g.setGlobalAlpha(0.5 * dim);
                CellGrid.stamp(g, band, grip - 24, 354 + down * 3, 3);
                g.setGlobalAlpha(1);
            }
            g.restore();
        }
        // water thrown up where the fish leaves, where it is taken under, and as the arm returns
        double[][] splashes = {{758, u}, {846, u - 2.3}, {846, u - 3.9}};
        for (double[] splash : splashes) {
            double age = splash[1] / 0.8;
            for (int k = 0; age >= 0 && age < 1 && k < 14; k++) {
                g.setFill(Color.web("#f4fcff", 0.9 * (1 - age)));
                g.fillRect(Math.floor((splash[0] + Math.cos(k * 2.4) * (8 + age * 46)) / 3) * 3,
                        Math.floor((510 - Math.sin(age * Math.PI) * (8 + k % 5 * 9)) / 3) * 3, 6, 6);
            }
        }
    }

    /**
     * Something afloat: its picture stands on the water line, its lowest rows show faintly through the
     * water and foam washes round it.
     */
    private static void afloat(GraphicsContext g, double t, Image image, double left, double water, int px,
            int under) {
        int wide = (int) image.getWidth();
        int cut = (int) image.getHeight() - under;
        g.drawImage(image, 0, 0, wide, cut, left, water - cut * px, wide * px, cut * px);
        g.save();
        for (int row = 0; row < under; row++) {
            g.setGlobalAlpha(0.45 * (1 - row / (double) under));
            double shift = Math.round(Math.sin(t * Math.PI + row) * 0.8) * px;
            g.drawImage(image, 0, cut + row, wide, 1, left + shift, water + row * px, wide * px, px);
        }
        g.restore();
        for (int i = 0; i < 12; i++) {
            double life = (t * 0.5 + TitleWeather.rnd(i, 61)) % 1;
            double side = i % 2 == 0 ? TitleWeather.rnd(i, 62) * 0.3 : 0.7 + TitleWeather.rnd(i, 62) * 0.3;
            double x = left + side * wide * px + (side - 0.5) * life * 20;
            g.setFill(Color.web("#f4fcff", Math.sin(life * Math.PI) * 0.8));
            g.fillRect(Math.floor(x / 3) * 3, Math.floor((water + i % 3 * 3) / 3) * 3, 9, 3);
        }
    }

    private static int bob(double t, double phase) {
        return (int) Math.round(TitleArt.wave(t, 1, phase));
    }

    /** Deeper, greener water than the evening sky, and the low sun's path glittering across it. */
    private static void sea(GraphicsContext g, double t) {
        for (int y = HORIZON; y < 540; y += 6) {
            double deep = (y - HORIZON) / (540.0 - HORIZON);
            g.setFill(Color.web("#0c5c6c", 0.26 + 0.28 * deep));
            g.fillRect(0, y, 960, 6);
        }
        for (int i = 0; i < 300; i++) {
            double deep = TitleWeather.rnd(i, 31);
            double y = HORIZON + 3 + deep * deep * (540 - HORIZON);
            double spread = 14 + (y - HORIZON) * 0.42;
            double side = TitleWeather.rnd(i, 32) - TitleWeather.rnd(i, 33);
            double x = SUN + side * spread + Math.round(TitleArt.wave(t, 1, i) * 2) * 3;
            double lit = 0.5 + 0.5 * TitleArt.wave(t, 2, i * 1.7);
            g.setFill(Color.web(i % 5 == 0 ? "#fff8d0" : i % 2 == 0 ? "#ffd070" : "#f89858",
                    0.25 + 0.75 * lit * (1 - 0.4 * Math.abs(side))));
            g.fillRect(Math.floor(x / 3) * 3, Math.floor(y / 3) * 3, 6 + (int) (deep * 5) * 3, 3);
        }
    }

    /** Thin bands of mist drifting by. */
    private static void fog(GraphicsContext g, double t, double y, double strength, int seed) {
        for (int i = 0; i < 7; i++) {
            double wide = 150 + TitleWeather.rnd(i, seed) * 170;
            double x = (TitleWeather.rnd(i, seed + 1) * 1300 + t * (7 + i % 3 * 4)) % 1300 - 300;
            double high = y + TitleWeather.rnd(i, seed + 2) * 30;
            for (int k = 0; k < 3; k++) {
                g.setFill(Color.web("#f4d4dc", strength * (0.5 + 0.25 * k)));
                g.fillRect(Math.floor((x + k * 18) / 3) * 3, Math.floor(high / 3) * 3 + k * 3,
                        Math.floor((wide - k * 36) / 3) * 3, 3);
                g.fillRect(Math.floor((x + k * 27) / 3) * 3, Math.floor(high / 3) * 3 - k * 3,
                        Math.floor((wide - k * 54) / 3) * 3, 3);
            }
        }
    }

    /** The lighthouse, well out to sea: smaller, paler, its foot near the horizon. */
    private static void far(GraphicsContext g, double t) {
        Image tower = TitleArt.frame("tall beacon", false, 0, at -> beacon()).image();
        double scale = tower.getHeight() / 52;
        // the tower itself, upside down and broken by the ripples
        g.save();
        for (int row = 0; row < 48; row++) {
            double shift = Math.round(Math.sin(t * Math.PI + row * 0.9) * (0.3 + row * 0.06)) * 3;
            g.setGlobalAlpha(0.38 * (1 - row / 52.0));
            g.drawImage(tower, 0, (51 - row) * scale, tower.getWidth(), scale, 564 + shift, 342 + row * 3, 111, 3);
        }
        g.restore();
        g.drawImage(tower, 564, 186, 111, 156);
    }

    /** The lighthouse out on its rock: door, windows, gallery rail and lamp. */
    private static CellGrid beacon() {
        CellGrid g = new CellGrid(37, 52);
        egg(g, "#5c4c6c", 18.5, 48.4, 16, 4.2);
        egg(g, "#7c6c8c", 9.5, 47, 6.4, 4);
        egg(g, "#8c7c9c", 27.5, 47.4, 7, 3.6);
        slab3(g, "#f4e4d4", 13.6, 18.6, 23.4, 18.6, 26, 47, 11, 47);
        slab3(g, "#c83c48", 12.8, 26, 24.2, 26, 24.8, 32, 12.2, 32);
        slab3(g, "#c83c48", 11.8, 38.4, 25.2, 38.4, 25.6, 43.4, 11.4, 43.4);
        slab3(g, "#7c4c30", 15.6, 47, 15.6, 41, 18.5, 38.4, 21.4, 41, 21.4, 47);
        egg(g, "#6cb8d8", 18.5, 22.4, 1.8, 2.2);
        egg(g, "#6cb8d8", 18.5, 35.2, 1.8, 2.2);
        slab3(g, "#3c2c4c", 9.6, 16, 27.4, 16, 26, 19.4, 11, 19.4);
        slab3(g, "#ffe478", 13.6, 10, 23.4, 10, 23.4, 16, 13.6, 16);
        slab3(g, "#c83c48", 12.4, 10, 18.5, 3.6, 24.6, 10);
        rod3(g, "#f0bc30", false, 18.5, 0.8, 0.9, 18.5, 3.6, 0.9);
        finish(g, "#2c1c38");
        // the rail round the gallery and the bars of the lamp room
        int iron = Solid.c("#2c1c38");
        g.box(9, 13, 5, 1, iron);
        g.box(24, 13, 5, 1, iron);
        for (int x : new int[] {9, 12, 25, 28}) {
            g.box(x, 13, 1, 3, iron);
        }
        for (int x : new int[] {16, 20}) {
            g.box(x, 10, 1, 6, Solid.c("#a8702c"));
        }
        g.box(14, 11, 1, 3, Solid.c("#ffffff"));
        g.put(19, 43, Solid.c("#ffe478"));
        return g;
    }

    /**
     * The lamp turning. Seen from the shore its light does not paint a patch on the sea: the water
     * mirrors the lamp itself, as a narrow broken column running down towards the viewer, which flares
     * each time the beam swings round to face this way.
     */
    private static void beam(GraphicsContext g, double t) {
        double x = 618;
        double y = 224;
        double turn = TitleArt.wave(t, 1, 0);
        for (int i = 1; i <= 3; i++) {
            double spread = 3 + i * 7;
            double end = x + turn * 260;
            g.setFill(new LinearGradient(x, 0, end + 0.001, 0, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#fff4b0", 0.22)), new Stop(1, Color.web("#fff4b0", 0))));
            g.fillPolygon(new double[] {x, end, end}, new double[] {y, y - spread, y + spread}, 3);
        }
        double flare = Math.pow(1 - Math.abs(turn), 3);
        TitleWeather.halo(g, x, y, 20 + 46 * flare, Color.web("#fff0a0"), 0.35 + 0.4 * flare);
        // the mirror point lies as far below the waterline as the lamp stands above it
        double mirror = 342 + (342 - y);
        for (int k = 0; k < 36; k++) {
            double at = 348 + k * 5;
            double off = (at - mirror) / 62;
            double flick = 0.5 + 0.5 * TitleArt.wave(t, 3, k * 2.3);
            if (flick < 0.22) {
                continue;
            }
            double wide = (3 + (at - 330) * 0.11) * (0.4 + flick);
            double sway = TitleArt.wave(t, 1, k * 0.9) * (1 + (at - 330) * 0.06);
            g.setFill(Color.web(k % 4 == 0 ? "#fffbe0" : "#ffd060",
                    Math.min(1, Math.exp(-off * off) * (0.3 + 0.55 * flick + 0.3 * flare))));
            g.fillRect(Math.floor((x + sway - wide / 2) / 3) * 3, Math.floor(at / 3) * 3,
                    Math.floor(wide / 3) * 3 + 3, 3);
        }
    }

    /** Three gulls wheeling round the masts. */
    private static void gulls(GraphicsContext g, double t) {
        for (int i = 0; i < 3; i++) {
            double a = t * Math.PI / 4 + i * Math.PI * 2 / 3;
            int beat = ((int) (t * 5) + i) % 4;
            Image bird = TitleArt.frame("far flier " + beat, false, 0, at -> flier(beat)).image();
            // it faces the way it is flying
            double wide = bird.getWidth() * 2 * (Math.sin(a) > 0 ? -1 : 1);
            double x = 786 + Math.cos(a) * (86 + i * 15);
            double y = 246 + Math.sin(a) * (22 + i * 6);
            g.drawImage(bird, Math.floor((x - wide / 2) / 2) * 2, Math.floor(y / 2) * 2 - 20, wide,
                    bird.getHeight() * 2);
        }
    }

    /** How far off the wreck lies: everything aboard her is drawn this much smaller. */
    private static final double K = 0.84;

    private static double[] s(double... v) {
        double[] out = v.clone();
        for (int i = 0; i < out.length; i++) {
            out[i] *= K;
        }
        return out;
    }

    private static void oval(CellGrid g, String hex, double x, double y, double rx, double ry) {
        egg(g, hex, x * K, y * K, rx * K, ry * K);
    }

    private static void spot(CellGrid g, String hex, double x, double y, double rx, double ry) {
        dab(g, hex, x * K, y * K, rx * K, ry * K);
    }

    /** A gull on the wing, facing right: {@code beat} 0 wings high, 1 and 3 half raised, 2 swept down. */
    private static CellGrid flier(int beat) {
        CellGrid g = new CellGrid(31, 27);
        double tip = beat == 0 ? 1 : beat == 2 ? 29 : 7;
        double mid = beat == 0 ? 6 : beat == 2 ? 24 : 9;
        // far wing behind, then tail, body, head and bill, and the near wing over them
        slab3(g, "#7c849c", s(18, 15, 22, mid, 29, tip + 2, 25, mid + 4, 24, 17));
        slab3(g, "#e4e8f4", s(11, 15, 3, 13, 5, 16, 3, 19, 11, 18));
        oval(g, "#fcfcff", 18, 16, 8.4, 4);
        oval(g, "#fcfcff", 27, 14, 3.8, 3.6);
        slab3(g, "#f4b030", s(30, 13.6, 35, 15, 30, 16.6));
        slab3(g, "#a4aec8", s(13, 16, 9, mid, 2, tip, 13, mid - 1, 22, 15));
        finish(g, INK);
        slab3(g, "#24243c", s(2, tip, 7, mid - (mid - tip) * 0.5 - 1, 8, mid - (mid - tip) * 0.5 + 2));
        spot(g, "#181020", 28, 13.2, 0.8, 0.8);
        return g;
    }

    /** A resting gull, facing right. */
    private static CellGrid sitter() {
        CellGrid c = new CellGrid(26, 24);
        rod3(c, "#f4a030", false, s(13, 20, 0.9, 13, 26, 0.9));
        rod3(c, "#f4a030", false, s(18, 20, 0.9, 18, 26, 0.9));
        slab3(c, "#e4e8f4", s(9, 15, 1, 18, 3, 20, 10, 20));
        oval(c, "#f8f8ff", 15, 16, 8.4, 6);
        oval(c, "#f8f8ff", 20, 9, 5, 5);
        slab3(c, "#a8b0c8", s(9, 12, 18, 13, 16, 18, 8, 19, 3, 19));
        slab3(c, "#f4b030", s(24, 8, 29, 10.4, 24, 12));
        finish(c, INK);
        slab3(c, "#2c2c44", s(3, 19, 8, 16, 9, 19));
        spot(c, "#181020", 22, 7.6, 1.1, 1.1);
        spot(c, "#ffffff", 21.4, 7, 0.4, 0.4);
        spot(c, "#f4a0b8", 20.4, 11, 1, 0.6);
        spot(c, "#f4a030", 13, 26.6, 2, 0.6);
        spot(c, "#f4a030", 18, 26.6, 2, 0.6);
        return c;
    }

    /** A gull standing with its feet at a point; {@code about} turns the whole bird to face left. */
    private static void perched(GraphicsContext g, double t, double x, double y, boolean about) {
        Image gull = TitleArt.frame("far sitter", false, 0, at -> sitter()).image();
        double nod = t % 4 > 1.9 && t % 4 < 2.2 ? 2 : 0;
        g.drawImage(gull, about ? x + 26 : x - 26, y - 46 + nod, about ? -52 : 52, 48);
    }

    /** The Flying Dutchman: she fades in and out of the mist, her drowned crew's souls circling. */
    private static void dutchman(GraphicsContext g, double t) {
        double lift = Math.round(TitleArt.wave(t, 1, 2) * 1.5) * 3;
        // out on the sea beyond the wreck, so drawn at two pixels a cell instead of three
        double left = 196;
        double water = 322;
        double here = 0.93 + 0.07 * TitleArt.wave(t, 0.5, 0);
        TitleWeather.halo(g, left + 84, water - 62 + lift, 100, Color.web("#38e8a0"), 0.20 * here);
        TitleWeather.halo(g, left + 84, water - 100 + lift, 80, Color.web("#102830"), 0.30);
        Image ship = TitleArt.frame("dutchman", false, t, WreckTitleArt::ghostShip).image();
        g.save();
        g.setGlobalAlpha(here);
        g.drawImage(ship, left, water - 66 * 2 + lift, 84 * 2, 72 * 2);
        double scale = ship.getHeight() / 72;
        for (int row = 0; row < 26; row++) {
            double shift = Math.round(Math.sin(t * Math.PI + row * 0.8) * (0.3 + row * 0.08)) * 2;
            g.setGlobalAlpha(0.32 * here * (1 - row / 26.0));
            g.drawImage(ship, 0, (65 - row) * scale, ship.getWidth(), scale, left + shift, water + row * 2 + lift,
                    84 * 2, 2);
        }
        g.restore();
        for (int i = 0; i < 4; i++) {
            double a = t * Math.PI / 4 + i * Math.PI / 2;
            double x = left + 86 + Math.cos(a) * 96;
            double y = water - 62 + lift + Math.sin(a) * 40 + i * 4 - 6 + Math.round(TitleArt.wave(t, 2, i)) * 2;
            int sway = (int) Math.round(TitleArt.wave(t, 2, i * 1.7));
            Image wraith = TitleArt.frame("sailor " + sway, false, 0, at -> spirit(sway)).image();
            TitleWeather.halo(g, x, y, 14, Color.web("#60ffc0"), 0.4 * here);
            g.save();
            g.setGlobalAlpha(0.8 * here);
            g.drawImage(wraith, Math.floor(x / 2) * 2 - 14, Math.floor(y / 2) * 2 - 16, 30, 34);
            g.restore();
        }
        for (int i = 0; i < 44; i++) {
            double drift = (t / 8 + TitleWeather.rnd(i, 67)) % 1;
            double x = left - 16 + drift * 200;
            double y = water - 9 + TitleWeather.rnd(i, 68) * 30;
            g.setFill(Color.web(i % 3 == 0 ? "#60ffc0" : "#c0f8e8", Math.sin(drift * Math.PI) * 0.5));
            g.fillRect(Math.floor(x / 3) * 3, Math.floor(y / 3) * 3, 12 + i % 4 * 6, 3);
        }
    }

    static CellGrid ghostShip(double t) {
        CellGrid g = new CellGrid(84, 72);
        String sail = "#6ca890";
        String torn = "#88c4a8";
        String wood = "#2c4c52";
        String mastWood = "#0e1c24";
        double flap = TitleArt.wave(t, 2, 0) * 1.8;
        for (int[] mast : new int[][] {{22, 12}, {43, 3}, {62, 14}}) {
            rod3(g, mastWood, false, mast[0], mast[1], 1.2, mast[0] + 1, 52, 1.8);
        }
        // ragged sails hanging in strips
        slab3(g, torn, 33, 7, 54, 7, 58 + flap, 16, 55, 22, 52, 17, 49, 23, 46, 17, 42, 21, 39, 16,
                35 + flap, 22);
        slab3(g, sail, 29, 25, 58, 25, 64 + flap, 36, 60, 46, 57, 39, 53, 48, 49, 40, 44, 45, 40, 39,
                35, 47, 33, 39, 27 + flap, 44);
        slab3(g, torn, 11, 17, 33, 17, 32 + flap, 27, 30, 36, 27, 29, 24, 37, 20, 30, 17, 34, 14, 29,
                8 + flap, 34);
        slab3(g, torn, 53, 19, 72, 19, 77 + flap, 30, 73, 38, 70, 31, 66, 39, 63, 32, 58, 36, 55 + flap, 31);
        for (int[] yard : new int[][] {{31, 56, 7}, {27, 60, 25}, {9, 35, 17}, {51, 74, 19}}) {
            rod3(g, mastWood, false, yard[0], yard[2], 0.9, yard[1], yard[2], 0.9);
        }
        // a high ragged stern, a long hull, a ram of a bow
        slab3(g, wood, 3, 34, 7, 37, 10, 33, 13, 38, 19, 39, 21, 50, 52, 52, 62, 47, 80, 43, 72, 54, 66, 66,
                20, 66, 9, 57);
        slab3(g, "#122428", 12, 58, 70, 58, 66, 66, 20, 66);
        rod3(g, "#386c64", true, 4, 39, 1.3, 19, 41, 1.3);
        rod3(g, "#386c64", true, 21, 51, 1.2, 52, 53, 1.2);
        rod3(g, "#386c64", true, 62, 48, 1.2, 80, 44, 1.2);
        rod3(g, mastWood, false, 70, 46, 1.4, 83, 30, 0.7);
        slab3(g, "#101418", 44, 1, 58 + flap, 2, 53, 5, 59 + flap, 10, 44, 9);
        finish(g, "#06141a");
        // holes through canvas and hull
        for (int[] hole : new int[][] {{38, 12}, {50, 33}, {34, 32}, {19, 23}, {68, 25}, {44, 19}}) {
            for (int y = -3; y <= 3; y++) {
                for (int x = -2; x <= 2; x++) {
                    if (Math.abs(x) * 1.5 + Math.abs(y) <= 3) {
                        g.put(hole[0] + x, hole[1] + y, 0);
                    }
                }
            }
        }
        for (int x = 30; x <= 36; x += 3) {
            rod3(g, "#c8d8c0", false, x, 56, 0.7, x + 1, 64, 0.5);
        }
        // planking and seams along the hull, stitching down the sails
        for (int y : new int[] {43, 48, 54, 62}) {
            seam(g, "#0a1c22", 4, y - 2, 40, y + 1);
            seam(g, "#0a1c22", 40, y + 1, 80, y - 3);
        }
        for (int x = 14; x <= 66; x += 9) {
            seam(g, "#0a1c22", x, 55, x, 61);
            seam(g, "#0a1c22", x + 4, 63, x + 4, 66);
        }
        for (int[] c : new int[][] {{39, 8, 40, 21}, {48, 8, 49, 21}, {36, 26, 38, 40}, {52, 26, 54, 41},
                {17, 18, 16, 33}, {25, 18, 25, 33}, {60, 20, 60, 35}, {66, 20, 67, 36}}) {
            seam(g, "#3c7464", c[0], c[1], c[2], c[3]);
        }
        for (int[] patch : new int[][] {{42, 41}, {13, 24}, {70, 28}}) {
            g.box(patch[0], patch[1], 4, 3, Solid.c("#b0d8b8"));
            seam(g, "#2c5448", patch[0], patch[1], patch[0] + 3, patch[1] + 2);
        }
        // rail posts, a crow's nest, rope ladders, the anchor hung at the side
        for (int x = 24; x <= 60; x += 4) {
            g.line(x, 49, x, 51, 1, Solid.c("#5c9488"));
        }
        g.box(40, 9, 8, 3, Solid.c("#2c4c52"));
        g.box(40, 9, 8, 1, Solid.c("#5c9488"));
        for (int side : new int[] {-7, 7}) {
            seam(g, "#88b8a8", 43, 26, 43 + side, 50);
        }
        for (int y = 30; y <= 48; y += 4) {
            int wide = (y - 26) * 7 / 24;
            g.line(43 - wide, y, 43 + wide, y, 1, Solid.c("#88b8a8"));
        }
        g.line(65, 50, 65, 62, 1, Solid.c("#a8c8c0"));
        g.line(62, 59, 65, 62, 1, Solid.c("#a8c8c0"));
        g.line(68, 59, 65, 62, 1, Solid.c("#a8c8c0"));
        g.line(63, 53, 67, 53, 1, Solid.c("#a8c8c0"));
        // the skull on the mainsail
        dab(g, "#e8fff0", 46, 33, 5.6, 5);
        dab(g, "#e8fff0", 46, 38, 3.2, 2.4);
        for (int eye : new int[] {44, 48}) {
            dab(g, "#0c2420", eye, 33.4, 1.6, 1.8);
        }
        for (int x = 44; x <= 48; x += 2) {
            g.put(x, 39, Solid.c("#0c2420"));
        }
        dab(g, "#e8fff0", 50, 4, 1.6, 1.4);
        // green fire behind the ports, red eyes on the skull at her bow
        boolean flick = (int) (t * 6) % 2 == 0;
        for (int[] pane : new int[][] {{8, 43}, {14, 45}, {26, 57}, {41, 57}, {48, 57}, {55, 56}, {62, 54}}) {
            dab(g, "#06141a", pane[0], pane[1], 2.4, 2.4);
            dab(g, flick ? "#70ffb8" : "#b8ffd8", pane[0], pane[1], 1.2, 1.4);
        }
        figurehead(g, flick);
        for (int[] lamp : new int[][] {{5, 28}, {82, 34}}) {
            dab(g, "#30c888", lamp[0], lamp[1], 2, flick ? 3.4 : 2.6);
            dab(g, "#e0fff0", lamp[0], lamp[1] + 1, 0.8, 1);
        }
        rope(g, 43, 4, 5, 33);
        rope(g, 43, 4, 82, 31);
        rope(g, 22, 13, 4, 36);
        return g;
    }

    /** A line that only paints where there already is something to paint on. */
    private static void seam(CellGrid g, String hex, double x1, double y1, double x2, double y2) {
        for (double f = 0; f <= 1; f += 0.02) {
            int x = (int) Math.round(x1 + (x2 - x1) * f);
            int y = (int) Math.round(y1 + (y2 - y1) * f);
            if (g.get(x, y) != 0) {
                g.put(x, y, Solid.c(hex));
            }
        }
    }

    /** A drowned sailor's spirit: an upright green wraith with reaching arms and a ragged hem. */
    private static CellGrid spirit(int sway) {
        CellGrid g = new CellGrid(15, 17);
        g.oval(7.5, 5, 3.8, 4.4, Solid.c("#5cd8a8"));
        g.poly(Solid.c("#5cd8a8"), 3.8, 5.5, 11.2, 5.5, 11.8, 11.5, 12.6 + sway, 16, 10, 13, 8.8 + sway, 16.6,
                7.4, 13, 4.8 + sway, 15.4, 5, 12.4, 2.6 + sway, 14, 3.2, 11);
        g.poly(Solid.c("#5cd8a8"), 4.4, 7, 1, 6 - sway, 0, 8 - sway, 4, 10);
        g.poly(Solid.c("#5cd8a8"), 10.6, 7, 14, 6 + sway, 15, 8 + sway, 11, 10);
        g.oval(7.5, 5.2, 2.9, 3.4, Solid.c("#b8f8da"));
        g.outline(Solid.c("#0c4038"));
        g.box(5, 4, 2, 3, Solid.c("#06241e"));
        g.box(9, 4, 2, 3, Solid.c("#06241e"));
        return g;
    }

    /** A horned skull with its jaws open, riding the bow on a few bones of its neck. */
    private static void figurehead(CellGrid g, boolean flick) {
        DockArt.piece(g, m -> {
            for (int i = 0; i < 3; i++) {
                egg(m, "#d8dcc0", 66 + i * 2.2, 55 - i * 2, 1.9, 1.9);
            }
            rod3(m, "#a89878", false, bez(2.2, 0.6, 72, 41, 65, 40, 62, 33, 68, 30));
            rod3(m, "#a89878", false, bez(2, 0.6, 78, 40, 79, 34, 83, 35, 82, 30));
            egg(m, "#eef0d8", 75, 44.5, 6, 5.6);
            slab3(m, "#eef0d8", 73, 47, 83, 46, 82, 51, 73, 51);
            slab3(m, "#c8ccb0", 71, 52, 75, 54, 82, 53, 81, 57, 73, 57);
        });
        for (int eye : new int[] {73, 79}) {
            dab(g, "#06141a", eye, 44.5, 2.1, 2.3);
            dab(g, flick ? "#ff4858" : "#ff9098", eye, 45, 0.8, 0.8);
        }
        g.line(72, 40, 76, 42, 1, Solid.c("#06141a"));
        g.line(81, 40, 78, 42, 1, Solid.c("#06141a"));
        g.box(80, 48, 2, 2, Solid.c("#06141a"));
        g.box(73, 51, 9, 2, Solid.c("#06141a"));
        for (int x = 74; x <= 80; x += 2) {
            g.put(x, 51, Solid.c("#f8fce8"));
            g.put(x + 1, 52, Solid.c("#f8fce8"));
        }
    }

    /** How far the arm's hook has swayed at {@code t}, in pixels, in step with its cached picture. */
    static int sway(double t, int turn) {
        return (int) Math.round(TitleArt.wave((int) (t * 10) % 80 / 10.0, 1, turn) * 3) * 3;
    }

    /** The turn of an arm round a caught body: down over its middle and back underneath. */
    static CellGrid grip(int turn) {
        CellGrid g = new CellGrid(16, 22);
        double mid = turn < 0 ? 0 : 15;
        double side = turn < 0 ? 1 : -1;
        double[] loop = bez(2.1, 1.3, mid + side * 9, 3, mid + side * 6, 7, mid + side * 7, 15, mid + side * 11,
                18);
        rod3(g, "#a83420", true, loop);
        for (int i = 6; i <= 18; i += 6) {
            egg(g, "#f6c9a8", loop[i * 3] - side * 0.3, loop[i * 3 + 1], 0.6, 0.6);
        }
        finish(g, INK);
        return g;
    }

    /** One of the kraken's arms curling out of the water, drawn as its meat is; {@code turn} mirrors it. */
    static CellGrid tentacle(double t, int turn) {
        return tentacle(t, turn, 0);
    }

    /** The same arm with a longer root, {@code more} cells further down. */
    static CellGrid tentacle(double t, int turn, int more) {
        CellGrid g = new CellGrid(44, 58 + more);
        double sway = TitleArt.wave(t, 1, turn) * 3;
        double[] arm = bez(7.5, 3.8, 22 - turn * 2, 62 + more, 22 - turn * 16, 40 + more * 0.6, 22 + turn * 6 + sway, 30,
                22 + turn * 1 + sway, 13);
        double[] curl = bez(3.8, 1, 22 + turn + sway, 13, 22 - turn * 2 + sway, 1, 22 + turn * 15 + sway, 1,
                22 + turn * 13 + sway, 14);
        for (int i = 3; i <= 19; i += 4) {
            double x = arm[i * 3];
            double y = arm[i * 3 + 1];
            double r = arm[i * 3 + 2];
            slab3(g, "#6c1c18", x - turn * r * 0.6, y - 2.4, x - turn * (r + 4.2), y - 1.4, x - turn * r * 0.6,
                    y + 2.6);
        }
        rod3(g, "#a83420", true, arm);
        rod3(g, "#a83420", true, curl);
        for (int i = 2; i <= 22; i += 4) {
            double r = arm[i * 3 + 2];
            egg(g, "#f6c9a8", arm[i * 3] + turn * r * 0.55, arm[i * 3 + 1], r * 0.36, r * 0.36);
        }
        for (int i = 4; i <= 16; i += 6) {
            double r = curl[i * 3 + 2];
            egg(g, "#f6c9a8", curl[i * 3] + turn * r * 0.3, curl[i * 3 + 1] + r * 0.5, r * 0.4, r * 0.4);
        }
        finish(g, INK);
        return g;
    }

    /** A round green bottle bobbing upright-ish: cork, twine, and a rolled letter inside. */
    static CellGrid bottle() {
        CellGrid g = new CellGrid(18, 16);
        slab3(g, "#2c9c5c", 1.4, 11.4, 4, 8, 8, 6, 10, 6.3, 12.6, 3.4, 15, 5.8, 12, 8.4, 11.6, 10.7, 8, 14, 4.8,
                14.6, 2, 13.6);
        slab3(g, "#b88450", 13, 3.2, 15, 1.4, 17, 3.4, 15, 5.2);
        finish(g, INK);
        g.poly(Solid.c("#f4e2b0"), 3.6, 11, 7.8, 8.2, 9.6, 10.4, 5.4, 13.2);
        line(g, "#c83c48", new double[] {6, 10, 8, 12.6}, 0.5);
        line(g, "#d8fff0", new double[] {3, 10.6, 6, 8}, 0.4);
        return g;
    }

    private static void sparkle(CellGrid g, int x, int y, int r) {
        for (int i = -r; i <= r; i++) {
            g.put(x + i, y, Solid.c("#d8fff4"));
            g.put(x, y + i, Solid.c("#d8fff4"));
        }
    }

    private static void line(CellGrid g, String color, double[] ends, double r) {
        for (double f = 0; f <= 1; f += 0.02) {
            dab(g, color, ends[0] + (ends[2] - ends[0]) * f, ends[1] + (ends[3] - ends[1]) * f, r, r);
        }
    }

    static CellGrid lighthouse() {
        CellGrid g = new CellGrid(44, 68);
        egg(g, "#646c88", 22, 62, 20, 6);
        egg(g, "#808aa4", 14, 59, 9, 6);
        egg(g, "#9098b0", 31, 60, 10, 5.4);
        slab3(g, "#f4ecdc", 15, 23, 29, 23, 33, 58, 11, 58);
        slab3(g, "#e0484c", 14, 31, 30, 31, 30.8, 39, 13.2, 39);
        slab3(g, "#e0484c", 12.4, 47, 31.6, 47, 32.4, 54, 11.6, 54);
        slab3(g, "#7c4c30", 19, 58, 19, 50, 22, 48, 25, 50, 25, 58);
        egg(g, "#6cb8d8", 22, 27, 1.8, 2.2);
        egg(g, "#6cb8d8", 22, 43, 1.8, 2.2);
        slab3(g, "#4a4060", 11, 20, 33, 20, 32, 23.6, 12, 23.6);
        slab3(g, "#ffe478", 16, 11, 28, 11, 28, 20, 16, 20);
        slab3(g, "#e0484c", 13, 11, 16, 6, 22, 3, 28, 6, 31, 11);
        rod3(g, "#f0bc30", false, 22, 0.5, 0.9, 22, 3, 0.9);
        rod3(g, "#4a4060", false, 12, 16.5, 0.6, 16, 16.5, 0.6);
        rod3(g, "#4a4060", false, 28, 16.5, 0.6, 32, 16.5, 0.6);
        finish(g, INK);
        for (int y = 12; y < 20; y++) {
            g.put(20, y, Solid.c("#c89030"));
            g.put(24, y, Solid.c("#c89030"));
        }
        for (int x = 13; x <= 31; x += 3) {
            dab(g, "#4a4060", x, 18, 0.4, 2);
        }
        dab(g, "#ffffff", 18, 14, 0.8, 2);
        return g;
    }

    static CellGrid wreck(double t) {
        CellGrid g = new CellGrid(96, 76);
        double flap = TitleArt.wave(t, 2, 0) * 1.6;
        // main mast leaning, its torn sail, and the broken stump of the other
        rod3(g, "#7c4c30", false, 50, 52, 2.4, 37, 4, 1.5);
        rod3(g, "#7c4c30", false, 24, 18, 1.4, 59, 9, 1.4);
        slab3(g, "#e4d8c0", 27, 19, 56, 12, 58 + flap, 24, 55 + flap, 34, 51, 29, 48 + flap, 42, 43, 33,
                37 + flap, 39, 34, 30, 28 + flap, 34);
        rod3(g, "#7c4c30", false, 71, 52, 2.2, 77, 32, 1.6);
        slab3(g, "#7c4c30", 75, 33, 77, 27, 78, 31, 81, 29, 80, 34);
        // hull: raised stern, rail, a long belly
        slab3(g, "#9a5c38", 5, 36, 21, 40, 24, 49, 42, 45, 47, 54, 54, 46, 72, 48, 74, 40, 91, 37, 85, 58,
                76, 68, 20, 70, 9, 56);
        slab3(g, "#6c3c28", 10, 57, 87, 54, 76, 68, 20, 70);
        rod3(g, "#c88c50", true, 5, 37, 1.6, 21, 41, 1.6);
        rod3(g, "#c88c50", true, 74, 41, 1.6, 91, 38, 1.6);
        // the hole stove in, its ribs showing
        slab3(g, "#281820", 45, 53, 52, 49, 58, 54, 65, 52, 63, 60, 68, 66, 55, 63, 47, 66, 49, 59);
        for (int x = 51; x <= 61; x += 5) {
            rod3(g, "#8c5434", false, x, 52, 0.9, x + 2, 63, 0.9);
        }
        for (int[] p : new int[][] {{19, 51}, {29, 54}, {78, 50}}) {
            egg(g, "#c88c50", p[0], p[1], 3.2, 3.2);
            egg(g, "#281820", p[0], p[1], 2, 2);
        }
        // weed hung over the side and rocks under it
        rod3(g, "#3c9c70", false, bez(1.8, 0.8, 34, 48, 30, 56, 38, 60, 33, 67));
        rod3(g, "#3c9c70", false, bez(1.6, 0.7, 82, 41, 85, 48, 79, 52, 82, 59));
        egg(g, "#646c88", 13, 70, 11, 5);
        egg(g, "#808aa4", 78, 69, 14, 6);
        egg(g, "#9098b0", 66, 72, 7, 3.6);
        // a gull that has made the stern its own
        egg(g, "#f4f4fc", 87, 31, 4, 3);
        egg(g, "#f4f4fc", 84, 28, 2.4, 2.4);
        slab3(g, "#f0a830", 82, 28, 79, 29, 82, 30);
        slab3(g, "#9098b0", 86, 30, 93, 30, 89, 33);
        finish(g, INK);
        mark(g, SHADOW, 0.6, 11, 49, 43, 52);
        mark(g, SHADOW, 0.6, 67, 50, 86, 46);
        mark(g, SHADOW, 0.6, 12, 63, 44, 65);
        mark(g, SHADOW, 0.6, 70, 62, 81, 61);
        rope(g, 37, 6, 6, 36);
        rope(g, 37, 6, 90, 37);
        dab(g, "#181020", 83.5, 27.5, 0.5, 0.5);
        return g;
    }

    /** The wreck as the bay title sees her: farther off, redrawn smaller rather than shrunk. */
    static CellGrid farWreck(double t) {
        CellGrid g = new CellGrid(81, 64);
        double flap = TitleArt.wave(t, 2, 0) * 1.6;
        rod3(g, "#7c4c30", false, s(50, 52, 2.4, 37, 4, 1.5));
        rod3(g, "#7c4c30", false, s(24, 18, 1.4, 59, 9, 1.4));
        slab3(g, "#e4d8c0", s(27, 19, 56, 12, 58 + flap, 24, 55 + flap, 34, 51, 29, 48 + flap, 42, 43, 33,
                37 + flap, 39, 34, 30, 28 + flap, 34));
        rod3(g, "#7c4c30", false, s(71, 52, 2.2, 77, 32, 1.6));
        slab3(g, "#7c4c30", s(75, 33, 77, 27, 78, 31, 81, 29, 80, 34));
        slab3(g, "#9a5c38", s(5, 36, 21, 40, 24, 49, 42, 45, 47, 54, 54, 46, 72, 48, 74, 40, 91, 37, 85, 58,
                76, 68, 20, 70, 9, 56));
        slab3(g, "#6c3c28", s(10, 57, 87, 54, 76, 68, 20, 70));
        rod3(g, "#c88c50", true, s(5, 37, 1.6, 21, 41, 1.6));
        rod3(g, "#c88c50", true, s(74, 41, 1.6, 91, 38, 1.6));
        slab3(g, "#281820", s(45, 53, 52, 49, 58, 54, 65, 52, 63, 60, 68, 66, 55, 63, 47, 66, 49, 59));
        for (int x = 51; x <= 61; x += 5) {
            rod3(g, "#8c5434", false, s(x, 52, 0.9, x + 2, 63, 0.9));
        }
        for (int[] p : new int[][] {{19, 51}, {29, 54}, {78, 50}}) {
            oval(g, "#c88c50", p[0], p[1], 3.2, 3.2);
            oval(g, "#281820", p[0], p[1], 2, 2);
        }
        rod3(g, "#3c9c70", false, s(bez(1.8, 0.8, 34, 48, 30, 56, 38, 60, 33, 67)));
        rod3(g, "#3c9c70", false, s(bez(1.6, 0.7, 82, 41, 85, 48, 79, 52, 82, 59)));
        oval(g, "#646c88", 13, 70, 11, 5);
        oval(g, "#808aa4", 78, 69, 14, 6);
        oval(g, "#9098b0", 66, 72, 7, 3.6);
        finish(g, INK);
        mark(g, SHADOW, 0.6, 9, 41, 36, 44);
        mark(g, SHADOW, 0.6, 56, 42, 72, 39);
        mark(g, SHADOW, 0.6, 10, 53, 37, 55);
        mark(g, SHADOW, 0.6, 59, 52, 68, 51);
        rope(g, 31, 5, 5, 30);
        rope(g, 31, 5, 76, 31);
        return g;
    }

    /** Her sailor, drawn to the same size. */
    static CellGrid farBones(double t) {
        CellGrid g = new CellGrid(26, 34);
        String bone = "#f4ecd8";
        double swing = TitleArt.wave(t, 1, 0) * 2;
        rod3(g, bone, false, s(14, 14, 1.3, 14, 24, 1.3));
        for (int y = 16; y <= 20; y += 2) {
            rod3(g, bone, false, s(10, y + 0.6, 0.9, 18, y, 0.9));
        }
        oval(g, bone, 14, 23.5, 4, 2);
        rod3(g, bone, false, s(bez(1.1, 1, 10, 16, 6, 19, 6, 23, 8, 25)));
        rod3(g, bone, false, s(bez(1.1, 1, 18, 16, 23, 17, 24, 13, 25, 9 + swing * 0.5)));
        oval(g, bone, 25, 8 + swing * 0.5, 1.8, 1.8);
        for (int side = 0; side < 2; side++) {
            double sway = side == 0 ? swing : -swing;
            double hip = 12 + side * 4;
            rod3(g, bone, false, s(hip, 24, 1.4, hip + 3, 28, 1.4));
            rod3(g, bone, false, s(hip + 3, 28, 1.2, hip + 3 + sway, 36, 1.2));
            oval(g, "#5c3c2c", hip + 4 + sway, 37, 2.4, 1.6);
        }
        oval(g, bone, 14, 8, 6, 5.6);
        slab3(g, "#2c2440", s(4, 5, 9, 2, 14, 0, 19, 2, 24, 5, 19, 4.6, 9, 4.6));
        finish(g, INK);
        spot(g, "#1c1428", 11.5, 8.5, 1.6, 1.8);
        spot(g, "#1c1428", 16.5, 8.5, 1.6, 1.8);
        spot(g, "#1c1428", 14, 11, 0.7, 0.7);
        for (int x = 9; x <= 14; x += 2) {
            g.put(x, 11, Solid.c("#1c1428"));
        }
        spot(g, "#f0bc30", 14, 2.6, 0.9, 0.9);
        return g;
    }

    static void rope(CellGrid g, double x1, double y1, double x2, double y2) {
        for (double f = 0; f <= 1; f += 0.01) {
            int x = (int) Math.round(x1 + (x2 - x1) * f);
            int y = (int) Math.round(y1 + (y2 - y1) * f + Math.sin(f * Math.PI) * 5);
            if (g.get(x, y) == 0) {
                g.put(x, y, Solid.c("#5c3c2c"));
            }
        }
    }

    /** A sailor's bones sitting on the rail, shins swinging over the side. */
    static CellGrid bones(double t) {
        CellGrid g = new CellGrid(30, 40);
        String bone = "#f4ecd8";
        double swing = TitleArt.wave(t, 1, 0) * 2;
        rod3(g, bone, false, 14, 14, 1.2, 14, 24, 1.2);
        for (int y = 16; y <= 20; y += 2) {
            rod3(g, bone, false, 10, y + 0.6, 0.8, 18, y, 0.8);
        }
        egg(g, bone, 14, 23.5, 4, 2);
        // arms resting, one hand raised in greeting
        rod3(g, bone, false, bez(1, 0.9, 10, 16, 6, 19, 6, 23, 8, 25));
        rod3(g, bone, false, bez(1, 0.9, 18, 16, 23, 17, 24, 13, 25, 9 + swing * 0.5));
        egg(g, bone, 25, 8 + swing * 0.5, 1.8, 1.8);
        for (int side = 0; side < 2; side++) {
            double s = side == 0 ? swing : -swing;
            double hip = 12 + side * 4;
            rod3(g, bone, false, hip, 24, 1.3, hip + 3, 28, 1.3);
            rod3(g, bone, false, hip + 3, 28, 1.1, hip + 3 + s, 36, 1.1);
            egg(g, "#5c3c2c", hip + 4 + s, 37, 2.4, 1.6);
        }
        egg(g, bone, 14, 8, 6, 5.6);
        slab3(g, "#2c2440", 4, 5, 9, 2, 14, 0, 19, 2, 24, 5, 19, 4.6, 9, 4.6);
        finish(g, INK);
        dab(g, "#1c1428", 11.5, 8.5, 1.6, 1.8);
        dab(g, "#1c1428", 16.5, 8.5, 1.6, 1.8);
        dab(g, "#1c1428", 14, 11, 0.6, 0.6);
        for (int x = 11; x <= 17; x += 2) {
            g.put(x, 13, Solid.c("#1c1428"));
        }
        dab(g, "#f0bc30", 14, 2.6, 0.8, 0.8);
        return g;
    }

    /** A ragged sheet ghost: hollow eyes with a red spark, a jagged grin, holes in its trailing hem. */
    static CellGrid ghost(double t) {
        CellGrid g = new CellGrid(40, 50);
        double tail = TitleArt.wave(t, 2, 0) * 2.4;
        double[] p = new double[26 + 24];
        for (int i = 0; i <= 12; i++) {
            double turn = Math.PI + i * Math.PI / 12;
            p[i * 2] = 19 + Math.cos(turn) * 12.5;
            p[i * 2 + 1] = 17 + Math.sin(turn) * 13;
        }
        double[] skirt = {31, 20, 33, 30, 35 + tail, 42, 29, 35, 28 + tail, 46, 24, 36, 19 + tail, 49, 17, 36,
            11 + tail, 44, 11, 34, 4 + tail, 39, 7, 26};
        System.arraycopy(skirt, 0, p, 26, skirt.length);
        slab3(g, "#b8e4dc", p);
        egg(g, "#b8e4dc", 5, 21, 3.8, 2.6);
        egg(g, "#b8e4dc", 32.6, 25.4, 3.6, 2.6);
        egg(g, "#b8e4dc", 34.6, 27, 2.9, 2.9);
        finish(g, "#163c50");
        for (int eye : new int[] {13, 25}) {
            dab(g, "#0c1428", eye, 16, 3.8, 4.4);
            dab(g, "#ff3c54", eye + (eye < 19 ? 0.6 : -0.6), 17, 1.3, 1.5);
            dab(g, "#ffc8c8", eye + (eye < 19 ? 0.4 : -0.8), 16.4, 0.4, 0.4);
        }
        // heavy lids slanting down to the middle
        rod3(g, "#163c50", false, 9, 10.4, 0.7, 16, 13, 0.7);
        rod3(g, "#163c50", false, 29, 10.4, 0.7, 22, 13, 0.7);
        dab(g, "#0c1428", 19, 25, 6.4, 3.4);
        for (int x = 14; x <= 24; x += 2) {
            g.put(x, 22, Solid.c("#f4fff8"));
            g.put(x, 23, Solid.c("#f4fff8"));
            g.put(x + 1, 28, Solid.c("#f4fff8"));
        }
        for (int[] hole : new int[][] {{15, 37}, {24, 33}, {9, 31}}) {
            dab(g, "#3c6c78", hole[0], hole[1], 1.4, 1.8);
        }
        for (int finger : new int[] {33, 35}) {
            dab(g, "#163c50", finger, 28.6, 0.4, 1);
        }
        return g;
    }

    /** A little skull with a soul burning on its crown. */
    static CellGrid skull(double t) {
        CellGrid g = new CellGrid(17, 22);
        double lick = TitleArt.wave(t, 3, 0) * 1.6;
        slab3(g, "#40e8a0", 4, 9, 6, 4, 8 + lick, 0, 10, 5, 13, 3, 12, 9);
        egg(g, "#e8ecd4", 8.5, 13, 6.4, 5.6);
        slab3(g, "#e8ecd4", 5, 16, 12, 16, 11, 20, 6, 20);
        finish(g, "#163c50");
        dab(g, "#d8fff0", 8.4 + lick / 2, 6, 1, 2);
        for (int eye : new int[] {6, 11}) {
            dab(g, "#0c1428", eye, 13.6, 1.8, 2);
            dab(g, "#70ffb8", eye, 14, 0.6, 0.6);
        }
        g.put(8, 16, Solid.c("#0c1428"));
        g.put(9, 16, Solid.c("#0c1428"));
        for (int x = 7; x <= 10; x += 3) {
            g.put(x, 19, Solid.c("#0c1428"));
        }
        return g;
    }

    static void haunt(GraphicsContext g, double x, double y, double t) {
        double bob = Math.round(TitleArt.wave(t, 1, 0) * 3) * 2;
        double midX = x + 40;
        double midY = y + 46 + bob;
        TitleWeather.halo(g, midX, midY, 64, Color.web("#8868f0"), 0.3);
        // souls behind the ghost first, the ghost, then the ones passing in front
        for (int i = 0; i < 3; i++) {
            if (Math.sin(turn(t, i)) < 0) {
                circling(g, t, midX, midY, i);
            }
        }
        g.save();
        g.setGlobalAlpha(0.84);
        g.drawImage(TitleArt.frame("ghost", false, t, WreckTitleArt::ghost).image(), x, y + bob, 80, 100);
        g.restore();
        TitleWeather.halo(g, x + 70, y + 32 + bob, 28, Color.web("#40ffa0"), 0.55);
        g.drawImage(TitleArt.frame("soul skull", false, t, WreckTitleArt::skull).image(), x + 54, y + 10 + bob,
                34, 44);
        for (int i = 0; i < 3; i++) {
            if (Math.sin(turn(t, i)) >= 0) {
                circling(g, t, midX, midY, i);
            }
        }
    }

    private static double turn(double t, int i) {
        return t * Math.PI / 4 + i * Math.PI * 2 / 3;
    }

    private static void circling(GraphicsContext g, double t, double midX, double midY, int i) {
        double x = midX + Math.cos(turn(t, i)) * 62;
        double y = midY + Math.sin(turn(t, i)) * 30 + 8;
        int lean = (int) Math.round(TitleArt.wave(t, 3, i * 1.7));
        Image flame = TitleArt.frame("wraith " + lean, false, 0, at -> soul(lean)).image();
        TitleWeather.halo(g, x, y, 11, Color.web("#30c890"), 0.45);
        g.drawImage(flame, Math.floor(x / 2) * 2 - 10, Math.floor(y / 2) * 2 - 16, 22, 30);
    }

    /** A lost soul: a face burning in cold fire, red pinpricks in its hollow sockets. */
    static CellGrid soul(int lean) {
        CellGrid g = new CellGrid(11, 15);
        g.poly(Solid.c("#0e5c54"), 5 + lean, 0, 6, 4.5, 8 + lean, 1.5, 8, 5.5, 10, 4.5, 8.6, 8.5, 9.6, 11.5,
                7, 14.4, 4, 14.4, 1.4, 11.5, 1, 7, 2.4, 8, 1.5 + lean, 2, 3.8, 5.8);
        g.poly(Solid.c("#24b884"), 5 + lean, 3, 6.4, 6, 8.4, 8, 8, 12, 6.4, 13.6, 4.4, 13.6, 2.4, 11.5, 2.4, 8,
                3.8, 8);
        g.oval(5.5, 9.8, 2.9, 3.2, Solid.c("#c8f4dc"));
        g.outline(Solid.c("#06141a"));
        g.box(3, 8, 2, 2, Solid.c("#06141a"));
        g.box(6, 8, 2, 2, Solid.c("#06141a"));
        g.put(4, 9, Solid.c("#ff3048"));
        g.put(6, 9, Solid.c("#ff3048"));
        return g;
    }
}
