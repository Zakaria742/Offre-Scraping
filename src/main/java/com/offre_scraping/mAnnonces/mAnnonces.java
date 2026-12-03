package com.offre_scraping.mAnnonces;

import java.io.IOException;
import java.util.ArrayList;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.offre_scraping.Job;
import com.offre_scraping.Site;

public class mAnnonces extends Site{
    String site = "https://www.marocannonces.com/";
    String originalLink = "https://www.marocannonces.com/categorie/309/Emploi/Offres-emploi/";
    int totalPages = 100;
    private final static ArrayList<Job> jobs = new ArrayList<>();

    public mAnnonces(boolean watch) {
        try {
            Jsoup.connect(site).get();
        } catch (IOException e) {
            System.err.println("maroc-annonce : Couldn't fetch the main site" + e.getMessage());
            return;
        }
        try {
            int currentPage = 1;
            ArrayList<String> links = new ArrayList<>();
            while (currentPage <= totalPages) {
                Document annoncementsSite = Jsoup.connect(originalLink + currentPage++ + ".html").get();
                Elements jobLinks = annoncementsSite.select("ul[class='cars-list'] > li > a");

                for (Element job : jobLinks) {
                    String link = job.attr("href");
                    if (links.contains(link)) {
                        continue;
                    }
                    try {

                        Document annoncement = Jsoup.connect(site + link).timeout(10000).get();
                        links.add(link);

                        String Description = annoncement.select(".desccatemploi > .block").text();
                        if(Job.hasArabicLetters(Description)){
                            continue;
                        }
                        Element ExigencesElement = annoncement.selectFirst("ul[id='extraQuestionName']");
                        if(ExigencesElement == null){
                            continue;
                        }
                        Elements Exigences = ExigencesElement.children();

                        String Categorie = "";
                        String Contrat = "";
                        String NiveauEtude = "";
                        String Ville = "";
                        String Publisher = "";

                        for (Element child : Exigences) {
                            String[] tmp = child.text().split(":");
                            
                            switch (tmp[0].trim().toLowerCase()) {
                                case "fonction" -> Categorie = tmp[1];
                                case "contrat" -> Contrat = tmp[1];
                                case "niveau d'études" -> NiveauEtude = tmp[1];
                                case "ville" -> Ville = tmp[1];
                                case "entreprise" -> Publisher = tmp[1];
                            }
                        }
                        Element TitreElement = annoncement.selectFirst("h1");
                        if(TitreElement == null){
                            continue;
                        }
                        String Titre = TitreElement.text();
                        Job newJob = new Job(site + link, Titre, Ville, "", Description, Publisher, NiveauEtude, Contrat, Categorie);
                        if (watch) {
                            printJob(newJob, site);
                        }
                        jobs.add(newJob);
                    } catch (IOException e) {
                        System.err.println(e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());

        }
    }

    public ArrayList<Job> jobs() {
        return jobs;
    }
}
