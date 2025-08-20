package client.gui;

import common.commands.*;
import common.commands.CommandRequest;
import common.commands.CommandResponse;
import common.commands.ShowCommandRequest;
import common.model.LabWork;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.application.Platform;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import java.util.Optional;
import common.commands.*;


/**
 * Controller for the main application window.
 */
public class MainController {

    @FXML private Label welcomeLabel;
    @FXML private ComboBox<Locale> langCombo;

    @FXML private TableView<LabWork> tableView;
    @FXML private TableColumn<LabWork, Integer> colId;
    @FXML private TableColumn<LabWork, String>  colName;
    @FXML private TableColumn<LabWork, Integer> colCoordX;
    @FXML private TableColumn<LabWork, Integer> colCoordY;
    @FXML private TableColumn<LabWork, Double>  colMinPoint;
    @FXML private TableColumn<LabWork, Double>  colAvgPoint;
    @FXML private TableColumn<LabWork, String>  colDifficulty;
    @FXML private TableColumn<LabWork, String>  colAuthor;
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnRemoveById;
    @FXML private Button btnRemoveLower;
    @FXML private Button btnAverage;
    @FXML private Button btnDescMinimal;
    @FXML private Button btnFilterByName;
    @FXML private Button btnRefresh;
    @FXML private Button btnHelp;
    @FXML private Button btnExit;


    @FXML private Canvas drawCanvas;

    private final ObservableList<LabWork> dataList = FXCollections.observableArrayList();

    private static final Locale[] SUPPORTED_LOCALES = {
            new Locale("en"),
            new Locale("pt"),
            new Locale("it"),
            new Locale("es", "HN")
    };

    private String login;
    private String passHash;
    private ResourceBundle bundle;

    @FXML
    public void initialize() {
        langCombo.getItems().addAll(SUPPORTED_LOCALES);
        langCombo.setValue(Locale.getDefault());

        langCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Locale locale, boolean empty) {
                super.updateItem(locale, empty);
                setText(empty || locale == null ? "" : locale.getDisplayLanguage(locale));
            }
        });
        langCombo.setButtonCell(langCombo.getCellFactory().call(null));

        langCombo.setOnAction(event -> {
            Locale selected = langCombo.getValue();
            bundle = ResourceBundle.getBundle("bundles.Labels", selected);
            reloadTexts();
        });

        setupTable();

        // ADD
        btnAdd.setOnAction(e -> {
            LabWork lw = Dialogs.showLabWorkDialog(null,login, bundle);
            if (lw != null) {
                sendRequest(new AddCommandRequest(login, passHash, lw));
                loadDataFromServer();
            }
        });

// UPDATE
        btnUpdate.setOnAction(e -> {
            LabWork selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            LabWork updated = Dialogs.showLabWorkDialog(selected, login, bundle);

            if (updated != null) {
                sendRequest(new UpdateCommandRequest(login, passHash, selected.getId(), updated));
                loadDataFromServer();
            }
        });

// REMOVE BY ID
        btnRemoveById.setOnAction(e -> {
            TextInputDialog dlg = new TextInputDialog();
            dlg.setTitle(bundle.getString("btn.removeById"));
            dlg.setHeaderText(bundle.getString("prompt.enterId"));
            Optional<String> res = dlg.showAndWait();
            res.ifPresent(idStr -> {
                try {
                    int id = Integer.parseInt(idStr);
                    sendRequest(new RemoveByIdRequest(login, passHash, id));
                    loadDataFromServer();
                } catch (NumberFormatException ex) {
                    // show invalid input alert
                }
            });
        });

// REMOVE LOWER
        btnRemoveLower.setOnAction(e -> {
            LabWork cmp = Dialogs.showLabWorkDialog(null,login, bundle);
            if (cmp != null) {
                sendRequest(new RemoveLowerRequest(login, passHash, cmp));
                loadDataFromServer();
            }
        });

// AVERAGE minimalPoint
        btnAverage.setOnAction(e -> {
            CommandResponse resp = sendRequest(new AverageRequest(login, passHash));
            Alert a = new Alert(Alert.AlertType.INFORMATION, resp.getMessage());
            a.showAndWait();
        });

// PRINT DESCENDING minimalPoint
        btnDescMinimal.setOnAction(e -> {
            CommandResponse resp = sendRequest(new PrintDescendingRequest(login, passHash));
            Alert a = new Alert(Alert.AlertType.INFORMATION, resp.getMessage());
            a.showAndWait();
        });

