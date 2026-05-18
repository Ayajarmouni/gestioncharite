package ma.emsi.gestioncharite.mongo.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Document MongoDB pour les logs d'activité.
 * Stocké dans la collection "action_logs".
 *
 * Types d'événements possibles :
 *   ACTION_CREATED, ACTION_UPDATED, ACTION_ARCHIVED, ACTION_DELETED,
 *   DON_EFFECTUE, DON_CONFIRME, DON_ECHEC,
 *   MEDIA_UPLOADED, USER_LOGIN
 */
@Document(collection = "action_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActionLog {

    @Id
    private String id;

    @Indexed
    private String type;               // ex: "DON_EFFECTUE"

    @Indexed
    private Long userId;               // ID JPA de l'utilisateur

    @Indexed
    private Long charityActionId;      // ID JPA de l'action de charité

    private String userEmail;          // pour lisibilité sans JOIN
    private String actionTitre;        // idem

    private String description;        // message humain lisible

    private String ip;                 // IP du client (optionnel)

    @Indexed
    @CreatedDate
    private LocalDateTime timestamp;

    // Données supplémentaires libres : montant, transactionId, fileName...
    private Map<String, Object> metadata;
}
