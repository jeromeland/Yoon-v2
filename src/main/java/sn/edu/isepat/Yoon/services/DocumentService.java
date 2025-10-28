package sn.edu.isepat.Yoon.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import sn.edu.isepat.Yoon.dtos.consultation.UtilisateurSimpleResponse;
import sn.edu.isepat.Yoon.dtos.message.DocumentResponse;
import sn.edu.isepat.Yoon.entities.Consultation;
import sn.edu.isepat.Yoon.entities.DocumentConsultation;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import sn.edu.isepat.Yoon.exceptions.users.*;
import sn.edu.isepat.Yoon.repositories.ConsultationRepository;
import sn.edu.isepat.Yoon.repositories.DocumentConsultationRepository;
import sn.edu.isepat.Yoon.repositories.UtilisateurRepository;
import sn.edu.isepat.Yoon.services.notifications.NotificationService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

// ============= DocumentService =============
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DocumentService {

    private final DocumentConsultationRepository documentRepository;
    private final ConsultationRepository consultationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;

    private static final String UPLOAD_DIR = "uploads/consultations";
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final List<String> ALLOWED_TYPES = List.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "image/jpeg",
            "image/png",
            "image/jpg"
    );

    /**
     * Uploader un document
     */
    public DocumentResponse uploadDocument(Long consultationId, MultipartFile file, String description)
            throws IOException {
        log.info("Upload d'un document pour la consultation ID: {}", consultationId);

        Utilisateur uploadeur = getUtilisateurConnecte();
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ResourceNotFoundException("Consultation non trouvée"));

        verifierEstParticipant(consultation, uploadeur);

        // Valider le fichier
        validerFichier(file);

        // Sauvegarder le fichier
        String nomFichier = sauvegarderFichier(file, consultationId);

        // Créer l'entité document
        DocumentConsultation document = DocumentConsultation.builder()
                .consultation(consultation)
                .uploadeur(uploadeur)
                .nomFichier(nomFichier)
                .nomOriginal(file.getOriginalFilename())
                .cheminFichier(UPLOAD_DIR + "/" + consultationId + "/" + nomFichier)
                .typeMime(file.getContentType())
                .tailleOctets(file.getSize())
                .description(description)
                .confidentiel(true)
                .build();

        document = documentRepository.save(document);

        // Notifier l'autre participant
        notificationService.envoyerNotificationNouveauDocument(consultation, document);

        log.info("Document uploadé avec succès. ID: {}", document.getId());
        return mapToResponse(document);
    }

    /**
     * Récupérer les documents d'une consultation
     */
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocuments(Long consultationId) {
        Utilisateur utilisateur = getUtilisateurConnecte();
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ResourceNotFoundException("Consultation non trouvée"));

        verifierEstParticipant(consultation, utilisateur);

        List<DocumentConsultation> documents = documentRepository
                .findByConsultationIdAndSupprimeOrderByDateUploadDesc(consultationId, false);

        return documents.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Télécharger un document
     */
    @Transactional(readOnly = true)
    public DocumentConsultation getDocument(Long documentId) {
        DocumentConsultation document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé"));

        Utilisateur utilisateur = getUtilisateurConnecte();
        verifierEstParticipant(document.getConsultation(), utilisateur);

        return document;
    }

    /**
     * Supprimer un document
     */
    public void supprimerDocument(Long documentId) {
        DocumentConsultation document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé"));

        Utilisateur utilisateur = getUtilisateurConnecte();

        // Vérifier que l'utilisateur est l'uploadeur
        if (!document.getUploadeur().getId().equals(utilisateur.getId())) {
            throw new ForbiddenException("Vous ne pouvez supprimer que vos propres documents");
        }

        document.supprimer();
        documentRepository.save(document);
    }

    // ========== Méthodes utilitaires ==========

    private void validerFichier(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("Le fichier est vide");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("Le fichier dépasse la taille maximale autorisée (10 MB)");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BusinessException("Type de fichier non autorisé. Types acceptés : PDF, Word, Images");
        }
    }

    private String sauvegarderFichier(MultipartFile file, Long consultationId) throws IOException {
        // Créer le répertoire si nécessaire
        Path uploadPath = Paths.get(UPLOAD_DIR, consultationId.toString());
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Générer un nom unique
        String extension = getExtension(file.getOriginalFilename());
        String nomFichier = UUID.randomUUID().toString() + extension;

        // Sauvegarder le fichier
        Path fichierPath = uploadPath.resolve(nomFichier);
        Files.copy(file.getInputStream(), fichierPath, StandardCopyOption.REPLACE_EXISTING);

        return nomFichier;
    }

    private String getExtension(String filename) {
        if (filename == null) return "";
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot) : "";
    }

    private Utilisateur getUtilisateurConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("Utilisateur non authentifié"));
    }

    private void verifierEstParticipant(Consultation consultation, Utilisateur utilisateur) {
        boolean estCitoyen = consultation.getCitoyen().getId().equals(utilisateur.getId());
        boolean estExpert = consultation.getExpert().getUtilisateur().getId().equals(utilisateur.getId());

        if (!estCitoyen && !estExpert) {
            throw new ForbiddenException("Vous n'avez pas accès à cette consultation");
        }
    }

    private DocumentResponse mapToResponse(DocumentConsultation document) {
        return DocumentResponse.builder()
                .id(document.getId())
                .consultationId(document.getConsultation().getId())
                .uploadeur(mapUtilisateurToSimple(document.getUploadeur()))
                .nomFichier(document.getNomFichier())
                .nomOriginal(document.getNomOriginal())
                .cheminFichier(document.getCheminFichier())
                .typeMime(document.getTypeMime())
                .tailleOctets(document.getTailleOctets())
                .tailleFormatee(document.getTailleFormatee())
                .description(document.getDescription())
                .dateUpload(document.getDateUpload())
                .confidentiel(document.getConfidentiel())
                .build();
    }

    private UtilisateurSimpleResponse mapUtilisateurToSimple(Utilisateur user) {
        return UtilisateurSimpleResponse.builder()
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .telephone(user.getTelephone())
                .photoProfil(user.getPhotoProfil())
                .build();
    }
}
