package sn.edu.isepat.Yoon.services.paiement;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import sn.edu.isepat.Yoon.exceptions.users.PaymentException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

// ============= WavePaymentService =============
@Service
@RequiredArgsConstructor
@Slf4j
public class WavePaymentService {

    private final RestTemplate restTemplate;

    @Value("${payment.wave.api-url:https://api.wave.com/v1}")
    private String waveApiUrl;

    @Value("${payment.wave.api-key:}")
    private String waveApiKey;

    @Value("${payment.wave.merchant-id:}")
    private String waveMerchantId;

    @Value("${payment.wave.callback-url:}")
    private String callbackUrl;

    /**
     * Initier un paiement Wave
     */
    public String initierPaiement(String transactionId, BigDecimal montant, String numeroPaiement) {
        log.info("Initiation d'un paiement Wave. Transaction: {}, Montant: {}", transactionId, montant);

        try {
            // Préparer la requête
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("amount", montant);
            requestBody.put("currency", "XOF");
            requestBody.put("phone_number", formatPhoneNumber(numeroPaiement));
            requestBody.put("merchant_id", waveMerchantId);
            requestBody.put("transaction_id", transactionId);
            requestBody.put("callback_url", callbackUrl + "/api/paiements/callback/wave");
            requestBody.put("description", "Paiement consultation juridique");

            // Configurer les headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(waveApiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // Appel à l'API Wave
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    waveApiUrl + "/payments/initiate",
                    entity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String referenceExterne = (String) response.getBody().get("reference");
                log.info("Paiement Wave initié. Référence: {}", referenceExterne);
                return referenceExterne;
            } else {
                throw new PaymentException("Échec de l'initiation du paiement Wave");
            }

        } catch (Exception e) {
            log.error("Erreur lors de l'initiation du paiement Wave", e);
            throw new PaymentException("Erreur Wave: " + e.getMessage());
        }
    }

    /**
     * Vérifier le statut d'un paiement Wave
     */
    public Map<String, Object> verifierStatut(String referenceExterne) {
        log.info("Vérification du statut Wave. Référence: {}", referenceExterne);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(waveApiKey);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    waveApiUrl + "/payments/status/" + referenceExterne,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            return response.getBody();

        } catch (Exception e) {
            log.error("Erreur lors de la vérification du statut Wave", e);
            throw new PaymentException("Erreur de vérification Wave: " + e.getMessage());
        }
    }

    /**
     * Annuler un paiement Wave
     */
    public void annulerPaiement(String referenceExterne) {
        log.info("Annulation du paiement Wave. Référence: {}", referenceExterne);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(waveApiKey);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            restTemplate.exchange(
                    waveApiUrl + "/payments/cancel/" + referenceExterne,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            log.info("Paiement Wave annulé avec succès");

        } catch (Exception e) {
            log.error("Erreur lors de l'annulation du paiement Wave", e);
            throw new PaymentException("Erreur d'annulation Wave: " + e.getMessage());
        }
    }

    private String formatPhoneNumber(String numero) {
        // Nettoyer et formater le numéro
        String cleaned = numero.replaceAll("[^0-9]", "");

        // Si le numéro commence par 00221, le remplacer par +221
        if (cleaned.startsWith("00221")) {
            return "+221" + cleaned.substring(5);
        }

        // Si le numéro commence par 221, ajouter +
        if (cleaned.startsWith("221")) {
            return "+" + cleaned;
        }

        // Si le numéro ne commence pas par +221, l'ajouter
        if (!cleaned.startsWith("+221")) {
            return "+221" + cleaned;
        }

        return cleaned;
    }
}


