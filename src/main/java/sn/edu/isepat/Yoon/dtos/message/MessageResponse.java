package sn.edu.isepat.Yoon.dtos.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.dtos.consultation.UtilisateurSimpleResponse;
import sn.edu.isepat.Yoon.enums.TypeMessage;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MessageResponse {
    private Long id;
    private Long consultationId;
    private UtilisateurSimpleResponse expediteur;
    private TypeMessage typeMessage;
    private String contenu;
    private String fichierUrl;
    private String fichierNom;
    private String fichierType;
    private Long fichierTaille;
    private Instant dateEnvoi;
    private Instant dateLecture;
    private Boolean lu;
    private Boolean estDuCitoyen;
}
