package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientDTO;

@Tag(name = "Gestion Client")
@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final IClientService service;

    @Operation(description = "Créer un client")
    @PostMapping
    public ResponseEntity<ClientDTO> creer(@Valid @RequestBody ClientDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(dto));
    }

    @Operation(description = "Obtenir un client par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<ClientDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(description = "Lister tous les clients")
    @GetMapping
    public ResponseEntity<List<ClientDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(description = "Modifier un client")
    @PutMapping("/{id}")
    public ResponseEntity<ClientDTO> update(@PathVariable Long id, @Valid @RequestBody ClientDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @Operation(description = "Supprimer un client")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(description = "Rechercher un client par email")
    @GetMapping("/email")
    public ResponseEntity<ClientDTO> findByEmail(@RequestParam String email) {
        return ResponseEntity.ok(service.findByEmail(email));
    }

    @Operation(description = "Rechercher un client par numéro de permis")
    @GetMapping("/permis")
    public ResponseEntity<ClientDTO> findByNumPermis(@RequestParam String numPermis) {
        return ResponseEntity.ok(service.findByNumPermis(numPermis));
    }

    @Operation(description = "Rechercher des clients dont le nom contient un mot-clé")
    @GetMapping("/recherche")
    public ResponseEntity<List<ClientDTO>> findByNomContaining(@RequestParam String nom) {
        return ResponseEntity.ok(service.findByNomContaining(nom));
    }

    @Operation(description = "Vérifier l'existence d'un client par email")
    @GetMapping("/exists")
    public ResponseEntity<Boolean> existsByEmail(@RequestParam String email) {
        return ResponseEntity.ok(service.existsByEmail(email));
    }
}
