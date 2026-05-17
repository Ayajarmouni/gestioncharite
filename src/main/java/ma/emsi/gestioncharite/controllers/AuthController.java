package ma.emsi.gestioncharite.controllers;

import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.services.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    // ----------------------------------------------------------------
    // PAGE LOGIN
    // ----------------------------------------------------------------
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Email ou mot de passe incorrect.");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "Vous avez été déconnecté.");
        }
        return "auth/login"; // → templates/auth/login.html
    }

    // ----------------------------------------------------------------
    // PAGE REGISTER (affichage du formulaire)
    // ----------------------------------------------------------------
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register"; // → templates/auth/register.html
    }

    // ----------------------------------------------------------------
    // REGISTER (traitement du formulaire)
    // ----------------------------------------------------------------
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
                           BindingResult result,
                           Model model) {

        // 1. Vérifier les erreurs de validation (@Email, @NotBlank...)
        if (result.hasErrors()) {
            return "auth/register";
        }

        // 2. Vérifier si l'email est déjà utilisé
        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("emailError", "Cet email est déjà utilisé.");
            return "auth/register";
        }

        // 3. Sauvegarder (le mot de passe est hashé dans UserServiceImpl)
        userService.saveUser(user);

        // 4. Rediriger vers login avec message de succès
        return "redirect:/login?registered=true";
    }

    // ----------------------------------------------------------------
    // PAGE D'ACCUEIL / DASHBOARD (après connexion)
    // ----------------------------------------------------------------
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard"; // → templates/dashboard.html
    }

    // ----------------------------------------------------------------
    // PAGE D'ACCUEIL PUBLIQUE
    // ----------------------------------------------------------------
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}