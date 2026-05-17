package ma.emsi.gestioncharite.services.impl;

import ma.emsi.gestioncharite.entities.Donation;
import ma.emsi.gestioncharite.repositories.DonationRepository;
import lombok.RequiredArgsConstructor;
import ma.emsi.gestioncharite.services.interfaces.CharityActionService;
import ma.emsi.gestioncharite.services.interfaces.DonationService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DonationServiceImpl implements DonationService {

    private final DonationRepository donationRepository;
    private final CharityActionService charityActionService;

    @Override
    public Donation save(Donation donation) {
        Donation saved = donationRepository.save(donation);
        // mettre à jour le montant collecté de l'action
        charityActionService.updateMontantActuel(
                donation.getCharityAction().getId()
        );
        return saved;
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
    public List<Donation> findByCharityActionId(Long actionId) {
        return donationRepository.findByCharityActionId(actionId);
    }

    @Override
    public Double getTotalCollecte(Long actionId) {
        Double total = donationRepository.sumMontantByCharityActionId(actionId);
        return total != null ? total : 0.0;
    }
}