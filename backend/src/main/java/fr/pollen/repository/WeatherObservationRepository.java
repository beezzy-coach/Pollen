package fr.pollen.repository;

import fr.pollen.model.Commune;
import fr.pollen.model.WeatherObservation;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeatherObservationRepository extends JpaRepository<WeatherObservation, Long> {

    List<WeatherObservation> findByCommuneAndDayBetweenOrderByDayAsc(Commune commune, LocalDate from, LocalDate to);
}
