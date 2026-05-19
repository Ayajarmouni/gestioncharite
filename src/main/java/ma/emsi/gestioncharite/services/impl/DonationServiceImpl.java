package ma.emsi.gestioncharite.services.impl;

import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.Donation;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.repositories.CharityActionRepository;
import ma.emsi.gestioncharite.repositories.DonationRepository;
import lombok.RequiredArgsConstructor;
import ma.emsi.gestioncharite.services.interfaces.CharityActionService;
import ma.emsi.gestioncharite.services.interfaces.DonationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DonationServiceImpl implements DonationService {

    private final DonationRepository      donationRepository;
    private final CharityActionService    charityActionService;
    private final CharityActionRepository charityActionRepository;

    @Override
    public Donation save(Donation donation) {
        Donation saved = donationRepository.save(donation);
        charityActionService.updateMontantActuel(donation.getCharityAction().getId());
        return saved;
    }

    // ─── Méthode utilisée par DonationController ────────────────────────
    @Override
    public Donation save(Long actionId, BigDecimal amount, String paymentMethod, User user) {
        CharityAction action = charityActionRepository.findById(actionId)
                .orElseThrow(() -> new RuntimeException("Action non trouvée : " + actionId));

        Donation donation = Donation.builder()
                .amount(amount)
                .methodePaiement(paymentMethod)
                .user(user)
                .charityAction(action)
                .build();

        return save(donation); // appelle save(Donation) qui met à jour montantActuel
    }

    @Override
    public Optional<Donation> findById(Long id) {
        return donationRepository.findById(id);
    }

    @Override
    public List<Donation> findByUserId(Long userId) {
        return donationRepository.findByUserId(userId);
    }

    @Override
    public List<Donation> findByUser(User user) {
        return donationRepository.findByUserId(user.getId());
    }

    @Override
    public List<Donation> findByCharityActionId(Long actionId) {
        return donationRepository.findByCharityActionId(actionId);
    }

    @Override
    public BigDecimal getTotalCollecte(Long actionId) {
        BigDecimal total = donationRepository.sumAmountByCharityActionId(actionId);
        return total != null ? total : BigDecimal.ZERO;
    }
}