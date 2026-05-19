package ma.emsi.gestioncharite.repositories;

import ma.emsi.gestioncharite.entities.Donation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {

    List<Donation> findByUserId(Long userId);
    // historique des dons d'un utilisateur

    List<Donation> findByCharityActionId(Long charityActionId);
    // tous les dons pour une action

    @Query("SELECT SUM(d.amount) FROM Donation d WHERE d.charityAction.id = :actionId")
    BigDecimal sumAmountByCharityActionId(Long actionId);
    // calcule le total collecté pour une action (BigDecimal pour la précision)
}