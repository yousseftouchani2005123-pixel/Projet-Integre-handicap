package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.Main;
import com.univ.gestiondemandes.service.RegisterService;
import com.univ.gestiondemandes.service.RegisterService.RegisterRequest;
import com.univ.gestiondemandes.service.RegisterService.RegisterResult;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RegisterController {

    private static final Logger LOGGER = Logger.getLogger(RegisterController.class.getName());

    @FXML private TextField     nomField;
    @FXML private TextField     emailField;
    @FXML private TextField     loginField;
    @FXML private TextField     numEtudiantField;
    @FXML private ComboBox<String> typeHandicapCombo;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField passwordConfirmField;
    @FXML private Label         errorLabel;
    @FXML private Label         successLabel;
    @FXML private Button        registerButton;
    @FXML private Hyperlink     loginLink;

    private final RegisterService registerService = new RegisterService();

    @FXML
    private void initialize() {
        typeHandicapCombo.setItems(FXCollections.observableArrayList(
            "Moteur", "Visuel", "Auditif", "Cognitif", "Autre"));
        hideMessages();

        nomField.textProperty().addListener((o, a, b) -> hideMessages());
        emailField.textProperty().addListener((o, a, b) -> hideMessages());
        loginField.textProperty().addListener((o, a, b) -> hideMessages());
        numEtudiantField.textProperty().addListener((o, a, b) -> hideMessages());
        typeHandicapCombo.valueProperty().addListener((o, a, b) -> hideMessages());
        passwordField.textProperty().addListener((o, a, b) -> hideMessages());
        passwordConfirmField.textProperty().addListener((o, a, b) -> hideMessages());
        Platform.runLater(() -> nomField.requestFocus());
    }

    @FXML
    private void handleRegister() {
        RegisterRequest req = new RegisterRequest(
            nomField.getText(),
            emailField.getText(),
            loginField.getText(),
            numEtudiantField.getText(),
            typeHandicapCombo.getValue(),
            passwordField.getText(),
            passwordConfirmField.getText()
        );

        registerButton.setDisable(true);
        try {
            RegisterResult result = registerService.register(req);
            if (result.isSuccess()) {
                showSuccess("Compte cree avec succes ! Vous pouvez vous connecter.");
                clearFields();

                javafx.animation.PauseTransition delay =
                    new javafx.animation.PauseTransition(javafx.util.Duration.millis(1500));
                delay.setOnFinished(e -> handleBackToLogin());
                delay.play();
            } else {
                showErrors(result.getErrors());
            }
        } finally {
            registerButton.setDisable(false);
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, Main.LOGIN_WIDTH, Main.LOGIN_HEIGHT);
            URL css = getClass().getResource("/css/styles.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            Stage stage = (Stage) loginLink.getScene().getWindow();
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Impossible de charger login.fxml", e);
            showErrors(List.of("Erreur de navigation vers la page de connexion."));
        }
    }

    private void clearFields() {
        nomField.clear();
        emailField.clear();
        loginField.clear();
        numEtudiantField.clear();
        typeHandicapCombo.setValue(null);
        passwordField.clear();
        passwordConfirmField.clear();
    }

    private void showErrors(List<String> errors) {
        errorLabel.setText(String.join("\n", errors));
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        successLabel.setVisible(false);
        successLabel.setManaged(false);
    }

    private void showSuccess(String msg) {
        successLabel.setText(msg);
        successLabel.setVisible(true);
        successLabel.setManaged(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void hideMessages() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        successLabel.setVisible(false);
        successLabel.setManaged(false);
    }
}
