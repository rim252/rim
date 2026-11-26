package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.Factory.TarificationStrategyFactory;
import tn.esprit.autoloc.service.strategy.ITarificationStrategy;
import tn.esprit.autoloc.service.strategy.TarifLongueDureeStrategy;
import tn.esprit.autoloc.service.strategy.TarifStandardStrategy;
import tn.esprit.autoloc.service.strategy.TarifWeekendStrategy;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour TarificationStrategyFactory.
 * Pas de Spring context → tests purs et rapides.
 *
 * Règles métier testées :
 *  - >= 7 jours → LONGUE_DUREE
 *  - <= 3 jours et début vendredi/sam/dim → WEEKEND
 *  - sinon → STANDARD
 */
class TarificationStrategyFactoryTest {

    // ── Champs ──────────────────────────────────────────────────────────────
    private TarificationStrategyFactory factory;
    private TarifStandardStrategy       standard;
    private TarifWeekendStrategy        weekend;
    private TarifLongueDureeStrategy    longueDuree;

    // ── Setup ────────────────────────────────────────────────────────────────
    @BeforeEach
    void setUp() {
        standard    = new TarifStandardStrategy();
        weekend     = new TarifWeekendStrategy();
        longueDuree = new TarifLongueDureeStrategy();

        factory = new TarificationStrategyFactory(List.of(standard, weekend, longueDuree));
    }

    // ── Test 1 : Longue durée (>= 7 jours) ──────────────────────────────────
    @Test
    void doitRetournerLongueDureePour7JoursOuPlus() {
        // 2024-01-01 → 2024-01-08 = 7 jours (mercredi)
        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.of(2024, 1, 1));
        reservation.setDateFin(LocalDate.of(2024, 1, 8));

        ITarificationStrategy resultat = factory.resoudre(reservation);

        assertThat(resultat).isInstanceOf(TarifLongueDureeStrategy.class);
        assertThat(resultat.getCode()).isEqualTo("LONGUE_DUREE");
    }

    // ── Test 2 : Borne exacte à 7 jours ─────────────────────────────────────
    @Test
    void doitRetournerLongueDureePourExactement7Jours() {
        // 2024-05-01 → 2024-05-08 = 7 jours (mercredi)
        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.of(2024, 5, 1));
        reservation.setDateFin(LocalDate.of(2024, 5, 8));

        ITarificationStrategy resultat = factory.resoudre(reservation);

        assertThat(resultat.getCode()).isEqualTo("LONGUE_DUREE");
    }

    // ── Test 3 : Court séjour commençant un vendredi ─────────────────────────
    @Test
    void doitRetournerWeekendPourCourtSejourVendredi() {
        // 2024-03-08 est un vendredi → 2024-03-10 = 2 jours
        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.of(2024, 3, 8));
        reservation.setDateFin(LocalDate.of(2024, 3, 10));

        ITarificationStrategy resultat = factory.resoudre(reservation);

        assertThat(resultat).isInstanceOf(TarifWeekendStrategy.class);
        assertThat(resultat.getCode()).isEqualTo("WEEKEND");
    }

    // ── Test 4 : Durée moyenne (4 à 6 jours, hors week-end) ──────────────────
    @Test
    void doitRetournerStandardPourMoyenneDuree() {
        // 2024-03-04 (lundi) → 2024-03-08 = 4 jours
        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.of(2024, 3, 4));
        reservation.setDateFin(LocalDate.of(2024, 3, 8));

        ITarificationStrategy resultat = factory.resoudre(reservation);

        assertThat(resultat.getCode()).isEqualTo("STANDARD");
    }
}
