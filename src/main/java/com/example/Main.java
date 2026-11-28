package com.example;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;

import com.example.jobPortal.jobPortal;
import com.example.mAnnonces.mAnnonces;

public class Main {
    public static void main(String[] args) throws Exception {
        //reKrute rk = new reKrute(true);
        mAnnonces an = new mAnnonces(true);
        jobPortal jp = new jobPortal(true);

        ArrayList<Job> availableJobs = an.jobs();
        //availableJobs.addAll(rk.jobs());
        availableJobs.addAll(jp.jobs());

        File arffFile = new File("listings.arff");
        String arffData = "";
        for(Job j: availableJobs){
            try{
                arffData += j.arffData();
            }catch(Exception e){
                continue;
            }
        }
        Files.write(arffFile.toPath(), (Job.arffHeader() + arffData).getBytes());
        ML ml = new ML("listings.arff");

    }
}
