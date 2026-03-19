package com.example.pms.controller;

import com.example.pms.dao.UserDAO;
import com.example.pms.model.User;
import com.example.pms.util.EncryptionUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    // FIX 3: Added @FXML fields — these connect to the fx:id attributes in LoginView.fxml
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    private final UserDAO userDAO = new UserDAO();

    // FIX 3: Added handler for the Login button (onAction="#handleLogin" in FXML)
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password.");
            return;
        }

        String hashedPassword = EncryptionUtil.hashPassword(password);
        User user = userDAO.loginUser(username, hashedPassword);

        if (user != null) {
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Login successful!");
            navigateToDashboard(user);
        } else {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Invalid username or password.");
        }
    }

    // FIX 3: Added handler for the Register button (onAction="#handleRegister" in FXML)
    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password.");
            return;
        }

        String hashedPassword = EncryptionUtil.hashPassword(password);
        User user = new User(username, hashedPassword);
        boolean success = userDAO.registerUser(user);

        if (success) {
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Registered successfully! You can now log in.");
        } else {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Registration failed. Username may already exist.");
        }
    }

    // Navigates to the dashboard after successful login
    private void navigateToDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DashboardView.fxml"));
            Scene scene = new Scene(loader.load(), 600, 450);

            CredentialController controller = loader.getController();
            controller.setCurrentUser(user);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setTitle("Password Manager - Dashboard");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error loading dashboard.");
        }
    }
}
