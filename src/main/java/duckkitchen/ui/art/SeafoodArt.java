package duckkitchen.ui.art;

/** Cut pieces of squid, shellfish and other seafood. */
final class SeafoodArt {
    private SeafoodArt() {
    }

    private static Solid board() {
        return new Solid(112, 68);
    }

    private static Solid bit() {
        return new Solid(76, 52);
    }

    // ---- squid, cut ----
    static Solid squidCut(int v) {
        Solid p = bit();
        if (v == 0) {
            // Rings of the body tube, seen at a slant, you can look through them.
            for (double[] a : new double[][] {{22, 20}, {52, 18}, {38, 34}}) {
                double x = a[0];
                double y = a[1];
                p.body("#f6e8ec", 1, 0, m -> {
                    m.oval(x, y, 19, 14, 1);
                    m.oval(x, y - 1, 10, 6, 0);
                });
                p.line("#cc6c88", 0.9, 3, x - 17, y - 2, x, y - 19, x + 17, y - 2);
            }
        } else if (v == 1) {
            // Scored strips with the pink skin left along one edge.
            for (int i = 0; i < 3; i++) {
                int x = 6 + i * 20;
                int y = 12 + i * 4;
                p.poly("#f6f0f2", 1, 0, x, y + 6, x + 14, y, x + 26, y + 24, x + 12, y + 30);
                p.line("#cc6c88", 0.95, 4, x + 1, y + 6, x + 7, y + 3, x + 14, y);
                for (int k = 1; k < 4; k++) {
                    p.line("#c4a8bc", 0.7, 2, x + k * 3, y + 6 + k * 5, x + 8, y + 5 + k * 5, x + 14 + k * 3, y + k * 5);
                }
            }
        } else {
            // Thin noodle strips heaped, one tentacle curl on top.
            for (int i = 0; i < 6; i++) {
                p.tube("#f6eef0", 0, 5, 8 + i, 14 + i * 5, 36, 4 + i * 7, 68 - i, 16 + i * 5);
            }
            p.chain("#d87c9c", 1, 0, 26, 18, 4, 42, 12, 3.5, 52, 18, 3, 48, 26, 2.5, 40, 23, 2);
        }
        return p;
    }

    // ---- octopus, cut ----
    static Solid octopusCut(int v) {
        Solid p = bit();
        if (v == 0) {
            // Long slant slices with a thin red skin and suckers along one side.
            for (int i = 0; i < 3; i++) {
                double x = 12 + i * 19;
                double y = 8 + i * 5;
                p.poly("#a8344c", 1, 0, x + 8, y, x + 20, y + 2, x + 14, y + 30, x + 2, y + 34, x - 2, y + 26);
                p.flat("#f6ecec", m -> m.poly(1, x + 8, y + 4, x + 16, y + 5, x + 11, y + 28, x + 3, y + 30, x + 2, y + 24));
                p.flat("#e4c4cc", m -> m.line(x + 12, y + 10, x + 8, y + 24, 2, 1));
                for (int k = 0; k < 3; k++) {
                    double sx = x + 20 - k * 3;
                    double sy = y + 5 + k * 9;
                    p.flat("#f4b8c0", m -> m.oval(sx, sy, 2.4, 2.4, 1));
                }
            }
        } else if (v == 1) {
            // A length of arm with the cut end showing.
            p.chain("#a8344c", 1, 0, 18, 22, 15, 40, 24, 12, 58, 20, 8, 68, 12, 4);
            for (int k = 0; k < 6; k++) {
                p.oval("#f4c0c4", 0, 24 + k * 8, 37 - k * 3, 4.6 - k * 0.4, 4 - k * 0.3);
            }
            p.oval("#f4e8e8", 0, 14, 22, 9, 14);
            p.oval("#d8a8b8", 0, 14, 22, 3, 5);
        } else {
            // Small wavy-edged coins fanned out.
            for (int i = 0; i < 4; i++) {
                double x = 14 + i * 16;
                double y = 28 - i % 2 * 10;
                p.body("#a8344c", 1, 0, m -> {
                    for (int k = 0; k < 9; k++) {
                        m.oval(x + Math.cos(k * 0.7) * 8, y + Math.sin(k * 0.7) * 8, 4.5, 4.5, 1);
                    }
                    m.oval(x, y, 9, 9, 1);
                });
                p.oval("#f6ecea", 0, x, y, 7, 7);
            }
        }
        return p;
    }

