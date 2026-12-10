package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.PaiementDTO;

@Tag(name = "Gestion Paiement")
@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final IPaiementService service;

    @Operation(description = "Enregistrer un paiement")
    @PostMapping
    public ResponseEntity<PaiementDTO> creer(@Valid @RequestBody PaiementDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(dto));
    }

    @Operation(description = "Récupérer un paiement par son ID")
    @GetMapping("/{id}")
    public ResponseEntity<PaiementDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(description = "Lister tous les paiements")
    @GetMapping
    public ResponseEntity<List<PaiementDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(description = "Lister les paiements d'un contrat")
    @GetMapping("/contrat/{contratId}")
    public ResponseEntity<List<PaiementDTO>> findByContratId(@PathVariable Long contratId) {
        return ResponseEntity.ok(service.findByContratId(contratId));
    }

    @Operation(description = "Lister les paiements entre deux dates")
    @GetMapping("/periode")
    public ResponseEntity<List<PaiementDTO>> findByDatePaiementBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(service.findByDatePaiementBetween(debut, fin));
    }
}
