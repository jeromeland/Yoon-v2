package sn.edu.isepat.Yoon.dtos.favoris;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateNoteRequest {

    @Size(max = 5000, message = "La note ne doit pas dépasser 5000 caractères")
    private String notePersonnelle;
}