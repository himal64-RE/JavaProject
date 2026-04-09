package com.example.pms.controller;

import com.example.pms.dao.UserDAO;
import com.example.pms.model.User;
import com.example.pms.util.AppStyles;
import com.example.pms.util.DatabaseConnection;
import com.example.pms.util.EncryptionUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         statusLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // --- Validations ---
        String error = validateInputs(username, password);
        if (error != null) { showError(error); return; }

        // Check DB is reachable
        if (!DatabaseConnection.isAvailable()) {
            showError("Cannot connect to database. Please check your connection.");
            return;
        }

        String hashedPassword = EncryptionUtil.hashPassword(password);
        User user = userDAO.loginUser(username, hashedPassword);

        if (user != null) {
            navigateToDashboard(user);
        } else {
            showError("Incorrect username or password.");
        }
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // --- Validations ---
        String error = validateInputs(username, password);
        if (error != null) { showError(error); return; }

        // Password strength check
        String strengthError = validatePasswordStrength(password);
        if (strengthError != null) { showError(strengthError); return; }

        // Check DB is reachable
        if (!DatabaseConnection.isAvailable()) {
            showError("Cannot connect to database. Please check your connection.");
            return;
        }

        // Check username not already taken
        if (userDAO.usernameExists(username)) {
            showError("Username already taken. Please choose another.");
            return;
        }

        String hashedPassword = EncryptionUtil.hashPassword(password);
        boolean success = userDAO.registerUser(new User(username, hashedPassword));

        if (success) {
            showSuccess("Registered successfully! You can now log in.");
            usernameField.clear();
            passwordField.clear();
        } else {
            showError("Registration failed. Please try again.");
        }
    }

    // -------------------------------------------------------
    // Validation helpers
    // -------------------------------------------------------

    private String validateInputs(String username, String password) {
        if (username.isEmpty() || password.isEmpty())
            return "Username and password cannot be empty.";
        if (username.length() < 3)
            return "Username must be at least 3 characters.";
        if (username.length() > 50)
            return "Username must be 50 characters or fewer.";
        if (!username.matches("[a-zA-Z0-9_]+"))
            return "Username can only contain letters, numbers, and underscores.";
        return null; // no error
    }

    private String validatePasswordStrength(String password) {
        if (password.length() < 8)
            return "Password must be at least 8 characters.";
        if (!password.matches(".*[A-Z].*"))
            return "Password must contain at least one uppercase letter.";
        if (!password.matches(".*[a-z].*"))
            return "Password must contain at least one lowercase letter.";
        if (!password.matches(".*[0-9].*"))
            return "Password must contain at least one number.";
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"))
            return "Password must contain at least one special character (!@#$%...).";
        return null; // strong enough
    }

    private void showError(String msg) {
        statusLabel.getStyleClass().removeAll("status-error", "status-success");
        statusLabel.getStyleClass().add("status-error");
        statusLabel.setText(msg);
    }

    private void showSuccess(String msg) {
        statusLabel.getStyleClass().removeAll("status-error", "status-success");
        statusLabel.getStyleClass().add("status-success");
        statusLabel.setText(msg);
    }

    private void navigateToDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DashboardView.fxml"));
            Scene scene = new Scene(loader.load(), 800, 580);
            AppStyles.applyTo(scene);
            CredentialController controller = loader.getController();
            controller.setCurrentUser(user);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setTitle("Password Manager — Dashboard");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error loading dashboard.");
        }
    }
}
