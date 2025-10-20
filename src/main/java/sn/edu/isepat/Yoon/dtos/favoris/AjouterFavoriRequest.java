package sn.edu.isepat.Yoon.dtos.favoris;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AjouterFavoriRequest {

    @NotNull(message = "L'ID de l'article est obligatoire")
    private Long articleId;

    @Size(max = 5000, message = "La note personnelle ne doit pas dépasser 5000 caractères")
    private String notePersonnelle;

    @Size(max = 500, message = "Les tags ne doivent pas dépasser 500 caractères")
    private String tags;
}