// FILTER BY NAME
        btnFilterByName.setOnAction(e -> {
            TextInputDialog dlg = new TextInputDialog();
            dlg.setTitle(bundle.getString("btn.filter"));
            dlg.setHeaderText(bundle.getString("prompt.enterNamePrefix"));
            Optional<String> res = dlg.showAndWait();
            res.ifPresent(pref -> {
                CommandResponse resp = sendRequest(new FilterByNameRequest(login, passHash, pref));
                dataList.setAll(resp.getPayload());
                drawVisualization();
            });
        });

// REFRESH (show all)
        btnRefresh.setOnAction(e -> loadDataFromServer());

// HELP
        btnHelp.setOnAction(e -> {
            CommandResponse resp = sendRequest(new HelpCommandRequest(login, passHash));
            Alert a = new Alert(Alert.AlertType.INFORMATION, resp.getMessage());
            a.setHeaderText("Help");
            a.showAndWait();
        });

// EXIT
        btnExit.setOnAction(e -> {
            Platform.exit();
        });

    }

    public void initData(String login, String passHash, ResourceBundle bundle) {
        this.login = login;
        this.passHash = passHash;
        this.bundle = bundle;

        Platform.runLater(() -> {
            reloadTexts();
            loadDataFromServer();
        });
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCoordX.setCellValueFactory(new PropertyValueFactory<>("coordinates.x"));
        colCoordY.setCellValueFactory(new PropertyValueFactory<>("coordinates.y"));
        colMinPoint.setCellValueFactory(new PropertyValueFactory<>("minimalPoint"));
        colAvgPoint.setCellValueFactory(new PropertyValueFactory<>("averagePoint"));
        colDifficulty.setCellValueFactory(new PropertyValueFactory<>("difficulty"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("ownerLogin"));

        tableView.setItems(dataList);
    }



    private void loadDataFromServer() {
        CommandResponse resp = sendRequest(new ShowCommandRequest(login, passHash));
        if (resp.isSuccess() && resp.getPayload() != null) {
            dataList.setAll(resp.getPayload());
            drawVisualization();
        } else {
            System.err.println("Failed to load data: " + resp.getMessage());
        }
    }

    private void drawVisualization() {
        GraphicsContext gc = drawCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, drawCanvas.getWidth(), drawCanvas.getHeight());

        double width = drawCanvas.getWidth();
        double height = drawCanvas.getHeight();

        int minX = dataList.stream().mapToInt(lw -> lw.getCoordinates().getX()).min().orElse(0);
        int maxX = dataList.stream().mapToInt(lw -> lw.getCoordinates().getX()).max().orElse(1);
        int minY = dataList.stream().mapToInt(lw -> lw.getCoordinates().getY()).min().orElse(0);
        int maxY = dataList.stream().mapToInt(lw -> lw.getCoordinates().getY()).max().orElse(1);

        for (LabWork lw : dataList) {
            int xVal = lw.getCoordinates().getX();
            int yVal = lw.getCoordinates().getY();

            double x = ((xVal - minX) / (double)(maxX - minX)) * (width - 20) + 10;
            double y = ((yVal - minY) / (double)(maxY - minY)) * (height - 20) + 10;
            double size = lw.getMinimalPoint() * 2;

            gc.setFill(Color.hsb((lw.getOwnerLogin().hashCode() & 0xFFFF) / (double) 0xFFFF * 360, 0.7, 0.7));
            gc.fillOval(x - size / 2, y - size / 2, size, size);
        }
    }

    private void reloadTexts() {
        if (bundle == null || welcomeLabel == null) return;

        String pattern = bundle.getString("main.welcome");
        welcomeLabel.setText(MessageFormat.format(pattern, login));

        Stage stage = (Stage) welcomeLabel.getScene().getWindow();
        stage.setTitle(bundle.getString("main.title"));
    }

    /**
     * Sends a CommandRequest to the server and returns the CommandResponse.
     */
    private CommandResponse sendRequest(CommandRequest req) {
        try (Socket socket = new Socket("localhost", 5566);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in  = new ObjectInputStream(socket.getInputStream())) {

            out.writeObject(req);
            out.flush();
            return (CommandResponse) in.readObject();

        } catch (Exception ex) {
            ex.printStackTrace();
            return new CommandResponse(false, "Communication error: " + ex.getMessage(), null);
        }
    }
}