package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.service.ReservationServiceImpl;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test du pattern Observer sur ReservationService.
 * Vérifie que les logs EMAIL et SMS s'affichent bien
 * lors d'une confirmation et d'une annulation.
 *
 * Observer les logs dans la console :
 *  [EMAIL] Confirmation envoyée au client ...
 *  [SMS]   Confirmation envoyée au ...
 *  [EMAIL] Annulation notifiée au client ...
 *  [SMS]   Annulation notifiée au ...
 */
@SpringBootTest
class ReservationServiceTest {

    @Autowired
    private ReservationServiceImpl reservationService;

    // -------------------------------------------------------
    // Test 1 : Création → logs EMAIL + SMS de confirmation
    // -------------------------------------------------------
    @Test
    void testCreerReservation_notifieObservateurs() {
        // Arrange
        Client client = new Client();
        client.setNom("Ben Ali");
        client.setPrenom("Sami");
        client.setEmail("sami.benali@autoloc.tn");
        client.setTelephone("+21698123456");

        // Act
        Reservation reservation = reservationService.creerReservation(client);

        // Assert
        assertNotNull(reservation, "La réservation ne doit pas être null");
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        // → Observer les logs : [EMAIL] Confirmation ... et [SMS] Confirmation ...
        System.out.println("✅ Réservation créée avec statut : " + reservation.getStatut());
    }

    // -------------------------------------------------------
    // Test 2 : Annulation → logs EMAIL + SMS d'annulation
    // -------------------------------------------------------
    @Test
    void testAnnulerReservation_notifieObservateurs() {
        // Arrange : préparer une réservation confirmée en mémoire
        Client client = new Client();
        client.setNom("Trabelsi");
        client.setPrenom("Rim");
        client.setEmail("rim.trabelsi@autoloc.tn");
        client.setTelephone("+21655987654");

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setStatut(StatutReservation.CONFIRMEE);

        // Act
        Reservation annulee = reservationService.annulerReservation(reservation);

        // Assert
        assertEquals(StatutReservation.ANNULEE, annulee.getStatut());
        // → Observer les logs : [EMAIL] Annulation ... et [SMS] Annulation ...
        System.out.println("✅ Réservation annulée avec statut : " + annulee.getStatut());
    }
}
