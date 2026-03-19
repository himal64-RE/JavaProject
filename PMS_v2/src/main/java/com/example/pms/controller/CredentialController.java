package com.example.pms.controller;

import com.example.pms.dao.CredentialDAO;
import com.example.pms.model.Credential;
import com.example.pms.model.User;
import com.example.pms.util.EncryptionUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class CredentialController {

    @FXML private Label welcomeLabel;
    @FXML private TextField websiteField;
    @FXML private TextField accountField;
    @FXML private PasswordField credPasswordField;
    @FXML private TextField notesField;   // new — matches notes column
    @FXML private Label statusLabel;

    @FXML private TableView<Credential> credentialTable;
    @FXML private TableColumn<Credential, String> websiteCol;
    @FXML private TableColumn<Credential, String> accountCol;
    @FXML private TableColumn<Credential, String> passwordCol;
    @FXML private TableColumn<Credential, String> notesCol;   // new

    private User currentUser;
    private final CredentialDAO credentialDAO = new CredentialDAO();

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
        setupTable();
        loadCredentials();
    }

    private void setupTable() {
        websiteCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getWebsiteName()));
        accountCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAccountUsername()));
        passwordCol.setCellValueFactory(d -> new SimpleStringProperty(
                EncryptionUtil.decrypt(d.getValue().getEncryptedPassword())));
        notesCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNotes()));
    }

    private void loadCredentials() {
        List<Credential> credentials = credentialDAO.getCredentialsByUser(currentUser.getUserId());
        ObservableList<Credential> list = FXCollections.observableArrayList(credentials);
        credentialTable.setItems(list);
    }

    @FXML
    private void handleAddCredential() {
        String website  = websiteField.getText().trim();
        String account  = accountField.getText().trim();
        String password = credPasswordField.getText();
        String notes    = notesField.getText().trim();

        if (website.isEmpty() || account.isEmpty() || password.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Website, account and password are required.");
            return;
        }

        String encrypted = EncryptionUtil.encrypt(password);
        Credential credential = new Credential(website, account, encrypted, notes);
        credentialDAO.addCredential(credential, currentUser.getUserId());

        statusLabel.setStyle("-fx-text-fill: green;");
        statusLabel.setText("Credential saved!");

        websiteField.clear();
        accountField.clear();
        credPasswordField.clear();
        notesField.clear();

        loadCredentials();
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));
            Scene scene = new Scene(loader.load(), 400, 350);
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setTitle("Password Manager");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
