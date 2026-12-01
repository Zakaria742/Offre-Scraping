package com.offre_scraping;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import org.json.JSONObject;

public class Job {
    private final String OriginalLink;
    private final String Title;
    private final String Emplacement;
    private final String DatePublication;
    private final ArrayList<String> Exigences;
    private final String NiveauEtude;
    private final String Description;
    private final String Publisher;
    private final String TypeContrat;
    private final String Categorie;
    private static Set<String> Categories = new LinkedHashSet<>();

    // private static Set<String> CANONICAL = new LinkedHashSet<>(Arrays.asList(
    //         "commercial", "marketing", "distribution", "informatique",
    //         "ingenierie", "comptabilite", "banque", "audit", "rh",
    //         "assistanat", "centre d'appels", "hotellerie", "tourisme",
    //         "sante", "logistique", "btp", "automobile", "agroalimentaire",
    //         "energie", "juridique", "enseignement", "immobilier", "autre"));
    private final static Set<String> CANONICAL = new LinkedHashSet<>(Arrays.asList(
        "autre"
    ));

    public Job(String OriginalLink, String Title, String Emplacement, String DatePublication,
            ArrayList<String> Exigences, String Description, String Publisher, String NiveauEtude, String TypeContrat,
            String Categorie) {
        this.OriginalLink = OriginalLink;
        this.Title = Title.replace("\"", "\\\"").trim();
        this.Emplacement = Emplacement.toLowerCase();
        this.DatePublication = DatePublication;
        this.Description = normalizeText(Description);
        this.Exigences = Exigences;
        this.Publisher = Publisher;
        this.NiveauEtude = NiveauEtude.toLowerCase();
        this.TypeContrat = TypeContrat.toLowerCase();
        this.Categorie = canonicalize(Categorie);
        Categories.add(this.Categorie);
    }

    public static String normalizeText(String text){
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replaceAll("[,.()-?_{}]", "").replace("\"", "\\\"").trim().toLowerCase();
    }

    public static String canonicalize(String raw) {
        if (raw == null || raw.trim().isEmpty())
            return "autre";
        String[] categorie_split = raw.split("[,./;-]");
        String first = Normalizer.normalize(categorie_split[0].toLowerCase().trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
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
            for(String c: CANONICAL){
                if(norm.contains(c)){
                    return c;
                }
            }
            CANONICAL.add(norm);
        }
        return first;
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
