package ma.emsi.gestioncharite.repositories;

import ma.emsi.gestioncharite.entities.Notification;
import ma.emsi.gestioncharite.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserOrderBySentDateDesc(User user);

    List<Notification> findByUserAndReadFalseOrderBySentDateDesc(User user);

    long countByUserAndReadFalse(User user);
}