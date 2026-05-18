package ma.emsi.gestioncharite.mongo.repositories;

import ma.emsi.gestioncharite.mongo.entities.ActionLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActionLogRepository extends MongoRepository<ActionLog, String> {

    // Tous les logs d'un utilisateur, du plus récent au plus ancien
    List<ActionLog> findByUserIdOrderByTimestampDesc(Long userId);

    // Logs d'une action de charité
    List<ActionLog> findByCharityActionIdOrderByTimestampDesc(Long charityActionId);

    // Logs par type d'événement
    List<ActionLog> findByTypeOrderByTimestampDesc(String type);

    // Logs d'un user filtrés par type (ex: tous les dons d'un user)
    List<ActionLog> findByUserIdAndTypeOrderByTimestampDesc(Long userId, String type);

    // Logs entre deux dates (rapports, dashboard)
    List<ActionLog> findByTimestampBetweenOrderByTimestampDesc(
            LocalDateTime debut, LocalDateTime fin);

    // Compter les événements d'un type pour un user
    long countByUserIdAndType(Long userId, String type);

    // Derniers N logs (via Pageable dans le service)
    List<ActionLog> findTop50ByOrderByTimestampDesc();
}
