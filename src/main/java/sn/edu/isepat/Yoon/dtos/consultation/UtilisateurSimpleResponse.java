package sn.edu.isepat.Yoon.dtos.consultation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// ============= UtilisateurSimpleResponse =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UtilisateurSimpleResponse {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String photoProfil;
}
