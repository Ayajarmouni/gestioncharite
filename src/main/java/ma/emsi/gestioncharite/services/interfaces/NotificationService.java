package ma.emsi.gestioncharite.services.interfaces;

import ma.emsi.gestioncharite.entities.Notification;
import ma.emsi.gestioncharite.entities.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface NotificationService {

    // ── Email ──────────────────────────────────────
    void sendDonationConfirmation(String toEmail, BigDecimal amount, String actionTitle);

    void sendParticipationConfirmation(String toEmail, String actionTitle, LocalDate actionDate);

    void sendWelcomeEmail(String toEmail, String firstName);

    // ── Notifications en base ──────────────────────
    List<Notification> getNotificationsByUser(User user);

    List<Notification> getUnreadNotifications(User user);

    long countUnread(User user);

    void markAsRead(Long notificationId);

    void markAllAsRead(User user);

    void createNotification(User user, String subject, String message);
}