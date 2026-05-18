package ma.emsi.gestioncharite.mongo.controllers;

import lombok.RequiredArgsConstructor;
import ma.emsi.gestioncharite.entities.Donation;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.mongo.entities.ActionLog;
import ma.emsi.gestioncharite.mongo.services.ActionLogService;
import ma.emsi.gestioncharite.mongo.services.PayPalService;
import ma.emsi.gestioncharite.repositories.UserRepository;
import ma.emsi.gestioncharite.services.interfaces.DonationService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * API REST pour les dons et paiements PayPal.
 * Base URL : /api/dons
 *
 * Flux PayPal :
 *   1. POST /api/dons/paypal/create   → crée un Order PayPal, retourne l'orderId
 *   2. L'utilisateur valide sur PayPal (redirection front)
 *   3. POST /api/dons/paypal/capture  → capture le paiement et persiste le Donation
 */
@RestController
@RequestMapping("/api/dons")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DonController {

    private final PayPalService payPalService;
    private final DonationService donationService;
    private final ActionLogService actionLogService;
    private final UserRepository userRepository;

    // ─────────────────────────────────────────────
    //  CONSULTATION DES DONS
    // ─────────────────────────────────────────────

    /** GET /api/dons/moi – historique des dons de l'utilisateur connecté */
    @GetMapping("/moi")
    public ResponseEntity<List<Donation>> messDons(Principal principal) {
        User user = getUserByEmail(principal.getName());
        return ResponseEntity.ok(donationService.findByUserId(user.getId()));
    }

    /** GET /api/dons/action/{actionId} – tous les dons pour une action */
    @GetMapping("/action/{actionId}")
    public ResponseEntity<List<Donation>> getDonsParAction(@PathVariable Long actionId) {
        return ResponseEntity.ok(donationService.findByCharityActionId(actionId));
    }

    /** GET /api/dons/action/{actionId}/total – montant total collecté */
    @GetMapping("/action/{actionId}/total")
    public ResponseEntity<Map<String, Object>> getTotal(@PathVariable Long actionId) {
        Double total = donationService.getTotalCollecte(actionId);
        return ResponseEntity.ok(Map.of("actionId", actionId, "totalCollecte", total));
    }

    // ─────────────────────────────────────────────
    //  PAYPAL – Étape 1 : créer l'Order
    // ─────────────────────────────────────────────

    /**
     * POST /api/dons/paypal/create
     * Body JSON : { "montant": 50.0, "charityActionId": 3,
     *               "returnUrl": "https://...", "cancelUrl": "https://..." }
     *
     * Retourne : { "orderId": "5O190127TN364715T" }
     */
    @PostMapping("/paypal/create")
    public ResponseEntity<Map<String, String>> creerOrderPayPal(
            @RequestBody Map<String, Object> body,
            Principal principal) {
        try {
            Double montant          = ((Number) body.get("montant")).doubleValue();
            Long   charityActionId  = ((Number) body.get("charityActionId")).longValue();
            String returnUrl        = (String) body.get("returnUrl");
            String cancelUrl        = (String) body.get("cancelUrl");

            String orderId = payPalService.creerOrder(montant, charityActionId, returnUrl, cancelUrl);

            // Log tentative de don
            User user = getUserByEmail(principal.getName());
            actionLogService.log(
                    "DON_INITIE", user.getId(), user.getEmail(),
                    charityActionId, null,
                    String.format("Don de %.2f initié via PayPal", montant),
                    Map.of("orderId", orderId, "montant", montant)
            );

            return ResponseEntity.ok(Map.of("orderId", orderId));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "Erreur PayPal : " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  PAYPAL – Étape 2 : capturer le paiement
    // ─────────────────────────────────────────────

    /**
     * POST /api/dons/paypal/capture
     * Body JSON : { "orderId": "5O190127TN364715T",
     *               "charityActionId": 3, "montant": 50.0 }
     *
     * Retourne le Donation persisté.
     */
    @PostMapping("/paypal/capture")
    public ResponseEntity<?> capturerPaiement(
            @RequestBody Map<String, Object> body,
            Principal principal) {
        try {
            String orderId         = (String) body.get("orderId");
            Long   charityActionId = ((Number) body.get("charityActionId")).longValue();
            Double montant         = ((Number) body.get("montant")).doubleValue();

            User user = getUserByEmail(principal.getName());

            Donation donation = payPalService.capturerPaiement(
                    orderId, charityActionId, user, montant);

            return ResponseEntity.status(HttpStatus.CREATED).body(donation);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "Capture échouée : " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  LOGS DES DONS (lecture)
    // ─────────────────────────────────────────────

    /** GET /api/dons/logs – derniers logs de type DON_* */
    @GetMapping("/logs")
    public ResponseEntity<List<ActionLog>> getLogsDons() {
        return ResponseEntity.ok(actionLogService.getLogsParType("DON_CONFIRME"));
    }

    // ─────────────────────────────────────────────
    //  Utilitaire privé
    // ─────────────────────────────────────────────

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + email));
    }
}
