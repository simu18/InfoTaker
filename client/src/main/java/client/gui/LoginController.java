package client.gui;

import common.commands.*;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.security.MessageDigest;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Button registerButton;
    @FXML private Button loginButton;
    @FXML private Label messageLabel;
    @FXML private Label welcomeLabel;

    @FXML
    public void initialize() {
        registerButton.setOnAction(e -> onRegister());
        loginButton.setOnAction(e -> onLogin());
    }

    private void onRegister() {
        String login = loginField.getText().trim();
        String pass  = passwordField.getText();
        String hash  = hashPassword(pass);
        CommandResponse resp = sendRequest(new RegisterUserRequest(login, hash));
        messageLabel.setText(resp.getMessage());
    }

    @FXML
    private void onLogin() {
        ResourceBundle b = ResourceBundle.getBundle("bundles.Labels", Locale.getDefault());

        String login = loginField.getText().trim();
        String pass  = passwordField.getText();
        String hash  = hashPassword(pass);

        System.out.println("[LOGIN] Sending LoginRequest for user: " + login);
        CommandResponse resp = sendRequest(new LoginRequest(login, hash));
        System.out.println("[LOGIN] Received response: success="
                + resp.isSuccess() + ", message=\""
                + resp.getMessage() + "\"");

        if (resp.isSuccess()) {
            messageLabel.setText(b.getString("login.success"));
            showMainWindow(login, hash, b);
        } else {
            messageLabel.setText(resp.getMessage());
        }
    }

    private void showMainWindow(String login, String passHash, ResourceBundle b) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/MainView.fxml"),
                    b
            );
            Parent root = loader.load();

            MainController mainCtrl = loader.getController();
            mainCtrl.initData(login, passHash, b);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(b.getString("main.title"));
        } catch (Exception e) {
            // Print full exception so you see the cause in the IDE console
            e.printStackTrace();
            messageLabel.setText("Error launching main window: " + e.getMessage());
        }
    }

    private CommandResponse sendRequest(CommandRequest req) {
        try (Socket s = new Socket("localhost", 5555);
             ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream  ois = new ObjectInputStream(s.getInputStream())) {
            oos.writeObject(req);
            oos.flush();
            return (CommandResponse) ois.readObject();
        } catch (Exception ex) {
            ex.printStackTrace();
            ResourceBundle b = ResourceBundle.getBundle("bundles.Labels", Locale.getDefault());
            return new CommandResponse(false, b.getString("error.comm"), null);
        }
    }

    private String hashPassword(String raw) {
        try {
            var md = MessageDigest.getInstance("SHA-224");
            byte[] hash = md.digest(raw.getBytes());
            var sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
