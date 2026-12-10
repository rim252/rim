package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.mapper.EmployeMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeServiceImpl implements IEmployeService {

    private static final String EMPLOYE_INTROUVABLE = "Employé introuvable, id=";
    private static final String AGENCE_INTROUVABLE = "Agence introuvable, id=";

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;
    private final EmployeMapper employeMapper;

    @Override
    public EmployeDTO creer(EmployeDTO dto) {
        Employe employe = employeMapper.toEntity(dto);
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException(AGENCE_INTROUVABLE + dto.getAgenceId()));
            employe.setAgence(agence);
        }
        Employe saved = employeRepository.save(employe);
        return employeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeDTO findById(Long id) {
        Employe employe = employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(EMPLOYE_INTROUVABLE + id));
        return employeMapper.toDto(employe);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeDTO> findAll() {
        return employeRepository.findAll().stream()
                .map(employeMapper::toDto)
                .toList();
    }

    @Override
    public EmployeDTO update(Long id, EmployeDTO dto) {
        Employe existant = employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(EMPLOYE_INTROUVABLE + id));
        existant.setNom(dto.getNom());
        existant.setPrenom(dto.getPrenom());
        existant.setRole(dto.getRole());

        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException(AGENCE_INTROUVABLE + dto.getAgenceId()));
            existant.setAgence(agence);
        } else {
            existant.setAgence(null);
        }
        return employeMapper.toDto(employeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException(EMPLOYE_INTROUVABLE + id);
        }
        employeRepository.deleteById(id);
    }

    @Override
    public void affecterEmployeAAgence(Long employeId, Long agenceId) {
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() -> new ResourceNotFoundException(EMPLOYE_INTROUVABLE + employeId));
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException(AGENCE_INTROUVABLE + agenceId));
        employe.setAgence(agence);
        employeRepository.save(employe);
    }

    @Override
    public void desaffecterEmployeDeAgence(Long employeId) {
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() -> new ResourceNotFoundException(EMPLOYE_INTROUVABLE + employeId));
        employe.setAgence(null);
        employeRepository.save(employe);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeDTO> findByAgenceNom(String nomAgence) {
        return mapList(employeRepository.findByAgenceNom(nomAgence));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeDTO> findByAgenceIdAndRole(Long agenceId, RoleEmploye role) {
        return mapList(employeRepository.findByAgence_IdAgenceAndRole(agenceId, role));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeDTO> findByNomContaining(String nom) {
        return mapList(employeRepository.findByNomContaining(nom));
    }

    private List<EmployeDTO> mapList(List<Employe> employes) {
        return employes.stream()
                .map(employeMapper::toDto)
                .toList();
    }
}