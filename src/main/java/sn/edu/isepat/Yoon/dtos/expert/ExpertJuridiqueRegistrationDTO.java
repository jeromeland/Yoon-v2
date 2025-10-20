package sn.edu.isepat.Yoon.dtos.expert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Set;

// DTO pour l'enregistrement d'un expert juridique
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpertJuridiqueRegistrationDTO {

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$",
            message = "Le mot de passe doit contenir au moins une majuscule, une minuscule, un chiffre et un caractère spécial")
    private String password;

    @NotBlank(message = "La confirmation du mot de passe est obligatoire")
    private String confirmPassword;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 100)
    private String prenom;

    @Pattern(regexp = "^[+]?[0-9]{8,20}$", message = "Format de téléphone invalide")
    private String telephone;

    @NotBlank(message = "Le numéro du barreau est obligatoire")
    @Pattern(regexp = "^[A-Z0-9/-]{5,20}$", message = "Format de numéro de barreau invalide")
    private String numeroBarreau;

    private Integer numeroCni;

    @NotEmpty(message = "Au moins une spécialité est requise")
    private Set<String> specialites;

    @Min(value = 0, message = "L'expérience ne peut pas être négative")
    @Max(value = 50, message = "L'expérience ne peut pas dépasser 50 ans")
    private Integer experienceAnnees;

    @DecimalMin(value = "0.0", message = "Le tarif ne peut pas être négatif")
    @DecimalMax(value = "1000000.0", message = "Le tarif est trop élevé")
    private Integer tarifConsultation;

    @Pattern(regexp = "^(XOF|EUR|USD)$", message = "Devise non supportée")
    private String devise = "XOF";

    private String disponibilite;

    @Size(max = 2000, message = "La bio ne peut pas dépasser 2000 caractères")
    private String bio;

    @Size(max = 200)
    private String cabinetNom;

    private String cabinetAdresse;

    @Pattern(regexp = "^[+]?[0-9]{8,20}$", message = "Format de téléphone cabinet invalide")
    private String cabinetTelephone;

    @Email(message = "Format d'email cabinet invalide")
    private String cabinetEmail;

    private Set<String> languesParlees;

    private String diplomes;

    private String certificationsAdditionnelles;

    private String photoProfil;
}