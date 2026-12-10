package fr.pollen.service;

import fr.pollen.domain.DailyConditions;
import fr.pollen.domain.RiskAssessment;
import fr.pollen.domain.RiskCalculator;
import fr.pollen.domain.Sensitivity;
import fr.pollen.domain.Taxon;
import fr.pollen.model.AppUser;
import fr.pollen.model.UserAllergy;
import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Risque personnel d'une personne pour les jours à venir. */
@Service
public class RiskService {

    private final ConditionsService conditions;
    private final RiskCalculator calculator = new RiskCalculator();
    private final Clock clock;

    public RiskService(ConditionsService conditions, Clock clock) {
        this.conditions = conditions;
        this.clock = clock;
    }

    /** Risque d'aujourd'hui et des {@code days - 1} jours suivants. Liste vide si aucune commune choisie. */
    @Transactional(readOnly = true)
    public List<RiskAssessment> forecast(AppUser user, int days) {
        if (user.getCommune() == null) {
            return List.of();
        }
        Map<Taxon, Sensitivity> allergies = new EnumMap<>(Taxon.class);
        for (UserAllergy a : user.getAllergies()) {
            allergies.put(a.getTaxon(), a.getSensitivity());
        }
        LocalDate today = LocalDate.now(clock);
        List<DailyConditions> window = conditions.forCommune(user.getCommune(), today, today.plusDays(days - 1L));
        return window.stream().map(day -> calculator.assess(day, allergies)).toList();
    }
}
