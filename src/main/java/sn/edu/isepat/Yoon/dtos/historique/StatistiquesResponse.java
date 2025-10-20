package sn.edu.isepat.Yoon.dtos.historique;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.dtos.historique.StatistiqueJour;
import sn.edu.isepat.Yoon.dtos.historique.TermePopulaire;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatistiquesResponse {
    private Long totalRecherches;
    private Double tempsExecutionMoyen;
    public java.util.List<TermePopulaire> termesPopulaires;
    public java.util.List<StatistiqueJour> statistiquesParJour;
}