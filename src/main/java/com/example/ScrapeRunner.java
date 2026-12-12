package com.example;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.db.Database;
import com.example.db.JobRepository;
import com.example.jobPortal.jobPortal;
import com.example.mAnnonces.mAnnonces;

/**
 * Shared scraping pipeline used by the CLI and by the explicit GUI action.
 *
 * <p>It is never called automatically by the GUI. The only entry points are
 * {@link Main#main(String[])} and the confirmed "Actualiser les données" action
 * on the Landing screen.</p>
 */
public final class ScrapeRunner {

    private static final Logger LOG = LoggerFactory.getLogger(ScrapeRunner.class);
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);

    private ScrapeRunner() {
    }

    /** True while a scrape is in progress in this process. */
    public static boolean isRunning() {
        return RUNNING.get();
    }

    /**
     * Runs the same sequence as the original CLI entry point and persists new
     * jobs. Deduplication is handled by {@link Database#saveAll} via the
     * {@code original_link} UNIQUE constraint.
     *
     * @return the number of newly inserted rows.
     */
    public static int runAll() throws SQLException {
        if (!RUNNING.compareAndSet(false, true)) {
            throw new IllegalStateException("Un scraping est déjà en cours.");
        }
        try {
            LOG.info("Scraping started");
            Database.init();

            mAnnonces an = new mAnnonces(true);
            jobPortal jp = new jobPortal(true);

            ArrayList<Job> availableJobs = jp.jobs();
            availableJobs.addAll(an.jobs());

            int inserted = new JobRepository().saveAll(availableJobs);
            LOG.info("Scraping finished: {} scraped, {} newly inserted", availableJobs.size(), inserted);
            return inserted;
        } finally {
            RUNNING.set(false);
        }
    }
}
