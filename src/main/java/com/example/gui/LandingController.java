package com.example.gui;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import com.example.ScrapeRunner;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.util.Duration;

public class LandingController {

    @FXML private Button rescrapeButton;
    @FXML private Button stopButton;
    @FXML private ProgressIndicator scrapeProgress;
    @FXML private Label scrapeStatus;

    private final AtomicBoolean cancelRequested = new AtomicBoolean(false);
    private final AtomicBoolean runFinished = new AtomicBoolean(false);
    private final AtomicInteger lastInserted = new AtomicInteger(0);
    private final AtomicReference<Throwable> lastFailure = new AtomicReference<>();
    private volatile Thread scrapeThread;
    private Task<Integer> scrapeTask;

    @FXML
    private void onSearch() {
        SceneManager.showSearch();
    }

    @FXML
    private void onCharts() {
        SceneManager.showCharts();
    }

    @FXML
    private void onCvMatch() {
        SceneManager.showCvMatch();
    }

    @FXML
    private void onRescrape() {
        if (ScrapeRunner.isRunning() || scrapeTask != null) {
            scrapeStatus.setText("Un scraping est déjà en cours.");
            return;
        }

        ButtonType continueButton = new ButtonType("Continuer", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Actualiser les données");
        confirm.setHeaderText("Relancer le scraping ?");
        confirm.setContentText("Ceci va relancer le scraping des portails d'offres d'emploi "
                + "(marocannonces.com et jobportal.ma). Cela peut prendre plusieurs minutes. Continuer ?");
        confirm.getButtonTypes().setAll(continueButton, cancelButton);
        initOwner(confirm);

        if (confirm.showAndWait().orElse(cancelButton) != continueButton) {
            return;
        }

        startScrape();
    }

    @FXML
    private void onStop() {
        if (scrapeTask == null || runFinished.get() || cancelRequested.get()) {
            return;
        }
        cancelRequested.set(true);
        stopButton.setDisable(true);
        scrapeStatus.setText("Arrêt en cours, dès que possible...");
        scrapeTask.cancel();
    }

    private void startScrape() {
        cancelRequested.set(false);
        runFinished.set(false);
        lastInserted.set(0);
        lastFailure.set(null);

        rescrapeButton.setDisable(true);
        stopButton.setVisible(true);
        stopButton.setManaged(true);
        stopButton.setDisable(false);
        scrapeProgress.setVisible(true);
        scrapeProgress.setManaged(true);
        scrapeStatus.setText("Scraping en cours, veuillez patienter...");

        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                try {
                    int inserted = ScrapeRunner.runAll(
                            () -> cancelRequested.get() || isCancelled());
                    lastInserted.set(inserted);
                    return inserted;
                } catch (Throwable t) {
                    lastFailure.set(t);
                    if (t instanceof Exception e) {
                        throw e;
                    }
                    throw new RuntimeException(t);
                } finally {
                    Platform.runLater(LandingController.this::finalizeRun);
                }
            }
        };

        task.setOnCancelled(event -> waitForWorkerToStop());

        scrapeTask = task;
        Thread thread = new Thread(task, "scrape-task");
        scrapeThread = thread;
        thread.setDaemon(true);
        thread.start();
    }

    private void waitForWorkerToStop() {
        if (runFinished.get()) {
            return;
        }
        Thread thread = scrapeThread;
        if (thread == null || !thread.isAlive()) {
            finalizeRun();
            return;
        }
        scrapeStatus.setText("Arrêt en cours, dès que possible...");
        PauseTransition pause = new PauseTransition(Duration.millis(200));
        pause.setOnFinished(event -> waitForWorkerToStop());
        pause.play();
    }

    private void finalizeRun() {
        if (!runFinished.compareAndSet(false, true)) {
            return;
        }
        scrapeTask = null;
        scrapeThread = null;
        rescrapeButton.setDisable(false);
        scrapeProgress.setVisible(false);
        scrapeProgress.setManaged(false);
        stopButton.setVisible(false);
        stopButton.setManaged(false);
        stopButton.setDisable(false);

        int inserted = lastInserted.get();
        if (cancelRequested.get()) {
            scrapeStatus.setText(inserted == 0
                    ? "Scraping interrompu avant l'ajout de nouvelles offres."
                    : "Scraping interrompu — " + inserted + " nouvelle(s) offre(s) ajoutée(s).");
            showCancelled(inserted);
        } else if (lastFailure.get() != null) {
            scrapeStatus.setText("Le scraping a échoué.");
            SceneManager.showError("Le scraping a échoué. Vérifiez votre connexion puis réessayez.",
                    lastFailure.get());
        } else {
            scrapeStatus.setText(inserted == 0
                    ? "Aucune nouvelle offre : les données sont déjà à jour."
                    : inserted + " nouvelle(s) offre(s) ajoutée(s).");
            showResult(inserted);
        }
    }

    private void showResult(int inserted) {
        Alert done = new Alert(Alert.AlertType.INFORMATION);
        done.setTitle("Scraping terminé");
        done.setHeaderText(null);
        done.setContentText(inserted == 0
                ? "Aucune nouvelle offre : les données sont déjà à jour."
                : inserted + " nouvelle(s) offre(s) ajoutée(s).");
        initOwner(done);
        done.showAndWait();
    }

    private void showCancelled(int inserted) {
        Alert stopped = new Alert(Alert.AlertType.INFORMATION);
        stopped.setTitle("Scraping interrompu");
        stopped.setHeaderText(null);
        stopped.setContentText(inserted == 0
                ? "Le scraping a été interrompu avant l'ajout de nouvelles offres."
                : "Le scraping a été interrompu après l'ajout de " + inserted + " nouvelle(s) offre(s).");
        initOwner(stopped);
        stopped.showAndWait();
    }

    private void initOwner(Alert alert) {
        if (rescrapeButton != null && rescrapeButton.getScene() != null) {
            alert.initOwner(rescrapeButton.getScene().getWindow());
        }
    }
}
