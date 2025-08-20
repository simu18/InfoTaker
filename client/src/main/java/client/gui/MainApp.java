package client.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * JavaFX entry point.
 */
public class MainApp extends Application {
    private static final String BUNDLE_BASE = "bundles/Labels";

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load the default locale bundle
        ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_BASE, Locale.getDefault());

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/LoginView.fxml"),
                bundle
        );

        Parent root = loader.load();
        primaryStage.setTitle(bundle.getString("app.title"));
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
