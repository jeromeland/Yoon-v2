package sn.edu.isepat.Yoon.dtos.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.enums.TypeNotification;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {

    private Long id;

    private String titre;

    private String contenu;

    private String lienAction;

    private TypeNotification type;

    private String priorite;

    private Boolean lue;

    private Boolean archive;

    private LocalDateTime dateCreation;

    private LocalDateTime dateLecture;

    private String meta;

    private Long utilisateurId;

    private String utilisateurNom;
}
