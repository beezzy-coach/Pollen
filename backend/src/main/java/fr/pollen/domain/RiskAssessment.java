package fr.pollen.domain;

import java.time.LocalDate;
import java.util.List;

/**
 * Résultat du calcul du risque personnel pour une journée.
 *
 * @param date       jour concerné
 * @param level      niveau final, de 0 à 5
 * @param mainTaxon  pollen responsable du niveau (null si niveau 0)
 * @param reasons    explications lisibles, dans l'ordre du calcul (règle R-05 : pas de boîte noire)
 */
public record RiskAssessment(LocalDate date, RiskLevel level, Taxon mainTaxon, List<String> reasons) {

    public RiskAssessment {
        reasons = List.copyOf(reasons);
    }
}
