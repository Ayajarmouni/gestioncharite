package ma.emsi.gestioncharite.services.impl;

import ma.emsi.gestioncharite.entities.Organization;
import ma.emsi.gestioncharite.entities.Organization.StatutOrganization;
import ma.emsi.gestioncharite.repositories.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import ma.emsi.gestioncharite.services.interfaces.OrganizationService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository organizationRepository;

    @Override
    public Organization save(Organization organization) {
        return organizationRepository.save(organization);
    }

    @Override
    public Optional<Organization> findById(Long id) {
        return organizationRepository.findById(id);
    }

    @Override
    public List<Organization> findAll() {
        return organizationRepository.findAll();
    }

    @Override
    public List<Organization> findByStatut(StatutOrganization statut) {
        return organizationRepository.findByStatut(statut);
    }

    @Override
    public List<Organization> findByAdminId(Long adminId) {
        return organizationRepository.findByAdminId(adminId);
    }

    @Override
    public Organization approuver(Long id) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation non trouvée"));
        org.setStatut(StatutOrganization.APPROVED);
        return organizationRepository.save(org);
    }

    @Override
    public Organization rejeter(Long id) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation non trouvée"));
        org.setStatut(StatutOrganization.REJECTED);
        return organizationRepository.save(org);
    }

    @Override
    public Organization update(Organization organization) {
        return organizationRepository.save(organization);
    }

    @Override
    public void delete(Long id) {
        organizationRepository.deleteById(id);
    }

    @Override
    public boolean existsByNumFiscal(String numFiscal) {
        return organizationRepository.existsByNumFiscal(numFiscal);
    }
}