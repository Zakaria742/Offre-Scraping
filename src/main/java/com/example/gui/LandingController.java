package com.example.gui;

import com.example.ScrapeRunner;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;

public class LandingController {

    @FXML private Button rescrapeButton;
    @FXML private ProgressIndicator scrapeProgress;
    @FXML private Label scrapeStatus;

    @FXML
    private void onSearch() {
        SceneManager.showSearch();
    }

    @FXML
    private void onCharts() {
        SceneManager.showCharts();
    }

    @FXML
    private void onRescrape() {
        if (ScrapeRunner.isRunning()) {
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

    private void startScrape() {
        rescrapeButton.setDisable(true);
        scrapeProgress.setVisible(true);
        scrapeProgress.setManaged(true);
        scrapeStatus.setText("Scraping en cours, veuillez patienter...");

        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                return ScrapeRunner.runAll();
            }
        };

        task.setOnSucceeded(event -> {
            finishScrape();
            int inserted = task.getValue();
            scrapeStatus.setText(inserted == 0
                    ? "Aucune nouvelle offre : les données sont déjà à jour."
                    : inserted + " nouvelle(s) offre(s) ajoutée(s).");
            showResult(inserted);
        });

        task.setOnFailed(event -> {
            finishScrape();
            scrapeStatus.setText("Le scraping a échoué.");
            SceneManager.showError("Le scraping a échoué. Vérifiez votre connexion puis réessayez.",
                    task.getException());
        });

        Thread thread = new Thread(task, "scrape-task");
        thread.setDaemon(true);
        thread.start();
    }

    private void finishScrape() {
        rescrapeButton.setDisable(false);
        scrapeProgress.setVisible(false);
        scrapeProgress.setManaged(false);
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

    private void initOwner(Alert alert) {
        if (rescrapeButton != null && rescrapeButton.getScene() != null) {
            alert.initOwner(rescrapeButton.getScene().getWindow());
        }
    }
}
