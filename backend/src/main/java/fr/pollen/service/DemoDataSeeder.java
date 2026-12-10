package fr.pollen.service;

import fr.pollen.domain.Sensitivity;
import fr.pollen.domain.Taxon;
import fr.pollen.model.AppUser;
import fr.pollen.model.Commune;
import fr.pollen.model.PollenObservation;
import fr.pollen.model.UserAllergy;
import fr.pollen.model.WeatherObservation;
import fr.pollen.repository.AppUserRepository;
import fr.pollen.repository.CommuneRepository;
import fr.pollen.repository.PollenObservationRepository;
import fr.pollen.repository.WeatherObservationRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Données de démonstration, injectées au premier démarrage (profil « demo », actif par défaut).
 *
 * <p>Pour que l'application soit intéressante toute l'année, les données <strong>rejouent un printemps</strong> :
 * aujourd'hui est traité comme le 20 avril, pic des graminées et fin des bouleaux. Les vraies données
 * arriveront avec POL-011 (API Open-Meteo).
 */
@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final MonthDay REPLAYED_DAY = MonthDay.of(4, 20);
    private static final int PAST_DAYS = 30;
    private static final int FUTURE_DAYS = 4;

    private final CommuneRepository communes;
    private final AppUserRepository users;
    private final PollenObservationRepository pollens;
    private final WeatherObservationRepository weather;
    private final Clock clock;

    public DemoDataSeeder(CommuneRepository communes, AppUserRepository users, PollenObservationRepository pollens,
                          WeatherObservationRepository weather, Clock clock) {
        this.communes = communes;
        this.users = users;
        this.pollens = pollens;
        this.weather = weather;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (pollens.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now(clock);
        List<PollenObservation> pollenRows = new ArrayList<>();
        List<WeatherObservation> weatherRows = new ArrayList<>();
        for (Commune commune : communes.findAll()) {
            Random random = new Random(commune.getInseeCode().hashCode());
            double south = commune.getLatitude() < 44.5 ? 1.0 : 0.0; // le Sud est en avance et a des oliviers
            for (int offset = -PAST_DAYS; offset < FUTURE_DAYS; offset++) {
                LocalDate day = today.plusDays(offset);
                int dayOfSeason = REPLAYED_DAY.atYear(2026).getDayOfYear() + offset;
                boolean rainy = random.nextDouble() < 0.25;
                double rainFactor = rainy ? 0.35 : 1.0;
                for (Taxon taxon : Taxon.values()) {
                    double value = seasonalPeak(taxon, dayOfSeason + (int) (south * 10)) * rainFactor
                            * (0.7 + 0.6 * random.nextDouble());
                    if (taxon == Taxon.OLIVIER) {
                        value *= south;
                    }
                    pollenRows.add(new PollenObservation(commune, day, taxon, Math.round(value * 10) / 10.0));
                }
                weatherRows.add(new WeatherObservation(commune, day,
                        Math.round(70 + 70 * random.nextDouble()) * 1.0,
                        rainy ? Math.round(2 + 12 * random.nextDouble()) * 1.0 : 0.0,
                        Math.round(8 + 30 * random.nextDouble()) * 1.0));
            }
        }
        pollens.saveAll(pollenRows);
        weather.saveAll(weatherRows);

        Commune lyon = communes.findByInseeCode("69123").orElseThrow();
        AppUser ines = users.findByEmail("demo@pollen.dev").orElseGet(() -> new AppUser("demo@pollen.dev", "Inès", lyon));
        ines.getAllergies().clear();
        ines.getAllergies().add(new UserAllergy(ines, Taxon.GRAMINEES, Sensitivity.FORTE));
        ines.getAllergies().add(new UserAllergy(ines, Taxon.BOULEAU, Sensitivity.MOYENNE));
        users.save(ines);
        log.info("Données de démonstration : {} mesures de pollens, personne de démo {}", pollenRows.size(), ines.getEmail());
    }

    /** Courbe en cloche autour du pic de saison de chaque pollen (jour de l'année), en grains/m³. */
    static double seasonalPeak(Taxon taxon, int dayOfYear) {
        int peakDay;
        double height;
        double width;
        switch (taxon) {
            case AULNE -> { peakDay = 50; height = 80; width = 20; }
            case BOULEAU -> { peakDay = 100; height = 160; width = 14; }
            case OLIVIER -> { peakDay = 135; height = 120; width = 15; }
            case GRAMINEES -> { peakDay = 140; height = 90; width = 25; }
            case ARMOISE -> { peakDay = 220; height = 30; width = 15; }
            case AMBROISIE -> { peakDay = 245; height = 60; width = 14; }
            default -> throw new IllegalStateException("Pollen inconnu : " + taxon);
        }
        double d = (dayOfYear - peakDay) / width;
        return height * Math.exp(-d * d);
    }
}
