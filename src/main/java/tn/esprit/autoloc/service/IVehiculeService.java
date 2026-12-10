package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

public interface IVehiculeService {

    VehiculeDTO creer(VehiculeDTO dto);

    VehiculeDTO findById(Long id);

    List<VehiculeDTO> findAll();

    VehiculeDTO update(Long id, VehiculeDTO dto);

    void deleteById(Long id);

    void affecterVehiculeAAgence(Long vehiculeId, Long agenceId);

    void desaffecterVehiculeDeAgence(Long vehiculeId);

    List<VehiculeDTO> findByAgenceVille(String ville);

    List<VehiculeDTO> findByStatutAndAgenceId(StatutVehicule statut, Long agenceId);

    Page<VehiculeDTO> findByStatut(StatutVehicule statut, Pageable pageable);

    List<VehiculeDTO> findByAgenceVilleAndCategorie(String ville, CategorieVehicule categorie);

    boolean existsByIdAndStatut(Long vehiculeId, StatutVehicule statut);

    long countByStatut(StatutVehicule statut);

    List<VehiculeDTO> findByTarifJournalierLessThan(BigDecimal tarif);

    List<VehiculeDTO> findByTarifJournalierGreaterThan(BigDecimal tarif);

    List<VehiculeDTO> findAllByOrderByTarifJournalierAsc();

    List<VehiculeDTO> rechercherVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin
    );

    List<VehiculeDTO> trouverVehiculesAReleaser(LocalDate aujourdhui);
}
