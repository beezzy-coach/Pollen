package fr.pollen.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Calcule le risque allergique personnel d'une journée (règles R-01 à R-05 du cahier des charges).
 *
 * <p>Classe pure : aucune dépendance à Spring ni à la base, pour être testée simplement.
 *
 * <ol>
 *   <li>Pour chaque pollen auquel la personne est allergique : niveau selon la concentration (R-01).</li>
 *   <li>Ajustement selon la sensibilité déclarée, si le niveau est supérieur à 0 (R-02).</li>
 *   <li>On garde le pollen le plus pénalisant.</li>
 *   <li>Facteurs météo aggravants ou atténuants (R-03, R-04).</li>
 *   <li>Résultat borné entre 0 et 5.</li>
 * </ol>
 */
public class RiskCalculator {

    /** R-03 : au-delà de ce pic d'ozone (µg/m³), les voies respiratoires sont plus irritables. */
    public static final double OZONE_AGGRAVATING_THRESHOLD = 120.0;

    /** R-04 : une pluie d'au moins ce cumul (mm) rabat les pollens au sol. */
    public static final double RAIN_MITIGATING_THRESHOLD_MM = 5.0;

    /**
     * @param conditions concentrations et météo du jour
     * @param allergies  pollens auxquels la personne est allergique, avec sa sensibilité
     */
    public RiskAssessment assess(DailyConditions conditions, Map<Taxon, Sensitivity> allergies) {
        List<String> reasons = new ArrayList<>();
        int best = 0;
        Taxon mainTaxon = null;

        for (Map.Entry<Taxon, Sensitivity> allergy : allergies.entrySet()) {
            Taxon taxon = allergy.getKey();
            double concentration = conditions.concentration(taxon);
            int level = taxon.levelFor(concentration);
            if (level > 0) {
                level += allergy.getValue().adjustment();
            }
            level = Math.max(0, Math.min(RiskLevel.MAX, level));
            if (level > best) {
                best = level;
                mainTaxon = taxon;
            }
        }

        if (mainTaxon == null) {
            reasons.add("Aucun des pollens qui vous concernent n'est présent dans l'air.");
            return new RiskAssessment(conditions.date(), RiskLevel.NUL, null, reasons);
        }

        reasons.add(String.format("%s : %.0f grains/m³, niveau %d compte tenu de votre sensibilité.",
                mainTaxon.label(), conditions.concentration(mainTaxon), best));

        // TODO: À implémenter par le développeur (POL-003)
        // R-03 : +1 si conditions.ozoneMax() >= OZONE_AGGRAVATING_THRESHOLD, avec une raison
        // « Pic d'ozone : vos voies respiratoires sont plus sensibles. »

        // TODO: À implémenter par le développeur (POL-004)
        // R-04 : -1 si conditions.rainMm() >= RAIN_MITIGATING_THRESHOLD_MM, avec une raison
        // « Pluie annoncée : les pollens sont rabattus au sol. »

        return new RiskAssessment(conditions.date(), RiskLevel.of(best), mainTaxon, reasons);
    }
}
