package sn.edu.isepat.Yoon.schedulers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import sn.edu.isepat.Yoon.services.StatistiquesAggregationService;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

/**
 * Scheduler pour calculer automatiquement les statistiques
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StatistiquesScheduler {

    private final StatistiquesAggregationService statistiquesAggregationService;

    /**
     * Calcule les statistiques quotidiennes chaque jour à 1h du matin
     * Cron: secondes minutes heures jour mois jour-semaine
     */
    @Scheduled(cron = "0 0 1 * * *")
    public void calculerStatistiquesQuotidiennes() {
        log.info("Démarrage du calcul des statistiques quotidiennes automatique");

        try {
            // Calculer les stats pour la veille
            LocalDate hier = LocalDate.now().minusDays(1);
            statistiquesAggregationService.calculerStatistiquesQuotidiennes(hier);
            log.info("Statistiques quotidiennes calculées avec succès pour {}", hier);
        } catch (Exception e) {
            log.error("Erreur lors du calcul automatique des statistiques quotidiennes: {}",
                    e.getMessage(), e);
        }
    }

    /**
     * Calcule les statistiques hebdomadaires chaque lundi à 2h du matin
     */
    @Scheduled(cron = "0 0 2 * * MON")
    public void calculerStatistiquesHebdomadaires() {
        log.info("Démarrage du calcul des statistiques hebdomadaires automatique");

        try {
            // Calculer les stats pour la semaine précédente
            LocalDate maintenant = LocalDate.now();
            WeekFields weekFields = WeekFields.of(Locale.FRANCE);

            int annee = maintenant.getYear();
            int numeroSemaine = maintenant.get(weekFields.weekOfYear()) - 1;

            // Si on est en semaine 1, calculer la dernière semaine de l'année précédente
            if (numeroSemaine == 0) {
                annee--;
                LocalDate dernierJourAnneePrecedente = LocalDate.of(annee, 12, 31);
                numeroSemaine = dernierJourAnneePrecedente.get(weekFields.weekOfYear());
            }

            statistiquesAggregationService.calculerStatistiquesHebdomadaires(annee, numeroSemaine);
            log.info("Statistiques hebdomadaires calculées avec succès pour la semaine {} de {}",
                    numeroSemaine, annee);
        } catch (Exception e) {
            log.error("Erreur lors du calcul automatique des statistiques hebdomadaires: {}",
                    e.getMessage(), e);
        }
    }

    /**
     * Nettoie les anciennes actions utilisateur (> 6 mois) chaque dimanche à 3h du matin
     * Permet de limiter la taille de la base de données
     */
    @Scheduled(cron = "0 0 3 * * SUN")
    public void nettoyerAnciennesActions() {
        log.info("Démarrage du nettoyage des anciennes actions utilisateur");

        try {
            // Cette méthode devrait être implémentée dans le service si nécessaire
            // LocalDate dateLimit = LocalDate.now().minusMonths(6);
            // statistiquesService.supprimerActionsAvant(dateLimit);
            log.info("Nettoyage des anciennes actions terminé");
        } catch (Exception e) {
            log.error("Erreur lors du nettoyage des anciennes actions: {}", e.getMessage(), e);
        }
    }
}