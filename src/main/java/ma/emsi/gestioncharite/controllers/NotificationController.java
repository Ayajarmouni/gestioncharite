package ma.emsi.gestioncharite.controllers;

import ma.emsi.gestioncharite.entities.Notification;
import ma.emsi.gestioncharite.entities.NotificationType;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.repositories.NotificationRepository;
import ma.emsi.gestioncharite.repositories.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationController(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("notifications", notificationRepository.findAll());
        return "notifications/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("notification", findNotification(id));
        return "notifications/detail";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("notification", new Notification());
        addFormData(model);
        return "notifications/form";
    }

    @PostMapping
    public String create(@ModelAttribute("notification") Notification notification) {
        resolveUser(notification);
        if (notification.getSentDate() == null) {
            notification.setSentDate(LocalDateTime.now());
        }
        Notification saved = notificationRepository.save(notification);
        return "redirect:/notifications/" + saved.getId();
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("notification", findNotification(id));
        addFormData(model);
        return "notifications/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("notification") Notification notificationForm) {
        Notification notification = findNotification(id);
        notification.setSubject(notificationForm.getSubject());
        notification.setMessage(notificationForm.getMessage());
        notification.setRead(notificationForm.isRead());
        notification.setType(notificationForm.getType());
        notification.setUser(notificationForm.getUser());
        resolveUser(notification);
        notificationRepository.save(notification);
        return "redirect:/notifications/" + id;
    }

    @GetMapping("/{id}/read")
    public String markAsReadFromNavbar(@PathVariable Long id) {
        return markAsRead(id);
    }

    @PostMapping("/{id}/read")
    public String markAsRead(@PathVariable Long id) {
        Notification notification = findNotification(id);
        notification.setRead(true);
        notificationRepository.save(notification);
        return "redirect:/notifications/" + id;
    }

    @GetMapping("/markAllRead")
    public String markAllReadFromNavbar() {
        notificationRepository.findAll().forEach(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
        return "redirect:/notifications";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        notificationRepository.deleteById(id);
        return "redirect:/notifications";
    }

    private void addFormData(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("types", NotificationType.values());
    }

    private Notification findNotification(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification non trouvee"));
    }

    private void resolveUser(Notification notification) {
        if (notification.getUser() == null || notification.getUser().getId() == null) {
            throw new RuntimeException("Utilisateur obligatoire");
        }
        User user = userRepository.findById(notification.getUser().getId())
                .orElseThrow(() -> new RuntimeException("Utilisateur invalide"));
        notification.setUser(user);
    }
}
