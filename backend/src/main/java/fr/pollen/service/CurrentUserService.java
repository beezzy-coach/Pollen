package fr.pollen.service;

import fr.pollen.model.AppUser;
import fr.pollen.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Personne « connectée ».
 *
 * <p>En attendant l'authentification (POL-010), c'est toujours la personne de démonstration
 * définie par {@code pollen.demo-user-email}.
 */
@Service
public class CurrentUserService {

    private final AppUserRepository users;
    private final String demoEmail;

    public CurrentUserService(AppUserRepository users, @Value("${pollen.demo-user-email}") String demoEmail) {
        this.users = users;
        this.demoEmail = demoEmail;
    }

    public AppUser get() {
        // TODO: À implémenter par le développeur (POL-010)
        // Lire l'utilisateur depuis le jeton JWT de la requête au lieu de la personne de démonstration.
        return users.findByEmail(demoEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Aucune personne connectée"));
    }
}
