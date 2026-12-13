package com.offre_scraping;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import com.offre_scraping.category_cleaner;

public class Job {
    private String OriginalLink;
    private String Title;
    private String Emplacement;
    private String DatePublication;
    private String NiveauEtude;
    private String Description;
    private String Publisher;
    private String TypeContrat;
    private String Categorie;
    private int id;
    private static int current_id;

    private final static Set<String> CATEGORIES = new LinkedHashSet<>(Arrays.asList("autre"));
    private final static Set<String> EDUCATION_LEVEL = new LinkedHashSet<>(Arrays.asList("autre"));
    private final static Set<String> CONTRACT_TYPE = new LinkedHashSet<>(Arrays.asList("autre","cdi","cdd","interim","anapec"));
    private final static Set<String> LOCALISATION = new LinkedHashSet<>();
    public Job(){

    }
    public Job(String OriginalLink, String Title, String Emplacement, String DatePublication, String Description, String Publisher, String NiveauEtude, String TypeContrat, String Categorie) {
        this.id = current_id++;
        this.OriginalLink = OriginalLink;
        this.Title = normalizeText(Title);
        this.Emplacement = canonilizeLocation(Emplacement);
        this.DatePublication = DatePublication;
        this.Description = normalizeText(Description).replaceAll("[,.()-?_{}!]", "").replace("\"", "\\\"");
        this.Publisher = normalizeText(Publisher);
        this.NiveauEtude = canonilizeEducationLevel(NiveauEtude.toLowerCase());
        this.TypeContrat = canonilizeContract(TypeContrat);
        this.Categorie = category_cleaner.clean_categorie(canonilizeCategory(Categorie));
        CATEGORIES.add(this.Categorie);

    }

    public static String normalizeText(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").trim().toLowerCase();
    }

    public static String canonilizeCategory(String raw) {
        if (raw == null || raw.trim().isEmpty())
            return "autre";
        String[] categorie_split = raw.split("[,./;-]");
        String first = Normalizer.normalize(categorie_split[0].toLowerCase().trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
                
        for (String categorie : categorie_split) {
            categorie = categorie.trim().toLowerCase();
            if (categorie.isEmpty()) {
                continue;
            }
            
            String norm = normalizeText(categorie);
            if (category_cleaner.CATEGORIES.contains(norm)) {
                return norm;
            }
            for (String c : CATEGORIES) {
                if (norm.contains(c)) {
                    return c;
                }
            }
        }
        return first;
    }

    public static String canonilizeEducationLevel(String text){
        if(text == null || text.equals("null") || text.trim().isEmpty()){
            return "pas important";
        }
        ArrayList<String> word_split = new ArrayList<>(Arrays.asList(text.toLowerCase().trim().replace("+", " + ").split(" ")));
        ArrayList<String> level = new ArrayList<>();            
        for(String word: word_split){
            if(word.matches("\\d+")){
                level.add(word);
            }else if(word.matches("bac")){
                level.add("bac");
            }else if(word.contains("plus") || word.contains("+")){
                level.add("+");
            }

        }

        if(!level.isEmpty()){
            if(level.get(0).equals("bac")){
                String res = String.join("", level);
                if(!EDUCATION_LEVEL.contains(res)){
                    EDUCATION_LEVEL.add(res);
                }
                return res;
            }
        }

        return "pas important";

    }

    public static String canonilizeLocation(String text){
        if(text == null || text.equals("null") || text.trim().isEmpty()){
            return "autre";
        }

        String[] localisation = text.toLowerCase().trim().split("\\p{P}");
        for(String loc: localisation){
            loc = normalizeText(loc);
            String location = city_cleaner.clean_city(loc);
            if(!location.equalsIgnoreCase("autre")){
                return location;
            }
        }
        return "autre";
    }

    public static String canonilizeContract(String text){
        if(text == null || text.trim().isEmpty()) return "autre";
        text = normalizeText(text.split("-")[0]);
        if(!CONTRACT_TYPE.contains(text)){
            return "autre";
        }
        return text;
    }

    public static boolean hasArabicLetters(String text){
        return text.codePoints().anyMatch(cp -> Character.isLetter(cp) && Character.UnicodeScript.of(cp) == Character.UnicodeScript.ARABIC);
    }
    @Override
    public String toString() {
        return String.format(
                "Original Link : %s\nTitle : %s\nEmplacement : %s\nDate de Publication : %s\nDescription : %s\nPublisher : %s\n",
                OriginalLink, Title, Emplacement, DatePublication, Description,
                (Publisher.length() <= 0) ? "Not found" : Publisher);
    }

    //--- Getters ---
    public int getId(){
        return id;
    }
    public String getOriginalLink() {
        return OriginalLink;
    }

    public String getTitle() {
        return Title;
    }

    public String getEmplacement() {
        return Emplacement;
    }

    public String getDatePublication() {
        return DatePublication;
    }

    public String getDescription() {
        return Description;
    }

    public String getNiveauEtude() {
        return NiveauEtude;
    }

    public String getPublisher() {
        return Publisher;
    }

    public String getTypeContrat() {
        return TypeContrat;
    }


    public String getCategorie() {
        return this.Categorie;
    }

    //--- Setters ---
    public void setId(int id) {
        this.id = id;
    }

    public void setOriginalLink(String originalLink) {
        this.OriginalLink = originalLink;
    }

    public void setTitle(String title) {
        this.Title = title;
    }

    public void setEmplacement(String emplacement) {
        this.Emplacement = emplacement;
    }

    public void setDatePublication(String datePublication) {
        this.DatePublication = datePublication;
    }

    public void setNiveauEtude(String niveauEtude) {
        this.NiveauEtude = niveauEtude;
    }

    public void setDescription(String description) {
        this.Description = description;
    }

    public void setPublisher(String publisher) {
        this.Publisher = publisher;
    }

    public void setTypeContrat(String typeContrat) {
        this.TypeContrat = typeContrat;
    }

    public void setCategorie(String categorie) {
        this.Categorie = categorie;
    }

    public static Set<String> getCategories() {
        return CATEGORIES;
    }


    public static String arffHeader() {
        return String.format("""
                        @relation \"Job\"
                        @attribute Title string
                        @attribute Description string
                        @attribute Categorie %s
                        @data

                """, getCategories().toString().replace("[", "{\"").replace("]", "\"}").replace(", ", "\",\""));
    }

    public String arffData() {
        return String.format("\"%s\", \"%s\", \"%s\"\n", Title, Description, Categorie);
    }

    
}
