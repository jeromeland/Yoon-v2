package sn.edu.isepat.Yoon.dtos.historique;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO pour les statistiques par jour
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatistiqueJour {
    private String date;
    private Long nombreRecherches;

}
