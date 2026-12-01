package com.example;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;

import com.example.db.Database;
import com.example.jobPortal.jobPortal;
import com.example.reKrute.reKrute;

public class Main {
    public static void main(String[] args) throws Exception {
        Database.init();
        //mAnnonces an = new mAnnonces(true);
        reKrute rk = new reKrute(false);
        jobPortal jp = new jobPortal(true);

        ArrayList<Job> availableJobs = jp.jobs();
        availableJobs.addAll(rk.jobs());
        //availableJobs.addAll(an.jobs());

        int inserted = Database.saveAll(availableJobs);
        System.out.println(inserted + " job(s) saved to jobs.db");

        File arffFile = new File("listings.arff");
        String arffData = "";
        for(Job j: availableJobs){
            arffData += j.arffData();
        }
        Files.write(arffFile.toPath(), (Job.arffHeader() + arffData).getBytes());

        ML ml = new ML("listings.arff");

    }
}
