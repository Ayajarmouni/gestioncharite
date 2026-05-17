package ma.emsi.gestioncharite.repositories;

import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.CharityAction.StatutAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CharityActionRepository extends JpaRepository<CharityAction, Long> {

    List<CharityAction> findByOrganizationId(Long organizationId);
    // actions d'une organisation

    List<CharityAction> findByCategoryId(Long categoryId);
    // filtrer par catégorie

    List<CharityAction> findByStatut(StatutAction statut);
    // actions actives, archivées, terminées

    List<CharityAction> findByTitreContainingIgnoreCase(String keyword);
    // recherche par mot clé dans le titre
}