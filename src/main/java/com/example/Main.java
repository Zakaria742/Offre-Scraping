package com.example;

/**
 * CLI scraping entry point.
 *
 * <p>Run this to scrape and populate jobs.db:</p>
 * <pre>mvn exec:java</pre>
 *
 * <p>The scraping pipeline itself lives in {@link ScrapeRunner} so the GUI can
 * reuse it for the explicit, user-confirmed refresh action. This class remains
 * CLI-only and must never reference JavaFX.</p>
 */
public class Main {
    public static void main(String[] args) throws Exception {
        int inserted = ScrapeRunner.runAll();
        System.out.println(inserted + " job(s) saved to jobs.db");
    }
}
