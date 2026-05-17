package ma.emsi.gestioncharite.services.interfaces;

import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.CharityAction.StatutAction;
import java.util.List;
import java.util.Optional;

public interface CharityActionService {

    CharityAction save(CharityAction action);
    // créer une action

    Optional<CharityAction> findById(Long id);

    List<CharityAction> findAll();

    List<CharityAction> findByOrganizationId(Long organizationId);

    List<CharityAction> findByCategoryId(Long categoryId);

    List<CharityAction> findByStatut(StatutAction statut);

    List<CharityAction> search(String keyword);
    // recherche par mot clé

    CharityAction update(CharityAction action);

    CharityAction archiver(Long id);
    // archiver une action

    CharityAction terminer(Long id);
    // marquer comme terminée

    void delete(Long id);

    void updateMontantActuel(Long actionId);
    // recalcule le montant collecté après un don
}