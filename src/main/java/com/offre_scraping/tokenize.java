package com.offre_scraping;

import java.util.HashMap;
import java.util.Map;

public class tokenize {

    public final Map<String, Integer> tokens = new HashMap<>();
    public String category = "autre";
    public tokenize(String text) {
        String top = "";
        text = Job.normalizeText(text).replaceAll("(?U)[\\p{P}\\p{N}\n\t]", " ").trim();
        String[] words = text.split(" ");
        for (String word : words) {
            if(word.length() >= 3){
                if(category_cleaner.CATEGORY_MAP.containsKey(word)){
                    category = word;
                    break;
                } 
            }
        }
    }
    // System.out.println(tokens);
}
