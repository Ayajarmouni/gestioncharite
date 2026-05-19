package ma.emsi.gestioncharite.services.interfaces;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Service d'envoi d'emails transactionnels.
 */
public interface EmailService {

    /** Confirmation d'un don. */
    void sendDonationConfirmation(String toEmail, BigDecimal amount, String actionTitle);

    /** Confirmation d'inscription à une action. */
    void sendParticipationConfirmation(String toEmail, String actionTitle, LocalDate actionDate);

    /** Notification générique. */
    void sendEmail(String toEmail, String subject, String body);
}