    // ---- oyster ----
    static Solid oyster(int v) {
        Solid p = board();
        if (v == 0) {
            // A rough half shell, the meat lying to one side of it.
            half(p, 6, 8, 100, 54);
            meat(p, 62, 34);
        } else if (v == 1) {
            // One shut, one opened.
            p.poly("#8c8072", 1, 0, 4, 30, 14, 18, 28, 14, 44, 20, 52, 34, 48, 48, 34, 56, 18, 52, 10, 44);
            for (int i = 0; i < 4; i++) {
                p.line("#554a40", 0.9, 2, 8 + i * 3, 32 + i * 2, 30, 14 + i * 11, 48 - i * 2, 30 + i * 5);
            }
            half(p, 56, 12, 54, 46);
            meat(p, 86, 35);
        } else {
            // Opened, the lid laid beside it.
            half(p, 40, 8, 70, 52);
            meat(p, 78, 34);
            p.poly("#8c8072", 1, 0, 4, 40, 14, 24, 26, 18, 36, 26, 38, 42, 28, 52, 14, 52);
            for (int i = 0; i < 3; i++) {
                p.line("#554a40", 0.9, 2, 8 + i * 3, 40 - i * 4, 20, 36 + i * 5, 34, 28 + i * 8);
            }
        }
        return p;
    }

    private static void half(Solid p, int x, int y, int w, int h) {
        p.poly("#746a60", 1, 0, x, y + h * 0.55, x + w * 0.1, y + h * 0.28, x + w * 0.3, y + h * 0.08,
                x + w * 0.55, y, x + w * 0.62, y + h * 0.07, x + w * 0.85, y + h * 0.12, x + w, y + h * 0.42,
                x + w * 0.93, y + h * 0.75, x + w * 0.7, y + h * 0.96, x + w * 0.45, y + h, x + w * 0.2,
                y + h * 0.86);
        p.flat("#dcdce4", m -> m.poly(1, x + w * 0.12, y + h * 0.52, x + w * 0.32, y + h * 0.2, x + w * 0.6,
                y + h * 0.13, x + w * 0.86, y + h * 0.3, x + w * 0.88, y + h * 0.66, x + w * 0.62,
                y + h * 0.86, x + w * 0.3, y + h * 0.78));
        p.flat("#f4f4f8", m -> m.oval(x + w * 0.36, y + h * 0.36, w * 0.12, h * 0.1, 1));
    }

    private static void meat(Solid p, double x, double y) {
        // A dark frill along the lower side only, then the plump body.
        for (int i = 0; i < 6; i++) {
            double fx = x - 18 + i * 7;
            p.flat("#4c443c", m -> m.oval(fx, y + 9 - Math.abs(fx - x) * 0.2, 5, 5, 1));
        }
        p.chain("#ecdcb4", 1, 0, x - 17, y + 3, 6, x - 5, y - 1, 12, x + 9, y, 9, x + 18, y - 3, 4);
        p.flat("#fbf4e0", m -> m.oval(x - 6, y - 4, 6, 4, 1));
        p.flat("#c4a878", m -> m.oval(x + 9, y + 1, 4, 3, 1));
    }

