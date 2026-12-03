package com.offre_scraping;

public class Site {
    protected static void printJob(Job j, String SITE_LINK) {
        System.out.println("\u001b[2J\u001b[H-----------------------------------------------------");
        System.out.println(" \u001b[2mLink : " + (SITE_LINK + j.getOriginalLink()) + "\u001b[0m");
        System.out.println("Titre :" + j.getTitle());
        System.out.println("Categorie : " + j.getCategorie());
        System.out.println("Contrat : " + j.getTypeContrat());
        System.out.println("Niveau d'education : " + j.getNiveauEtude());
        System.out.println("Ville : " + j.getEmplacement());
        System.out.println("Description : " + j.getDescription());
    }
}
