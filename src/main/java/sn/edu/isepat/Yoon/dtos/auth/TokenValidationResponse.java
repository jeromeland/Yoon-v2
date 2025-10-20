package sn.edu.isepat.Yoon.dtos.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// ========== Réponse de validation de token ==========
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TokenValidationResponse {

    private boolean valid;
    private String message;
    private Long userId;
    private String email;
}
