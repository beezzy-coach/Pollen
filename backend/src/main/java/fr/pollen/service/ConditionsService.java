package fr.pollen.service;

import fr.pollen.domain.DailyConditions;
import fr.pollen.domain.Taxon;
import fr.pollen.model.Commune;
import fr.pollen.model.PollenObservation;
import fr.pollen.model.WeatherObservation;
import fr.pollen.repository.PollenObservationRepository;
import fr.pollen.repository.WeatherObservationRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Assemble, jour par jour, les pollens et la météo d'une commune. */
@Service
public class ConditionsService {

    private final PollenObservationRepository pollens;
    private final WeatherObservationRepository weather;

    public ConditionsService(PollenObservationRepository pollens, WeatherObservationRepository weather) {
        this.pollens = pollens;
        this.weather = weather;
    }

    /** Une entrée par jour de {@code from} à {@code to} inclus, même sans donnée (pollens vides). */
    @Transactional(readOnly = true)
    public List<DailyConditions> forCommune(Commune commune, LocalDate from, LocalDate to) {
        Map<LocalDate, Map<Taxon, Double>> byDay = new HashMap<>();
        for (PollenObservation o : pollens.findByCommuneAndDayBetweenOrderByDayAsc(commune, from, to)) {
            byDay.computeIfAbsent(o.getDay(), d -> new EnumMap<>(Taxon.class)).put(o.getTaxon(), o.getConcentration());
        }
        Map<LocalDate, WeatherObservation> weatherByDay = new HashMap<>();
        for (WeatherObservation w : weather.findByCommuneAndDayBetweenOrderByDayAsc(commune, from, to)) {
            weatherByDay.put(w.getDay(), w);
        }

        List<DailyConditions> days = new ArrayList<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            WeatherObservation w = weatherByDay.get(day);
            days.add(new DailyConditions(
                    day,
                    byDay.getOrDefault(day, Map.of()),
                    w == null ? null : w.getOzoneMax(),
                    w == null ? null : w.getRainMm(),
                    w == null ? null : w.getWindMaxKmh()));
        }
        return days;
    }
}
