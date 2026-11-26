package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDTO;

@Tag(name = "Gestion Equipement")
@RestController
@RequestMapping("/api/equipements")
@RequiredArgsConstructor
public class EquipementController {

    private final IEquipementService service;

    @Operation(description = "Ajouter un équipement")
    @PostMapping
    public ResponseEntity<EquipementDTO> creer(@Valid @RequestBody EquipementDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.creer(dto));
    }

    @Operation(description = "Récupérer un équipement par son ID")
    @GetMapping("/{id}")
    public ResponseEntity<EquipementDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(description = "Récupérer la liste de tous les équipements")
    @GetMapping
    public ResponseEntity<List<EquipementDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(description = "Modifier un équipement existant")
    @PutMapping("/{id}")
    public ResponseEntity<EquipementDTO> update(@PathVariable Long id, @Valid @RequestBody EquipementDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @Operation(description = "Supprimer un équipement par son ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
