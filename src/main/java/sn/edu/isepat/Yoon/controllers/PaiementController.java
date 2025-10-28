package sn.edu.isepat.Yoon.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sn.edu.isepat.Yoon.dtos.paiement.*;
import sn.edu.isepat.Yoon.services.paiement.PaiementService;

// ============= PaiementController =============
@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Paiements", description = "Gestion des paiements des consultations")
public class PaiementController {

    private final PaiementService paiementService;

    @PostMapping("/initier")
    @PreAuthorize("hasRole('CITOYEN')")
    @Operation(summary = "Initier un paiement", description = "Initier un paiement pour une consultation")
    public ResponseEntity<PaiementResponse> initierPaiement(
            @Valid @RequestBody InitierPaiementRequest request) {
        log.info("Initiation d'un paiement pour la consultation ID: {}", request.getConsultationId());
        PaiementResponse response = paiementService.initierPaiement(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/confirmer")
    @Operation(summary = "Confirmer un paiement", description = "Confirmer un paiement (interne)")
    public ResponseEntity<PaiementResponse> confirmerPaiement(
            @Valid @RequestBody ConfirmerPaiementRequest request) {
        log.info("Confirmation du paiement. Transaction ID: {}", request.getTransactionId());
        PaiementResponse response = paiementService.confirmerPaiement(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/consultation/{consultationId}")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Récupérer un paiement", description = "Récupérer les informations d'un paiement")
    public ResponseEntity<PaiementResponse> getPaiement(@PathVariable Long consultationId) {
        log.info("Récupération du paiement de la consultation ID: {}", consultationId);
        PaiementResponse paiement = paiementService.getPaiement(consultationId);
        return ResponseEntity.ok(paiement);
    }

    @DeleteMapping("/{paiementId}/annuler")
    @PreAuthorize("hasRole('CITOYEN')")
    @Operation(summary = "Annuler un paiement", description = "Annuler un paiement en cours")
    public ResponseEntity<Void> annulerPaiement(@PathVariable Long paiementId) {
        log.info("Annulation du paiement ID: {}", paiementId);
        paiementService.annulerPaiement(paiementId);
        return ResponseEntity.noContent().build();
    }

    // ========== Endpoints pour les callbacks des prestataires de paiement ==========

    @PostMapping("/callback/wave")
    @Operation(summary = "Callback Wave", description = "Endpoint de callback pour Wave")
    public ResponseEntity<Void> callbackWave(@RequestBody CallbackPaiementRequest callback) {
        log.info("Réception du callback Wave. Transaction: {}", callback.getTransactionId());
        paiementService.traiterCallback(callback);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/callback/orange")
    @Operation(summary = "Callback Orange Money", description = "Endpoint de callback pour Orange Money")
    public ResponseEntity<Void> callbackOrange(@RequestBody CallbackPaiementRequest callback) {
        log.info("Réception du callback Orange Money. Transaction: {}", callback.getTransactionId());
        paiementService.traiterCallback(callback);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/notification/orange")
    @Operation(summary = "Notification Orange Money", description = "Endpoint de notification pour Orange Money")
    public ResponseEntity<Void> notificationOrange(@RequestParam String order_id, @RequestParam String status) {
        log.info("Notification Orange Money. Order ID: {}, Status: {}", order_id, status);

        CallbackPaiementRequest callback = CallbackPaiementRequest.builder()
                .transactionId(order_id)
                .statut(status)
                .build();

        paiementService.traiterCallback(callback);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/cancel/orange")
    @Operation(summary = "Annulation Orange Money", description = "Page de retour en cas d'annulation Orange Money")
    public ResponseEntity<String> cancelOrange(@RequestParam String order_id) {
        log.info("Annulation Orange Money. Order ID: {}", order_id);

        CallbackPaiementRequest callback = CallbackPaiementRequest.builder()
                .transactionId(order_id)
                .statut("CANCELLED")
                .message("Paiement annulé par l'utilisateur")
                .build();

        paiementService.traiterCallback(callback);
        return ResponseEntity.ok("Paiement annulé");
 }
}
