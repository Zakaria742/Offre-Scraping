package com.offre_scraping.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.offre_scraping.Job;
import com.offre_scraping.db.CategoryRules;
import com.offre_scraping.db.JobRepository;

import javafx.concurrent.Task;
import javafx.concurrent.WorkerStateEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.Axis;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.text.Font;

public class ChartsController {

    private static final Logger LOG = LoggerFactory.getLogger(ChartsController.class);
    private static final int MAX_BARS = 15;

    private final JobRepository repository = new JobRepository();

    @FXML private BarChart<String, Number> categoryChart;
    @FXML private BarChart<String, Number> contractChart;
    @FXML private Label missingRateLabel;
    @FXML private ProgressIndicator loading;

    @FXML
    public void initialize() {
        configureAxes();
        loadData();
    }

    /**
     * Category names are long ("Commercial/Technico-Commercial", 48 chars) and there are
     * up to 15 bars per chart. Vertical labels keep them from overlapping horizontally;
     * a 10px tick font keeps them compact.
     */
    private void configureAxes() {
        configureXAxis(categoryChart);
        configureXAxis(contractChart);
    }

    private static void configureXAxis(BarChart<String, Number> chart) {
        Axis<String> xAxis = chart.getXAxis();
        xAxis.setTickLabelRotation(-90);
        xAxis.setTickLabelFont(Font.font(10));
        // With the default animation on, JavaFX leaves the rotated CategoryAxis tick
        // labels stacked at the first tick; disabling it lays them out per category.
        chart.setAnimated(false);
    }

    @FXML
    private void onBack() {
        SceneManager.showLanding();
    }

    private void loadData() {
        Task<ChartData> task = new Task<>() {
            @Override
            protected ChartData call() {
                Map<String, Integer> byCategory = new HashMap<>();
                for (Job job : repository.findAll()) {
                    String category = CategoryRules.effectiveCategory(
                            job.getCategorie(), "Nothing");//job.getPredictedCategorie());
                    byCategory.merge(category, 1, Integer::sum);
                }
                Map<String, Integer> byContract = repository.countGroupBy("type_contrat");
                double rate = repository.missingOrInvalidCategoryRate();
                return new ChartData(byCategory, byContract, rate);
            }
        };
        task.setOnSucceeded(event -> applyData(task.getValue()));
        startTask(task);
    }

    private void applyData(ChartData data) {
        categoryChart.getData().setAll(series(data.byCategory()));
        contractChart.getData().setAll(series(data.byContract()));
        missingRateLabel.setText(String.format(
                "%.1f%% des offres avaient une catégorie manquante ou invalide avant classification.",
                data.missingOrInvalidRate() * 100));
        LOG.info("Charts loaded: {} categories, {} contracts, missing/invalid rate={}",
                data.byCategory().size(), data.byContract().size(), data.missingOrInvalidRate());
    }

    private static XYChart.Series<String, Number> series(Map<String, Integer> counts) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort(Map.Entry.<String, Integer>comparingByValue().reversed());

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        entries.stream()
                .limit(MAX_BARS)
                .forEach(entry -> series.getData().add(
                        new XYChart.Data<>(entry.getKey(), entry.getValue())));
        return series;
    }

    private void startTask(Task<?> task) {
        setLoading(true);
        task.addEventHandler(WorkerStateEvent.WORKER_STATE_SUCCEEDED, event -> setLoading(false));
        task.addEventHandler(WorkerStateEvent.WORKER_STATE_FAILED, event -> {
            setLoading(false);
            SceneManager.showError("Impossible de charger les statistiques.", task.getException());
        });
        Thread thread = new Thread(task, "db-task");
        thread.setDaemon(true);
        thread.start();
    }

    private void setLoading(boolean active) {
        loading.setVisible(active);
        loading.setManaged(active);
    }

    private record ChartData(Map<String, Integer> byCategory, Map<String, Integer> byContract,
            double missingOrInvalidRate) {
    }
}
