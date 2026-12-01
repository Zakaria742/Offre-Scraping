package com.offre_scraping;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;

import com.offre_scraping.db.Database;
import com.offre_scraping.jobPortal.jobPortal;
import com.offre_scraping.mAnnonces.mAnnonces;
import com.offre_scraping.reKrute.reKrute;


// import java.nio.file.Files;
// import java.util.ArrayList;

// import com.offre_scraping.db.Database;
// import com.offre_scraping.jobPortal.jobPortal;
// import com.offre_scraping.mAnnonces.mAnnonces;
// import com.offre_scraping.reKrute.reKrute;


public class Main {
    public static void main(String[] args) throws Exception {
        Database.init();
        mAnnonces an = new mAnnonces(true);
        reKrute rk = new reKrute(true);
        jobPortal jp = new jobPortal(true);

        ArrayList<Job> availableJobs = jp.jobs();
        availableJobs.addAll(rk.jobs());
        availableJobs.addAll(an.jobs());

        int inserted = Database.saveAll(availableJobs);
        System.out.println(inserted + " job(s) saved to jobs.db");

        File arffFile = new File("listings.arff");
        String arffData = "";
        for(Job j: availableJobs){
        arffData += j.arffData();
        }
        Files.write(arffFile.toPath(), (Job.arffHeader() + arffData).getBytes());

        ML ml = new ML("listings.arff", true, true);
        ML.readModel("./job_data_model.bin");
        ML.testModel(
            "Réception des appels d'urgence, qualification du besoin du client, création des tickets d'intervention dans le système, planification et affectation des techniciens sur le terrain, suivi de l'avancement des interventions et clôture des dossiers. Profil : Bac+2, excellente élocution, maîtrise des outils informatiques et sens de l'organisation.",
            "Bac plus 2",
            "Casablanca",
            "CDI"
        );
    }
}
