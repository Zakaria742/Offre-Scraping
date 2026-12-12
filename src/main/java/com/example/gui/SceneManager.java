package com.example.gui;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.animation.FadeTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Owns the single window and swaps the application views. */
public final class SceneManager {

    private static final Logger LOG = LoggerFactory.getLogger(SceneManager.class);

    private static final String TITLE = "Offre-Scraping — Offres d'emploi au Maroc";
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final Duration FADE = Duration.millis(180);

    private static final String LANDING_VIEW = "/com/example/gui/LandingView.fxml";
    private static final String SEARCH_VIEW = "/com/example/gui/SearchView.fxml";
    private static final String CHARTS_VIEW = "/com/example/gui/ChartsView.fxml";
    private static final String CV_MATCH_VIEW = "/com/example/gui/CvMatchView.fxml";

    private static Stage stage;

    private SceneManager() {
    }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle(TITLE);
        stage.setWidth(WIDTH);
        stage.setHeight(HEIGHT);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
    }

    public static void showLanding() {
        show(LANDING_VIEW);
    }

    public static void showSearch() {
        show(SEARCH_VIEW);
    }

    public static void showCharts() {
        show(CHARTS_VIEW);
    }

    public static void showCvMatch() {
        show(CV_MATCH_VIEW);
    }

    public static void showError(String message, Throwable error) {
        LOG.error(message, error);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(message);
        alert.setContentText(error == null ? "Erreur inconnue." : String.valueOf(error.getMessage()));
        alert.showAndWait();
    }

    private static void show(String resource) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(resource));
            Parent root = loader.load();
            stage.setScene(new Scene(root, WIDTH, HEIGHT));
            root.setOpacity(0);
            FadeTransition fade = new FadeTransition(FADE, root);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();
            stage.show();
        } catch (IOException e) {
            LOG.error("Failed to load view: {}", resource, e);
            showError("Impossible de charger la vue.", e);
        }
    }
}
