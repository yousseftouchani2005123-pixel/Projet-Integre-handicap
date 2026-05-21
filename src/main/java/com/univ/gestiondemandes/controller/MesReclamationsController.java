package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.entities.Reclamation;
import com.univ.gestiondemandes.model.enums.StatutReclamation;
import com.univ.gestiondemandes.service.ReclamationService;
import com.univ.gestiondemandes.util.SessionManager;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MesReclamationsController {

    private static final Logger LOGGER = Logger.getLogger(MesReclamationsController.class.getName());

    @FXML private TableView<Reclamation> table;
    @FXML private TableColumn<Reclamation, String>            colSujet;
    @FXML private TableColumn<Reclamation, String>            colContenu;
    @FXML private TableColumn<Reclamation, LocalDate>         colDate;
    @FXML private TableColumn<Reclamation, StatutReclamation> colStatut;
    @FXML private TableColumn<Reclamation, Reclamation>       colActions;
    @FXML private ComboBox<String> filterStatut;
    @FXML private Label            countLabel;

    private final ReclamationService service = new ReclamationService();
    private final ObservableList<Reclamation> all = FXCollections.observableArrayList();
    private final FilteredList<Reclamation>   filtered = new FilteredList<>(all);

    @FXML
    private void initialize() {
        setupColumns();
        setupFilter();
        table.setItems(filtered);
        refresh();
    }

    public void refresh() {
        if (!SessionManager.get().isEtudiant()) { all.clear(); updateCount(); return; }
        try {
            int sid = SessionManager.get().asEtudiant().getId();
            all.setAll(service.mesReclamations(sid));
            updateCount();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur chargement reclamations", e);
            new Alert(Alert.AlertType.ERROR, "Impossible de charger vos reclamations.").showAndWait();
        }
    }

    @FXML
    private void handleNew() {
        openForm(null);
    }

    private void setupColumns() {
        colSujet.setCellValueFactory(new PropertyValueFactory<>("sujet"));

        colContenu.setCellValueFactory(new PropertyValueFactory<>("contenu"));
        colContenu.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                if (empty || text == null) { setText(null); setTooltip(null); return; }
                setText(text.length() > 80 ? text.substring(0, 77) + "..." : text);
                setTooltip(new Tooltip(text));
            }
        });

        colDate.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));
        colDate.setCellFactory(c -> new TableCell<>() {
            private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.FRENCH);
            @Override protected void updateItem(LocalDate d, boolean empty) {
                super.updateItem(d, empty);
                setText((empty || d == null) ? null : fmt.format(d));
            }
        });

        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setCellFactory(c -> new TableCell<>() {
            private final Label badge = new Label();
            @Override protected void updateItem(StatutReclamation s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); setText(null); return; }
                badge.getStyleClass().setAll("badge", s.cssClass());
                badge.setText(s.label());
                setGraphic(badge); setText(null);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        colActions.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue()));
        colActions.setCellFactory(c -> new TableCell<>() {
            private final Button view = new Button();
            private final Button edit = new Button();
            private final Button del  = new Button();
            private final HBox box    = new HBox(6, view, edit, del);
            {
                view.setGraphic(new FontIcon("mdi2e-eye-outline"));
                edit.setGraphic(new FontIcon("mdi2p-pencil-outline"));
                del.setGraphic(new FontIcon("mdi2t-trash-can-outline"));
                view.getStyleClass().add("btn-ghost");
                edit.getStyleClass().add("btn-ghost");
                del.getStyleClass().add("btn-ghost");
                view.setTooltip(new Tooltip("Voir details"));
                box.setAlignment(Pos.CENTER_LEFT);
            }
            @Override protected void updateItem(Reclamation r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) { setGraphic(null); return; }
                boolean canEdit = r.getStatut() == StatutReclamation.NOUVELLE;
                edit.setDisable(!canEdit);
                del.setDisable(!canEdit);
                edit.setTooltip(new Tooltip(canEdit ? "Modifier" : "Verrouille (" + r.getStatut().label() + ")"));
                del.setTooltip(new Tooltip(canEdit ? "Supprimer" : "Verrouille (" + r.getStatut().label() + ")"));
                view.setOnAction(e -> openDetails(r));
                edit.setOnAction(e -> openForm(r));
                del.setOnAction(e -> confirmAndDelete(r));
                setGraphic(box);
            }
        });
    }

    private void setupFilter() {
        ObservableList<String> values = FXCollections.observableArrayList("Tous");
        for (StatutReclamation s : StatutReclamation.values()) values.add(s.label());
        filterStatut.setItems(values);
        filterStatut.getSelectionModel().selectFirst();
        filterStatut.valueProperty().addListener((o, a, b) -> applyFilter());
    }

    private void applyFilter() {
        String sel = filterStatut.getValue();
        filtered.setPredicate(r -> sel == null || "Tous".equals(sel)
            || (r.getStatut() != null && r.getStatut().label().equals(sel)));
        updateCount();
    }

    private void updateCount() {
        int n = filtered.size();
        countLabel.setText(n + (n <= 1 ? " reclamation" : " reclamations"));
    }

    private void confirmAndDelete(Reclamation r) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer cette reclamation ?\n\n" + r.getSujet(),
            ButtonType.CANCEL, ButtonType.OK);
        a.setHeaderText(null);
        a.setTitle("Confirmer la suppression");
        a.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.OK) return;
            try {
                if (service.delete(r.getId())) refresh();
                else new Alert(Alert.AlertType.WARNING, "Cette reclamation n'est plus modifiable.").showAndWait();
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Erreur suppression reclamation", ex);
                new Alert(Alert.AlertType.ERROR, "Suppression impossible.").showAndWait();
            }
        });
    }

    private void openForm(Reclamation toEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/reclamation_form.fxml"));
            Parent root = loader.load();
            ReclamationFormController ctl = loader.getController();
            if (toEdit != null) ctl.prepareEdit(toEdit);
            openModal(root, toEdit == null ? "Nouvelle reclamation" : "Modifier la reclamation");
            if (ctl.isSubmitted()) refresh();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Ouverture form reclamation impossible", e);
        }
    }

    private void openDetails(Reclamation r) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/details_reclamation.fxml"));
            Parent root = loader.load();
            DetailsReclamationController ctl = loader.getController();
            ctl.prepare(r);
            openModal(root, "Reclamation #" + r.getId());
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Ouverture details reclamation impossible", e);
        }
    }

    private void openModal(Parent root, String title) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.initOwner(table.getScene().getWindow());
        modal.setTitle(title);
        Scene scene = new Scene(root);
        URL css = getClass().getResource("/css/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        modal.setScene(scene);
        modal.setResizable(false);
        modal.showAndWait();
    }
}
