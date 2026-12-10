package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.validator.ReservationRequestValidator;

@Tag(name = "Gestion Reservation")
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;
    private final IContratService contratService;
    private final ReservationRequestValidator reservationRequestValidator;

    @Operation(description = "Créer une réservation avec validation")
    @ApiResponse(responseCode = "201", description = "Réservation créée",
            content = @Content(schema = @Schema(implementation = ReservationResponseDTO.class)))
    @ApiResponse(responseCode = "400", description = "Erreurs de validation",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class))))
    @PostMapping
    public ResponseEntity<Object> creer(
            @Valid @RequestBody ReservationRequestDTO dto,
            BindingResult result) {

        reservationRequestValidator.validate(dto, result);

        if (result.hasErrors()) {
            List<String> erreurs = result.getFieldErrors().stream()
                    .map(error -> error.getField() + " : " + error.getDefaultMessage())
                    .toList();
            return ResponseEntity.badRequest().body(erreurs);
        }

        ReservationResponseDTO created = reservationService.creer(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(description = "Récupérer une réservation par ID")
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.findById(id));
    }

    @Operation(description = "Lister toutes les réservations")
    @GetMapping
    public ResponseEntity<List<ReservationResponseDTO>> findAll() {
        return ResponseEntity.ok(reservationService.findAll());
    }

    @Operation(description = "Supprimer une réservation par ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        reservationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(description = "Réservations d'un client donné")
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<ReservationResponseDTO>> findByClientId(@PathVariable Long clientId) {
        return ResponseEntity.ok(reservationService.findByClientId(clientId));
    }

    @Operation(description = "Réservations par statut")
    @GetMapping("/statut")
    public ResponseEntity<List<ReservationResponseDTO>> findByStatut(@RequestParam StatutReservation statut) {
        return ResponseEntity.ok(reservationService.findByStatut(statut));
    }

    @Operation(description = "Réservations d'un véhicule excluant un statut")
    @GetMapping("/vehicule/{vehiculeId}/exclure-statut")
    public ResponseEntity<List<ReservationResponseDTO>> findByVehiculeIdAndStatutNot(
            @PathVariable Long vehiculeId,
            @RequestParam StatutReservation statut) {
        return ResponseEntity.ok(reservationService.findByVehiculeIdAndStatutNot(vehiculeId, statut));
    }

    @Operation(description = "Réservations dont la date de début est dans l'intervalle")
    @GetMapping("/periode")
    public ResponseEntity<List<ReservationResponseDTO>> findByDateDebutBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(reservationService.findByDateDebutBetween(debut, fin));
    }

    @Operation(description = "Réservations dont la date de fin est postérieure à une date")
    @GetMapping("/apres")
    public ResponseEntity<List<ReservationResponseDTO>> findByDateFinAfter(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(reservationService.findByDateFinAfter(date));
    }

    @Operation(description = "Réservations d'une agence pour un statut donné")
    @GetMapping("/agence/{agenceId}/statut")
    public ResponseEntity<List<ReservationResponseDTO>> findByStatutAndVehiculeAgenceId(
            @PathVariable Long agenceId,
            @RequestParam StatutReservation statut) {
        return ResponseEntity.ok(reservationService.findByStatutAndVehiculeAgenceId(statut, agenceId));
    }

    @Operation(description = "Vérifier s'il existe une réservation pour un véhicule avec un statut donné")
    @GetMapping("/vehicule/{vehiculeId}/exists-statut")
    public ResponseEntity<Boolean> existsByVehiculeIdAndStatut(
            @PathVariable Long vehiculeId,
            @RequestParam StatutReservation statut) {
        return ResponseEntity.ok(reservationService.existsByVehiculeIdAndStatut(vehiculeId, statut));
    }

    @Operation(description = "Top des clients par nombre de réservations (JPQL)")
    @GetMapping("/top-clients")
    public ResponseEntity<List<TopClientDTO>> topClients(
            @RequestParam(defaultValue = "5") int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Le paramètre limit doit être strictement positif");
        }
        return ResponseEntity.ok(reservationService.topClients(PageRequest.of(0, limit)));
    }

    @Operation(description = "Chiffre d'affaires par agence à partir des contrats valides (JPQL)")
    @GetMapping({"/chiffre-affaires-agences", "/chiffre-affaires/agences"})
    public ResponseEntity<List<ChiffreAffaireAgenceDTO>> chiffreAffaireParAgence() {
        return ResponseEntity.ok(contratService.chiffreAffaireParAgence());
    }
}
