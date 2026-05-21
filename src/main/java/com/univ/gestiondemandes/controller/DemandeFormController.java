package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.entities.Demande;
import com.univ.gestiondemandes.model.entities.Etudiant;
import com.univ.gestiondemandes.model.entities.Utilisateur;
import com.univ.gestiondemandes.model.enums.Priorite;
import com.univ.gestiondemandes.model.enums.TypeDemande;
import com.univ.gestiondemandes.service.DemandeService;
import com.univ.gestiondemandes.util.SessionManager;
import com.univ.gestiondemandes.util.Validators;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DemandeFormController {

    private static final Logger LOGGER = Logger.getLogger(DemandeFormController.class.getName());
    private static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH);

    @FXML private Label titleLabel;
    @FXML private StackPane stepCircle1, stepCircle2, stepCircle3, stepCircle4;
    @FXML private Label     stepLabel1,  stepLabel2,  stepLabel3,  stepLabel4;
    @FXML private Region    stepLine1,   stepLine2,   stepLine3;

    @FXML private StackPane stepsHost;
    @FXML private ScrollPane step1Pane;
    @FXML private VBox       step2Pane;
    @FXML private VBox       step3Pane;
    @FXML private ScrollPane step4Pane;
    @FXML private VBox       successPane;

    @FXML private TextField numEtudiantField;
    @FXML private TextField nomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private TextField filiereField;
    @FXML private TextField handicapField;

    @FXML private ComboBox<String>    typeCombo;
    @FXML private TextArea            descriptionArea;
    @FXML private DatePicker          dateSouhaiteePicker;
    @FXML private ComboBox<Priorite>  prioriteCombo;

    @FXML private ListView<File> filesList;
    @FXML private Label          existingPiecesLabel;

    @FXML private Label recapNum, recapNom, recapEmail, recapTel;
    @FXML private Label recapType, recapDate, recapPriorite, recapDescription;
    @FXML private Label recapFichier;

    @FXML private HBox    navBar;
    @FXML private Button  prevBtn;
    @FXML private Button  nextBtn;
    @FXML private Button  submitBtn;
    @FXML private Label   errorLabel;

    private static final int TOTAL_STEPS = 4;
    private int currentStep = 1;
    private Demande editing;
    private boolean submitted;

    private final DemandeService service = new DemandeService();
    private final ObservableList<File> selectedFiles = FXCollections.observableArrayList();

    @FXML
    private void initialize() {

        typeCombo.setItems(FXCollections.observableArrayList(TypeDemande.ALL));

        prioriteCombo.setItems(FXCollections.observableArrayList(Priorite.values()));
        prioriteCombo.setValue(Priorite.MOYENNE);

        filesList.setItems(selectedFiles);
        setupFilesListCell();

        Utilisateur u = SessionManager.get().currentUser();
        if (u != null) {
            nomField.setText(u.getNom());
            emailField.setText(u.getEmail());
            if (u instanceof Etudiant e) {
                numEtudiantField.setText(e.getNumEtudiant());
                handicapField.setText(e.getTypeHandicap());

            }
        }

        hideError();
        showStep(1);
    }

    public void prepareEdit(Demande d) {
        this.editing = d;
        titleLabel.setText("Modifier la demande #" + d.getId());
        submitBtn.setText("Enregistrer les modifications");

        typeCombo.setValue(d.getType());
        descriptionArea.setText(d.getDescription());
        dateSouhaiteePicker.setValue(d.getDateSouhaitee());
        prioriteCombo.setValue(d.getPriorite() != null ? d.getPriorite() : Priorite.MOYENNE);

        int n = d.getPiecesCount() > 0
            ? d.getPiecesCount()
            : (d.getPieces() == null ? 0 : d.getPieces().size());
        if (n > 0) {
            existingPiecesLabel.setText(n + " piece(s) deja attachee(s). Les nouvelles s'ajouteront en plus.");
            existingPiecesLabel.setManaged(true);
            existingPiecesLabel.setVisible(true);
        }
    }

    public boolean isSubmitted() { return submitted; }

    @FXML
    private void handlePrev() {
        if (currentStep > 1) showStep(currentStep - 1);
    }

    @FXML
    private void handleNext() {
        if (!validateCurrentStep()) return;
        if (currentStep < TOTAL_STEPS) {
            if (currentStep + 1 == TOTAL_STEPS) fillRecap();
            showStep(currentStep + 1);
        }
    }

    private void showStep(int step) {
        currentStep = step;
        hideError();

        setVisible(step1Pane, step == 1);
        setVisible(step2Pane, step == 2);
        setVisible(step3Pane, step == 3);
        setVisible(step4Pane, step == 4);

        updateStepCircle(stepCircle1, stepLabel1, 1);
        updateStepCircle(stepCircle2, stepLabel2, 2);
        updateStepCircle(stepCircle3, stepLabel3, 3);
        updateStepCircle(stepCircle4, stepLabel4, 4);
        updateStepLine(stepLine1, 1);
        updateStepLine(stepLine2, 2);
        updateStepLine(stepLine3, 3);

        prevBtn.setVisible(step > 1);
        prevBtn.setManaged(step > 1);
        nextBtn.setVisible(step < TOTAL_STEPS);
        nextBtn.setManaged(step < TOTAL_STEPS);
        submitBtn.setVisible(step == TOTAL_STEPS);
        submitBtn.setManaged(step == TOTAL_STEPS);
    }

    private void updateStepCircle(StackPane circle, Label label, int step) {
        circle.getStyleClass().removeAll("active", "complete");
        label.getStyleClass().removeAll("active");
        if (step < currentStep)  circle.getStyleClass().add("complete");
        if (step == currentStep) {
            circle.getStyleClass().add("active");
            label.getStyleClass().add("active");
        }
    }

    private void updateStepLine(Region line, int step) {
        line.getStyleClass().removeAll("complete");
        if (step < currentStep) line.getStyleClass().add("complete");
    }

    private boolean validateCurrentStep() {
        switch (currentStep) {
            case 1:
                if (Validators.isBlank(numEtudiantField.getText())) return error("Numero etudiant requis.");
                if (Validators.isBlank(nomField.getText()))         return error("Nom requis.");
                if (Validators.isBlank(emailField.getText()))       return error("Email requis.");
                return true;
            case 2:
                String type = pickType();
                if (Validators.isBlank(type))                            return error("Type de demande requis.");
                String desc = descriptionArea.getText();
                if (Validators.isBlank(desc) || desc.trim().length()<10) return error("Description (10+ caracteres) requise.");
                if (prioriteCombo.getValue() == null)                    prioriteCombo.setValue(Priorite.MOYENNE);
                return true;
            case 3:
                return true;
            default:
                return true;
        }
    }

    private String pickType() {
        if (typeCombo.getEditor() != null && typeCombo.isEditable()
            && !Validators.isBlank(typeCombo.getEditor().getText())) {
            return typeCombo.getEditor().getText().trim();
        }
        return typeCombo.getValue();
    }

    @FXML
    private void handlePickFiles() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Selectionner les pieces justificatives");
        fc.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Documents et images", "*.pdf", "*.png", "*.jpg", "*.jpeg"),
            new FileChooser.ExtensionFilter("Tous les fichiers", "*.*")
        );
        Window w = filesList.getScene().getWindow();
        List<File> picked = fc.showOpenMultipleDialog(w);
        if (picked != null) selectedFiles.addAll(picked);
    }

    private void fillRecap() {
        recapNum.setText(safe(numEtudiantField.getText()));
        recapNom.setText(safe(nomField.getText()));
        recapEmail.setText(safe(emailField.getText()));
        recapTel.setText(safe(telephoneField.getText()));

        recapType.setText(safe(pickType()));
        recapDate.setText(dateSouhaiteePicker.getValue() == null
            ? "Non specifiee"
            : DATE_FMT.format(dateSouhaiteePicker.getValue()));
        Priorite p = prioriteCombo.getValue() == null ? Priorite.MOYENNE : prioriteCombo.getValue();
        recapPriorite.setText(p.getLabel());
        recapDescription.setText(safe(descriptionArea.getText()));

        if (selectedFiles.isEmpty()) {
            recapFichier.setText("Aucune piece jointe.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (File f : selectedFiles) {
                if (sb.length() > 0) sb.append("\n");
                sb.append("• ").append(f.getName())
                  .append(" (").append(String.format("%.2f", f.length() / 1024.0 / 1024.0)).append(" Mo)");
            }
            recapFichier.setText(sb.toString());
        }
    }

    private static String safe(String s) { return s == null || s.isBlank() ? "-" : s.trim(); }

    @FXML
    private void handleSubmit() {

        for (int i = 1; i <= 3; i++) {
            int saved = currentStep;
            currentStep = i;
            if (!validateCurrentStep()) {
                showStep(i);
                return;
            }
            currentStep = saved;
        }

        submitBtn.setDisable(true);
        try {
            if (editing == null) {
                Demande d = new Demande();
                d.setType(pickType().trim());
                d.setDescription(descriptionArea.getText().trim());
                d.setDateSouhaitee(dateSouhaiteePicker.getValue());
                d.setPriorite(prioriteCombo.getValue() == null ? Priorite.MOYENNE : prioriteCombo.getValue());
                d.setEtudiantId(SessionManager.get().asEtudiant().getId());
                service.create(d, new ArrayList<>(selectedFiles));
            } else {
                editing.setType(pickType().trim());
                editing.setDescription(descriptionArea.getText().trim());
                editing.setDateSouhaitee(dateSouhaiteePicker.getValue());
                editing.setPriorite(prioriteCombo.getValue() == null ? Priorite.MOYENNE : prioriteCombo.getValue());
                boolean ok = service.update(editing, new ArrayList<>(selectedFiles));
                if (!ok) {
                    showError("La demande n'est plus modifiable (statut different de EN_ATTENTE).");
                    return;
                }
            }
            submitted = true;
            showSuccessPage();
        } catch (SQLException | IOException e) {
            LOGGER.log(Level.SEVERE, "Echec sur soumission de la demande", e);
            showError("Echec : " + e.getMessage());
        } finally {
            submitBtn.setDisable(false);
        }
    }

    private void showSuccessPage() {
        setVisible(step1Pane, false);
        setVisible(step2Pane, false);
        setVisible(step3Pane, false);
        setVisible(step4Pane, false);
        setVisible(successPane, true);
        navBar.setVisible(false);
        navBar.setManaged(false);
    }

    @FXML
    private void handleCancel() {
        submitted = false;
        close();
    }

    @FXML
    private void handleClose() {
        close();
    }

    private void close() {
        Stage s = (Stage) (submitBtn != null && submitBtn.getScene() != null
            ? submitBtn.getScene().getWindow()
            : titleLabel.getScene().getWindow());
        s.close();
    }

    private static void setVisible(Node n, boolean visible) {
        if (n == null) return;
        n.setVisible(visible);
        n.setManaged(visible);
    }

    private boolean error(String msg) {
        showError(msg);
        return false;
    }

    private void showError(String m) {
        errorLabel.setText(m);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void setupFilesListCell() {
        filesList.setCellFactory(lv -> new ListCell<>() {
            private final HBox box = new HBox(8);
            private final Label name = new Label();
            private final Button remove = new Button();
            {
                remove.setGraphic(new FontIcon("mdi2c-close"));
                remove.getStyleClass().add("btn-icon");
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                box.getChildren().setAll(new FontIcon("mdi2p-paperclip"), name, spacer, remove);
                box.setAlignment(Pos.CENTER_LEFT);
            }
            @Override protected void updateItem(File f, boolean empty) {
                super.updateItem(f, empty);
                if (empty || f == null) { setGraphic(null); setText(null); return; }
                name.setText(f.getName());
                remove.setOnAction(e -> selectedFiles.remove(f));
                setGraphic(box);
                setText(null);
            }
        });
    }
}
