package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;

public interface IReservationService {

    ReservationResponseDTO creer(ReservationRequestDTO dto);

    ReservationResponseDTO findById(Long id);

    List<ReservationResponseDTO> findAll();

    void deleteById(Long id);

    Reservation creerReservation(Client client);

    Reservation annulerReservation(Reservation reservation);

    List<ReservationResponseDTO> findByClientId(Long idClient);

    List<ReservationResponseDTO> findByVehiculeIdAndStatutNot(Long vehiculeId, StatutReservation statut);

    List<ReservationResponseDTO> findByStatut(StatutReservation statut);

    List<ReservationResponseDTO> findByDateDebutBetween(LocalDate debut, LocalDate fin);

    List<ReservationResponseDTO> findByDateFinAfter(LocalDate date);

    List<ReservationResponseDTO> findByStatutAndVehiculeAgenceId(StatutReservation statut, Long agenceId);

    boolean existsByVehiculeIdAndStatut(Long vehiculeId, StatutReservation statut);

    List<TopClientDTO> topClients(Pageable pageable);
}
