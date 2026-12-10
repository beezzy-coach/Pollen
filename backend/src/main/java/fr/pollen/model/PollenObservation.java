package fr.pollen.model;

import fr.pollen.domain.Taxon;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Concentration moyenne journalière d'un pollen dans une commune. */
@Entity
@Table(name = "pollen_observation")
public class PollenObservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "commune_id")
    private Commune commune;

    @Column(nullable = false)
    private LocalDate day;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Taxon taxon;

    /** grains/m³ */
    @Column(nullable = false)
    private double concentration;

    protected PollenObservation() {
        // pour JPA
    }

    public PollenObservation(Commune commune, LocalDate day, Taxon taxon, double concentration) {
        this.commune = commune;
        this.day = day;
        this.taxon = taxon;
        this.concentration = concentration;
    }

    public LocalDate getDay() {
        return day;
    }

    public Taxon getTaxon() {
        return taxon;
    }

    public double getConcentration() {
        return concentration;
    }
}
