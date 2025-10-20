package sn.edu.isepat.Yoon.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import sn.edu.isepat.Yoon.dtos.expert.BarreauDetailResponse;
import sn.edu.isepat.Yoon.dtos.expert.BarreauVerificationResponse;
import sn.edu.isepat.Yoon.entities.ExpertJuridique;
import sn.edu.isepat.Yoon.entities.ExpertJuridique.StatutVerification;
import sn.edu.isepat.Yoon.repositories.ExpertJuridiqueRepository;
import sn.edu.isepat.Yoon.services.notifications.NotificationService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class BarreauVerificationService {


    private final ExpertJuridiqueRepository expertRepository;
    private final RestTemplate restTemplate;
    private final NotificationService notificationService;

    @Value("${barreau.api.url:https://api.barreau-senegal.org/verify}")
    private String barreauApiUrl;

    @Value("${barreau.api.key:}")
    private String barreauApiKey;

    @Value("${barreau.verification.enabled:false}")
    private boolean verificationEnabled;

    // Patterns pour différents formats de numéros de barreau sénégalais
    private static final Pattern BARREAU_SENEGAL_PATTERN = Pattern.compile("^SN-\\d{4}-[A-Z]{2,3}$");
    private static final Pattern BARREAU_DAKAR_PATTERN = Pattern.compile("^DKR-\\d{4}-\\d{3}$");
    private static final Pattern BARREAU_OLD_FORMAT = Pattern.compile("^\\d{4}/[A-Z]{2}$");

    /**
     * Vérification asynchrone du numéro de barreau
     */
    @Async
    public void verifyBarreauNumberAsync(Long expertId, String numeroBarreau) {
        log.info("Démarrage de la vérification asynchrone du numéro de barreau : {} pour expert ID: {}",
                numeroBarreau, expertId);

        try {
            boolean isValid = verifyBarreauNumber(numeroBarreau);
            updateVerificationStatus(expertId, isValid);
        } catch (Exception e) {
            log.error("Erreur lors de la vérification du numéro de barreau", e);
            updateVerificationStatus(expertId, false);
        }
    }

    /**
     * Vérification synchrone du numéro de barreau
     */
    public boolean verifyBarreauNumber(String numeroBarreau) {
        log.info("Vérification du numéro de barreau : {}", numeroBarreau);

        // Validation du format
        if (!isValidFormat(numeroBarreau)) {
            log.warn("Format de numéro de barreau invalide : {}", numeroBarreau);
            return false;
        }

        // Si la vérification API est activée
        if (verificationEnabled) {
            return verifyWithApi(numeroBarreau);
        } else {
            // En mode développement, on simule la vérification
            return simulateVerification(numeroBarreau);
        }
    }

    /**
     * Validation du format du numéro de barreau
     */
    public boolean isValidFormat(String numeroBarreau) {
        if (numeroBarreau == null || numeroBarreau.trim().isEmpty()) {
            return false;
        }

        String trimmed = numeroBarreau.trim().toUpperCase();

        return BARREAU_SENEGAL_PATTERN.matcher(trimmed).matches() ||
                BARREAU_DAKAR_PATTERN.matcher(trimmed).matches() ||
                BARREAU_OLD_FORMAT.matcher(trimmed).matches();
    }

    /**
     * Vérification via l'API du Barreau
     */
    private boolean verifyWithApi(String numeroBarreau) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (!barreauApiKey.isEmpty()) {
                headers.set("X-API-Key", barreauApiKey);
            }

            Map<String, String> request = new HashMap<>();
            request.put("numeroBarreau", numeroBarreau);
            request.put("type", "verification");

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<BarreauVerificationResponse> response = restTemplate.exchange(
                    barreauApiUrl,
                    HttpMethod.POST,
                    entity,
                    BarreauVerificationResponse.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                BarreauVerificationResponse verificationResponse = response.getBody();
                log.info("Réponse API Barreau : {}", verificationResponse);

                return verificationResponse.isValid() &&
                        verificationResponse.isActive() &&
                        !verificationResponse.isSuspended();
            }

            return false;
        } catch (Exception e) {
            log.error("Erreur lors de la vérification API du numéro de barreau", e);
            return false;
        }
    }

    /**
     * Simulation de vérification pour le développement
     */
    private boolean simulateVerification(String numeroBarreau) {
        log.info("Mode simulation : vérification du numéro {}", numeroBarreau);

        // Liste de numéros valides pour les tests
        String[] validTestNumbers = {
                "SN-2024-AVO",
                "DKR-2024-001",
                "SN-2023-CON",
                "DKR-2023-100",
                "2024/AV"
        };

        for (String validNumber : validTestNumbers) {
            if (validNumber.equalsIgnoreCase(numeroBarreau)) {
                log.info("Numéro de test valide trouvé : {}", numeroBarreau);
                return true;
            }
        }

        // Pour les tests, on accepte les formats valides avec 50% de chance
        if (isValidFormat(numeroBarreau)) {
            boolean isValid = Math.random() > 0.5;
            log.info("Simulation aléatoire pour {} : {}", numeroBarreau, isValid);
            return isValid;
        }

        return false;
    }

    /**
     * Mise à jour du statut de vérification
     */
    private void updateVerificationStatus(Long expertId, boolean isValid) {
        expertRepository.findById(expertId).ifPresent(expert -> {
            if (isValid) {
                expert.setStatutVerificationBarreau(StatutVerification.VERIFIE);
                expert.setDateVerificationBarreau(LocalDate.now());
                log.info("Expert {} vérifié avec succès", expertId);

                // Notification de succès
                if (expert.getUtilisateur() != null) {
                    notificationService.sendBarreauValidationSuccess(
                            expert.getUtilisateur().getId(),
                            expert.getUtilisateur().getEmail()
                    );
                }
            } else {
                expert.setStatutVerificationBarreau(StatutVerification.REJETE);
                expert.setDateVerificationBarreau(LocalDate.now());
                expert.setActif(false);
                log.warn("Expert {} - vérification échouée", expertId);

                // Notification d'échec
                if (expert.getUtilisateur() != null) {
                    notificationService.sendBarreauValidationFailure(
                            expert.getUtilisateur().getId(),
                            expert.getUtilisateur().getEmail(),
                            "Le numéro de barreau fourni n'a pas pu être vérifié"
                    );
                }
            }
            expertRepository.save(expert);
        });
    }

    /**
     * Vérification en masse (pour l'administration)
     */
    public Map<String, Object> verifyPendingExperts() {
        log.info("Démarrage de la vérification en masse des experts en attente");

        Map<String, Object> result = new HashMap<>();
        int verified = 0;
        int rejected = 0;
        int errors = 0;

        var pendingExperts = expertRepository.findPendingVerification();

        for (ExpertJuridique expert : pendingExperts) {
            try {
                boolean isValid = verifyBarreauNumber(expert.getNumeroBarreau());
                updateVerificationStatus(expert.getId(), isValid);

                if (isValid) {
                    verified++;
                } else {
                    rejected++;
                }
            } catch (Exception e) {
                log.error("Erreur lors de la vérification de l'expert {}", expert.getId(), e);
                errors++;
            }
        }

        result.put("total", pendingExperts.size());
        result.put("verified", verified);
        result.put("rejected", rejected);
        result.put("errors", errors);

        log.info("Vérification en masse terminée : {}", result);
        return result;
    }

    /**
     * Re-vérification d'un expert
     */
    public boolean reverifyExpert(Long expertId) {
        log.info("Re-vérification de l'expert ID: {}", expertId);

        return expertRepository.findById(expertId)
                .map(expert -> {
                    boolean isValid = verifyBarreauNumber(expert.getNumeroBarreau());
                    updateVerificationStatus(expertId, isValid);
                    return isValid;
                })
                .orElse(false);
    }

    /**
     * Obtenir les informations détaillées d'un avocat via l'API
     */
    public BarreauDetailResponse getBarreauDetails(String numeroBarreau) {
        if (!verificationEnabled) {
            // Mode simulation
            return BarreauDetailResponse.builder()
                    .numeroBarreau(numeroBarreau)
                    .nom("Nom Test")
                    .prenom("Prénom Test")
                    .dateInscription(LocalDate.of(2020, 1, 1))
                    .specialites("Droit des affaires, Droit civil")
                    .barreau("Barreau de Dakar")
                    .statut("Actif")
                    .build();
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (!barreauApiKey.isEmpty()) {
                headers.set("X-API-Key", barreauApiKey);
            }

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<BarreauDetailResponse> response = restTemplate.exchange(
                    barreauApiUrl + "/details/" + numeroBarreau,
                    HttpMethod.GET,
                    entity,
                    BarreauDetailResponse.class
            );

            return response.getBody();
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des détails du barreau", e);
            return null;
        }
    }
}

