package ma.emsi.gestioncharite.controllers;

import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.Donation;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.services.interfaces.DonationService;
import ma.emsi.gestioncharite.services.interfaces.NotificationService;
import ma.emsi.gestioncharite.services.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
@RequestMapping("/donations")
public class DonationController {

    private final DonationService     donationService;
    private final NotificationService notificationService;
    private final UserService         userService;

    // ══════════════════════════════════════════════════
    //  POST /donations  →  Faire un don
    // ══════════════════════════════════════════════════
    @PostMapping
    public String faireDon(
            @RequestParam Long       actionId,
            @RequestParam BigDecimal amount,
            @RequestParam String     paymentMethod,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        // 1️⃣ Récupérer l'utilisateur connecté depuis la BDD (orElseThrow pour déballer l'Optional)
        User user = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // 2️⃣ Sauvegarder le don en base (via la méthode dédiée du service)
        Donation donation = donationService.save(actionId, amount, paymentMethod, user);
        CharityAction action = donation.getCharityAction();

        // 3️⃣ Envoyer email de confirmation (Spring Mail)
        notificationService.sendDonationConfirmation(
                user.getEmail(),
                donation.getAmount(),
                action.getTitle()
        );

        // 4️⃣ Créer notification en BDD (visible dans la cloche navbar)
        notificationService.createNotification(
                user,
                "Don confirmé ✅",
                "Votre don de " + amount + " MAD pour « " + action.getTitle() + " » a été reçu."
        );

        // 5️⃣ Message flash de succès + redirection
        redirectAttributes.addFlashAttribute("successMessage",
                "Merci ! Votre don de " + amount + " MAD a bien été enregistré.");

        return "redirect:/actions/" + actionId + "?success";
    }

    // ══════════════════════════════════════════════════
    //  GET /donations/history  →  Historique des dons
    // ══════════════════════════════════════════════════
    @GetMapping("/history")
    public String historique(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        User user = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        model.addAttribute("donations", donationService.findByUser(user));
        model.addAttribute("pageTitle", "Mes dons");
        return "donations/history";
    }
}