package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import sn.edu.isepat.Yoon.enums.StatutUtilisateur;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

        /**
         * Trouve un utilisateur par email
         */
        Optional<Utilisateur> findByEmail(String email);

        /**
         * Trouve un utilisateur par téléphone
         */
        Optional<Utilisateur> findByTelephone(String telephone);

        /**
         * Vérifie si un email existe
         */
        boolean existsByEmail(String email);

        /**
         * Vérifie si un téléphone existe
         */
        boolean existsByTelephone(String telephone);

        /**
         * Trouve un utilisateur actif par email
         */
        @Query("SELECT u FROM Utilisateur u WHERE u.email = :email AND u.statut = 'ACTIF' AND u.dateSuppression IS NULL AND u.anonymise = false")
        Optional<Utilisateur> findActiveByEmail(@Param("email") String email);

        /**
         * Trouve tous les utilisateurs actifs
         */
        List<Utilisateur> findByStatut(StatutUtilisateur statut);

        /**
         * Trouve les utilisateurs créés après une certaine date
         */
        List<Utilisateur> findByDateCreationAfter(Instant date);

        /**
         * Trouve les utilisateurs par statut et non anonymisés
         */
        @Query("SELECT u FROM Utilisateur u WHERE u.statut = :statut AND u.anonymise = false")
        List<Utilisateur> findActiveNonAnonymizedUsers(@Param("statut") StatutUtilisateur statut);

        /**
         * Compte les utilisateurs actifs
         */
        @Query("SELECT COUNT(u) FROM Utilisateur u WHERE u.statut = 'ACTIF' AND u.dateSuppression IS NULL")
        long countActiveUsers();

        /**
         * Compte le nombre d'utilisateurs créés entre deux dates
         * Utilisé pour les statistiques
         */
        @Query("SELECT COUNT(u) FROM Utilisateur u WHERE u.dateCreation BETWEEN :dateDebut AND :dateFin")
        Long countByDateCreationBetween(
                @Param("dateDebut") Instant dateDebut,
                @Param("dateFin") Instant dateFin
        );

        /**
         * Compte le nombre d'utilisateurs actifs
         */
        Long countByStatut(StatutUtilisateur statut);

        /**
         * Compte le nombre d'utilisateurs par statut
         */
        @Query("SELECT u.statut, COUNT(u) FROM Utilisateur u GROUP BY u.statut")
        Object[][] countByStatutGrouped();


}
