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
import sn.edu.isepat.Yoon.dtos.message.*;
import sn.edu.isepat.Yoon.services.MessageService;

import java.util.List;

// ============= MessageController =============
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Messages", description = "Gestion des messages de consultation")
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Envoyer un message", description = "Envoyer un message dans une consultation")
    public ResponseEntity<MessageResponse> envoyerMessage(
            @Valid @RequestBody EnvoyerMessageRequest request) {
        log.info("Envoi d'un message pour la consultation ID: {}", request.getConsultationId());
        MessageResponse response = messageService.envoyerMessage(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/consultation/{consultationId}")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Récupérer les messages", description = "Récupérer tous les messages d'une consultation")
    public ResponseEntity<List<MessageResponse>> getMessages(@PathVariable Long consultationId) {
        log.info("Récupération des messages de la consultation ID: {}", consultationId);
        List<MessageResponse> messages = messageService.getMessages(consultationId);
        return ResponseEntity.ok(messages);
    }

    @PutMapping("/{messageId}/lu")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Marquer comme lu", description = "Marquer un message comme lu")
    public ResponseEntity<Void> marquerCommeLu(@PathVariable Long messageId) {
        log.info("Marquage du message ID: {} comme lu", messageId);
        messageService.marquerCommeLu(messageId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/consultation/{consultationId}/tous-lus")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Marquer tous comme lus", description = "Marquer tous les messages d'une consultation comme lus")
    public ResponseEntity<Void> marquerTousCommeLus(@PathVariable Long consultationId) {
        log.info("Marquage de tous les messages de la consultation ID: {} comme lus", consultationId);
        messageService.marquerTousCommeLus(consultationId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/consultation/{consultationId}/non-lus/count")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Compter les non lus", description = "Compter le nombre de messages non lus")
    public ResponseEntity<Long> getNombreMessagesNonLus(@PathVariable Long consultationId) {
        Long count = messageService.getNombreMessagesNonLus(consultationId);
        return ResponseEntity.ok(count);
    }

    @DeleteMapping("/{messageId}")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Supprimer un message", description = "Supprimer un message")
    public ResponseEntity<Void> supprimerMessage(@PathVariable Long messageId) {
        log.info("Suppression du message ID: {}", messageId);
        messageService.supprimerMessage(messageId);
        return ResponseEntity.noContent().build();
    }
}

