package com.offre_scraping;

import java.util.HashMap;
import java.util.Map;

public class category_cleaner {
    
    private static final Map<String, String> CATEGORY_MAP = new HashMap<>();

    static{
        // -- MEDICAL -- 
        CATEGORY_MAP.put("sante", "sante");
        CATEGORY_MAP.put("medical", "sante");
        CATEGORY_MAP.put("biologie", "sante");
        CATEGORY_MAP.put("pharmacie", "sante");
        CATEGORY_MAP.put("orl", "sante");
        CATEGORY_MAP.put("dentisterie esthetique", "sante");
        CATEGORY_MAP.put("cardiologie et maladies vasculaires", "sante");
        CATEGORY_MAP.put("chirurgie viscerale", "sante");
        CATEGORY_MAP.put("medecine generale", "sante");
        CATEGORY_MAP.put("anesthesie", "sante");
        CATEGORY_MAP.put("psychiatrie", "sante");
        CATEGORY_MAP.put("techniques de laboratoire", "sante");
        CATEGORY_MAP.put("kinesitherapie", "sante");

        // --- IT ---
        CATEGORY_MAP.put("informatique", "informatique");
        CATEGORY_MAP.put("telecom", "informatique");
        CATEGORY_MAP.put("internet", "informatique");
        CATEGORY_MAP.put("offshoring", "informatique");

        // --- COMMERCIAL ---
        CATEGORY_MAP.put("commercial", "commercial");
        CATEGORY_MAP.put("vente", "commercial");
        CATEGORY_MAP.put("commerce", "commercial");
        CATEGORY_MAP.put("centre d'appels", "commercial");
        CATEGORY_MAP.put("grande distribution", "commercial");

        // --- INDUSTRY ---
        CATEGORY_MAP.put("industrie", "industrie");
        CATEGORY_MAP.put("production", "industrie");
        CATEGORY_MAP.put("maintenance", "industrie");
        CATEGORY_MAP.put("qualite", "industrie");
        CATEGORY_MAP.put("ingenierie", "industrie");
        CATEGORY_MAP.put("extraction", "industrie");
        CATEGORY_MAP.put("ferroviaire", "industrie");
        CATEGORY_MAP.put("aeronautique", "industrie");

        // --- ADMIN / HR ---
        CATEGORY_MAP.put("accueil", "administration");
        CATEGORY_MAP.put("assistant", "administration");
        CATEGORY_MAP.put("gestion", "administration");
        CATEGORY_MAP.put("ressources humaines", "administration");
        CATEGORY_MAP.put("rh", "administration");
        CATEGORY_MAP.put("recrutement", "administration");
        CATEGORY_MAP.put("direction", "administration");
        CATEGORY_MAP.put("entreprise", "administration");

        // --- BTP ---
        CATEGORY_MAP.put("btp", "btp");
        CATEGORY_MAP.put("construction", "btp");
        CATEGORY_MAP.put("urbanisme", "btp");

        // --- LOGISTICS ---
        CATEGORY_MAP.put("transport", "logistique");
        CATEGORY_MAP.put("logistique", "logistique");
        CATEGORY_MAP.put("achat", "logistique");
        CATEGORY_MAP.put("import", "logistique");
        CATEGORY_MAP.put("chaufeur", "logistique");

        // --- FINANCE ---
        CATEGORY_MAP.put("banque", "finance");
        CATEGORY_MAP.put("assurance", "finance");
        CATEGORY_MAP.put("comptabilite", "finance");

        // --- HOSPITALITY ---
        CATEGORY_MAP.put("hotellerie", "restauration");
        CATEGORY_MAP.put("restauration", "restauration");
        CATEGORY_MAP.put("cuisinier", "restauration");
        CATEGORY_MAP.put("tourisme", "restauration");

        // --- THE OTHERS  ---
        CATEGORY_MAP.put("marketing", "marketing");
        CATEGORY_MAP.put("communication", "marketing");
        CATEGORY_MAP.put("medias", "marketing");
        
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

    }


    public static String clean_categorie(String text){
        if(text == null || text.trim().isEmpty()) return "autre";

        return CATEGORY_MAP.getOrDefault(text, "autre");
    }


}
