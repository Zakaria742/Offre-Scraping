package com.offre_scraping;

import java.io.File;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.ArrayList;

import com.offre_scraping.db.Database;
import com.offre_scraping.emploiMa.elkhadma;
import com.offre_scraping.jobPortal.jobPortal;
import com.offre_scraping.mAnnonces.mAnnonces;
import com.offre_scraping.reKrute.reKrute;
public class Main {

    public static void main(String[] args) throws Exception {
        File dbPath = new File("./jobs.db");
        if(dbPath.exists()){
            dbPath.delete();
        }
        Database.init();
        elkhadma em = new elkhadma(true);
        jobPortal jp = new jobPortal(true);
        mAnnonces an = new mAnnonces(true);
        reKrute rk = new reKrute(true);

        ArrayList<Job> availableJobs = jp.jobs();
        availableJobs.addAll(an.jobs());
        availableJobs.addAll(rk.jobs());
        availableJobs.addAll(em.jobs());

        try {
        int inserted = Database.saveAll(availableJobs);
        System.out.println(inserted + " job(s) saved to jobs.db");
        }catch (SQLException e) {
        System.err.println("Couldn't insert the data to the table : " +
        e.getMessage());
        }
        File arffFile = new File("listings.arff");
        String arffData = "";
        for (Job j : availableJobs) {
        arffData += j.arffData();
        }
        Files.write(arffFile.toPath(), (Job.arffHeader() + arffData).getBytes());

        ML ml = new ML("./Data & Models/listings.arff", true, true);
        ML.readModel("./Data & Models/job_data_model.bin");
        ML.testModel("Création de visuels et déclinaison de supports print et digitaux (affiches, flyers, bannières web), retouche photo, mise en page de documents, respect de la charte graphique de la marque, conception de maquettes pour les réseaux sociaux, collaboration avec l'équipe marketing. Profil : Bac+3 en design graphique ou communication visuelle, maîtrise avancée de la suite Adobe (Photoshop, Illustrator, InDesign), portfolio obligatoire."
        );
    }
}
