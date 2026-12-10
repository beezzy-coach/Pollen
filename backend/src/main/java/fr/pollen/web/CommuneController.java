package fr.pollen.web;

import fr.pollen.domain.DailyConditions;
import fr.pollen.domain.Taxon;
import fr.pollen.model.Commune;
import fr.pollen.repository.CommuneRepository;
import fr.pollen.service.ConditionsService;
import fr.pollen.web.Dtos.CommuneDto;
import fr.pollen.web.Dtos.DayPollensDto;
import fr.pollen.web.Dtos.PollenLevelDto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Communes et pollens d'une commune (données publiques, sans compte). */
@RestController
@RequestMapping("/api/communes")
public class CommuneController {

    private final CommuneRepository communes;
    private final ConditionsService conditions;
    private final Clock clock;

    public CommuneController(CommuneRepository communes, ConditionsService conditions, Clock clock) {
        this.communes = communes;
        this.conditions = conditions;
        this.clock = clock;
    }

    /** GET /api/communes?q=lyo — 10 résultats maximum, 2 caractères minimum. */
    @GetMapping
    public List<CommuneDto> search(@RequestParam("q") String query) {
        String q = query.strip();
        if (q.length() < 2) {
            return List.of();
        }
        return communes.findTop10ByNameContainingIgnoreCaseOrderByNameAsc(q).stream().map(CommuneDto::of).toList();
    }

    @GetMapping("/{insee}")
    public CommuneDto get(@PathVariable String insee) {
        return CommuneDto.of(find(insee));
    }

    /** GET /api/communes/69123/pollens?days=4 — tous les pollens, aujourd'hui et les jours suivants. */
    @GetMapping("/{insee}/pollens")
    public List<DayPollensDto> pollens(@PathVariable String insee,
                                       @RequestParam(defaultValue = "4") @Min(1) @Max(4) int days) {
        Commune commune = find(insee);
        LocalDate today = LocalDate.now(clock);
        return conditions.forCommune(commune, today, today.plusDays(days - 1L)).stream()
                .map(CommuneController::toDto)
                .toList();
    }

    private static DayPollensDto toDto(DailyConditions day) {
        List<PollenLevelDto> levels = Arrays.stream(Taxon.values())
                .map(t -> new PollenLevelDto(t, t.label(), day.concentration(t), t.levelFor(day.concentration(t))))
                .toList();
        return new DayPollensDto(day.date(), levels);
    }

    private Commune find(String insee) {
        return communes.findByInseeCode(insee)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commune inconnue : " + insee));
    }
}
