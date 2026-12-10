package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.observer.ReservationSubject;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private static final ZoneId FUSEAU_HORAIRE = ZoneId.of("Africa/Tunis");
    private static final String RESERVATION_INTROUVABLE = "Réservation introuvable, id=";

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ReservationSubject reservationSubject;
    private final ReservationMapper reservationMapper;

    @Override
    public ReservationResponseDTO creer(ReservationRequestDTO dto) {
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable, id=" + dto.getClientId()));
        Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable, id=" + dto.getVehiculeId()));

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setStatut(StatutReservation.CONFIRMEE);

        Reservation saved = reservationRepository.save(reservation);
        reservationSubject.notifierConfirmation(saved);
        return reservationMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESERVATION_INTROUVABLE + id));
        return reservationMapper.toDto(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException(RESERVATION_INTROUVABLE + id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    public Reservation creerReservation(Client client) {
        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setDateDebut(LocalDate.now(FUSEAU_HORAIRE));
        reservation.setStatut(StatutReservation.CONFIRMEE);

        reservationSubject.notifierConfirmation(reservation);
        return reservation;
    }

    @Override
    public Reservation annulerReservation(Reservation reservation) {
        reservation.setStatut(StatutReservation.ANNULEE);
        log.info("Réservation #{} annulée pour le client {}",
                reservation.getIdReservation(),
                reservation.getClient() != null ? reservation.getClient().getEmail() : "inconnu");
        reservationSubject.notifierAnnulation(reservation);
        return reservation;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByClientId(Long idClient) {
        return mapList(reservationRepository.findByClientIdClient(idClient));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByVehiculeIdAndStatutNot(Long vehiculeId, StatutReservation statut) {
        return mapList(reservationRepository.findByVehicule_IdVehiculeAndStatutNot(vehiculeId, statut));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByStatut(StatutReservation statut) {
        return mapList(reservationRepository.findByStatut(statut));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByDateDebutBetween(LocalDate debut, LocalDate fin) {
        return mapList(reservationRepository.findByDateDebutBetween(debut, fin));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByDateFinAfter(LocalDate date) {
        return mapList(reservationRepository.findByDateFinAfter(date));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByStatutAndVehiculeAgenceId(StatutReservation statut, Long agenceId) {
        return mapList(reservationRepository.findByStatutAndVehiculeAgenceIdAgence(statut, agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByVehiculeIdAndStatut(Long vehiculeId, StatutReservation statut) {
        return reservationRepository.existsByVehicule_IdVehiculeAndStatut(vehiculeId, statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TopClientDTO> topClients(Pageable pageable) {
        return reservationRepository.topClients(pageable);
    }

    private List<ReservationResponseDTO> mapList(List<Reservation> reservations) {
        return reservations.stream()
                .map(reservationMapper::toDto)
                .toList();
    }
}