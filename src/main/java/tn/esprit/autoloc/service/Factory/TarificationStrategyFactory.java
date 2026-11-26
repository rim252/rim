package tn.esprit.autoloc.service.Factory;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.strategy.ITarificationStrategy;

import java.time.DayOfWeek;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Patron GoF : FACTORY METHOD appliqué aux stratégies de tarification.
 * Sélectionne dynamiquement la TarificationStrategy adaptée à une réservation
 * (durée du séjour). Toutes les implémentations Spring de ITarificationStrategy
 * sont injectées automatiquement (Map<code, strategy>).
 */
@Component
public class TarificationStrategyFactory {

    private final Map<String, ITarificationStrategy> strategies;

    public TarificationStrategyFactory(List<ITarificationStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(ITarificationStrategy::getCode, Function.identity()));
    }

    /**
     * Résout la bonne stratégie selon les règles métier :
     *  - >= 7 jours → LONGUE_DUREE
     *  - <= 3 jours et début de week-end → WEEKEND
     *  - sinon → STANDARD
     */
    public ITarificationStrategy resoudre(Reservation reservation) {
        long jours = ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin());

        if (jours >= 7) {
            return strategies.get("LONGUE_DUREE");
        }
        if (jours <= 3 && estWeekend(reservation)) {
            return strategies.get("WEEKEND");
        }
        return strategies.get("STANDARD");
    }

    private boolean estWeekend(Reservation reservation) {
        DayOfWeek jour = reservation.getDateDebut().getDayOfWeek();
        return jour == DayOfWeek.FRIDAY || jour == DayOfWeek.SATURDAY || jour == DayOfWeek.SUNDAY;
    }
}
