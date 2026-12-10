package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.web.dto.AgenceDTO;

public interface IAgenceService {

    AgenceDTO creer(AgenceDTO dto);

    AgenceDTO findById(Long id);

    List<AgenceDTO> findAll();

    AgenceDTO update(Long id, AgenceDTO dto);

    void deleteById(Long id);

    AgenceDTO findByVille(String ville);

    AgenceDTO findByNomContaining(String nom);
}