    // ---- cuttlefish, cut ----
    static Solid cuttlefishCut(int v) {
        Solid p = bit();
        if (v == 0) {
            // Pine cone cut: the scored piece curls up.
            for (int i = 0; i < 3; i++) {
                int x = 4 + i * 22;
                int y = 10 + i % 2 * 10;
                p.poly("#f4eef6", 1, 0, x, y + 8, x + 12, y, x + 24, y + 8, x + 20, y + 28, x + 4, y + 28);
                for (int k = 0; k < 4; k++) {
                    p.line("#b8a4c8", 0.7, 1, x + 2 + k * 5, y + 7, x + 8 + k * 4, y + 16, x + 10 + k * 3, y + 26);
                    p.line("#b8a4c8", 0.7, 1, x + 22 - k * 5, y + 7, x + 16 - k * 4, y + 16, x + 14 - k * 3, y + 26);
                }
            }
        } else if (v == 1) {
            // Thick white triangles.
            for (int i = 0; i < 3; i++) {
                int x = 4 + i * 22;
                p.poly("#f8f6f8", 1, 0, x, 36, x + 15, 8, x + 28, 38);
                p.poly("#c8b8d4", 1, 0, x, 36, x + 28, 38, x + 26, 45, x + 2, 43);
            }
        } else {
            // Broad flat slices with the purple skin on the end.
            for (int i = 0; i < 4; i++) {
                int x = 6 + i * 15;
                p.poly("#f6f2f8", 1, 0, x + 8, 8, x + 20, 8, x + 12, 42, x, 42);
                p.poly("#9c7cac", 1, 0, x + 8, 8, x + 20, 8, x + 18, 15, x + 6, 15);
            }
        }
        return p;
    }

    // ---- shrimp ----
    static Solid shrimp(int v) {
        Solid p = board();
        if (v == 0) {
            // Whole and raw, head, feelers and legs still on.
            p.tube("#c85c3c", 0, 2, 24, 24, 50, -4, 104, 6);
            p.tube("#c85c3c", 0, 2, 22, 28, 8, 44, 14, 62);
            for (int i = 0; i < 6; i++) {
                p.tube("#d8704c", 0, 3, 34 + i * 8, 40, 30 + i * 8, 50, 34 + i * 8, 58);
            }
            p.poly("#f0906c", 1, 0, 6, 28, 26, 16, 44, 18, 44, 44, 24, 44);
            for (int i = 0; i < 5; i++) {
                p.oval("#f4a080", 0, 50 + i * 11, 30 + i * i * 0.7, 10 - i * 0.7, 14 - i * 1.8);
            }
            p.poly("#d8482c", 1, 0, 94, 40, 110, 40, 106, 48, 110, 56, 96, 50);
            p.dots("#1d1420", 10, 12, "##", "##");
        } else if (v == 1) {
            // Peeled, straight, the red tail left on.
            p.chain("#f8b49c", 1, 0, 12, 34, 13, 40, 32, 14, 66, 34, 11, 86, 36, 7);
            for (int i = 0; i < 6; i++) {
                p.line("#fbeee4", 0.95, 3, 18 + i * 11, 22 + i, 26 + i * 11, 34, 18 + i * 11, 46 - i);
            }
            p.poly("#e04c28", 1, 0, 86, 32, 108, 20, 102, 34, 110, 48, 88, 42);
        } else {
            // Opened flat down the back.
            for (int side = -1; side <= 1; side += 2) {
                p.chain("#f8c0a8", 1, 0, 14, 34 + side * 6, 8, 38, 34 + side * 15, 12, 64, 34 + side * 11, 9, 86, 34 + side * 3, 5);
                p.line("#fbf0e8", 0.9, 2, 16, 34 + side * 6, 40, 34 + side * 16, 74, 34 + side * 7);
            }
            p.line("#d85c40", 0.9, 3, 10, 34, 48, 34, 88, 34);
            p.poly("#e04c28", 1, 0, 86, 32, 110, 18, 104, 34, 110, 50, 86, 36);
        }
        return p;
    }

