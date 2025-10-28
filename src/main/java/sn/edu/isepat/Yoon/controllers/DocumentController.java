package sn.edu.isepat.Yoon.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sn.edu.isepat.Yoon.dtos.message.*;
import sn.edu.isepat.Yoon.entities.DocumentConsultation;
import sn.edu.isepat.Yoon.services.DocumentService;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

// ============= DocumentController =============
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Documents", description = "Gestion des documents de consultation")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Upload un document", description = "Uploader un document pour une consultation")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestParam("consultationId") Long consultationId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) throws IOException {
        log.info("Upload d'un document pour la consultation ID: {}", consultationId);
        DocumentResponse response = documentService.uploadDocument(consultationId, file, description);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/consultation/{consultationId}")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Récupérer les documents", description = "Récupérer tous les documents d'une consultation")
    public ResponseEntity<List<DocumentResponse>> getDocuments(@PathVariable Long consultationId) {
        log.info("Récupération des documents de la consultation ID: {}", consultationId);
        List<DocumentResponse> documents = documentService.getDocuments(consultationId);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{documentId}/download")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Télécharger un document", description = "Télécharger un document")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long documentId) {
        log.info("Téléchargement du document ID: {}", documentId);

        try {
            DocumentConsultation document = documentService.getDocument(documentId);

            Path filePath = Paths.get(document.getCheminFichier());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = document.getTypeMime() != null ?
                        document.getTypeMime() : "application/octet-stream";

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + document.getNomOriginal() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Erreur lors du téléchargement du document", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Supprimer un document", description = "Supprimer un document")
    public ResponseEntity<Void> supprimerDocument(@PathVariable Long documentId) {
        log.info("Suppression du document ID: {}", documentId);
        documentService.supprimerDocument(documentId);
        return ResponseEntity.noContent().build();
    }
}
