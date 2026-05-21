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

public class AdminReclamationsController {

    private static final Logger LOGGER = Logger.getLogger(AdminReclamationsController.class.getName());

    @FXML private TableView<Reclamation> table;
    @FXML private TableColumn<Reclamation, String>            colEtudiant;
    @FXML private TableColumn<Reclamation, String>            colSujet;
    @FXML private TableColumn<Reclamation, String>            colContenu;
    @FXML private TableColumn<Reclamation, LocalDate>         colDate;
    @FXML private TableColumn<Reclamation, StatutReclamation> colStatut;
    @FXML private TableColumn<Reclamation, Reclamation>       colActions;

    @FXML private TextField searchField;
    @FXML private Button    tabAll;
    @FXML private Button    tabNouvelle;
    @FXML private Button    tabEnTraitement;
    @FXML private Button    tabResolue;
    @FXML private Label     countLabel;

    private final ReclamationService service = new ReclamationService();
    private final ObservableList<Reclamation> all       = FXCollections.observableArrayList();
    private final FilteredList<Reclamation>   filtered  = new FilteredList<>(all, r -> true);

    private StatutReclamation currentStatut = null;

    @FXML
    private void initialize() {
        setupColumns();
        searchField.textProperty().addListener((o, a, b) -> applySearch());
        table.setItems(filtered);
        reload();
    }

    @FXML private void handleTabAll()          { selectTab(tabAll,          null); }
    @FXML private void handleTabNouvelle()     { selectTab(tabNouvelle,     StatutReclamation.NOUVELLE); }
    @FXML private void handleTabEnTraitement() { selectTab(tabEnTraitement, StatutReclamation.EN_TRAITEMENT); }
    @FXML private void handleTabResolue()      { selectTab(tabResolue,      StatutReclamation.RESOLUE); }

    private void selectTab(Button activated, StatutReclamation statut) {
        for (Button b : List.of(tabAll, tabNouvelle, tabEnTraitement, tabResolue)) {
            b.getStyleClass().remove("active");
        }
        if (!activated.getStyleClass().contains("active")) {
            activated.getStyleClass().add("active");
        }
        currentStatut = statut;
        reload();
    }

    private void applySearch() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.FRENCH);
        filtered.setPredicate(r -> {
            if (q.isEmpty()) return true;
            String nom   = r.getEtudiantNom() == null ? "" : r.getEtudiantNom().toLowerCase(Locale.FRENCH);
            String num   = r.getNumEtudiant() == null ? "" : r.getNumEtudiant().toLowerCase(Locale.FRENCH);
            String sujet = r.getSujet()       == null ? "" : r.getSujet().toLowerCase(Locale.FRENCH);
            return nom.contains(q) || num.contains(q) || sujet.contains(q);
        });
        updateCount();
    }

    private void updateCount() {
        int n = filtered.size();
        countLabel.setText(n + (n <= 1 ? " reclamation" : " reclamations"));
    }

    private void reload() {
        try {
            all.setAll(service.toutesReclamations(currentStatut));
            applySearch();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur chargement reclamations admin", e);
            new Alert(Alert.AlertType.ERROR, "Impossible de charger les reclamations.").showAndWait();
        }
    }

    private void setupColumns() {
        colEtudiant.setCellValueFactory(cd -> {
            Reclamation r = cd.getValue();
            String text = (r.getEtudiantNom() != null ? r.getEtudiantNom() : "?")
                + (r.getNumEtudiant() != null ? " (" + r.getNumEtudiant() + ")" : "");
            return new ReadOnlyObjectWrapper<>(text);
        });
        colSujet.setCellValueFactory(new PropertyValueFactory<>("sujet"));

        colContenu.setCellValueFactory(new PropertyValueFactory<>("contenu"));
        colContenu.setCellFactory(c -> new TableCell<>() {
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
                del.setTooltip(new Tooltip("Supprimer la reclamation"));
                box.setAlignment(Pos.CENTER_LEFT);
            }
            @Override protected void updateItem(Reclamation r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) { setGraphic(null); return; }
                view.setOnAction(e -> openDetails(r));
                chg.setOnAction(e -> openChangeStatut(r));
                del.setOnAction(e -> handleDelete(r));
                setGraphic(box);
            }
        });
    }

    private void handleDelete(Reclamation r) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer definitivement la reclamation #" + r.getId() + " de "
            + (r.getEtudiantNom() != null ? r.getEtudiantNom() : "?")
            + " ?\n\nCette action est irreversible.",
            javafx.scene.control.ButtonType.YES,
            javafx.scene.control.ButtonType.NO);
        confirm.setHeaderText("Confirmation de suppression");
        confirm.setTitle("Supprimer la reclamation");

        confirm.showAndWait().filter(b -> b == javafx.scene.control.ButtonType.YES).ifPresent(b -> {
            try {
                if (service.deleteAsAdmin(r.getId())) {
                    reload();
                } else {
                    new Alert(Alert.AlertType.WARNING, "La reclamation n'a pas pu etre supprimee.").showAndWait();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Suppression admin de la reclamation impossible", e);
                new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
            }
        });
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

    private void openChangeStatut(Reclamation r) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/change_statut_dialog.fxml"));
            Parent root = loader.load();
            ChangeStatutDialogController ctl = loader.getController();
            List<ChangeStatutDialogController.StatutOption> options = List.of(
                new ChangeStatutDialogController.StatutOption(StatutReclamation.NOUVELLE.name(),      StatutReclamation.NOUVELLE.label()),
                new ChangeStatutDialogController.StatutOption(StatutReclamation.EN_TRAITEMENT.name(), StatutReclamation.EN_TRAITEMENT.label()),
                new ChangeStatutDialogController.StatutOption(StatutReclamation.RESOLUE.name(),       StatutReclamation.RESOLUE.label()),
                new ChangeStatutDialogController.StatutOption(StatutReclamation.CLOTUREE.name(),      StatutReclamation.CLOTUREE.label())
            );
            ctl.prepare("Reclamation #" + r.getId(), r.getStatut().label(), options, r.getStatut().name());
            openModal(root, "Changer le statut");

            if (ctl.isSubmitted()) {
                StatutReclamation nouveau = StatutReclamation.valueOf(ctl.getSelectedOption().name());
                int adminId = SessionManager.get().asAdmin().getId();
                boolean ok = service.changeStatut(r.getId(), nouveau, adminId, ctl.getCommentaire());
                if (ok) reload();
                else    new Alert(Alert.AlertType.WARNING, "Mise a jour impossible.").showAndWait();
            }
        } catch (IOException | SQLException e) {
            LOGGER.log(Level.SEVERE, "Changement statut reclamation impossible", e);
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
