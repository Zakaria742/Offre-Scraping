package com.example.gui;

import java.io.File;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.Job;
import com.example.cv.CvAnalyzer;
import com.example.cv.CvParseException;
import com.example.cv.CvParser;
import com.example.cv.CvProfile;
import com.example.cv.JobMatcher;
import com.example.cv.MatchedJob;
import com.example.db.CategoryRules;
import com.example.db.JobRepository;
import com.example.text.SkillExtractor;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;

public class CvMatchController {

    private static final Logger LOG = LoggerFactory.getLogger(CvMatchController.class);

    private final CvParser parser = new CvParser();
    private final SkillExtractor extractor = new SkillExtractor();
    private final CvAnalyzer analyzer = new CvAnalyzer(extractor);
    private final JobMatcher matcher = new JobMatcher(extractor);
    private final JobRepository repository = new JobRepository();

    @FXML private Button chooseCvButton;
    @FXML private ProgressIndicator loading;
    @FXML private Label statusLabel;
    @FXML private Label skillsLabel;
    @FXML private Label emptyLabel;
    @FXML private TableView<MatchedJob> resultsTable;
    @FXML private TableColumn<MatchedJob, String> titleCol;
    @FXML private TableColumn<MatchedJob, String> companyCol;
    @FXML private TableColumn<MatchedJob, String> cityCol;
    @FXML private TableColumn<MatchedJob, String> categoryCol;
    @FXML private TableColumn<MatchedJob, String> scoreCol;
    @FXML private TableColumn<MatchedJob, String> sharedCol;

    @FXML
    public void initialize() {
        titleCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(display(cell.getValue().job().getTitle())));
        companyCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(display(cell.getValue().job().getPublisher())));
        cityCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(display(cell.getValue().job().getEmplacement())));
        categoryCol.setCellValueFactory(cell -> {
            Job job = cell.getValue().job();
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

        scoreCol.setCellValueFactory(cell -> {
            int score = cell.getValue().score();
            return new ReadOnlyStringWrapper(score + (score == 1 ? " compétence" : " compétences"));
        });
        sharedCol.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(String.join(", ", cell.getValue().sharedSkills())));
        sharedCol.setCellFactory(column -> new TableCell<>() {
            private final Label label = new Label();

            {
                label.setWrapText(true);
                label.getStyleClass().add("body-text");
            }

            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null || value.isBlank()) {
                    setGraphic(null);
                    setText(null);
                    setTooltip(null);
                } else {
                    label.setText(value);
                    label.setTooltip(new Tooltip(value));
                    setGraphic(label);
                    setText(null);
                }
            }
        });

        resultsTable.setFixedCellSize(54);
        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        resultsTable.setPlaceholder(new Label("Importez un CV PDF pour voir les offres correspondantes."));
    }

    @FXML
    private void onChooseCv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir un CV PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CV PDF (*.pdf)", "*.pdf"));
        chooser.setInitialDirectory(initialDirectory());

        File file = chooser.showOpenDialog(chooseCvButton.getScene().getWindow());
        if (file != null) {
            analyzeCv(file);
        }
    }

    @FXML
    private void onBack() {
        SceneManager.showLanding();
    }

    /** Package-private so the UI can be exercised by a local harness without a file chooser. */
    void analyzeCv(File file) {
        setLoading(true, "Analyse du CV et comparaison avec les offres...");
        clearResults();

        Task<MatchResult> task = new Task<>() {
            @Override
            protected MatchResult call() throws Exception {
                String rawText = parser.extractText(file);
                CvProfile profile = analyzer.analyze(rawText);
                List<Job> jobs = repository.findAll();
                List<MatchedJob> matches = matcher.rank(profile, jobs);
                return new MatchResult(file.getName(), profile, jobs.size(), matches);
            }
        };

        task.setOnSucceeded(event -> {
            setLoading(false, "");
            render(task.getValue());
        });
        task.setOnFailed(event -> {
            setLoading(false, "");
            clearResults();
            Throwable error = task.getException();
            if (error instanceof CvParseException) {
                showCvError(error.getMessage());
            } else {
                SceneManager.showError("L'analyse du CV a échoué.", error);
            }
        });

        Thread thread = new Thread(task, "cv-match-task");
        thread.setDaemon(true);
        thread.start();
    }

    private void render(MatchResult result) {
        CvProfile profile = result.profile();
        if (profile.skills().isEmpty()) {
            skillsLabel.setText("Aucune compétence reconnue dans ce CV.");
            showEmpty("Aucune compétence reconnue dans ce CV, ou aucune offre correspondante.");
            statusLabel.setText("0 offre correspondante sur " + result.jobsAnalyzed() + " analysée(s).");
            LOG.info("CV '{}': no recognized skills among {} jobs", result.fileName(), result.jobsAnalyzed());
            return;
        }

        skillsLabel.setText("Compétences détectées : " + String.join(", ", profile.skills()));
        if (result.matches().isEmpty()) {
            showEmpty("Aucune offre ne correspond aux compétences détectées dans ce CV.");
            statusLabel.setText("0 offre correspondante sur " + result.jobsAnalyzed() + " analysée(s).");
        } else {
            hideEmpty();
            resultsTable.getItems().setAll(result.matches());
            statusLabel.setText(result.matches().size() + " offre(s) correspondante(s) sur "
                    + result.jobsAnalyzed() + " analysée(s).");
        }
        LOG.info("CV '{}': {} skills, {} matches among {} jobs",
                result.fileName(), profile.skills().size(), result.matches().size(), result.jobsAnalyzed());
    }

    private void setLoading(boolean active, String message) {
        chooseCvButton.setDisable(active);
        loading.setVisible(active);
        loading.setManaged(active);
        statusLabel.setText(message);
    }

    private void clearResults() {
        resultsTable.getItems().clear();
        skillsLabel.setText("");
        hideEmpty();
    }

    private void showEmpty(String message) {
        emptyLabel.setText(message);
        emptyLabel.setVisible(true);
        emptyLabel.setManaged(true);
        resultsTable.setPlaceholder(new Label(message));
    }

    private void hideEmpty() {
        emptyLabel.setVisible(false);
        emptyLabel.setManaged(false);
        resultsTable.setPlaceholder(new Label("Aucune offre correspondante."));
    }

    private void showCvError(String message) {
        statusLabel.setText(message);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("CV non lisible");
        alert.setHeaderText("Impossible d'analyser ce CV.");
        alert.setContentText(message);
        if (chooseCvButton.getScene() != null) {
            alert.initOwner(chooseCvButton.getScene().getWindow());
        }
        alert.showAndWait();
    }

    private static File initialDirectory() {
        File home = new File(System.getProperty("user.home", "."));
        return home.isDirectory() ? home : new File(".");
    }

    private static String display(String value) {
        String trimmed = value == null ? "" : value.trim();
        return trimmed.isEmpty() ? "—" : trimmed;
    }

    private record MatchResult(String fileName, CvProfile profile, int jobsAnalyzed,
            List<MatchedJob> matches) {
    }
}
