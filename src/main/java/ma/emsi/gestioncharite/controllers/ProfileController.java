package ma.emsi.gestioncharite.controllers;

import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.services.interfaces.UserService;
import ma.emsi.gestioncharite.repositories.DonationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/profil")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final DonationRepository donationRepository;

    // ----------------------------------------------------------------
    // AFFICHER LE PROFIL
    // ----------------------------------------------------------------
    @GetMapping
    public String profil(Principal principal, Model model) {
        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Historique des dons
        model.addAttribute("user", user);
        model.addAttribute("dons", donationRepository.findByUserId(user.getId()));
        return "profil/profil";
    }

    // ----------------------------------------------------------------
    // FORMULAIRE MODIFICATION DU PROFIL
    // ----------------------------------------------------------------
    @GetMapping("/modifier")
    public String modifierForm(Principal principal, Model model) {
        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        model.addAttribute("user", user);
        return "profil/modifier";
    }

    // ----------------------------------------------------------------
    // TRAITEMENT MODIFICATION
    // ----------------------------------------------------------------
    @PostMapping("/modifier")
    public String modifier(@ModelAttribute("user") User userForm,
                           Principal principal) {

        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // On ne met à jour que les champs autorisés
        user.setNom(userForm.getNom());
        user.setPrenom(userForm.getPrenom());
        // On ne touche pas à l'email ni au mot de passe ici

        userService.updateUser(user);
        return "redirect:/profil?updated=true";
    }
}