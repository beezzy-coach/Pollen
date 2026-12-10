package fr.pollen.domain;

import java.time.LocalDate;
import java.util.Map;

/**
 * Tout ce qu'on sait d'une journée dans une commune : concentrations de pollens et météo.
 *
 * @param date          jour concerné
 * @param pollens       concentration moyenne par pollen, en grains/m³ (absent = pas de donnée)
 * @param ozoneMax      ozone, maximum journalier en µg/m³ (null si inconnu)
 * @param rainMm        cumul de pluie de la journée en mm (null si inconnu)
 * @param windMaxKmh    vent maximal en km/h (null si inconnu)
 */
public record DailyConditions(
        LocalDate date,
        Map<Taxon, Double> pollens,
        Double ozoneMax,
        Double rainMm,
        Double windMaxKmh) {

    public DailyConditions {
        pollens = Map.copyOf(pollens);
    }

    public double concentration(Taxon taxon) {
        return pollens.getOrDefault(taxon, 0.0);
    }
}
