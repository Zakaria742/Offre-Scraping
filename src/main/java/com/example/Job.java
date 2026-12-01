package com.example;

import java.util.ArrayList;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Locale.Category;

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
    private String PredictedCategorie;
    private String Skills;
    private int ExperienceYears;
    private String Salary;
    private String ScrapedAt;
    private static int Current_Id = 0;
    private int Id = 0;
    private static Set<String> Categories = new LinkedHashSet<>();
    public Job(String OriginalLink, String Title, String Emplacement, String DatePublication,
            ArrayList<String> Exigences, String Description, String Publisher, String NiveauEtude, String TypeContrat, String Categorie) {
        this.OriginalLink = OriginalLink;
        this.Title = Title.replace("\"", "\\\"").trim();
        this.Emplacement = Emplacement;
        this.DatePublication = DatePublication;
        this.Description = Description.replace("\"", "\\\"").trim();
        this.Exigences = Exigences;
        this.Publisher = Publisher;
        this.NiveauEtude = NiveauEtude;
        this.TypeContrat = TypeContrat;
        this.Categorie = Categorie == null ? "" : Categorie.trim();
        this.Id = Current_Id++;
        Categories.add("\"" + this.Categorie + "\"");
    }

    public Job() {
    }

    public String toString() {
        return String.format(
                "Original Link : %s\nTitle : %s\nEmplacement : %s\nDate de Publication : %s\nExigences : %s\nDescription : %s\nPublisher : %s\n",
                OriginalLink, Title, Emplacement, DatePublication, Exigences, Description, (Publisher.length() <= 0) ? "Not found" : Publisher);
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

    public ArrayList<String> getExigences() {
        return Exigences;
    }

    public String getNiveauEtude() {
        return NiveauEtude;
    }

    public String getDescription() {
        return Description;
    }

    public String getPublisher() {
        return Publisher;
    }

    public String getTypeContrat() {
        return TypeContrat;
    }

    public String getCategorie() {
        return Categorie;
    }

    public int getId() {
        return Id;
    }

    public void setId(int id) {
        this.Id = id;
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

    public String getPredictedCategorie() {
        return PredictedCategorie;
    }

    public void setPredictedCategorie(String predictedCategorie) {
        this.PredictedCategorie = predictedCategorie;
    }

    public String getSkills() {
        return Skills;
    }

    public void setSkills(String skills) {
        this.Skills = skills;
    }

    public int getExperienceYears() {
        return ExperienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.ExperienceYears = experienceYears;
    }

    public String getSalary() {
        return Salary;
    }

    public void setSalary(String salary) {
        this.Salary = salary;
    }

    public String getScrapedAt() {
        return ScrapedAt;
    }

    public void setScrapedAt(String scrapedAt) {
        this.ScrapedAt = scrapedAt;
    }

    public static Set<String> cats(){
        return Categories;
    }
    public static void setCats(Set<String> cats){
        Categories = cats;
    }

    public static String arffHeader(){
        return String.format("""
                @relation \"Job\"
                @attribute Titre string
                @attribute Categorie %s
                @attribute Description string
                @attribute Type_contrat string
                @attribute Emplacement string
                @attribute Niveau_education string

                @data

        """, cats().toString().replace("[", "{").replace("]", "}"));
    }
    public String arffData(){
        String categorie = Categorie == null ? "" : Categorie.trim();
        return String.format("\"%s\", \"%s\", \"%s\", \"%s\", \"%s\", \"%s\"\n", Title, categorie, Description, TypeContrat, Emplacement, NiveauEtude);
    }
    public JSONObject getJson(){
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
        """
        , Title, Emplacement, OriginalLink, Description, NiveauEtude, TypeContrat, Categorie, Exigences);
        return new JSONObject(jsonBody);
    }

    public String getCSV(){
        String csvBody = String.format("""
            %s, %s, %s, %s, %s, %s
        """, Title, Emplacement, OriginalLink, Description, NiveauEtude, Exigences);
        return csvBody;
    }
    public static String csvHeader(){
        return "Title, Emplacement, Lien, Description, Exigences\n";
    }

}
