package tn.esprit.autoloc;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.service.*;
import tn.esprit.autoloc.web.dto.*;

@SpringBootTest
class ServiceTests {

    @Autowired private IAgenceService agenceService;
    @Autowired private IClientService clientService;
    @Autowired private IVehiculeService vehiculeService;
    @Autowired private IEmployeService employeService;
    @Autowired private IEquipementService equipementService;
    @Autowired private IMaintenanceService maintenanceService;

    @Autowired private IAgenceRepository agenceRepository;
    @Autowired private IClientRepository clientRepository;
    @Autowired private IVehiculeRepository vehiculeRepository;
    @Autowired private IEmployeRepository employeRepository;
    @Autowired private IEquipementRepository equipementRepository;
    @Autowired private IMaintenanceRepository maintenanceRepository;

    // ---------- Partie 2 : AgenceService ----------
    @Test
    void testAgenceService() {
        long avant = agenceRepository.count();

        AgenceDTO agence = AgenceDTO.builder()
                .nom("Agence Tunis Centre")
                .ville("Tunis")
                .adresse("10 Avenue Habib Bourguiba")
                .telephone("71000000")
                .build();

        AgenceDTO saved = agenceService.creer(agence);
        assertNotNull(saved);
        assertNotNull(saved.getId());
        Long idAgence = saved.getId();
        System.out.println("Agence enregistrée : id=" + idAgence + ", nom=" + saved.getNom());

        System.out.println("--- findAll ---");
        agenceService.findAll().forEach(a ->
                System.out.println(a.getId() + " | " + a.getNom() + " | " + a.getVille()));

        AgenceDTO trouvee = agenceService.findById(idAgence);
        assertEquals("Agence Tunis Centre", trouvee.getNom());
        System.out.println("findById : " + trouvee.getNom());

        // update
        AgenceDTO modif = AgenceDTO.builder()
                .nom("Agence Tunis Lac")
                .ville("Tunis")
                .adresse("Les Berges du Lac")
                .telephone("71111111")
                .build();
        AgenceDTO maj = agenceService.update(idAgence, modif);
        assertEquals("Agence Tunis Lac", maj.getNom());
        System.out.println("update : " + maj.getNom());

        assertEquals(avant + 1, agenceRepository.count());
        System.out.println("Nombre d'agences : " + agenceRepository.count());

        agenceService.deleteById(idAgence);
        assertFalse(agenceRepository.existsById(idAgence));
        assertThrows(ResourceNotFoundException.class,
                () -> agenceService.findById(idAgence));
        assertEquals(avant, agenceRepository.count());
        System.out.println("Agence supprimée, elle n'existe plus.");
    }

    // ---------- Partie 3 : ClientService ----------
    @Test
    void testClientService() {
        long avant = clientRepository.count();

        ClientDTO c1 = ClientDTO.builder()
                .nom("Ben Ali")
                .prenom("Ahmed")
                .email("ahmed.benali@test.tn")
                .telephone("20111111")
                .numPermis("P-1001")
                .dateInscription(LocalDate.now())
                .build();

        ClientDTO c2 = ClientDTO.builder()
                .nom("Trabelsi")
                .prenom("Sarra")
                .email("sarra.trabelsi@test.tn")
                .telephone("20222222")
                .numPermis("P-1002")
                .dateInscription(LocalDate.now())
                .build();

        ClientDTO s1 = clientService.creer(c1);
        ClientDTO s2 = clientService.creer(c2);
        assertNotNull(s1.getId());
        assertNotNull(s2.getId());
        assertNotEquals(s1.getId(), s2.getId());
        Long idClient1 = s1.getId();
        Long idClient2 = s2.getId();
        System.out.println("Clients enregistrés : " + idClient1 + " et " + idClient2);

        System.out.println("--- findAll ---");
        clientService.findAll().forEach(c ->
                System.out.println(c.getId() + " | " + c.getNom() + " " + c.getPrenom()
                        + " | " + c.getEmail()));

        ClientDTO trouve = clientService.findById(idClient1);
        assertEquals("Ben Ali", trouve.getNom());
        System.out.println("findById : " + trouve.getNom() + " " + trouve.getPrenom());

        // update
        ClientDTO maj = ClientDTO.builder()
                .nom("Ben Ali")
                .prenom("Ahmed")
                .email("ahmed.nouveau@test.tn")
                .telephone("20999999")
                .numPermis("P-1001")
                .dateInscription(LocalDate.now())
                .build();
        ClientDTO majClient = clientService.update(idClient1, maj);
        assertEquals("ahmed.nouveau@test.tn", majClient.getEmail());
        System.out.println("update email : " + majClient.getEmail());

        assertEquals(avant + 2, clientRepository.count());
        System.out.println("Nombre de clients : " + clientRepository.count());

        clientService.deleteById(idClient1);
        clientService.deleteById(idClient2);
        assertFalse(clientRepository.existsById(idClient1));
        assertFalse(clientRepository.existsById(idClient2));
        assertEquals(avant, clientRepository.count());
        System.out.println("Clients supprimés.");
    }

