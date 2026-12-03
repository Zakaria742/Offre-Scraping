package com.offre_scraping;



// import java.io.File;
// import java.nio.file.Files;
// import java.sql.SQLException;
// import java.util.ArrayList;

// import com.offre_scraping.db.Database;
// import com.offre_scraping.jobPortal.jobPortal;
// import com.offre_scraping.mAnnonces.mAnnonces;
// import com.offre_scraping.reKrute.reKrute;

import java.io.File;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.ArrayList;

import com.offre_scraping.db.Database;
import com.offre_scraping.jobPortal.jobPortal;
import com.offre_scraping.mAnnonces.mAnnonces;
import com.offre_scraping.reKrute.reKrute;

public class Main {
    public static void main(String[] args) throws Exception {
        Database.init();
        jobPortal jp = new jobPortal(true);
        mAnnonces an = new mAnnonces(true);
        reKrute rk = new reKrute(true);

        ArrayList<Job> availableJobs = jp.jobs();
        availableJobs.addAll(an.jobs());
        availableJobs.addAll(rk.jobs());

        try {
            int inserted = Database.saveAll(availableJobs);
            System.out.println(inserted + " job(s) saved to jobs.db");
        }catch (SQLException e) {
            System.err.println("Couldn't insert the data to the table : " + e.getMessage());
        }
        File arffFile = new File("listings.arff");
        String arffData = "";
        for (Job j : availableJobs) {
            arffData += j.arffData();
        }
        Files.write(arffFile.toPath(), (Job.arffHeader() + arffData).getBytes());

        ML ml = new ML("listings.arff", true, true);
        ML.readModel("./job_data_model.bin");
        ML.testModel("Conception et développement d'interfaces web modernes et responsives avec React.js et TypeScript. Intégration des maquettes Figma, optimisation des performances front-end, consommation d'API REST, écriture de tests unitaires et participation aux revues de code de l'équipe. Profil : Bac+5 en informatique, 3 ans d'expérience en développement front-end, maîtrise de Git et des méthodologies Agile."
);
    }
}
