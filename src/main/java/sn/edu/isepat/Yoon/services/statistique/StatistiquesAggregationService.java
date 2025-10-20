package sn.edu.isepat.Yoon.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.entities.StatistiquesHebdomadaire;
import sn.edu.isepat.Yoon.entities.StatistiquesQuotidienne;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import sn.edu.isepat.Yoon.enums.TypeAction;
import sn.edu.isepat.Yoon.repositories.ActionUtilisateurRepository;
import sn.edu.isepat.Yoon.repositories.StatistiquesHebdomadaireRepository;
import sn.edu.isepat.Yoon.repositories.StatistiquesQuotidienneRepository;
import sn.edu.isepat.Yoon.repositories.UtilisateurRepository;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour agréger et calculer les statistiques
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatistiquesAggregationService {

    private final ActionUtilisateurRepository actionUtilisateurRepository;
    private final StatistiquesQuotidienneRepository statistiquesQuotidienneRepository;
    private final StatistiquesHebdomadaireRepository statistiquesHebdomadaireRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ObjectMapper objectMapper;

    /**
     * Calcule les statistiques quotidiennes pour une date donnée
     */
    @Transactional
    public void calculerStatistiquesQuotidiennes(LocalDate date) {
        log.info("Calcul des statistiques quotidiennes pour le {}", date);

        try {
            // Vérifier si les stats existent déjà
            if (statistiquesQuotidienneRepository.existsByDateStat(date)) {
                log.warn("Les statistiques pour le {} existent déjà", date);
                return;
            }

            Instant dateDebut = date.atStartOfDay(ZoneId.systemDefault()).toInstant();
            Instant dateFin = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

            StatistiquesQuotidienne stats = new StatistiquesQuotidienne();
            stats.setDateStat(date);
            stats.setDateCalcul(Instant.now());

            // Nombre de recherches
            Long recherches = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.RECHERCHE, dateDebut, dateFin);
            stats.setNombreRecherches(recherches.intValue());

            // Nombre d'utilisateurs actifs
            Long utilisateursActifs = actionUtilisateurRepository
                    .countDistinctUtilisateursActifs(dateDebut, dateFin);
            stats.setNombreUtilisateursActifs(utilisateursActifs.intValue());

            // Nombre de nouveaux utilisateurs
            Long nouveauxUtilisateurs = utilisateurRepository
                    .countByDateCreationBetween(dateDebut, dateFin);
            stats.setNombreNouveauxUtilisateurs(nouveauxUtilisateurs.intValue());

            // Nombre de consultations
            Long consultations = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.CONSULTATION_TEXTE, dateDebut, dateFin);
            stats.setNombreConsultations(consultations.intValue());

            // Nombre de textes consultés (distincts)
            // Note: nécessiterait une requête personnalisée pour compter les textes distincts
            stats.setNombreTextesConsultes(consultations.intValue());

            // Nombre d'annotations
            Long annotations = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.CREATION_ANNOTATION, dateDebut, dateFin);
            stats.setNombreAnnotations(annotations.intValue());

            // Nombre de notifications (si applicable)
            Long notifications = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.LECTURE_NOTIFICATION, dateDebut, dateFin);
            stats.setNombreNotifications(notifications.intValue());

            // Nombre d'évaluations
            Long evaluations = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.AJOUT_EVALUATION, dateDebut, dateFin);
            stats.setNombreEvaluations(evaluations.intValue());

            // Temps moyen de recherche
            Double tempsMoyen = actionUtilisateurRepository.getAvgTempsExecution(
                    TypeAction.RECHERCHE, dateDebut, dateFin);
            stats.setTempsMoyenRechercheMs(tempsMoyen != null ? tempsMoyen.intValue() : 0);

            // Domaines les plus consultés (top 10)
            List<Object[]> topDomaines = actionUtilisateurRepository.getTopDomaines(
                    TypeAction.CONSULTATION_DOMAINE, dateDebut, dateFin);
            stats.setDomainesPlusConsultes(convertToJson(topDomaines, 10));

            // Mots-clés tendance (top 20)
            List<Object[]> topMotsCles = actionUtilisateurRepository.getTopMotsCles(
                    Arrays.asList(TypeAction.RECHERCHE, TypeAction.RECHERCHE_AVANCEE),
                    dateDebut, dateFin);
            stats.setMotsClesTendance(convertToJson(topMotsCles, 20));

            statistiquesQuotidienneRepository.save(stats);
            log.info("Statistiques quotidiennes calculées pour le {}", date);

        } catch (Exception e) {
            log.error("Erreur lors du calcul des statistiques quotidiennes: {}",
                    e.getMessage(), e);
            throw new RuntimeException("Erreur lors du calcul des statistiques", e);
        }
    }

    /**
     * Calcule les statistiques hebdomadaires pour une semaine donnée
     */
    @Transactional
    public void calculerStatistiquesHebdomadaires(int annee, int numeroSemaine) {
        log.info("Calcul des statistiques hebdomadaires pour la semaine {} de {}",
                numeroSemaine, annee);

        try {
            // Vérifier si les stats existent déjà
            if (statistiquesHebdomadaireRepository.existsByAnneeAndNumeroSemaine(annee, numeroSemaine)) {
                log.warn("Les statistiques pour la semaine {} de {} existent déjà",
                        numeroSemaine, annee);
                return;
            }

            // Calculer les dates de début et fin de semaine
            WeekFields weekFields = WeekFields.of(Locale.FRANCE);
            LocalDate dateDebutSemaine = LocalDate.of(annee, 1, 1)
                    .with(weekFields.weekOfYear(), numeroSemaine)
                    .with(weekFields.dayOfWeek(), 1);
            LocalDate dateFinSemaine = dateDebutSemaine.plusDays(6);

            Instant dateDebut = dateDebutSemaine.atStartOfDay(ZoneId.systemDefault()).toInstant();
            Instant dateFin = dateFinSemaine.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

            StatistiquesHebdomadaire stats = StatistiquesHebdomadaire.builder()
                    .annee(annee)
                    .numeroSemaine(numeroSemaine)
                    .dateDebutSemaine(dateDebutSemaine)
                    .dateFinSemaine(dateFinSemaine)
                    .dateCalcul(Instant.now())
                    .build();

            // Connexions
            Long connexions = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.CONNEXION, dateDebut, dateFin);
            stats.setNombreConnexions(connexions.intValue());

            // Utilisateurs actifs
            Long utilisateursActifs = actionUtilisateurRepository
                    .countDistinctUtilisateursActifs(dateDebut, dateFin);
            stats.setNombreUtilisateursActifs(utilisateursActifs.intValue());

            // Nouveaux utilisateurs
            Long nouveauxUtilisateurs = utilisateurRepository
                    .countByDateCreationBetween(dateDebut, dateFin);
            stats.setNombreNouveauxUtilisateurs(nouveauxUtilisateurs.intValue());

            // Recherches
            Long recherches = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.RECHERCHE, dateDebut, dateFin);
            stats.setNombreRecherches(recherches.intValue());

            Long recherchesAvancees = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.RECHERCHE_AVANCEE, dateDebut, dateFin);
            stats.setNombreRecherchesAvancees(recherchesAvancees.intValue());

            // Temps moyen recherche
            Double tempsMoyen = actionUtilisateurRepository.getAvgTempsExecution(
                    TypeAction.RECHERCHE, dateDebut, dateFin);
            stats.setTempsMoyenRechercheMs(tempsMoyen != null ? tempsMoyen.intValue() : 0);

            // Consultations
            Long consultations = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.CONSULTATION_TEXTE, dateDebut, dateFin);
            stats.setNombreConsultations(consultations.intValue());
            stats.setNombreTextesConsultes(consultations.intValue());

            Long telechargements = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.TELECHARGEMENT_TEXTE, dateDebut, dateFin);
            stats.setNombreTelechargements(telechargements.intValue());

            // Annotations
            Long annotations = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.CREATION_ANNOTATION, dateDebut, dateFin);
            stats.setNombreAnnotations(annotations.intValue());

            Long annotationsModif = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.MODIFICATION_ANNOTATION, dateDebut, dateFin);
            stats.setNombreAnnotationsModifiees(annotationsModif.intValue());

            Long annotationsSuppr = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.SUPPRESSION_ANNOTATION, dateDebut, dateFin);
            stats.setNombreAnnotationsSupprimees(annotationsSuppr.intValue());

            // Évaluations
            Long evaluations = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.AJOUT_EVALUATION, dateDebut, dateFin);
            stats.setNombreEvaluations(evaluations.intValue());

            // Notifications
            Long notifications = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.LECTURE_NOTIFICATION, dateDebut, dateFin);
            stats.setNombreNotificationsLues(notifications.intValue());

            // Favoris et partages
            Long favoris = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.AJOUT_FAVORI, dateDebut, dateFin);
            stats.setNombreFavorisAjoutes(favoris.intValue());

            Long partages = actionUtilisateurRepository.countByTypeActionAndDateBetween(
                    TypeAction.PARTAGE, dateDebut, dateFin);
            stats.setNombrePartages(partages.intValue());

            // Top domaines
            List<Object[]> topDomaines = actionUtilisateurRepository.getTopDomaines(
                    TypeAction.CONSULTATION_DOMAINE, dateDebut, dateFin);
            stats.setDomainesPlusConsultes(convertToJson(topDomaines, 10));

            // Top textes
            List<Object[]> topTextes = actionUtilisateurRepository.getTopTextes(
                    TypeAction.CONSULTATION_TEXTE, dateDebut, dateFin);
            stats.setTextesPlusConsultes(convertToJson(topTextes, 10));

            // Top mots-clés
            List<Object[]> topMotsCles = actionUtilisateurRepository.getTopMotsCles(
                    Arrays.asList(TypeAction.RECHERCHE, TypeAction.RECHERCHE_AVANCEE),
                    dateDebut, dateFin);
            stats.setMotsClesTendance(convertToJson(topMotsCles, 20));

            // Top utilisateurs
            List<Object[]> topUtilisateurs = actionUtilisateurRepository
                    .getTopUtilisateurs(dateDebut, dateFin);
            stats.setUtilisateursPlusActifs(convertToJson(topUtilisateurs, 10));

            statistiquesHebdomadaireRepository.save(stats);
            log.info("Statistiques hebdomadaires calculées pour la semaine {} de {}",
                    numeroSemaine, annee);

        } catch (Exception e) {
            log.error("Erreur lors du calcul des statistiques hebdomadaires: {}",
                    e.getMessage(), e);
            throw new RuntimeException("Erreur lors du calcul des statistiques", e);
        }
    }

    /**
     * Convertit une liste de résultats en JSON
     */
    private String convertToJson(List<Object[]> results, int limit) {
        try {
            List<Map<String, Object>> data = results.stream()
                    .limit(limit)
                    .map(result -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("nom", result[0]);
                        map.put("count", result[1]);
                        return map;
                    })
                    .collect(Collectors.toList());

            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            log.error("Erreur lors de la conversion en JSON: {}", e.getMessage());
            return "[]";
        }
    }
}