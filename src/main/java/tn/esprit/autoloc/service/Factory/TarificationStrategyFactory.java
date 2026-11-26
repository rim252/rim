package tn.esprit.autoloc.service.Factory;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.strategy.ITarificationStrategy;

import java.time.DayOfWeek;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Patron GoF : FACTORY METHOD appliqué aux stratégies de tarification.
 * Sélectionne dynamiquement la TarificationStrategy adaptée à une réservation
 * (durée du séjour). Toutes les implémentations Spring de ITarificationStrategy
 * sont injectées automatiquement (Map code → strategy).
 */
@Component
public class TarificationStrategyFactory {

    private static final String CODE_LONGUE_DUREE = "LONGUE_DUREE";
    private static final String CODE_WEEKEND = "WEEKEND";
    private static final String CODE_STANDARD = "STANDARD";

    private static final int SEUIL_LONGUE_DUREE = 7;
    private static final int SEUIL_WEEKEND = 3;

    private static final Set<DayOfWeek> DEBUT_WEEKEND =
            EnumSet.of(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);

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

        if (jours >= SEUIL_LONGUE_DUREE) {
            return strategies.get(CODE_LONGUE_DUREE);
        }
        if (jours <= SEUIL_WEEKEND && estWeekend(reservation)) {
            return strategies.get(CODE_WEEKEND);
        }
        return strategies.get(CODE_STANDARD);
    }

    private boolean estWeekend(Reservation reservation) {
        return DEBUT_WEEKEND.contains(reservation.getDateDebut().getDayOfWeek());
    }
}