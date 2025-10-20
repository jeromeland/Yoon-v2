package sn.edu.isepat.Yoon.dtos.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.enums.TypeUtilisateur;

// ========== Réponse d'authentification ==========
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {

    private String token;
    private String refreshToken;
    private String type = "Bearer";
    private Long userId;
    private String email;
    private String nom;
    private String prenom;
    private TypeUtilisateur typeUtilisateur;
    private String message;
}
