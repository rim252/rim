package tn.esprit.autoloc;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.service.*;
import tn.esprit.autoloc.web.dto.*;

/**
 * Atelier 7 - Partie 1.5 : Contrôles et tests d'affectation et désaffectation
 */
@SpringBootTest
@Transactional
class AffectationServiceTest {

    private static final Long ID_INEXISTANT = 99999L;

    @Autowired private IVehiculeService vehiculeService;
    @Autowired private IEmployeService employeService;
    @Autowired private IAgenceService agenceService;

    @Autowired private IVehiculeRepository vehiculeRepository;
    @Autowired private IEmployeRepository employeRepository;
    @Autowired private IAgenceRepository agenceRepository;

    // ── 1. Affectation d'un véhicule à une agence existante ──────────────────
    @Test
    void testAffecterVehiculeAAgenceExistante() {
        AgenceDTO agence = agenceService.creer(AgenceDTO.builder()
                .nom("Agence Nord")
                .ville("Bizerte")
                .build());

        VehiculeDTO vehicule = vehiculeService.creer(VehiculeDTO.builder()
                .immatriculation("111-TN-01")
                .marque("Peugeot")
                .modele("208")
                .categorie(CategorieVehicule.values()[0])
                .tarifJournalier(new BigDecimal("70.00"))
                .build());

        vehiculeService.affecterVehiculeAAgence(vehicule.getId(), agence.getId());

        Vehicule updated = vehiculeRepository.findById(vehicule.getId()).orElseThrow();
        assertNotNull(updated.getAgence());
        assertEquals(agence.getId(), updated.getAgence().getIdAgence());
    }

    // ── 2. Affectation avec identifiants inexistants ─────────────────────────
    @Test
    void testAffecterVehiculeIdentifiantInexistant() {
        AgenceDTO agence = agenceService.creer(AgenceDTO.builder()
                .nom("Agence Sud")
                .ville("Sousse")
                .build());
        Long agenceId = agence.getId();

        // Véhicule inexistant
        assertThrows(ResourceNotFoundException.class, () ->
                vehiculeService.affecterVehiculeAAgence(ID_INEXISTANT, agenceId));

        // Agence inexistante
        VehiculeDTO vehicule = vehiculeService.creer(VehiculeDTO.builder()
                .immatriculation("222-TN-02")
                .marque("Toyota")
                .modele("Yaris")
                .categorie(CategorieVehicule.values()[0])
                .tarifJournalier(new BigDecimal("90.00"))
                .build());
        Long vehiculeId = vehicule.getId();

        assertThrows(ResourceNotFoundException.class, () ->
                vehiculeService.affecterVehiculeAAgence(vehiculeId, ID_INEXISTANT));
    }

    // ── 3. Transfert d'un véhicule d'une agence vers une autre ──────────────
    @Test
    void testTransfertVehiculeEntreAgences() {
        AgenceDTO agence1 = agenceService.creer(AgenceDTO.builder().nom("Agence 1").ville("Tunis").build());
        AgenceDTO agence2 = agenceService.creer(AgenceDTO.builder().nom("Agence 2").ville("Sfax").build());

        VehiculeDTO vehicule = vehiculeService.creer(VehiculeDTO.builder()
                .immatriculation("333-TN-03")
                .marque("Volkswagen")
                .modele("Golf")
                .categorie(CategorieVehicule.values()[0])
                .tarifJournalier(new BigDecimal("100.00"))
                .build());

        // Première affectation à Agence 1
        vehiculeService.affecterVehiculeAAgence(vehicule.getId(), agence1.getId());
        assertEquals(agence1.getId(), vehiculeRepository.findById(vehicule.getId()).orElseThrow().getAgence().getIdAgence());

        // Transfert vers Agence 2
        vehiculeService.affecterVehiculeAAgence(vehicule.getId(), agence2.getId());
        assertEquals(agence2.getId(), vehiculeRepository.findById(vehicule.getId()).orElseThrow().getAgence().getIdAgence());
    }

    // ── 4. Désaffectation d'un véhicule et vérification de la clé étrangère ──
    @Test
    void testDesaffecterVehicule() {
        AgenceDTO agence = agenceService.creer(AgenceDTO.builder().nom("Agence Lac").ville("Tunis").build());
        VehiculeDTO vehicule = vehiculeService.creer(VehiculeDTO.builder()
                .immatriculation("444-TN-04")
                .marque("Fiat")
                .modele("Punto")
                .categorie(CategorieVehicule.values()[0])
                .tarifJournalier(new BigDecimal("60.00"))
                .build());

        vehiculeService.affecterVehiculeAAgence(vehicule.getId(), agence.getId());
        assertNotNull(vehiculeRepository.findById(vehicule.getId()).orElseThrow().getAgence());

        // Désaffectation
        vehiculeService.desaffecterVehiculeDeAgence(vehicule.getId());
        assertNull(vehiculeRepository.findById(vehicule.getId()).orElseThrow().getAgence(),
                "La clé étrangère agence_id en base doit être NULL après désaffectation");
    }

    // ── 5. Mêmes tests pour un employé (affectation / transfert / désaffectation) ──
    @Test
    void testAffectationEtDesaffectationEmploye() {
        AgenceDTO agence1 = agenceService.creer(AgenceDTO.builder().nom("Agence Centre").ville("Tunis").build());
        AgenceDTO agence2 = agenceService.creer(AgenceDTO.builder().nom("Agence Marsa").ville("Tunis").build());

        EmployeDTO employe = employeService.creer(EmployeDTO.builder()
                .nom("Mansour")
                .prenom("Ali")
                .role(RoleEmploye.values()[0])
                .build());

        // 1. Affectation
        employeService.affecterEmployeAAgence(employe.getId(), agence1.getId());
        assertEquals(agence1.getId(), employeRepository.findById(employe.getId()).orElseThrow().getAgence().getIdAgence());

        // 2. Transfert
        employeService.affecterEmployeAAgence(employe.getId(), agence2.getId());
        assertEquals(agence2.getId(), employeRepository.findById(employe.getId()).orElseThrow().getAgence().getIdAgence());

        // 3. Désaffectation
        employeService.desaffecterEmployeDeAgence(employe.getId());
        assertNull(employeRepository.findById(employe.getId()).orElseThrow().getAgence(),
                "La clé étrangère agence_id doit être NULL après désaffectation de l'employé");

        // 4. Inexistant
        Long agence1Id = agence1.getId();
        Long employeId = employe.getId();

        assertThrows(ResourceNotFoundException.class, () ->
                employeService.affecterEmployeAAgence(ID_INEXISTANT, agence1Id));
        assertThrows(ResourceNotFoundException.class, () ->
                employeService.affecterEmployeAAgence(employeId, ID_INEXISTANT));
    }
}