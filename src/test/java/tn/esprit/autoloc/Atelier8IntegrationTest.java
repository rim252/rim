package tn.esprit.autoloc;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;

/**
 * Atelier 8 — Vérification complète des Query Methods (Partie I)
 * et des requêtes JPQL personnalisées & agrégations DTO (Partie II).
 */
@SpringBootTest
@Transactional
class Atelier8IntegrationTest {

    @Autowired private IAgenceRepository agenceRepository;
    @Autowired private IVehiculeRepository vehiculeRepository;
    @Autowired private IClientRepository clientRepository;
    @Autowired private IReservationRepository reservationRepository;
    @Autowired private IEmployeRepository employeRepository;
    @Autowired private IContratRepository contratRepository;
    @Autowired private IPaiementRepository paiementRepository;

    @Test
    void testPartie1_QueryMethodsVehiculeClientEmployeAgencePaiementReservation() {
        Agence tunis = creerAgence("AutoLoc Tunis Test8", "Tunis-Test8");
        Agence sfax = creerAgence("AutoLoc Sfax Test8", "Sfax-Test8");

        Vehicule v1 = creerVehicule("801-TN-01", "Peugeot", "208", CategorieVehicule.BERLINE,
                new BigDecimal("100.00"), StatutVehicule.DISPONIBLE, tunis);
        Vehicule v2 = creerVehicule("801-TN-02", "Renault", "Clio", CategorieVehicule.CITADINE,
                new BigDecimal("70.00"), StatutVehicule.LOUE, tunis);
        creerVehicule("801-TN-03", "Kia", "Sportage", CategorieVehicule.SUV,
                new BigDecimal("180.00"), StatutVehicule.DISPONIBLE, sfax);

        // Exercice 1 : Vehicule
        assertEquals(2, vehiculeRepository.findByAgenceVille("Tunis-Test8").size());
        assertTrue(vehiculeRepository.findByAgenceVille("VilleInexistante-Test8").isEmpty());

        assertEquals(1, vehiculeRepository.findByStatutAndAgence_IdAgence(StatutVehicule.DISPONIBLE, tunis.getIdAgence()).size());
        Page<Vehicule> pageDispo = vehiculeRepository.findByStatut(StatutVehicule.DISPONIBLE, PageRequest.of(0, 2));
        assertFalse(pageDispo.isEmpty());
        assertTrue(pageDispo.getSize() <= 2);

        assertEquals(1, vehiculeRepository.findByAgence_VilleAndCategorie("Tunis-Test8", CategorieVehicule.BERLINE).size());
        assertTrue(vehiculeRepository.existsByIdVehiculeAndStatut(v1.getIdVehicule(), StatutVehicule.DISPONIBLE));
        assertFalse(vehiculeRepository.existsByIdVehiculeAndStatut(v1.getIdVehicule(), StatutVehicule.LOUE));
        assertTrue(vehiculeRepository.countByStatut(StatutVehicule.DISPONIBLE) >= 2);
        assertFalse(vehiculeRepository.findByTarifJournalierLessThan(new BigDecimal("90.00")).isEmpty());
        assertFalse(vehiculeRepository.findByTarifJournalierGreaterThan(new BigDecimal("150.00")).isEmpty());

        List<Vehicule> tries = vehiculeRepository.findAllByOrderByTarifJournalierAsc();
        for (int i = 1; i < tries.size(); i++) {
            assertTrue(tries.get(i - 1).getTarifJournalier().compareTo(tries.get(i).getTarifJournalier()) <= 0);
        }

        // Exercice 2 : Client
        Client c1 = creerClient("Mansouri-Test8", "Nadia", "nadia.test8@autoloc.tn", "PERM-801");
        assertTrue(clientRepository.findByEmail("nadia.test8@autoloc.tn").isPresent());
        assertTrue(clientRepository.findByNumPermis("PERM-801").isPresent());
        assertEquals(1, clientRepository.findByNomContaining("Mansouri-Test8").size());
        assertTrue(clientRepository.existsByEmail("nadia.test8@autoloc.tn"));
        assertFalse(clientRepository.existsByEmail("inconnu.test8@autoloc.tn"));

        // Exercice 4 : Employe
        creerEmploye("Khelifi-Test8", "Amine", RoleEmploye.MANAGER, tunis);
        assertEquals(1, employeRepository.findByAgenceNom("AutoLoc Tunis Test8").size());
        assertEquals(1, employeRepository.findByAgence_IdAgenceAndRole(tunis.getIdAgence(), RoleEmploye.MANAGER).size());
        assertEquals(1, employeRepository.findByNomContaining("Khelifi-Test8").size());

        // Exercice 5 : Agence
        assertTrue(agenceRepository.findByVille("Tunis-Test8").isPresent());
        assertTrue(agenceRepository.findByNomContaining("Sfax Test8").isPresent());
        assertTrue(agenceRepository.findByVille("Inconnue-Test8").isEmpty());

        // Exercice 3 & 6 : Reservation & Paiement
        Reservation r1 = creerReservation(c1, v2, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 15), StatutReservation.CONFIRMEE, null);
        Contrat contrat = creerContrat(LocalDate.of(2026, 12, 9), new BigDecimal("500.00"), true);
        r1.setContrat(contrat);
        reservationRepository.save(r1);

