package common.model;

import java.io.Serializable;

/**
 * Represents a pair of (x, y) coordinates.
 * <p>
 * Constraints:
 * - x must be > -901
 * - y must be non-null
 * </p>
 */
public class Coordinates implements Serializable {
    private static final long serialVersionUID = 1L;

    /** X coordinate; must be greater than -901. */
    private final Integer x;

    /** Y coordinate; cannot be null. */
    private final Integer y;

    /**
     * Creates a new Coordinates instance.
     *
     * @param x the X value (must be > -901)
     * @param y the Y value (cannot be null)
     */
    public Coordinates(Integer x, Integer y) {
        if (x == null || x <= -901) {
            throw new IllegalArgumentException("x must be > -901");
        }
        if (y == null) {
            throw new IllegalArgumentException("y cannot be null");
        }
        this.x = x;
        this.y = y;
    }

    public Integer getX() {
        return x;
    }

    public Integer getY() {
        return y;
    }

    @Override
    public String toString() {
        return "Coordinates{x=" + x + ", y=" + y + '}';
    }
}
