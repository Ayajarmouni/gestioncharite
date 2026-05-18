package ma.emsi.gestioncharite.mongo.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.emsi.gestioncharite.mongo.entities.ActionLog;
import ma.emsi.gestioncharite.mongo.repositories.ActionLogRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Service de logging vers MongoDB.
 * Les appels sont @Async : le log ne bloque jamais la réponse HTTP.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ActionLogService {

    private final ActionLogRepository actionLogRepository;

    /**
     * Enregistre un log avec métadonnées supplémentaires.
     * Appelé de façon asynchrone pour ne pas impacter les perfs.
     */
    @Async
    public void log(String type,
                    Long userId,
                    String userEmail,
                    Long charityActionId,
                    String actionTitre,
                    String description,
                    Map<String, Object> metadata) {
        try {
            ActionLog entry = ActionLog.builder()
                    .type(type)
                    .userId(userId)
                    .userEmail(userEmail)
                    .charityActionId(charityActionId)
                    .actionTitre(actionTitre)
                    .description(description)
                    .metadata(metadata)
                    .timestamp(LocalDateTime.now())
                    .build();
            actionLogRepository.save(entry);
        } catch (Exception e) {
            // Le logging ne doit jamais faire planter l'appel principal
            log.error("Erreur lors de l'écriture du log MongoDB : {}", e.getMessage());
        }
    }

    /** Raccourci sans métadonnées */
    @Async
    public void log(String type, Long userId, String userEmail,
                    Long charityActionId, String actionTitre, String description) {
        log(type, userId, userEmail, charityActionId, actionTitre, description, null);
    }

    public List<ActionLog> getLogsParUser(Long userId) {
        return actionLogRepository.findByUserIdOrderByTimestampDesc(userId);
    }

    public List<ActionLog> getLogsParAction(Long charityActionId) {
        return actionLogRepository.findByCharityActionIdOrderByTimestampDesc(charityActionId);
    }

    public List<ActionLog> getLogsParType(String type) {
        return actionLogRepository.findByTypeOrderByTimestampDesc(type);
    }

    public List<ActionLog> getLogsDerniers50() {
        return actionLogRepository.findTop50ByOrderByTimestampDesc();
    }

    public List<ActionLog> getLogsEntreDates(LocalDateTime debut, LocalDateTime fin) {
        return actionLogRepository.findByTimestampBetweenOrderByTimestampDesc(debut, fin);
    }

    public long compterDonsUser(Long userId) {
        return actionLogRepository.countByUserIdAndType(userId, "DON_EFFECTUE");
    }
}
