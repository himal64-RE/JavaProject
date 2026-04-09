package com.example.pms.controller;

import com.example.pms.dao.CredentialDAO;
import com.example.pms.model.Credential;
import com.example.pms.model.User;
import com.example.pms.util.AppStyles;
import com.example.pms.util.EncryptionUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class CredentialController {

    // ── Top bar ──────────────────────────────────────────────
    @FXML private Label         welcomeLabel;

    // ── Add form ─────────────────────────────────────────────
    @FXML private TextField     websiteField;
    @FXML private TextField     accountField;
    @FXML private PasswordField credPasswordField;
    @FXML private TextField     notesField;
    @FXML private Label         statusLabel;

    // ── Table ────────────────────────────────────────────────
    @FXML private TableView<Credential>            credentialTable;
    @FXML private TableColumn<Credential, String>  websiteCol;
    @FXML private TableColumn<Credential, String>  accountCol;
    @FXML private TableColumn<Credential, String>  passwordCol;   // always shows ••••••••
    @FXML private TableColumn<Credential, String>  notesCol;
    @FXML private TableColumn<Credential, Void>    actionsCol;    // View / Edit / Delete buttons

    private User          currentUser;
    private final CredentialDAO credentialDAO = new CredentialDAO();

    // ─────────────────────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────────────────────

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
        setupTable();
        loadCredentials();
    }

    private void setupTable() {
        websiteCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWebsiteName()));
        accountCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAccountUsername()));
        notesCol  .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNotes()));

        // Passwords are ALWAYS hidden in the table — shown only via "View" after master-password check
        passwordCol.setCellValueFactory(d -> new SimpleStringProperty("••••••••"));

        // Action buttons column
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button viewBtn   = new Button("View");
            private final Button editBtn   = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox   box       = new HBox(8, viewBtn, editBtn, deleteBtn);

            {
                viewBtn.getStyleClass().add("table-action-btn");
                editBtn.getStyleClass().add("table-action-btn");
                deleteBtn.getStyleClass().addAll("table-action-btn", "danger-outline");

                viewBtn  .setOnAction(e -> handleViewPassword(getTableRow().getItem()));
                editBtn  .setOnAction(e -> handleEditCredential(getTableRow().getItem()));
                deleteBtn.setOnAction(e -> handleDeleteCredential(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadCredentials() {
        List<Credential> credentials = credentialDAO.getCredentialsByUser(currentUser.getUserId());
        credentialTable.setItems(FXCollections.observableArrayList(credentials));
    }

    // ─────────────────────────────────────────────────────────
    // ADD credential
    // ─────────────────────────────────────────────────────────

    @FXML
    private void handleAddCredential() {
        String website  = websiteField.getText().trim();
        String account  = accountField.getText().trim();
        String password = credPasswordField.getText();
        String notes    = notesField.getText().trim();

        // --- Validations ---
        String error = validateCredentialInputs(website, account, password, notes);
        if (error != null) { showError(error); return; }

        // Duplicate check
        if (credentialDAO.credentialExists(currentUser.getUserId(), website, account)) {
            showError("A credential for this website and account already exists.");
            return;
        }

        String encrypted = EncryptionUtil.encrypt(password);
        Credential credential = new Credential(website, account, encrypted, notes);
        boolean saved = credentialDAO.addCredential(credential, currentUser.getUserId());

        if (saved) {
            showSuccess("Credential saved successfully!");
            websiteField.clear();
            accountField.clear();
            credPasswordField.clear();
            notesField.clear();
            loadCredentials();
        } else {
            showError("Failed to save credential. Check your database connection.");
        }
    }

    // ─────────────────────────────────────────────────────────
    // VIEW password (requires master password)
    // ─────────────────────────────────────────────────────────

    private void handleViewPassword(Credential credential) {
        if (credential == null) return;

        // Step 1 — ask for master password
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Verify Identity");
        dialog.setHeaderText("Enter your master password to reveal the password for:\n" + credential.getWebsiteName());

        ButtonType confirmBtn = new ButtonType("Reveal", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmBtn, ButtonType.CANCEL);

        PasswordField masterField = new PasswordField();
        masterField.setPromptText("Master password");
        Label errorLbl = new Label();
        errorLbl.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(8);
        grid.setPadding(new Insets(15));
        grid.add(new Label("Master Password:"), 0, 0);
        grid.add(masterField, 1, 0);
        grid.add(errorLbl, 1, 1);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> btn == confirmBtn ? masterField.getText() : null);

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(enteredPassword -> {
            // Step 2 — verify against stored hash
            String enteredHash = EncryptionUtil.hashPassword(enteredPassword);
            if (enteredHash != null && enteredHash.equals(currentUser.getMasterPasswordHash())) {
                // Step 3 — decrypt and show
                String plainPassword = EncryptionUtil.decrypt(credential.getEncryptedPassword());
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Password Revealed");
                alert.setHeaderText("Password for " + credential.getWebsiteName());
                alert.setContentText(
                        "Account : " + credential.getAccountUsername() + "\n" +
                        "Password: " + plainPassword
                );
                alert.showAndWait();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Access Denied");
                alert.setHeaderText("Incorrect master password.");
                alert.setContentText("The password you entered does not match your master password.");
                alert.showAndWait();
            }
        });
    }

    // ─────────────────────────────────────────────────────────
    // EDIT / UPDATE credential
    // ─────────────────────────────────────────────────────────

    private void handleEditCredential(Credential credential) {
        if (credential == null) return;

        Dialog<Credential> dialog = new Dialog<>();
        dialog.setTitle("Edit Credential");
        dialog.setHeaderText("Update credential for: " + credential.getWebsiteName());

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        // Pre-fill fields with existing values
        TextField     websiteInput  = new TextField(credential.getWebsiteName());
        TextField     accountInput  = new TextField(credential.getAccountUsername());
        PasswordField passwordInput = new PasswordField();
        TextField     notesInput    = new TextField(credential.getNotes() != null ? credential.getNotes() : "");
        Label         errorLbl      = new Label();

        passwordInput.setPromptText("Leave blank to keep existing password");
        errorLbl.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.add(new Label("Website:"),  0, 0); grid.add(websiteInput,  1, 0);
        grid.add(new Label("Account:"),  0, 1); grid.add(accountInput,  1, 1);
        grid.add(new Label("Password:"), 0, 2); grid.add(passwordInput, 1, 2);
        grid.add(new Label("Notes:"),    0, 3); grid.add(notesInput,    1, 3);
        grid.add(errorLbl,               1, 4);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(420);

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;

            String newWebsite  = websiteInput.getText().trim();
            String newAccount  = accountInput.getText().trim();
            String newPassword = passwordInput.getText();
            String newNotes    = notesInput.getText().trim();

            // Validate edited inputs
            String error = validateEditInputs(newWebsite, newAccount, newNotes);
            if (error != null) {
                errorLbl.setText(error);
                return null;
            }

            // Use existing encrypted password if user left the field blank
            String encryptedPassword = newPassword.isEmpty()
                    ? credential.getEncryptedPassword()
                    : EncryptionUtil.encrypt(newPassword);

            Credential updated = new Credential(newWebsite, newAccount, encryptedPassword, newNotes);
            updated.setCredentialId(credential.getCredentialId());
            return updated;
        });

        Optional<Credential> result = dialog.showAndWait();
        result.ifPresent(updated -> {
            boolean success = credentialDAO.updateCredential(updated);
            if (success) {
                showSuccess("Credential updated successfully!");
                loadCredentials();
            } else {
                showError("Failed to update credential.");
            }
        });
    }

    // ─────────────────────────────────────────────────────────
    // DELETE credential
    // ─────────────────────────────────────────────────────────

    private void handleDeleteCredential(Credential credential) {
        if (credential == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Credential");
        confirm.setHeaderText("Are you sure you want to delete this credential?");
        confirm.setContentText("Website: " + credential.getWebsiteName() +
                               "\nAccount: " + credential.getAccountUsername() +
                               "\n\nThis action cannot be undone.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = credentialDAO.deleteCredential(credential.getCredentialId());
                if (success) {
                    showSuccess("Credential deleted.");
                    loadCredentials();
                } else {
                    showError("Failed to delete credential.");
                }
            }
        });
    }

    // ─────────────────────────────────────────────────────────
    // Logout
    // ─────────────────────────────────────────────────────────

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));
            Scene scene = new Scene(loader.load(), 460, 520);
            AppStyles.applyTo(scene);
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setTitle("Password Manager");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ─────────────────────────────────────────────────────────
    // Validation helpers
    // ─────────────────────────────────────────────────────────

    private String validateCredentialInputs(String website, String account, String password, String notes) {
        if (website.isEmpty())
            return "Website name is required.";
        if (website.length() > 150)
            return "Website name must be 150 characters or fewer.";
        if (!website.matches("[a-zA-Z0-9.\\-_/:]+"))
            return "Website name contains invalid characters.";
        if (account.isEmpty())
            return "Account username is required.";
        if (account.length() > 150)
            return "Account username must be 150 characters or fewer.";
        if (password.isEmpty())
            return "Password is required.";
        if (password.length() < 4)
            return "Password must be at least 4 characters.";
        if (notes.length() > 500)
            return "Notes must be 500 characters or fewer.";
        return null;
    }

    private String validateEditInputs(String website, String account, String notes) {
        if (website.isEmpty())  return "Website name cannot be empty.";
        if (website.length() > 150) return "Website name must be 150 characters or fewer.";
        if (!website.matches("[a-zA-Z0-9.\\-_/:]+")) return "Website name contains invalid characters.";
        if (account.isEmpty())  return "Account username cannot be empty.";
        if (account.length() > 150) return "Account username must be 150 characters or fewer.";
        if (notes.length() > 500) return "Notes must be 500 characters or fewer.";
        return null;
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
}
