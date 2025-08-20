package common.model;

import java.io.Serializable;

/**
 * Represents a person (the author) of a LabWork.
 * <p>
 * Fields:
 * - name: String (non-null, non-empty)
 * - height: Float (non-null, > 0)
 * - weight: Integer (non-null, > 0)
 * - passportID: String (nullable)
 * - location: Location (non-null)
 * </p>
 */
public class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Person’s name; cannot be null or empty. */
    private final String name;

    /** Person’s height in meters; must be > 0. */
    private final Float height;

    /** Person’s weight in kilograms; must be > 0. */
    private final Integer weight;

    /** Passport ID; may be null. */
    private final String passportID;

    /** Person’s location; cannot be null. */
    private final Location location;

    /**
     * Constructs a Person instance.
     *
     * @param name       the person’s name (non-null, non-empty)
     * @param height     the person’s height (must be > 0)
     * @param weight     the person’s weight (must be > 0)
     * @param passportID the passport ID (may be null)
     * @param location   the person’s location (non-null)
     */
    public Person(String name, Float height, Integer weight, String passportID, Location location) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("name cannot be null or empty");
        }
        if (height == null || height <= 0) {
            throw new IllegalArgumentException("height must be > 0");
        }
        if (weight == null || weight <= 0) {
            throw new IllegalArgumentException("weight must be > 0");
        }
        if (location == null) {
            throw new IllegalArgumentException("location cannot be null");
        }
        this.name = name;
        this.height = height;
        this.weight = weight;
        this.passportID = passportID;
        this.location = location;
    }

    public String getName() {
        return name;
    }

    public Float getHeight() {
        return height;
    }

    public Integer getWeight() {
        return weight;
    }

    public String getPassportID() {
        return passportID;
    }

    public Location getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return "Person{" +
                "name='" + name + '\'' +
                ", height=" + height +
                ", weight=" + weight +
                ", passportID='" + passportID + '\'' +
                ", location=" + location +
                '}';
    }
}
