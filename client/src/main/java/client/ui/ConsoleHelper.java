package client.ui;

import common.model.*;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ConsoleHelper {
    private static final List<String> DIFFICULTY_VALUES =
            Arrays.asList("EASY", "NORMAL", "VERY_HARD", "IMPOSSIBLE");

    /**
     * Prompts the user for all fields of a LabWork, validating each.
     * Keeps asking until correct input is provided.
     *
     * @param sc    Scanner to read from System.in
     * @param owner The login of the current user (owner)
     */
    public static LabWork promptForLabWork(Scanner sc, String owner) {
        // 1) Name (non-empty)
        String name;
        while (true) {
            System.out.print("Enter name: ");
            name = sc.nextLine().trim();
            if (!name.isEmpty()) break;
            System.out.println("Name cannot be empty. Please try again.");
        }

        // 2) coord_x (Integer > -901)
        int coordX;
        while (true) {
            System.out.print("Enter coordinate x (integer > -901): ");
            String line = sc.nextLine().trim();
            try {
                coordX = Integer.parseInt(line);
                if (coordX <= -901) {
                    System.out.println("x must be > -901. Please try again.");
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please enter a valid integer greater than -901.");
            }
        }

        // 3) coord_y (Integer)
        int coordY;
        while (true) {
            System.out.print("Enter coordinate y (integer): ");
            String line = sc.nextLine().trim();
            try {
                coordY = Integer.parseInt(line);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please enter a valid integer for y.");
            }
        }

        Coordinates coords = new Coordinates(coordX, coordY);

        // 4) minimalPoint (Double > 0)
        double minimalPoint;
        while (true) {
            System.out.print("Enter minimalPoint (double > 0): ");
            String line = sc.nextLine().trim();
            try {
                minimalPoint = Double.parseDouble(line);
                if (minimalPoint <= 0) {
                    System.out.println("minimalPoint must be greater than 0. Try again.");
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid double. Please enter a valid number for minimalPoint.");
            }
        }

        // 5) averagePoint (Double > 0)
        double averagePoint;
        while (true) {
            System.out.print("Enter averagePoint (double > 0): ");
            String line = sc.nextLine().trim();
            try {
                averagePoint = Double.parseDouble(line);
                if (averagePoint <= 0) {
                    System.out.println("averagePoint must be greater than 0. Try again.");
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid double. Please enter a valid number for averagePoint.");
            }
        }

        // 6) difficulty (one of the enum values)
        String diff;
        while (true) {
            System.out.print("Enter difficulty " + DIFFICULTY_VALUES + ": ");
            diff = sc.nextLine().trim().toUpperCase();
            if (DIFFICULTY_VALUES.contains(diff)) {
                break;
            }
            System.out.println("Invalid difficulty. Choose one of " + DIFFICULTY_VALUES);
        }
        Difficulty difficulty = Difficulty.valueOf(diff);

        // 7) Author name (non-empty)
        String authorName;
        while (true) {
            System.out.print("Enter author name: ");
            authorName = sc.nextLine().trim();
            if (!authorName.isEmpty()) break;
            System.out.println("Author name cannot be empty. Try again.");
        }

        // 8) Author height (Float > 0)
        float authorHeight;
        while (true) {
            System.out.print("Enter author height (float > 0): ");
            String line = sc.nextLine().trim();
            try {
                authorHeight = Float.parseFloat(line);
                if (authorHeight <= 0) {
                    System.out.println("Height must be > 0. Try again.");
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid float. Please enter a valid number for height.");
            }
        }

        // 9) Author weight (Integer > 0)
        int authorWeight;
        while (true) {
            System.out.print("Enter author weight (integer > 0): ");
            String line = sc.nextLine().trim();
            try {
                authorWeight = Integer.parseInt(line);
                if (authorWeight <= 0) {
                    System.out.println("Weight must be > 0. Try again.");
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please enter a valid number for weight.");
            }
        }

        // 10) Passport ID (optional)
        System.out.print("Enter passportID (optional, press Enter to skip): ");
        String passport = sc.nextLine().trim();
        if (passport.isEmpty()) passport = null;

        // 11) Location x (Double)
        double locX;
        while (true) {
            System.out.print("Enter location x (double): ");
            String line = sc.nextLine().trim();
            try {
                locX = Double.parseDouble(line);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid double. Please enter a valid number for location x.");
            }
        }

        // 12) Location y (Long)
        long locY;
        while (true) {
            System.out.print("Enter location y (long): ");
            String line = sc.nextLine().trim();
            try {
                locY = Long.parseLong(line);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid long. Please enter a valid number for location y.");
            }
        }

        // 13) Location z (Long)
        long locZ;
        while (true) {
            System.out.print("Enter location z (long): ");
            String line = sc.nextLine().trim();
            try {
                locZ = Long.parseLong(line);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid long. Please enter a valid number for location z.");
            }
        }

        // 14) Location name (non-empty)
        String locName;
        while (true) {
            System.out.print("Enter location name: ");
            locName = sc.nextLine().trim();
            if (!locName.isEmpty()) break;
            System.out.println("Location name cannot be empty. Try again.");
        }

        // Build objects
        Person author = new Person(authorName, authorHeight, authorWeight, passport,
                new Location(locX, locY, locZ, locName));
        LabWork lw = new LabWork(0, name, coords, null, minimalPoint, averagePoint,
                difficulty, author, owner);

        // Server will set ID & creationDate
        return lw;
    }
}
