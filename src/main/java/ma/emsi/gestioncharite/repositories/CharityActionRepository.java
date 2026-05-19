package ma.emsi.gestioncharite.repositories;

import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.CharityAction.StatutAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharityActionRepository extends JpaRepository<CharityAction, Long> {

    List<CharityAction> findByOrganizationId(Long organizationId);

    List<CharityAction> findByCategoryId(Long categoryId);

    List<CharityAction> findByStatut(StatutAction statut);

    List<CharityAction> findByTitleContainingIgnoreCase(String keyword);

    /** NOUVEAU : recherche textuelle + filtre catégorie */
    List<CharityAction> findByTitleContainingIgnoreCaseAndCategoryId(String keyword, Long categoryId);
}