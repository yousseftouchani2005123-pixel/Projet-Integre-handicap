package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.Main;
import com.univ.gestiondemandes.model.dao.UtilisateurDAO;
import com.univ.gestiondemandes.model.dao.UtilisateurDAOImpl;
import com.univ.gestiondemandes.model.entities.Etudiant;
import com.univ.gestiondemandes.model.entities.Utilisateur;
import com.univ.gestiondemandes.util.PasswordHasher;
import com.univ.gestiondemandes.util.SessionManager;
import com.univ.gestiondemandes.util.Validators;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProfilEtudiantController {

    private static final Logger LOGGER = Logger.getLogger(ProfilEtudiantController.class.getName());
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMMM yyyy", java.util.Locale.FRENCH);
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Z])(?=.*\\d).{8,}$");

    @FXML private Label     nomLabel;
    @FXML private Label     emailLabel;
    @FXML private TextField nomField;
    @FXML private TextField emailField;
    @FXML private TextField numField;
    @FXML private TextField handicapField;
    @FXML private TextField filiereField;
    @FXML private TextField telephoneField;
    @FXML private Label     dateLabel;
    @FXML private Label     profileMsg;

    @FXML private Button editButton;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label         passwordMsg;

    private final UtilisateurDAO dao = new UtilisateurDAOImpl();
    private boolean editing = false;

    private String snapNom, snapFiliere, snapTelephone;

    @FXML
    private void initialize() {
        refreshFromSession();
    }

    private void refreshFromSession() {
        Utilisateur u = SessionManager.get().currentUser();
        if (u == null) return;

        nomLabel.setText(u.getNom());
        emailLabel.setText(u.getEmail());
        nomField.setText(u.getNom());
        emailField.setText(u.getEmail());
        dateLabel.setText(u.getDateCreation() == null ? "-" : DATE_FMT.format(u.getDateCreation()));

        if (u instanceof Etudiant e) {
            numField.setText(e.getNumEtudiant());
            handicapField.setText(e.getTypeHandicap());
            filiereField.setText(e.getFiliere() != null ? e.getFiliere() : "");
            telephoneField.setText(e.getTelephone() != null ? e.getTelephone() : "");
        } else {
            numField.setText("-");
            handicapField.setText("-");
            filiereField.setText("-");
            telephoneField.setText("-");
        }
    }

    @FXML
    private void handleToggleEdit() {

        snapNom       = nomField.getText();
        snapFiliere   = filiereField.getText();
        snapTelephone = telephoneField.getText();

        setEditing(true);
        nomField.requestFocus();
    }

    @FXML
    private void handleCancelEdit() {

        nomField.setText(snapNom);
        filiereField.setText(snapFiliere);
        telephoneField.setText(snapTelephone);
        setEditing(false);
        hideProfileMsg();
    }

    @FXML
    private void handleSaveProfile() {
        hideProfileMsg();
        String nom = nomField.getText().trim();
        if (Validators.isBlank(nom)) {
            showProfileMsg("Le nom est requis.", false);
            return;
        }

        Utilisateur u = SessionManager.get().currentUser();
        if (!(u instanceof Etudiant e)) return;

        e.setNom(nom);
        e.setFiliere(emptyToNull(filiereField.getText().trim()));
        e.setTelephone(emptyToNull(telephoneField.getText().trim()));

        try {
            if (dao.update(e)) {

                SessionManager.get().login(e);
                refreshFromSession();
                setEditing(false);
                showProfileMsg("Profil mis a jour avec succes.", true);
            } else {
                showProfileMsg("Aucune modification appliquee.", false);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Echec update profil etudiant", ex);
            showProfileMsg("Erreur BD : " + ex.getMessage(), false);
        }
    }

    private void setEditing(boolean editing) {
        this.editing = editing;

        nomField.setEditable(editing);
        filiereField.setEditable(editing);
        telephoneField.setEditable(editing);

        editButton.setVisible(!editing);
        editButton.setManaged(!editing);
        saveButton.setVisible(editing);
        saveButton.setManaged(editing);
        cancelButton.setVisible(editing);
        cancelButton.setManaged(editing);
    }

    @FXML
    private void handleChangePassword() {
        hidePasswordMsg();
        String oldP = oldPasswordField.getText();
        String newP = newPasswordField.getText();
        String cfm  = confirmPasswordField.getText();

        if (Validators.isBlank(oldP) || Validators.isBlank(newP) || Validators.isBlank(cfm)) {
            showPasswordMsg("Tous les champs sont obligatoires.", false);
            return;
        }
        if (!PASSWORD_PATTERN.matcher(newP).matches()) {
            showPasswordMsg("Le nouveau mot de passe doit faire au moins 8 caracteres, dont 1 majuscule et 1 chiffre.", false);
            return;
        }
        if (!newP.equals(cfm)) {
            showPasswordMsg("La confirmation ne correspond pas.", false);
            return;
        }

        Utilisateur u = SessionManager.get().currentUser();
        if (!PasswordHasher.verify(oldP, u.getPassword())) {
            showPasswordMsg("L'ancien mot de passe est incorrect.", false);
            return;
        }

        try {
            String hash = PasswordHasher.hash(newP);
            dao.updatePassword(u.getId(), hash);
            u.setPassword(hash);
            oldPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            showPasswordMsg("Mot de passe mis a jour avec succes.", true);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Echec update password", e);
            showPasswordMsg("Erreur BD : " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleDeleteAccount() {
        Utilisateur u = SessionManager.get().currentUser();
        if (u == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Voulez-vous vraiment supprimer DEFINITIVEMENT votre compte ?\n\n"
            + "Toutes vos demandes et reclamations seront supprimees.\n"
            + "Cette action est IRREVERSIBLE.",
            ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Suppression du compte " + u.getNom());
        confirm.setTitle("Confirmation");

        confirm.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            try {
                if (dao.delete(u.getId())) {
                    new Alert(Alert.AlertType.INFORMATION,
                        "Votre compte a ete supprime. Vous allez etre deconnecte.").showAndWait();
                    SessionManager.get().logout();
                    navigateToLogin();
                } else {
                    new Alert(Alert.AlertType.WARNING, "Le compte n'a pas pu etre supprime.").showAndWait();
                }
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Suppression compte etudiant impossible", ex);
                new Alert(Alert.AlertType.ERROR, "Erreur : " + ex.getMessage()).showAndWait();
            }
        });
    }

    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, Main.LOGIN_WIDTH, Main.LOGIN_HEIGHT);
            URL css = getClass().getResource("/css/styles.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            Stage stage = (Stage) nomLabel.getScene().getWindow();
            stage.setMaximized(false);
            stage.setMinWidth(Main.LOGIN_WIDTH);
            stage.setMinHeight(Main.LOGIN_HEIGHT);
            stage.setScene(scene);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Retour au login impossible apres suppression compte", e);
        }
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    private void showProfileMsg(String msg, boolean success) {
        profileMsg.setText(msg);
        profileMsg.getStyleClass().setAll(success ? "alert-success" : "alert-error");
        profileMsg.setVisible(true);
        profileMsg.setManaged(true);
    }
    private void hideProfileMsg() {
        profileMsg.setVisible(false);
        profileMsg.setManaged(false);
    }

    private void showPasswordMsg(String msg, boolean success) {
        passwordMsg.setText(msg);
        passwordMsg.getStyleClass().setAll(success ? "alert-success" : "alert-error");
        passwordMsg.setVisible(true);
        passwordMsg.setManaged(true);
    }
    private void hidePasswordMsg() {
        passwordMsg.setVisible(false);
        passwordMsg.setManaged(false);
    }
}
