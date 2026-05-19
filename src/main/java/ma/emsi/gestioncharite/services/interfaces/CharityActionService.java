package ma.emsi.gestioncharite.services.interfaces;

import ma.emsi.gestioncharite.entities.CharityAction;

import java.util.List;
import java.util.Optional;

public interface CharityActionService {

    List<CharityAction> findAll();

    Optional<CharityAction> findById(Long id);

    List<CharityAction> search(String keyword);

    /** NOUVEAU : filtrer par catégorie */
    List<CharityAction> findByCategoryId(Long categoryId);

    /** NOUVEAU : recherche textuelle + filtre catégorie */
    List<CharityAction> searchByCategory(String keyword, Long categoryId);

    CharityAction save(CharityAction action);

    CharityAction update(CharityAction action);

    void delete(Long id);

    void archiver(Long id);

    void terminer(Long id);

    /** Met à jour le montant collecté après chaque don */
    void updateMontantActuel(Long actionId);
}