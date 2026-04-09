package com.example.pms.controller;

import com.example.pms.dao.CredentialDAO;
import com.example.pms.model.Credential;
import com.example.pms.model.User;
import com.example.pms.util.AppStyles;
import com.example.pms.util.EncryptionUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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

    // ── Header ────────────────────────────────────────────────
    @FXML private Label  welcomeLabel;

    // ── Search bar ────────────────────────────────────────────
    @FXML private TextField searchField;

    // ── Add form ─────────────────────────────────────────────
    @FXML private TextField     websiteField;
    @FXML private TextField     accountField;
    @FXML private PasswordField credPasswordField;
    @FXML private TextField     notesField;
    @FXML private Label         statusLabel;

    // ── Table ────────────────────────────────────────────────
    @FXML private TableView<Credential>           credentialTable;
    @FXML private TableColumn<Credential, String> websiteCol;
    @FXML private TableColumn<Credential, String> accountCol;
    @FXML private TableColumn<Credential, String> passwordCol;
    @FXML private TableColumn<Credential, String> notesCol;
    @FXML private TableColumn<Credential, Void>   actionsCol;

    private User currentUser;
    private final CredentialDAO credentialDAO = new CredentialDAO();


    private ObservableList<Credential> masterList;

    // ─────────────────────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────────────────────

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
        setupTable();
        setupSearch();
        loadCredentials();
    }

    private void setupTable() {
        websiteCol .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWebsiteName()));
        accountCol .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAccountUsername()));
        notesCol   .setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getNotes() != null ? d.getValue().getNotes() : ""));
        passwordCol.setCellValueFactory(d -> new SimpleStringProperty("••••••••"));

        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button viewBtn   = new Button("View");
            private final Button editBtn   = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox   box       = new HBox(8, viewBtn, editBtn, deleteBtn);

            {
                viewBtn  .getStyleClass().add("table-action-btn");
                editBtn  .getStyleClass().add("table-action-btn");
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

    private void setupSearch() {
        masterList = FXCollections.observableArrayList();
        FilteredList<Credential> filteredList = new FilteredList<>(masterList, p -> true);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredList.setPredicate(credential -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lower = newVal.toLowerCase();
                return credential.getWebsiteName().toLowerCase().contains(lower)
                    || credential.getAccountUsername().toLowerCase().contains(lower)
                    || (credential.getNotes() != null && credential.getNotes().toLowerCase().contains(lower));
            });
        });

        credentialTable.setItems(filteredList);
    }

    private void loadCredentials() {
        List<Credential> credentials = credentialDAO.getCredentialsByUser(currentUser.getUserId());
        masterList.setAll(credentials);
    }


    @FXML
    private void handleAddCredential() {
        String website  = websiteField.getText().trim();
        String account  = accountField.getText().trim();
        String password = credPasswordField.getText();
        String notes    = notesField.getText().trim();

        String error = validateCredentialInputs(website, account, password, notes);
        if (error != null) { showError(error); return; }

        if (credentialDAO.credentialExists(currentUser.getUserId(), website, account)) {
            showError("A credential for this website and account already exists.");
            return;
        }

        Credential credential = new Credential(website, account, EncryptionUtil.encrypt(password), notes);
        if (credentialDAO.addCredential(credential, currentUser.getUserId())) {
            showSuccess("Credential saved successfully!");
            websiteField.clear(); accountField.clear();
            credPasswordField.clear(); notesField.clear();
            loadCredentials();
        } else {
            showError("Failed to save credential. Check your database connection.");
        }
    }

    // ─────────────────────────────────────────────────────────
    // VIEW (master password required)
    // ─────────────────────────────────────────────────────────

    private void handleViewPassword(Credential credential) {
        if (credential == null) return;

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Verify Identity");
        dialog.setHeaderText("Enter your master password to reveal:\n" + credential.getWebsiteName());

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

        dialog.showAndWait().ifPresent(entered -> {
            String hash = EncryptionUtil.hashPassword(entered);
            if (hash != null && hash.equals(currentUser.getMasterPasswordHash())) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Password Revealed");
                alert.setHeaderText("Password for " + credential.getWebsiteName());
                alert.setContentText(
                        "Account : " + credential.getAccountUsername() + "\n" +
                        "Password: " + EncryptionUtil.decrypt(credential.getEncryptedPassword()));
                alert.showAndWait();
            } else {
                new Alert(Alert.AlertType.ERROR, "Incorrect master password.", ButtonType.OK).showAndWait();
            }
        });
    }


    private void handleEditCredential(Credential credential) {
        if (credential == null) return;

        Dialog<Credential> dialog = new Dialog<>();
        dialog.setTitle("Edit Credential");
        dialog.setHeaderText("Update credential for: " + credential.getWebsiteName());

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        TextField     websiteInput  = new TextField(credential.getWebsiteName());
        TextField     accountInput  = new TextField(credential.getAccountUsername());
        PasswordField passwordInput = new PasswordField();
        TextField     notesInput    = new TextField(credential.getNotes() != null ? credential.getNotes() : "");
        Label         errorLbl      = new Label();

        passwordInput.setPromptText("Leave blank to keep existing password");
        errorLbl.setStyle("-fx-text-fill: #b91c1c; -fx-font-size: 11px;");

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



        javafx.scene.Node saveBtnNode = dialog.getDialogPane().lookupButton(saveBtn);
        saveBtnNode.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String error = validateEditInputs(
                    websiteInput.getText().trim(),
                    accountInput.getText().trim(),
                    notesInput.getText().trim());
            if (error != null) {
                errorLbl.setText(error);
                event.consume();   // <-- stops dialog from closing
            } else {
                errorLbl.setText("");
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            String newPassword = passwordInput.getText();
            String encrypted   = newPassword.isEmpty()
                    ? credential.getEncryptedPassword()
                    : EncryptionUtil.encrypt(newPassword);
            Credential updated = new Credential(
                    websiteInput.getText().trim(),
                    accountInput.getText().trim(),
                    encrypted,
                    notesInput.getText().trim());
            updated.setCredentialId(credential.getCredentialId());
            return updated;
        });

        dialog.showAndWait().ifPresent(updated -> {
            if (credentialDAO.updateCredential(updated)) {
                showSuccess("Credential updated successfully!");
                loadCredentials();
            } else {
                showError("Failed to update credential.");
            }
        });
    }


    // DELETE


    private void handleDeleteCredential(Credential credential) {
        if (credential == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Credential");
        confirm.setHeaderText("Delete credential for " + credential.getWebsiteName() + "?");
        confirm.setContentText("Account: " + credential.getAccountUsername() + "\n\nThis cannot be undone.");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                if (credentialDAO.deleteCredential(credential.getCredentialId())) {
                    showSuccess("Credential deleted.");
                    loadCredentials();
                } else {
                    showError("Failed to delete credential.");
                }
            }
        });
    }

    // ─────────────────────────────────────────────────────────
    // LOGOUT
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
        if (website.isEmpty())  return "Website name is required.";
        if (website.length() > 150) return "Website must be 150 characters or fewer.";
        if (!website.matches("[a-zA-Z0-9.\\-_/:]+")) return "Website contains invalid characters.";
        if (account.isEmpty())  return "Account username is required.";
        if (account.length() > 150) return "Account must be 150 characters or fewer.";
        if (password.isEmpty()) return "Password is required.";
        if (password.length() < 4) return "Password must be at least 4 characters.";
        if (notes.length() > 500) return "Notes must be 500 characters or fewer.";
        return null;
    }

    private String validateEditInputs(String website, String account, String notes) {
        if (website.isEmpty()) return "Website name cannot be empty.";
        if (website.length() > 150) return "Website must be 150 characters or fewer.";
        if (!website.matches("[a-zA-Z0-9.\\-_/:]+")) return "Website contains invalid characters.";
        if (account.isEmpty()) return "Account username cannot be empty.";
        if (account.length() > 150) return "Account must be 150 characters or fewer.";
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
