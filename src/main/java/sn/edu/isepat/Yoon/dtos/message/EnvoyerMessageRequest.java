package sn.edu.isepat.Yoon.dtos.message;

import jakarta.validation.constraints.*;
import lombok.*;
import sn.edu.isepat.Yoon.enums.*;

// ============= MESSAGE DTOs =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnvoyerMessageRequest {
    @NotNull(message = "L'ID de la consultation est obligatoire")
    private Long consultationId;

    @NotBlank(message = "Le contenu est obligatoire")
    @Size(max = 5000, message = "Le message ne peut pas dépasser 5000 caractères")
    private String contenu;

    private TypeMessage typeMessage;
}

