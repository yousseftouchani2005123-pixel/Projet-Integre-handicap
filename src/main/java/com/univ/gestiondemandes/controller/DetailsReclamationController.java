package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.entities.ChangementStatut;
import com.univ.gestiondemandes.model.entities.Reclamation;
import com.univ.gestiondemandes.service.ReclamationService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DetailsReclamationController {

    private static final Logger LOGGER = Logger.getLogger(DetailsReclamationController.class.getName());
    private static final DateTimeFormatter DT_FMT =
        DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.FRENCH);
    private static final DateTimeFormatter D_FMT =
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.FRENCH);

    @FXML private Label titleLabel;
    @FXML private Label etudiantLabel;
    @FXML private Label dateLabel;
    @FXML private Label statutBadge;
    @FXML private Label sujetLabel;
    @FXML private Label contenuLabel;
    @FXML private VBox  historyBox;
    @FXML private Button closeBtn;

    private final ReclamationService service = new ReclamationService();

    public void prepare(Reclamation r) {
        titleLabel.setText("Reclamation #" + r.getId());
        String etu = r.getEtudiantNom() != null
            ? r.getEtudiantNom() + " (" + r.getNumEtudiant() + ")"
            : "Etudiant #" + r.getEtudiantId();
        etudiantLabel.setText(etu);
        dateLabel.setText(r.getDateCreation() != null ? D_FMT.format(r.getDateCreation()) : "");

        statutBadge.getStyleClass().setAll("badge", r.getStatut().cssClass());
        statutBadge.setText(r.getStatut().label());

        sujetLabel.setText(r.getSujet());
        contenuLabel.setText(r.getContenu());

        try {
            populateHistory(service.historique(r.getId()));
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Erreur chargement historique", e);
            Label l = new Label("Impossible de charger l'historique.");
            l.getStyleClass().add("caption");
            historyBox.getChildren().setAll(l);
        }
    }

    @FXML
    private void handleClose() {
        ((Stage) closeBtn.getScene().getWindow()).close();
    }

    private void populateHistory(List<ChangementStatut> history) {
        historyBox.getChildren().clear();
        if (history.isEmpty()) {
            Label l = new Label("Aucun changement enregistre.");
            l.getStyleClass().add("caption");
            historyBox.getChildren().add(l);
            return;
        }
        for (ChangementStatut c : history) {
            VBox card = new VBox(4);
            card.getStyleClass().add("card");

            HBox header = new HBox(10);
            header.setAlignment(Pos.CENTER_LEFT);
            Label date = new Label(c.getDateChangement() != null ? DT_FMT.format(c.getDateChangement()) : "");
            date.getStyleClass().add("caption");
            Label by = new Label("par " + (c.getAdminNom() != null ? c.getAdminNom() : "systeme"));
            by.getStyleClass().add("caption");
            header.getChildren().setAll(date, by);

            HBox transition = new HBox(8);
            transition.setAlignment(Pos.CENTER_LEFT);
            Label old = new Label(c.getAncienStatut() != null ? c.getAncienStatut() : "(creation)");
            old.getStyleClass().add("muted");
            Label arrow = new Label("->");
            Label neu = new Label(c.getNouveauStatut());
            neu.getStyleClass().add("h3");
            transition.getChildren().setAll(old, arrow, neu);

            card.getChildren().setAll(header, transition);
            if (c.getCommentaire() != null && !c.getCommentaire().isBlank()) {
                Label cmt = new Label(c.getCommentaire());
                cmt.setWrapText(true);
                card.getChildren().add(cmt);
            }
            historyBox.getChildren().add(card);
        }
    }
}
