package sn.edu.isepat.Yoon.dtos.expert;

import java.time.LocalDate;

@lombok.Data
@lombok.Builder
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
public class BarreauDetailResponse {
    private String numeroBarreau;
    private String nom;
    private String prenom;
    private LocalDate dateInscription;
    private String specialites;
    private String barreau;
    private String statut;
    private String adresseCabinet;
    private String telephone;
    private String email;
}
