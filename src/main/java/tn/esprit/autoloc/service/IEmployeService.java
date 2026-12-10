package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.web.dto.EmployeDTO;

public interface IEmployeService {

    EmployeDTO creer(EmployeDTO dto);

    EmployeDTO findById(Long id);

    List<EmployeDTO> findAll();

    EmployeDTO update(Long id, EmployeDTO dto);

    void deleteById(Long id);

    void affecterEmployeAAgence(Long employeId, Long agenceId);

    void desaffecterEmployeDeAgence(Long employeId);

    List<EmployeDTO> findByAgenceNom(String nomAgence);

    List<EmployeDTO> findByAgenceIdAndRole(Long agenceId, RoleEmploye role);

    List<EmployeDTO> findByNomContaining(String nom);
}
