package sn.edu.isepat.Yoon.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.edu.isepat.Yoon.dtos.historique.*;
import sn.edu.isepat.Yoon.services.HistoriqueRechercheService;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/historique-recherches")
@RequiredArgsConstructor
@Tag(name = "Historique des recherches", description = "Gestion de l'historique des recherches")
public class HistoriqueRechercheController {

    private final HistoriqueRechercheService historiqueService;

    /**
     * Enregistre une nouvelle recherche dans l'historique
     * POST /api/historique-recherches
     */
    @PostMapping
    @Operation(summary = "Enregistrer une recherche",
            description = "Enregistre une nouvelle recherche dans l'historique")
    public ResponseEntity<HistoriqueRechercheResponse> enregistrerRecherche(
            @RequestBody EnregistrerRechercheRequest request,
            HttpServletRequest httpRequest) {

        HistoriqueRechercheResponse response = historiqueService
                .enregistrerRecherche(request, httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Récupère tout l'historique avec pagination
     * GET /api/historique-recherches?page=0&size=20
     */
    @GetMapping
    @Operation(summary = "Récupérer l'historique",
            description = "Récupère tout l'historique des recherches avec pagination")
    public ResponseEntity<Page<HistoriqueRechercheResponse>> getToutHistorique(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<HistoriqueRechercheResponse> historique = historiqueService
                .getToutHistorique(page, size);
        return ResponseEntity.ok(historique);
    }

    /**
     * Recherche dans l'historique par terme
     * GET /api/historique-recherches/rechercher?terme=java&page=0&size=20
     */
    @GetMapping("/rechercher")
    @Operation(summary = "Rechercher dans l'historique",
            description = "Recherche des entrées contenant un terme spécifique")
    public ResponseEntity<Page<HistoriqueRechercheResponse>> rechercherDansHistorique(
            @RequestParam String terme,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<HistoriqueRechercheResponse> resultats = historiqueService
                .rechercherDansHistorique(terme, page, size);
        return ResponseEntity.ok(resultats);
    }

    /**
     * Récupère l'historique par adresse IP
     * GET /api/historique-recherches/par-ip/{ip}
     */
    @GetMapping("/par-ip/{ip}")
    @Operation(summary = "Historique par IP",
            description = "Récupère l'historique des recherches pour une adresse IP")
    public ResponseEntity<List<HistoriqueRechercheResponse>> getHistoriqueParIp(
            @PathVariable String ip) {

        List<HistoriqueRechercheResponse> historique = historiqueService
                .getHistoriqueParIp(ip);
        return ResponseEntity.ok(historique);
    }

    /**
     * Récupère l'historique par période
     * GET /api/historique-recherches/par-periode?debut=2025-01-01T00:00:00Z&fin=2025-01-31T23:59:59Z
     */
    @GetMapping("/par-periode")
    @Operation(summary = "Historique par période",
            description = "Récupère l'historique des recherches pour une période donnée")
    public ResponseEntity<List<HistoriqueRechercheResponse>> getHistoriqueParPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fin) {

        List<HistoriqueRechercheResponse> historique = historiqueService
                .getHistoriqueParPeriode(debut, fin);
        return ResponseEntity.ok(historique);
    }

    /**
     * Obtient les statistiques de recherche
     * GET /api/historique-recherches/statistiques?topTermes=10&joursHistorique=30
     */
    @GetMapping("/statistiques")
    @Operation(summary = "Statistiques des recherches",
            description = "Récupère les statistiques globales des recherches")
    public ResponseEntity<StatistiquesResponse> getStatistiques(
            @RequestParam(defaultValue = "10") int topTermes,
            @RequestParam(defaultValue = "30") int joursHistorique) {

        StatistiquesResponse statistiques = historiqueService
                .getStatistiques(topTermes, joursHistorique);
        return ResponseEntity.ok(statistiques);
    }

    /**
     * Supprime une entrée de l'historique
     * DELETE /api/historique-recherches/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une recherche",
            description = "Supprime une entrée de l'historique")
    public ResponseEntity<Void> supprimerRecherche(@PathVariable Long id) {
        historiqueService.supprimerRecherche(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint de santé pour vérifier le service
     * GET /api/historique-recherches/health
     */
    @GetMapping("/health")
    @Operation(summary = "Vérifier l'état du service")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Service d'historique de recherches opérationnel");
    }
}