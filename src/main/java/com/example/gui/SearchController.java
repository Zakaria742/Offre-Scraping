package com.example.gui;

import java.awt.Desktop;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.Job;
import com.example.db.CategoryRules;
import com.example.db.JobRepository;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.concurrent.WorkerStateEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;

public class SearchController {

    private static final Logger LOG = LoggerFactory.getLogger(SearchController.class);
    private static final String ALL = "Toutes";

    private final JobRepository repository = new JobRepository();

    @FXML private ComboBox<String> categorieBox;
    @FXML private ComboBox<String> villeBox;
    @FXML private ComboBox<String> contratBox;
    @FXML private ComboBox<String> niveauBox;
    @FXML private TextField entrepriseField;
    @FXML private TextField keywordField;
    @FXML private TableView<Job> resultsTable;
    @FXML private TableColumn<Job, String> titleCol;
    @FXML private TableColumn<Job, String> companyCol;
    @FXML private TableColumn<Job, String> cityCol;
    @FXML private TableColumn<Job, String> contractCol;
    @FXML private TableColumn<Job, String> categoryCol;
    @FXML private TableColumn<Job, String> linkCol;
    @FXML private ProgressIndicator loading;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        titleCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(safe(cell.getValue().getTitle())));
        companyCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(safe(cell.getValue().getPublisher())));
        cityCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(safe(cell.getValue().getEmplacement())));
        contractCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(safe(cell.getValue().getTypeContrat())));
        categoryCol.setCellValueFactory(cell -> {
            Job job = cell.getValue();
            return new ReadOnlyStringWrapper(
                    CategoryRules.displayCategory(job.getCategorie(), job.getPredictedCategorie()));
        });
        categoryCol.setCellFactory(column -> new TableCell<>() {
            private final Label badge = new Label();

            {
                badge.getStyleClass().add("category-badge");
                badge.setMaxWidth(Region.USE_PREF_SIZE);
            }

            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null || value.isBlank()) {
                    setGraphic(null);
                    setText(null);
                } else if (value.endsWith(" (prédite)")) {
                    badge.setText(value);
                    setGraphic(badge);
                    setText(null);
                } else {
                    setGraphic(null);
                    setText(value);
                }
            }
        });

        linkCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(safe(cell.getValue().getOriginalLink())));
        linkCol.setCellFactory(column -> new TableCell<>() {
            private final Hyperlink hyperlink = new Hyperlink("Ouvrir");

            {
                hyperlink.setOnAction(event -> openLink(getItem()));
            }

            @Override
            protected void updateItem(String url, boolean empty) {
                super.updateItem(url, empty);
                if (empty || url == null || url.isBlank()) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(hyperlink);
                    setText(null);
                }
            }
        });

        resultsTable.setPlaceholder(new Label("Aucune offre ne correspond à ces critères."));
        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        loadFilterOptions();
        runSearch();
    }

    @FXML
    private void onSearch() {
        runSearch();
    }

    @FXML
    private void onReset() {
        categorieBox.getSelectionModel().selectFirst();
        villeBox.getSelectionModel().selectFirst();
        contratBox.getSelectionModel().selectFirst();
        niveauBox.getSelectionModel().selectFirst();
        entrepriseField.clear();
        keywordField.clear();
        statusLabel.setText("");
        runSearch();
    }

    @FXML
    private void onBack() {
        SceneManager.showLanding();
    }

    private void loadFilterOptions() {
        Task<FilterOptions> task = new Task<>() {
            @Override
            protected FilterOptions call() {
                Set<String> categories = new LinkedHashSet<>();
                categories.addAll(repository.findDistinctValues("categorie"));
                categories.addAll(repository.findDistinctValues("predicted_categorie"));
                return new FilterOptions(
                        new ArrayList<>(categories),
                        repository.findDistinctValues("emplacement"),
                        repository.findDistinctValues("type_contrat"),
                        repository.findDistinctValues("niveau_etude"));
            }
        };
        task.setOnSucceeded(event -> {
            FilterOptions options = task.getValue();
            populate(categorieBox, options.categories());
            populate(villeBox, options.locations());
            populate(contratBox, options.contracts());
            populate(niveauBox, options.educationLevels());
            LOG.info("Loaded filters: {} categories, {} locations, {} contracts, {} education levels",
                    options.categories().size(), options.locations().size(),
                    options.contracts().size(), options.educationLevels().size());
        });
        startTask(task);
    }

    private void runSearch() {
        Map<String, String> filters = new LinkedHashMap<>();
        putIfSelected(filters, "categorie", categorieBox);
        putIfSelected(filters, "emplacement", villeBox);
        putIfSelected(filters, "type_contrat", contratBox);
        putIfSelected(filters, "niveau_etude", niveauBox);
        putIfNotBlank(filters, "publisher", entrepriseField.getText());
        putIfNotBlank(filters, "q", keywordField.getText());

        LOG.info("Search filters: {}", filters);
        Task<List<Job>> task = new Task<>() {
            @Override
            protected List<Job> call() {
                return repository.findByFilters(filters);
            }
        };
        task.setOnSucceeded(event -> {
            List<Job> jobs = task.getValue();
            resultsTable.getItems().setAll(jobs);
            statusLabel.setText(jobs.size() + " offre(s) trouvée(s).");
            LOG.info("Search returned {} row(s)", jobs.size());
        });
        startTask(task);
    }

    private void startTask(Task<?> task) {
        setLoading(true);
        task.addEventHandler(WorkerStateEvent.WORKER_STATE_SUCCEEDED, event -> setLoading(false));
        task.addEventHandler(WorkerStateEvent.WORKER_STATE_FAILED, event -> {
            setLoading(false);
            SceneManager.showError("La requête a échoué.", task.getException());
        });
        Thread thread = new Thread(task, "db-task");
        thread.setDaemon(true);
        thread.start();
    }

    private void setLoading(boolean active) {
        loading.setVisible(active);
        loading.setManaged(active);
    }

    private static void populate(ComboBox<String> box, List<String> values) {
        box.getItems().setAll(ALL);
        box.getItems().addAll(values);
        box.getSelectionModel().selectFirst();
    }

    private static void putIfSelected(Map<String, String> filters, String key, ComboBox<String> box) {
        String value = box.getSelectionModel().getSelectedItem();
        if (value != null && !ALL.equals(value)) {
            filters.put(key, value);
        }
    }

    private static void putIfNotBlank(Map<String, String> filters, String key, String value) {
        if (value != null && !value.isBlank()) {
            filters.put(key, value.trim());
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private static void openLink(String url) {
        if (url == null || url.isBlank()) {
            return;
        }
        try {
            Desktop.getDesktop().browse(URI.create(url.trim()));
        } catch (Exception e) {
            SceneManager.showError("Impossible d'ouvrir le lien.", e);
        }
    }

    private record FilterOptions(List<String> categories, List<String> locations,
            List<String> contracts, List<String> educationLevels) {
    }
}
