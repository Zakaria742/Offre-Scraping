package com.example.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.Job;

/**
 * JDBC access to the {@code jobs} table.
 *
 * <p>The GUI only uses the read methods. {@link #saveAll(List)} exists solely for
 * the CLI scraping entry point and never writes {@code predicted_categorie}.</p>
 *
 * <p>All SQL is parameterised; the only dynamically interpolated fragments are
 * column names strictly checked against a hard-coded allow-list. Every
 * {@link SQLException} is wrapped in {@link RepositoryException}.</p>
 */
public class JobRepository {

    private static final Logger LOG = LoggerFactory.getLogger(JobRepository.class);

    private static final String SELECT_ALL = "SELECT * FROM jobs";

    private static final Set<String> ALLOWED_COLUMNS = Set.of(
            "categorie", "predicted_categorie", "emplacement", "type_contrat", "niveau_etude");

    private static final Set<String> FILTER_KEYS = Set.of(
            "categorie", "emplacement", "type_contrat", "niveau_etude", "publisher", "q");

    public List<Job> findAll() {
        return select(SELECT_ALL + " ORDER BY id", List.of());
    }

    /**
     * Persists scraped jobs, skipping ones whose original link already exists.
     * Intended only for the CLI scraping entry point.
     *
     * @return the number of newly inserted rows.
     */
    public int saveAll(List<Job> jobs) {
        try {
            return Database.saveAll(jobs);
        } catch (SQLException e) {
            throw new RepositoryException("Failed to save jobs", e);
        }
    }

    /**
     * Returns jobs matching every non-blank filter.
     *
     * <p>Supported keys: {@code categorie} (matches {@code categorie} OR
     * {@code predicted_categorie}), {@code emplacement}, {@code type_contrat},
     * {@code niveau_etude}, {@code publisher} (LIKE) and {@code q}
     * (LIKE on title OR description).</p>
     */
    public List<Job> findByFilters(Map<String, String> filters) {
        if (filters == null || filters.isEmpty()) {
            return findAll();
        }

        List<String> clauses = new ArrayList<>();
        List<Object> parameters = new ArrayList<>();

        for (Map.Entry<String, String> entry : filters.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value == null || value.isBlank()) {
                continue;
            }
            if (!FILTER_KEYS.contains(key)) {
                throw new IllegalArgumentException("Unsupported filter key: " + key);
            }
            switch (key) {
                case "categorie" -> {
                    clauses.add("(TRIM(categorie) = TRIM(?) OR TRIM(predicted_categorie) = TRIM(?))");
                    parameters.add(value);
                    parameters.add(value);
                }
                case "emplacement" -> {
                    clauses.add("TRIM(emplacement) = TRIM(?)");
                    parameters.add(value);
                }
                case "type_contrat" -> {
                    clauses.add("TRIM(type_contrat) = TRIM(?)");
                    parameters.add(value);
                }
                case "niveau_etude" -> {
                    clauses.add("TRIM(niveau_etude) = TRIM(?)");
                    parameters.add(value);
                }
                case "publisher" -> {
                    clauses.add("publisher LIKE ?");
                    parameters.add("%" + value + "%");
                }
                case "q" -> {
                    clauses.add("(title LIKE ? OR description LIKE ?)");
                    parameters.add("%" + value + "%");
                    parameters.add("%" + value + "%");
                }
                default -> throw new IllegalArgumentException("Unsupported filter key: " + key);
            }
        }

