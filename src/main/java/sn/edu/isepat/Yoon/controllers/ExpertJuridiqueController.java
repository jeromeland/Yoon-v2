package sn.edu.isepat.Yoon.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sn.edu.isepat.Yoon.dtos.expert.*;
import sn.edu.isepat.Yoon.services.BarreauVerificationService;
import sn.edu.isepat.Yoon.services.ExpertJuridiqueService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/experts-juridiques")
@RequiredArgsConstructor
@Validated
@Tag(name = "Experts Juridiques", description = "Gestion des experts juridiques")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ExpertJuridiqueController {

    private final ExpertJuridiqueService expertService;
    private final BarreauVerificationService barreauVerificationService;

    /**
     * Enregistrement d'un nouvel expert juridique
     */
    @PostMapping("/register")
    @Operation(summary = "Enregistrer un nouvel expert juridique",
            description = "Permet à un utilisateur de s'inscrire en tant qu'expert juridique avec vérification du numéro de barreau")
    public ResponseEntity<ApiResponse<ExpertJuridiqueResponseDTO>> registerExpert(
            @Valid @RequestBody ExpertJuridiqueRegistrationDTO registrationDTO) {

        log.info("Nouvelle demande d'inscription expert : {}", registrationDTO.getEmail());

        try {
            ExpertJuridiqueResponseDTO expert = expertService.registerExpertJuridique(registrationDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Expert juridique enregistré avec succès. Vérification du numéro de barreau en cours.", expert));
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de l'expert", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Recherche et filtrage des experts
     */
    @PostMapping("/search")
    @Operation(summary = "Rechercher des experts juridiques",
            description = "Recherche avec filtres multiples et pagination")
    public ResponseEntity<ApiResponse<Page<ExpertJuridiqueListDTO>>> searchExperts(
            @Valid @RequestBody ExpertJuridiqueSearchDTO searchDTO) {

        // Debug logging - FIXED
        log.info("Recherche d'experts - triPar: '{}', ordre: '{}', page: {}, taille: {}",
                searchDTO.getTriPar(),
                searchDTO.getOrdre(),
                searchDTO.getPage(),
                searchDTO.getTaille());

        Page<ExpertJuridiqueListDTO> experts = expertService.searchExperts(searchDTO);
        return ResponseEntity.ok(ApiResponse.success("Recherche effectuée avec succès", experts));
    }

    /**
     * Obtenir tous les experts actifs
     */
    @GetMapping
    @Operation(summary = "Lister tous les experts actifs",
            description = "Retourne la liste paginée de tous les experts actifs")
    public ResponseEntity<ApiResponse<Page<ExpertJuridiqueListDTO>>> getAllExperts(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String order) {

        ExpertJuridiqueSearchDTO searchDTO = new ExpertJuridiqueSearchDTO();
        searchDTO.setPage(page);
        searchDTO.setTaille(size);
        searchDTO.setTriPar(sortBy);
        searchDTO.setOrdre(order);
        searchDTO.setActifUniquement(true);

        Page<ExpertJuridiqueListDTO> experts = expertService.searchExperts(searchDTO);
        return ResponseEntity.ok(ApiResponse.success("Liste des experts récupérée avec succès", experts));
    }

    /**
     * Obtenir un expert par son ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtenir les détails d'un expert",
            description = "Retourne les informations complètes d'un expert par son ID")
    public ResponseEntity<ApiResponse<ExpertJuridiqueResponseDTO>> getExpertById(
            @PathVariable Long id) {

        log.info("Consultation du profil expert ID : {}", id);

        try {
            ExpertJuridiqueResponseDTO expert = expertService.getExpertById(id);
            return ResponseEntity.ok(ApiResponse.success("Expert trouvé", expert));
        } catch (Exception e) {
            log.error("Expert non trouvé : {}", id, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Expert non trouvé"));
        }
    }

    /**
     * Obtenir le profil de l'expert connecté
     */
    @GetMapping("/profile/me")
    @PreAuthorize("hasRole('EXPERTJURIDIQUE')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Obtenir son propre profil expert",
            description = "Retourne le profil de l'expert actuellement connecté")
    public ResponseEntity<ApiResponse<ExpertJuridiqueResponseDTO>> getMyProfile(Authentication authentication) {

        String email = authentication.getName();
        log.info("Consultation du profil personnel : {}", email);

        try {
            ExpertJuridiqueResponseDTO expert = expertService.getExpertByEmail(email);
            return ResponseEntity.ok(ApiResponse.success("Profil récupéré avec succès", expert));
        } catch (Exception e) {
            log.error("Profil expert non trouvé pour : {}", email, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Profil expert non trouvé"));
        }
    }

    /**
     * Mettre à jour son profil expert
     */
    @PutMapping("/profile/{id}")
    @PreAuthorize("hasRole('EXPERTJURIDIQUE')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Mettre à jour le profil expert",
            description = "Permet à un expert de mettre à jour ses informations")
    public ResponseEntity<ApiResponse<ExpertJuridiqueResponseDTO>> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody ExpertJuridiqueUpdateDTO updateDTO,
            Authentication authentication) {

        String currentUserEmail = authentication.getName();
        log.info("Mise à jour du profil expert ID {} par {}", id, currentUserEmail);

        try {
            ExpertJuridiqueResponseDTO expert = expertService.updateExpertProfile(id, updateDTO, currentUserEmail);
            return ResponseEntity.ok(ApiResponse.success("Profil mis à jour avec succès", expert));
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour du profil", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Obtenir les experts les mieux notés
     */
    @GetMapping("/top-rated")
    @Operation(summary = "Experts les mieux notés",
            description = "Retourne les experts avec les meilleures évaluations")
    public ResponseEntity<ApiResponse<List<ExpertJuridiqueListDTO>>> getTopRatedExperts(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {

        List<ExpertJuridiqueListDTO> experts = expertService.getTopRatedExperts(limit);
        return ResponseEntity.ok(ApiResponse.success("Top experts récupérés", experts));
    }

    /**
     * Obtenir les experts récemment inscrits
     */
    @GetMapping("/recent")
    @Operation(summary = "Experts récemment inscrits",
            description = "Retourne les derniers experts inscrits sur la plateforme")
    public ResponseEntity<ApiResponse<List<ExpertJuridiqueListDTO>>> getRecentExperts(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {

        List<ExpertJuridiqueListDTO> experts = expertService.getRecentExperts(limit);
        return ResponseEntity.ok(ApiResponse.success("Experts récents récupérés", experts));
    }

    /**
     * Recherche par spécialité
     */
    @GetMapping("/specialite/{specialite}")
    @Operation(summary = "Rechercher par spécialité",
            description = "Retourne les experts spécialisés dans un domaine")
    public ResponseEntity<ApiResponse<Page<ExpertJuridiqueListDTO>>> getExpertsBySpecialite(
            @PathVariable String specialite,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        ExpertJuridiqueSearchDTO searchDTO = new ExpertJuridiqueSearchDTO();
        searchDTO.setSpecialite(specialite);
        searchDTO.setPage(page);
        searchDTO.setTaille(size);
        searchDTO.setActifUniquement(true);

        Page<ExpertJuridiqueListDTO> experts = expertService.searchExperts(searchDTO);
        return ResponseEntity.ok(ApiResponse.success("Experts trouvés", experts));
    }

    /**
     * Vérifier le format d'un numéro de barreau
     */
    @GetMapping("/verify-format/{numeroBarreau}")
    @Operation(summary = "Vérifier le format d'un numéro de barreau",
            description = "Valide le format d'un numéro de barreau sans vérification en base")
    public ResponseEntity<ApiResponse<Boolean>> verifyBarreauFormat(@PathVariable String numeroBarreau) {

        boolean isValid = barreauVerificationService.isValidFormat(numeroBarreau);
        String message = isValid ? "Format valide" : "Format invalide";
        return ResponseEntity.ok(ApiResponse.success(message, isValid));
    }

    /**
     * Statistiques des experts (publiques)
     */
    @GetMapping("/statistics")
    @Operation(summary = "Statistiques des experts",
            description = "Retourne les statistiques globales sur les experts")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {

        Map<String, Object> stats = expertService.getExpertStatistics();
        return ResponseEntity.ok(ApiResponse.success("Statistiques récupérées", stats));
    }

    // ===== ENDPOINTS ADMINISTRATEUR =====

    /**
     * Valider le numéro de barreau d'un expert
     */
    @PostMapping("/admin/validate-barreau/{expertId}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Valider un numéro de barreau",
            description = "Permet à un admin de valider ou rejeter un numéro de barreau")
    public ResponseEntity<ApiResponse<VerificationBarreauDTO>> validateBarreau(
            @PathVariable Long expertId,
            @RequestParam boolean isValid,
            @RequestParam(required = false) String rejectionReason) {

        log.info("Validation du barreau pour expert {} : {}", expertId, isValid);

        VerificationBarreauDTO result = expertService.validateBarreauNumber(expertId, isValid, rejectionReason);
        return ResponseEntity.ok(ApiResponse.success("Validation effectuée", result));
    }

    /**
     * Certifier un expert
     */
    @PostMapping("/admin/certify/{expertId}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Certifier un expert",
            description = "Permet à un admin de certifier un expert vérifié")
    public ResponseEntity<ApiResponse<ExpertJuridiqueResponseDTO>> certifyExpert(@PathVariable Long expertId) {

        log.info("Certification de l'expert ID : {}", expertId);

        try {
            ExpertJuridiqueResponseDTO expert = expertService.certifyExpert(expertId);
            return ResponseEntity.ok(ApiResponse.success("Expert certifié avec succès", expert));
        } catch (Exception e) {
            log.error("Erreur lors de la certification", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Vérification en masse des experts en attente
     */
    @PostMapping("/admin/verify-pending")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Vérifier les experts en attente",
            description = "Lance la vérification automatique de tous les experts en attente")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyPendingExperts() {

        log.info("Lancement de la vérification en masse");

        Map<String, Object> result = barreauVerificationService.verifyPendingExperts();
        return ResponseEntity.ok(ApiResponse.success("Vérification terminée", result));
    }

    /**
     * Re-vérifier un expert
     */
    @PostMapping("/admin/reverify/{expertId}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Re-vérifier un expert",
            description = "Relance la vérification du numéro de barreau d'un expert")
    public ResponseEntity<ApiResponse<Boolean>> reverifyExpert(@PathVariable Long expertId) {

        log.info("Re-vérification de l'expert ID : {}", expertId);

        boolean result = barreauVerificationService.reverifyExpert(expertId);
        String message = result ? "Re-vérification réussie" : "Re-vérification échouée";
        return ResponseEntity.ok(ApiResponse.success(message, result));
    }
}

// Classe de réponse API générique
@lombok.Data
@lombok.Builder
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private String timestamp;

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(java.time.Instant.now().toString())
                .build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .data(null)
                .timestamp(java.time.Instant.now().toString())
                .build();
    }
}