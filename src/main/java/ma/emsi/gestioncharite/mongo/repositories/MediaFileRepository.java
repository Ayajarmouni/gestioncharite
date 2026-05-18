package ma.emsi.gestioncharite.mongo.repositories;

import ma.emsi.gestioncharite.mongo.entities.MediaFile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MediaFileRepository extends MongoRepository<MediaFile, String> {

    // Tous les médias d'une action
    List<MediaFile> findByCharityActionId(Long charityActionId);

    // Image principale d'une action
    Optional<MediaFile> findByCharityActionIdAndPrincipaleTrue(Long charityActionId);

    // Supprimer tous les médias d'une action (lors de la suppression de l'action)
    void deleteByCharityActionId(Long charityActionId);
}
