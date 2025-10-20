package sn.edu.isepat.Yoon.services.statistique;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.entities.*;
import sn.edu.isepat.Yoon.enums.TypeAction;
import sn.edu.isepat.Yoon.repositories.ActionUtilisateurRepository;

import java.time.Instant;

/**
 * Service pour enregistrer toutes les actions utilisateurs
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatistiquesService {

    private final ActionUtilisateurRepository actionUtilisateurRepository;

    /**
     * Enregistre une action utilisateur de manière asynchrone
     * @param utilisateur L'utilisateur qui effectue l'action
     * @param typeAction Le type d'action effectuée
     * @param request La requête HTTP (pour extraire IP, User-Agent, etc.)
     */
    @Async
    @Transactional
    public void enregistrerAction(
            Utilisateur utilisateur,
            TypeAction typeAction,
            HttpServletRequest request
    ) {
        try {
            ActionUtilisateur action = ActionUtilisateur.builder()
                    .utilisateur(utilisateur)
                    .typeAction(typeAction)
                    .dateAction(Instant.now())
                    .adresseIp(extractIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .dispositif(detectDispositif(request.getHeader("User-Agent")))
                    .build();

            actionUtilisateurRepository.save(action);
            log.debug("Action enregistrée: {} - Utilisateur: {}", typeAction, utilisateur.getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de l'action: {}", e.getMessage(), e);
        }
    }

    /**
     * Enregistre une action de recherche
     */
    @Async
    @Transactional
    public void enregistrerRecherche(
            Utilisateur utilisateur,
            String motsCles,
            int tempsExecution,
            HttpServletRequest request
    ) {
        try {
            ActionUtilisateur action = ActionUtilisateur.builder()
                    .utilisateur(utilisateur)
                    .typeAction(TypeAction.RECHERCHE)
                    .dateAction(Instant.now())
                    .motsClesRecherche(motsCles)
                    .tempsExecutionMs(tempsExecution)
                    .adresseIp(extractIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .dispositif(detectDispositif(request.getHeader("User-Agent")))
                    .build();

            actionUtilisateurRepository.save(action);
            log.debug("Recherche enregistrée: {} - Temps: {}ms", motsCles, tempsExecution);
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de la recherche: {}", e.getMessage(), e);
        }
    }

    /**
     * Enregistre une consultation de texte juridique
     */
    @Async
    @Transactional
    public void enregistrerConsultationTexte(
            Utilisateur utilisateur,
            TextesJuridique texte,
            HttpServletRequest request
    ) {
        try {
            ActionUtilisateur action = ActionUtilisateur.builder()
                    .utilisateur(utilisateur)
                    .typeAction(TypeAction.CONSULTATION_TEXTE)
                    .dateAction(Instant.now())
                    .texteJuridique(texte)
                    .domaineJuridique(texte.getDomaineJuridique())
                    .adresseIp(extractIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .dispositif(detectDispositif(request.getHeader("User-Agent")))
                    .build();

            actionUtilisateurRepository.save(action);
            log.debug("Consultation texte enregistrée: {} - Utilisateur: {}",
                    texte.getTitre(), utilisateur.getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de la consultation: {}", e.getMessage(), e);
        }
    }

    /**
     * Enregistre une consultation de domaine juridique
     */
    @Async
    @Transactional
    public void enregistrerConsultationDomaine(
            Utilisateur utilisateur,
            DomainesJuridique domaine,
            HttpServletRequest request
    ) {
        try {
            ActionUtilisateur action = ActionUtilisateur.builder()
                    .utilisateur(utilisateur)
                    .typeAction(TypeAction.CONSULTATION_DOMAINE)
                    .dateAction(Instant.now())
                    .domaineJuridique(domaine)
                    .adresseIp(extractIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .dispositif(detectDispositif(request.getHeader("User-Agent")))
                    .build();

            actionUtilisateurRepository.save(action);
            log.debug("Consultation domaine enregistrée: {} - Utilisateur: {}",
                    domaine.getNom(), utilisateur.getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de la consultation domaine: {}",
                    e.getMessage(), e);
        }
    }

    /**
     * Enregistre une action avec détails personnalisés
     */
    @Async
    @Transactional
    public void enregistrerActionAvecDetails(
            Utilisateur utilisateur,
            TypeAction typeAction,
            String details,
            HttpServletRequest request
    ) {
        try {
            ActionUtilisateur action = ActionUtilisateur.builder()
                    .utilisateur(utilisateur)
                    .typeAction(typeAction)
                    .dateAction(Instant.now())
                    .detailsAction(details)
                    .adresseIp(extractIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .dispositif(detectDispositif(request.getHeader("User-Agent")))
                    .build();

            actionUtilisateurRepository.save(action);
            log.debug("Action avec détails enregistrée: {} - Utilisateur: {}",
                    typeAction, utilisateur.getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de l'action avec détails: {}",
                    e.getMessage(), e);
        }
    }

    /**
     * Enregistre une action complète avec toutes les informations
     */
    @Async
    @Transactional
    public void enregistrerActionComplete(
            Utilisateur utilisateur,
            TypeAction typeAction,
            TextesJuridique texte,
            DomainesJuridique domaine,
            String motsCles,
            Integer tempsExecution,
            String details,
            HttpServletRequest request
    ) {
        try {
            ActionUtilisateur action = ActionUtilisateur.builder()
                    .utilisateur(utilisateur)
                    .typeAction(typeAction)
                    .dateAction(Instant.now())
                    .texteJuridique(texte)
                    .domaineJuridique(domaine)
                    .motsClesRecherche(motsCles)
                    .tempsExecutionMs(tempsExecution)
                    .detailsAction(details)
                    .adresseIp(extractIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .dispositif(detectDispositif(request.getHeader("User-Agent")))
                    .build();

            actionUtilisateurRepository.save(action);
            log.debug("Action complète enregistrée: {} - Utilisateur: {}",
                    typeAction, utilisateur.getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de l'action complète: {}",
                    e.getMessage(), e);
        }
    }

    // ========== Méthodes utilitaires ==========

    /**
     * Extrait l'adresse IP réelle de la requête
     */
    private String extractIpAddress(HttpServletRequest request) {
        if (request == null) return null;

        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("X-Real-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }

        // Si plusieurs IPs (proxy), prendre la première
        if (ipAddress != null && ipAddress.contains(",")) {
            ipAddress = ipAddress.split(",")[0].trim();
        }

        return ipAddress;
    }

    /**
     * Détecte le type de dispositif à partir du User-Agent
     */
    private String detectDispositif(String userAgent) {
        if (userAgent == null) return "UNKNOWN";

        String ua = userAgent.toLowerCase();

        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
            return "MOBILE";
        } else if (ua.contains("tablet") || ua.contains("ipad")) {
            return "TABLETTE";
        } else {
            return "DESKTOP";
        }
    }
}