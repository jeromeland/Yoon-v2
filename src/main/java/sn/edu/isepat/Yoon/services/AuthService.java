package sn.edu.isepat.Yoon.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.dtos.auth.*;
import sn.edu.isepat.Yoon.exceptions.users.AuthenticationException;
import sn.edu.isepat.Yoon.exceptions.ResourceAlreadyExistsException;
import sn.edu.isepat.Yoon.exceptions.users.ValidationException;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import sn.edu.isepat.Yoon.enums.LanguePreference;
import sn.edu.isepat.Yoon.enums.TypeUtilisateur;
import sn.edu.isepat.Yoon.repositories.UtilisateurRepository;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;


     //Inscription d'un nouvel utilisateur

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Validation des mots de passe
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ValidationException("Les mots de passe ne correspondent pas");
        }

        // Vérification de l'existence de l'email
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Un utilisateur avec cet email existe déjà");
        }

        // Vérification de l'existence du téléphone
        if (utilisateurRepository.existsByTelephone(request.getTelephone())) {
            throw new ResourceAlreadyExistsException("Un utilisateur avec ce téléphone existe déjà");
        }

        // Création de l'utilisateur
        Utilisateur utilisateur = Utilisateur.builder()
                .email(request.getEmail().toLowerCase().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .confirmPassword(passwordEncoder.encode(request.getConfirmPassword()))
                .nom(request.getNom().trim())
                .prenom(request.getPrenom().trim())
                .telephone(request.getTelephone().trim())
                .typeUtilisateur(request.getTypeUtilisateur() != null ?
                        request.getTypeUtilisateur() : TypeUtilisateur.CITOYEN)
                .languePreference(request.getLanguePreference() != null ?
                        request.getLanguePreference() : LanguePreference.FR)
                .build();

        utilisateur = utilisateurRepository.save(utilisateur);

        // Génération des tokens
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("userId", utilisateur.getId());
        extraClaims.put("type", utilisateur.getTypeUtilisateur().name());

        String jwtToken = jwtService.generateToken(extraClaims, utilisateur);
        String refreshToken = jwtService.generateRefreshToken(utilisateur);

        return AuthResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .userId(utilisateur.getId())
                .email(utilisateur.getEmail())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .typeUtilisateur(utilisateur.getTypeUtilisateur())
                .message("Inscription réussie")
                .build();
    }


     //Connexion d'un utilisateur

    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            // Authentification
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail().toLowerCase().trim(),
                            request.getPassword()
                    )
            );

            // Récupération de l'utilisateur
            Utilisateur utilisateur = utilisateurRepository.findActiveByEmail(request.getEmail().toLowerCase().trim())
                    .orElseThrow(() -> new AuthenticationException("Email ou mot de passe incorrect"));

            // Vérification du statut
            if (!utilisateur.isEnabled()) {
                throw new AuthenticationException("Compte désactivé ou suspendu");
            }

            // Mise à jour de la dernière connexion
            utilisateur.mettreAJourDerniereConnexion();
            utilisateurRepository.save(utilisateur);

            // Génération des tokens
            Map<String, Object> extraClaims = new HashMap<>();
            extraClaims.put("userId", utilisateur.getId());
            extraClaims.put("type", utilisateur.getTypeUtilisateur().name());

            String jwtToken = jwtService.generateToken(extraClaims, utilisateur);
            String refreshToken = jwtService.generateRefreshToken(utilisateur);

            return AuthResponse.builder()
                    .token(jwtToken)
                    .refreshToken(refreshToken)
                    .userId(utilisateur.getId())
                    .email(utilisateur.getEmail())
                    .nom(utilisateur.getNom())
                    .prenom(utilisateur.getPrenom())
                    .typeUtilisateur(utilisateur.getTypeUtilisateur())
                    .message("Connexion réussie")
                    .build();

        } catch (Exception e) {
            throw new AuthenticationException("Email ou mot de passe incorrect");
        }
    }


     //Rafraîchissement du token

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        // Validation du refresh token
        if (!jwtService.validateToken(refreshToken)) {
            throw new AuthenticationException("Refresh token invalide ou expiré");
        }

        // Extraction de l'email
        String email = jwtService.extractUsername(refreshToken);

        // Récupération de l'utilisateur
        Utilisateur utilisateur = utilisateurRepository.findActiveByEmail(email)
                .orElseThrow(() -> new AuthenticationException("Utilisateur non trouvé"));

        // Vérification de la validité
        if (!jwtService.isTokenValid(refreshToken, utilisateur)) {
            throw new AuthenticationException("Refresh token invalide");
        }

        // Génération des nouveaux tokens
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("userId", utilisateur.getId());
        extraClaims.put("type", utilisateur.getTypeUtilisateur().name());

        String newJwtToken = jwtService.generateToken(extraClaims, utilisateur);
        String newRefreshToken = jwtService.generateRefreshToken(utilisateur);

        return AuthResponse.builder()
                .token(newJwtToken)
                .refreshToken(newRefreshToken)
                .userId(utilisateur.getId())
                .email(utilisateur.getEmail())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .typeUtilisateur(utilisateur.getTypeUtilisateur())
                .message("Token rafraîchi avec succès")
                .build();
    }


    //Validation du token

    public TokenValidationResponse validateToken(String token) {
        try {
            if (!jwtService.validateToken(token)) {
                return TokenValidationResponse.builder()
                        .valid(false)
                        .message("Token invalide ou expiré")
                        .build();
            }

            String email = jwtService.extractUsername(token);
            Utilisateur utilisateur = utilisateurRepository.findActiveByEmail(email)
                    .orElseThrow(() -> new AuthenticationException("Utilisateur non trouvé"));

            if (!jwtService.isTokenValid(token, utilisateur)) {
                return TokenValidationResponse.builder()
                        .valid(false)
                        .message("Token invalide")
                        .build();
            }

            return TokenValidationResponse.builder()
                    .valid(true)
                    .message("Token valide")
                    .userId(utilisateur.getId())
                    .email(utilisateur.getEmail())
                    .build();

        } catch (Exception e) {
            return TokenValidationResponse.builder()
                    .valid(false)
                    .message("Erreur lors de la validation du token")
                    .build();
        }
    }
}
