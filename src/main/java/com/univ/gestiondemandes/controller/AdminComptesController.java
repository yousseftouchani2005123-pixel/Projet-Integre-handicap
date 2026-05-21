package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.dao.UtilisateurDAO;
import com.univ.gestiondemandes.model.dao.UtilisateurDAOImpl;
import com.univ.gestiondemandes.model.entities.Administrateur;
import com.univ.gestiondemandes.model.entities.Etudiant;
import com.univ.gestiondemandes.model.entities.Utilisateur;
import com.univ.gestiondemandes.model.enums.TypeUser;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdminComptesController {

    private static final Logger LOGGER = Logger.getLogger(AdminComptesController.class.getName());

    @FXML private TableView<Utilisateur> table;
    @FXML private TableColumn<Utilisateur, Number> colId;
    @FXML private TableColumn<Utilisateur, String> colNom;
    @FXML private TableColumn<Utilisateur, String> colEmail;
    @FXML private TableColumn<Utilisateur, String> colLogin;
    @FXML private TableColumn<Utilisateur, String> colRole;
    @FXML private TableColumn<Utilisateur, String> colInfo;
    @FXML private TableColumn<Utilisateur, Boolean> colActif;
    @FXML private TableColumn<Utilisateur, Utilisateur> colActions;

    @FXML private TextField searchField;
    @FXML private Button    tabAll;
    @FXML private Button    tabAdmins;
    @FXML private Button    tabEtudiants;
    @FXML private Button    tabPending;
    @FXML private Label     countLabel;

    private final UtilisateurDAO dao = new UtilisateurDAOImpl();
    private final ObservableList<Utilisateur> all      = FXCollections.observableArrayList();
    private final FilteredList<Utilisateur>   filtered = new FilteredList<>(all, u -> true);

    private int currentTab = 0;

    @FXML
    private void initialize() {
        setupColumns();
        searchField.textProperty().addListener((o, a, b) -> applyFilters());
        table.setItems(filtered);
        reload();
    }

    @FXML private void handleTabAll()       { selectTab(tabAll,       0); }
    @FXML private void handleTabAdmins()    { selectTab(tabAdmins,    1); }
    @FXML private void handleTabEtudiants() { selectTab(tabEtudiants, 2); }
    @FXML private void handleTabPending()   { selectTab(tabPending,   3); }

    private void selectTab(Button activated, int tabIndex) {
        for (Button b : List.of(tabAll, tabAdmins, tabEtudiants, tabPending)) {
            b.getStyleClass().remove("active");
        }
        if (!activated.getStyleClass().contains("active")) {
            activated.getStyleClass().add("active");
        }
        currentTab = tabIndex;
        applyFilters();
    }

    private void applyFilters() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.FRENCH);
        filtered.setPredicate(u -> {

            switch (currentTab) {
                case 1: if (u.getTypeUser() != TypeUser.ADMINISTRATEUR) return false; break;
                case 2: if (u.getTypeUser() != TypeUser.ETUDIANT)       return false; break;
                case 3: if (u.isActif())                                return false; break;
                default:  break;
            }

            if (q.isEmpty()) return true;
            String nom   = lower(u.getNom());
            String email = lower(u.getEmail());
            String login = lower(u.getLogin());
            String num   = u instanceof Etudiant et ? lower(et.getNumEtudiant()) : "";
            return nom.contains(q) || email.contains(q) || login.contains(q) || num.contains(q);
        });
        int n = filtered.size();
        countLabel.setText(n + (n <= 1 ? " compte" : " comptes"));
    }

    private static String lower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.FRENCH);
    }

    private void reload() {
        try {
            all.setAll(dao.findAll());
            applyFilters();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur chargement comptes", e);
            new Alert(Alert.AlertType.ERROR, "Impossible de charger les comptes.").showAndWait();
        }
    }

    private void setupColumns() {
        colId.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getId()));
        colNom.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getNom()));
        colEmail.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getEmail()));
        colLogin.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getLogin()));

        colRole.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getTypeUser().name()));
        colRole.setCellFactory(c -> new TableCell<>() {
            private final Label badge = new Label();
            @Override protected void updateItem(String role, boolean empty) {
                super.updateItem(role, empty);
                if (empty || role == null) { setGraphic(null); setText(null); return; }
                if ("ADMINISTRATEUR".equals(role)) {
                    badge.getStyleClass().setAll("badge", "nouvelle");
                    badge.setText("Admin");
                } else {
                    badge.getStyleClass().setAll("badge", "cloturee");
                    badge.setText("Etudiant");
                }
                setGraphic(badge); setText(null);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        colInfo.setCellValueFactory(cd -> {
            Utilisateur u = cd.getValue();
            if (u instanceof Etudiant e) {
                return new ReadOnlyObjectWrapper<>(e.getNumEtudiant() + " — " + e.getTypeHandicap());
            }
            if (u instanceof Administrateur a) {
                return new ReadOnlyObjectWrapper<>(a.getPoste());
            }
            return new ReadOnlyObjectWrapper<>("-");
        });

        colActif.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().isActif()));
        colActif.setCellFactory(c -> new TableCell<>() {
            private final Label badge = new Label();
            @Override protected void updateItem(Boolean actif, boolean empty) {
                super.updateItem(actif, empty);
                if (empty || actif == null) { setGraphic(null); setText(null); return; }
                if (actif) {
                    badge.getStyleClass().setAll("badge", "validee");
                    badge.setText("Actif");
                } else {
                    badge.getStyleClass().setAll("badge", "attente");
                    badge.setText("En attente");
                }
                setGraphic(badge); setText(null);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        colActions.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue()));
        colActions.setCellFactory(c -> new TableCell<>() {
            private final Button view = new Button();
            private final Button validate = new Button();
            private final Button edit = new Button();
            private final Button del = new Button();
            private final HBox box = new HBox(4, view, validate, edit, del);
            {
                view.setGraphic(new FontIcon("mdi2e-eye-outline"));
                validate.setGraphic(new FontIcon("mdi2c-check-circle-outline"));
                edit.setGraphic(new FontIcon("mdi2p-pencil-outline"));
                del.setGraphic(new FontIcon("mdi2t-trash-can-outline"));
                view.getStyleClass().add("btn-icon");
                validate.getStyleClass().add("btn-icon");
                edit.getStyleClass().add("btn-icon");
                del.getStyleClass().addAll("btn-icon", "btn-icon-danger");
                view.setTooltip(new Tooltip("Voir details"));
                validate.setTooltip(new Tooltip("Valider / Desactiver"));
                edit.setTooltip(new Tooltip("Modifier"));
                del.setTooltip(new Tooltip("Supprimer"));
                box.setAlignment(Pos.CENTER_LEFT);
            }
            @Override protected void updateItem(Utilisateur u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) { setGraphic(null); return; }
                view.setOnAction(e -> openDetails(u));
                validate.setOnAction(e -> handleToggleActif(u));
                edit.setOnAction(e -> openEdit(u));
                del.setOnAction(e -> handleDelete(u));

                boolean isSelf = SessionManager.get().currentUser() != null
                              && SessionManager.get().currentUser().getId() == u.getId();
                del.setDisable(isSelf);
                validate.setDisable(isSelf);
                setGraphic(box);
            }
        });
    }

    @FXML
    private void handleCreate() {
        openForm(null);
    }

    private void openEdit(Utilisateur u) {
        openForm(u);
    }

    private void openForm(Utilisateur toEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/compte_form.fxml"));
            Parent root = loader.load();
            CompteFormController ctl = loader.getController();
            ctl.prepare(toEdit);
            openModal(root, toEdit == null ? "Creer un compte" : "Modifier le compte");
            if (ctl.isSubmitted()) reload();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Ouverture formulaire compte impossible", e);
            new Alert(Alert.AlertType.ERROR, "Impossible d'ouvrir le formulaire.").showAndWait();
        }
    }

    private void openDetails(Utilisateur u) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/details_compte.fxml"));
            Parent root = loader.load();
            DetailsCompteController ctl = loader.getController();
            ctl.prepare(u);
            openModal(root, "Details du compte #" + u.getId());
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Ouverture details compte impossible", e);
        }
    }

    private void handleToggleActif(Utilisateur u) {
        boolean newState = !u.isActif();
        String action = newState ? "valider" : "desactiver";
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Voulez-vous vraiment " + action + " le compte de " + u.getNom() + " ?",
            ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirmation");
        confirm.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            try {
                if (dao.setActif(u.getId(), newState)) reload();
                else new Alert(Alert.AlertType.WARNING, "Operation impossible.").showAndWait();
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Toggle actif impossible", e);
                new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
            }
        });
    }

    private void handleDelete(Utilisateur u) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer definitivement le compte de " + u.getNom() + " ?\n\n"
            + "Cette action est irreversible. Toutes les demandes et reclamations associees "
            + "seront aussi supprimees (cascade).",
            ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirmation de suppression");
        confirm.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            try {
                if (dao.delete(u.getId())) reload();
                else new Alert(Alert.AlertType.WARNING, "Le compte n'a pas pu etre supprime.").showAndWait();
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Suppression compte impossible", e);
                new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
            }
        });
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
