package ma.emsi.gestioncharite.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.emsi.gestioncharite.services.interfaces.EmailService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Implémentation de l'envoi d'emails via Spring Mail (SMTP Gmail).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void sendDonationConfirmation(String toEmail, BigDecimal amount, String actionTitle) {
        String subject = "✅ Confirmation de votre don - " + actionTitle;
        String body = "Bonjour,\n\n" +
                "Merci pour votre généreux don de " + amount + " MAD\n" +
                "à l'action caritative : « " + actionTitle + " »\n\n" +
                "Votre soutien fait vraiment la différence ❤️\n\n" +
                "Cordialement,\nL'équipe GestionCharité";
        sendEmail(toEmail, subject, body);
    }

    @Override
    public void sendParticipationConfirmation(String toEmail, String actionTitle, LocalDate actionDate) {
        String subject = "📅 Inscription confirmée - " + actionTitle;
        String body = "Bonjour,\n\n" +
                "Votre inscription à l'action : « " + actionTitle + " » est confirmée.\n" +
                "Date de l'événement : " + (actionDate != null ? actionDate.format(DATE_FMT) : "à définir") + "\n\n" +
                "Nous comptons sur votre présence !\n\n" +
                "Cordialement,\nL'équipe GestionCharité";
        sendEmail(toEmail, subject, body);
    }

    @Override
    public void sendEmail(String toEmail, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email envoyé à {} : {}", toEmail, subject);
        } catch (Exception e) {
            log.error("Erreur envoi email à {} : {}", toEmail, e.getMessage());
        }
    }
}