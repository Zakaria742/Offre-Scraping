package com.offre_scraping.jobPortal;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.offre_scraping.Job;
import com.offre_scraping.Site;


public class jobPortal extends Site{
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
                        if (annonce == null) {
                            continue;
                        }
                        Element jobDetailContent = annonce.selectFirst("div[class='careerfy-jobdetail-content']");
                        Element jobDetailOptions = annonce.selectFirst("ul[class='careerfy-jobdetail-options']");

                        if (jobDetailContent == null || jobDetailOptions == null) {
                            continue;
                        }
                        Element TitleElement = jobDetailContent.selectFirst("div[class='careerfy-content-title']");
                        if (TitleElement == null) {
                            continue;
                        }
                        String Title = TitleElement.text();
                        String[] categorie_tmp = annonce.select(".careerfy-jobdetail-list > figcaption > span").text()
                                .split("Offres d'emploi");
                        String Category = (categorie_tmp.length > 0) ? categorie_tmp[categorie_tmp.length - 1] : "null";

                        if (Category.matches("null") || Category.isEmpty()) {
                            break;
                        }

                        String Description = jobDetailContent.select("div[class='careerfy-description']").text();
                        if(Job.hasArabicLetters(Description)){
                            continue;
                        }
                        Element careerfyRow = jobDetailContent.selectFirst("ul[class='careerfy-row']");

                        if (careerfyRow == null) {
                            continue;
                        }


                        String niveau_education = careerfyRow
                                .select("li:nth-child(2) > div[class='careerfy-services-text'] > small").text().strip();
                        niveau_education = niveau_education.isEmpty() || niveau_education.matches("Pas important") ? "null" : niveau_education;


                        String Emplacement = jobDetailOptions.select("li:nth-child(1)").text();
                        String DatePublication = parseDate(jobDetailOptions.select("li:nth-child(2)").text().substring(21)).toString();

                        String TypeContrat = careerfyRow.select("li:nth-child(5) > div[class='careerfy-services-text'] > small").text().strip();
                        niveau_education = niveau_education.length() <= 0 || niveau_education.matches("Pas important")? "null" : niveau_education;

                        Job newJob = new Job(link, Title, Emplacement, DatePublication, Description, "null", niveau_education, TypeContrat, Category);

                        emploiDispo.add(newJob);

                        if (watch) {
                            printJob(newJob, SITE_LINK);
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



    private LocalDate parseDate(String text){
        if(text == null || text.trim().isEmpty()) return null;
        String format = "d MMMM yyyy";
        DateTimeFormatter frFormat = DateTimeFormatter.ofPattern(format, Locale.FRENCH); 
        try {
            LocalDate date = LocalDate.parse(text.trim().toLowerCase(), frFormat);
            return date;            
        }catch(Exception e){
            System.err.println("Couldn't parse the Time/Date Fromat : " + e.getMessage());
            return null;
        }
    }

}