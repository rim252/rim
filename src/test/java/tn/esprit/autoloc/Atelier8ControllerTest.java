package tn.esprit.autoloc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.service.*;
import tn.esprit.autoloc.web.controller.*;
import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.web.validator.ReservationRequestValidator;

/**
 * Tests MockMvc des endpoints REST de l'Atelier 8 (Partie I et Partie II).
 */
class Atelier8ControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        VehiculeDTO vehicule = VehiculeDTO.builder()
                .id(1L)
                .immatriculation("200-TN-100")
                .marque("Peugeot")
                .modele("508")
                .categorie(CategorieVehicule.BERLINE)
                .tarifJournalier(new BigDecimal("140.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .agenceId(1L)
                .build();

        ClientDTO client = ClientDTO.builder()
                .id(1L)
                .nom("Ben Ali")
                .prenom("Ahmed")
                .email("ahmed@autoloc.tn")
                .numPermis("P-100")
                .build();

        AgenceDTO agence = AgenceDTO.builder()
                .id(1L)
                .nom("AutoLoc Tunis")
                .ville("Tunis")
                .build();

        EmployeDTO employe = EmployeDTO.builder()
                .id(1L)
                .nom("Gharbi")
                .prenom("Karim")
                .role(RoleEmploye.MANAGER)
                .agenceId(1L)
                .build();

        ReservationResponseDTO reservation = ReservationResponseDTO.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2026, 12, 1))
                .dateFin(LocalDate.of(2026, 12, 5))
                .statut(StatutReservation.CONFIRMEE)
                .clientId(1L)
                .vehiculeId(1L)
                .build();

        PaiementDTO paiement = PaiementDTO.builder()
                .id(1L)
                .montant(new BigDecimal("250.00"))
                .datePaiement(LocalDate.of(2026, 12, 1))
                .modePaiement(ModePaiement.CARTE)
                .contratId(1L)
                .build();

        ContratDTO contrat = ContratDTO.builder()
                .id(1L)
                .dateSignature(LocalDate.of(2026, 11, 30))
                .montantTotal(new BigDecimal("700.00"))
                .valide(true)
                .reservationId(1L)
                .build();

        IVehiculeService vehiculeService = proxy(IVehiculeService.class, (method, args) -> switch (method) {
            case "findByAgenceVille", "findByStatutAndAgenceId", "findByAgenceVilleAndCategorie",
                 "findByTarifJournalierLessThan", "findByTarifJournalierGreaterThan",
                 "findAllByOrderByTarifJournalierAsc", "rechercherVehiculesDisponibles",
                 "trouverVehiculesAReleaser" -> List.of(vehicule);
            case "findByStatut" -> new PageImpl<>(List.of(vehicule), (Pageable) args[1], 1);
            case "existsByIdAndStatut" -> true;
            case "countByStatut" -> 3L;
            default -> null;
        });

        IReservationService reservationService = proxy(IReservationService.class, (method, args) -> switch (method) {
            case "findByClientId", "findByVehiculeIdAndStatutNot", "findByStatut",
                 "findByDateDebutBetween", "findByDateFinAfter",
                 "findByStatutAndVehiculeAgenceId" -> List.of(reservation);
            case "existsByVehiculeIdAndStatut" -> true;
            case "topClients" -> List.of(new TopClientDTO(1L, "Ben Ali", "Ahmed", 4L));
            default -> null;
        });

        IContratService contratService = proxy(IContratService.class, (method, args) -> switch (method) {
            case "chiffreAffaireParAgence" ->
                    List.of(new ChiffreAffaireAgenceDTO(1L, "AutoLoc Tunis", new BigDecimal("1500.00")));
            case "trouverContratsAEcheanceProche" -> List.of(contrat);
            default -> null;
        });

        IClientService clientService = proxy(IClientService.class, (method, args) -> switch (method) {
            case "findByEmail", "findByNumPermis" -> client;
            case "findByNomContaining" -> List.of(client);
            case "existsByEmail" -> true;
            default -> null;
        });

        IAgenceService agenceService = proxy(IAgenceService.class, (method, args) -> switch (method) {
            case "findByVille", "findByNomContaining" -> agence;
            default -> null;
        });

        IEmployeService employeService = proxy(IEmployeService.class, (method, args) -> switch (method) {
            case "findByAgenceNom", "findByAgenceIdAndRole", "findByNomContaining" -> List.of(employe);
            default -> null;
        });

        IPaiementService paiementService = proxy(IPaiementService.class, (method, args) -> switch (method) {
            case "findByContratId", "findByDatePaiementBetween" -> List.of(paiement);
            default -> null;
        });

        mockMvc = MockMvcBuilders.standaloneSetup(
                        new VehiculeController(vehiculeService),
                        new ReservationController(reservationService, contratService, new ReservationRequestValidator()),
                        new ClientController(clientService),
                        new AgenceController(agenceService),
                        new EmployeController(employeService),
                        new PaiementController(paiementService),
                        new ContratController(contratService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void testEndpointsVehiculePartie1Et2() throws Exception {
        mockMvc.perform(get("/api/vehicules/ville").param("ville", "Tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].immatriculation").value("200-TN-100"));

        mockMvc.perform(get("/api/vehicules/statut")
                        .param("statut", "DISPONIBLE").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].statut").value("DISPONIBLE"))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/vehicules/recherche/statut")
                        .param("statut", "DISPONIBLE").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));

        mockMvc.perform(get("/api/vehicules/recherche")
                        .param("ville", "Tunis").param("categorie", "BERLINE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categorie").value("BERLINE"));

        mockMvc.perform(get("/api/vehicules/agence/1/statut").param("statut", "DISPONIBLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].agenceId").value(1));

        mockMvc.perform(get("/api/vehicules/1/exists-statut").param("statut", "DISPONIBLE"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(get("/api/vehicules/count-statut").param("statut", "DISPONIBLE"))
                .andExpect(status().isOk())
                .andExpect(content().string("3"));

        mockMvc.perform(get("/api/vehicules/tarif-inferieur").param("tarif", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/vehicules/tarif-superieur").param("tarif", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/vehicules/trier-tarif"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/vehicules/disponibles")
                        .param("ville", "Tunis")
                        .param("categorie", "BERLINE")
                        .param("dateDebut", "2026-12-01")
                        .param("dateFin", "2026-12-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categorie").value("BERLINE"));

        mockMvc.perform(get("/api/vehicules/a-releaser").param("aujourdhui", "2026-12-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void testEndpointsReservationsClientAgenceEmployePaiementContrat() throws Exception {
        mockMvc.perform(get("/api/reservations/top-clients").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientId").value(1))
                .andExpect(jsonPath("$[0].nombreReservations").value(4));

        mockMvc.perform(get("/api/reservations/top-clients").param("limit", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/reservations/chiffre-affaires-agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomAgence").value("AutoLoc Tunis"))
                .andExpect(jsonPath("$[0].chiffreAffaires").value(1500.00));

        mockMvc.perform(get("/api/reservations/chiffre-affaires/agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].agenceId").value(1));

        mockMvc.perform(get("/api/reservations/client/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientId").value(1));

        mockMvc.perform(get("/api/reservations/statut").param("statut", "CONFIRMEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].statut").value("CONFIRMEE"));

        mockMvc.perform(get("/api/reservations/periode")
                        .param("debut", "2026-12-01").param("fin", "2026-12-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/reservations/apres").param("date", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/reservations/agence/1/statut").param("statut", "CONFIRMEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/reservations/vehicule/1/exclure-statut").param("statut", "ANNULEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/reservations/vehicule/1/exists-statut").param("statut", "CONFIRMEE"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(get("/api/clients/email").param("email", "ahmed@autoloc.tn"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ahmed@autoloc.tn"));

        mockMvc.perform(get("/api/clients/permis").param("numPermis", "P-100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numPermis").value("P-100"));

        mockMvc.perform(get("/api/clients/recherche").param("nom", "Ben"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Ben Ali"));

        mockMvc.perform(get("/api/clients/exists").param("email", "ahmed@autoloc.tn"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(get("/api/agences/ville").param("ville", "Tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ville").value("Tunis"));

        mockMvc.perform(get("/api/agences/recherche").param("nom", "AutoLoc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("AutoLoc Tunis"));

        mockMvc.perform(get("/api/employes/agence").param("nomAgence", "AutoLoc Tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Gharbi"));

        mockMvc.perform(get("/api/employes/agence/1/role").param("role", "MANAGER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("MANAGER"));

        mockMvc.perform(get("/api/employes/recherche").param("nom", "Gharbi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Gharbi"));

        mockMvc.perform(get("/api/paiements/contrat/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contratId").value(1));

        mockMvc.perform(get("/api/paiements/periode")
                        .param("debut", "2026-12-01").param("fin", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/contrats/chiffre-affaires-agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].chiffreAffaires").value(1500.00));

        mockMvc.perform(get("/api/contrats/echeance-proche")
                        .param("aujourdhui", "2026-12-01").param("dateLimite", "2026-12-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].valide").value(true));
    }

    @FunctionalInterface
    private interface StubDispatch {
        Object invoke(String methodName, Object[] args);
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> iface, StubDispatch dispatch) {
        return (T) Proxy.newProxyInstance(
                iface.getClassLoader(),
                new Class<?>[]{iface},
                (proxy, method, args) -> dispatch.invoke(method.getName(), args));
    }
}
