package sn.edu.isepat.Yoon.dtos.elasticsearch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutocompleteResponse {

    private String query;

    private List<AutocompleteSuggestion> suggestions;

    private Long totalResults;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AutocompleteSuggestion {
        private String text;
        private String highlighted;
        private Float score;
        private String type; // ARTICLE, DOMAINE, MOT_CLE
        private Long id;
        private String numeroArticle;
    }
}