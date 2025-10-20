package sn.edu.isepat.Yoon.dtos.historique;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO pour un terme populaire
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class TermePopulaire {
    private String terme;
    private Long nombreRecherches;
}