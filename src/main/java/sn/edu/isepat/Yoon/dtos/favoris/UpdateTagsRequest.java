package sn.edu.isepat.Yoon.dtos.favoris;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTagsRequest {

    @Size(max = 500, message = "Les tags ne doivent pas dépasser 500 caractères")
    private String tags;
}