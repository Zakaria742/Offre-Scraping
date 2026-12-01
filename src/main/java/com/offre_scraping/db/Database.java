package com.offre_scraping.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.offre_scraping.Job;

/**
 * Minimal SQLite persistence: creates the schema and stores jobs.
 * The database file is {@code jobs.db} in the working directory.
 */
public final class Database {

    private static final String URL = "jdbc:sqlite:jobs.db";

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS jobs(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              original_link TEXT UNIQUE NOT NULL,
              title TEXT,
              emplacement TEXT,
              date_publication TEXT,
              exigences TEXT,
              niveau_etude TEXT,
              description TEXT,
              publisher TEXT,
              type_contrat TEXT,
              categorie TEXT,
              predicted_categorie TEXT,
              skills TEXT,
              experience_years INTEGER,
              salary TEXT,
              scraped_at TEXT
            )
            """;

    private static final String INSERT_SQL = """
            INSERT OR IGNORE INTO jobs
              (original_link, title, emplacement, date_publication, exigences, niveau_etude,
               description, publisher, type_contrat, categorie, scraped_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private Database() {
    }

    /** Creates the table and indexes if they do not exist. */
    public static void init() throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL);
                Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_jobs_categorie ON jobs(categorie)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_jobs_type_contrat ON jobs(type_contrat)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_jobs_emplacement ON jobs(emplacement)");
        }
    }

    /**
     * Inserts every job, skipping ones whose original link already exists.
     *
     * @return the number of newly inserted rows.
     */
    public static int saveAll(List<Job> jobs) throws SQLException {
        int inserted = 0;
        try (Connection connection = DriverManager.getConnection(URL);
                PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            for (Job job : jobs) {
                statement.setString(1, job.getOriginalLink());
                statement.setString(2, job.getTitle());
                statement.setString(3, job.getEmplacement());
                statement.setString(4, job.getDatePublication());
                statement.setString(5, joinExigences(job.getExigences()));
                statement.setString(6, job.getNiveauEtude());
                statement.setString(7, job.getDescription());
                statement.setString(8, job.getPublisher());
                statement.setString(9, job.getTypeContrat());
                statement.setString(10, job.getCategorie());
                statement.setString(11, Instant.now().toString());
                if (statement.executeUpdate() > 0) {
                    inserted++;
                }
            }
        }
        return inserted;
    }

    private static String joinExigences(ArrayList<String> exigences) {
        return exigences == null ? null : String.join("\n", exigences);
    }
}
