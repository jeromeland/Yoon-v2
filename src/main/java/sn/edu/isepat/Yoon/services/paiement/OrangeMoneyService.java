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

// ============= OrangeMoneyService =============
@Service
@RequiredArgsConstructor
@Slf4j
public class OrangeMoneyService {

    private final RestTemplate restTemplate;

    @Value("${payment.orange.api-url:https://api.orange.com/orange-money-webpay/dev/v1}")
    private String orangeApiUrl;

    @Value("${payment.orange.merchant-key:}")
    private String orangeMerchantKey;

    @Value("${payment.orange.merchant-id:}")
    private String orangeMerchantId;

    @Value("${payment.orange.callback-url:}")
    private String callbackUrl;

    /**
     * Obtenir un token d'authentification Orange Money
     */
    private String obtenirToken() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.setBasicAuth(orangeMerchantKey, "");

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("grant_type", "client_credentials");

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    orangeApiUrl + "/oauth/token",
                    entity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return (String) response.getBody().get("access_token");
            }

            throw new PaymentException("Impossible d'obtenir le token Orange Money");

        } catch (Exception e) {
            log.error("Erreur lors de l'obtention du token Orange Money", e);
            throw new PaymentException("Erreur d'authentification Orange Money: " + e.getMessage());
        }
    }

    /**
     * Initier un paiement Orange Money
     */
    public String initierPaiement(String transactionId, BigDecimal montant, String numeroPaiement) {
        log.info("Initiation d'un paiement Orange Money. Transaction: {}, Montant: {}",
                transactionId, montant);

        try {
            String token = obtenirToken();

            // Préparer la requête
            Map<String, Object> requestBody = new HashMap<>();

            Map<String, Object> merchantInfo = new HashMap<>();
            merchantInfo.put("merchant_key", orangeMerchantId);
            merchantInfo.put("currency", "XOF");
            merchantInfo.put("order_id", transactionId);
            merchantInfo.put("amount", montant.intValue());
            merchantInfo.put("return_url", callbackUrl + "/api/paiements/callback/orange");
            merchantInfo.put("cancel_url", callbackUrl + "/api/paiements/cancel/orange");
            merchantInfo.put("notif_url", callbackUrl + "/api/paiements/notification/orange");
            merchantInfo.put("lang", "fr");
            merchantInfo.put("reference", "Consultation-" + transactionId);

            requestBody.put("merchant_key", merchantInfo);

            Map<String, String> customer = new HashMap<>();
            customer.put("customer_msisdn", formatPhoneNumber(numeroPaiement));
            requestBody.put("customer", customer);

            // Configurer les headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(token);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // Appel à l'API Orange Money
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    orangeApiUrl + "/webpayment",
                    entity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.CREATED && response.getBody() != null) {
                String payToken = (String) response.getBody().get("pay_token");
                log.info("Paiement Orange Money initié. Pay Token: {}", payToken);
                return payToken;
            } else {
                throw new PaymentException("Échec de l'initiation du paiement Orange Money");
            }

        } catch (Exception e) {
            log.error("Erreur lors de l'initiation du paiement Orange Money", e);
            throw new PaymentException("Erreur Orange Money: " + e.getMessage());
        }
    }

    /**
     * Vérifier le statut d'un paiement Orange Money
     */
    public Map<String, Object> verifierStatut(String payToken) {
        log.info("Vérification du statut Orange Money. Pay Token: {}", payToken);

        try {
            String token = obtenirToken();

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    orangeApiUrl + "/webpayment/" + payToken,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            return response.getBody();

        } catch (Exception e) {
            log.error("Erreur lors de la vérification du statut Orange Money", e);
            throw new PaymentException("Erreur de vérification Orange Money: " + e.getMessage());
        }
    }

    private String formatPhoneNumber(String numero) {
        String cleaned = numero.replaceAll("[^0-9]", "");

        if (cleaned.startsWith("00221")) {
            return cleaned.substring(5);
        }

        if (cleaned.startsWith("221")) {
            return cleaned.substring(3);
        }

        if (cleaned.startsWith("+221")) {
            return cleaned.substring(4);
        }

        return cleaned;
    }
}
