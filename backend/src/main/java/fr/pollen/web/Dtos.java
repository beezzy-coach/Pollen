package fr.pollen.web;

import fr.pollen.domain.RiskAssessment;
import fr.pollen.domain.Sensitivity;
import fr.pollen.domain.Taxon;
import fr.pollen.model.AppUser;
import fr.pollen.model.Commune;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/** Objets échangés avec le front (JSON). Un record par forme de réponse. */
public final class Dtos {

    private Dtos() {
    }

    public record CommuneDto(String insee, String name, String postalCode, double latitude, double longitude) {
        public static CommuneDto of(Commune c) {
            return new CommuneDto(c.getInseeCode(), c.getName(), c.getPostalCode(), c.getLatitude(), c.getLongitude());
        }
    }

    public record PollenLevelDto(Taxon taxon, String label, double concentration, int level) {
    }

    public record DayPollensDto(LocalDate date, List<PollenLevelDto> pollens) {
    }

    public record AllergyDto(@NotNull Taxon taxon, @NotNull Sensitivity sensitivity) {
    }

    public record ProfileDto(String displayName, String email, CommuneDto commune, int alertThreshold,
                             List<AllergyDto> allergies) {
        public static ProfileDto of(AppUser u) {
            return new ProfileDto(
                    u.getDisplayName(),
                    u.getEmail(),
                    u.getCommune() == null ? null : CommuneDto.of(u.getCommune()),
                    u.getAlertThreshold(),
                    u.getAllergies().stream().map(a -> new AllergyDto(a.getTaxon(), a.getSensitivity())).toList());
        }
    }

    public record RiskDto(LocalDate date, int level, String label, Taxon mainTaxon, String mainTaxonLabel,
                          List<String> reasons) {
        public static RiskDto of(RiskAssessment r) {
            return new RiskDto(r.date(), r.level().value(), r.level().label(), r.mainTaxon(),
                    r.mainTaxon() == null ? null : r.mainTaxon().label(), r.reasons());
        }
    }
}
