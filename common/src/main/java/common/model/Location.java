package common.model;

import java.io.Serializable;

/**
 * Represents a 3D location with a name.
 * <p>
 * Fields:
 * - x: double (cannot be null)
 * - y: long (cannot be null)
 * - z: long (cannot be null)
 * - name: String (cannot be null or empty)
 * </p>
 */
public class Location implements Serializable {
    private static final long serialVersionUID = 1L;

    /** X coordinate (double precision). */
    private final Double x;

    /** Y coordinate (long). */
    private final Long y;

    /** Z coordinate (long). */
    private final Long z;

    /** Name of the location; cannot be null or empty. */
    private final String name;

    /**
     * Constructs a Location instance.
     *
     * @param x    the X coordinate (non-null)
     * @param y    the Y coordinate (non-null)
     * @param z    the Z coordinate (non-null)
     * @param name the location name (non-null, non-empty)
     */
    public Location(Double x, Long y, Long z, String name) {
        if (x == null) {
            throw new IllegalArgumentException("x cannot be null");
        }
        if (y == null) {
            throw new IllegalArgumentException("y cannot be null");
        }
        if (z == null) {
            throw new IllegalArgumentException("z cannot be null");
        }
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("name cannot be null or empty");
        }
        this.x = x;
        this.y = y;
        this.z = z;
        this.name = name;
    }

    public Double getX() {
        return x;
    }

    public Long getY() {
        return y;
    }

    public Long getZ() {
        return z;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Location{x=" + x + ", y=" + y + ", z=" + z + ", name='" + name + "'}";
    }
}
