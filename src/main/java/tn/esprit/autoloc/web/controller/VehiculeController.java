package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Tag(name = "Gestion Vehicule")
@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService service;

    @Operation(description = "Ajouter un véhicule")
    @PostMapping
    public ResponseEntity<VehiculeDTO> creer(@Valid @RequestBody VehiculeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(dto));
    }

    @Operation(description = "Récupérer un véhicule par son ID")
    @GetMapping("/{id}")
    public ResponseEntity<VehiculeDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(description = "Récupérer la liste de tous les véhicules")
    @GetMapping
    public ResponseEntity<List<VehiculeDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(description = "Modifier un véhicule existant")
    @PutMapping("/{id}")
    public ResponseEntity<VehiculeDTO> update(@PathVariable Long id, @Valid @RequestBody VehiculeDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @Operation(description = "Supprimer un véhicule par son ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(description = "Affecter un véhicule à une agence")
    @PutMapping("/{vehiculeId}/affecter/{agenceId}")
    public ResponseEntity<Void> affecterVehiculeAAgence(@PathVariable Long vehiculeId, @PathVariable Long agenceId) {
        service.affecterVehiculeAAgence(vehiculeId, agenceId);
        return ResponseEntity.ok().build();
    }

    @Operation(description = "Désaffecter un véhicule de son agence")
    @PutMapping("/{vehiculeId}/desaffecter")
    public ResponseEntity<Void> desaffecterVehiculeDeAgence(@PathVariable Long vehiculeId) {
        service.desaffecterVehiculeDeAgence(vehiculeId);
        return ResponseEntity.ok().build();
    }

    @Operation(description = "Rechercher les véhicules d'une agence située dans une ville")
    @GetMapping("/ville")
    public ResponseEntity<List<VehiculeDTO>> findByAgenceVille(@RequestParam String ville) {
        return ResponseEntity.ok(service.findByAgenceVille(ville));
    }

    @Operation(description = "Rechercher les véhicules par statut avec pagination")
    @GetMapping({"/statut", "/recherche/statut"})
    public ResponseEntity<Page<VehiculeDTO>> findByStatut(
            @RequestParam StatutVehicule statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(service.findByStatut(statut, PageRequest.of(page, size)));
    }

    @Operation(description = "Rechercher les véhicules d'une ville et d'une catégorie")
    @GetMapping("/recherche")
    public ResponseEntity<List<VehiculeDTO>> findByAgenceVilleAndCategorie(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie) {
        return ResponseEntity.ok(service.findByAgenceVilleAndCategorie(ville, categorie));
    }

    @Operation(description = "Rechercher les véhicules d'un statut donné dans une agence donnée")
    @GetMapping("/agence/{agenceId}/statut")
    public ResponseEntity<List<VehiculeDTO>> findByStatutAndAgenceId(
            @PathVariable Long agenceId,
            @RequestParam StatutVehicule statut) {
        return ResponseEntity.ok(service.findByStatutAndAgenceId(statut, agenceId));
    }

    @Operation(description = "Vérifier le statut d'un véhicule identifié")
    @GetMapping("/{id}/exists-statut")
    public ResponseEntity<Boolean> existsByIdAndStatut(
            @PathVariable Long id,
            @RequestParam StatutVehicule statut) {
        return ResponseEntity.ok(service.existsByIdAndStatut(id, statut));
    }

    @Operation(description = "Compter les véhicules par statut")
    @GetMapping("/count-statut")
    public ResponseEntity<Long> countByStatut(@RequestParam StatutVehicule statut) {
        return ResponseEntity.ok(service.countByStatut(statut));
    }

    @Operation(description = "Véhicules dont le tarif journalier est inférieur à une valeur")
    @GetMapping("/tarif-inferieur")
    public ResponseEntity<List<VehiculeDTO>> findByTarifLessThan(@RequestParam BigDecimal tarif) {
        return ResponseEntity.ok(service.findByTarifJournalierLessThan(tarif));
    }

    @Operation(description = "Véhicules dont le tarif journalier est supérieur à une valeur")
    @GetMapping("/tarif-superieur")
    public ResponseEntity<List<VehiculeDTO>> findByTarifGreaterThan(@RequestParam BigDecimal tarif) {
        return ResponseEntity.ok(service.findByTarifJournalierGreaterThan(tarif));
    }

    @Operation(description = "Trier les véhicules par tarif journalier croissant")
    @GetMapping("/trier-tarif")
    public ResponseEntity<List<VehiculeDTO>> findAllOrderByTarifAsc() {
        return ResponseEntity.ok(service.findAllByOrderByTarifJournalierAsc());
    }

    @Operation(description = "Rechercher les véhicules disponibles par ville, catégorie et période (JPQL)")
    @GetMapping("/disponibles")
    public ResponseEntity<List<VehiculeDTO>> rechercherDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(service.rechercherVehiculesDisponibles(ville, categorie, dateDebut, dateFin));
    }

    @Operation(description = "Trouver les véhicules dont la réservation en cours est terminée (JPQL)")
    @GetMapping("/a-releaser")
    public ResponseEntity<List<VehiculeDTO>> trouverVehiculesAReleaser(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate aujourdhui) {
        LocalDate dateReference = aujourdhui != null ? aujourdhui : LocalDate.now();
        return ResponseEntity.ok(service.trouverVehiculesAReleaser(dateReference));
    }
}
