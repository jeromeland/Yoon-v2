package sn.edu.isepat.Yoon.dtos.expert;

import java.time.LocalDate;

// Classes de réponse pour l'API
@lombok.Data
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
public class BarreauVerificationResponse {
    private String numeroBarreau;
    private boolean valid;
    private boolean active;
    private boolean suspended;
    private String message;
    private LocalDate dateVerification;
}
