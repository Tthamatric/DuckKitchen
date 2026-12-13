package duckkitchen.logic.fishing;

/**
 * A rock or wreck the hook and the creatures cannot pass through.
 *
 * @param x left edge
 * @param y top edge
 * @param width width in pixels
 * @param height height in pixels
 */
public record Solid(double x, double y, double width, double height) {

    /**
     * Finds how far a circle must move to stop touching this solid.
     *
     * @param cx circle centre
     * @param cy circle centre
     * @param radius circle radius
     * @return {dx, dy} to add to the centre, or null if the circle does not touch
     */
    public double[] pushOut(double cx, double cy, double radius) {
        double nearX = Math.clamp(cx, x, x + width);
        double nearY = Math.clamp(cy, y, y + height);
        double dx = cx - nearX;
        double dy = cy - nearY;
        double distance = Math.hypot(dx, dy);
        if (distance >= radius) {
            return null;
        }
        if (distance > 0) {
            return new double[] {dx / distance * (radius - distance),
                dy / distance * (radius - distance)};
        }
        // The centre is inside: leave through the nearest side.
        double left = cx - x;
        double right = x + width - cx;
        double top = cy - y;
        double bottom = y + height - cy;
        double least = Math.min(Math.min(left, right), Math.min(top, bottom));
        if (least == left) {
            return new double[] {-(left + radius), 0};
        } else if (least == right) {
            return new double[] {right + radius, 0};
        } else if (least == top) {
            return new double[] {0, -(top + radius)};
        }
        return new double[] {0, bottom + radius};
    }

    /**
     * Finds how far a box must move to stop overlapping this solid, by the shortest way.
     *
     * @param cx box centre
     * @param cy box centre
     * @param halfWidth half the box's width
     * @param halfHeight half the box's height
     * @return {dx, dy} to add to the centre, or null if they do not overlap
     */
    public double[] pushOutBox(double cx, double cy, double halfWidth, double halfHeight) {
        double left = cx + halfWidth - x;
        double right = x + width - (cx - halfWidth);
        double top = cy + halfHeight - y;
        double bottom = y + height - (cy - halfHeight);
        double least = Math.min(Math.min(left, right), Math.min(top, bottom));
        if (least <= 1e-9) {
            return null;
        }
        if (least == top) {
            return new double[] {0, -top};
        } else if (least == bottom) {
            return new double[] {0, bottom};
        } else if (least == left) {
            return new double[] {-left, 0};
        }
        return new double[] {right, 0};
    }

    /**
     * A point on the way around this solid, clockwise from the top left, with rounded corners.
     *
     * @param distance how far along the way, in pixels; wraps around
     * @param offset how far the way is from the solid
     * @return {x, y, tilt in degrees}: 0 on top, 90 on the right side, 180 underneath
     */
    public double[] along(double distance, double offset) {
        double corner = offset * Math.PI / 2;
        double around = 2 * width + 2 * height + 4 * corner;
        double[] sides = {width, height, width, height};
        double[][] starts = {{x, y}, {x + width, y}, {x + width, y + height}, {x, y + height}};
        double s = (distance % around + around) % around;
        int side = 0;
        while (side < 3 && s > sides[side] + corner) {
            s -= sides[side] + corner;
            side++;
        }
        double[] start = starts[side];
        double[] end = starts[(side + 1) % 4];
        double share = Math.min(1, s / sides[side]);
        double turned = side * 90 + Math.clamp((s - sides[side]) / corner, 0, 1) * 90;
        double angle = Math.toRadians(turned);
        return new double[] {start[0] + (end[0] - start[0]) * share + Math.sin(angle) * offset,
            start[1] + (end[1] - start[1]) * share - Math.cos(angle) * offset, turned};
    }
}
