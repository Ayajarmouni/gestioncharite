package ma.emsi.gestioncharite.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.Donation;
import ma.emsi.gestioncharite.entities.Organization;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.repositories.CategoryRepository;
import ma.emsi.gestioncharite.repositories.CharityActionRepository;
import ma.emsi.gestioncharite.repositories.DonationRepository;
import ma.emsi.gestioncharite.repositories.NotificationRepository;
import ma.emsi.gestioncharite.repositories.OrganizationRepository;
import ma.emsi.gestioncharite.repositories.UserRepository;
import ma.emsi.gestioncharite.services.interfaces.UserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final CharityActionRepository charityActionRepository;
    private final CategoryRepository categoryRepository;
    private final DonationRepository donationRepository;
    private final NotificationRepository notificationRepository;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Email ou mot de passe incorrect.");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "Vous avez ete deconnecte.");
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
                           BindingResult result,
                           Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("emailError", "Cet email est deja utilise.");
            return "auth/register";
        }

        userService.saveUser(user);
        return "redirect:/login?registered=true";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalOrganizations", organizationRepository.count());
        model.addAttribute("totalActions", charityActionRepository.count());
        model.addAttribute("totalCategories", categoryRepository.count());
        model.addAttribute("totalDonations", donationRepository.count());
        model.addAttribute("totalNotifications", notificationRepository.count());

        BigDecimal totalCollecte = donationRepository.findAll().stream()
                .map(Donation::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("totalCollecte", totalCollecte);

        List<CharityAction> recentActions = charityActionRepository
                .findAll(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")))
                .getContent();
        model.addAttribute("recentActions", recentActions);

        if (principal != null) {
            userService.findByEmail(principal.getName()).ifPresent(user -> {
                List<Organization> myOrganizations = organizationRepository.findByAdminId(user.getId());
                List<Donation> myDonations = donationRepository.findByUserId(user.getId());
                long unreadNotifications = notificationRepository.countByUserAndReadFalse(user);

                BigDecimal myTotalDonations = myDonations.stream()
                        .map(Donation::getAmount)
                        .filter(amount -> amount != null)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                model.addAttribute("currentUser", user);
                model.addAttribute("myOrganizationsCount", myOrganizations.size());
                model.addAttribute("myDonationsCount", myDonations.size());
                model.addAttribute("myTotalDonations", myTotalDonations);
                model.addAttribute("myUnreadNotifications", unreadNotifications);
            });
        }

        return "dashboard";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}
