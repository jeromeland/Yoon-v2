package sn.edu.isepat.Yoon.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sn.edu.isepat.Yoon.dtos.consultation.*;
import sn.edu.isepat.Yoon.services.ConsultationService;

import java.util.List;

@RestController
@RequestMapping("/api/consultations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consultations", description = "Gestion des consultations juridiques")
public class ConsultationController {

    private final ConsultationService consultationService;

    @PostMapping("/demander")
    @PreAuthorize("hasRole('CITOYEN')")
    @Operation(summary = "Demander une consultation", description = "Un citoyen demande une consultation à un expert")
    public ResponseEntity<ConsultationResponse> demanderConsultation(
            @Valid @RequestBody sn.edu.isepat.Yoon.dto.consultation.DemandeConsultationRequest request) {
        log.info("Réception d'une demande de consultation pour l'expert ID: {}", request.getExpertId());
        ConsultationResponse response = consultationService.demanderConsultation(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/accepter")
    @PreAuthorize("hasRole('EXPERTJURIDIQUE')")
    @Operation(summary = "Accepter une consultation", description = "Un expert accepte une demande de consultation")
    public ResponseEntity<ConsultationResponse> accepterConsultation(
            @Valid @RequestBody AccepterConsultationRequest request) {
        log.info("Acceptation de la consultation ID: {}", request.getConsultationId());
        ConsultationResponse response = consultationService.accepterConsultation(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refuser")
    @PreAuthorize("hasRole('EXPERTJURIDIQUE')")
    @Operation(summary = "Refuser une consultation", description = "Un expert refuse une demande de consultation")
    public ResponseEntity<ConsultationResponse> refuserConsultation(
            @Valid @RequestBody RefuserConsultationRequest request) {
        log.info("Refus de la consultation ID: {}", request.getConsultationId());
        ConsultationResponse response = consultationService.refuserConsultation(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/annuler")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Annuler une consultation", description = "Annuler une consultation")
    public ResponseEntity<ConsultationResponse> annulerConsultation(
            @Valid @RequestBody AnnulerConsultationRequest request) {
        log.info("Annulation de la consultation ID: {}", request.getConsultationId());
        ConsultationResponse response = consultationService.annulerConsultation(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/demarrer")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Démarrer une consultation", description = "Démarrer une consultation en cours")
    public ResponseEntity<ConsultationResponse> demarrerConsultation(@PathVariable Long id) {
        log.info("Démarrage de la consultation ID: {}", id);
        ConsultationResponse response = consultationService.demarrerConsultation(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/terminer")
    @PreAuthorize("hasRole('EXPERTJURIDIQUE')")
    @Operation(summary = "Terminer une consultation", description = "Un expert termine une consultation")
    public ResponseEntity<ConsultationResponse> terminerConsultation(
            @Valid @RequestBody TerminerConsultationRequest request) {
        log.info("Fin de la consultation ID: {}", request.getConsultationId());
        ConsultationResponse response = consultationService.terminerConsultation(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Récupérer une consultation", description = "Récupérer les détails d'une consultation")
    public ResponseEntity<ConsultationResponse> getConsultation(@PathVariable Long id) {
        log.info("Récupération de la consultation ID: {}", id);
        ConsultationResponse response = consultationService.getConsultation(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/mes-consultations")
    @PreAuthorize("hasRole('CITOYEN')")
    @Operation(summary = "Mes consultations", description = "Récupérer la liste de mes consultations (citoyen)")
    public ResponseEntity<Page<ConsultationListResponse>> getMesConsultations(
            @PageableDefault(size = 10, sort = "dateDemande", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Récupération des consultations du citoyen connecté");
        Page<ConsultationListResponse> consultations = consultationService.getMesConsultations(pageable);
        return ResponseEntity.ok(consultations);
    }

    @GetMapping("/expert/consultations")
    @PreAuthorize("hasRole('EXPERTJURIDIQUE')")
    @Operation(summary = "Consultations expert", description = "Récupérer la liste des consultations de l'expert")
    public ResponseEntity<Page<ConsultationListResponse>> getConsultationsExpert(
            @PageableDefault(size = 10, sort = "dateDemande", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Récupération des consultations de l'expert connecté");
        Page<ConsultationListResponse> consultations = consultationService.getConsultationsExpert(pageable);
        return ResponseEntity.ok(consultations);
    }

    @GetMapping("/expert/demandes")
    @PreAuthorize("hasRole('EXPERTJURIDIQUE')")
    @Operation(summary = "Demandes en attente", description = "Récupérer les demandes de consultation en attente")
    public ResponseEntity<List<ConsultationListResponse>> getDemandesEnAttente() {
        log.info("Récupération des demandes en attente pour l'expert connecté");
        List<ConsultationListResponse> demandes = consultationService.getDemandesEnAttente();
        return ResponseEntity.ok(demandes);
    }

    @GetMapping("/a-venir")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Consultations à venir", description = "Récupérer les consultations programmées")
    public ResponseEntity<List<ConsultationListResponse>> getConsultationsAVenir() {
        log.info("Récupération des consultations à venir");
        List<ConsultationListResponse> consultations = consultationService.getConsultationsAVenir();
        return ResponseEntity.ok(consultations);
    }

    @GetMapping("/historique")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Historique", description = "Récupérer l'historique des consultations terminées")
    public ResponseEntity<Page<ConsultationListResponse>> getHistorique(
            @PageableDefault(size = 10, sort = "dateFinReelle", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Récupération de l'historique des consultations");
        Page<ConsultationListResponse> historique = consultationService.getHistorique(pageable);
        return ResponseEntity.ok(historique);
}
}
