package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.entities.Demande;
import com.univ.gestiondemandes.model.enums.StatutDemande;
import com.univ.gestiondemandes.service.DemandeService;
import com.univ.gestiondemandes.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EtudiantAccueilController {

    private static final Logger LOGGER = Logger.getLogger(EtudiantAccueilController.class.getName());

    @FXML private Label welcomeLabel;
    @FXML private Label kpiTotal;
    @FXML private Label kpiEnCours;
    @FXML private Label kpiAcceptees;
    @FXML private Label kpiRefusees;

    @FXML private TableView<Demande>     recentTable;
    @FXML private TableColumn<Demande,?> colStatut;

    private final DemandeService service = new DemandeService();

    @FXML
    private void initialize() {
        var current = SessionManager.get().currentUser();
        if (current != null) {
            welcomeLabel.setText("Bienvenue, " + current.getDisplayName());
        }
        configureStatutColumn();
        loadData();
    }

    private void loadData() {
        try {
            int etudiantId = SessionManager.get().currentUser().getId();
            List<Demande> all = service.mesDemandes(etudiantId);

            int total = all.size();
            long enCours    = all.stream().filter(d -> d.getStatut() == StatutDemande.EN_ATTENTE
                                                    || d.getStatut() == StatutDemande.EN_COURS).count();
            long acceptees  = all.stream().filter(d -> d.getStatut() == StatutDemande.VALIDEE).count();
            long refusees   = all.stream().filter(d -> d.getStatut() == StatutDemande.REJETEE).count();

            kpiTotal.setText(String.valueOf(total));
            kpiEnCours.setText(String.valueOf(enCours));
            kpiAcceptees.setText(String.valueOf(acceptees));
            kpiRefusees.setText(String.valueOf(refusees));

            List<Demande> top5 = all.stream().limit(5).toList();
            recentTable.setItems(FXCollections.observableArrayList(top5));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur chargement KPI accueil", e);
            kpiTotal.setText("-");
            kpiEnCours.setText("-");
            kpiAcceptees.setText("-");
            kpiRefusees.setText("-");
        }
    }

    @SuppressWarnings("unchecked")
    private void configureStatutColumn() {
        if (colStatut == null) return;
        ((TableColumn<Demande, StatutDemande>) colStatut).setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(StatutDemande s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(s.name().replace("_", " "));
                badge.getStyleClass().setAll("badge", badgeClass(s));
                setText(null);
                setGraphic(badge);
            }
        });
    }

    private static String badgeClass(StatutDemande s) {
        return switch (s) {
            case EN_ATTENTE -> "attente";
            case EN_COURS   -> "encours";
            case VALIDEE    -> "validee";
            case REJETEE    -> "rejetee";
        };
    }
}
