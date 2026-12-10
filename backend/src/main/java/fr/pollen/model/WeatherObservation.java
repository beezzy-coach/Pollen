package fr.pollen.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Météo et ozone d'une journée dans une commune. */
@Entity
@Table(name = "weather_observation")
public class WeatherObservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "commune_id")
    private Commune commune;

    @Column(nullable = false)
    private LocalDate day;

    @Column(name = "ozone_max")
    private Double ozoneMax;

    @Column(name = "rain_mm")
    private Double rainMm;

    @Column(name = "wind_max_kmh")
    private Double windMaxKmh;

    protected WeatherObservation() {
        // pour JPA
    }

    public WeatherObservation(Commune commune, LocalDate day, Double ozoneMax, Double rainMm, Double windMaxKmh) {
        this.commune = commune;
        this.day = day;
        this.ozoneMax = ozoneMax;
        this.rainMm = rainMm;
        this.windMaxKmh = windMaxKmh;
    }

    public LocalDate getDay() {
        return day;
    }

    public Double getOzoneMax() {
        return ozoneMax;
    }

    public Double getRainMm() {
        return rainMm;
    }

    public Double getWindMaxKmh() {
        return windMaxKmh;
    }
}
