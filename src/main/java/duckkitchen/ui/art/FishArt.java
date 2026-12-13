package duckkitchen.ui.art;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

/**
 * Pixel-art creatures drawn from code, three skins for each species. Every picture faces left on a
 * {@code W} by {@code H} grid and is built shape by shape in a small builder, so no image files are
 * needed.
 */
public final class FishArt {
  /** Grid width and height in cells, and pixels per cell. */
  public static final int W = 56, H = 34, S = 5;
  static final int DARK = 0xFF1d1420, WHITE = 0xFFfdfbf4;

  private static final int SHADOW = 0xFF241a46, SHINE = 0xFFfff6d6, BLUSH = 0xFFff6490;
  /** Frames in one cycle of swimming. */
  public static final int FRAMES = 8;

  /** How a creature moves in the water. */
  private enum Motion { SWIM, SNAKE, RIPPLE, TRAIL, HANG, FLAP, SWAY, LEGS, STILL }

  static int c(String h) { return 0xFF000000 | Integer.parseInt(h.substring(1), 16); }

  /** Pixel grid builder for one creature. */
  public static class B {
    int[] px = new int[W * H];
    boolean[] body = new boolean[W * H];
    int main, belly, accent;
    double bcx, bcy, brx, bry;
    boolean bodySet;
    /** The box round the eyes and mouth; swimming never bends what is inside. */
    int faceLeft = W, faceTop = H, faceRight = -1, faceBottom = -1;

    private void face(int x0, int y0, int x1, int y1) {
      faceLeft = Math.min(faceLeft, x0);
      faceTop = Math.min(faceTop, y0);
      faceRight = Math.max(faceRight, x1);
      faceBottom = Math.max(faceBottom, y1);
    }

    B(String m, String bel, String acc) { main = c(m); belly = bel == null ? 0 : c(bel); accent = c(acc); }

    void set(int x, int y, int col, boolean bd) {
      if (x >= 0 && y >= 0 && x < W && y < H) { px[y * W + x] = col; body[y * W + x] = bd; }
    }
    int get(int x, int y) { return (x >= 0 && y >= 0 && x < W && y < H) ? px[y * W + x] : 0; }
    boolean isBody(int x, int y) { return x >= 0 && y >= 0 && x < W && y < H && body[y * W + x]; }

    B ell(double cx, double cy, double rx, double ry, int col, boolean bd) {
      for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
        double dx = (x + .5 - cx) / rx, dy = (y + .5 - cy) / ry;
        if (dx * dx + dy * dy <= 1) set(x, y, col, bd);
      }
      return this;
    }
    B body(double cx, double cy, double rx, double ry) {
      if (!bodySet) { bcx = cx; bcy = cy; brx = rx; bry = ry; bodySet = true; }
      return ell(cx, cy, rx, ry, main, true);
    }
    B ell(double cx, double cy, double rx, double ry, int col) { return ell(cx, cy, rx, ry, col, false); }

