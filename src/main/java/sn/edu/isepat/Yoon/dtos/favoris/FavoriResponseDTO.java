package sn.edu.isepat.Yoon.dtos.favoris;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriResponseDTO {
    private boolean success;
    private String message;
    private FavoriDTO data;
}
