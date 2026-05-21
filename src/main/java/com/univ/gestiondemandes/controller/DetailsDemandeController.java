package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.entities.ChangementStatut;
import com.univ.gestiondemandes.model.entities.Demande;
import com.univ.gestiondemandes.model.entities.PieceJustificative;
import com.univ.gestiondemandes.service.DemandeService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.awt.Desktop;
import java.io.File;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DetailsDemandeController {

    private static final Logger LOGGER = Logger.getLogger(DetailsDemandeController.class.getName());
    private static final DateTimeFormatter DT_FMT =
        DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.FRENCH);
    private static final DateTimeFormatter D_FMT =
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.FRENCH);

    @FXML private Label titleLabel;
    @FXML private Label etudiantLabel;
    @FXML private Label dateLabel;
    @FXML private Label statutBadge;
    @FXML private Label descriptionLabel;
    @FXML private VBox  piecesBox;
    @FXML private VBox  historyBox;
    @FXML private Button closeBtn;

    private final DemandeService service = new DemandeService();

    public void prepare(Demande d) {
        titleLabel.setText(d.getType() + "  #" + d.getId());
        String etu = d.getEtudiantNom() != null
            ? d.getEtudiantNom() + " (" + d.getNumEtudiant() + ")"
            : "Etudiant #" + d.getEtudiantId();
        etudiantLabel.setText(etu);
        dateLabel.setText(d.getDateCreation() != null ? D_FMT.format(d.getDateCreation()) : "");

        statutBadge.getStyleClass().setAll("badge", d.getStatut().cssClass());
        statutBadge.setText(d.getStatut().label());

        descriptionLabel.setText(d.getDescription());

        try {
            List<PieceJustificative> pieces = service.getPieces(d.getId());
            populatePieces(pieces);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Erreur chargement pieces", e);
            piecesBox.getChildren().setAll(caption("Impossible de charger les pieces."));
        }

        try {
            populateHistory(service.historique(d.getId()));
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Erreur chargement historique", e);
            historyBox.getChildren().setAll(caption("Impossible de charger l'historique."));
        }
    }

    @FXML
    private void handleClose() {
        ((Stage) closeBtn.getScene().getWindow()).close();
    }

    private void populatePieces(List<PieceJustificative> pieces) {
        piecesBox.getChildren().clear();
        if (pieces.isEmpty()) {
            piecesBox.getChildren().add(caption("Aucune piece justificative."));
            return;
        }
        for (PieceJustificative p : pieces) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            FontIcon icon = new FontIcon("mdi2p-paperclip");
            Label name = new Label(p.getNomFichier());
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Button open = new Button("Ouvrir");
            open.getStyleClass().add("btn-ghost");
            open.setGraphic(new FontIcon("mdi2o-open-in-new"));
            open.setOnAction(e -> openFile(p.getUrl()));
            row.getChildren().setAll(icon, name, spacer, open);
            piecesBox.getChildren().add(row);
        }
    }

    private void populateHistory(List<ChangementStatut> history) {
        historyBox.getChildren().clear();
        if (history.isEmpty()) {
            historyBox.getChildren().add(caption("Aucun changement enregistre."));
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

    private void openFile(String path) {
        File f = new File(path);
        if (!f.exists()) {
            new Alert(Alert.AlertType.WARNING, "Fichier introuvable : " + path).showAndWait();
            return;
        }
        if (!Desktop.isDesktopSupported()) {
            new Alert(Alert.AlertType.INFORMATION, "Ouverture de fichier non supportee sur ce systeme.").showAndWait();
            return;
        }
        try {
            Desktop.getDesktop().open(f);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Echec d'ouverture du fichier " + path, ex);
            new Alert(Alert.AlertType.ERROR, "Impossible d'ouvrir le fichier.").showAndWait();
        }
    }

    private static Label caption(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("caption");
        return l;
    }
}