    B poly(int col, double... p) { return poly(col, false, p); }
    B poly(int col, boolean bd, double... p) {
      int n = p.length / 2;
      for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
        double px_ = x + .5, py_ = y + .5; boolean in = false;
        for (int i = 0, j = n - 1; i < n; j = i++) {
          double xi = p[2 * i], yi = p[2 * i + 1], xj = p[2 * j], yj = p[2 * j + 1];
          if ((yi > py_) != (yj > py_) && px_ < (xj - xi) * (py_ - yi) / (yj - yi) + xi) in = !in;
        }
        if (in) set(x, y, col, bd);
      }
      return this;
    }
    B line(double x0, double y0, double x1, double y1, int col, int th) { return line(x0, y0, x1, y1, col, th, false); }
    B line(double x0, double y0, double x1, double y1, int col, int th, boolean bd) {
      int steps = (int) Math.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) * 2) + 1;
      for (int i = 0; i <= steps; i++) {
        double t = i / (double) steps, x = x0 + (x1 - x0) * t, y = y0 + (y1 - y0) * t;
        if (th <= 1) set((int) Math.floor(x), (int) Math.floor(y), col, bd);
        else ell(x, y, th / 2.0, th / 2.0, col, bd);
      }
      return this;
    }
    B dot(int x, int y, int col) { set(x, y, col, false); return this; }

    B shade() { return shade(belly, 0); }
    B shade(int bel, int back) {
      for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) if (isBody(x, y)) {
        if (bel != 0 && y >= bcy + bry * 0.25 + Math.sin(x * 0.42)) px[y * W + x] = bel;
        else if (back != 0 && y <= bcy - bry * 0.55) px[y * W + x] = back;
      }
      return this;
    }
    /** recolour body pixels satisfying a test. */
    B pat(int col, java.util.function.BiPredicate<Integer, Integer> f) {
      for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) if (isBody(x, y) && f.test(x, y)) px[y * W + x] = col;
      return this;
    }
    B bar(double x0, double w, int col, double slant) {
      return pat(col, (x, y) -> { double u = x - slant * (y - bcy); return u >= x0 && u < x0 + w; });
    }
    B hline(int y0, int xa, int xb, int col) { return pat(col, (x, y) -> y == y0 && x >= xa && x <= xb); }
    B spots(int col, int... xy) {
      for (int i = 0; i < xy.length; i += 2) if (isBody(xy[i], xy[i + 1])) px[xy[i + 1] * W + xy[i]] = col;
      return this;
    }
    B blobs(int col, int... xy) { // 2x2 spots, body only
      for (int i = 0; i < xy.length; i += 2) for (int dy = 0; dy < 2; dy++) for (int dx = 0; dx < 2; dx++)
        if (isBody(xy[i] + dx, xy[i + 1] + dy)) px[(xy[i + 1] + dy) * W + xy[i] + dx] = col;
      return this;
    }
    B eye(int x, int y, int s) { return eye(x, y, s, 1); }

    /**
     * A big glossy eye with two glints, a soft white round it and a pink cheek under it.
     *
     * @param side which way the cheek leans: 1 to the right, -1 to the left, 0 for no cheek
     */
    B eye(int x, int y, int s, int side) {
      if (s <= 1) { set(x, y, DARK, false); return this; }
      int n = s == 2 ? 4 : s + 2;
      int left = x - 1, top = y - 1;
      face(left, top, left + n - 1, top + n - 1);
      for (int dy = -1; dy <= n; dy++) for (int dx = -1; dx <= n; dx++) {
        boolean inside = dx >= 0 && dy >= 0 && dx < n && dy < n
            && !((dx == 0 || dx == n - 1) && (dy == 0 || dy == n - 1));
        if (inside) continue;
        boolean beside = dx >= 0 && dx < n && (dy == -1 || dy == n) || dy >= 0 && dy < n && (dx == -1 || dx == n);
        int now = get(left + dx, top + dy);
        if (beside && now != 0 && now != DARK) tint(left + dx, top + dy, WHITE, 0.5);
      }
      for (int dy = 0; dy < n; dy++) for (int dx = 0; dx < n; dx++) {
        if ((dx == 0 || dx == n - 1) && (dy == 0 || dy == n - 1)) continue;
        set(left + dx, top + dy, DARK, false);
      }
      int glint = n > 4 ? 2 : 1;
      for (int dy = 0; dy < glint; dy++) for (int dx = 0; dx < glint; dx++) set(left + 1 + dx, top + 1 + dy, WHITE, false);
      set(left + n - 2, top + n - 2, WHITE, false);
      int from = side > 0 ? left + n - 2 : left - 1;
      for (int dy = 0; dy < 2 && side != 0; dy++) for (int dx = 0; dx < 3; dx++) {
        blush(from + dx, top + n + dy);
      }
      return this;
    }
    private void tint(int x, int y, int col, double t) {
      if (x >= 0 && y >= 0 && x < W && y < H) px[y * W + x] = mixc(px[y * W + x], col, t);
    }
    /** Pink on one pixel of skin; nothing on the outline or on empty water. */
    B blush(int x, int y) {
      int now = get(x, y);
      if (now != 0 && now != DARK && now != WHITE) tint(x, y, BLUSH, 0.82);
      return this;
    }
    /** An eye shut in a happy little arch, its left corner at x, y. */
    B happy(int x, int y) {
      int[][] shape = {{0, 1}, {1, 0}, {2, 0}, {3, 1}};
      face(x, y, x + 3, y + 1);
      for (int[] at : shape) set(x + at[0], y + at[1], DARK, isBody(x + at[0], y + at[1]));
      return this;
    }
    /** Two happy shut eyes, pink cheeks and a smile, centred on x. */
    B joy(int x, int y) {
      happy(x - 7, y).happy(x + 4, y);
      for (int i = 0; i < 3; i++) blush(x - 8 + i, y + 3).blush(x + 6 + i, y + 3);
      return smile(x - 2, y + 2);
    }
    /** A smile with pink cheeks, for a creature whose eyes are somewhere else. */
    B grin(int x, int y) {
      for (int i = 0; i < 3; i++) blush(x - 7 + i, y).blush(x + 4 + i, y);
      return smile(x - 2, y);
    }
    /** A little upturned mouth whose left corner is at x, y. */
    B smile(int x, int y) {
      int[][] shape = {{0, 0}, {1, 1}, {2, 1}, {3, 0}};
      face(x, y, x + 3, y + 1);
      for (int[] at : shape) if (get(x + at[0], y + at[1]) != 0) set(x + at[0], y + at[1], DARK, isBody(x + at[0], y + at[1]));
      return this;
    }
    /** The curve of a gill cover and the line of a mouth, drawn on the body only. */
    B face(double cx, double cy, double rx, double ry) {
      int gill = mixc(main, DARK, 0.28);
      for (double d = -ry * 0.62; d <= ry * 0.62; d += 0.5) {
        int x = (int) Math.floor(cx - rx * 0.34 - d * d / (ry * 1.5));
        int y = (int) Math.floor(cy + d);
        if (isBody(x, y)) px[y * W + x] = gill;
        if (isBody(x + 1, y)) px[y * W + x + 1] = mixc(px[y * W + x + 1], WHITE, 0.3);
      }
      return smile((int) Math.ceil(cx - rx * 0.88), (int) Math.floor(cy + ry * 0.3));
    }
    B gill(int x, int y0, int y1, int col) { line(x, y0, x, y1, col, 1, false); return this; }

    /**
     * Rounds the creature off: a dark back, a band of light under it, a shadow under the belly,
     * scales' glints on the flank, and a shade on each fin where it tucks behind the body.
     */
    B volume() {
      int[] out = px.clone();
      for (int x = 0; x < W; x++) {
        for (int y = 0; y < H; y++) {
          int col = px[y * W + x];
          if (col == 0 || col == DARK) continue;
          if (!body[y * W + x]) {
            if (col != WHITE && (isBody(x - 1, y) || isBody(x, y - 1) || isBody(x, y + 1)))
              out[y * W + x] = mixc(col, SHADOW, 0.28);
            continue;
          }
          int top = y;
          while (top > 0 && isBody(x, top - 1)) top--;
          int low = y;
          while (low < H - 1 && isBody(x, low + 1)) low++;
          double t = (y - top + 0.5) / (low - top + 1);
          boolean checker = (x + y) % 2 == 0;
          int shaded = col;
          if (y == top && low - top > 3) shaded = mixc(col, SHADOW, 0.34);
          else if (t < 0.2) shaded = mixc(col, SHADOW, checker || t < 0.14 ? 0.22 : 0.06);
          else if (t < 0.38) shaded = mixc(col, SHINE, checker && t > 0.3 ? 0.08 : 0.24);
          else if (t > 0.86) shaded = mixc(col, SHADOW, 0.26);
          else if (t > 0.74 && checker) shaded = mixc(col, SHADOW, 0.14);
          else if (x % 4 == (y / 2 % 2) * 2 && y % 2 == 0 && col != WHITE) shaded = mixc(col, SHINE, 0.16);
          out[y * W + x] = shaded;
        }
      }
      px = out;
      return this;
    }

    /**
     * The same creature at one moment of its swimming: whole columns or rows of pixels slide, so
     * the picture stays crisp.
     */
    B moved(Motion motion, double phase) {
      int[] out = new int[px.length];
      // Columns and rows holding the face stay put, so eyes and mouth keep their shape.
      int behind = faceRight + 1;
      int below = faceBottom + 1;
      for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
        int fromX = x;
        int fromY = y;
        switch (motion) {
          case SWIM -> fromY = y - wave(2.1 * clamp((x - Math.max(16, behind)) / 30.0), phase - x * 0.12);
          case SNAKE -> fromY = y - wave(2.2 * clamp((x - behind) / 30.0), phase - x * 0.24);
          case RIPPLE -> fromY = y - wave(1.1 * clamp((x - Math.max(28, behind)) / 16.0), phase - x * 0.2);
          case TRAIL -> fromY = y - wave(2.2 * clamp((Math.min(17, faceLeft - 1) - x) / 10.0), phase + x * 0.45);
          case HANG -> fromX = x - wave(2.2 * clamp((y - Math.max(16, below)) / 12.0), phase - y * 0.4);
          case FLAP -> fromY = (int) Math.round(17 + (y - 17) / (1 + 0.16 * Math.sin(phase) * clamp((x - behind) / 16.0)));
          case SWAY -> fromX = x - wave(1.4 * clamp((y - below) / 14.0), phase - y * 0.22);
          case LEGS -> {
            if (y >= 24 && y > below) fromX = x - wave(1.0, phase + (x / 3) * 2.4);
          }
          case STILL -> { }
        }
        if (fromX >= 0 && fromX < W && fromY >= 0 && fromY < H) out[y * W + x] = px[fromY * W + fromX];
      }
      B copy = new B("#000000", null, "#000000");
      copy.px = out;
      return copy;
    }

    private static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    private static int wave(double amplitude, double angle) { return (int) Math.round(amplitude * Math.sin(angle)); }

    /** Draws the fish with a dark outline, each grid cell as an S by S block of pixels. */
    /** Draws the grid as a picture. */
    public Image render() {
      WritableImage im = new WritableImage(W * S, H * S);
      PixelWriter pw = im.getPixelWriter();
      int[] out = px.clone();
      for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) if (px[y * W + x] == 0) {
        boolean n = (x > 0 && px[y * W + x - 1] != 0) || (x < W - 1 && px[y * W + x + 1] != 0)
            || (y > 0 && px[(y - 1) * W + x] != 0) || (y < H - 1 && px[(y + 1) * W + x] != 0);
        if (n) out[y * W + x] = DARK;
      }
      for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) if (out[y * W + x] != 0)
        for (int dy = 0; dy < S; dy++) for (int dx = 0; dx < S; dx++) pw.setArgb(x * S + dx, y * S + dy, out[y * W + x]);
      return im;
    }
  }

  /**
   * The same grid drawn on one twice as fine: staircases are rounded off (the EPX rule), the top
   * edge catches the light and the outline is thinner.
   */
  static Image fine(int[] pixels) {
    int wide = W * 2, high = H * 2, size = 5;
    int[] out = new int[wide * high];
    for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
      int p = pixels[y * W + x];
      int up = y > 0 ? pixels[(y - 1) * W + x] : 0, down = y < H - 1 ? pixels[(y + 1) * W + x] : 0;
      int left = x > 0 ? pixels[y * W + x - 1] : 0, right = x < W - 1 ? pixels[y * W + x + 1] : 0;
      boolean turns = up != down && left != right;
      int at = y * 2 * wide + x * 2;
      out[at] = turns && left == up ? up : p;
      out[at + 1] = turns && up == right ? right : p;
      out[at + wide] = turns && down == left ? left : p;
      out[at + wide + 1] = turns && right == down ? down : p;
    }
    int[] done = out.clone();
    for (int y = 0; y < high; y++) for (int x = 0; x < wide; x++) {
      int i = y * wide + x;
      boolean beside = x > 0 && out[i - 1] != 0 || x < wide - 1 && out[i + 1] != 0
          || y > 0 && out[i - wide] != 0 || y < high - 1 && out[i + wide] != 0;
      if (out[i] == 0 && beside) done[i] = DARK;
      else if (out[i] != 0 && out[i] != DARK && (y == 0 || out[i - wide] == 0)) done[i] = mixc(out[i], WHITE, 0.35);
    }
    WritableImage image = new WritableImage(wide * size, high * size);
    PixelWriter writer = image.getPixelWriter();
    for (int y = 0; y < high; y++) for (int x = 0; x < wide; x++) if (done[y * wide + x] != 0)
      for (int dy = 0; dy < size; dy++) for (int dx = 0; dx < size; dx++)
        writer.setArgb(x * size + dx, y * size + dy, done[y * wide + x]);
    return image;
  }

  static int mixc(int a, int b, double t) {
    int r = 0xFF000000; for (int s = 0; s < 24; s += 8) r |= (int) (((a >> s) & 255) * (1 - t) + ((b >> s) & 255) * t) << s; return r;
  }
  /** Fin rays: lines out from a root, painted only on the fin itself. */
  static void rays(B b, int col, double rx, double ry, double... tips) {
    int ray = mixc(col, DARK, 0.22);
    for (int i = 0; i < tips.length; i += 2)
      for (double t = 0.25; t <= 0.95; t += 0.02) {
        int x = (int) Math.floor(rx + (tips[i] - rx) * t), y = (int) Math.floor(ry + (tips[i + 1] - ry) * t);
        if (b.get(x, y) == col && !b.isBody(x, y)) b.set(x, y, ray, false);
      }
  }
  /** Light the pixels on a fin's free edge. */
  static void rim(B b, int col) {
    int light = mixc(col, WHITE, 0.4);
    java.util.List<int[]> edge = new java.util.ArrayList<>();
    for (int y = 0; y < H; y++) for (int x = 0; x < W; x++)
      if (b.get(x, y) == col && !b.isBody(x, y) && b.get(x, y - 1) == 0) edge.add(new int[] {x, y});
    for (int[] e : edge) b.set(e[0], e[1], light, false);
  }
  /** A flowing tail starting at (x, y), len long and spread either side. */
  static void tail(B b, int col, double x, double y, double len, double spread, boolean fork) {
    len = Math.min(len, 54.5 - x);
    double l = len, s = spread;
    if (fork) b.poly(col, x, y - 1.6, x + l * .3, y - s * .5, x + l * .65, y - s * .95, x + l + .5, y - s - .3,
        x + l * .92, y - s * .55, x + l * .66, y - s * .2, x + l * .58, y,
        x + l * .66, y + s * .2, x + l * .92, y + s * .55, x + l + .5, y + s + .3, x + l * .65, y + s * .95,
        x + l * .3, y + s * .5, x, y + 1.6);
    else b.poly(col, x, y - 2, x + l * .35, y - s * .8, x + l * .7, y - s, x + l * .95, y - s * .65, x + l + .6, y,
        x + l * .95, y + s * .65, x + l * .7, y + s, x + l * .35, y + s * .8, x, y + 2);
    rays(b, col, x, y, x + l * .96, y - s * .68, x + l * .96, y + s * .68);
    rim(b, col);
  }

  /** a standard side-on fish, facing left. */
  static B std(String m, String bel, String acc, double cx, double cy, double rx, double ry,
      int tl, int ts, boolean fork, int dh, int eye) {
    B b = new B(m, bel, acc);
    tail(b, b.accent, cx + rx - 2, cy, tl + 3, Math.max(5, Math.min(12, ts + 2)), fork);
    if (dh > 0) {
      double top = cy - ry, h = Math.min(Math.max(4, dh + 1), top - 1);
      b.poly(b.accent, cx - rx * .34, top + 2.5, cx - rx * .14, top - h * .55, cx + rx * .14, top - h,
          cx + rx * .4, top - h - .3, cx + rx * .34, top - h * .5, cx + rx * .55, top + 3);
      rays(b, b.accent, cx - rx * .02, top + 3, cx + rx * .14, top - h * .9, cx + rx * .36, top - h * .9);
      double low = cy + ry, d = Math.min(Math.max(3.5, dh * .8), 33 - low);
      b.poly(b.accent, cx - rx * .02, low - 2.5, cx + rx * .16, low + d * .65, cx + rx * .4, low + d,
          cx + rx * .4, low + d * .4, cx + rx * .56, low - 3);
      rays(b, b.accent, cx + rx * .08, low - 2, cx + rx * .34, low + d * 1.05);
      rim(b, b.accent);
    }
    b.body(cx, cy, rx, ry);
    if (bel != null) b.shade();
    return b;
  }
  static B fin(B b, double cx, double cy, double rx, double ry, int eye) {
    int col = mixc(b.accent, WHITE, 0.12);
    b.poly(col, cx - rx * .24, cy + ry * .06, cx - rx * .04, cy + ry * .08, cx + rx * .18, cy + ry * .34,
        cx + rx * .14, cy + ry * .6, cx - rx * .08, cy + ry * .5);
    rays(b, col, cx - rx * .24, cy + ry * .08, cx + rx * .2, cy + ry * .45);
    // An eye of 0 marks a creature that already has its own face.
    if (eye > 0) {
      b.face(cx, cy, rx, ry);
      b.eye((int) (cx - rx * 0.66), (int) (cy - ry * 0.34), eye);
    }
    return b;
  }

  /** wavy body along x with a given amplitude; head thick at left. */
  static B serp(B b, double x0, double x1, double y0, double amp, double freq, double th0, double th1, int bel) {
    for (double x = x0; x <= x1; x += 0.5) {
      double t = (x - x0) / (x1 - x0);
      double y = y0 + amp * Math.sin((x - x0) * freq) * (0.5 + 0.5 * t);
      double th = th0 + (th1 - th0) * t;
      b.ell(x, y, 1.6, th, b.main, true);
    }
    if (!b.bodySet) { b.bodySet = true; }
    if (bel != 0) for (int y = 0; y < H; y++) for (int x = (int) x0; x <= x1; x++) if (b.isBody(x, y)) {
      double t = (x - x0) / (x1 - x0);
      double cy = y0 + amp * Math.sin((x - x0) * freq) * (0.5 + 0.5 * t);
      double th = th0 + (th1 - th0) * t;
      if (y + .5 > cy + th * 0.3) b.px[y * W + x] = bel;
    }
    return b;
  }

  /** A slim fish with its upper snout over a dropped lower jaw, as an anchovy feeds. */
  private static B anchovy(String main, String belly, String accent) {
    B b = std(main, belly, accent, 30, 17, 16, 4.6, 8, 5, true, 3, 0);
    b.hline(17, 17, 44, c("#f4f8fa"));
    b.poly(b.main, true, 6, 14, 20, 12.5, 20, 17);
    b.poly(0, 5, 15.5, 18, 17.5, 8, 21);
    b.line(9, 22, 18, 20, c("#d8e4e6"), 2, true);
    return b.eye(17, 13, 3);
  }

  /** A crab seen from the front: three jointed legs a side and two pincers held up. */
  private static B blueCrab(String main, String dark, String claw) {
    B b = new B(main, null, dark);
    int[][] legs = {{18, 19, 8, 18, 3, 24}, {18, 22, 10, 23, 6, 30}, {21, 25, 15, 28, 13, 33}};
    for (int[] leg : legs) {
      for (int side = 0; side < 2; side++) {
        int hip = side == 0 ? leg[0] : 56 - leg[0];
        int knee = side == 0 ? leg[2] : 56 - leg[2];
        int tip = side == 0 ? leg[4] : 56 - leg[4];
        b.line(hip, leg[1], knee, leg[3], b.main, 2);
        b.line(knee, leg[3], tip, leg[5], b.accent, 1);
      }
    }
    b.line(18, 16, 10, 13, b.main, 3, true);
    b.line(38, 16, 46, 13, b.main, 3, true);
    pincer(b, 9, 1, c(claw));
    pincer(b, 47, -1, c(claw));
    b.ell(28, 20, 13, 8, b.main, true);
    b.line(24, 12, 23, 8, DARK, 1);
    b.line(32, 12, 33, 8, DARK, 1);
    b.eye(22, 7, 2, -1);
    b.eye(33, 7, 2);
    return b.grin(28, 20);
  }

  /** A palm with a long outer finger and a short one curving to meet it; in is 1 or -1. */
  private static void pincer(B b, double x, int in, int col) {
    b.ell(x, 9, 4.7, 3.5, col, true);
    b.poly(col, true, x - in * 5, 9, x - in * 4.4, 4, x + in * 1.4, 1.25, x - in * 0.8, 5.25, x, 8);
    b.poly(col, true, x + in * 1.1, 8, x + in * 4.1, 4.5, x + in * 6.3, 6.25, x + in * 4.4, 9);
  }

  private static final Map<String, List<Supplier<B>>> DESIGNS = new HashMap<>();
  private static final Map<String, Image> CACHE = new HashMap<>();

  /** The pixel grid of a picture, for cutting it up. */
  static B build(String name, int skin) {
    List<Supplier<B>> skins = DESIGNS.get(name);
    return skins.get(Math.floorMod(skin, skins.size())).get().volume();
  }

  private FishArt() {
  }

  @SafeVarargs
  private static void add(String name, String note, Supplier<B>... skins) {
    DESIGNS.put(name, List.of(skins));
  }

  /**
   * @param name the species' English name
   * @param skin which look to use, 0 is the common one
   * @return the picture, drawn once and then reused
   */
  static Image get(String name, int skin) {
    int index = Math.floorMod(skin, DESIGNS.get(name).size());
    return CACHE.computeIfAbsent(name + index, key -> build(name, index).render());
  }

  /**
   * @param name the species' English name
   * @param skin which look to use
   * @param frame a step of the swimming cycle, any whole number
   * @return that moment of the creature swimming
   */
  static Image swimming(String name, int skin, int frame) {
    int index = Math.floorMod(skin, DESIGNS.get(name).size());
    int step = Math.floorMod(frame, FRAMES);
    return CACHE.computeIfAbsent(name + index + "~" + step,
        key -> build(name, index).moved(motion(name), step * Math.PI * 2 / FRAMES).render());
  }

  private static Motion motion(String name) {
    return switch (name.replace(" open", "").replace(" shut", "")) {
      case "Eel", "Needlefish", "Barracuda", "Cobia" -> Motion.SNAKE;
      case "Squid", "Cuttlefish", "Nautilus" -> Motion.TRAIL;
      case "Octopus", "Jellyfish" -> Motion.HANG;
      case "Manta Ray" -> Motion.FLAP;
      case "Flounder", "Sunfish" -> Motion.RIPPLE;
      case "Seahorse" -> Motion.SWAY;
      case "Shrimp", "Lobster", "Blue Crab", "Spider Crab" -> Motion.LEGS;
      case "Oyster", "Sea Urchin" -> Motion.STILL;
      default -> Motion.SWIM;
    };
  }

  static {
    oysters();
    shells();
    morePicks();
    // ---------- SMALL ----------
    add("Anchovy", "small, mouth held open", () -> anchovy("#4f8f8a", "#eef3f2", "#3f7470"),
      () -> anchovy("#4a6a9c", "#e4ecf6", "#3a5680"), () -> anchovy("#7a8c3c", "#f2eed4", "#d8ae30"));
    add("Sardine", "small, silver", () -> {
      B b = std("#aebfce", "#f0f3f5", "#8fa3b5", 27, 17, 17, 6, 9, 5, true, 3, 2); fin(b, 27, 17, 17, 6, 2);
      return b.spots(c("#4b5d70"), 20, 15, 23, 15, 26, 15, 21, 18, 24, 18, 27, 18); },
      () -> { B b = std("#7aa8b0", "#eef3f2", "#5e8b94", 27, 17, 16, 7, 8, 5, true, 4, 3); fin(b, 27, 17, 16, 7, 3);
        return b.shade(c("#eef3f2"), c("#4f7f8a")); },
      () -> { B b = std("#c9d4e0", "#ffffff", "#e8b84a", 27, 17, 17, 6, 9, 6, true, 3, 2); fin(b, 27, 17, 17, 6, 2);
        return b.hline(16, 11, 40, c("#e8f0f8")); });
    add("Clownfish", "orange + white bands", () -> {
      B b = std("#f5802a", "#f9a04a", "#f5802a", 27, 17, 15, 8, 7, 5, false, 4, 3); fin(b, 27, 17, 15, 8, 3);
      b.bar(19, 1, DARK, 0).bar(20, 3, WHITE, 0).bar(23, 1, DARK, 0);
      b.bar(31, 1, DARK, 0).bar(32, 3, WHITE, 0).bar(35, 1, DARK, 0); return b; },
      () -> { B b = std("#ff7a1a", null, "#ff7a1a", 27, 17, 13, 9, 7, 6, false, 5, 3); fin(b, 27, 17, 13, 9, 3);
        b.bar(17, 1, DARK, 0).bar(18, 4, WHITE, 0).bar(22, 1, DARK, 0);
        b.bar(28, 1, DARK, 0).bar(29, 4, WHITE, 0).bar(33, 1, DARK, 0);
        b.poly(DARK, 38, 17, 44, 13, 44, 21); b.poly(c("#ff7a1a"), 38.5, 17, 43, 14, 43, 20); return b; },
      () -> { B b = std("#e8641e", "#f59a4a", "#222018", 27, 17, 14, 8, 7, 5, false, 4, 3); fin(b, 27, 17, 14, 8, 3);
        b.bar(20, 3, WHITE, 0).bar(30, 3, WHITE, 0).bar(36, 2, WHITE, 0); return b; });

    // ---------- MEDIUM ----------
    add("Salmon", "pink/silver, spotted", () -> {
      B b = std("#e8834f", "#f9d2b8", "#d96a3a", 26, 17, 18, 9, 8, 6, true, 4, 3); fin(b, 26, 17, 18, 9, 3);
      return b.spots(c("#6b3a2a"), 22, 12, 26, 11, 30, 12, 34, 13, 28, 14, 24, 15, 32, 15); },
      () -> { B b = std("#c0392b", "#d98a6a", "#8a2a20", 26, 17, 18, 8, 8, 6, true, 4, 3); fin(b, 26, 17, 18, 8, 3);
        b.pat(c("#5d8a4a"), (x, y) -> x < 16); b.poly(DARK, 8, 19, 12, 19, 10, 22); return b; },
      () -> { B b = std("#7ea2c4", "#f6e3dc", "#5f86a8", 26, 17, 18, 9, 8, 6, true, 4, 3); fin(b, 26, 17, 18, 9, 3);
        b.hline(17, 12, 42, c("#e89a8a")); return b.spots(c("#2f4258"), 24, 12, 28, 12, 32, 13, 36, 14, 22, 13); });
    add("Mackerel", "blue-green + wavy stripes", () -> {
      B b = std("#3f8fa0", "#e8f0ee", "#2f6f80", 26, 17, 18, 8, 9, 6, true, 4, 2); fin(b, 26, 17, 18, 8, 2);
      for (int i = 0; i < 7; i++) b.bar(14 + i * 3, 1, c("#173a48"), -0.8); return b; },
      () -> { B b = std("#4a9a8a", "#eef2e8", "#e8c85a", 26, 17, 18, 8, 9, 6, true, 4, 3); fin(b, 26, 17, 18, 8, 3);
        for (int i = 0; i < 5; i++) { b.hline(12 + i, 14, 42, c("#1d4a44")); b.hline(14 + i, 14, 42, c("#1d4a44")); }
        for (int i = 0; i < 4; i++) b.poly(c("#e8c85a"), 38 + i * 1.6, 25, 39 + i * 1.6, 27, 40 + i * 1.6, 25); return b; },
      () -> { B b = std("#2f6f9a", "#dcebf2", "#285a7a", 26, 17, 18, 8, 9, 6, true, 4, 2); fin(b, 26, 17, 18, 8, 2);
        for (int i = 0; i < 8; i++) { b.spots(c("#9fd0e8"), 13 + i * 3, 13 + (i % 2)); b.spots(c("#102a3a"), 14 + i * 3, 14 - (i % 2)); } return b; });
    add("Pufferfish", "round, spiny", () -> {
      B b = new B("#e8c85a", "#fbf0c8", "#d9ad3a"); tail(b, b.accent, 36, 17, 10, 7, false);
      b.body(26, 17, 13, 11).shade(); for (double a = 0; a < 6.28; a += 0.42) { int sx = (int) (26 + 14.5 * Math.cos(a)), sy = (int) (17 + 12.5 * Math.sin(a)); if (sx < 41) b.dot(sx, sy, DARK); }
      b.poly(b.accent, 22, 19, 28, 20, 25, 25).eye(17, 12, 3); b.smile(12, 19); return b; },
      () -> { B b = new B("#8fa9c4", "#eef2f4", "#7a93ac"); tail(b, b.accent, 38, 17, 10, 7, false);
        b.body(27, 17, 14, 13).shade(); for (double a = 0; a < 6.28; a += 0.3) { int sx = (int) (27 + 16 * Math.cos(a)), sy = (int) (17 + 14.5 * Math.sin(a)); b.poly(DARK, sx, sy, sx + .9 * Math.cos(a), sy + .9 * Math.sin(a), sx + .4, sy + .6); b.dot(sx, sy, c("#f4efe8")); }
        b.eye(17, 11, 3); b.poly(b.accent, 22, 21, 29, 22, 25, 27); return b; },
      () -> { B b = new B("#b79368", "#f0e0c0", "#9a7a50"); tail(b, b.accent, 36, 17, 10, 7, false);
        b.body(26, 17, 13, 10).shade(); b.blobs(c("#5a4028"), 22, 11, 28, 12, 33, 14, 25, 16, 30, 17, 20, 15);
        b.eye(17, 12, 3); b.poly(c("#e8a0a0"), 11, 18, 14, 17, 14, 21, 11, 21); b.poly(b.accent, 22, 19, 28, 20, 25, 25); return b; });
    add("Sea Bass", "green-silver, two dorsals", () -> {
      B b = std("#7f9a5a", "#e8ecd8", "#5f7a40", 26, 17, 18, 8, 8, 5, true, 4, 3); fin(b, 26, 17, 18, 8, 3);
      b.poly(b.accent, 31, 11, 34, 4, 38, 4, 38, 7, 42, 11); rays(b, b.accent, 34, 11, 36, 3, 41, 9); return b.hline(17, 12, 40, c("#5a7040")); },
      () -> { B b = std("#7a8f9a", "#eef2f2", "#5a6f7a", 26, 17, 18, 8, 8, 5, true, 4, 3); fin(b, 26, 17, 18, 8, 3);
        b.poly(b.accent, 31, 11, 34, 4, 38, 4, 38, 7, 42, 11); rays(b, b.accent, 34, 11, 36, 3, 41, 9); b.blobs(DARK, 15, 14); return b.hline(16, 18, 40, c("#4a5f6a")); },
      () -> { B b = std("#d9a24a", "#f8e4b0", "#b8802a", 26, 17, 18, 8, 8, 5, true, 4, 3); fin(b, 26, 17, 18, 8, 3);
        b.poly(b.accent, 31, 11, 34, 4, 38, 4, 38, 7, 42, 11); rays(b, b.accent, 34, 11, 36, 3, 41, 9); b.spots(c("#8a5a1a"), 20, 14, 24, 13, 28, 14, 32, 15, 22, 17, 30, 18); return b; });

    // ---------- SLENDER ----------
    add("Eel", "long, wavy", () -> {
      B b = new B("#7a7a45", "#e8d27a", "#a9a85a"); serp(b, 8, 50, 17, 4.5, 0.32, 3, 1.6, c("#e8d27a")); b.eye(9, 14, 2); b.smile(7, 18); return b; },
      () -> { B b = new B("#4a5a3a", "#b8a85a", "#6f7a4a"); serp(b, 6, 50, 17, 4, 0.3, 3.6, 1.8, c("#b8a85a"));
        b.blobs(c("#d8d070"), 14, 14, 21, 18, 28, 14, 35, 19, 42, 15); b.eye(9, 14, 2);
        b.poly(WHITE, 4, 17, 7, 17, 6, 19); b.poly(WHITE, 4, 20, 7, 20, 6, 18); return b; },
      () -> { B b = new B("#4a8fb0", "#d8eef4", "#7fd0e0"); serp(b, 8, 50, 17, 4.5, 0.32, 3, 1.6, c("#d8eef4"));
        for (int i = 0; i < 8; i++) b.bar(14 + i * 5, 1, c("#2a5f80"), 0); b.eye(9, 14, 2); return b; });
    add("Barracuda", "long, silver, teeth", () -> {
      B b = std("#9fb2c0", "#eef2f4", "#6f8497", 28, 17, 21, 5, 8, 6, true, 3, 2); fin(b, 28, 17, 21, 5, 2);
      b.poly(c("#9fb2c0"), true, 7, 19, 14, 19, 14, 21); for (int i = 0; i < 4; i++) b.dot(8 + i * 2, 18, WHITE);
      for (int i = 0; i < 6; i++) b.bar(20 + i * 4, 1, c("#4a5d70"), 0.6); return b; },
      () -> { B b = std("#4a6a85", "#d8e4ea", "#34506a", 28, 17, 21, 5, 8, 6, true, 4, 2); fin(b, 28, 17, 21, 5, 2);
        b.poly(c("#4a6a85"), true, 7, 19, 14, 19, 14, 21); for (int i = 0; i < 4; i++) b.dot(8 + i * 2, 18, WHITE);
        b.hline(17, 12, 46, c("#9fb8c8")); return b; },
      () -> { B b = std("#a8b8a0", "#f2f0e0", "#e8c24a", 28, 17, 21, 5, 8, 6, true, 3, 2); fin(b, 28, 17, 21, 5, 2);
        b.poly(c("#a8b8a0"), true, 7, 19, 14, 19, 14, 21); for (int i = 0; i < 4; i++) b.dot(8 + i * 2, 18, WHITE);
        b.spots(DARK, 20, 14, 25, 14, 30, 14, 35, 15); return b; });
    add("Needlefish", "very thin with long beak", () -> {
      B b = std("#5fc2b0", "#e8f6f2", "#3f9a8a", 31, 17, 17, 3, 7, 4, true, 3, 2);
      b.line(3, 16.5, 15, 16.5, c("#5fc2b0"), 1, true); b.line(3, 17.5, 15, 17.5, c("#5fc2b0"), 1, true); b.dot(3, 16, c("#e84a3a")); b.eye(15, 15, 2); return b; },
      () -> { B b = std("#3f8fb0", "#e0eef4", "#2f6f8a", 31, 17, 17, 3, 7, 4, true, 3, 2);
        b.line(2, 16.5, 15, 16.5, c("#e8a83a"), 1, true); b.line(2, 17.5, 15, 17.5, c("#3f8fb0"), 1, true); b.eye(15, 15, 2); b.hline(17, 16, 46, c("#9fd0e8")); return b; },
      () -> { B b = std("#a8d0c0", "#f4f8f4", "#78a898", 31, 17, 17, 3, 7, 4, true, 3, 2);
        b.line(2, 16.5, 15, 16.5, c("#a8d0c0"), 1, true); b.line(2, 17.5, 15, 17.5, c("#a8d0c0"), 1, true); b.eye(15, 15, 2);
        b.hline(16, 16, 44, c("#4aa88a")); return b; });

    // ---------- SQUID / SHELL ----------
    add("Squid", "mantle + fins, tentacles", () -> {
      B b = new B("#e8a0b4", "#f8dce4", "#d9809a"); b.poly(b.accent, 40, 17, 50, 8, 52, 17, 50, 26);
      b.body(32, 17, 15, 6).shade(); b.ell(19, 17, 5, 4, b.main, true);
      for (int i = 0; i < 6; i++) b.line(15, 14 + i * 1.2, 3 + (i % 2) * 3, 12 + i * 2.2, b.main, 1);
      b.line(14, 15, 1, 8, b.main, 1); b.line(14, 20, 1, 27, b.main, 1);
      b.eye(18, 15, 3); b.spots(c("#c8607a"), 28, 13, 32, 14, 36, 13, 30, 17, 34, 18); return b; },
      () -> { B b = new B("#8fb0d8", "#dceaf6", "#6f90c0"); b.poly(b.accent, 40, 17, 50, 9, 52, 17, 50, 25);
        b.body(32, 17, 15, 6).shade(); b.ell(19, 17, 5, 4, b.main, true);
        for (int i = 0; i < 6; i++) b.line(15, 14 + i * 1.2, 3 + (i % 2) * 3, 12 + i * 2.2, b.main, 1);
        b.eye(18, 15, 3); b.blobs(c("#4a6aa8"), 26, 13, 31, 15, 36, 13); return b; },
      () -> { B b = new B("#c8566a", "#f0b8c0", "#a8384a"); b.poly(b.accent, 38, 17, 52, 6, 52, 28);
        b.body(32, 17, 13, 7).shade(); b.ell(19, 17, 5, 5, b.main, true);
        for (int i = 0; i < 7; i++) b.line(15, 13 + i * 1.3, 3 + (i % 3) * 2, 8 + i * 3, b.main, 1);
        b.eye(18, 15, 3); b.spots(c("#6a1828"), 26, 13, 28, 15, 31, 12, 33, 16, 36, 14, 30, 18, 24, 17); return b; });
    add("Octopus", "round head, 8 legs", () -> {
      B b = new B("#d9627a", "#f0a0b0", "#b84a60"); b.ell(28, 11, 11, 9, b.main, true);
      for (int i = 0; i < 8; i++) { double x0 = 19 + i * 2.6; for (int t = 0; t < 14; t++) b.ell(x0 + Math.sin(t * 0.6 + i) * 2 + (i - 3.5) * t * 0.35, 18 + t, 1.5, 1.5, b.main, true); }
      b.eye(22, 9, 3, -1); b.eye(31, 9, 3); b.spots(c("#f0a0b0"), 25, 5, 28, 4, 32, 5); return b; },
      () -> { B b = new B("#8a5aa8", "#c8a0d8", "#6a3a88"); b.ell(28, 11, 11, 9, b.main, true);
        for (int i = 0; i < 8; i++) { double x0 = 19 + i * 2.6; for (int t = 0; t < 15; t++) { b.ell(x0 + Math.sin(t * 0.5 + i) * 2.4 + (i - 3.5) * t * 0.3, 18 + t, 1.5, 1.5, b.main, true); if (t % 3 == 1) b.dot((int) (x0 + Math.sin(t * 0.5 + i) * 2.4 + (i - 3.5) * t * 0.3), 18 + t, c("#e8c8f0")); } }
        b.eye(22, 9, 3, -1); b.eye(31, 9, 3); return b; },
      () -> { B b = new B("#e8803a", "#f8c08a", "#c8601a"); b.ell(28, 12, 12, 10, b.main, true);
        for (int i = 0; i < 6; i++) { double x0 = 20 + i * 3.2; for (int t = 0; t < 11; t++) b.ell(x0 + (i - 2.5) * t * 0.55 + Math.sin(t * 0.7) * 1.4, 19 + t, 1.7, 1.7, b.main, true); }
        b.eye(22, 10, 3, -1); b.eye(31, 10, 3); b.line(25, 16, 28, 17, DARK, 1); b.line(28, 17, 31, 16, DARK, 1); return b; });
    add("Cuttlefish", "wide, ruffle fin", () -> {
      B b = new B("#c9a2d6", "#e8d4ee", "#a880b8"); b.ell(30, 17, 18, 10, b.accent); b.body(30, 17, 16, 8).shade();
      b.ell(15, 17, 5, 5, b.main, true); for (int i = 0; i < 5; i++) b.line(12, 14 + i * 1.5, 3 + (i % 2) * 2, 11 + i * 3, b.main, 1);
      b.eye(15, 14, 3); b.spots(c("#7a4a98"), 24, 13, 28, 12, 32, 14, 36, 13, 26, 18, 30, 19, 35, 18); return b; },
      () -> { B b = new B("#b89a78", "#e0d0b8", "#8a6a4a"); b.ell(30, 17, 18, 10, b.accent); b.body(30, 17, 16, 8).shade();
        b.ell(15, 17, 5, 5, b.main, true); for (int i = 0; i < 5; i++) b.line(12, 14 + i * 1.5, 3 + (i % 2) * 2, 11 + i * 3, b.main, 1);
        b.eye(15, 14, 3); for (int i = 0; i < 6; i++) b.bar(20 + i * 3, 1, c("#4a3220"), 0); return b; },
      () -> { B b = new B("#7ab0a8", "#d8ece8", "#5a9088"); b.ell(30, 17, 17, 9, b.accent); b.body(30, 17, 15, 7).shade();
        b.ell(15, 17, 5, 5, b.main, true); for (int i = 0; i < 6; i++) b.line(12, 14 + i * 1.2, 2 + (i % 3) * 2, 10 + i * 3, b.main, 1);
        b.eye(15, 14, 3); b.blobs(c("#2a6860"), 22, 14, 28, 13, 34, 14); return b; });

    // ---------- SHRIMP / CRAB ----------
    add("Shrimp", "curved body, antennae", () -> {
      B b = new B("#f79a7a", "#fbc8b0", "#e87a5a");
      double[][] pts = {{16, 13, 4.5}, {21, 10, 5}, {27, 9, 5}, {33, 11, 4.6}, {37, 16, 4.2}, {38, 21, 3.6}, {35, 25, 3}};
      for (int i = 0; i < pts.length; i++) { b.ell(pts[i][0], pts[i][1], pts[i][2], pts[i][2], b.main, true); b.dot((int) pts[i][0] + 2, (int) pts[i][1], c("#e87a5a")); }
      b.poly(b.accent, 33, 25, 28, 29, 31, 30, 34, 28, 38, 30, 40, 27, 37, 25);
      b.line(13, 11, 2, 5, c("#e87a5a"), 1); b.line(13, 14, 1, 14, c("#e87a5a"), 1); for (int i = 0; i < 4; i++) b.line(22 + i * 3, 15, 20 + i * 3, 19, c("#e87a5a"), 1);
      b.poly(b.accent, 10, 13, 15, 13, 12, 11); b.eye(13, 10, 2); return b; },
      () -> { B b = new B("#e8602a", "#f8b890", "#c8481a");
        double[][] pts = {{16, 13, 4.5}, {21, 10, 5}, {27, 9, 5}, {33, 11, 4.6}, {37, 16, 4.2}, {38, 21, 3.6}, {35, 25, 3}};
        for (double[] p : pts) b.ell(p[0], p[1], p[2], p[2], b.main, true);
        for (int i = 0; i < 6; i++) b.bar(17 + i * 3, 1, c("#4a1a10"), 0.4);
        b.poly(b.accent, 33, 25, 28, 29, 31, 30, 34, 28, 38, 30, 40, 27, 37, 25);
        b.line(13, 11, 2, 4, c("#c8481a"), 1); b.line(13, 14, 1, 15, c("#c8481a"), 1); for (int i = 0; i < 4; i++) b.line(22 + i * 3, 15, 20 + i * 3, 19, c("#c8481a"), 1); b.eye(13, 10, 2); return b; },
      () -> { B b = new B("#e8d8d0", "#fff4f0", "#d8c0b8");
        double[][] pts = {{16, 14, 5}, {22, 11, 5.4}, {28, 10, 5.4}, {34, 12, 5}, {38, 17, 4.6}, {38, 22, 4}, {34, 26, 3.4}};
        for (double[] p : pts) b.ell(p[0], p[1], p[2], p[2], b.main, true);
        b.poly(b.accent, 32, 26, 27, 30, 31, 31, 34, 29, 38, 31, 40, 28, 37, 26);
        b.line(12, 12, 2, 6, c("#d8c0b8"), 1); b.line(12, 15, 1, 16, c("#d8c0b8"), 1); for (int i = 0; i < 4; i++) b.line(22 + i * 3, 16, 20 + i * 3, 20, c("#c8a8a0"), 1); b.eye(13, 11, 2);
        b.blobs(c("#f0a090"), 24, 8, 30, 9, 36, 13); return b; });
    add("Lobster", "two claws, long antennae", () -> {
      B b = new B("#d8453a", "#f0a090", "#b02f28");
      for (int i = 0; i < 6; i++) b.ell(26 + i * 4.2, 17, 4 - i * 0.35, 3.8 - i * 0.3, b.main, true);
      b.poly(b.accent, 46, 17, 52, 12, 53, 17, 52, 22); b.ell(19, 17, 7, 5, b.main, true);
      b.line(14, 13, 8, 9, b.main, 2, true); b.ell(5, 8, 4, 3.3, b.main, true); b.poly(0, 1, 8, 5, 8, 4, 10);
      b.line(14, 21, 8, 25, b.main, 2, true); b.ell(5, 26, 4, 3.3, b.main, true); b.poly(0, 1, 26, 5, 26, 4, 24);
      b.line(13, 15, 2, 12, c("#b02f28"), 1); b.line(13, 19, 2, 22, c("#b02f28"), 1); b.eye(15, 13, 2); b.eye(15, 19, 2);
      for (int i = 0; i < 3; i++) { b.line(20 + i * 3, 21, 18 + i * 3, 26, c("#b02f28"), 1); b.line(20 + i * 3, 13, 18 + i * 3, 8, c("#b02f28"), 1); } return b; },
      () -> { B b = new B("#3f6fd6", "#9ab4f0", "#2a50a8");
        for (int i = 0; i < 6; i++) b.ell(26 + i * 4.2, 17, 4 - i * 0.35, 3.8 - i * 0.3, b.main, true);
        b.poly(b.accent, 46, 17, 52, 12, 53, 17, 52, 22); b.ell(19, 17, 7, 5, b.main, true);
        b.line(14, 13, 8, 9, b.main, 2, true); b.ell(5, 8, 4.5, 3.5, b.main, true); b.poly(0, 1, 8, 5, 8, 4, 10);
        b.line(14, 21, 8, 25, b.main, 2, true); b.ell(5, 26, 4.5, 3.5, b.main, true); b.poly(0, 1, 26, 5, 26, 4, 24);
        b.line(13, 15, 2, 12, c("#2a50a8"), 1); b.line(13, 19, 2, 22, c("#2a50a8"), 1); b.eye(15, 13, 2); b.eye(15, 19, 2);
        for (int i = 0; i < 3; i++) { b.line(20 + i * 3, 21, 18 + i * 3, 26, c("#2a50a8"), 1); b.line(20 + i * 3, 13, 18 + i * 3, 8, c("#2a50a8"), 1); } return b; },
      () -> { B b = new B("#e8803a", "#f8c890", "#c8601a");
        for (int i = 0; i < 5; i++) b.ell(27 + i * 4.4, 17, 4.4 - i * 0.4, 4.4 - i * 0.4, b.main, true);
        b.poly(b.accent, 46, 17, 53, 11, 54, 17, 53, 23); b.ell(19, 17, 8, 6, b.main, true);
        b.line(14, 12, 8, 7, b.main, 3, true); b.ell(5, 6, 4.5, 3.5, b.main, true); b.poly(0, 1, 6, 5, 6, 4, 8);
        b.line(14, 22, 8, 27, b.main, 3, true); b.ell(5, 28, 4.5, 3.5, b.main, true); b.poly(0, 1, 28, 5, 28, 4, 26);
        b.line(13, 16, 2, 14, c("#c8601a"), 1); b.eye(15, 13, 2); b.eye(15, 19, 2);
        for (int i = 0; i < 3; i++) { b.line(20 + i * 3, 22, 18 + i * 3, 27, c("#c8601a"), 1); b.line(20 + i * 3, 12, 18 + i * 3, 7, c("#c8601a"), 1); } return b; });
    add("Blue Crab", "jointed legs, claws", () -> blueCrab("#5f86d6", "#4a6ab8", "#e8503a"),
      () -> blueCrab("#4a9a8a", "#2f7a6a", "#f08a5a"),
      () -> blueCrab("#8a6ac0", "#6a4a9a", "#f0b040").spots(c("#f4ecff"), 21, 17, 35, 17, 19, 22, 37, 22, 28, 25));

    // ---------- LARGE ----------
    add("Tuna", "torpedo, finlets", () -> {
      B b = std("#35609a", "#e8eef2", "#25477a", 24, 17, 20, 9, 9, 8, true, 5, 3); fin(b, 24, 17, 20, 9, 3);
      for (int i = 0; i < 4; i++) { b.poly(c("#f0d84a"), 40 + i * 1.5, 10, 41 + i * 1.5, 8, 42 + i * 1.5, 10); b.poly(c("#f0d84a"), 40 + i * 1.5, 24, 41 + i * 1.5, 26, 42 + i * 1.5, 24); }
      return b.hline(17, 12, 42, c("#6f9ad0")); },
      () -> { B b = std("#2a4a78", "#d8e0e8", "#1f3860", 24, 17, 20, 9, 9, 8, true, 6, 3); fin(b, 24, 17, 20, 9, 3);
        return b.hline(18, 10, 42, c("#8aa8c8")); },
      () -> { B b = std("#4a78b0", "#f0f0e8", "#d8c040", 24, 17, 20, 9, 9, 8, true, 6, 3); fin(b, 24, 17, 20, 9, 3);
        b.hline(15, 10, 44, c("#f0d84a")); b.hline(16, 10, 44, c("#f0d84a")); return b; });
    add("Swordfish", "long bill, tall sail", () -> {
      B b = new B("#5a7a9a", "#e8eef2", "#3f5a7a"); tail(b, b.accent, 43, 17, 12, 13, true);
      b.poly(b.accent, 24, 11, 32, 2, 33, 3, 36, 6, 41, 11); rays(b, b.accent, 28, 12, 31, 1, 36, 3, 41, 9); b.body(30, 17, 15, 7).shade();
      b.poly(c("#4a5a6a"), true, 1, 16.5, 17, 14.5, 17, 19.5); b.eye(19, 14, 3); fin(b, 30, 17, 15, 7, 0); return b; },
      () -> { B b = new B("#6a5aa0", "#e0d8f0", "#4a3a80"); tail(b, b.accent, 43, 17, 12, 13, true);
        b.poly(b.accent, 22, 10, 36, 1, 37, 4, 43, 10); rays(b, b.accent, 30, 11, 28, 1, 35, 1, 42, 8); b.body(30, 17, 15, 7).shade();
        b.poly(c("#3a3a50"), true, 1, 16.5, 17, 14.5, 17, 19.5); b.eye(19, 14, 3); b.hline(17, 17, 44, c("#a090d8")); return b; },
      () -> { B b = new B("#8a98a8", "#f4f4f0", "#5f6f80"); tail(b, b.accent, 43, 17, 12, 13, true);
        b.poly(b.accent, 20, 10, 24, 2, 37, 4, 43, 10); rays(b, b.accent, 30, 11, 28, 1, 35, 1, 42, 8); b.body(30, 17, 15, 8).shade();
        b.poly(c("#c8c8c0"), true, 1, 16.8, 17, 14.5, 17, 19.2); b.eye(19, 14, 3); b.spots(c("#4a5a6a"), 24, 14, 28, 15, 32, 14, 36, 15); return b; });
    add("Grouper", "chunky, big mouth", () -> {
      B b = std("#a8805a", "#e0c8a0", "#8a6240", 26, 17, 18, 11, 7, 7, false, 5, 3); fin(b, 26, 17, 18, 11, 3);
      b.poly(DARK, 8, 20, 14, 21, 14, 22, 8, 22); return b.blobs(c("#5a3a22"), 20, 11, 26, 12, 32, 13, 23, 17, 29, 19, 35, 18, 18, 20); },
      () -> { B b = std("#6f8a5a", "#d8e0c0", "#4a6a3a", 26, 17, 18, 11, 7, 7, false, 5, 3); fin(b, 26, 17, 18, 11, 3);
        b.poly(DARK, 8, 20, 14, 21, 14, 22, 8, 22); return b.spots(WHITE, 20, 11, 24, 12, 28, 11, 32, 13, 36, 12, 22, 16, 27, 17, 33, 17, 25, 21, 31, 22); },
      () -> { B b = std("#d8584a", "#f4b8a0", "#a83a30", 26, 17, 18, 11, 7, 7, false, 5, 3); fin(b, 26, 17, 18, 11, 3);
        b.poly(DARK, 8, 20, 14, 21, 14, 22, 8, 22); return b.spots(c("#3a1a18"), 20, 12, 25, 11, 30, 13, 35, 12, 23, 17, 29, 18, 34, 18, 26, 22); });
    add("Cobia", "long, flat head, side stripe", () -> {
      B b = std("#6b5f7a", "#d8d0e0", "#4a4058", 25, 17, 21, 8, 8, 6, true, 5, 2); fin(b, 25, 17, 21, 8, 2);
      b.poly(c("#6b5f7a"), true, 3, 17, 12, 13, 12, 21); b.eye(11, 14, 3); b.smile(5, 18); return b.hline(17, 12, 44, c("#e8e4f0")).hline(18, 12, 44, c("#e8e4f0")); },
      () -> { B b = std("#4a3f38", "#c8bca8", "#2f2824", 25, 17, 21, 8, 8, 6, true, 5, 2); fin(b, 25, 17, 21, 8, 2);
        b.poly(c("#4a3f38"), true, 3, 17, 12, 13, 12, 21); b.eye(11, 14, 3); b.smile(5, 18); return b.hline(16, 12, 44, c("#b8a890")).hline(17, 12, 44, c("#b8a890")); },
      () -> { B b = std("#8a7a58", "#e8dcc0", "#5f5238", 25, 17, 21, 8, 8, 6, true, 5, 2); fin(b, 25, 17, 21, 8, 2);
        b.poly(c("#8a7a58"), true, 3, 17, 12, 13, 12, 21); b.eye(11, 14, 3); b.smile(5, 18); return b.hline(17, 12, 44, c("#f4ecd0")).spots(c("#4a3f28"), 22, 13, 28, 13, 34, 13, 40, 14); });
  }

  /** Triggerfish: deep body, tall trigger spine, long soft fins, tiny tail, buck teeth, goofy face. */
    static B trigger(String m, String bel, String acc, String stripe, boolean spots, int look) {
        B b = new B(m, bel, acc);
        tail(b, b.accent, 38, 17, 11, 6, false);
        // long soft dorsal and anal fins running along the body
        b.poly(b.accent, 22, 9, 28, 3, 36, 4, 41, 10);
        rays(b, b.accent, 24, 9, 28, 3, 33, 3, 38, 5);
        b.poly(b.accent, 22, 25, 28, 31, 36, 30, 41, 24);
        rays(b, b.accent, 24, 25, 28, 31, 33, 31, 38, 29);
        // the trigger: a tall stiff spine at the front of the back
        b.poly(b.accent, 15, 9, 12, 0, 16, 0, 19, 9);
        b.line(14, 8, 14, 2, mixc(b.accent, DARK, 0.3), 1);
        rim(b, b.accent);
        b.body(23, 17, 16, 10);
        if (bel != null) {
            b.shade();
        }
        if (stripe != null) {
            b.bar(17, 2, c(stripe), 0).bar(24, 2, c(stripe), 0).bar(31, 2, c(stripe), 0);
        }
        if (spots) {
            b.spots(c("#f0f6fa"), 17, 12, 21, 13, 25, 12, 29, 14, 33, 13, 19, 17, 23, 16, 27, 18, 31, 17,
                    35, 17, 18, 21, 22, 22, 26, 21, 30, 22, 34, 21, 21, 25, 28, 26);
        }
        // little pectoral fin
        b.poly(b.accent, 21, 18, 27, 17, 29, 21, 24, 23);
        // goofy face
        b.poly(b.main, true, 8, 16, 4, 17, 3, 21, 8, 23);
        if (look == 2) {
            // the game's own glossy eye, rolled up in the corner, plus buck tooth and tongue
            b.eye(13, 9, 4, 1);
            b.set(5, 22, WHITE, false);
            b.set(6, 22, WHITE, false);
            b.set(5, 23, WHITE, false);
            b.set(6, 23, WHITE, false);
            b.set(4, 24, c("#ff6490"), false);
            b.set(5, 24, c("#ff6490"), false);
            b.line(8, 20, 3, 20, DARK, 1);
        } else if (look == 0) {
            // googly eye looking up and sideways, a buck tooth and a tongue
            b.ell(14, 11, 3.2, 3.2, WHITE, false);
            b.ell(13, 10, 1.5, 1.5, DARK, false);
            b.spots(c("#ffffff"), 4, 21);
            b.set(5, 22, WHITE, false);
            b.set(6, 22, WHITE, false);
            b.set(5, 23, WHITE, false);
            b.set(6, 23, WHITE, false);
            b.set(4, 24, c("#ff6490"), false);
            b.set(5, 24, c("#ff6490"), false);
            b.line(8, 20, 3, 20, DARK, 1);
        } else {
            // cross-eyed and smug
            b.ell(14, 11, 3.2, 3.2, WHITE, false);
            b.ell(15, 12, 1.4, 1.4, DARK, false);
            b.ell(9, 13, 2.2, 2.2, WHITE, false);
            b.ell(10, 14, 1.1, 1.1, DARK, false);
            b.line(8, 20, 3, 20, DARK, 1);
            b.set(6, 21, WHITE, false);
            b.set(6, 22, WHITE, false);
            b.set(5, 21, WHITE, false);
            b.set(5, 22, WHITE, false);
            b.blush(12, 17).blush(13, 17).blush(12, 18).blush(13, 18);
        }
        return b;
    }

  static B sunfish(String m, String bel, String acc, String spot) {
    B b = new B(m, bel, acc);
    b.poly(b.accent, 26, 6, 36, -1, 44, 4, 44, 17);       // dorsal
    b.poly(b.accent, 26, 28, 36, 35, 44, 30, 44, 17);     // anal
    rays(b, b.accent, 30, 8, 34, -1, 40, 0, 45, 6, 46, 14); rays(b, b.accent, 30, 26, 34, 35, 40, 34, 45, 28, 46, 20);
    b.body(26, 17, 17, 12).shade();
    b.ell(43, 17, 3, 11, b.accent, true);                  // clavus (tail fringe)
    b.poly(b.accent, 24, 20, 30, 21, 26, 27);              // pectoral
    b.eye(14, 12, 3); b.smile(10, 18);
    if (spot != null) b.spots(c(spot), 20, 9, 24, 8, 28, 10, 32, 12, 30, 16, 36, 15, 24, 14, 20, 17, 34, 20, 27, 22);
    return b;
  }
  static B manta(String m, String bel, String acc, String spot) {
    B b = new B(m, bel, acc);
    // Seen from above: horns in front, two wide wings swept back, a whip of a tail.
    b.line(40, 17, 55, 17, b.accent, 1, false);
    b.poly(b.main, true, 8, 13, 14, 12, 23, 5, 35, 0, 33, 7, 35, 12, 42, 16, 42, 18, 35, 22, 33, 27,
        35, 34, 23, 29, 14, 22, 8, 21);
    b.poly(b.accent, 9, 13, 2, 11, 1, 13, 4, 14, 8, 16);
    b.poly(b.accent, 9, 21, 2, 23, 1, 21, 4, 20, 8, 18);
    int patch = mixc(b.main, WHITE, 0.75);
    b.poly(patch, true, 15, 13, 23, 10, 28, 12, 22, 15);
    b.poly(patch, true, 15, 21, 23, 24, 28, 22, 22, 19);
    b.line(8, 15, 8, 19, DARK, 1);
    b.line(26, 17, 37, 17, mixc(b.main, DARK, 0.3), 1);
    b.poly(b.accent, 35, 16, 39, 14, 40, 17);
    b.eye(10, 13, 2);
    b.eye(10, 20, 2);
    if (spot != null) b.spots(c(spot), 27, 6, 31, 4, 29, 10, 27, 28, 31, 30, 29, 24, 33, 17);
    return b;
  }
  static B lion(String m, String stripe, String acc, String fanCol) {
    B b = new B(m, null, acc);
    for (int i = 0; i < 9; i++) { double a = -2.9 + i * 0.28; b.line(30 + 4 * Math.cos(a), 12 + 2 * Math.sin(a), 30 + 17 * Math.cos(a), 12 + 15 * Math.sin(a), c(fanCol), 1); }
    b.poly(c(fanCol), 22, 17, 12, 24, 22, 30, 30, 24);
    for (int i = 0; i < 6; i++) b.line(22, 18 + i * 2, 11, 24 - i * 0.2, c(stripe), 1);
    tail(b, b.accent, 39, 17, 11, 8, false);
    b.body(28, 17, 14, 8);
    b.eye(16, 13, 3);
    for (int i = 0; i < 6; i++) b.bar(20 + i * 3, 1.4, c(stripe), 0);
    b.poly(b.main, true, 10, 17, 16, 14, 16, 20); b.poly(0, 9, 14, 11, 12, 11, 15);
    return b;
  }
  static B spider(String m, String acc, String spot) {
    B b = new B(m, null, acc);
    int[][] legs = {{-1, -1}, {-1, 0}, {-1, 1}, {-1, 2}, {1, -1}, {1, 0}, {1, 1}, {1, 2}};
    for (int[] l : legs) { double sx = 28 + l[0] * 4, sy = 15 + l[1] * 2.5; double mx = sx + l[0] * 12, my = sy - 6 + l[1] * 3, ex = mx + l[0] * 6, ey = my + 14 + l[1] * 2;
      b.line(sx, sy, mx, my, b.main, 1, true); b.line(mx, my, ex, ey, b.main, 1, true); b.dot((int) mx, (int) my, b.accent); }
    b.line(24, 13, 9, 6, b.main, 2, true); b.ell(7, 5, 3.5, 2.8, b.accent, true); b.poly(0, 3, 4, 6, 5, 5, 7);
    b.line(32, 13, 47, 6, b.main, 2, true); b.ell(49, 5, 3.5, 2.8, b.accent, true); b.poly(0, 52, 4, 49, 5, 50, 7);
    b.ell(28, 17, 8, 6, b.main, true); b.ell(28, 17, 4, 3, b.accent);
    b.poly(b.main, true, 20, 13, 21, 10, 22, 13); b.poly(b.main, true, 34, 13, 35, 10, 36, 13); b.poly(b.main, true, 27, 22, 28, 25, 29, 22);
    b.eye(23, 12, 2, -1); b.eye(31, 12, 2);
    if (spot != null) b.spots(c(spot), 25, 16, 31, 16, 28, 19, 27, 14, 30, 14);
    return b;
  }
  static B nautilus(String shell, String stripe, String flesh) {
    return nautilus(shell, stripe, flesh, false);
  }

  static B nautilus(String shell, String stripe, String flesh, boolean shut) {
    B b = new B(shell, null, stripe);
    b.ell(33, 15, 13, 12, c(shell), true);
    b.pat(c(stripe), (x, y) -> { double a = Math.atan2(y - 17, x - 38) + Math.PI; return Math.hypot(x - 38, y - 17) > 3.5 && ((int) (a / (Math.PI / 9))) % 2 == 0; });
    b.pat(c(stripe), (x, y) -> Math.hypot(x - 38, y - 17) < 2.5);
    if (shut) {
      // The hood is a lid pulled over the opening.
      b.ell(20, 19, 8, 9, c(stripe), true).ell(19, 19, 5, 6, c(shell), true);
      b.line(13, 25, 26, 11, DARK, 1);
      return b;
    }
    b.ell(17, 21, 7, 5, c(flesh), false); b.ell(22, 18, 4, 4, c(flesh), false);
    for (int i = 0; i < 6; i++) b.line(12, 20 + i * 1.2, 3 + (i % 2) * 2, 18 + i * 2.2, c(flesh), 1);
    b.eye(15, 18, 3); return b;
  }
  /** A flatfish's fin: one band all round the body, ridged with rays. */
  private static void fringe(B b, double rx, double ry) {
    b.ell(28, 17, rx, ry, b.accent);
    for (double a = 0; a < Math.PI * 2; a += Math.PI / 14) {
      b.line(28 + (rx - 2.5) * Math.cos(a), 17 + (ry - 2.5) * Math.sin(a), 28 + (rx - 0.6) * Math.cos(a),
          17 + (ry - 0.6) * Math.sin(a), mixc(b.accent, DARK, 0.25), 1);
    }
  }

  /** The creatures that joined later. */
  private static void morePicks() {
    add("Anglerfish", "deep, glowing lure", () -> {
      B b = new B("#4a3a5a", "#7a6a8a", "#2f243e"); tail(b, b.accent, 39, 20, 11, 8, false);
      b.body(28, 20, 14, 11); b.line(26, 9, 22, 2, c("#6a5a7a"), 1); b.line(22, 2, 12, 3, c("#6a5a7a"), 1);
      b.ell(11, 4, 3.2, 3.2, c("#fff2a0")); b.ell(11, 4, 5, 5, c("#6a5a3a")); b.ell(11, 4, 3.2, 3.2, c("#fff2a0"));
      b.poly(DARK, 15, 21, 24, 21, 24, 27, 15, 27); b.poly(WHITE, 16, 21, 18, 24, 20, 21); b.poly(WHITE, 20, 21, 22, 25, 24, 21); b.poly(WHITE, 17, 27, 19, 24, 21, 27); b.poly(WHITE, 21, 27, 22, 24, 24, 27);
      b.eye(19, 14, 3); return b; },
      () -> { B b = new B("#2a3a5a", "#4a5a7a", "#1a2540"); tail(b, b.accent, 39, 20, 11, 8, false);
        b.body(28, 20, 14, 11); b.line(24, 9, 20, 3, c("#4a5a7a"), 1); b.line(20, 3, 12, 6, c("#4a5a7a"), 1);
        b.ell(11, 7, 2.6, 2.6, c("#7af0ff")); b.ell(11, 7, 4, 4, c("#2a6a7a")); b.ell(11, 7, 2.6, 2.6, c("#bafaff"));
        b.poly(DARK, 14, 22, 24, 22, 24, 28, 14, 28); for (int i = 0; i < 4; i++) b.poly(WHITE, 14 + i * 2.4, 22, 15 + i * 2.4, 25, 16 + i * 2.4, 22);
        b.eye(18, 15, 3); b.spots(c("#7af0ff"), 26, 14, 30, 13, 34, 15, 30, 18); return b; },
      () -> { B b = new B("#7a4a3a", "#b8806a", "#5a3226"); tail(b, b.accent, 39, 19, 11, 8, false);
        b.body(28, 19, 14, 11); b.line(26, 8, 20, 2, c("#9a6a5a"), 1); b.line(20, 2, 11, 4, c("#9a6a5a"), 1);
        b.ell(10, 5, 3, 3, c("#ffe66a")); b.poly(DARK, 14, 20, 24, 20, 24, 26, 14, 26);
        for (int i = 0; i < 4; i++) b.poly(WHITE, 15 + i * 2.4, 20, 16 + i * 2.4, 23, 17 + i * 2.4, 20); b.eye(19, 13, 3); return b; });
    add("Flounder", "flat, both eyes on top", () -> {
      B b = new B("#a88a5a", "#d8c490", "#8a6e40"); fringe(b, 21, 13); b.body(28, 17, 17, 8.5);
      tail(b, b.accent, 45, 17, 9, 7, false); b.eye(15, 11, 2); b.eye(19, 10, 2); b.smile(10, 19);
      b.blobs(c("#5a4426"), 22, 14, 28, 18, 34, 14, 31, 22, 24, 21); b.blobs(c("#e0cc9a"), 26, 12, 36, 18); return b; },
      () -> { B b = new B("#6f8a7a", "#a8c0a0", "#4f6a5a"); fringe(b, 21, 13); b.body(28, 17, 17, 8.5);
        tail(b, b.accent, 45, 17, 9, 7, false); b.eye(15, 11, 2); b.eye(19, 10, 2); b.smile(10, 19);
        b.spots(c("#e8f0d8"), 22, 14, 27, 12, 32, 15, 36, 18, 29, 20, 24, 19); return b; },
      () -> { B b = new B("#d8b888", "#f4e4c0", "#b89860"); fringe(b, 20, 12); b.body(28, 17, 16, 8);
        tail(b, b.accent, 44, 17, 9, 7, false); b.eye(15, 11, 3); b.eye(20, 10, 3); b.smile(10, 19);
        b.blobs(c("#c8683a"), 24, 14, 30, 16, 35, 13); return b; });
    add("Sea Urchin", "spiky ball", () -> {
      B b = new B("#6a3a8a", "#8a5aa8", "#4a2468"); for (double a = 3.3; a < 6.2; a += 0.22) b.line(28 + 7 * Math.cos(a), 22 + 7 * Math.sin(a), 28 + 15 * Math.cos(a), 22 + 15 * Math.sin(a), b.main, 1, true);
      b.ell(28, 23, 10, 8, b.main, true); b.ell(28, 27, 4, 2, c("#f0d8f8")); b.blobs(c("#a878c8"), 22, 20, 30, 19, 34, 24); b.eye(23, 21, 3, -1); b.eye(31, 21, 3); return b.smile(26, 27); },
      () -> { B b = new B("#d8503a", "#f08a6a", "#a83020"); for (double a = 3.2; a < 6.3; a += 0.3) b.line(28 + 8 * Math.cos(a), 22 + 8 * Math.sin(a), 28 + 12 * Math.cos(a), 22 + 12 * Math.sin(a), b.main, 2, true);
        b.ell(28, 23, 11, 9, b.main, true); b.eye(22, 19, 3, -1); b.eye(31, 19, 3); return b.smile(26, 25); },
      () -> { B b = new B("#4a8a5a", "#7ab88a", "#2f6a40"); for (double a = 3.3; a < 6.2; a += 0.18) b.line(28 + 7 * Math.cos(a), 22 + 7 * Math.sin(a), 28 + 14 * Math.cos(a), 22 + 14 * Math.sin(a), c("#2f6a40"), 1, true);
        b.ell(28, 23, 10, 8, b.main, true); b.blobs(c("#f0a0c0"), 22, 20, 28, 18, 34, 21, 26, 25); b.eye(23, 21, 3, -1); b.eye(31, 21, 3); return b.smile(26, 27); });
    add("Seahorse", "cute, curled tail", () -> {
      B b = new B("#f0c040", "#f8e090", "#d89a20");
      b.ell(20, 8, 5, 4.5, b.main, true); b.line(16, 9, 10, 10, b.main, 2, true); b.ell(23, 14, 5.5, 6, b.main, true); b.ell(25, 20, 5, 6, b.main, true);
      double[][] t = {{26, 25}, {27, 28}, {29, 30}, {32, 30}, {34, 28}, {33, 26}, {31, 26.5}}; for (double[] p : t) b.ell(p[0], p[1], 2, 2, b.main, true);
      b.poly(b.accent, 29, 13, 34, 9, 38, 11, 38, 19, 35, 21, 29, 18); rays(b, b.accent, 28, 16, 38, 9, 39, 14, 38, 20); b.poly(b.accent, 20, 3, 23, 0, 25, 4); b.eye(18, 6, 2);
      for (int i = 0; i < 4; i++) b.line(21, 12 + i * 3, 27, 12 + i * 3, c("#d89a20"), 1); return b; },
      () -> { B b = new B("#e86a9a", "#f8b0c8", "#c8487a");
        b.ell(20, 8, 5, 4.5, b.main, true); b.line(16, 9, 10, 10, b.main, 2, true); b.ell(23, 14, 5.5, 6, b.main, true); b.ell(25, 20, 5, 6, b.main, true);
        double[][] t = {{26, 25}, {27, 28}, {29, 30}, {32, 30}, {34, 28}, {33, 26}, {31, 26.5}}; for (double[] p : t) b.ell(p[0], p[1], 2, 2, b.main, true);
        b.poly(b.accent, 29, 13, 34, 9, 38, 11, 38, 19, 35, 21, 29, 18); rays(b, b.accent, 28, 16, 38, 9, 39, 14, 38, 20); b.eye(18, 6, 2); b.spots(c("#fff0f4"), 21, 13, 23, 16, 25, 19); return b; },
      () -> { B b = new B("#5a9ac8", "#a8d0e8", "#3a78a8");
        b.ell(20, 8, 5, 4.5, b.main, true); b.line(16, 9, 9, 10, b.main, 2, true); b.ell(23, 14, 5.5, 6, b.main, true); b.ell(25, 20, 5, 6, b.main, true);
        double[][] t = {{26, 25}, {27, 28}, {29, 30}, {32, 30}, {34, 28}, {33, 26}, {31, 26.5}}; for (double[] p : t) b.ell(p[0], p[1], 2, 2, b.main, true);
        b.poly(b.accent, 29, 13, 34, 9, 38, 11, 38, 19, 35, 21, 29, 18); rays(b, b.accent, 28, 16, 38, 9, 39, 14, 38, 20); b.poly(b.accent, 19, 3, 22, -1, 24, 4); b.eye(18, 6, 2); return b; });
    add("Jellyfish", "dome + tentacles", () -> {
      B b = new B("#e8a0d8", "#f8d8f0", "#c878b8"); b.ell(28, 13, 13, 11, b.main, true); b.poly(0, 12, 14, 44, 14, 44, 25, 12, 25);
      for (int i = 0; i < 6; i++) { double x0 = 17 + i * 4.4; for (int t = 0; t < 14 + (i % 2) * 4; t++) b.dot((int) (x0 + Math.sin(t * 0.7 + i) * 1.6), 15 + t, i % 2 == 0 ? b.accent : b.main); }
      b.blobs(c("#fff0fa"), 21, 7, 26, 5); b.line(24, 15, 24, 24, b.main, 2, true); b.line(32, 15, 32, 24, b.main, 2, true); return b.joy(28, 9); },
      () -> { B b = new B("#7ac8e8", "#c0ecf8", "#4aa0c8"); b.ell(28, 13, 13, 11, b.main, true); b.poly(0, 12, 14, 44, 14, 44, 25, 12, 25);
        for (int i = 0; i < 6; i++) { double x0 = 17 + i * 4.4; for (int t = 0; t < 14 + (i % 2) * 4; t++) b.dot((int) (x0 + Math.sin(t * 0.7 + i) * 1.6), 15 + t, i % 2 == 0 ? b.accent : b.main); }
        for (int i = 0; i < 5; i++) b.bar(18 + i * 4.5, 1, c("#a8e0f4"), 0); return b.joy(28, 9); },
      () -> { B b = new B("#f0e08a", "#fff8c8", "#d8b84a"); b.ell(28, 13, 12, 10, b.main, true); b.poly(0, 12, 14, 44, 14, 44, 25, 12, 25);
        b.ell(28, 12, 4, 3, c("#ffffff")); for (int i = 0; i < 5; i++) { double x0 = 19 + i * 4.5; for (int t = 0; t < 12 + (i % 2) * 5; t++) b.dot((int) (x0 + Math.sin(t * 0.6 + i) * 1.6), 15 + t, b.accent); }
        b.eye(23, 9, 2, -1); b.eye(31, 9, 2); return b.smile(26, 12); });
  
    add("Triggerfish", "",
        () -> trigger("#5a8a4a", "#c8d878", "#3a6a58", null, false, 0),
        () -> trigger("#e8a838", "#f8e098", "#2a7a9a", "#3a5a8a", false, 1),
        () -> trigger("#6f8fa8", "#dce8ee", "#3e5a74", null, true, 1));
    add("Sunfish", "",
        () -> sunfish("#8a98a8", "#d8dee4", "#6a788a", "#5a6878"),
        () -> sunfish("#a8c0d0", "#eef4f8", "#7a98b0", null),
        () -> sunfish("#c89aa8", "#f4dce0", "#a87888", "#8a5a6a"));
    add("Manta Ray", "",
        () -> manta("#2a3a50", null, "#1a2538", "#cfd8e4"),
        () -> manta("#5a6a78", null, "#3a4858", null),
        () -> manta("#3a6a9a", null, "#254a75", "#a8d0f0"));
    add("Lionfish", "",
        () -> lion("#f4e8d8", "#b8381e", "#c84a2a", "#d8603a"),
        () -> lion("#e89a3a", "#6a3a1a", "#b86a1a", "#f0b858"),
        () -> lion("#d8d0c0", "#3a2a2a", "#6a4a3a", "#a8805a"));
    add("Spider Crab", "",
        () -> spider("#e8643a", "#c8482a", "#f8c0a0"),
        () -> spider("#e8b8a8", "#c88a78", null),
        () -> spider("#8a6a4a", "#6a4a2a", "#e8d8b8"));
    add("Nautilus", "",
        () -> nautilus("#f4e8d0", "#b8683a", "#e8a898"),
        () -> nautilus("#f6e0ec", "#a878c0", "#e8a0c0"),
        () -> nautilus("#e0eef4", "#3a5a8a", "#a8c8e0"));
  }

  /** Three oysters, each shut and open. */
  private static void oysters() {
    String[][] looks = {{"#a89c88", "#c4b8a2", "#7a6e5a"}, {"#6f8a8a", "#92acac", "#4a6464"},
        {"#6a5a82", "#8a78a4", "#463a5c"}};
    List<Supplier<B>> shut = new ArrayList<>();
    List<Supplier<B>> open = new ArrayList<>();
    for (String[] look : looks) {
      shut.add(() -> {
        B b = new B(look[0], look[1], look[2]);
        b.ell(28, 20, 20, 11, b.main, true);
        b.ell(28, 16, 18, 8, b.belly, true);
        for (int i = 0; i < 7; i++) {
          b.line(28, 9, 11 + i * 5.7, 29, b.accent, 1, true);
        }
        b.line(8, 20, 48, 20, DARK, 1);
        return b.joy(28, 23);
      });
      open.add(() -> {
        B b = new B(look[0], look[1], look[2]);
        b.poly(b.main, true, 9, 20, 47, 20, 43, 5, 28, 2, 13, 5);
        b.poly(b.belly, true, 12, 19, 44, 19, 40, 7, 28, 5, 16, 7);
        b.ell(28, 25, 20, 7, b.main, true);
        b.ell(28, 23, 17, 4, c("#f0a0b4"));
        b.ell(28, 21, 4.5, 4.5, WHITE);
        b.dot(26, 19, c("#d6e8ff"));
        return b.joy(28, 26);
      });
    }
    DESIGNS.put("Oyster", shut);
    DESIGNS.put("Oyster open", open);
  }

  /** The other half of the nautilus and sea urchin: shut for one, lid up for the other. */
  private static void shells() {
    add("Nautilus shut", "",
        () -> nautilus("#f4e8d0", "#b8683a", "#e8a898", true),
        () -> nautilus("#f6e0ec", "#a878c0", "#e8a0c0", true),
        () -> nautilus("#e0eef4", "#3a5a8a", "#a8c8e0", true));
    add("Sea Urchin open", "",
        () -> openUrchin("#6a3a8a", "#8a5aa8", "#4a2468"),
        () -> openUrchin("#d8503a", "#f08a6a", "#a83020"),
        () -> openUrchin("#4a8a5a", "#7ab88a", "#2f6a40"));
  }

  /** A sea urchin with its top lifted like a lid, golden inside. */
  static B openUrchin(String shell, String light, String spike) {
    B b = new B(shell, light, spike);
    for (double a = -0.2; a < 3.4; a += 0.3) {
      b.line(28 + 9 * Math.cos(a), 24 + 5 * Math.sin(a), 28 + 15 * Math.cos(a), 24 + 9 * Math.sin(a), c(spike), 1);
    }
    for (double a = 3.5; a < 6.0; a += 0.3) {
      b.line(28 + 9 * Math.cos(a), 8 + 5 * Math.sin(a), 28 + 14 * Math.cos(a), 8 + 9 * Math.sin(a), c(spike), 1);
    }
    b.ell(28, 8, 10, 5, b.main, true);
    b.ell(28, 25, 12, 7, b.main, true);
    b.ell(28, 22, 10, 3.5, b.belly, true);
    b.ell(28, 21, 7, 2.5, c("#f4c04a"), true);
    return b;
  }

  /**
   * @param name the species' English name
   * @param skin which look
   * @return the main body colour of that look, as a web colour
   */
  /** Main colour of a species skin as {@code #rrggbb}. */
  public static String color(String name, int skin) {
    List<Supplier<B>> skins = DESIGNS.get(name);
    int main = skins.get(Math.floorMod(skin, skins.size())).get().main;
    return String.format("#%06x", main & 0xFFFFFF);
  }
}
