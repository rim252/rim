package tn.esprit.autoloc;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.web.validator.ReservationRequestValidator;

/**
 * Atelier 7 - Partie 5.6 : Tests de validation (Bean Validation + Validateur personnalisé)
 */
class ValidationTest {

    private Validator validator;
    private ReservationRequestValidator reservationValidator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
        reservationValidator = new ReservationRequestValidator();
    }

    // ── 1. Créer un client avec un email invalide : la requête doit être rejetée ──
    @Test
    void testClientEmailInvalide() {
        ClientDTO client = ClientDTO.builder()
                .nom("Ben Salah")
                .prenom("Ines")
                .email("email-invalide-sans-arobase")
                .build();

        Set<ConstraintViolation<ClientDTO>> violations = validator.validate(client);
        assertFalse(violations.isEmpty(), "Un client avec un email invalide doit générer une violation");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    // ── 2. Créer un véhicule sans immatriculation : la requête doit être rejetée ──
    @Test
    void testVehiculeSansImmatriculation() {
        VehiculeDTO vehicule = VehiculeDTO.builder()
                .immatriculation("") // vide
                .marque("BMW")
                .modele("Serie 3")
                .categorie(CategorieVehicule.values()[0])
                .tarifJournalier(new BigDecimal("150.00"))
                .build();

        Set<ConstraintViolation<VehiculeDTO>> violations = validator.validate(vehicule);
        assertFalse(violations.isEmpty(), "Un véhicule sans immatriculation doit être rejeté");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("immatriculation")));
    }

    // ── 3. Créer un paiement avec un montant nul ou négatif : la requête doit être rejetée ──
    @Test
    void testPaiementMontantNegatifOuNul() {
        PaiementDTO paiementZero = PaiementDTO.builder()
                .montant(BigDecimal.ZERO)
                .modePaiement(ModePaiement.values()[0])
                .contratId(1L)
                .build();

        Set<ConstraintViolation<PaiementDTO>> violationsZero = validator.validate(paiementZero);
        assertFalse(violationsZero.isEmpty(), "Un paiement avec un montant à 0 doit être rejeté");

        PaiementDTO paiementNegatif = PaiementDTO.builder()
                .montant(new BigDecimal("-50.00"))
                .modePaiement(ModePaiement.values()[0])
                .contratId(1L)
                .build();

        Set<ConstraintViolation<PaiementDTO>> violationsNegatif = validator.validate(paiementNegatif);
        assertFalse(violationsNegatif.isEmpty(), "Un paiement avec un montant négatif doit être rejeté");
    }

    // ── 4. Envoyer une réservation sans date de début ou de fin : la requête doit être rejetée ──
    @Test
    void testReservationSansDates() {
        ReservationRequestDTO dto = ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(2L)
                .dateDebut(null)
                .dateFin(null)
                .build();

        Set<ConstraintViolation<ReservationRequestDTO>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Une réservation sans dates doit être rejetée par Bean Validation");
        assertEquals(2, violations.size());
    }

    // ── 5. Réservation avec date de fin antérieure ou égale à date de début : erreur du validateur ──
    @Test
    void testReservationDateFinAnterieureOuEgale() {
        // Cas 1 : dateFin avant dateDebut
        ReservationRequestDTO dto1 = ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(1L)
                .dateDebut(LocalDate.now().plusDays(5))
                .dateFin(LocalDate.now().plusDays(2))
                .build();

        Errors errors1 = new BeanPropertyBindingResult(dto1, "reservationRequestDTO");
        reservationValidator.validate(dto1, errors1);
        assertTrue(errors1.hasFieldErrors("dateFin"), "Date de fin antérieure doit déclencher une erreur sur dateFin");

        // Cas 2 : dateFin égale à dateDebut
        ReservationRequestDTO dto2 = ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(1L)
                .dateDebut(LocalDate.now().plusDays(3))
                .dateFin(LocalDate.now().plusDays(3))
                .build();

        Errors errors2 = new BeanPropertyBindingResult(dto2, "reservationRequestDTO");
        reservationValidator.validate(dto2, errors2);
        assertTrue(errors2.hasFieldErrors("dateFin"), "Date de fin égale à dateDebut doit déclencher une erreur");

        // Cas 3 : dateDebut dans le passé
        ReservationRequestDTO dto3 = ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(1L)
                .dateDebut(LocalDate.now().minusDays(1))
                .dateFin(LocalDate.now().plusDays(2))
                .build();

        Errors errors3 = new BeanPropertyBindingResult(dto3, "reservationRequestDTO");
        reservationValidator.validate(dto3, errors3);
        assertTrue(errors3.hasFieldErrors("dateDebut"), "Date de début dans le passé doit déclencher une erreur");
    }

    // ── 6. Réservation avec des dates cohérentes : la validation doit réussir ──
    @Test
    void testReservationDatesCoherentes() {
        ReservationRequestDTO dto = ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(1L)
                .dateDebut(LocalDate.now().plusDays(1))
                .dateFin(LocalDate.now().plusDays(5))
                .build();

        // Bean Validation
        Set<ConstraintViolation<ReservationRequestDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Bean Validation doit réussir avec des données cohérentes");

        // Validateur personnalisé Spring
        Errors errors = new BeanPropertyBindingResult(dto, "reservationRequestDTO");
        reservationValidator.validate(dto, errors);
        assertFalse(errors.hasErrors(), "Le validateur personnalisé ne doit signaler aucune erreur");
    }
}
