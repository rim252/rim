package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeDTO;

@Tag(name = "Gestion Employe")
@RestController
@RequestMapping("/api/employes")
@RequiredArgsConstructor
public class EmployeController {

    private final IEmployeService service;

    @Operation(description = "Ajouter un employé")
    @PostMapping
    public ResponseEntity<EmployeDTO> creer(@Valid @RequestBody EmployeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(dto));
    }

    @Operation(description = "Récupérer un employé par son ID")
    @GetMapping("/{id}")
    public ResponseEntity<EmployeDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(description = "Récupérer la liste de tous les employés")
    @GetMapping
    public ResponseEntity<List<EmployeDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(description = "Modifier un employé existant")
    @PutMapping("/{id}")
    public ResponseEntity<EmployeDTO> update(@PathVariable Long id, @Valid @RequestBody EmployeDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @Operation(description = "Supprimer un employé par son ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(description = "Affecter un employé à une agence")
    @PutMapping("/{employeId}/affecter/{agenceId}")
    public ResponseEntity<Void> affecterEmployeAAgence(@PathVariable Long employeId, @PathVariable Long agenceId) {
        service.affecterEmployeAAgence(employeId, agenceId);
        return ResponseEntity.ok().build();
    }

    @Operation(description = "Désaffecter un employé de son agence")
    @PutMapping("/{employeId}/desaffecter")
    public ResponseEntity<Void> desaffecterEmployeDeAgence(@PathVariable Long employeId) {
        service.desaffecterEmployeDeAgence(employeId);
        return ResponseEntity.ok().build();
    }

    @Operation(description = "Rechercher les employés par nom d'agence")
    @GetMapping("/agence")
    public ResponseEntity<List<EmployeDTO>> findByAgenceNom(@RequestParam String nomAgence) {
        return ResponseEntity.ok(service.findByAgenceNom(nomAgence));
    }

    @Operation(description = "Rechercher les employés d'une agence par rôle")
    @GetMapping("/agence/{agenceId}/role")
    public ResponseEntity<List<EmployeDTO>> findByAgenceIdAndRole(
            @PathVariable Long agenceId,
            @RequestParam RoleEmploye role) {
        return ResponseEntity.ok(service.findByAgenceIdAndRole(agenceId, role));
    }

    @Operation(description = "Rechercher les employés dont le nom contient un mot-clé")
    @GetMapping("/recherche")
    public ResponseEntity<List<EmployeDTO>> findByNomContaining(@RequestParam String nom) {
        return ResponseEntity.ok(service.findByNomContaining(nom));
    }
}
