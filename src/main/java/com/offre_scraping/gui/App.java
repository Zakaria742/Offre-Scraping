package com.offre_scraping.gui;

import java.sql.Connection;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.offre_scraping.db.Database;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * GUI entry point.
 *
 * <p>Run this to browse existing data — it does not scrape:</p>
 * <pre>mvn javafx:run</pre>
 *
 * <p>It only opens a database connection and shows the Landing screen. It never
 * imports or calls a scraper and never writes rows to the jobs table.</p>
 */
public class App extends Application {

    private static final Logger LOG = LoggerFactory.getLogger(App.class);

    @Override
    public void start(Stage stage) {
        openDatabase();
        SceneManager.init(stage);
        SceneManager.showLanding();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void openDatabase() {
        try (Connection connection = Database.getConnection()) {
            LOG.info("GUI opened the database for read-only browsing.");
        } catch (SQLException e) {
            LOG.error("Could not open the database for the GUI.", e);
            SceneManager.showError("Impossible d'ouvrir la base de données.", e);
        }
    }
}
