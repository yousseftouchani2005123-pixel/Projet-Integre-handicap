package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.Main;
import com.univ.gestiondemandes.model.entities.Utilisateur;
import com.univ.gestiondemandes.service.AuthService;
import com.univ.gestiondemandes.util.SessionManager;
import com.univ.gestiondemandes.util.Validators;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginController {

    private static final Logger LOGGER = Logger.getLogger(LoginController.class.getName());

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;
    @FXML private Button        loginButton;
    @FXML private Hyperlink     registerLink;

    private final AuthService authService = new AuthService();

    private boolean suppressFieldListener = false;

    @FXML
    private void initialize() {
        hideError();

        emailField.textProperty().addListener((o, a, b) -> {
            if (!suppressFieldListener) hideError();
        });
        passwordField.textProperty().addListener((o, a, b) -> {
            if (!suppressFieldListener) hideError();
        });
        Platform.runLater(() -> emailField.requestFocus());
    }

    @FXML
    private void handleLogin() {

        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String pwd   = passwordField.getText() == null ? "" : passwordField.getText();

        LOGGER.info("Tentative de connexion pour : '" + email + "'");

        if (Validators.isBlank(email) || Validators.isBlank(pwd)) {
            showError("Veuillez saisir un email et un mot de passe.");
            return;
        }
        if (!Validators.isValidEmail(email)) {
            showError("Format d'email invalide. Exemple : prenom.nom@uir.ac.ma");
            return;
        }

        loginButton.setDisable(true);
        try {
            Optional<Utilisateur> user = authService.authenticateByEmail(email, pwd);

            if (user.isEmpty()) {

                LOGGER.warning("Echec d'authentification (email inconnu ou mdp incorrect) : " + email);

                clearPasswordSilently();
                showError("Email ou mot de passe incorrect. Verifiez vos identifiants et reessayez.");
                passwordField.requestFocus();
                return;
            }

            SessionManager.get().login(user.get());
            LOGGER.info("Connexion reussie pour : " + email + " (role=" + user.get().getTypeUser() + ")");
            navigateToDashboard();

        } catch (com.univ.gestiondemandes.service.AccountInactiveException e) {
            LOGGER.warning("Compte inactif : " + email);

            clearPasswordSilently();
            showError("Votre compte est en attente de validation par un administrateur. "
                    + "Merci de patienter ou de contacter l'administration.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Echec d'authentification : probleme de base de donnees", e);
            showError("Impossible de se connecter a la base de donnees. "
                    + "Verifiez que MySQL (XAMPP) est demarre, puis reessayez.");
        } catch (Exception e) {

            LOGGER.log(Level.SEVERE, "Erreur inattendue pendant l'authentification", e);
            showError("Une erreur inattendue s'est produite. Reessayez ou contactez l'administrateur.");
        } finally {
            loginButton.setDisable(false);
        }
    }

    @FXML
    private void handleOpenRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/register.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, Main.LOGIN_WIDTH, Main.LOGIN_HEIGHT);
            URL css = getClass().getResource("/css/styles.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            Stage stage = (Stage) registerLink.getScene().getWindow();
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Impossible de charger register.fxml", e);
            showError("Erreur d'ouverture du formulaire d'inscription.");
        }
    }

    private void navigateToDashboard() {
        String fxml = SessionManager.get().isAdmin()
            ? "/fxml/dashboard_admin.fxml"
            : "/fxml/dashboard_etudiant.fxml";
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            Scene scene = new Scene(root, Main.MIN_WIDTH, Main.MIN_HEIGHT);
            URL css = getClass().getResource("/css/styles.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setMinWidth(Main.MIN_WIDTH);
            stage.setMinHeight(Main.MIN_HEIGHT);
            stage.setScene(scene);
            stage.setMaximized(true);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Impossible de charger " + fxml, e);
            showError("Erreur de navigation.");
        }
    }

    private void clearPasswordSilently() {
        if (passwordField == null) return;
        suppressFieldListener = true;
        try {
            passwordField.clear();
        } finally {
            suppressFieldListener = false;
        }
    }

    private void showError(String msg) {
        if (errorLabel == null) {
            LOGGER.severe("errorLabel non injecte par FXML - message perdu : " + msg);
            return;
        }
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);

        if (passwordField != null && !passwordField.getStyleClass().contains("error")) {
            passwordField.getStyleClass().add("error");
        }

        if (emailField != null) {
            emailField.getStyleClass().remove("error");
            String e = emailField.getText();
            if (Validators.isBlank(e) || !Validators.isValidEmail(e.trim())) {
                emailField.getStyleClass().add("error");
            }
        }
    }

    private void hideError() {
        if (errorLabel != null) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
        if (emailField != null) emailField.getStyleClass().remove("error");
        if (passwordField != null) passwordField.getStyleClass().remove("error");
    }
}
