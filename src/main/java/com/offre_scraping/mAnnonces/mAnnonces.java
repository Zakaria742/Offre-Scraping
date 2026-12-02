package com.offre_scraping.mAnnonces;

import java.io.IOException;
import java.util.ArrayList;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.offre_scraping.Job;

public class mAnnonces {
    String site = "https://www.marocannonces.com/";
    String originalLink = "https://www.marocannonces.com/categorie/309/Emploi/Offres-emploi/";
    int totalPages = 100; // 100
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

                        Element ExigencesElement = annoncement.selectFirst("ul[id='extraQuestionName']");
                        if(ExigencesElement == null){
                            continue;
                        }
                        Elements Exigences = ExigencesElement.children();

                        String Categorie = "";
                        String Contrat = "";
                        String NiveauEtude = "";
                        String Ville = "";
                        for (Element child : Exigences) {
                            String[] tmp = child.text().split(":");
                            
                            switch (tmp[0].trim()) {
                                case "Domaine" -> Categorie = tmp[1].trim();
                                case "Contrat" -> Contrat = tmp[1].trim();
                                case "Niveau d'études" -> NiveauEtude = tmp[1].trim();
                                case "Ville" -> Ville = tmp[1].trim();
                            }
                        }
                        Element TitreElement = annoncement.selectFirst("h1");
                        if(TitreElement == null){
                            continue;
                        }
                        String Titre = TitreElement.text();
                        String Description = annoncement.select(".desccatemploi > .block").text();

                        if (watch) {

                            System.out
                                    .println("\u001b[2J\u001b[H-----------------------------------------------------");
                            System.out.println(" \u001b[2mLink : " + (site + link) + "\u001b[0m");
                            System.out.println("Titre :" + Titre);
                            System.out.println("Categorie : " + Categorie);
                            System.out.println("Contrat : " + Contrat);
                            System.out.println("Niveau d'education : " + NiveauEtude);
                            System.out.println("Ville : " + Ville);
                            System.out.println("Description : " + Description);
                        }
                        Job newJob = new Job(site + link, Titre, Ville, "", null, Description, "", NiveauEtude, Contrat,
                                Categorie);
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
