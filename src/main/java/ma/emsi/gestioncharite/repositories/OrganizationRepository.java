package ma.emsi.gestioncharite.repositories;

import ma.emsi.gestioncharite.entities.Organization;
import ma.emsi.gestioncharite.entities.Organization.StatutOrganization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    List<Organization> findByStatut(StatutOrganization statut);
    // ex: trouver toutes les orgs PENDING pour le super-admin

    List<Organization> findByAdminId(Long adminId);
    // trouver les orgs d'un utilisateur

    boolean existsByNumFiscal(String numFiscal);
    // vérifie si le numéro fiscal existe déjà
}