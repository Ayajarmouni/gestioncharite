package ma.emsi.gestioncharite.services.impl;

import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.CharityAction.StatutAction;
import ma.emsi.gestioncharite.repositories.CharityActionRepository;
import ma.emsi.gestioncharite.repositories.DonationRepository;
import lombok.RequiredArgsConstructor;
import ma.emsi.gestioncharite.services.interfaces.CharityActionService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CharityActionServiceImpl implements CharityActionService {

    private final CharityActionRepository charityActionRepository;
    private final DonationRepository donationRepository;

    @Override
    public CharityAction save(CharityAction action) {
        return charityActionRepository.save(action);
    }

    @Override
    public Optional<CharityAction> findById(Long id) {
        return charityActionRepository.findById(id);
    }

    @Override
    public List<CharityAction> findAll() {
        return charityActionRepository.findAll();
    }

    @Override
    public List<CharityAction> findByOrganizationId(Long organizationId) {
        return charityActionRepository.findByOrganizationId(organizationId);
    }

    @Override
    public List<CharityAction> findByCategoryId(Long categoryId) {
        return charityActionRepository.findByCategoryId(categoryId);
    }

    @Override
    public List<CharityAction> findByStatut(StatutAction statut) {
        return charityActionRepository.findByStatut(statut);
    }

    @Override
    public List<CharityAction> search(String keyword) {
        return charityActionRepository.findByTitreContainingIgnoreCase(keyword);
    }

    @Override
    public CharityAction update(CharityAction action) {
        return charityActionRepository.save(action);
    }

    @Override
    public CharityAction archiver(Long id) {
        CharityAction action = charityActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Action non trouvée"));
        action.setStatut(StatutAction.ARCHIVEE);
        return charityActionRepository.save(action);
    }

    @Override
    public CharityAction terminer(Long id) {
        CharityAction action = charityActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Action non trouvée"));
        action.setStatut(StatutAction.TERMINEE);
        return charityActionRepository.save(action);
    }

    @Override
    public void delete(Long id) {
        charityActionRepository.deleteById(id);
    }

    @Override
    public void updateMontantActuel(Long actionId) {
        Double total = donationRepository.sumMontantByCharityActionId(actionId);
        CharityAction action = charityActionRepository.findById(actionId)
                .orElseThrow(() -> new RuntimeException("Action non trouvée"));
        action.setMontantActuel(total != null ? total : 0.0);
        charityActionRepository.save(action);
    }
}