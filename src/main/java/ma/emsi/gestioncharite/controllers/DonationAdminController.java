package ma.emsi.gestioncharite.controllers;

import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.Donation;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.repositories.CharityActionRepository;
import ma.emsi.gestioncharite.repositories.DonationRepository;
import ma.emsi.gestioncharite.repositories.UserRepository;
import ma.emsi.gestioncharite.services.interfaces.CharityActionService;
import ma.emsi.gestioncharite.services.interfaces.DonationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/donations")
public class DonationAdminController {

    private final DonationRepository donationRepository;
    private final DonationService donationService;
    private final CharityActionService charityActionService;
    private final UserRepository userRepository;
    private final CharityActionRepository charityActionRepository;

    public DonationAdminController(DonationRepository donationRepository,
                                   DonationService donationService,
                                   CharityActionService charityActionService,
                                   UserRepository userRepository,
                                   CharityActionRepository charityActionRepository) {
        this.donationRepository = donationRepository;
        this.donationService = donationService;
        this.charityActionService = charityActionService;
        this.userRepository = userRepository;
        this.charityActionRepository = charityActionRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("donations", donationRepository.findAll());
        return "donations/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("donation", findDonation(id));
        return "donations/detail";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("donation", new Donation());
        addFormData(model);
        return "donations/form";
    }

    @PostMapping
    public String create(@ModelAttribute("donation") Donation donation) {
        resolveRelations(donation);
        Donation saved = donationService.save(donation);
        return "redirect:/admin/donations/" + saved.getId();
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("donation", findDonation(id));
        addFormData(model);
        return "donations/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("donation") Donation donationForm) {
        Donation donation = findDonation(id);
        donation.setAmount(donationForm.getAmount());
        donation.setMethodePaiement(donationForm.getMethodePaiement());
        donation.setTransactionId(donationForm.getTransactionId());
        donation.setUser(donationForm.getUser());
        donation.setCharityAction(donationForm.getCharityAction());
        resolveRelations(donation);
        donationService.save(donation);
        return "redirect:/admin/donations/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        Donation donation = findDonation(id);
        Long actionId = donation.getCharityAction() != null ? donation.getCharityAction().getId() : null;
        donationRepository.deleteById(id);
        if (actionId != null) {
            charityActionService.updateMontantActuel(actionId);
        }
        return "redirect:/admin/donations";
    }

    private void addFormData(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("actions", charityActionRepository.findAll());
    }

    private Donation findDonation(Long id) {
        return donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Don non trouve"));
    }

    private void resolveRelations(Donation donation) {
        User user = userRepository.findById(donation.getUser().getId())
                .orElseThrow(() -> new RuntimeException("Utilisateur invalide"));
        CharityAction action = charityActionRepository.findById(donation.getCharityAction().getId())
                .orElseThrow(() -> new RuntimeException("Action invalide"));
        donation.setUser(user);
        donation.setCharityAction(action);
    }
}
