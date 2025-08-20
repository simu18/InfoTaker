package client.gui;

import common.model.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Utility class providing dialogs for creating or editing LabWork instances.
 */
public class Dialogs {
    private static final List<String> DIFFICULTY_VALUES =
            Arrays.asList("EASY", "NORMAL", "VERY_HARD", "IMPOSSIBLE");

    /**
     * Shows a dialog to add or update a LabWork.
     *
     * @param existing the existing LabWork to edit, or null to create new
     * @param owner    the login of the current user (will be set on the LabWork)
     * @param bundle   the ResourceBundle for localization
     * @return the new or edited LabWork, or null if the user cancelled
     */
    public static LabWork showLabWorkDialog(LabWork existing, String owner, ResourceBundle bundle) {
        Dialog<LabWork> dialog = new Dialog<>();
        dialog.setTitle(existing == null
                ? bundle.getString("btn.add")
                : bundle.getString("btn.update"));

        ButtonType okType = new ButtonType(bundle.getString("button.ok"), ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType(bundle.getString("button.cancel"), ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(okType, cancelType);

        // Fields
        TextField nameField = new TextField();
        nameField.setPromptText(bundle.getString("col.name"));
        if (existing != null) nameField.setText(existing.getName());

        TextField xField = new TextField();
        xField.setPromptText(bundle.getString("col.coordX"));
        if (existing != null) xField.setText(String.valueOf(existing.getCoordinates().getX()));

        TextField yField = new TextField();
        yField.setPromptText(bundle.getString("col.coordY"));
        if (existing != null) yField.setText(String.valueOf(existing.getCoordinates().getY()));

        TextField minField = new TextField();
        minField.setPromptText(bundle.getString("col.minimalPoint"));
        if (existing != null) minField.setText(String.valueOf(existing.getMinimalPoint()));

        TextField avgField = new TextField();
        avgField.setPromptText(bundle.getString("col.averagePoint"));
        if (existing != null) avgField.setText(String.valueOf(existing.getAveragePoint()));

        ComboBox<String> diffBox = new ComboBox<>();
        diffBox.getItems().setAll(DIFFICULTY_VALUES);
        diffBox.setValue(existing != null
                ? existing.getDifficulty().name()
                : DIFFICULTY_VALUES.get(0));

        TextField authorNameField = new TextField();
        authorNameField.setPromptText(bundle.getString("col.author"));
        if (existing != null) authorNameField.setText(existing.getAuthor().getName());

        TextField heightField = new TextField();
        heightField.setPromptText(bundle.getString("author.height"));
        if (existing != null) heightField.setText(String.valueOf(existing.getAuthor().getHeight()));

        TextField weightField = new TextField();
        weightField.setPromptText(bundle.getString("author.weight"));
        if (existing != null) weightField.setText(String.valueOf(existing.getAuthor().getWeight()));

        TextField passportField = new TextField();
        passportField.setPromptText(bundle.getString("author.passportID"));
        if (existing != null && existing.getAuthor().getPassportID() != null)
            passportField.setText(existing.getAuthor().getPassportID());

        TextField locXField = new TextField();
        locXField.setPromptText(bundle.getString("location.x"));
        if (existing != null) locXField.setText(String.valueOf(existing.getAuthor().getLocation().getX()));

        TextField locYField = new TextField();
        locYField.setPromptText(bundle.getString("location.y"));
        if (existing != null) locYField.setText(String.valueOf(existing.getAuthor().getLocation().getY()));

        TextField locZField = new TextField();
        locZField.setPromptText(bundle.getString("location.z"));
        if (existing != null) locZField.setText(String.valueOf(existing.getAuthor().getLocation().getZ()));

        TextField locNameField = new TextField();
        locNameField.setPromptText(bundle.getString("location.name"));
        if (existing != null) locNameField.setText(existing.getAuthor().getLocation().getName());

        // Layout
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(20));

        int row = 0;
        grid.add(new Label(bundle.getString("col.name")),       0, row); grid.add(nameField, 1, row++);
        grid.add(new Label(bundle.getString("col.coordX")),     0, row); grid.add(xField,    1, row++);
        grid.add(new Label(bundle.getString("col.coordY")),     0, row); grid.add(yField,    1, row++);
        grid.add(new Label(bundle.getString("col.minimalPoint")),0,row); grid.add(minField,  1, row++);
        grid.add(new Label(bundle.getString("col.averagePoint")),0,row); grid.add(avgField,  1, row++);
        grid.add(new Label(bundle.getString("col.difficulty")), 0, row); grid.add(diffBox,   1, row++);
        grid.add(new Label(bundle.getString("col.author")),     0, row); grid.add(authorNameField, 1, row++);
        grid.add(new Label(bundle.getString("author.height")),  0, row); grid.add(heightField, 1, row++);
        grid.add(new Label(bundle.getString("author.weight")),  0, row); grid.add(weightField, 1, row++);
        grid.add(new Label(bundle.getString("author.passportID")),0,row); grid.add(passportField,1,row++);
        grid.add(new Label(bundle.getString("location.x")),     0, row); grid.add(locXField, 1, row++);
        grid.add(new Label(bundle.getString("location.y")),     0, row); grid.add(locYField, 1, row++);
        grid.add(new Label(bundle.getString("location.z")),     0, row); grid.add(locZField, 1, row++);
        grid.add(new Label(bundle.getString("location.name")),  0, row); grid.add(locNameField,1,row++);

        dialog.getDialogPane().setContent(grid);

        // Convert result
        dialog.setResultConverter(button -> {
            if (button == okType) {
                // Validate and build objects
                try {
                    String nameVal = nameField.getText().trim();
                    int xVal = Integer.parseInt(xField.getText().trim());
                    int yVal = Integer.parseInt(yField.getText().trim());
                    double minVal = Double.parseDouble(minField.getText().trim());
                    double avgVal = Double.parseDouble(avgField.getText().trim());
                    Difficulty difficulty = Difficulty.valueOf(diffBox.getValue());
                    String authName = authorNameField.getText().trim();
                    float authHeight = Float.parseFloat(heightField.getText().trim());
                    int authWeight = Integer.parseInt(weightField.getText().trim());
                    String passport = passportField.getText().trim().isEmpty()
                            ? null : passportField.getText().trim();
                    double lx = Double.parseDouble(locXField.getText().trim());
                    long ly = Long.parseLong(locYField.getText().trim());
                    long lz = Long.parseLong(locZField.getText().trim());
                    String lname = locNameField.getText().trim();

                    Coordinates coords = new Coordinates(xVal, yVal);
                    Location  loc    = new Location(lx, ly, lz, lname);
                    Person author   = new Person(authName, authHeight, authWeight, passport, loc);

                    return new LabWork(
                            existing == null ? 0 : existing.getId(),
                            nameVal, coords, null,
                            minVal, avgVal, difficulty, author, owner
                    );
                } catch (Exception ex) {
                    // Show user-friendly error and keep dialog open
                    Alert alert = new Alert(Alert.AlertType.ERROR,
                            ex.getMessage(), ButtonType.OK);
                    alert.setHeaderText(bundle.getString("error.invalidInput"));
                    alert.showAndWait();
                    return null;
                }
            }
            return null;
        });

        Optional<LabWork> result = dialog.showAndWait();
        return result.orElse(null);
    }
}