        String sql = SELECT_ALL;
        if (!clauses.isEmpty()) {
            sql += " WHERE " + String.join(" AND ", clauses);
        }
        sql += " ORDER BY id";
        return select(sql, parameters);
    }

    /** Distinct non-blank values of an allow-listed column, alphabetically sorted. */
    public List<String> findDistinctValues(String column) {
        requireAllowedColumn(column);
        String sql = "SELECT DISTINCT TRIM(" + column + ") AS value FROM jobs "
                + "WHERE " + column + " IS NOT NULL AND TRIM(" + column + ") <> '' "
                + "ORDER BY value";
        List<String> values = new ArrayList<>();
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                values.add(resultSet.getString("value"));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to read distinct values for column: " + column, e);
        }
        return values;
    }

    /** Total number of jobs. */
    public long count() {
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM jobs");
                ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to count jobs", e);
        }
    }

    /** Job count per non-blank value of an allow-listed column, most frequent first. */
    public Map<String, Integer> countGroupBy(String column) {
        requireAllowedColumn(column);
        String sql = "SELECT TRIM(" + column + ") AS key, COUNT(*) AS total FROM jobs "
                + "WHERE " + column + " IS NOT NULL AND TRIM(" + column + ") <> '' "
                + "GROUP BY TRIM(" + column + ") ORDER BY total DESC";
        Map<String, Integer> counts = new LinkedHashMap<>();
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                counts.put(resultSet.getString("key"), resultSet.getInt("total"));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to group jobs by column: " + column, e);
        }
        return counts;
    }

    /**
     * Fraction of jobs whose {@code categorie} is null, blank or a known polluted value.
     * Returns {@code 0.0} when the table is empty.
     */
    public double missingOrInvalidCategoryRate() {
        String placeholders = String.join(",", Collections.nCopies(CategoryRules.INVALID_CATEGORIES.size(), "?"));
        String sql = "SELECT COUNT(*) AS total, "
                + "SUM(CASE WHEN categorie IS NULL OR TRIM(categorie) = '' "
                + "OR UPPER(TRIM(categorie)) IN (" + placeholders + ") THEN 1 ELSE 0 END) AS invalid "
                + "FROM jobs";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            int index = 1;
            for (String invalid : CategoryRules.INVALID_CATEGORIES) {
                statement.setString(index++, invalid);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return 0.0;
                }
                long total = resultSet.getLong("total");
                if (total == 0) {
                    return 0.0;
                }
                long invalid = resultSet.getLong("invalid");
                return (double) invalid / total;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to compute missing/invalid category rate", e);
        }
    }

    private List<Job> select(String sql, List<Object> parameters) {
        List<Job> jobs = new ArrayList<>();
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    jobs.add(mapRow(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed query: " + sql, e);
        }
        LOG.debug("Query returned {} row(s): {}", jobs.size(), sql);
        return jobs;
    }

    private static Job mapRow(ResultSet resultSet) throws SQLException {
        Job job = new Job();
        job.setId(resultSet.getInt("id"));
        job.setOriginalLink(resultSet.getString("original_link"));
        job.setTitle(resultSet.getString("title"));
        job.setEmplacement(resultSet.getString("emplacement"));
        job.setDatePublication(resultSet.getString("date_publication"));
        job.setExigences(parseExigences(resultSet.getString("exigences")));
        job.setNiveauEtude(resultSet.getString("niveau_etude"));
        job.setDescription(resultSet.getString("description"));
        job.setPublisher(resultSet.getString("publisher"));
        job.setTypeContrat(resultSet.getString("type_contrat"));
        job.setCategorie(resultSet.getString("categorie"));
        job.setPredictedCategorie(resultSet.getString("predicted_categorie"));
        job.setSkills(resultSet.getString("skills"));
        job.setExperienceYears(resultSet.getInt("experience_years"));
        job.setSalary(resultSet.getString("salary"));
        job.setScrapedAt(resultSet.getString("scraped_at"));
        return job;
    }

    private static ArrayList<String> parseExigences(String raw) {
        if (raw == null || raw.isBlank()) {
            return new ArrayList<>();
        }
        ArrayList<String> exigences = new ArrayList<>();
        for (String line : raw.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                exigences.add(trimmed);
            }
        }
        return exigences;
    }

    private static void requireAllowedColumn(String column) {
        if (!ALLOWED_COLUMNS.contains(column)) {
            throw new IllegalArgumentException("Unsupported column: " + column);
        }
    }
}
