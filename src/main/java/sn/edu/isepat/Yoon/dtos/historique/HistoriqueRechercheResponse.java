package sn.edu.isepat.Yoon.dtos.historique;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

// DTO pour la réponse d'une recherche enregistrée
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoriqueRechercheResponse {
    private Long id;
    private String termesRecherche;
    private String filtresAppliques;
    private Integer nombreResultats;
    private Integer tempsExecutionMs;
    private Instant dateRecherche;
    private String adresseIp;
    private String userAgent;
}