        Paiement p1 = new Paiement();
        p1.setContrat(contrat);
        p1.setMontant(new BigDecimal("250.00"));
        p1.setDatePaiement(LocalDate.of(2026, 12, 10));
        p1.setModePaiement(ModePaiement.CARTE);
        paiementRepository.save(p1);

        assertEquals(1, reservationRepository.findByClientIdClient(c1.getIdClient()).size());
        assertEquals(1, reservationRepository.findByVehicule_IdVehiculeAndStatutNot(v2.getIdVehicule(), StatutReservation.ANNULEE).size());
        assertFalse(reservationRepository.findByStatut(StatutReservation.CONFIRMEE).isEmpty());
        assertFalse(reservationRepository.findByDateDebutBetween(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).isEmpty());
        assertFalse(reservationRepository.findByDateFinAfter(LocalDate.of(2026, 12, 14)).isEmpty());
        assertEquals(1, reservationRepository.findByStatutAndVehiculeAgenceIdAgence(StatutReservation.CONFIRMEE, tunis.getIdAgence()).size());
        assertTrue(reservationRepository.existsByVehicule_IdVehiculeAndStatut(v2.getIdVehicule(), StatutReservation.CONFIRMEE));

        assertEquals(1, paiementRepository.findByContrat_IdContrat(contrat.getIdContrat()).size());
        assertFalse(paiementRepository.findByDatePaiementBetween(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).isEmpty());
    }

    @Test
    void testPartie2_RequetesJPQL_Et_AgregationsDTO() {
        Agence tunis = creerAgence("Agence JPQL Tunis", "Tunis-JPQL");
        Agence sousse = creerAgence("Agence JPQL Sousse", "Sousse-JPQL");

        Vehicule vDispo = creerVehicule("901-TN-01", "BMW", "Serie 3", CategorieVehicule.BERLINE,
                new BigDecimal("180.00"), StatutVehicule.DISPONIBLE, tunis);
        Vehicule vReserve = creerVehicule("901-TN-02", "Audi", "A4", CategorieVehicule.BERLINE,
                new BigDecimal("190.00"), StatutVehicule.DISPONIBLE, tunis);
        Vehicule vAReleaser = creerVehicule("901-TN-03", "Mercedes", "C200", CategorieVehicule.BERLINE,
                new BigDecimal("210.00"), StatutVehicule.LOUE, sousse);

        Client cTop1 = creerClient("TopUn-JPQL", "Ali", "top1.jpql@autoloc.tn", "P-JPQL-1");
        Client cTop2 = creerClient("TopDeux-JPQL", "Sonia", "top2.jpql@autoloc.tn", "P-JPQL-2");

        // Réservation sur vReserve du 2026-12-01 au 2026-12-05
        Contrat contratValide = creerContrat(LocalDate.of(2026, 11, 25), new BigDecimal("950.00"), true);
        Contrat contratInvalide = creerContrat(LocalDate.of(2026, 11, 26), new BigDecimal("300.00"), false);

        creerReservation(cTop1, vReserve, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5),
                StatutReservation.CONFIRMEE, contratValide);
        creerReservation(cTop1, vDispo, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22),
                StatutReservation.ANNULEE, contratInvalide);

        // Réservation terminée sur vAReleaser au 2026-12-05
        Contrat contratSousse = creerContrat(LocalDate.of(2026, 11, 30), new BigDecimal("630.00"), true);
        creerReservation(cTop2, vAReleaser, LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 5),
                StatutReservation.CONFIRMEE, contratSousse);

        // Exercice 7.1 + 10 : Chevauchement, bornes, hors période
        // Chevauchement complet (12-02 à 12-04) : vDispo libre (réservation annulée ignorée), vReserve exclu
        List<Vehicule> chevauchant = vehiculeRepository.rechercherVehiculesDisponibles(
                "Tunis-JPQL", CategorieVehicule.BERLINE, LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 4));
        assertEquals(1, chevauchant.size());
        assertEquals(vDispo.getIdVehicule(), chevauchant.get(0).getIdVehicule());

        // Touche aux bornes (12-05 à 12-08) : vReserve exclu (chevauchement inclusif sur dateFin)
        List<Vehicule> borne = vehiculeRepository.rechercherVehiculesDisponibles(
                "Tunis-JPQL", CategorieVehicule.BERLINE, LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 8));
        assertEquals(1, borne.size());

        // Hors période (12-06 à 12-10) : vDispo et vReserve tous deux disponibles
        List<Vehicule> horsPeriode = vehiculeRepository.rechercherVehiculesDisponibles(
                "Tunis-JPQL", CategorieVehicule.BERLINE, LocalDate.of(2026, 12, 6), LocalDate.of(2026, 12, 10));
        assertEquals(2, horsPeriode.size());

        // Exercice 7.2 : Véhicules à releaser au 2026-12-05
        List<Vehicule> aReleaser = vehiculeRepository.trouverVehiculesAReleaser(LocalDate.of(2026, 12, 5));
        assertTrue(aReleaser.stream().anyMatch(v -> v.getIdVehicule().equals(vAReleaser.getIdVehicule())));

        // Exercice 8.1 : Top clients
        List<TopClientDTO> top = reservationRepository.topClients(PageRequest.of(0, 5));
        assertFalse(top.isEmpty());
        assertTrue(top.size() <= 5);
        for (int i = 1; i < top.size(); i++) {
            assertTrue(top.get(i - 1).nombreReservations() >= top.get(i).nombreReservations());
        }

        // Exercice 9.1 : Chiffre d'affaires par agence (uniquement contrats valides)
        List<ChiffreAffaireAgenceDTO> ca = contratRepository.chiffreAffaireParAgence();
        ChiffreAffaireAgenceDTO caTunis = ca.stream()
                .filter(dto -> dto.agenceId().equals(tunis.getIdAgence()))
                .findFirst()
                .orElseThrow();
        assertEquals(0, new BigDecimal("950.00").compareTo(caTunis.chiffreAffaires()));

        ChiffreAffaireAgenceDTO caSousse = ca.stream()
                .filter(dto -> dto.agenceId().equals(sousse.getIdAgence()))
                .findFirst()
                .orElseThrow();
        assertEquals(0, new BigDecimal("630.00").compareTo(caSousse.chiffreAffaires()));

        // Exercice 9.2 : Contrats arrivant à échéance proche
        List<Contrat> echeanceProche = contratRepository.trouverContratsAEcheanceProche(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 6));
        assertTrue(echeanceProche.stream().anyMatch(c -> c.getIdContrat().equals(contratValide.getIdContrat())));
        assertTrue(echeanceProche.stream().noneMatch(c -> c.getIdContrat().equals(contratInvalide.getIdContrat())));
    }

    private Agence creerAgence(String nom, String ville) {
        Agence a = new Agence();
        a.setNom(nom);
        a.setVille(ville);
        return agenceRepository.save(a);
    }

    private Vehicule creerVehicule(String immat, String marque, String modele, CategorieVehicule cat,
                                   BigDecimal tarif, StatutVehicule statut, Agence agence) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat);
        v.setMarque(marque);
        v.setModele(modele);
        v.setCategorie(cat);
        v.setTarifJournalier(tarif);
        v.setStatut(statut);
        v.setAgence(agence);
        return vehiculeRepository.save(v);
    }

    private Client creerClient(String nom, String prenom, String email, String numPermis) {
        Client c = new Client();
        c.setNom(nom);
        c.setPrenom(prenom);
        c.setEmail(email);
        c.setNumPermis(numPermis);
        c.setDateInscription(LocalDate.now());
        return clientRepository.save(c);
    }

    private Employe creerEmploye(String nom, String prenom, RoleEmploye role, Agence agence) {
        Employe e = new Employe();
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setRole(role);
        e.setAgence(agence);
        return employeRepository.save(e);
    }

    private Contrat creerContrat(LocalDate dateSignature, BigDecimal montant, boolean valide) {
        Contrat c = new Contrat();
        c.setDateSignature(dateSignature);
        c.setMontantTotal(montant);
        c.setValide(valide);
        return contratRepository.save(c);
    }

    private Reservation creerReservation(Client client, Vehicule vehicule, LocalDate debut, LocalDate fin,
                                         StatutReservation statut, Contrat contrat) {
        Reservation r = new Reservation();
        r.setClient(client);
        r.setVehicule(vehicule);
        r.setDateDebut(debut);
        r.setDateFin(fin);
        r.setStatut(statut);
        r.setContrat(contrat);
        return reservationRepository.save(r);
    }
}
