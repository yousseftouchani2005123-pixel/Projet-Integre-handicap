package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.entities.Reclamation;
import com.univ.gestiondemandes.service.ReclamationService;
import com.univ.gestiondemandes.util.SessionManager;
import com.univ.gestiondemandes.util.Validators;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ReclamationFormController {

    private static final Logger LOGGER = Logger.getLogger(ReclamationFormController.class.getName());
    private static final int SUJET_MAX = 150;

    @FXML private Label     titleLabel;
    @FXML private TextField sujetField;
    @FXML private TextArea  contenuArea;
    @FXML private Label     errorLabel;
    @FXML private Button    submitBtn;

    private final ReclamationService service = new ReclamationService();
    private Reclamation editing;
    private boolean     submitted;

    @FXML
    private void initialize() {
        hideError();
    }

    public void prepareEdit(Reclamation r) {
        this.editing = r;
        titleLabel.setText("Modifier la reclamation #" + r.getId());
        sujetField.setText(r.getSujet());
        contenuArea.setText(r.getContenu());
        submitBtn.setText("Enregistrer");
    }

    public boolean isSubmitted() { return submitted; }

    @FXML
    private void handleSubmit() {
        String sujet   = sujetField.getText();
        String contenu = contenuArea.getText();

        if (Validators.isBlank(sujet) || sujet.trim().length() < 4) {
            showError("Le sujet est requis (au moins 4 caracteres)."); return;
        }
        if (sujet.length() > SUJET_MAX) {
            showError("Le sujet doit faire moins de " + SUJET_MAX + " caracteres."); return;
        }
        if (Validators.isBlank(contenu) || contenu.trim().length() < 10) {
            showError("Decrivez le probleme (au moins 10 caracteres)."); return;
        }

        submitBtn.setDisable(true);
        try {
            if (editing == null) {
                Reclamation r = new Reclamation();
                r.setSujet(sujet.trim());
                r.setContenu(contenu.trim());
                r.setEtudiantId(SessionManager.get().asEtudiant().getId());
                service.create(r);
            } else {
                editing.setSujet(sujet.trim());
                editing.setContenu(contenu.trim());
                if (!service.update(editing)) {
                    showError("La reclamation n'est plus modifiable (statut different de NOUVELLE).");
                    return;
                }
            }
            submitted = true;
            close();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Echec sur soumission reclamation", e);
            showError("Echec : " + e.getMessage());
        } finally {
            submitBtn.setDisable(false);
        }
    }

    @FXML
    private void handleCancel() {
        submitted = false;
        close();
    }

    private void close()       { ((Stage) submitBtn.getScene().getWindow()).close(); }
    private void showError(String m) { errorLabel.setText(m); errorLabel.setVisible(true); errorLabel.setManaged(true); }
    private void hideError()         { errorLabel.setVisible(false); errorLabel.setManaged(false); }
}
