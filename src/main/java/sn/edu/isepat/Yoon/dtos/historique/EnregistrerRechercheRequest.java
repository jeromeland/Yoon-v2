package sn.edu.isepat.Yoon.dtos.historique;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO pour enregistrer une nouvelle recherche
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnregistrerRechercheRequest {
    private String termesRecherche;
    private String filtresAppliques;
    private Integer nombreResultats;
    private Integer tempsExecutionMs;
}
