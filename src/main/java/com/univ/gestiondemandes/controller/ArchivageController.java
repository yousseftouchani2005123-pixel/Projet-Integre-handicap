package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.dao.DemandeFilter;
import com.univ.gestiondemandes.model.dao.HistoriqueStatutDAO;
import com.univ.gestiondemandes.model.dao.HistoriqueStatutDAOImpl;
import com.univ.gestiondemandes.model.entities.ChangementStatut;
import com.univ.gestiondemandes.model.entities.Demande;
import com.univ.gestiondemandes.model.enums.CibleHistorique;
import com.univ.gestiondemandes.model.enums.StatutDemande;
import com.univ.gestiondemandes.model.enums.TypeDemande;
import com.univ.gestiondemandes.service.DemandeService;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ArchivageController {

    private static final Logger LOGGER = Logger.getLogger(ArchivageController.class.getName());
    private static final DateTimeFormatter DATE_FMT     = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.FRENCH);
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.FRENCH);

    @FXML private TextField  searchField;
    @FXML private DatePicker filterFrom;
    @FXML private DatePicker filterTo;
    @FXML private ComboBox<String>        filterType;
    @FXML private ComboBox<StatutDemande> filterStatut;
    @FXML private Label      countLabel;

    @FXML private TableView<Demande>                  historiqueTable;
    @FXML private TableColumn<Demande, String>        colNumEtudiant;
    @FXML private TableColumn<Demande, String>        colNom;
    @FXML private TableColumn<Demande, String>        colType;
    @FXML private TableColumn<Demande, LocalDate>     colDateDemande;
    @FXML private TableColumn<Demande, LocalDateTime> colDateModif;
    @FXML private TableColumn<Demande, StatutDemande> colStatut;
    @FXML private TableColumn<Demande, String>        colAction;
    @FXML private TableColumn<Demande, Demande>       colActions;

    private final DemandeService        demandeService = new DemandeService();
    private final HistoriqueStatutDAO   historiqueDAO  = new HistoriqueStatutDAOImpl();

    private final ObservableList<Demande> data     = FXCollections.observableArrayList();
    private final FilteredList<Demande>   filtered = new FilteredList<>(data, d -> true);

    @FXML
    private void initialize() {
        setupColumns();
        setupFilters();
        historiqueTable.setItems(filtered);
        loadArchives();
    }

    private void setupFilters() {

        ObservableList<String> types = FXCollections.observableArrayList();
        types.add(null);
        types.addAll(TypeDemande.ALL);
        filterType.setItems(types);
        filterType.setConverter(new StringConverter<>() {
            @Override public String toString(String s)  { return s == null ? "Tous les types" : s; }
            @Override public String fromString(String s){ return s; }
        });
        filterType.getSelectionModel().selectFirst();

        ObservableList<StatutDemande> statuts = FXCollections.observableArrayList();
        statuts.add(null);
        statuts.add(StatutDemande.VALIDEE);
        statuts.add(StatutDemande.REJETEE);
        filterStatut.setItems(statuts);
        filterStatut.setConverter(new StringConverter<>() {
            @Override public String toString(StatutDemande s) { return s == null ? "Tous les statuts" : s.label(); }
            @Override public StatutDemande fromString(String s){ return null; }
        });
        filterStatut.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((o, a, b) -> applyFilters());
        filterFrom.valueProperty().addListener((o, a, b) -> applyFilters());
        filterTo.valueProperty().addListener((o, a, b) -> applyFilters());
        filterType.valueProperty().addListener((o, a, b) -> applyFilters());
        filterStatut.valueProperty().addListener((o, a, b) -> applyFilters());
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        filterFrom.setValue(null);
        filterTo.setValue(null);
        filterType.getSelectionModel().selectFirst();
        filterStatut.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleRefresh() {
        loadArchives();
    }

    private void applyFilters() {
        String text = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.FRENCH);
        LocalDate from = filterFrom.getValue();
        LocalDate to   = filterTo.getValue();
        String type    = filterType.getValue();
        StatutDemande statut = filterStatut.getValue();

        filtered.setPredicate(d -> {

            if (!text.isEmpty()) {
                String nom = d.getEtudiantNom() == null ? "" : d.getEtudiantNom().toLowerCase(Locale.FRENCH);
                String num = d.getNumEtudiant() == null ? "" : d.getNumEtudiant().toLowerCase(Locale.FRENCH);
                if (!nom.contains(text) && !num.contains(text)) return false;
            }

            if (from != null && d.getDateCreation() != null && d.getDateCreation().isBefore(from)) return false;
            if (to   != null && d.getDateCreation() != null && d.getDateCreation().isAfter(to))   return false;

            if (type != null && (d.getType() == null || !d.getType().equals(type))) return false;

            if (statut != null && d.getStatut() != statut) return false;
            return true;
        });

        int n = filtered.size();
        countLabel.setText(n + (n <= 1 ? " demande" : " demandes"));
    }

    private void loadArchives() {
        try {
            List<Demande> ds = new ArrayList<>();
            ds.addAll(demandeService.toutesDemandes(new DemandeFilter(StatutDemande.VALIDEE, null, null, null, null)));
            ds.addAll(demandeService.toutesDemandes(new DemandeFilter(StatutDemande.REJETEE, null, null, null, null)));

            for (Demande d : ds) {
                List<ChangementStatut> hist = historiqueDAO.findByCible(CibleHistorique.DEMANDE, d.getId());
                if (hist != null && !hist.isEmpty()) {

                    hist.sort(Comparator.comparing(ChangementStatut::getDateChangement,
                        Comparator.nullsLast(Comparator.reverseOrder())));
                    ChangementStatut last = hist.get(0);
                    d.setDateModification(last.getDateChangement());
                    d.setDerniereAction(buildActionLabel(last));
                }
            }

            ds.sort(Comparator.comparing(Demande::getDateCreation,
                Comparator.nullsLast(Comparator.reverseOrder())));
            data.setAll(ds);
            applyFilters();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur chargement archives", e);
            new Alert(Alert.AlertType.ERROR, "Impossible de charger les archives.").showAndWait();
        }
    }

    private static String buildActionLabel(ChangementStatut c) {
        StringBuilder sb = new StringBuilder();
        if (c.getNouveauStatut() != null) {
            switch (c.getNouveauStatut()) {
                case "VALIDEE": sb.append("Demande acceptee"); break;
                case "REJETEE": sb.append("Demande refusee"); break;
                case "EN_COURS": sb.append("Passee en cours"); break;
                default: sb.append("Statut: ").append(c.getNouveauStatut()); break;
            }
        }
        if (c.getCommentaire() != null && !c.getCommentaire().isBlank()) {
            sb.append(" — ").append(c.getCommentaire());
        }
        return sb.toString();
    }

    private void setupColumns() {
        colNumEtudiant.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(
            cd.getValue().getNumEtudiant() == null ? "?" : cd.getValue().getNumEtudiant()));

        colNom.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(
            cd.getValue().getEtudiantNom() == null ? "?" : cd.getValue().getEtudiantNom()));

        colType.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getType()));

        colDateDemande.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getDateCreation()));
        colDateDemande.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(LocalDate d, boolean empty) {
                super.updateItem(d, empty);
                setText((empty || d == null) ? null : DATE_FMT.format(d));
            }
        });

        colDateModif.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getDateModification()));
        colDateModif.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(LocalDateTime d, boolean empty) {
                super.updateItem(d, empty);
                setText((empty || d == null) ? "-" : DATETIME_FMT.format(d));
            }
        });

        colStatut.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getStatut()));
        colStatut.setCellFactory(c -> new TableCell<>() {
            private final Label badge = new Label();
            @Override protected void updateItem(StatutDemande s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); setText(null); return; }
                badge.getStyleClass().setAll("badge", s.cssClass());
                badge.setText(s.label());
                setGraphic(badge); setText(null);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        colAction.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(
            cd.getValue().getDerniereAction() == null ? "-" : cd.getValue().getDerniereAction()));
        colAction.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                if (empty || text == null) { setText(null); setTooltip(null); return; }
                setText(text.length() > 60 ? text.substring(0, 57) + "..." : text);
                setTooltip(new Tooltip(text));
            }
        });

        colActions.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue()));
        colActions.setCellFactory(c -> new TableCell<>() {
            private final Button view = new Button();
            private final Button dl   = new Button();
            private final Button del  = new Button();
            private final HBox box    = new HBox(6, view, dl, del);
            {
                view.setGraphic(new FontIcon("mdi2e-eye-outline"));
                dl.setGraphic(new FontIcon("mdi2d-download"));
                del.setGraphic(new FontIcon("mdi2t-trash-can-outline"));
                view.getStyleClass().add("btn-icon");
                dl.getStyleClass().add("btn-icon");
                del.getStyleClass().addAll("btn-icon", "btn-icon-danger");
                view.setTooltip(new Tooltip("Voir details"));
                dl.setTooltip(new Tooltip("Telecharger piece justificative"));
                del.setTooltip(new Tooltip("Supprimer de l'historique"));
                box.setAlignment(Pos.CENTER_LEFT);
            }
            @Override protected void updateItem(Demande d, boolean empty) {
                super.updateItem(d, empty);
                if (empty || d == null) { setGraphic(null); return; }
                view.setOnAction(e -> openDetailsDemande(d));
                dl.setOnAction(e -> downloadPiece(d));
                del.setOnAction(e -> handleDelete(d));
                dl.setDisable(d.getPiecesCount() <= 0);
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
        confirm.setTitle("Supprimer de l'historique");

        confirm.showAndWait().filter(b -> b == javafx.scene.control.ButtonType.YES).ifPresent(b -> {
            try {
                if (demandeService.deleteAsAdmin(d.getId())) {
                    loadArchives();
                } else {
                    new Alert(Alert.AlertType.WARNING, "La demande n'a pas pu etre supprimee.").showAndWait();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Suppression historique impossible", e);
                new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
            }
        });
    }

    private void openDetailsDemande(Demande d) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/details_demande.fxml"));
            Parent root = loader.load();
            DetailsDemandeController ctl = loader.getController();
            ctl.prepare(d);
            openModal(root, "Demande #" + d.getId());
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Ouverture details demande impossible", e);
        }
    }

    private void downloadPiece(Demande d) {
        new Alert(Alert.AlertType.INFORMATION,
            "Telechargement de piece a implementer (demande #" + d.getId() + ").").showAndWait();
    }

    private void openModal(Parent root, String title) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.initOwner(historiqueTable.getScene().getWindow());
        modal.setTitle(title);
        Scene scene = new Scene(root);
        URL css = getClass().getResource("/css/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        modal.setScene(scene);
        modal.setResizable(false);
        modal.showAndWait();
    }

    @FXML
    private void handleExport() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter l'historique en CSV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        fc.setInitialFileName("historique_"
            + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv");
        File target = fc.showSaveDialog(historiqueTable.getScene().getWindow());
        if (target == null) return;

        try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(
                Files.newOutputStream(target.toPath()), StandardCharsets.UTF_8))) {
            w.write('﻿');
            w.write("NumEtudiant;Nom;Type;DateDemande;DerniereModification;Statut;ActionEffectuee\n");
            for (Demande d : filtered) {
                w.write(csv(d.getNumEtudiant()) + ";"
                      + csv(d.getEtudiantNom()) + ";"
                      + csv(d.getType()) + ";"
                      + csv(d.getDateCreation() == null ? "" : d.getDateCreation().toString()) + ";"
                      + csv(d.getDateModification() == null ? "" : d.getDateModification().toString()) + ";"
                      + csv(d.getStatut() == null ? "" : d.getStatut().label()) + ";"
                      + csv(d.getDerniereAction() == null ? "" : d.getDerniereAction()) + "\n");
            }
            new Alert(Alert.AlertType.INFORMATION,
                "Export reussi : " + target.getAbsolutePath()).showAndWait();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Export CSV impossible", e);
            new Alert(Alert.AlertType.ERROR, "Echec export : " + e.getMessage()).showAndWait();
        }
    }

    private static String csv(String v) {
        if (v == null) return "";
        String escaped = v.replace("\"", "\"\"");
        if (escaped.contains(";") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
