package ma.emsi.gestioncharite.mongo.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.Donation;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.repositories.CharityActionRepository;
import ma.emsi.gestioncharite.repositories.DonationRepository;
import ma.emsi.gestioncharite.services.interfaces.CharityActionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service PayPal – intégration via l'API REST PayPal.
 *
 * Flux standard :
 *   1. Le front appelle POST /api/dons/paypal/create  → on crée un Order PayPal
 *   2. PayPal redirige l'utilisateur vers son UI de confirmation
 *   3. Après confirmation, le front appelle POST /api/dons/paypal/capture/{orderId}
 *   4. On enregistre le Donation en base et on loggue dans MongoDB
 *
 * Prérequis dans application.properties :
 *   paypal.client-id=...
 *   paypal.client-secret=...
 *   paypal.mode=sandbox   (ou "live" en prod)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PayPalService {

    @Value("${paypal.client-id}")
    private String clientId;

    @Value("${paypal.client-secret}")
    private String clientSecret;

    @Value("${paypal.mode:sandbox}")
    private String mode;

    private final DonationRepository donationRepository;
    private final CharityActionRepository charityActionRepository;
    private final CharityActionService charityActionService;
    private final ActionLogService actionLogService;

    /**
     * Retourne l'URL de base de l'API PayPal selon le mode.
     */
    private String getApiBase() {
        return "sandbox".equalsIgnoreCase(mode)
                ? "https://api-m.sandbox.paypal.com"
                : "https://api-m.paypal.com";
    }

    /**
     * Étape 1 – Crée un Order PayPal et retourne son ID.
     * Le front redirige ensuite l'utilisateur vers PayPal pour approbation.
     *
     * @param montant         montant en MAD (converti en USD côté front si nécessaire)
     * @param charityActionId action bénéficiaire
     * @param returnUrl       URL de retour après confirmation PayPal
     * @param cancelUrl       URL si l'utilisateur annule
     * @return orderId PayPal à renvoyer au front
     */
    public String creerOrder(Double montant,
                              Long charityActionId,
                              String returnUrl,
                              String cancelUrl) throws Exception {

        String accessToken = getAccessToken();
        String devise = "USD"; // PayPal n'accepte pas MAD – convertir si besoin

        String body = String.format("""
            {
              "intent": "CAPTURE",
              "purchase_units": [{
                "amount": { "currency_code": "%s", "value": "%.2f" },
                "description": "Don pour action charité #%d"
              }],
              "application_context": {
                "return_url": "%s",
                "cancel_url": "%s"
              }
            }
        """, devise, montant, charityActionId, returnUrl, cancelUrl);

        java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
        java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(getApiBase() + "/v2/checkout/orders"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body))
                .build();

        java.net.http.HttpResponse<String> response =
                client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 201) {
            throw new RuntimeException("PayPal Order échoué : " + response.body());
        }

        // Parser l'ID de l'order depuis la réponse JSON (simple extraction)
        String responseBody = response.body();
        int idx = responseBody.indexOf("\"id\":\"") + 6;
        return responseBody.substring(idx, responseBody.indexOf("\"", idx));
    }

    /**
     * Étape 2 – Capture le paiement après approbation de l'utilisateur.
     * Enregistre le Donation en base et loggue dans MongoDB.
     *
     * @return le Donation persisté
     */
    public Donation capturerPaiement(String orderId,
                                      Long charityActionId,
                                      User user,
                                      Double montant) throws Exception {

        String accessToken = getAccessToken();

        java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
        java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(
                        getApiBase() + "/v2/checkout/orders/" + orderId + "/capture"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .POST(java.net.http.HttpRequest.BodyPublishers.noBody())
                .build();

        java.net.http.HttpResponse<String> response =
                client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 201) {
            // Log de l'échec dans MongoDB
            actionLogService.log(
                    "DON_ECHEC", user.getId(), user.getEmail(),
                    charityActionId, null,
                    "Échec capture PayPal : " + orderId,
                    Map.of("orderId", orderId, "status", response.statusCode())
            );
            throw new RuntimeException("Capture PayPal échouée : " + response.body());
        }

        // Enregistrer le don en base JPA
        CharityAction action = charityActionRepository.findById(charityActionId)
                .orElseThrow(() -> new RuntimeException("Action introuvable"));

        Donation donation = Donation.builder()
                .montant(montant)
                .methodePaiement("PAYPAL")
                .transactionId(orderId)
                .user(user)
                .charityAction(action)
                .build();

        Donation saved = donationRepository.save(donation);

        // Mettre à jour le montant collecté de l'action
        charityActionService.updateMontantActuel(charityActionId);

        // Log du succès dans MongoDB
        actionLogService.log(
                "DON_CONFIRME", user.getId(), user.getEmail(),
                charityActionId, action.getTitre(),
                String.format("Don de %.2f via PayPal confirmé", montant),
                Map.of("orderId", orderId, "montant", montant, "devise", "USD")
        );

        log.info("Don PayPal confirmé : {} pour l'action {}", orderId, charityActionId);
        return saved;
    }

    /**
     * Obtient un token d'accès OAuth2 depuis PayPal.
     */
    private String getAccessToken() throws Exception {
        String credentials = java.util.Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes());

        java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
        java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(getApiBase() + "/v1/oauth2/token"))
                .header("Authorization", "Basic " + credentials)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(java.net.http.HttpRequest.BodyPublishers
                        .ofString("grant_type=client_credentials"))
                .build();

        java.net.http.HttpResponse<String> response =
                client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Impossible d'obtenir le token PayPal");
        }

        String body = response.body();
        int idx = body.indexOf("\"access_token\":\"") + 16;
        return body.substring(idx, body.indexOf("\"", idx));
    }
}
