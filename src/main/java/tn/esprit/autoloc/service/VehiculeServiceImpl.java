package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private static final String VEHICULE_INTROUVABLE = "Véhicule introuvable, id=";
    private static final String AGENCE_INTROUVABLE = "Agence introuvable, id=";

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeDTO creer(VehiculeDTO dto) {
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException(AGENCE_INTROUVABLE + dto.getAgenceId()));
            vehicule.setAgence(agence);
        }
        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO findById(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(VEHICULE_INTROUVABLE + id));
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    public VehiculeDTO update(Long id, VehiculeDTO dto) {
        Vehicule existant = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(VEHICULE_INTROUVABLE + id));
        existant.setImmatriculation(dto.getImmatriculation());
        existant.setMarque(dto.getMarque());
        existant.setModele(dto.getModele());
        existant.setCategorie(dto.getCategorie());
        existant.setTarifJournalier(dto.getTarifJournalier());
        existant.setStatut(dto.getStatut());

        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException(AGENCE_INTROUVABLE + dto.getAgenceId()));
            existant.setAgence(agence);
        } else {
            existant.setAgence(null);
        }
        return vehiculeMapper.toDto(vehiculeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException(VEHICULE_INTROUVABLE + id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    public void affecterVehiculeAAgence(Long vehiculeId, Long agenceId) {
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException(VEHICULE_INTROUVABLE + vehiculeId));
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException(AGENCE_INTROUVABLE + agenceId));
        vehicule.setAgence(agence);
        vehiculeRepository.save(vehicule);
    }

    @Override
    public void desaffecterVehiculeDeAgence(Long vehiculeId) {
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException(VEHICULE_INTROUVABLE + vehiculeId));
        vehicule.setAgence(null);
        vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByAgenceVille(String ville) {
        return mapList(vehiculeRepository.findByAgenceVille(ville));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByStatutAndAgenceId(StatutVehicule statut, Long agenceId) {
        return mapList(vehiculeRepository.findByStatutAndAgence_IdAgence(statut, agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculeDTO> findByStatut(StatutVehicule statut, Pageable pageable) {
        return vehiculeRepository.findByStatut(statut, pageable)
                .map(vehiculeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByAgenceVilleAndCategorie(String ville, CategorieVehicule categorie) {
        return mapList(vehiculeRepository.findByAgence_VilleAndCategorie(ville, categorie));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByIdAndStatut(Long vehiculeId, StatutVehicule statut) {
        return vehiculeRepository.existsByIdVehiculeAndStatut(vehiculeId, statut);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {
        return vehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByTarifJournalierLessThan(BigDecimal tarif) {
        return mapList(vehiculeRepository.findByTarifJournalierLessThan(tarif));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByTarifJournalierGreaterThan(BigDecimal tarif) {
        return mapList(vehiculeRepository.findByTarifJournalierGreaterThan(tarif));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAllByOrderByTarifJournalierAsc() {
        return mapList(vehiculeRepository.findAllByOrderByTarifJournalierAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> rechercherVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin
    ) {
        if (dateDebut != null && dateFin != null && dateDebut.isAfter(dateFin)) {
            throw new IllegalArgumentException("La date de début doit être antérieure ou égale à la date de fin");
        }
        return mapList(vehiculeRepository.rechercherVehiculesDisponibles(ville, categorie, dateDebut, dateFin));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> trouverVehiculesAReleaser(LocalDate aujourdhui) {
        return mapList(vehiculeRepository.trouverVehiculesAReleaser(aujourdhui));
    }

    private List<VehiculeDTO> mapList(List<Vehicule> vehicules) {
        return vehicules.stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }
}