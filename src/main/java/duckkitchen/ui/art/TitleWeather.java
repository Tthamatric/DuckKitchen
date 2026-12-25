package duckkitchen.ui.art;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Rain, snow and drifts on the title screen, in the same square pixels as the picture. */
final class TitleWeather {

    private TitleWeather() {
    }

    static double rnd(int i, int salt) {
        return Solid.noise(i, salt);
    }

    static void halo(GraphicsContext g, double x, double y, double r, Color c, double strength) {
        for (int i = 4; i >= 1; i--) {
            g.setFill(c.deriveColor(0, 1, 1, strength / 4));
            double rr = r * i / 4;
            g.fillOval(x - rr, y - rr, rr * 2, rr * 2);
        }
    }

    static void block(GraphicsContext g, String col, double alpha, double x, double y, double w, double h) {
        g.setFill(Color.web(col, alpha));
        g.fillRect(Math.floor(x / 3) * 3, Math.floor(y / 3) * 3, w, h);
    }

    /** Widening rings where a drop or a flake meets the sea. */
    static void rings(GraphicsContext g, double t, int count, double size, double speed, int salt) {
        for (int i = 0; i < count; i++) {
            double turn = t * speed + rnd(i, salt);
            int life = (int) Math.floor(turn);
            double part = turn - life;
            double x = 300 + rnd(i + life * 61, salt + 1) * 660;
            double y = 326 + rnd(i + life * 37, salt + 2) * 208;
            double r = (3 + part * size) * (0.6 + (y - 326) / 300);
            double a = (1 - part) * 0.85;
            for (int k = 0; k < 16; k++) {
                double an = k * Math.PI / 8;
                block(g, k > 8 ? "#ffffff" : "#b8dcf0", a, x + Math.cos(an) * r, y + Math.sin(an) * r * 0.34, 3, 3);
            }
            if (part < 0.2 && size > 12) {
                block(g, "#ffffff", 0.9, x, y - 6 - part * 20, 3, 3);
                block(g, "#ffffff", 0.7, x - 6, y - 3 - part * 10, 3, 3);
                block(g, "#ffffff", 0.7, x + 6, y - 3 - part * 10, 3, 3);
            }
        }
    }

    static void rain(GraphicsContext g, double t) {
        int[][] layer = {{90, 9, 420}, {70, 15, 560}, {22, 27, 760}};
        for (int l = 0; l < 3; l++) {
            for (int i = 0; i < layer[l][0]; i++) {
                double y = (rnd(i, l + 3) * 620 + t * layer[l][2]) % 620 - 40;
                double x = (rnd(i, l + 9) * 1100 - y * 0.25 + 1100) % 1100 - 40;
                for (int k = 0; k < layer[l][1]; k += 3) {
                    block(g, l == 0 ? "#a8c0e0" : "#dcecff", 0.3 + l * 0.22, x - k * 0.25, y + k, l == 2 ? 6 : 3, 3);
                }
            }
        }
    }

    static void snow(GraphicsContext g, double t) {
        int[][] layer = {{110, 3, 28}, {55, 6, 55}, {14, 9, 95}};
        for (int l = 0; l < 3; l++) {
            for (int i = 0; i < layer[l][0]; i++) {
                double y = (rnd(i, l + 13) * 580 + t * layer[l][2]) % 580 - 20;
                double x = (rnd(i, l + 19) * 1000 + Math.sin(t * (1 + rnd(i, 4)) + i) * (6 + l * 8)) - 20;
                double a = 0.5 + l * 0.22;
                if (l < 2) {
                    block(g, "#ffffff", a, x, y, layer[l][1], layer[l][1]);
                } else {
                    block(g, "#ffffff", a, x, y - 6, 3, 15);
                    block(g, "#ffffff", a, x - 6, y, 15, 3);
                    block(g, "#ffffff", a * 0.6, x - 3, y - 3, 9, 9);
                }
            }
        }
    }

    static void clump(GraphicsContext g, double x, double y, int w) {
        for (int k = 0; k < w; k += 3) {
            int h = k == 0 || k >= w - 3 ? 3 : 6;
            block(g, "#f4f8ff", 1, x + k, y - h + 3, 3, h);
        }
    }

    static void heap(GraphicsContext g, double x, double y, int w, int high) {
        for (int k = 0; k < w; k += 3) {
            double dome = Math.sin(Math.PI * (k + 1.5) / w);
            int h = Math.max(3, (int) Math.round((high * Math.sqrt(dome) + k / 3 % 2 * 2) / 3) * 3);
            block(g, "#f8fcff", 1, x + k, y - h + 6, 3, h);
            block(g, "#c0d4f0", 1, x + k, y + 3, 3, 3);
        }
    }
}