    // ---------- Partie 4 : VehiculeService ----------
    @Test
    void testVehiculeService() {
        long avant = vehiculeRepository.count();

        VehiculeDTO v = VehiculeDTO.builder()
                .immatriculation("123-TN-456")
                .marque("Renault")
                .modele("Clio")
                .categorie(CategorieVehicule.values()[0])
                .tarifJournalier(new BigDecimal("80.00"))
                .statut(StatutVehicule.values()[0])
                .build();

        VehiculeDTO saved = vehiculeService.creer(v);
        assertNotNull(saved.getId());
        System.out.println("Véhicule enregistré : id=" + saved.getId()
                + ", " + saved.getMarque() + " " + saved.getModele());

        System.out.println("--- findAll ---");
        vehiculeService.findAll().forEach(x ->
                System.out.println(x.getId() + " | " + x.getImmatriculation()
                        + " | " + x.getMarque() + " " + x.getModele()
                        + " | " + x.getTarifJournalier()));

        VehiculeDTO trouve = vehiculeService.findById(saved.getId());
        assertEquals("Renault", trouve.getMarque());
        System.out.println("findById : " + trouve.getMarque() + " " + trouve.getModele());

        assertEquals(avant + 1, vehiculeRepository.count());
        System.out.println("Nombre de véhicules : " + vehiculeRepository.count());

        vehiculeService.deleteById(saved.getId());
        assertFalse(vehiculeRepository.existsById(saved.getId()));
        assertEquals(avant, vehiculeRepository.count());
        System.out.println("Véhicule supprimé.");
    }

    // ---------- Partie 5 : EmployeService, Equipement, Maintenance ----------
    @Test
    void testEmployeService() {
        EmployeDTO e = EmployeDTO.builder()
                .nom("Gharbi")
                .prenom("Karim")
                .role(RoleEmploye.values()[0])
                .build();

        EmployeDTO saved = employeService.creer(e);
        assertNotNull(saved.getId());
        System.out.println("Employé créé : " + saved.getId() + " " + saved.getNom());

        assertEquals("Gharbi", employeService.findById(saved.getId()).getNom());
        System.out.println("findAll : " + employeService.findAll().size() + " employé(s)");

        assertTrue(employeRepository.existsById(saved.getId()));
        employeService.deleteById(saved.getId());
        assertFalse(employeRepository.existsById(saved.getId()));
        System.out.println("Employé supprimé, existsById = " + employeRepository.existsById(saved.getId()));
    }

    @Test
    void testEquipementService() {
        Equipement eq = new Equipement();
        eq.setLibelle("GPS");

        Equipement saved = equipementService.create(eq);
        assertNotNull(saved.getIdEquipement());
        System.out.println("Équipement créé : " + saved.getIdEquipement() + " " + saved.getLibelle());

        assertEquals("GPS", equipementService.findById(saved.getIdEquipement()).getLibelle());
        System.out.println("findAll : " + equipementService.findAll().size() + " équipement(s)");

        assertTrue(equipementRepository.existsById(saved.getIdEquipement()));
        equipementService.deleteById(saved.getIdEquipement());
        assertFalse(equipementRepository.existsById(saved.getIdEquipement()));
        System.out.println("Équipement supprimé, existsById = " + equipementRepository.existsById(saved.getIdEquipement()));
    }

    @Test
    void testMaintenanceService() {
        Maintenance m = new Maintenance();
        m.setDateDebut(LocalDate.now());
        m.setDateFin(LocalDate.now().plusDays(2));
        m.setDescription("Vidange et contrôle des freins");

        Maintenance saved = maintenanceService.create(m);
        assertNotNull(saved.getIdMaintenance());
        System.out.println("Maintenance créée : " + saved.getIdMaintenance() + " " + saved.getDescription());

        assertEquals("Vidange et contrôle des freins",
                maintenanceService.findById(saved.getIdMaintenance()).getDescription());
        System.out.println("findAll : " + maintenanceService.findAll().size() + " maintenance(s)");

        // règle de gestion : dateFin avant dateDebut refusée
        Maintenance invalide = new Maintenance();
        invalide.setDateDebut(LocalDate.now());
        invalide.setDateFin(LocalDate.now().minusDays(1));
        assertThrows(IllegalArgumentException.class, () -> maintenanceService.create(invalide));

        assertTrue(maintenanceRepository.existsById(saved.getIdMaintenance()));
        maintenanceService.deleteById(saved.getIdMaintenance());
        assertFalse(maintenanceRepository.existsById(saved.getIdMaintenance()));
        System.out.println("Maintenance supprimée, existsById = " + maintenanceRepository.existsById(saved.getIdMaintenance()));
    }
}
