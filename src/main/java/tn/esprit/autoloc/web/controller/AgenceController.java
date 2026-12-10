package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDTO;

@Tag(name = "Gestion Agence")
@RestController
@RequestMapping("/api/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService service;

    @Operation(description = "Créer une agence")
    @PostMapping
    public ResponseEntity<AgenceDTO> creer(@Valid @RequestBody AgenceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(dto));
    }

    @Operation(description = "Obtenir une agence par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<AgenceDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(description = "Lister toutes les agences")
    @GetMapping
    public ResponseEntity<List<AgenceDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(description = "Modifier une agence")
    @PutMapping("/{id}")
    public ResponseEntity<AgenceDTO> update(@PathVariable Long id, @Valid @RequestBody AgenceDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @Operation(description = "Supprimer une agence")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(description = "Rechercher une agence par ville")
    @GetMapping("/ville")
    public ResponseEntity<AgenceDTO> findByVille(@RequestParam String ville) {
        return ResponseEntity.ok(service.findByVille(ville));
    }

    @Operation(description = "Rechercher une agence dont le nom contient un mot-clé")
    @GetMapping("/recherche")
    public ResponseEntity<AgenceDTO> findByNomContaining(@RequestParam String nom) {
        return ResponseEntity.ok(service.findByNomContaining(nom));
    }
}
