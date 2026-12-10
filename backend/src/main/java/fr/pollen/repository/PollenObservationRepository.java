package fr.pollen.repository;

import fr.pollen.model.Commune;
import fr.pollen.model.PollenObservation;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PollenObservationRepository extends JpaRepository<PollenObservation, Long> {

    List<PollenObservation> findByCommuneAndDayBetweenOrderByDayAsc(Commune commune, LocalDate from, LocalDate to);
}
