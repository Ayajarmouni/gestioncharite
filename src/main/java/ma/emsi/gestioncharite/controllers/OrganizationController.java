package ma.emsi.gestioncharite.controllers;

import jakarta.transaction.Transactional;
import ma.emsi.gestioncharite.entities.Organization;
import ma.emsi.gestioncharite.entities.Organization.StatutOrganization;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.services.interfaces.OrganizationService;
import ma.emsi.gestioncharite.services.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.security.Principal;

@Controller
@RequestMapping("/org")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;
    private final UserService userService;

    // ----------------------------------------------------------------
    // LISTE DES ORGANISATIONS DE L'UTILISATEUR CONNECTÉ
    // ----------------------------------------------------------------
    @GetMapping
    public String mesOrganisations(Principal principal, Model model) {
        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        model.addAttribute("organisations", organizationService.findByAdminId(user.getId()));
        return "org/liste";
    }

    // ----------------------------------------------------------------
    // FORMULAIRE CRÉATION D'UNE ORGANISATION
    // ----------------------------------------------------------------
    @GetMapping("/creer")
    public String creerForm(Model model) {
        model.addAttribute("organisation", new Organization());
        return "org/creer";
    }

    // ----------------------------------------------------------------
    // TRAITEMENT CRÉATION
    // ----------------------------------------------------------------
    @PostMapping("/creer")
    public String creer(@Valid @ModelAttribute("organisation") Organization organisation,
                        BindingResult result,
                        Principal principal,
                        Model model) {

        if (result.hasErrors()) {
            return "org/creer";
        }

        // Vérifier numéro fiscal unique
        if (organizationService.existsByNumFiscal(organisation.getNumFiscal())) {
            model.addAttribute("numFiscalError", "Ce numéro fiscal est déjà utilisé.");
            return "org/creer";
        }

        // Lier l'organisation à l'utilisateur connecté
        User admin = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        organisation.setAdmin(admin);
        organisation.setStatut(StatutOrganization.PENDING);

        organizationService.save(organisation);

        return "redirect:/org?created=true";
    }

    // ----------------------------------------------------------------
    // DÉTAIL D'UNE ORGANISATION
    // ----------------------------------------------------------------
    @GetMapping("/{id}")
    @Transactional
    public String detail(@PathVariable Long id, Model model) {
        Organization org = organizationService.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation non trouvée"));
        model.addAttribute("organisation", org);
        return "org/detail";
    }

    // ----------------------------------------------------------------
    // FORMULAIRE MODIFICATION
    // ----------------------------------------------------------------
    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model, Principal principal) {
        Organization org = organizationService.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation non trouvée"));

        // Seul l'admin de l'org peut la modifier
        if (!org.getAdmin().getEmail().equals(principal.getName())) {
            return "redirect:/org";
        }

        model.addAttribute("organisation", org);
        return "org/modifier";
    }

    // ----------------------------------------------------------------
    // TRAITEMENT MODIFICATION
    // ----------------------------------------------------------------
    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("organisation") Organization organisation,
                           BindingResult result) {
        if (result.hasErrors()) {
            return "org/modifier";
        }
        organisation.setId(id);
        organizationService.update(organisation);
        return "redirect:/org/" + id + "?updated=true";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Principal principal) {
        Organization org = organizationService.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation non trouvée"));

        if (org.getAdmin() == null || !org.getAdmin().getEmail().equals(principal.getName())) {
            return "redirect:/org";
        }

        organizationService.delete(id);
        return "redirect:/org?deleted=true";
    }

    // ================================================================
    // SECTION SUPER-ADMIN — Validation des organisations
    // ================================================================

    // Liste des organisations en attente (PENDING)
    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public String pending(Model model) {
        model.addAttribute("organisations",
                organizationService.findByStatut(StatutOrganization.PENDING));
        return "admin/org-pending";
    }

    // Liste de toutes les organisations
    @GetMapping("/admin/toutes")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public String toutes(Model model) {
        model.addAttribute("organisations", organizationService.findAll());
        return "admin/org-toutes";
    }

    // Approuver une organisation
    @PostMapping("/admin/{id}/approuver")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public String approuver(@PathVariable Long id) {
        organizationService.approuver(id);
        return "redirect:/org/admin/pending?approved=true";
    }

    // Rejeter une organisation
    @PostMapping("/admin/{id}/rejeter")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public String rejeter(@PathVariable Long id) {
        organizationService.rejeter(id);
        return "redirect:/org/admin/pending?rejected=true";
    }
}
