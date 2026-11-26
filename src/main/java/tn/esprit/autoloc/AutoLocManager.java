package tn.esprit.autoloc;

/**
 * VERSION 0 — Classe problématique (Atelier 6 - Partie 1)
 *
 * Problèmes identifiés :
 *  - Viole le SRP  : calcul du prix, création de contrat, notification, paiement dans une seule classe
 *  - Viole l'OCP   : pour ajouter un nouveau type de réservation il faut modifier cette classe
 *  - Viole le DIP  : dépendances directes sur des implémentations concrètes (System.out)
 */
public class AutoLocManager {

    public void louerVehicule(String typeReservation, int nombreJours, String clientEmail) {

        // ❌ Responsabilité 1 : Calcul du prix (devrait être dans une Strategy)
        double prix = 0;
        if (typeReservation.equals("LongDuree")) {
            prix = nombreJours * 120;
        } else if (typeReservation.equals("Weekend")) {
            prix = nombreJours * 180;
        } else if (typeReservation.equals("Standard")) {
            prix = nombreJours * 150;
        }
        // Si on ajoute "PleineSaison" → il faut modifier cette méthode → ❌ OCP violé

        // ❌ Responsabilité 2 : Création du contrat (devrait être dans ContratService)
        System.out.println("Contrat créé");
        System.out.println("Prix total : " + prix);

        // ❌ Responsabilité 3 : Notification (devrait être dans un Observer / NotificationService)
        envoyerEmail(clientEmail);

        // ❌ Responsabilité 4 : Enregistrement du paiement (devrait être dans PaiementService)
        enregistrerPaiement();

        // ❌ Responsabilité 5 : Persistence (devrait être dans le Repository)
        sauvegarderContrat();
    }

    private void envoyerEmail(String email) {
        System.out.println("Email envoyé à " + email);
    }

    private void envoyerSMS(String sms) {
        System.out.println("SMS envoyé à " + sms);
    }

    private void enregistrerPaiement() {
        System.out.println("Paiement enregistré");
    }

    private void sauvegarderContrat() {
        System.out.println("Contrat sauvegardé");
    }
}
