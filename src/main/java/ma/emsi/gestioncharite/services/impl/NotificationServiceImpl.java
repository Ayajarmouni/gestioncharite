package ma.emsi.gestioncharite.services.impl;

import ma.emsi.gestioncharite.entities.Notification;
import ma.emsi.gestioncharite.entities.NotificationType;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.repositories.NotificationRepository;
import ma.emsi.gestioncharite.services.interfaces.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor  // génère le constructeur avec les injections
@Slf4j                    // génère log.info(), log.error()...
public class NotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;
    private final NotificationRepository notificationRepository;

    // ════════════════════════════════════════
    //  EMAILS
    // ════════════════════════════════════════

    @Override
    public void sendDonationConfirmation(String toEmail, BigDecimal amount, String actionTitle) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("✅ Confirmation de votre don - " + actionTitle);
            message.setText(
                    "Bonjour,\n\n" +
                            "Merci pour votre généreux don de " + amount + " MAD\n" +
                            "à l'action caritative : « " + actionTitle + " »\n\n" +
                            "Votre soutien fait vraiment la différence ❤️\n\n" +
                            "Cordialement,\nL'équipe GestionCharité"
            );
            mailSender.send(message);
            log.info("Email don envoyé à {}", toEmail);

        } catch (Exception e) {
            log.error("Erreur envoi email don à {} : {}", toEmail, e.getMessage());
        }
    }

    @Override
    public void sendParticipationConfirmation(String toEmail, String actionTitle, LocalDate actionDate) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("📅 Inscription confirmée - " + actionTitle);
            message.setText(
                    "Bonjour,\n\n" +
                            "Votre inscription à l'action : « " + actionTitle + " » est confirmée.\n" +
                            "Date de l'événement : " + actionDate + "\n\n" +
                            "Merci de votre engagement ! 🙏\n\n" +
                            "Cordialement,\nL'équipe GestionCharité"
            );
            mailSender.send(message);
            log.info("Email participation envoyé à {}", toEmail);

        } catch (Exception e) {
            log.error("Erreur envoi email participation à {} : {}", toEmail, e.getMessage());
        }
    }

    @Override
    public void sendWelcomeEmail(String toEmail, String firstName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("🎉 Bienvenue sur GestionCharité !");
            message.setText(
                    "Bonjour " + firstName + ",\n\n" +
                            "Bienvenue sur GestionCharité ! 🌿\n" +
                            "Votre compte a été créé avec succès.\n\n" +
                            "Vous pouvez maintenant :\n" +
                            "  • Explorer les actions caritatives\n" +
                            "  • Faire des dons\n" +
                            "  • Participer aux événements\n\n" +
                            "Cordialement,\nL'équipe GestionCharité"
            );
            mailSender.send(message);
            log.info("Email bienvenue envoyé à {}", toEmail);

        } catch (Exception e) {
            log.error("Erreur envoi email bienvenue à {} : {}", toEmail, e.getMessage());
        }
    }

    // ════════════════════════════════════════
    //  NOTIFICATIONS EN BASE DE DONNÉES
    // ════════════════════════════════════════

    @Override
    public void createNotification(User user, String subject, String message) {
        Notification notif = new Notification();
        notif.setUser(user);
        notif.setSubject(subject);
        notif.setMessage(message);
        notif.setSentDate(LocalDateTime.now());
        notif.setRead(false);
        notif.setType(NotificationType.PUSH);
        notificationRepository.save(notif);
        log.info("Notification créée pour {}", user.getEmail());
    }

    @Override
    public List<Notification> getNotificationsByUser(User user) {
        return notificationRepository.findByUserOrderBySentDateDesc(user);
    }

    @Override
    public List<Notification> getUnreadNotifications(User user) {
        return notificationRepository.findByUserAndReadFalseOrderBySentDateDesc(user);
    }

    @Override
    public long countUnread(User user) {
        return notificationRepository.countByUserAndReadFalse(user);
    }

    @Override
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notif -> {
            notif.setRead(true);
            notificationRepository.save(notif);
        });
    }

    @Override
    public void markAllAsRead(User user) {
        List<Notification> unread = notificationRepository
                .findByUserAndReadFalseOrderBySentDateDesc(user);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        log.info("Toutes les notifications marquées lues pour {}", user.getEmail());
    }
}