package com.univ.gestiondemandes.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.util.List;

public class ChangeStatutDialogController {

    public record StatutOption(String name, String label) {
        @Override public String toString() { return label; }
    }

    @FXML private Label titleLabel;
    @FXML private Label currentStatutLabel;
    @FXML private ComboBox<StatutOption> newStatutCombo;
    @FXML private TextArea commentaireArea;
    @FXML private Button submitBtn;

    private boolean submitted;

    public void prepare(String title, String currentLabel,
                        List<StatutOption> options, String preselectName) {
        titleLabel.setText(title);
        currentStatutLabel.setText(currentLabel);
        newStatutCombo.setItems(FXCollections.observableArrayList(options));
        if (preselectName != null) {
            for (StatutOption o : options) {
                if (o.name().equals(preselectName)) {
                    newStatutCombo.getSelectionModel().select(o);
                    break;
                }
            }
        }
    }

    public boolean      isSubmitted()      { return submitted; }
    public StatutOption getSelectedOption(){ return newStatutCombo.getValue(); }
    public String       getCommentaire()   { return commentaireArea.getText(); }

    @FXML
    private void handleSubmit() {
        if (newStatutCombo.getValue() == null) return;
        submitted = true;
        close();
    }

    @FXML
    private void handleCancel() {
        submitted = false;
        close();
    }

    private void close() {
        ((Stage) submitBtn.getScene().getWindow()).close();
    }
}
