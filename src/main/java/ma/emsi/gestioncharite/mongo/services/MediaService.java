package ma.emsi.gestioncharite.mongo.services;

import com.mongodb.client.gridfs.model.GridFSFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.emsi.gestioncharite.mongo.entities.MediaFile;
import ma.emsi.gestioncharite.mongo.repositories.MediaFileRepository;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MediaService {

    private final GridFsTemplate gridFsTemplate;
    private final MediaFileRepository mediaFileRepository;

    /**
     * Upload un fichier vers GridFS et enregistre ses métadonnées.
     * @return le MediaFile créé (avec son ID MongoDB)
     */
    public MediaFile upload(MultipartFile file,
                            Long charityActionId,
                            Long uploadedByUserId,
                            boolean principale) throws IOException {

        // 1. Stocker le binaire dans GridFS
        ObjectId gridFsId = gridFsTemplate.store(
                file.getInputStream(),
                file.getOriginalFilename(),
                file.getContentType()
        );

        // 2. Si ce média devient le principal, retirer l'ancien principal
        if (principale) {
            mediaFileRepository
                    .findByCharityActionIdAndPrincipaleTrue(charityActionId)
                    .ifPresent(old -> {
                        old.setPrincipale(false);
                        mediaFileRepository.save(old);
                    });
        }

        // 3. Créer et sauvegarder les métadonnées
        MediaFile mediaFile = MediaFile.builder()
                .charityActionId(charityActionId)
                .gridFsId(gridFsId.toString())
                .nomFichier(file.getOriginalFilename())
                .contentType(file.getContentType())
                .taille(file.getSize())
                .uploadedAt(LocalDateTime.now())
                .uploadedByUserId(uploadedByUserId)
                .principale(principale)
                .build();

        return mediaFileRepository.save(mediaFile);
    }

    /**
     * Récupère le flux binaire depuis GridFS pour un MediaFile donné.
     */
    public GridFsResource getResource(String gridFsId) {
        GridFSFile file = gridFsTemplate.findOne(
                new Query(Criteria.where("_id").is(new ObjectId(gridFsId)))
        );
        if (file == null) {
            throw new RuntimeException("Fichier introuvable dans GridFS : " + gridFsId);
        }
        return gridFsTemplate.getResource(file);
    }

    public List<MediaFile> getMediasParAction(Long charityActionId) {
        return mediaFileRepository.findByCharityActionId(charityActionId);
    }

    public Optional<MediaFile> getMediaPrincipal(Long charityActionId) {
        return mediaFileRepository.findByCharityActionIdAndPrincipaleTrue(charityActionId);
    }

    public Optional<MediaFile> findById(String id) {
        return mediaFileRepository.findById(id);
    }

    /**
     * Supprime un média : d'abord le binaire GridFS, puis les métadonnées.
     */
    public void supprimer(String mediaFileId) {
        mediaFileRepository.findById(mediaFileId).ifPresent(media -> {
            gridFsTemplate.delete(
                    new Query(Criteria.where("_id").is(new ObjectId(media.getGridFsId())))
            );
            mediaFileRepository.deleteById(mediaFileId);
            log.info("Média supprimé : {}", media.getNomFichier());
        });
    }

    /**
     * Supprime tous les médias d'une action (ex: lors de la suppression de l'action).
     */
    public void supprimerTousParAction(Long charityActionId) {
        mediaFileRepository.findByCharityActionId(charityActionId).forEach(media -> {
            gridFsTemplate.delete(
                    new Query(Criteria.where("_id").is(new ObjectId(media.getGridFsId())))
            );
        });
        mediaFileRepository.deleteByCharityActionId(charityActionId);
    }
}
