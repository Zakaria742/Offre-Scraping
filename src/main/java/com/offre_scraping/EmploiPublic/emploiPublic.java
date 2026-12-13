package com.offre_scraping.EmploiPublic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.offre_scraping.Job;
import com.offre_scraping.Site;

public class emploiPublic extends Site {
    private final static String site = "https://www.emploi-public.ma";
    private final static String OffrePage = "https://www.emploi-public.ma/fr/concours-liste?page=";
    private final int TotalPages = 119;
    private final List<Job> jobs = new ArrayList<>();

    public emploiPublic(boolean watch) {
        for(int i = 1; i <= 119; i++){

            try {
                Document page = Jsoup.connect(OffrePage+i).get();
                System.out.println("Page " + i);
                Elements offers = page.select(".s-item > a.card");
                for(Element offer: offers){
                    String link = offer.attr("href");
                    Document jobPage = Jsoup.connect(site+link).get();
                    Elements jobDetails = jobPage.select(".s-content-box.full > ul > li");
                    String Title = "";
                    String Category = "";
                    String Contract = "";
                    String Publication_Date = "";
                    String Publisher = "";
                    String Location = "";
                    for(Element details: jobDetails){
                        String title = Job.normalizeText(details.select("span").text().replace(":", ""));
                        String subtitle = details.select("strong").text();

                        switch(title){
                            case "garde" -> Title = subtitle;
                            case "specialite" -> Category = subtitle;
                            case "type de recrutement" -> Contract = subtitle;
                            case "region" -> Location = subtitle;
                        }
                    }
                    jobDetails = jobPage.select(".s-content-box > h3.h4");
                    for(Element details: jobDetails){
                        String title = details.select("span").text();
                        String subtitle = details.text().replace(title, "");
                        switch(title){
                            case "Administration qui recrute" -> Publisher = subtitle;
                            case "Date de publication" -> Publication_Date = subtitle;
                        }

                    }

                    Job newJob = new Job(site+link, Title, Location, Publication_Date, "", Publisher, "", Contract, Category);
                    jobs.add(newJob);
                    if(watch){
                        printJob(newJob, site+link);
                    }

                }
                
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }

}
