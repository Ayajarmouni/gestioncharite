package ma.emsi.gestioncharite.mongo.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

/**
 * Document MongoDB stockant les métadonnées des médias (images/vidéos).
 * Le contenu binaire est dans GridFS ; ce document pointe dessus via gridFsId.
 */
@Document(collection = "media_files")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaFile {

    @Id
    private String id;

    @Indexed
    private Long charityActionId;     // action JPA à laquelle appartient ce média

    private String gridFsId;          // ObjectId GridFS du fichier binaire

    private String nomFichier;        // nom original du fichier uploadé

    private String contentType;       // "image/jpeg", "video/mp4", etc.

    private long taille;              // taille en octets

    private LocalDateTime uploadedAt;

    private Long uploadedByUserId;    // qui a uploadé

    @Builder.Default
    private boolean principale = false; // image principale de l'action
}
