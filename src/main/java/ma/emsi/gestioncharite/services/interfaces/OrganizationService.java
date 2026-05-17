package ma.emsi.gestioncharite.services.interfaces;

import ma.emsi.gestioncharite.entities.Organization;
import ma.emsi.gestioncharite.entities.Organization.StatutOrganization;
import java.util.List;
import java.util.Optional;

public interface OrganizationService {

    Organization save(Organization organization);
    // créer une organisation

    Optional<Organization> findById(Long id);

    List<Organization> findAll();

    List<Organization> findByStatut(StatutOrganization statut);
    // trouver les orgs PENDING pour le super-admin

    List<Organization> findByAdminId(Long adminId);
    // orgs d'un utilisateur

    Organization approuver(Long id);
    // super-admin approuve une org

    Organization rejeter(Long id);
    // super-admin rejette une org

    Organization update(Organization organization);
    // modifier les infos de l'org

    void delete(Long id);

    boolean existsByNumFiscal(String numFiscal);
}