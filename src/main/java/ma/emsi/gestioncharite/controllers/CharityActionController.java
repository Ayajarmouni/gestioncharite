package ma.emsi.gestioncharite.controllers;

import ma.emsi.gestioncharite.entities.Category;
import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.CharityAction.StatutAction;
import ma.emsi.gestioncharite.entities.Organization;
import ma.emsi.gestioncharite.repositories.CategoryRepository;
import ma.emsi.gestioncharite.repositories.OrganizationRepository;
import ma.emsi.gestioncharite.services.interfaces.CharityActionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/actions")
public class CharityActionController {

    private final CharityActionService charityActionService;
    private final OrganizationRepository organizationRepository;
    private final CategoryRepository categoryRepository;

    public CharityActionController(CharityActionService charityActionService,
                                   OrganizationRepository organizationRepository,
                                   CategoryRepository categoryRepository) {
        this.charityActionService = charityActionService;
        this.organizationRepository = organizationRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * Liste des actions avec recherche textuelle ET filtre par catégorie.
     */
    @GetMapping
    public String list(@RequestParam(required = false) String search,
                       @RequestParam(required = false) Long categoryId,
                       Model model) {

        List<CharityAction> actions;

        if (categoryId != null) {
            // Filtre par catégorie (avec recherche textuelle optionnelle)
            actions = (search != null && !search.isBlank())
                    ? charityActionService.searchByCategory(search, categoryId)
                    : charityActionService.findByCategoryId(categoryId);
        } else {
            actions = (search != null && !search.isBlank())
                    ? charityActionService.search(search)
                    : charityActionService.findAll();
        }

        model.addAttribute("actions", actions);
        model.addAttribute("search", search);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("selectedCategoryId", categoryId);
        return "actions/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("action", findAction(id));
        return "actions/detail";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("action", new CharityAction());
        addFormData(model);
        return "actions/form";
    }

    @PostMapping
    public String create(@ModelAttribute("action") CharityAction action) {
        resolveRelations(action);
        CharityAction saved = charityActionService.save(action);
        return "redirect:/actions/" + saved.getId();
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("action", findAction(id));
        addFormData(model);
        return "actions/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("action") CharityAction actionForm) {
        CharityAction action = findAction(id);
        action.setTitle(actionForm.getTitle());
        action.setDescription(actionForm.getDescription());
        action.setDateAction(actionForm.getDateAction());
        action.setLieu(actionForm.getLieu());
        action.setObjectifCollecte(actionForm.getObjectifCollecte());
        action.setMediaUrl(actionForm.getMediaUrl());
        action.setStatut(actionForm.getStatut());
        action.setOrganization(actionForm.getOrganization());
        action.setCategory(actionForm.getCategory());
        resolveRelations(action);
        charityActionService.update(action);
        return "redirect:/actions/" + id;
    }

    @PostMapping("/{id}/archiver")
    public String archiver(@PathVariable Long id) {
        charityActionService.archiver(id);
        return "redirect:/actions/" + id;
    }

    @PostMapping("/{id}/terminer")
    public String terminer(@PathVariable Long id) {
        charityActionService.terminer(id);
        return "redirect:/actions/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        charityActionService.delete(id);
        return "redirect:/actions";
    }

    // ─── Helpers ───────────────────────────────────────────────────────────
    private void addFormData(Model model) {
        model.addAttribute("organizations", organizationRepository.findAll());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("statuts", StatutAction.values());
    }

    private CharityAction findAction(Long id) {
        return charityActionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Action non trouvée : " + id));
    }

    private void resolveRelations(CharityAction action) {
        if (action.getOrganization() != null && action.getOrganization().getId() != null) {
            Organization organization = organizationRepository.findById(action.getOrganization().getId())
                    .orElseThrow(() -> new RuntimeException("Organisation invalide"));
            action.setOrganization(organization);
        }
        if (action.getCategory() != null && action.getCategory().getId() != null) {
            Category category = categoryRepository.findById(action.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Catégorie invalide"));
            action.setCategory(category);
        } else {
            action.setCategory(null);
        }
    }
}