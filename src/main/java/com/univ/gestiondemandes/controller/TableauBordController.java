package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.dao.StatsDAO;
import com.univ.gestiondemandes.model.enums.StatutDemande;
import com.univ.gestiondemandes.model.enums.TypeDemande;
import com.univ.gestiondemandes.service.StatsService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TableauBordController {

    private static final Logger LOGGER = Logger.getLogger(TableauBordController.class.getName());
    private static final DateTimeFormatter MONTH_LABEL =
        DateTimeFormatter.ofPattern("MMM yy", Locale.FRENCH);

    @FXML private Label kpiTotal;
    @FXML private Label kpiEnAttente;
    @FXML private Label kpiValidees;
    @FXML private Label kpiRefusees;
    @FXML private Label kpiReclamations;

    @FXML private ComboBox<String> filterType;
    @FXML private DatePicker       filterFrom;
    @FXML private DatePicker       filterTo;

    @FXML private PieChart                       handicapChart;
    @FXML private BarChart<String, Number>       monthChart;
    @FXML private CategoryAxis                   monthXAxis;
    @FXML private NumberAxis                     monthYAxis;

    private final StatsService service = new StatsService();

    @FXML
    private void initialize() {
        setupFilters();
        refresh();
    }

    private void setupFilters() {
        ObservableList<String> types = FXCollections.observableArrayList();
        types.add(null);
        types.addAll(TypeDemande.ALL);
        filterType.setItems(types);
        filterType.setConverter(new StringConverter<>() {
            @Override public String toString(String s) { return s == null ? "Tous types" : s; }
            @Override public String fromString(String s) { return s; }
        });
        filterType.getSelectionModel().selectFirst();

        filterType.valueProperty().addListener((o, a, b) -> refresh());
        filterFrom.valueProperty().addListener((o, a, b) -> refresh());
        filterTo.valueProperty().addListener((o, a, b) -> refresh());
    }

    @FXML
    private void handleReset() {
        filterType.getSelectionModel().selectFirst();
        filterFrom.setValue(null);
        filterTo.setValue(null);

    }

    private void refresh() {
        LocalDate from = filterFrom.getValue();
        LocalDate to   = filterTo.getValue();
        String type    = filterType.getValue();
        try {
            int total = service.total(from, to, type);
            List<StatsDAO.StatutCount> parStatut = service.parStatut(from, to, type);
            int recAct = service.reclamationsActives();

            kpiTotal.setText(String.valueOf(total));

            int enCours = findCount(parStatut, StatutDemande.EN_ATTENTE)
                        + findCount(parStatut, StatutDemande.EN_COURS);
            kpiEnAttente.setText(String.valueOf(enCours));
            kpiValidees.setText(String.valueOf(findCount(parStatut, StatutDemande.VALIDEE)));
            kpiRefusees.setText(String.valueOf(findCount(parStatut, StatutDemande.REJETEE)));
            kpiReclamations.setText(String.valueOf(recAct));

            updatePieChart(service.parHandicap(from, to, type));
            updateBarChart(service.parMois(from, to, type));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur chargement statistiques", e);
            new Alert(Alert.AlertType.ERROR, "Impossible de calculer les statistiques.").showAndWait();
        }
    }

    private static int findCount(List<StatsDAO.StatutCount> list, StatutDemande s) {
        return list.stream().filter(c -> c.statut() == s).mapToInt(StatsDAO.StatutCount::count).sum();
    }

    private void updatePieChart(List<StatsDAO.HandicapCount> data) {
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        for (StatsDAO.HandicapCount h : data) {
            pieData.add(new PieChart.Data(h.typeHandicap() + " (" + h.count() + ")", h.count()));
        }
        handicapChart.setData(pieData);
        handicapChart.setLabelsVisible(true);
        handicapChart.setLegendVisible(true);
        handicapChart.setLabelLineLength(12);
    }

    private void updateBarChart(List<StatsDAO.MonthCount> data) {
        monthChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Demandes");
        for (StatsDAO.MonthCount m : data) {
            String label = formatMonth(m.yyyymm());
            series.getData().add(new XYChart.Data<>(label, m.count()));
        }
        monthChart.getData().add(series);
    }

    private static String formatMonth(String yyyymm) {
        try {
            YearMonth ym = YearMonth.parse(yyyymm);
            return MONTH_LABEL.format(ym);
        } catch (Exception e) {
            return yyyymm;
        }
    }
}
