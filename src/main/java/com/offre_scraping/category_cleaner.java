package com.offre_scraping;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class category_cleaner {
    
    public static final Map<String, String> CATEGORY_MAP = new HashMap<>();
    public static final List<String> CATEGORIES = new ArrayList<>(Arrays.asList(
        "sante", "informatique", "commercial", "industrie", "administration", "btp", "logistique", "finance", "restauration", "marketing", "education", "droit", "immobilier", "securite", "agriculture", "automobile", "mode", "management"
    ));
    static{
        // -- MEDICAL -- 
        CATEGORY_MAP.put("sante", "sante");
        CATEGORY_MAP.put("medical", "sante");
        CATEGORY_MAP.put("biologie", "sante");
        CATEGORY_MAP.put("pharmacie", "sante");
        CATEGORY_MAP.put("infirmier", "sante");
        CATEGORY_MAP.put("orl", "sante");
        CATEGORY_MAP.put("dentisterie", "sante");
        CATEGORY_MAP.put("dentiste", "sante");
        CATEGORY_MAP.put("cardiologie", "sante");
        CATEGORY_MAP.put("maladies", "sante");
        CATEGORY_MAP.put("vasculaires", "sante");
        CATEGORY_MAP.put("chirurgie", "sante");
        CATEGORY_MAP.put("medecine", "sante");
        CATEGORY_MAP.put("anesthesie", "sante");
        CATEGORY_MAP.put("psychiatrie", "sante");
        CATEGORY_MAP.put("techniques de laboratoire", "sante");
        CATEGORY_MAP.put("kinesitherapie", "sante");
        CATEGORY_MAP.put("clinical", "sante");

        // --- IT ---
        CATEGORY_MAP.put("informatique", "informatique");
        CATEGORY_MAP.put("telecom", "informatique");
        CATEGORY_MAP.put("internet", "informatique");
        CATEGORY_MAP.put("offshoring", "informatique");
        CATEGORY_MAP.put("reseau", "informatique");
        CATEGORY_MAP.put("network", "informatique");

        // --- COMMERCIAL ---
        CATEGORY_MAP.put("commercial", "commercial");
        CATEGORY_MAP.put("vente", "commercial");
        CATEGORY_MAP.put("commerce", "commercial");
        CATEGORY_MAP.put("centre d'appels", "commercial");
        CATEGORY_MAP.put("grande distribution", "commercial");
        CATEGORY_MAP.put("client", "commercial");
        CATEGORY_MAP.put("clientele", "commercial");
        CATEGORY_MAP.put("business", "commercial");
        CATEGORY_MAP.put("import", "commercial");
        CATEGORY_MAP.put("receptionnaire", "commercial");
        CATEGORY_MAP.put("reception", "commercial");
        CATEGORY_MAP.put("caisse", "commercial");
        CATEGORY_MAP.put("declarent", "commercial");

        // --- INDUSTRY ---
        CATEGORY_MAP.put("industrie", "industrie");
        CATEGORY_MAP.put("production", "industrie");
        CATEGORY_MAP.put("maintenance", "industrie");
        CATEGORY_MAP.put("facilities", "industrie");
        CATEGORY_MAP.put("qualite", "industrie");
        CATEGORY_MAP.put("ingenierie", "industrie");
        CATEGORY_MAP.put("extraction", "industrie");
        CATEGORY_MAP.put("ferroviaire", "industrie");
        CATEGORY_MAP.put("aeronautique", "industrie");
        CATEGORY_MAP.put("regleur", "industrie");

        CATEGORY_MAP.put("juriste", "conseil");
        CATEGORY_MAP.put("conseiller", "conseil");

        // --- ADMIN / HR ---
        CATEGORY_MAP.put("accueil", "administration");
        CATEGORY_MAP.put("assistant", "administration");
        CATEGORY_MAP.put("assistante", "administration");
        CATEGORY_MAP.put("gestion", "administration");
        CATEGORY_MAP.put("ressources humaines", "administration");
        CATEGORY_MAP.put("ressources", "administration");
        CATEGORY_MAP.put("humaines", "administration");
        CATEGORY_MAP.put("rh", "administration");
        CATEGORY_MAP.put("recrutement", "administration");
        CATEGORY_MAP.put("direction", "administration");
        CATEGORY_MAP.put("directeur", "administration");
        CATEGORY_MAP.put("entreprise", "administration");
        CATEGORY_MAP.put("secretaire", "administration");
        CATEGORY_MAP.put("association", "administration");
        CATEGORY_MAP.put("administrative", "administration");

        // --- BTP ---
        CATEGORY_MAP.put("btp", "btp");
        CATEGORY_MAP.put("construction", "btp");
        CATEGORY_MAP.put("urbanisme", "btp");
        CATEGORY_MAP.put("moe", "btp");

        // --- LOGISTICS ---
        CATEGORY_MAP.put("transport", "logistique");
        CATEGORY_MAP.put("logistique", "logistique");
        CATEGORY_MAP.put("achat", "logistique");
        CATEGORY_MAP.put("import", "logistique");
        CATEGORY_MAP.put("chaufeur", "logistique");
        CATEGORY_MAP.put("magasinier", "logistique");
        CATEGORY_MAP.put("nomenclature", "logistique");
        CATEGORY_MAP.put("stock", "logistique");

        // --- FINANCE ---
        CATEGORY_MAP.put("banque", "finance");
        CATEGORY_MAP.put("assurance", "finance");
        CATEGORY_MAP.put("comptabilite", "finance");
        CATEGORY_MAP.put("comptable", "finance");

        // --- HOSPITALITY ---
        CATEGORY_MAP.put("hotellerie", "restauration");
        CATEGORY_MAP.put("restauration", "restauration");
        CATEGORY_MAP.put("cuisinier", "restauration");
        CATEGORY_MAP.put("tourisme", "restauration");

        // --- THE OTHERS  ---
        CATEGORY_MAP.put("marketing", "marketing");
        CATEGORY_MAP.put("communication", "marketing");
        CATEGORY_MAP.put("medias", "marketing");
        CATEGORY_MAP.put("infographiste", "marketing");
        
        CATEGORY_MAP.put("education", "education");
        CATEGORY_MAP.put("enseignement", "education");
        
        CATEGORY_MAP.put("droit", "droit");
        CATEGORY_MAP.put("juridique", "droit");
        
        CATEGORY_MAP.put("immobilier", "immobilier");
        CATEGORY_MAP.put("securite", "securite");
        CATEGORY_MAP.put("surveillance", "securite");
        CATEGORY_MAP.put("agriculture", "agriculture");
        CATEGORY_MAP.put("automobile", "automobile");
        CATEGORY_MAP.put("mode", "mode");

        CATEGORY_MAP.put("superviseur", "management");
        CATEGORY_MAP.put("coordinator", "management");

        CATEGORY_MAP.put("chimie", "chimie");


    }


    public static String clean_categorie(String text){
        if(text == null || text.trim().isEmpty()) return "autre";

        return CATEGORY_MAP.getOrDefault(text, "autre");
    }


}
