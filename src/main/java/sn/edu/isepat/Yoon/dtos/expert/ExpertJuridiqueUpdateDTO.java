package sn.edu.isepat.Yoon.dtos.expert;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

// DTO pour la mise à jour du profil expert
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpertJuridiqueUpdateDTO {

    @Size(max = 100)
    private String nom;

    @Size(max = 100)
    private String prenom;

    @Pattern(regexp = "^[+]?[0-9]{8,20}$", message = "Format de téléphone invalide")
    private String telephone;

    private Integer numeroCni;

    private Set<String> specialites;

    @Min(value = 0, message = "L'expérience ne peut pas être négative")
    @Max(value = 50, message = "L'expérience ne peut pas dépasser 50 ans")
    private Integer experienceAnnees;

    @DecimalMin(value = "0.0", message = "Le tarif ne peut pas être négatif")
    @DecimalMax(value = "1000000.0", message = "Le tarif est trop élevé")
    private Integer tarifConsultation;

    @Pattern(regexp = "^(XOF|EUR|USD)$", message = "Devise non supportée")
    private String devise;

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