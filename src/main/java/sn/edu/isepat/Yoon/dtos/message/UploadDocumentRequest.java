package sn.edu.isepat.Yoon.dtos.message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// ============= DOCUMENT DTOs =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadDocumentRequest {
    @NotNull(message = "L'ID de la consultation est obligatoire")
    private Long consultationId;

    @NotBlank(message = "Le nom du fichier est obligatoire")
    private String nomFichier;

    @Size(max = 1000, message = "La description ne peut pas dépasser 1000 caractères")
    private String description;

    private Boolean confidentiel;
}
