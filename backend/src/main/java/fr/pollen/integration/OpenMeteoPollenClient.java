package fr.pollen.integration;

import fr.pollen.domain.DailyConditions;
import fr.pollen.model.Commune;
import java.time.LocalDate;
import java.util.List;

/**
 * Client de l'API publique Open-Meteo « Air Quality » (données Copernicus CAMS, sans clé d'API).
 *
 * <p>Exemple de requête :
 * <pre>
 * https://air-quality-api.open-meteo.com/v1/air-quality?latitude=45.76&amp;longitude=4.84
 *     &amp;hourly=alder_pollen,birch_pollen,grass_pollen,mugwort_pollen,olive_pollen,ragweed_pollen,ozone
 *     &amp;timezone=Europe%2FParis&amp;forecast_days=4
 * </pre>
 * Voir la page « Sources de données » du wiki (conditions d'utilisation, attribution obligatoire).
 */
public class OpenMeteoPollenClient {

    /**
     * Concentrations journalières (moyenne des valeurs horaires) et ozone maximal, jour par jour.
     *
     * TODO: À implémenter par le développeur (POL-011)
     * - appeler l'API avec RestClient, sur les coordonnées de la commune
     * - agréger les valeurs horaires en moyenne journalière (pollens) et maximum journalier (ozone)
     * - ne jamais appeler l'API plus d'une fois par heure et par commune (règle R-07)
     */
    public List<DailyConditions> fetch(Commune commune, LocalDate from, LocalDate to) {
        throw new UnsupportedOperationException("POL-011 : intégration Open-Meteo à implémenter");
    }
}
