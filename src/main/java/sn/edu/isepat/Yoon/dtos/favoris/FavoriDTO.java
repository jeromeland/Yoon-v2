package sn.edu.isepat.Yoon.dtos.favoris;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriDTO {
    private Long id;
    private Long articleId;
    private String numeroArticle;
    private String titreArticle;
    private String notePersonnelle;
    private String tags;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private Instant dateAjout;
}