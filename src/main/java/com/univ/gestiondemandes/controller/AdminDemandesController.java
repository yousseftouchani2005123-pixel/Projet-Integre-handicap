package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.dao.DemandeFilter;
import com.univ.gestiondemandes.model.entities.Demande;
import com.univ.gestiondemandes.model.enums.StatutDemande;
import com.univ.gestiondemandes.service.DemandeService;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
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
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdminDemandesController {

    private static final Logger LOGGER = Logger.getLogger(AdminDemandesController.class.getName());

    @FXML private TableView<Demande> table;
    @FXML private TableColumn<Demande, String>        colEtudiant;
    @FXML private TableColumn<Demande, String>        colType;
    @FXML private TableColumn<Demande, String>        colDescription;
    @FXML private TableColumn<Demande, LocalDate>     colDate;
    @FXML private TableColumn<Demande, StatutDemande> colStatut;
    @FXML private TableColumn<Demande, Number>        colPieces;
    @FXML private TableColumn<Demande, Demande>       colActions;

    @FXML private TextField searchField;
    @FXML private Button    tabAll;
    @FXML private Button    tabEnCours;
    @FXML private Button    tabValidee;
    @FXML private Button    tabRejetee;
    @FXML private Label     countLabel;

    private final DemandeService demandeService = new DemandeService();

    private final ObservableList<Demande> data = FXCollections.observableArrayList();

    private FilteredList<Demande> filtered;

    private StatutDemande currentStatut = null;

    @FXML
    private void initialize() {
        setupColumns();
        setupSearchAndTabs();
        filtered = new FilteredList<>(data, d -> true);
        table.setItems(filtered);
        reload();
    }

    private void setupColumns() {
        colEtudiant.setCellValueFactory(cd -> {
            Demande d = cd.getValue();
            String text = (d.getEtudiantNom() != null ? d.getEtudiantNom() : "?")
                + (d.getNumEtudiant() != null ? " (" + d.getNumEtudiant() + ")" : "");
            return new ReadOnlyObjectWrapper<>(text);
        });

        colType.setCellValueFactory(new PropertyValueFactory<>("type"));

        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colDescription.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                if (empty || text == null) { setText(null); setTooltip(null); return; }
                setText(text.length() > 60 ? text.substring(0, 57) + "..." : text);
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
                if (empty || n == null) { setText(null); setGraphic(null); return; }
                int v = n.intValue();
                if (v > 0) {
                    FontIcon icon = new FontIcon("mdi2p-paperclip");
                    icon.setIconColor(javafx.scene.paint.Color.web("#22C55E"));
                    setGraphic(icon);
                    setText(null);
                } else {
                    setText("Non");
                    setGraphic(null);
                    getStyleClass().add("muted");
                }
            }
        });

        colActions.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue()));
        colActions.setCellFactory(c -> new TableCell<>() {
            private final Button view = new Button();
            private final Button chg  = new Button();
            private final Button del  = new Button();
            private final HBox box    = new HBox(6, view, chg, del);
            {
                view.setGraphic(new FontIcon("mdi2e-eye-outline"));
                chg.setGraphic(new FontIcon("mdi2s-swap-horizontal"));
                del.setGraphic(new FontIcon("mdi2t-trash-can-outline"));
                view.getStyleClass().add("btn-icon");
                chg.getStyleClass().add("btn-icon");
                del.getStyleClass().addAll("btn-icon", "btn-icon-danger");
                view.setTooltip(new Tooltip("Voir details"));
                chg.setTooltip(new Tooltip("Changer le statut"));
                del.setTooltip(new Tooltip("Supprimer la demande"));
                box.setAlignment(Pos.CENTER_LEFT);
            }
            @Override protected void updateItem(Demande d, boolean empty) {
                super.updateItem(d, empty);
                if (empty || d == null) { setGraphic(null); return; }
                view.setOnAction(e -> openDetails(d));
                chg.setOnAction(e -> openChangeStatut(d));
                del.setOnAction(e -> handleDelete(d));
                setGraphic(box);
            }
        });
    }

    private void handleDelete(Demande d) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer definitivement la demande #" + d.getId() + " de "
            + (d.getEtudiantNom() != null ? d.getEtudiantNom() : "?")
            + " ?\n\nCette action est irreversible. Les pieces justificatives seront supprimees automatiquement.",
            javafx.scene.control.ButtonType.YES,
            javafx.scene.control.ButtonType.NO);
        confirm.setHeaderText("Confirmation de suppression");
        confirm.setTitle("Supprimer la demande");

        confirm.showAndWait().filter(b -> b == javafx.scene.control.ButtonType.YES).ifPresent(b -> {
            try {
                if (demandeService.deleteAsAdmin(d.getId())) {
                    reload();
                } else {
                    new Alert(Alert.AlertType.WARNING, "La demande n'a pas pu etre supprimee.").showAndWait();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Suppression admin de la demande impossible", e);
                new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
            }
        });
    }

    private void setupSearchAndTabs() {
        searchField.textProperty().addListener((o, a, b) -> applySearchPredicate());
    }

    @FXML private void handleTabAll()     { selectTab(tabAll,     null); }
    @FXML private void handleTabEnCours() { selectTab(tabEnCours, StatutDemande.EN_COURS); }
    @FXML private void handleTabValidee() { selectTab(tabValidee, StatutDemande.VALIDEE); }
    @FXML private void handleTabRejetee() { selectTab(tabRejetee, StatutDemande.REJETEE); }

    private void selectTab(Button activated, StatutDemande statut) {

        for (Button b : List.of(tabAll, tabEnCours, tabValidee, tabRejetee)) {
            b.getStyleClass().remove("active");
        }
        if (!activated.getStyleClass().contains("active")) {
            activated.getStyleClass().add("active");
        }
        currentStatut = statut;
        reload();
    }

    private void applySearchPredicate() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.FRENCH);
        if (filtered == null) return;
        filtered.setPredicate(d -> {
            if (q.isEmpty()) return true;
            String nom = d.getEtudiantNom() == null ? "" : d.getEtudiantNom().toLowerCase(Locale.FRENCH);
            String num = d.getNumEtudiant() == null ? "" : d.getNumEtudiant().toLowerCase(Locale.FRENCH);
            return nom.contains(q) || num.contains(q);
        });
        updateCount();
    }

    private void updateCount() {
        int n = filtered.size();
        countLabel.setText(n + (n <= 1 ? " demande" : " demandes"));
    }

    private void reload() {
        DemandeFilter f = new DemandeFilter(currentStatut, null, null, null, null);
        try {
            data.setAll(demandeService.toutesDemandes(f));
            applySearchPredicate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur chargement demandes admin", e);
            new Alert(Alert.AlertType.ERROR, "Impossible de charger les demandes.").showAndWait();
        }
    }

    private void openDetails(Demande d) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/details_demande.fxml"));
            Parent root = loader.load();
            DetailsDemandeController ctl = loader.getController();
            ctl.prepare(d);
            openModal(root, "Demande #" + d.getId());
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Ouverture details impossible", e);
        }
    }

    private void openChangeStatut(Demande d) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/change_statut_dialog.fxml"));
            Parent root = loader.load();
            ChangeStatutDialogController ctl = loader.getController();
            List<ChangeStatutDialogController.StatutOption> options = List.of(
                new ChangeStatutDialogController.StatutOption(StatutDemande.EN_ATTENTE.name(), StatutDemande.EN_ATTENTE.label()),
                new ChangeStatutDialogController.StatutOption(StatutDemande.EN_COURS.name(),   StatutDemande.EN_COURS.label()),
                new ChangeStatutDialogController.StatutOption(StatutDemande.VALIDEE.name(),    StatutDemande.VALIDEE.label()),
                new ChangeStatutDialogController.StatutOption(StatutDemande.REJETEE.name(),    StatutDemande.REJETEE.label())
            );
            ctl.prepare("Demande #" + d.getId(), d.getStatut().label(), options, d.getStatut().name());
            openModal(root, "Changer le statut");

            if (ctl.isSubmitted()) {
                StatutDemande nouveau = StatutDemande.valueOf(ctl.getSelectedOption().name());
                int adminId = SessionManager.get().asAdmin().getId();
                boolean ok = demandeService.changeStatut(d.getId(), nouveau, adminId, ctl.getCommentaire());
                if (ok) {
                    reload();
                } else {
                    new Alert(Alert.AlertType.WARNING, "La demande n'a pas pu etre mise a jour.").showAndWait();
                }
            }
        } catch (IOException | SQLException e) {
            LOGGER.log(Level.SEVERE, "Changement de statut impossible", e);
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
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
