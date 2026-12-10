package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.web.dto.PaiementDTO;

public interface IPaiementService {

    PaiementDTO creer(PaiementDTO dto);

    PaiementDTO findById(Long id);

    List<PaiementDTO> findAll();

    List<PaiementDTO> findByContratId(Long contratId);

    List<PaiementDTO> findByDatePaiementBetween(LocalDate debut, LocalDate fin);
}
