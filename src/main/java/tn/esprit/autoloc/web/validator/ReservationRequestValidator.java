package tn.esprit.autoloc.web.validator;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;

import java.time.LocalDate;
import java.time.ZoneId;

@Component
public class ReservationRequestValidator implements Validator {

    private static final ZoneId FUSEAU_HORAIRE = ZoneId.of("Africa/Tunis");

    @Override
    public boolean supports(Class<?> classe) {
        return ReservationRequestDTO.class.equals(classe);
    }

    @Override
    public void validate(Object target, Errors errors) {
        ReservationRequestDTO dto = (ReservationRequestDTO) target;

        if (dto.getDateDebut() == null || dto.getDateFin() == null) {
            return; // Les champs obligatoires sont traités par Bean Validation.
        }

        if (dto.getDateDebut().isBefore(LocalDate.now(FUSEAU_HORAIRE))) {
            errors.rejectValue("dateDebut",
                    "reservation.dateDebut.passee",
                    "La date de début doit être aujourd'hui ou dans le futur");
        }

        if (!dto.getDateFin().isAfter(dto.getDateDebut())) {
            errors.rejectValue("dateFin",
                    "reservation.dates.invalides",
                    "La date de fin doit être postérieure à la date de début");
        }
    }
}