    // ---- lobster: broad, dark red, big claws, nothing like a shrimp ----
    static Solid lobster(int v) {
        Solid p = board();
        String shell = "#b42418";
        if (v == 0) {
            // From above with claws as big as the body.
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 3; i++) {
                    p.tube("#8c1c14", 0, 3, 50 + i * 8, 34 + s * 8, 50 + i * 10, 34 + s * 24, 60 + i * 11, 34 + s * 28);
                }
                p.tube(shell, 0, 7, 46, 34 + s * 7, 34, 34 + s * 24, 34, 34 + s * 20);
                p.chain(shell, 1, 0, 36, 34 + s * 20, 8, 20, 34 + s * 22, 12, 10, 34 + s * 24, 8);
                p.chain(shell, 1, 0, 20, 34 + s * 14, 5, 6, 34 + s * 10, 2);
            }
            p.chain(shell, 1, 0, 42, 34, 11, 60, 34, 12);
            for (int i = 0; i < 3; i++) {
                p.oval(shell, 0, 74 + i * 9, 34, 8, 11 - i);
            }
            p.poly(shell, 1, 0, 94, 28, 110, 18, 106, 34, 110, 50, 94, 40);
            p.tube("#8c1c14", 0, 2, 32, 28, 6, 22, 4, 2);
            p.tube("#8c1c14", 0, 2, 32, 40, 6, 46, 4, 66);
        } else if (v == 1) {
            // Split down the middle: red shell, white meat.
            p.chain(shell, 1, 0, 30, 34, 18, 60, 34, 20, 90, 34, 12);
            p.poly(shell, 1, 0, 92, 28, 110, 16, 106, 34, 110, 52, 92, 40);
            p.chain("#f8eee4", 1, 0, 34, 34, 10, 62, 34, 12, 88, 34, 7);
            for (int i = 0; i < 6; i++) {
                p.line("#e06c4c", 0.8, 2, 46 + i * 8, 23 + i, 50 + i * 8, 34, 46 + i * 8, 45 - i);
            }
            p.oval("#d8a030", 0, 28, 34, 9, 8);
            p.chain(shell, 1, 0, 20, 22, 4, 10, 14, 10, 6, 10, 6);
            p.chain(shell, 1, 0, 20, 46, 4, 10, 54, 10, 6, 58, 6);
        } else {
            // Raised claws in front, the tail curled under.
            for (int s = -1; s <= 1; s += 2) {
                p.tube(shell, 0, 7, 56 + s * 12, 36, 56 + s * 40, 34, 56 + s * 34, 22);
                p.chain(shell, 1, 0, 56 + s * 34, 24, 8, 56 + s * 36, 13, 13, 56 + s * 30, 5, 5);
                p.chain(shell, 1, 0, 56 + s * 46, 22, 5, 56 + s * 50, 6, 2);
                for (int i = 0; i < 3; i++) {
                    p.tube("#8c1c14", 0, 3, 56 + s * 14, 42 + i * 5, 56 + s * 32, 38 + i * 8, 56 + s * 36, 50 + i * 8);
                }
            }
            p.oval(shell, 0, 56, 36, 19, 17);
            for (int i = 0; i < 3; i++) {
                p.oval(shell, 0, 56, 51 + i * 6, 14 - i * 2, 5);
            }
            p.poly(shell, 1, 0, 42, 66, 50, 60, 62, 60, 70, 66);
            p.tube("#8c1c14", 0, 2, 50, 22, 40, 6, 20, 2);
            p.tube("#8c1c14", 0, 2, 62, 22, 72, 6, 92, 2);
            p.dots("#1d1420", 25, 12, "##", "##");
            p.dots("#1d1420", 31, 12, "##", "##");
        }
        return p;
    }

    // ---- blue crab ----
    static Solid blueCrab(int v) {
        Solid p = board();
        String shell = "#3c6cb4";
        if (v == 0) {
            // A blue swimmer: wide pointed shell, paddle legs, long claws with red tips.
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 3; i++) {
                    p.tube("#2c5090", 0, 4, 56 + s * 24, 38 + i * 4, 56 + s * 44, 34 + i * 9, 56 + s * 46, 46 + i * 7);
                }
                p.oval(shell, 0, 56 + s * 26, 58, 8, 6);
                p.tube(shell, 0, 7, 56 + s * 24, 28, 56 + s * 54, 26, 56 + s * 40, 10);
                p.chain(shell, 1, 0, 56 + s * 40, 12, 5, 56 + s * 18, 8, 4);
                p.oval("#d83c2c", 0, 56 + s * 18, 8, 5, 4);
            }
            p.poly(shell, 1, 0, 8, 34, 28, 30, 38, 22, 56, 20, 74, 22, 84, 30, 104, 34, 84, 40, 72, 52, 56, 55, 40, 52, 28, 40);
            for (double[] a : new double[][] {{42, 30}, {66, 34}, {54, 42}, {34, 36}, {76, 30}}) {
                p.oval("#8cb4e4", 0, a[0], a[1], 4, 2.4);
            }
        } else if (v == 1) {
            // Chopped in half, the cut face showing meat and roe.
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 3; i++) {
                    p.tube(shell, 0, 5, 56 + s * 26, 24 + i * 10, 56 + s * 46, 16 + i * 14, 56 + s * 48, 30 + i * 14);
                }
                p.poly(shell, 1, 0, 56 + s * 4, 12, 56 + s * 20, 14, 56 + s * 34, 28, 56 + s * 32, 44, 56 + s * 18, 54, 56 + s * 4, 52);
                int side = s;
                p.flat("#f6eee4", m -> m.poly(1, 56 + side * 4, 14, 56 + side * 14, 20, 56 + side * 20, 34, 56 + side * 15, 48, 56 + side * 4, 52));
                p.flat("#f0881c", m -> m.poly(1, 56 + side * 4, 16, 56 + side * 12, 22, 56 + side * 8, 30, 56 + side * 4, 28));
                for (int i = 0; i < 3; i++) {
                    p.line("#d4a894", 0.8, 1, 56 + s * 4, 32 + i * 6, 56 + s * 10, 34 + i * 6, 56 + s * 17, 31 + i * 5);
                }
            }
        } else {
            // Facing you, claws up.
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 3; i++) {
                    p.tube("#2c5090", 0, 4, 56 + s * 24, 42 + i * 4, 56 + s * 46, 40 + i * 6, 56 + s * 42, 56 + i * 5);
                }
                p.tube(shell, 0, 7, 56 + s * 22, 40, 56 + s * 46, 36, 56 + s * 38, 24);
                p.chain(shell, 1, 0, 56 + s * 38, 26, 8, 56 + s * 38, 14, 11);
                p.chain("#d83c2c", 1, 0, 56 + s * 33, 12, 5, 56 + s * 28, 3, 2);
                p.chain("#d83c2c", 1, 0, 56 + s * 44, 12, 5, 56 + s * 44, 2, 2);
                p.tube(shell, 0, 3, 56 + s * 8, 30, 56 + s * 9, 24, 56 + s * 10, 20);
                p.oval("#1d1420", 0, 56 + s * 10, 19, 4, 4);
            }
            p.oval(shell, 0, 56, 42, 29, 17);
            p.oval("#f0ece0", 0, 56, 50, 17, 7);
        }
        return p;
    }

    // ---- spider crab ----
    static Solid spiderCrab(int v) {
        Solid p = board();
        String shell = "#d85428";
        if (v == 0) {
            // A small body on very long jointed legs.
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 4; i++) {
                    double kx = 56 + s * (26 + i * 7);
                    double ky = 6 + i * 13;
                    p.tube(shell, 0, 4, 56 + s * 10, 32 + i * 4, 56 + s * 18, (32 + ky) / 2 - 6, kx, ky);
                    p.tube("#e87c48", 0, 3, kx, ky, kx + s * 8, ky + 4, 56 + s * 53, ky + 16 - i * 2);
                    p.oval("#f4d4b4", 0, kx, ky, 3, 3);
                }
            }
            p.poly(shell, 1, 0, 56, 18, 68, 30, 68, 44, 56, 52, 44, 44, 44, 30);
            for (double[] a : new double[][] {{50, 30}, {62, 30}, {56, 40}}) {
                p.oval("#f4b48c", 0, a[0], a[1], 3, 3);
            }
        } else if (v == 1) {
            // Just the legs, shells cut open along the top.
            for (int i = 0; i < 3; i++) {
                int y = 14 + i * 20;
                p.chain(shell, 1, 0, 8, y, 8, 66, y - 2 + i, 7);
                p.chain(shell, 1, 0, 66, y - 2 + i, 6, 104, y + 4, 3);
                p.chain("#f8ece0", 1, 0, 16, y - 1, 3.5, 58, y - 2 + i, 3.5);
                p.line("#e06c4c", 0.85, 2, 20, y - 2, 36, y - 3, 54, y - 2);
                p.oval("#f4d4b4", 0, 66, y - 2 + i, 4, 4);
            }
        } else {
            // Legs folded in, a spiny round body.
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 4; i++) {
                    p.tube(shell, 0, 5, 56 + s * 14, 26 + i * 6, 56 + s * 52, 2 + i * 16, 56 + s * (28 - i * 3), 8 + i * 17);
                }
            }
            p.oval(shell, 0, 56, 36, 21, 22);
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6;
                p.oval("#f4a468", 0, 56 + Math.cos(a) * 19, 36 + Math.sin(a) * 20, 3, 3);
            }
            p.oval("#a83818", 0, 56, 38, 8, 9);
        }
        return p;
    }

    // ---- seahorse ----
    static Solid seahorse(int v) {
        Solid p = board();
        String body = "#e4b02c";
        if (v == 0) {
            // Upright, the way a seahorse stands.
            p.poly("#f4d468", 1, 0, 62, 24, 80, 22, 78, 40, 64, 42);
            p.chain(body, 1, 0, 52, 14, 9, 58, 24, 7, 54, 36, 12, 58, 46, 8, 56, 56, 5, 46, 62, 4, 40, 56, 3.5, 46, 52, 2.5);
            p.chain(body, 1, 0, 48, 16, 5, 28, 24, 3.5);
            p.chain("#b4841c", 1, 0, 54, 8, 3, 62, 2, 2);
            for (int i = 0; i < 6; i++) {
                p.line("#9c6c0c", 0.8, 2, 46, 30 + i * 5, 54, 32 + i * 5, 62, 30 + i * 5);
            }
            p.dots("#1d1420", 25, 6, "##", "##");
        } else if (v == 1) {
            // Lying across the board.
            p.poly("#f4d468", 1, 0, 52, 24, 68, 10, 76, 28, 64, 36);
            p.chain(body, 1, 0, 24, 28, 12, 38, 28, 8, 54, 36, 15, 70, 42, 10, 86, 42, 6, 98, 34, 5, 94, 24, 4, 86, 28, 3);
            p.chain(body, 1, 0, 20, 30, 7, 4, 44, 4);
            p.chain("#b4841c", 1, 0, 26, 18, 3.5, 32, 6, 2.5);
            for (int i = 0; i < 7; i++) {
                p.line("#9c6c0c", 0.8, 2, 44 + i * 6, 24 + i * 2, 48 + i * 6, 36 + i, 44 + i * 6, 50 - i);
            }
            p.dots("#1d1420", 11, 13, "##", "##");
        } else {
            // Two dried ones, as a medicine shop sells them.
            for (int i = 0; i < 2; i++) {
                int x = 8 + i * 50;
                p.chain("#c8943c", 1, 0, x + 18, 14, 8, x + 24, 22, 6, x + 20, 36, 9, x + 24, 48, 6, x + 20, 58, 4, x + 12, 58, 3, x + 12, 50, 2.5);
                p.chain("#c8943c", 1, 0, x + 14, 16, 4, x, 24, 2.5);
                for (int k = 0; k < 7; k++) {
                    p.line("#6c4410", 0.85, 2, x + 12, 26 + k * 4, x + 22, 28 + k * 4, x + 30, 26 + k * 4);
                }
                p.dots("#1d1420", x / 2 + 9, 7, "#");
            }
        }
        return p;
    }
}
