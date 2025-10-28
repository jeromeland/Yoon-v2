package sn.edu.isepat.Yoon.dtos.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.dtos.consultation.UtilisateurSimpleResponse;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DocumentResponse {
    private Long id;
    private Long consultationId;
    private UtilisateurSimpleResponse uploadeur;
    private String nomFichier;
    private String nomOriginal;
    private String cheminFichier;
    private String typeMime;
    private Long tailleOctets;
    private String tailleFormatee;
    private String description;
    private Instant dateUpload;
    private Boolean confidentiel;
}
