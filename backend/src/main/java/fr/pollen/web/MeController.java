package fr.pollen.web;

import fr.pollen.model.AppUser;
import fr.pollen.model.UserAllergy;
import fr.pollen.repository.AppUserRepository;
import fr.pollen.service.CurrentUserService;
import fr.pollen.service.RiskService;
import fr.pollen.web.Dtos.AllergyDto;
import fr.pollen.web.Dtos.ProfileDto;
import fr.pollen.web.Dtos.RiskDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.HashSet;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Profil et risque personnel de la personne connectée. */
@RestController
@RequestMapping("/api/me")
public class MeController {

    private final CurrentUserService currentUser;
    private final AppUserRepository users;
    private final RiskService risk;

    public MeController(CurrentUserService currentUser, AppUserRepository users, RiskService risk) {
        this.currentUser = currentUser;
        this.users = users;
        this.risk = risk;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ProfileDto profile() {
        return ProfileDto.of(currentUser.get());
    }

    /** Remplace la liste des allergies. Un même pollen ne peut apparaître qu'une fois. */
    @PutMapping("/allergies")
    @Transactional
    public ProfileDto replaceAllergies(@RequestBody @Valid List<AllergyDto> allergies) {
        if (new HashSet<>(allergies.stream().map(AllergyDto::taxon).toList()).size() != allergies.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un même pollen est déclaré deux fois");
        }
        AppUser user = currentUser.get();
        user.getAllergies().clear();
        users.saveAndFlush(user); // supprime d'abord les anciennes lignes (contrainte d'unicité)
        allergies.forEach(a -> user.getAllergies().add(new UserAllergy(user, a.taxon(), a.sensitivity())));
        return ProfileDto.of(users.save(user));
    }

    /** GET /api/me/risk?days=4 — risque personnel d'aujourd'hui et des jours suivants. */
    @GetMapping("/risk")
    @Transactional(readOnly = true)
    public List<RiskDto> risk(@RequestParam(defaultValue = "4") @Min(1) @Max(4) int days) {
        return risk.forecast(currentUser.get(), days).stream().map(RiskDto::of).toList();
    }

    @GetMapping("/journal")
    public Object journal() {
        // TODO: À implémenter par le développeur (POL-015)
        // Journal des symptômes : donnée de santé, voir les règles R-08 et R-09 avant de commencer.
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Journal des symptômes : POL-015");
    }
}
