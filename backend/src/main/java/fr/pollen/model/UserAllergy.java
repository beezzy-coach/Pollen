package fr.pollen.model;

import fr.pollen.domain.Sensitivity;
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

@Entity
@Table(name = "user_allergy")
public class UserAllergy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Taxon taxon;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Sensitivity sensitivity;

    protected UserAllergy() {
        // pour JPA
    }

    public UserAllergy(AppUser user, Taxon taxon, Sensitivity sensitivity) {
        this.user = user;
        this.taxon = taxon;
        this.sensitivity = sensitivity;
    }

    public Taxon getTaxon() {
        return taxon;
    }

    public Sensitivity getSensitivity() {
        return sensitivity;
    }
}
