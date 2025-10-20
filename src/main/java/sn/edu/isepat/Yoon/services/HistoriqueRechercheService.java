package sn.edu.isepat.Yoon.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.dtos.historique.*;
import sn.edu.isepat.Yoon.entities.HistoriqueRecherch;
import sn.edu.isepat.Yoon.repositories.HistoriqueRechercheRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HistoriqueRechercheService {

    private final HistoriqueRechercheRepository historiqueRepository;

    /**
     * Enregistre une nouvelle recherche dans l'historique
     */
    @Transactional
    public HistoriqueRechercheResponse enregistrerRecherche(
            EnregistrerRechercheRequest request,
            HttpServletRequest httpRequest) {

        HistoriqueRecherch historique = new HistoriqueRecherch();
        historique.setTermesRecherche(request.getTermesRecherche());
        historique.setFiltresAppliques(request.getFiltresAppliques());
        historique.setNombreResultats(request.getNombreResultats());
        historique.setTempsExecutionMs(request.getTempsExecutionMs());
        historique.setDateRecherche(Instant.now());
        historique.setAdresseIp(getClientIpAddress(httpRequest));
        historique.setUserAgent(httpRequest.getHeader("User-Agent"));

        HistoriqueRecherch saved = historiqueRepository.save(historique);
        log.info("Recherche enregistrée: {} - {} résultats",
                saved.getTermesRecherche(), saved.getNombreResultats());

        return mapToResponse(saved);
    }

    /**
     * Récupère tout l'historique avec pagination
     */
    public Page<HistoriqueRechercheResponse> getToutHistorique(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return historiqueRepository.findAllByOrderByDateRechercheDesc(pageable)
                .map(this::mapToResponse);
    }

    /**
     * Recherche dans l'historique par terme
     */
    public Page<HistoriqueRechercheResponse> rechercherDansHistorique(
            String terme, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return historiqueRepository
                .findByTermesRechercheContainingIgnoreCaseOrderByDateRechercheDesc(terme, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Récupère l'historique par adresse IP
     */
    public List<HistoriqueRechercheResponse> getHistoriqueParIp(String ip) {
        return historiqueRepository.findByAdresseIpOrderByDateRechercheDesc(ip)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère l'historique entre deux dates
     */
    public List<HistoriqueRechercheResponse> getHistoriqueParPeriode(
            Instant dateDebut, Instant dateFin) {
        return historiqueRepository
                .findByDateRechercheBetweenOrderByDateRechercheDesc(dateDebut, dateFin)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtient les statistiques globales
     */
    public StatistiquesResponse getStatistiques(int topTermes, int joursHistorique) {
        Long totalRecherches = historiqueRepository.countTotalRecherches();
        Double tempsExecutionMoyen = historiqueRepository.getTempsExecutionMoyen();

        // Top termes recherchés
        List<Object[]> topTermesData = historiqueRepository
                .findTopTermesRecherches(PageRequest.of(0, topTermes));
        List<TermePopulaire> termesPopulaires = topTermesData.stream()
                .map(data -> TermePopulaire.builder()
                        .terme((String) data[0])
                        .nombreRecherches((Long) data[1])
                        .build())
                .collect(Collectors.toList());

        // Statistiques par jour
        Instant dateDebut = Instant.now().minus(joursHistorique, ChronoUnit.DAYS);
        List<Object[]> statsJourData = historiqueRepository
                .getStatistiquesParJour(dateDebut);
        List<StatistiqueJour> statistiquesParJour = statsJourData.stream()
                .map(data -> StatistiqueJour.builder()
                        .date(data[0].toString())
                        .nombreRecherches((Long) data[1])
                        .build())
                .collect(Collectors.toList());

        return StatistiquesResponse.builder()
                .totalRecherches(totalRecherches)
                .tempsExecutionMoyen(tempsExecutionMoyen)
                .termesPopulaires(termesPopulaires)
                .statistiquesParJour(statistiquesParJour)
                .build();
    }

    /**
     * Supprime une entrée de l'historique
     */
    @Transactional
    public void supprimerRecherche(Long id) {
        historiqueRepository.deleteById(id);
        log.info("Recherche {} supprimée de l'historique", id);
    }

    /**
     * Nettoie automatiquement l'historique ancien (90 jours)
     * S'exécute tous les jours à minuit
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void nettoyerHistoriqueAncien() {
        Instant dateLimit = Instant.now().minus(90, ChronoUnit.DAYS);
        historiqueRepository.deleteByDateRechercheBefore(dateLimit);
        log.info("Nettoyage de l'historique avant {}", dateLimit);
    }

    /**
     * Récupère l'adresse IP réelle du client
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * Convertit une entité en DTO de réponse
     */
    private HistoriqueRechercheResponse mapToResponse(HistoriqueRecherch historique) {
        return HistoriqueRechercheResponse.builder()
                .id(historique.getId())
                .termesRecherche(historique.getTermesRecherche())
                .filtresAppliques(historique.getFiltresAppliques())
                .nombreResultats(historique.getNombreResultats())
                .tempsExecutionMs(historique.getTempsExecutionMs())
                .dateRecherche(historique.getDateRecherche())
                .adresseIp(historique.getAdresseIp())
                .userAgent(historique.getUserAgent())
                .build();
    }
}