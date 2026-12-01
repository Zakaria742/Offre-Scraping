package com.example;

import java.util.ArrayList;

import com.example.db.Database;
import com.example.db.JobRepository;
import com.example.jobPortal.jobPortal;
import com.example.mAnnonces.mAnnonces;

/**
 * CLI scraping entry point.
 *
 * <p>Run this to scrape and populate jobs.db:</p>
 * <pre>mvn exec:java</pre>
 *
 * <p>This is the only place scraping runs. It must never reference JavaFX, and
 * nothing in the GUI package may call into this class.</p>
 */
public class Main {
    public static void main(String[] args) throws Exception {
        Database.init();

        mAnnonces an = new mAnnonces(true);
        // // jobSquare js = new jobSquare(true);
        jobPortal jp = new jobPortal(true);

        ArrayList<Job> availableJobs = jp.jobs();
        availableJobs.addAll(an.jobs());

        int inserted = new JobRepository().saveAll(availableJobs);
        System.out.println(inserted + " job(s) saved to jobs.db");
    }
}
