package tn.esprit.autoloc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gère la location d'un véhicule : calcul du prix, contrat,
 * notification, paiement et sauvegarde.
 */
public class AutoLocManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(AutoLocManager.class);

    private static final String TYPE_LONGUE_DUREE = "LongDuree";
    private static final String TYPE_WEEKEND = "Weekend";
    private static final String TYPE_STANDARD = "Standard";

    private static final double TARIF_LONGUE_DUREE = 120.0;
    private static final double TARIF_WEEKEND = 180.0;
    private static final double TARIF_STANDARD = 150.0;

    public void louerVehicule(String typeReservation, int nombreJours, String clientEmail) {

        double prix = calculerPrix(typeReservation, nombreJours);

        LOGGER.info("Contrat créé");
        LOGGER.info("Prix total : {}", prix);

        envoyerEmail(clientEmail);
        enregistrerPaiement();
        sauvegarderContrat();
    }

    private double calculerPrix(String typeReservation, int nombreJours) {
        if (TYPE_LONGUE_DUREE.equals(typeReservation)) {
            return nombreJours * TARIF_LONGUE_DUREE;
        }
        if (TYPE_WEEKEND.equals(typeReservation)) {
            return nombreJours * TARIF_WEEKEND;
        }
        if (TYPE_STANDARD.equals(typeReservation)) {
            return nombreJours * TARIF_STANDARD;
        }
        return 0.0;
    }

    private void envoyerEmail(String email) {
        LOGGER.info("Email envoyé à {}", email);
    }

    private void enregistrerPaiement() {
        LOGGER.info("Paiement enregistré");
    }

    private void sauvegarderContrat() {
        LOGGER.info("Contrat sauvegardé");
    }
}