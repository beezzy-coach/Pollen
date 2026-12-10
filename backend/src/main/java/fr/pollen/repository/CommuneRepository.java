package fr.pollen.repository;

import fr.pollen.model.Commune;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommuneRepository extends JpaRepository<Commune, Long> {

    Optional<Commune> findByInseeCode(String inseeCode);

    /** Recherche simple par nom. Les accents (« saint etienne ») sont gérés par POL-008. */
    List<Commune> findTop10ByNameContainingIgnoreCaseOrderByNameAsc(String query);
}
