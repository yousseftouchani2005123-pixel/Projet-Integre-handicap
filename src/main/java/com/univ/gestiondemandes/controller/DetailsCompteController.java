package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.entities.Administrateur;
import com.univ.gestiondemandes.model.entities.Etudiant;
import com.univ.gestiondemandes.model.entities.Utilisateur;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DetailsCompteController {

    private static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("dd MMMM yyyy 'a' HH:mm", Locale.FRENCH);

    @FXML private FontIcon roleIcon;
    @FXML private Label nomLabel;
    @FXML private Label roleLabel;
    @FXML private Label statutBadge;
    @FXML private Label idLabel;
    @FXML private Label emailLabel;
    @FXML private Label loginLabel;
    @FXML private Label infoTitle1;
    @FXML private Label info1Label;
    @FXML private Label infoTitle2;
    @FXML private Label info2Label;
    @FXML private Label dateLabel;

    public void prepare(Utilisateur u) {
        nomLabel.setText(u.getNom());
        idLabel.setText("#" + u.getId());
        emailLabel.setText(u.getEmail());
        loginLabel.setText(u.getLogin());
        dateLabel.setText(u.getDateCreation() == null ? "-" : DATE_FMT.format(u.getDateCreation()));

        if (u.isActif()) {
            statutBadge.getStyleClass().setAll("badge", "validee");
            statutBadge.setText("Actif");
        } else {
            statutBadge.getStyleClass().setAll("badge", "attente");
            statutBadge.setText("En attente");
        }

        if (u instanceof Etudiant e) {
            roleLabel.setText("Etudiant");
            roleIcon.setIconLiteral("mdi2s-school-outline");
            infoTitle1.setText("Numero etudiant");
            info1Label.setText(e.getNumEtudiant() != null ? e.getNumEtudiant() : "-");
            infoTitle2.setText("Type de handicap");
            info2Label.setText(e.getTypeHandicap() != null ? e.getTypeHandicap() : "-");
        } else if (u instanceof Administrateur a) {
            roleLabel.setText("Administrateur");
            roleIcon.setIconLiteral("mdi2s-shield-account-outline");
            infoTitle1.setText("Poste");
            info1Label.setText(a.getPoste() != null ? a.getPoste() : "-");
            infoTitle2.setText("");
            info2Label.setText("");
        }
    }

    @FXML
    private void handleClose() {
        Stage s = (Stage) nomLabel.getScene().getWindow();
        s.close();
    }
}
