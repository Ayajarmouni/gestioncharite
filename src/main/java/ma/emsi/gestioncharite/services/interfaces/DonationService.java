package ma.emsi.gestioncharite.services.interfaces;

import ma.emsi.gestioncharite.entities.Donation;
import java.util.List;
import java.util.Optional;

public interface DonationService {

    Donation save(Donation donation);
    // enregistrer un don

    Optional<Donation> findById(Long id);

    List<Donation> findByUserId(Long userId);
    // historique des dons d'un user

    List<Donation> findByCharityActionId(Long actionId);
    // dons pour une action

    Double getTotalCollecte(Long actionId);
    // total collecté pour une action
}