package common.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a laboratory work entry.
 * <p>
 * Fields:
 * - id: unique identifier (assigned by server/database)
 * - name: non-null, non-empty
 * - coordinates: non-null, must satisfy its own constraints
 * - creationDate: assigned by server/database, non-null
 * - minimalPoint: non-null, > 0
 * - averagePoint: non-null, > 0
 * - difficulty: non-null, one of the Difficulty enum
 * - author: non-null, must satisfy Person constraints
 * - ownerLogin: non-null, login of the user who created this entry
 * </p>
 */
public class LabWork implements Serializable, Comparable<LabWork>  {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String name;
    private final Coordinates coordinates;
    private final LocalDate creationDate;
    private final Double minimalPoint;
    private final Double averagePoint;
    private final Difficulty difficulty;
    private final Person author;
    private final String ownerLogin;

    /**
     * Constructs a LabWork instance.
     *
     * @param id            the unique identifier (0 if not yet assigned)
     * @param name          the lab work name (non-null, non-empty)
     * @param coordinates   the Coordinates object (non-null)
     * @param creationDate  the creation date (non-null)
     * @param minimalPoint  minimal point value (> 0)
     * @param averagePoint  average point value (> 0)
     * @param difficulty    difficulty level (non-null)
     * @param author        Person who authored (non-null)
     * @param ownerLogin    login of the creator (non-null, non-empty)
     */
    public LabWork(int id,
                   String name,
                   Coordinates coordinates,
                   LocalDate creationDate,
                   Double minimalPoint,
                   Double averagePoint,
                   Difficulty difficulty,
                   Person author,
                   String ownerLogin) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("name cannot be null or empty");
        }
        if (coordinates == null) {
            throw new IllegalArgumentException("coordinates cannot be null");
        }
//        if (creationDate == null) {
//            throw new IllegalArgumentException("creationDate cannot be null");
//        }
        if (minimalPoint == null || minimalPoint <= 0) {
            throw new IllegalArgumentException("minimalPoint must be > 0");
        }
        if (averagePoint == null || averagePoint <= 0) {
            throw new IllegalArgumentException("averagePoint must be > 0");
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("difficulty cannot be null");
        }
        if (author == null) {
            throw new IllegalArgumentException("author cannot be null");
        }
        if (ownerLogin == null || ownerLogin.isEmpty()) {
            throw new IllegalArgumentException("ownerLogin cannot be null or empty");
        }
        this.id = id;
        this.name = name;
        this.coordinates = coordinates;
        this.creationDate = creationDate;
        this.minimalPoint = minimalPoint;
        this.averagePoint = averagePoint;
        this.difficulty = difficulty;
        this.author = author;
        this.ownerLogin = ownerLogin;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public Double getMinimalPoint() {
        return minimalPoint;
    }

    public Double getAveragePoint() {
        return averagePoint;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public Person getAuthor() {
        return author;
    }

    public String getOwnerLogin() {
        return ownerLogin;
    }

    @Override
    public String toString() {
        return "LabWork{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", coordinates=" + coordinates +
                ", creationDate=" + creationDate +
                ", minimalPoint=" + minimalPoint +
                ", averagePoint=" + averagePoint +
                ", difficulty=" + difficulty +
                ", author=" + author +
                ", ownerLogin='" + ownerLogin + '\'' +
                '}';
    }

    /**
     * Define a natural order: first by minimalPoint, then by id to break ties.
     */
    @Override
    public int compareTo(LabWork other) {
        int cmp = this.minimalPoint.compareTo(other.minimalPoint);
        if (cmp != 0) return cmp;
        return Integer.compare(this.id, other.id);
    }

}
