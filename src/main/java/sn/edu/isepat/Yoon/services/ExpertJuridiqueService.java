package sn.edu.isepat.Yoon.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import sn.edu.isepat.Yoon.dtos.expert.*;
import sn.edu.isepat.Yoon.entities.ExpertJuridique;
import sn.edu.isepat.Yoon.entities.ExpertJuridique.StatutVerification;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import sn.edu.isepat.Yoon.enums.StatutUtilisateur;
import sn.edu.isepat.Yoon.enums.TypeUtilisateur;
import sn.edu.isepat.Yoon.exceptions.experts.DuplicateResourceException;
import sn.edu.isepat.Yoon.exceptions.experts.ResourceNotFoundException;
import sn.edu.isepat.Yoon.exceptions.experts.UnauthorizedException;
import sn.edu.isepat.Yoon.exceptions.experts.ValidationException;
import sn.edu.isepat.Yoon.repositories.ExpertJuridiqueRepository;
import sn.edu.isepat.Yoon.repositories.UtilisateurRepository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import sn.edu.isepat.Yoon.services.notifications.NotificationService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ExpertJuridiqueService {

    private final RestTemplate restTemplate;
    private final ExpertJuridiqueRepository expertRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final BarreauVerificationService barreauVerificationService;
    private final NotificationService notificationService;

    /**
     * Enregistrement d'un nouvel expert juridique
     */
    public ExpertJuridiqueResponseDTO registerExpertJuridique(ExpertJuridiqueRegistrationDTO dto) {
        log.info("Début de l'enregistrement d'un expert juridique : {}", dto.getEmail());

        // Validation des mots de passe
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new sn.edu.isepat.Yoon.exceptions.experts.ValidationException("Les mots de passe ne correspondent pas");
        }

        // Vérifier l'unicité de l'email
        if (utilisateurRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Cet email est déjà utilisé");
        }

        // Vérifier l'unicité du numéro de barreau
        if (expertRepository.existsByNumeroBarreau(dto.getNumeroBarreau())) {
            throw new DuplicateResourceException("Ce numéro de barreau est déjà enregistré");
        }

        // Créer l'utilisateur
        Utilisateur utilisateur = Utilisateur.builder()
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .confirmPassword(passwordEncoder.encode(dto.getConfirmPassword()))
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .telephone(dto.getTelephone())
                .typeUtilisateur(TypeUtilisateur.EXPERTJURIDIQUE)
                .statut(StatutUtilisateur.ACTIF)
                .photoProfil(dto.getPhotoProfil())
                .build();

        utilisateur = utilisateurRepository.save(utilisateur);
        log.info("Utilisateur créé avec l'ID : {}", utilisateur.getId());

        // Créer le profil expert
        ExpertJuridique expert = ExpertJuridique.builder()
                .utilisateur(utilisateur)
                .numeroBarreau(dto.getNumeroBarreau())
                .numeroCni(dto.getNumeroCni())
                .specialites(dto.getSpecialites())
                .experienceAnnees(dto.getExperienceAnnees())
                .tarifConsultation(dto.getTarifConsultation())
                .devise(dto.getDevise() != null ? dto.getDevise() : "XOF")
                .disponibilite(dto.getDisponibilite())
                .bio(dto.getBio())
                .cabinetNom(dto.getCabinetNom())
                .cabinetAdresse(dto.getCabinetAdresse())
                .cabinetTelephone(dto.getCabinetTelephone())
                .cabinetEmail(dto.getCabinetEmail())
                .languesParlees(dto.getLanguesParlees())
                .diplomes(dto.getDiplomes())
                .certificationsAdditionnelles(dto.getCertificationsAdditionnelles())
                .statutVerificationBarreau(StatutVerification.EN_ATTENTE)
                .actif(true)
                .build();

        expert = expertRepository.save(expert);
        log.info("Expert juridique créé avec l'ID : {}", expert.getId());

        // Lancer la vérification du numéro de barreau de manière asynchrone
        barreauVerificationService.verifyBarreauNumberAsync(expert.getId(), dto.getNumeroBarreau());

        // Envoyer une notification de bienvenue
        notificationService.sendWelcomeExpertNotification(utilisateur.getId(),utilisateur.getEmail(), utilisateur.getNomComplet());

        return mapToResponseDTO(expert);
    }

    /**
     * Obtenir tous les experts avec pagination et filtres
     */
    @Transactional(readOnly = true)
    public Page<ExpertJuridiqueListDTO> searchExperts(ExpertJuridiqueSearchDTO searchDTO) {
        log.info("Recherche d'experts avec les critères : {}", searchDTO);

        Pageable pageable = createPageable(searchDTO);
        Specification<ExpertJuridique> spec = createSpecification(searchDTO);

        Page<ExpertJuridique> experts = expertRepository.findAll(spec, pageable);

        return experts.map(this::mapToListDTO);
    }

    /**
     * Obtenir un expert par son ID
     */
    @Transactional(readOnly = true)
    public ExpertJuridiqueResponseDTO getExpertById(Long id) {
        ExpertJuridique expert = expertRepository.findById(id)
                .orElseThrow(() -> new sn.edu.isepat.Yoon.exceptions.experts.ResourceNotFoundException("Expert non trouvé avec l'ID : " + id));

        // Incrémenter le nombre de vues (optionnel)
        return mapToResponseDTO(expert);
    }

    /**
     * Obtenir un expert par email
     */
    @Transactional(readOnly = true)
    public ExpertJuridiqueResponseDTO getExpertByEmail(String email) {
        ExpertJuridique expert = expertRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new sn.edu.isepat.Yoon.exceptions.experts.ResourceNotFoundException("Expert non trouvé avec l'email : " + email));

        return mapToResponseDTO(expert);
    }

    /**
     * Mettre à jour le profil d'un expert
     */
    public ExpertJuridiqueResponseDTO updateExpertProfile(Long id, ExpertJuridiqueUpdateDTO dto, String currentUserEmail) {
        log.info("Mise à jour du profil de l'expert ID : {}", id);

        ExpertJuridique expert = expertRepository.findById(id)
                .orElseThrow(() -> new sn.edu.isepat.Yoon.exceptions.experts.ResourceNotFoundException("Expert non trouvé"));

        // Vérifier que l'utilisateur actuel est bien le propriétaire du profil
        if (!expert.getUtilisateur().getEmail().equals(currentUserEmail)) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à modifier ce profil");
        }

        // Mettre à jour les informations de l'utilisateur
        Utilisateur utilisateur = expert.getUtilisateur();
        if (dto.getNom() != null) utilisateur.setNom(dto.getNom());
        if (dto.getPrenom() != null) utilisateur.setPrenom(dto.getPrenom());
        if (dto.getTelephone() != null) utilisateur.setTelephone(dto.getTelephone());
        if (dto.getPhotoProfil() != null) utilisateur.setPhotoProfil(dto.getPhotoProfil());

        // Mettre à jour les informations de l'expert
        if (dto.getNumeroCni() != null) expert.setNumeroCni(dto.getNumeroCni());
        if (dto.getSpecialites() != null) expert.setSpecialites(dto.getSpecialites());
        if (dto.getExperienceAnnees() != null) expert.setExperienceAnnees(dto.getExperienceAnnees());
        if (dto.getTarifConsultation() != null) expert.setTarifConsultation(dto.getTarifConsultation());
        if (dto.getDevise() != null) expert.setDevise(dto.getDevise());
        if (dto.getDisponibilite() != null) expert.setDisponibilite(dto.getDisponibilite());
        if (dto.getBio() != null) expert.setBio(dto.getBio());
        if (dto.getCabinetNom() != null) expert.setCabinetNom(dto.getCabinetNom());
        if (dto.getCabinetAdresse() != null) expert.setCabinetAdresse(dto.getCabinetAdresse());
        if (dto.getCabinetTelephone() != null) expert.setCabinetTelephone(dto.getCabinetTelephone());
        if (dto.getCabinetEmail() != null) expert.setCabinetEmail(dto.getCabinetEmail());
        if (dto.getLanguesParlees() != null) expert.setLanguesParlees(dto.getLanguesParlees());
        if (dto.getDiplomes() != null) expert.setDiplomes(dto.getDiplomes());
        if (dto.getCertificationsAdditionnelles() != null) expert.setCertificationsAdditionnelles(dto.getCertificationsAdditionnelles());

        utilisateurRepository.save(utilisateur);
        expert = expertRepository.save(expert);

        log.info("Profil expert mis à jour avec succès");
        return mapToResponseDTO(expert);
    }

    /**
     * Valider le numéro de barreau d'un expert (admin only)
     */
    public VerificationBarreauDTO validateBarreauNumber(Long expertId, boolean isValid, String rejectionReason) {
        log.info("Validation du numéro de barreau pour l'expert ID : {}", expertId);

        ExpertJuridique expert = expertRepository.findById(expertId)
                .orElseThrow(() -> new sn.edu.isepat.Yoon.exceptions.experts.ResourceNotFoundException("Expert non trouvé"));

        if (isValid) {
            expert.validerNumeroBarreau();
            notificationService.sendBarreauValidationSuccess(expert.getUtilisateur().getId(),expert.getUtilisateur().getEmail());
        } else {
            expert.rejeterNumeroBarreau();
            notificationService.sendBarreauValidationFailure(expert.getUtilisateur().getId(),expert.getUtilisateur().getEmail(), rejectionReason);
        }

        expertRepository.save(expert);

        return VerificationBarreauDTO.builder()
                .expertId(expertId)
                .numeroBarreau(expert.getNumeroBarreau())
                .valide(isValid)
                .raisonRejet(rejectionReason)
                .dateVerification(LocalDate.now())
                .build();
    }

    /**
     * Certifier un expert (admin only)
     */
    public ExpertJuridiqueResponseDTO certifyExpert(Long expertId) {
        log.info("Certification de l'expert ID : {}", expertId);

        ExpertJuridique expert = expertRepository.findById(expertId)
                .orElseThrow(() -> new ResourceNotFoundException("Expert non trouvé"));

        if (!expert.estVerifie()) {
            throw new ValidationException("L'expert doit être vérifié avant d'être certifié");
        }

        expert.certifier();
        expert = expertRepository.save(expert);

        notificationService.sendCertificationNotification(expert.getUtilisateur().getId(),expert.getUtilisateur().getEmail());

        return mapToResponseDTO(expert);
    }

    /**
     * Obtenir les experts les mieux notés
     */
    @Transactional(readOnly = true)
    public List<ExpertJuridiqueListDTO> getTopRatedExperts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<ExpertJuridique> experts = expertRepository.findTopRatedExperts(pageable);
        return experts.stream().map(this::mapToListDTO).collect(Collectors.toList());
    }

    /**
     * Obtenir les experts récemment inscrits
     */
    @Transactional(readOnly = true)
    public List<ExpertJuridiqueListDTO> getRecentExperts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<ExpertJuridique> experts = expertRepository.findRecentExperts(pageable);
        return experts.stream().map(this::mapToListDTO).collect(Collectors.toList());
    }

    /**
     * Obtenir les statistiques des experts
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getExpertStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalExperts", expertRepository.count());
        stats.put("expertsVerifies", expertRepository.countActiveVerifiedExperts());
        stats.put("expertsCertifies", expertRepository.countCertifiedExperts());
        stats.put("evaluationMoyenne", expertRepository.getAverageRating());
        return stats;
    }

    // ===== Méthodes privées =====

    private Specification<ExpertJuridique> createSpecification(ExpertJuridiqueSearchDTO dto) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Actif uniquement
            if (dto.getActifUniquement()) {
                predicates.add(cb.equal(root.get("actif"), true));
            }

            // Certifié uniquement
            if (dto.getCertifieUniquement()) {
                predicates.add(cb.equal(root.get("certifie"), true));
            }

            // Recherche globale
            if (dto.getRecherche() != null && !dto.getRecherche().isEmpty()) {
                String recherche = "%" + dto.getRecherche().toLowerCase() + "%";
                Join<ExpertJuridique, Utilisateur> userJoin = root.join("utilisateur", JoinType.LEFT);

                Predicate searchPredicate = cb.or(
                        cb.like(cb.lower(userJoin.get("nom")), recherche),
                        cb.like(cb.lower(userJoin.get("prenom")), recherche),
                        cb.like(cb.lower(root.get("cabinetNom")), recherche),
                        cb.like(cb.lower(root.get("bio")), recherche)
                );
                predicates.add(searchPredicate);
            }

            // Filtre par spécialité
            if (dto.getSpecialite() != null && !dto.getSpecialite().isEmpty()) {
                Join<ExpertJuridique, String> specialiteJoin = root.join("specialites", JoinType.LEFT);
                predicates.add(cb.like(cb.lower(specialiteJoin), "%" + dto.getSpecialite().toLowerCase() + "%"));
            }

            // Filtre par ville
            if (dto.getVille() != null && !dto.getVille().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("cabinetAdresse")), "%" + dto.getVille().toLowerCase() + "%"));
            }

            // Filtre par langue
            if (dto.getLangue() != null && !dto.getLangue().isEmpty()) {
                Join<ExpertJuridique, String> langueJoin = root.join("languesParlees", JoinType.LEFT);
                predicates.add(cb.like(cb.lower(langueJoin), "%" + dto.getLangue().toLowerCase() + "%"));
            }

            // Filtre par tarif
            if (dto.getTarifMin() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("tarifConsultation"), dto.getTarifMin()));
            }
            if (dto.getTarifMax() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("tarifConsultation"), dto.getTarifMax()));
            }

            // Filtre par expérience minimum
            if (dto.getExperienceMin() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("experienceAnnees"), dto.getExperienceMin()));
            }

            // Filtre par évaluation minimum
            if (dto.getEvaluationMin() != null) {
                predicates.add(cb.and(
                        cb.greaterThanOrEqualTo(root.get("evaluationMoyenne"), dto.getEvaluationMin()),
                        cb.greaterThan(root.get("nombreEvaluations"), 0)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
    private Pageable createPageable(ExpertJuridiqueSearchDTO dto) {
        // Get sort field with null/empty check
        String sortField = dto.getTriPar();

        // Validate and set default if null or empty
        if (sortField == null || sortField.trim().isEmpty()) {
            sortField = "id"; // Default sort field
        } else {
            // Map to actual field names
            sortField = sortField.trim();
            if ("evaluation".equals(sortField)) {
                sortField = "evaluationMoyenne";
            } else if ("tarif".equals(sortField)) {
                sortField = "tarifConsultation";
            } else if ("experience".equals(sortField)) {
                sortField = "experienceAnnees";
            } else if ("nom".equals(sortField)) {
                sortField = "utilisateur.nom";
            }
        }

        // Handle multiple sort fields (comma-separated)
        String[] sortFields = Arrays.stream(sortField.split(","))
                .map(String::trim)
                .filter(field -> !field.isEmpty())
                .toArray(String[]::new);

        // Fallback to default if no valid fields after filtering
        if (sortFields.length == 0) {
            sortFields = new String[]{"id"};
        }

        // Get direction with null/empty check
        String ordre = dto.getOrdre();
        Sort.Direction direction = Sort.Direction.DESC; // Default

        if (ordre != null && !ordre.trim().isEmpty()) {
            direction = "ASC".equalsIgnoreCase(ordre.trim()) ?
                    Sort.Direction.ASC : Sort.Direction.DESC;
        }

        // Create Sort with validated fields
        Sort sort = Sort.by(direction, sortFields);

        return PageRequest.of(dto.getPage(), dto.getTaille(), sort);
    }

    private ExpertJuridiqueResponseDTO mapToResponseDTO(ExpertJuridique expert) {
        return ExpertJuridiqueResponseDTO.builder()
                .id(expert.getId())
                .utilisateurId(expert.getUtilisateur().getId())
                .email(expert.getUtilisateur().getEmail())
                .nom(expert.getUtilisateur().getNom())
                .prenom(expert.getUtilisateur().getPrenom())
                .telephone(expert.getUtilisateur().getTelephone())
                .numeroBarreau(expert.getNumeroBarreau())
                .numeroCni(expert.getNumeroCni())
                .specialites(expert.getSpecialites())
                .experienceAnnees(expert.getExperienceAnnees())
                .tarifConsultation(expert.getTarifConsultation())
                .devise(expert.getDevise())
                .disponibilite(expert.getDisponibilite())
                .bio(expert.getBio())
                .cabinetNom(expert.getCabinetNom())
                .cabinetAdresse(expert.getCabinetAdresse())
                .cabinetTelephone(expert.getCabinetTelephone())
                .cabinetEmail(expert.getCabinetEmail())
                .languesParlees(expert.getLanguesParlees())
                .evaluationMoyenne(expert.getEvaluationMoyenne())
                .nombreEvaluations(expert.getNombreEvaluations())
                .nombreConsultations(expert.getNombreConsultations())
                .certifie(expert.getCertifie())
                .dateCertification(expert.getDateCertification())
                .statutVerificationBarreau(expert.getStatutVerificationBarreau().name())
                .dateVerificationBarreau(expert.getDateVerificationBarreau())
                .photoProfil(expert.getUtilisateur().getPhotoProfil())
                .actif(expert.getActif())
                .build();
    }

    private ExpertJuridiqueListDTO mapToListDTO(ExpertJuridique expert) {
        String ville = extractVilleFromAdresse(expert.getCabinetAdresse());

        return ExpertJuridiqueListDTO.builder()
                .id(expert.getId())
                .nomComplet(expert.getNomCompletExpert())
                .numeroBarreau(expert.getNumeroBarreau())
                .specialites(expert.getSpecialites())
                .experienceAnnees(expert.getExperienceAnnees())
                .tarifConsultation(expert.getTarifConsultation())
                .devise(expert.getDevise())
                .cabinetNom(expert.getCabinetNom())
                .ville(ville)
                .evaluationMoyenne(expert.getEvaluationMoyenne())
                .nombreEvaluations(expert.getNombreEvaluations())
                .certifie(expert.getCertifie())
                .photoProfil(expert.getUtilisateur().getPhotoProfil())
                .actif(expert.getActif())
                .build();
    }

    private String extractVilleFromAdresse(String adresse) {
        if (adresse == null || adresse.isEmpty()) {
            return "Non spécifiée";
        }
        // Extraction simple de la ville (à adapter selon le format d'adresse)
        String[] parts = adresse.split(",");
        return parts.length > 1 ? parts[parts.length - 2].trim() : "Non spécifiée";
    }
}