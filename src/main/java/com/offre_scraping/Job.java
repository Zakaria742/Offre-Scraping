package com.offre_scraping;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import org.json.JSONObject;

public class Job {
    private String OriginalLink;
    private String Title;
    private String Emplacement;
    private String DatePublication;
    private ArrayList<String> Exigences;
    private String NiveauEtude;
    private String Description;
    private String Publisher;
    private String TypeContrat;
    private String Categorie;
    private int id;
    private static int current_id;
    private static Set<String> Categories = new LinkedHashSet<>();

    private final static Set<String> CANONICAL = new LinkedHashSet<>(Arrays.asList("autre"));
    private final static Set<String> EDUCATION_LEVEL = new LinkedHashSet<>(Arrays.asList("pas important"));
    private final static Set<String> LOCALISATION = new LinkedHashSet<>();
    public Job(){

    }
    public Job(String OriginalLink, String Title, String Emplacement, String DatePublication,
            ArrayList<String> Exigences, String Description, String Publisher, String NiveauEtude, String TypeContrat,
            String Categorie) {
        this.OriginalLink = OriginalLink;
        this.Title = Title.replace("\"", "\\\"").trim();
        this.Emplacement = canonilizeLocation(Emplacement);
        this.DatePublication = DatePublication;
        this.Description = normalizeText(Description);
        this.Exigences = Exigences;
        this.Publisher = Publisher;
        this.NiveauEtude = canonilizeEducationLevel(NiveauEtude.toLowerCase());
        this.TypeContrat = TypeContrat.toLowerCase();
        this.id = current_id++;
        this.Categorie = canonicalize(Categorie);
        Categories.add(this.Categorie);
    }

    public static String normalizeText(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replaceAll("[,.()-?_{}!]", "")
                .replace("\"", "\\\"").trim().toLowerCase();
    }

    public static String canonicalize(String raw) {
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

            String norm = Normalizer.normalize(categorie, Normalizer.Form.NFD)
                    .replaceAll("\\p{M}", "");

            if (CANONICAL.contains(norm)) {
                return norm;
            }
            for (String c : CANONICAL) {
                if (norm.contains(c)) {
                    return c;
                }
            }
            CANONICAL.add(norm);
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
            return "pas important";
        }

        String localisation = normalizeText(text.toLowerCase().trim().split("/-,")[0]);
        System.out.println(localisation);
        if(!LOCALISATION.contains(localisation)){
            LOCALISATION.add(localisation);
        }
        return localisation;
    }

    @Override
    public String toString() {
        return String.format(
                "Original Link : %s\nTitle : %s\nEmplacement : %s\nDate de Publication : %s\nExigences : %s\nDescription : %s\nPublisher : %s\n",
                OriginalLink, Title, Emplacement, DatePublication, Exigences, Description,
                (Publisher.length() <= 0) ? "Not found" : Publisher);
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
        return OriginalLink;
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

    public ArrayList<String> getExigences() {
        return Exigences;
    }

    public String getCategorie() {
        return this.Categorie;
    }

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

    public void setExigences(ArrayList<String> exigences) {
        this.Exigences = exigences;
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

    public static Set<String> cats() {
        return Categories;
    }

    public static void setCats(Set<String> cats) {
        Categories = cats;
    }

    public static String arffHeader() {
        return String.format("""
                        @relation \"Job\"
                        @attribute Categorie %s
                        @attribute Description string
                        @attribute Type_contrat string
                        @attribute Emplacement string
                        @attribute Niveau_education string

                        @data

                """, cats().toString().replace("[", "{\"").replace("]", "\"}").replace(", ", "\",\""));
    }

    public String arffData() {
        return String.format("\"%s\", \"%s\", \"%s\", \"%s\", \"%s\"\n", Categorie, Description,
                TypeContrat, Emplacement, NiveauEtude);
    }

    public JSONObject getJson() {
        String jsonBody = String.format("""
                {
                    "Title" : "%s",
                    "Emplacement" : "%s",
                    "Link" : "%s",
                    "Description" : "%s",
                    "Niveau d'education" : "%s",
                    "Type de contrat" : "%s",
                    "Categorie" : "%s",
                    "Exigences" : "%s"
                }
                """, Title, Emplacement, OriginalLink, Description, NiveauEtude, TypeContrat, Categorie, Exigences);
        return new JSONObject(jsonBody);
    }

    public String getCSV() {
        String csvBody = String.format("""
                    %s, %s, %s, %s, %s, %s
                """, Title, Emplacement, OriginalLink, Description, NiveauEtude, Exigences);
        return csvBody;
    }

    public static String csvHeader() {
        return "Title, Emplacement, Lien, Description, Exigences\n";
    }

}
