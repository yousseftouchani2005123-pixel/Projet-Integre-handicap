package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.entities.Demande;
import com.univ.gestiondemandes.model.enums.StatutDemande;
import com.univ.gestiondemandes.service.DemandeService;
import com.univ.gestiondemandes.util.SessionManager;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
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
import org.kordamp.ikonli.javafx.FontIcon;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MesDemandesController {

    private static final Logger LOGGER = Logger.getLogger(MesDemandesController.class.getName());

    @FXML private TableView<Demande> table;
    @FXML private TableColumn<Demande, String>        colType;
    @FXML private TableColumn<Demande, String>        colDescription;
    @FXML private TableColumn<Demande, LocalDate>     colDate;
    @FXML private TableColumn<Demande, StatutDemande> colStatut;
    @FXML private TableColumn<Demande, Number>        colPieces;
    @FXML private TableColumn<Demande, Demande>       colActions;
    @FXML private ComboBox<String> filterStatut;
    @FXML private Label            countLabel;

    private final DemandeService service = new DemandeService();
    private final ObservableList<Demande> all = FXCollections.observableArrayList();
    private final FilteredList<Demande> filtered = new FilteredList<>(all);
    private DashboardEtudiantController parent;

    @FXML
    private void initialize() {
        setupColumns();
        setupFilter();
        table.setItems(filtered);
        refresh();
    }

    public void setParent(DashboardEtudiantController p) { this.parent = p; }

    public void refresh() {
        if (!SessionManager.get().isEtudiant()) {
            all.clear();
            updateCount();
            return;
        }
        try {
            int sid = SessionManager.get().asEtudiant().getId();
            all.setAll(service.mesDemandes(sid));
            updateCount();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur de chargement des demandes", e);
            new Alert(Alert.AlertType.ERROR,
                "Impossible de charger vos demandes. La base est-elle accessible ?")
                .showAndWait();
        }
    }

    @FXML
    private void handleNew() {
        if (parent != null) parent.openDemandeForm(null);
    }

    private void setupColumns() {
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));

        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colDescription.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                if (empty || text == null) { setText(null); return; }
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
            @Override protected void updateItem(StatutDemande s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); setText(null); return; }
                badge.getStyleClass().setAll("badge", s.cssClass());
                badge.setText(s.label());
                setGraphic(badge);
                setText(null);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        colPieces.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getPiecesCount()));
        colPieces.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Number n, boolean empty) {
                super.updateItem(n, empty);
                if (empty || n == null) { setText(null); return; }
                int v = n.intValue();
                setText(v + (v <= 1 ? " piece" : " pieces"));
            }
        });

        colActions.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue()));
        colActions.setCellFactory(c -> new TableCell<>() {
            private final Button edit = new Button();
            private final Button del  = new Button();
            private final HBox   box  = new HBox(6, edit, del);
            {
                edit.setGraphic(new FontIcon("mdi2p-pencil-outline"));
                del.setGraphic(new FontIcon("mdi2t-trash-can-outline"));
                edit.getStyleClass().add("btn-ghost");
                del.getStyleClass().add("btn-ghost");
                box.setAlignment(Pos.CENTER_LEFT);
            }
            @Override protected void updateItem(Demande d, boolean empty) {
                super.updateItem(d, empty);
                if (empty || d == null) { setGraphic(null); return; }
                boolean canEdit = d.isModifiable();
                edit.setDisable(!canEdit);
                del.setDisable(!canEdit);
                edit.setTooltip(new Tooltip(canEdit ? "Modifier" : "Modification impossible (statut " + d.getStatut().label() + ")"));
                del.setTooltip(new Tooltip(canEdit ? "Supprimer" : "Suppression impossible (statut " + d.getStatut().label() + ")"));
                edit.setOnAction(e -> { if (parent != null) parent.openDemandeForm(d); });
                del.setOnAction(e -> confirmAndDelete(d));
                setGraphic(box);
            }
        });
    }

    private void setupFilter() {
        ObservableList<String> values = FXCollections.observableArrayList("Tous");
        for (StatutDemande s : StatutDemande.values()) values.add(s.label());
        filterStatut.setItems(values);
        filterStatut.getSelectionModel().selectFirst();
        filterStatut.valueProperty().addListener((o, a, b) -> applyFilter());
    }

    private void applyFilter() {
        String sel = filterStatut.getValue();
        filtered.setPredicate(d -> sel == null || "Tous".equals(sel)
            || (d.getStatut() != null && d.getStatut().label().equals(sel)));
        updateCount();
    }

    private void updateCount() {
        int n = filtered.size();
        countLabel.setText(n + (n <= 1 ? " demande" : " demandes"));
    }

    private void confirmAndDelete(Demande d) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer cette demande ?\n\n" + d.getType() + " - " + truncate(d.getDescription(), 100),
            ButtonType.CANCEL, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle("Confirmer la suppression");
        alert.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.OK) return;
            try {
                if (service.delete(d.getId())) {
                    refresh();
                } else {
                    new Alert(Alert.AlertType.WARNING,
                        "Cette demande n'est plus modifiable.").showAndWait();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Erreur suppression demande", e);
                new Alert(Alert.AlertType.ERROR,
                    "Suppression impossible : " + e.getMessage()).showAndWait();
            }
        });
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "...";
    }
}
