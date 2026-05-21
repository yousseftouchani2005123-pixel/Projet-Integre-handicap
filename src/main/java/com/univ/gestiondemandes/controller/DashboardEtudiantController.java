package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.Main;
import com.univ.gestiondemandes.model.entities.Demande;
import com.univ.gestiondemandes.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DashboardEtudiantController {

    private static final Logger LOGGER = Logger.getLogger(DashboardEtudiantController.class.getName());

    @FXML private StackPane contentArea;
    @FXML private Label     userLabel;
    @FXML private Button    logoutButton;
    @FXML private Button    btnAccueil;
    @FXML private Button    btnNouveau;
    @FXML private Button    btnMesDemandes;
    @FXML private Button    btnMesReclamations;
    @FXML private Button    btnProfil;

    private MesDemandesController mesDemandesController;

    @FXML
    private void initialize() {
        if (SessionManager.get().isLoggedIn()) {
            userLabel.setText(SessionManager.get().currentUser().getDisplayName());
        }
        showAccueil();
    }

    @FXML
    private void showAccueil() {
        loadFxml("/fxml/etudiant_accueil.fxml", btnAccueil);
    }

    @FXML
    private void showDemandes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/mes_demandes.fxml"));
            Parent content = loader.load();
            mesDemandesController = loader.getController();
            mesDemandesController.setParent(this);
            contentArea.getChildren().setAll(content);
            setActiveNav(btnMesDemandes);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Chargement de mes_demandes.fxml impossible", e);
        }
    }

    @FXML
    private void showReclamations() {
        loadFxml("/fxml/mes_reclamations.fxml", btnMesReclamations);
    }

    @FXML
    private void showProfil() {
        loadFxml("/fxml/profil_etudiant.fxml", btnProfil);
    }

    @FXML
    private void newDemande() {
        openDemandeForm(null);
        setActiveNav(btnNouveau);
    }

    @FXML
    private void handleLogout() {
        SessionManager.get().logout();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, Main.LOGIN_WIDTH, Main.LOGIN_HEIGHT);
            URL css = getClass().getResource("/css/styles.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setMaximized(false);
            stage.setMinWidth(Main.LOGIN_WIDTH);
            stage.setMinHeight(Main.LOGIN_HEIGHT);
            stage.setScene(scene);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Retour au login impossible", e);
        }
    }

    public void openDemandeForm(Demande toEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/demande_form.fxml"));
            Parent root = loader.load();
            DemandeFormController formCtl = loader.getController();
            if (toEdit != null) formCtl.prepareEdit(toEdit);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(contentArea.getScene().getWindow());
            modal.setTitle(toEdit == null ? "Nouvelle demande" : "Modifier la demande");

            Scene scene = new Scene(root);
            URL css = getClass().getResource("/css/styles.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (formCtl.isSubmitted()) {

                showDemandes();
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Ouverture du formulaire impossible", e);
        }
    }

    private void loadFxml(String fxmlPath, Button activeTab) {
        try {
            Parent content = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(content);
            setActiveNav(activeTab);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Chargement de " + fxmlPath + " impossible", e);
            Label placeholder = new Label("Erreur de chargement de la page.");
            placeholder.getStyleClass().add("body-text");
            StackPane.setAlignment(placeholder, Pos.CENTER);
            contentArea.getChildren().setAll(placeholder);
            setActiveNav(activeTab);
        }
    }

    private void setActiveNav(Button active) {
        for (Button b : List.of(btnAccueil, btnNouveau, btnMesDemandes, btnMesReclamations, btnProfil)) {
            b.getStyleClass().remove("active");
        }
        if (active != null && !active.getStyleClass().contains("active")) {
            active.getStyleClass().add("active");
        }
    }
}
