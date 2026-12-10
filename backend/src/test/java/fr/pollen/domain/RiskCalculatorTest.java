package fr.pollen.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class RiskCalculatorTest {

    private static final LocalDate DAY = LocalDate.of(2026, 4, 20);
    private final RiskCalculator calculator = new RiskCalculator();

    private static DailyConditions day(Map<Taxon, Double> pollens, Double ozone, Double rain) {
        return new DailyConditions(DAY, pollens, ozone, rain, null);
    }

    private static Map<Taxon, Sensitivity> allergies(Object... pairs) {
        Map<Taxon, Sensitivity> map = new EnumMap<>(Taxon.class);
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((Taxon) pairs[i], (Sensitivity) pairs[i + 1]);
        }
        return map;
    }

    @Test
    void taxonLevelsFollowThresholds() {
        assertThat(Taxon.GRAMINEES.levelFor(0)).isZero();
        assertThat(Taxon.GRAMINEES.levelFor(1)).isEqualTo(1);
        assertThat(Taxon.GRAMINEES.levelFor(29.9)).isEqualTo(2);
        assertThat(Taxon.GRAMINEES.levelFor(30)).isEqualTo(3);
        assertThat(Taxon.GRAMINEES.levelFor(500)).isEqualTo(5);
        assertThat(Taxon.GRAMINEES.levelFor(-3)).isZero();
    }

    @Test
    void noAllergenInTheAirMeansNoRisk() {
        RiskAssessment r = calculator.assess(day(Map.of(Taxon.BOULEAU, 300.0), null, null),
                allergies(Taxon.GRAMINEES, Sensitivity.FORTE));
        assertThat(r.level()).isEqualTo(RiskLevel.NUL);
        assertThat(r.mainTaxon()).isNull();
        assertThat(r.reasons()).hasSize(1);
    }

    @Test
    void sensitivityAdjustsTheLevelAndTheWorstPollenWins() {
        Map<Taxon, Double> pollens = Map.of(Taxon.GRAMINEES, 35.0, Taxon.BOULEAU, 45.0);
        // graminées : niveau 3, +1 (forte) = 4 ; bouleau : niveau 3, -1 (faible) = 2
        RiskAssessment r = calculator.assess(day(pollens, null, null),
                allergies(Taxon.GRAMINEES, Sensitivity.FORTE, Taxon.BOULEAU, Sensitivity.FAIBLE));
        assertThat(r.level()).isEqualTo(RiskLevel.ELEVE);
        assertThat(r.mainTaxon()).isEqualTo(Taxon.GRAMINEES);
        assertThat(r.reasons().get(0)).contains("Graminées");
    }

    @Test
    void levelIsCappedAtFive() {
        RiskAssessment r = calculator.assess(day(Map.of(Taxon.AMBROISIE, 400.0), null, null),
                allergies(Taxon.AMBROISIE, Sensitivity.FORTE));
        assertThat(r.level()).isEqualTo(RiskLevel.TRES_ELEVE);
    }

    @Test
    void lowSensitivityNeverRaisesAZeroLevel() {
        RiskAssessment r = calculator.assess(day(Map.of(Taxon.BOULEAU, 0.5), null, null),
                allergies(Taxon.BOULEAU, Sensitivity.FORTE));
        assertThat(r.level()).isEqualTo(RiskLevel.NUL);
    }

    @Test
    @Disabled("POL-003")
    void ozonePeakAddsOneLevel() {
        Map<Taxon, Double> pollens = Map.of(Taxon.GRAMINEES, 35.0);
        RiskAssessment withOzone = calculator.assess(day(pollens, 130.0, null), allergies(Taxon.GRAMINEES, Sensitivity.MOYENNE));
        RiskAssessment without = calculator.assess(day(pollens, 90.0, null), allergies(Taxon.GRAMINEES, Sensitivity.MOYENNE));
        assertThat(withOzone.level().value()).isEqualTo(without.level().value() + 1);
        assertThat(withOzone.reasons()).anyMatch(reason -> reason.contains("ozone"));
    }

    @Test
    @Disabled("POL-004")
    void rainRemovesOneLevelButNeverBelowZero() {
        Map<Taxon, Double> pollens = Map.of(Taxon.GRAMINEES, 35.0);
        RiskAssessment rainy = calculator.assess(day(pollens, null, 8.0), allergies(Taxon.GRAMINEES, Sensitivity.MOYENNE));
        assertThat(rainy.level()).isEqualTo(RiskLevel.FAIBLE);
        assertThat(rainy.reasons()).anyMatch(reason -> reason.contains("Pluie"));
        RiskAssessment none = calculator.assess(day(Map.of(), null, 8.0), allergies(Taxon.GRAMINEES, Sensitivity.MOYENNE));
        assertThat(none.level()).isEqualTo(RiskLevel.NUL);
    }
}
