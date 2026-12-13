package com.offre_scraping.emploiMa;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.offre_scraping.Job;
import com.offre_scraping.Site;
import com.offre_scraping.tokenize;

public class elkhadma extends Site {
    private final static String SITE = "https://elkhadma.ma/offres";
    private final int totalPages = 128;
    private final List<Job> jobs = new ArrayList<>();
    public elkhadma(boolean watch) {
        for(int i = 1; i <= totalPages; i++){
            try {
                Document page = Jsoup.connect(SITE+"?page="+i).get();
                Elements jobOffers = page.select("div.grid > .group");
                for(Element offer: jobOffers){
                    String originalSite = offer.select("div > .flex.items-start > div > div > span.uppercase").text();
                    if(!originalSite.equalsIgnoreCase("emploi.ma")){
                        continue;
                    }
                    String link = offer.attr("href");
                    String Title = "";
                    String Desc = "";
                    String Category = "";
                    String Contract = "";
                    String Location = "";
                    String Publish_Date = "";
                    Document jobPage = Jsoup.connect(link).get();
                                        
                    Title = jobPage.select("h1.text-lg").text();
                    Desc = jobPage.select("div.job-description-content").text();
                    Category = new tokenize(Title).category;

                    Elements details = jobPage.select("div.pt-4 > * > div.flex");
                    for(Element detail: details){
                        String de_title = detail.select("div > p.uppercase.tracking-wider").text().toLowerCase().trim();
                        String de = detail.select("div > p.text-xs").text();
                        switch(de_title){
                            case "ville" -> Location = de;
                            case "contrat" -> Contract = de;
                            case "date de publication" -> Publish_Date = de;
                        }
                    }

                    Job newJob = new Job(link, Title, Location, Publish_Date, Desc, "", "", Contract, Category);
                    jobs.add(newJob);
                    if(watch){
                        printJob(newJob, link);

                    }

                }
                
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public List<Job> jobs(){
        return jobs;
    }

}
