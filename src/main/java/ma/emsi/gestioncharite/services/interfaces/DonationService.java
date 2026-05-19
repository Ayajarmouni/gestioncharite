package ma.emsi.gestioncharite.services.interfaces;

import ma.emsi.gestioncharite.entities.Donation;
import ma.emsi.gestioncharite.entities.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DonationService {

    Donation save(Donation donation);
    // enregistrer un don (usage interne)

    Donation save(Long actionId, BigDecimal amount, String paymentMethod, User user);
    // enregistrer un don depuis le contrôleur (crée et persiste la Donation)

    Optional<Donation> findById(Long id);

    List<Donation> findByUserId(Long userId);
    // historique des dons d'un user

    List<Donation> findByUser(User user);
    // historique des dons d'un user (par objet User)

    List<Donation> findByCharityActionId(Long actionId);
    // dons pour une action

    BigDecimal getTotalCollecte(Long actionId);
    // total collecté pour une action
}