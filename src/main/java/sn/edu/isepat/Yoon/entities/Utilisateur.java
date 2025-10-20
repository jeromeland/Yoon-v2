package sn.edu.isepat.Yoon.entities;


import jakarta.persistence.*;

import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import sn.edu.isepat.Yoon.enums.StatutUtilisateur;
import sn.edu.isepat.Yoon.enums.TypeUtilisateur;
import sn.edu.isepat.Yoon.enums.LanguePreference;


import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "utilisateurs", indexes = {
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_telephone", columnList = "telephone"),
        @Index(name = "idx_statut", columnList = "statut"),
        @Index(name = "idx_type_utilisateur", columnList = "type_utilisateur"),
        @Index(name = "idx_date_creation", columnList = "date_creation")
})
public class Utilisateur implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;


    @Column(unique = true, name = "email", nullable = false, length = 255)
    private String email;


    @Column(name = "password", nullable = false)
    @ToString.Exclude
    private String password;

    @Column(name = "password_confirm", nullable = false)
    @ToString.Exclude
    private String confirmPassword;

    @Column(name = "nom", length = 100)
    private String nom;

    @Column(name = "prenom", length = 100)
    private String prenom;

    @Column(unique = true, name = "telephone", length = 20)
    private String telephone;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "type_utilisateur", length = 50, nullable = false)
    private  TypeUtilisateur typeUtilisateur = TypeUtilisateur.CITOYEN;

    @Column(name = "photo_profil", length = 500)
    private String photoProfil;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "langue_preference", length = 10)
    private LanguePreference languePreference = LanguePreference.FR;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant dateCreation;

    @Column(name = "date_derniere_connexion")
    private Instant dateDerniereConnexion;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "statut", length = 20, nullable = false)
    private StatutUtilisateur statut = StatutUtilisateur.ACTIF;

    @Column(name = "date_suppression")
    private Instant dateSuppression;

    @Builder.Default
    @Column(name = "anonymise")
    private Boolean anonymise = false;

    @Version
    @Column(name = "version")
    private Long version;



    // ========== Callbacks JPA ==========

    @PrePersist
    protected void onCreate() {
        if (dateCreation == null) {
            dateCreation = Instant.now();
        }
        if (typeUtilisateur == null) {
            typeUtilisateur = TypeUtilisateur.CITOYEN;
        }
        if (statut == null) {
            statut = StatutUtilisateur.ACTIF;
        }
        if (languePreference == null) {
            languePreference = LanguePreference.FR;
        }
        if (anonymise == null) {
            anonymise = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        // Empêcher la modification de dateCreation
        // (déjà géré par updatable = false, mais double sécurité)
    }

    // ========== Implémentation de UserDetails ==========

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (typeUtilisateur == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + typeUtilisateur.name())
        );
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return statut == StatutUtilisateur.ACTIF || statut == StatutUtilisateur.INACTIF;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return statut == StatutUtilisateur.ACTIF
                && dateSuppression == null
                && !Boolean.TRUE.equals(anonymise);
    }

    // ========== Méthodes utilitaires ==========

    /**
     * Vérifie si l'utilisateur est supprimé
     */
    public boolean estSupprime() {
        return dateSuppression != null || statut == StatutUtilisateur.SUPPRIME;
    }

    /**
     * Vérifie si l'utilisateur est anonymisé
     */
    public boolean estAnonymise() {
        return Boolean.TRUE.equals(anonymise);
    }

    /**
     * Vérifie si l'utilisateur est suspendu
     */
    public boolean estSuspendu() {
        return statut == StatutUtilisateur.SUSPENDU;
    }

    /**
     * Vérifie si l'utilisateur est un administrateur
     */
    public boolean estAdministrateur() {
        return typeUtilisateur == TypeUtilisateur.ADMINISTRATEUR;
    }

    /**
     * Vérifie si l'utilisateur est un modérateur
     */
    public boolean estModerateur() {
        return typeUtilisateur == TypeUtilisateur.EXPERTJURIDIQUE;
    }

    /**
     * Marque l'utilisateur comme supprimé (soft delete)
     */
    public void marquerCommeSupprime() {
        this.dateSuppression = Instant.now();
        this.statut = StatutUtilisateur.SUPPRIME;
    }

    /**
     * Anonymise les données de l'utilisateur (RGPD)
     */
    public void anonymiser() {
        this.anonymise = true;
        this.nom = "Anonyme";
        this.prenom = "Anonyme";
        this.email = "anonyme_" + id + "@anonymise.local";
        this.telephone = null;
        this.photoProfil = null;
        this.statut = StatutUtilisateur.SUPPRIME;
    }

    /**
     * Met à jour la date de dernière connexion
     */
    public void mettreAJourDerniereConnexion() {
        this.dateDerniereConnexion = Instant.now();
    }

    /**
     * Active le compte utilisateur
     */
    public void activer() {
        this.statut = StatutUtilisateur.ACTIF;
    }

    /**
     * Désactive le compte utilisateur
     */
    public void desactiver() {
        this.statut = StatutUtilisateur.INACTIF;
    }

    /**
     * Suspend le compte utilisateur
     */
    public void suspendre() {
        this.statut = StatutUtilisateur.SUSPENDU;
    }

    /**
     * Obtient le nom complet de l'utilisateur
     */
    public String getNomComplet() {
        if (nom == null && prenom == null) {
            return email;
        }
        if (nom == null) {
            return prenom;
        }
        if (prenom == null) {
            return nom;
        }
        return prenom + " " + nom;
    }

    /**
     * Vérifie si l'utilisateur a une photo de profil
     */
    public boolean aPhotoProfil() {
        return photoProfil != null && !photoProfil.trim().isEmpty();
    }

    // ========== Redéfinition de equals et hashCode ==========

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Utilisateur)) return false;
        Utilisateur that = (Utilisateur) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    // ========== toString personnalisé (sécurité) ==========

    @Override
    public String toString() {
        return "Utilisateur{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", typeUtilisateur=" + typeUtilisateur +
                ", statut=" + statut +
                ", anonymise=" + anonymise +
                '}';
    }



}






