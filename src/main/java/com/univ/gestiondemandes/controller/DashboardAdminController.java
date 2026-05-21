package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DashboardAdminController {

    private static final Logger LOGGER = Logger.getLogger(DashboardAdminController.class.getName());

    @FXML private StackPane contentArea;
    @FXML private Label     userLabel;
    @FXML private Button    logoutButton;
    @FXML private Button    btnTableauBord;
    @FXML private Button    btnDemandes;
    @FXML private Button    btnReclamations;
    @FXML private Button    btnArchivage;
    @FXML private Button    btnComptes;

    @FXML
    private void initialize() {
        if (SessionManager.get().isLoggedIn()) {
            userLabel.setText(SessionManager.get().currentUser().getDisplayName());
        }
        showTableauBord();
    }

    @FXML private void showTableauBord()  { load("/fxml/admin_tableau_bord.fxml", btnTableauBord); }
    @FXML private void showDemandes()     { load("/fxml/admin_demandes.fxml",     btnDemandes); }
    @FXML private void showReclamations() { load("/fxml/admin_reclamations.fxml", btnReclamations); }
    @FXML private void showArchivage()    { load("/fxml/admin_archivage.fxml",    btnArchivage); }
    @FXML private void showComptes()      { load("/fxml/admin_comptes.fxml",      btnComptes); }

    @FXML
    private void handleLogout() {
        SessionManager.get().logout();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            URL css = getClass().getResource("/css/styles.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setMaximized(false);
            stage.setMinWidth(520);
            stage.setMinHeight(640);
            stage.setScene(scene);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Retour au login impossible", e);
        }
    }

    private void load(String fxml, Button active) {
        URL url = getClass().getResource(fxml);
        setActiveNav(active);
        if (url == null) {
            showPlaceholder("Section indisponible : " + fxml);
            return;
        }
        try {
            Parent p = FXMLLoader.load(url);
            contentArea.getChildren().setAll(p);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Chargement " + fxml + " impossible", e);
            showPlaceholder("Erreur de chargement. Voir les logs.");
        }
    }

    private void showPlaceholder(String msg) {
        Label l = new Label(msg);
        l.getStyleClass().add("body-text");
        StackPane.setAlignment(l, Pos.CENTER);
        contentArea.getChildren().setAll(l);
    }

    private void setActiveNav(Button active) {
        for (Button b : List.of(btnTableauBord, btnDemandes, btnReclamations, btnArchivage, btnComptes)) {
            b.getStyleClass().remove("active");
        }
        if (active != null && !active.getStyleClass().contains("active")) {
            active.getStyleClass().add("active");
        }
    }
}
