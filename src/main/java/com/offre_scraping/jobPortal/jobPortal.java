package com.offre_scraping.jobPortal;

import java.io.IOException;
import java.util.ArrayList;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.offre_scraping.Job;

public class jobPortal {
    private final static ArrayList<Job> emploiDispo = new ArrayList<>();
    private final static String SITE_LINK = "https://www.jobportal.ma/offres-emploi/";

    public jobPortal(boolean watch) {

        try {
            Document portail = Jsoup.connect(SITE_LINK).get();
            int currentPage = 1;
            Elements emplois = portail.select("div[class='careerfy-joblisting-text']");
            while (!emplois.isEmpty()) {
                try {
                    portail = Jsoup.connect(SITE_LINK + "?pg=" + currentPage++).get();

                } catch (IOException e) {
                    System.out.println("jobportal - Couldn't fetch the next page : " + e.getMessage());
                }
                emplois = portail.select("div[class='careerfy-joblisting-text']");
                int i = 0;
                ArrayList<String> listLinks = new ArrayList<>();
                for (Element emploi : emplois) {
                    listLinks.add(emploi.select("div[class='careerfy-list-option'] > * > a").attr("href"));
                    if (listLinks.get(i).strip().isEmpty()) {
                        continue;
                    }
                    String link = listLinks.get(i++);
                    try {
                        Element annonce = Jsoup.connect(link).timeout(10000).get().selectFirst("div[id^='pageid']");
                        if(annonce == null){
                            continue;
                        }
                        Element jobDetailContent = annonce.selectFirst("div[class='careerfy-jobdetail-content']");
                        Element jobDetailOptions = annonce.selectFirst("ul[class='careerfy-jobdetail-options']");

                        // Information de l'offre :
                        if(jobDetailContent == null || jobDetailOptions == null){
                            continue;
                        }
                        Element TitleElement = jobDetailContent.selectFirst("div[class='careerfy-content-title']");
                        if(TitleElement == null){
                            continue;
                        }
                        String Title = TitleElement.text();
                        String[] categorie_tmp = annonce.select(".careerfy-jobdetail-list > figcaption > span").text().split("Offres d'emploi");
                        String Category = (categorie_tmp.length > 0) ? categorie_tmp[categorie_tmp.length - 1] : "null";
                        
                        if (Category.matches("null") || Category.isEmpty()) {
                            break;
                        }

                        String Description = jobDetailContent.select("div[class='careerfy-description']").text();
                        Element careerfyRow = jobDetailContent.selectFirst("ul[class='careerfy-row']");

                        if(careerfyRow == null){
                            continue;
                        }

                        ArrayList<String> Exigences = new ArrayList<>();

                        String niveau_education = careerfyRow.select("li:nth-child(2) > div[class='careerfy-services-text'] > small").text().strip();
                        niveau_education = niveau_education.isEmpty() || niveau_education.matches("Pas important") ? "null" : niveau_education;

                        String Skills = careerfyRow.select("li:nth-child(4) > div[class='careerfy-services-text'] > small").text().replace('/', ',').strip();
                        Exigences.add((Skills.isEmpty()) ? "" : Skills);

                        String Emplacement = jobDetailOptions.select("li:nth-child(1)").text();
                        String DatePublication = jobDetailOptions.select("li:nth-child(2)").text().substring(21);// 'Date de publication: a une taille de 21 characters

                        String TypeContrat = careerfyRow
                                .select("li:nth-child(5) > div[class='careerfy-services-text'] > small").text().strip();
                        niveau_education = niveau_education.length() <= 0 || niveau_education.matches("Pas important") ? "null" : niveau_education;

                        Job newJob = new Job(link, Title, Emplacement, DatePublication, Exigences, Description, "", niveau_education, TypeContrat, Category);
                        
                        emploiDispo.add(newJob);
                        
                        if (watch) {

                            System.out
                                    .println("\u001b[2J\u001b[H-----------------------------------------------------");
                            System.out.println(" \u001b[2mLink : " + (SITE_LINK + link) + "\u001b[0m");
                            System.out.println("Titre :" + Title);
                            System.out.println("Categorie : " + newJob.getCategorie());
                            System.out.println("Contrat : " + TypeContrat);
                            System.out.println("Niveau d'education : " + niveau_education);
                            System.out.println("Ville : " + Emplacement);
                            System.out.println("Description : " + Description);
                        }
                    } catch (IOException e) {
                        System.out.println("jobportal - Couldn't get the link : " + e.getMessage());
                        return;
                    }

                }
            }

        } catch (IOException e) {
            System.err.println("jobportal - Couldn't connect to the site : " + e.getMessage());
        }
    }

    public ArrayList<Job> jobs() {
        return emploiDispo;
    }

}