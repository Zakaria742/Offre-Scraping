package com.offre_scraping.db;

/**
 * Unchecked wrapper used by {@link JobRepository} for every data-access failure,
 * so JavaFX background tasks can surface a single exception type to the UI.
 */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
