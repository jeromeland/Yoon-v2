package sn.edu.isepat.Yoon.elasticsearch.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "articles")
@Setting(settingPath = "/elasticsearch/settings/article-settings.json")
public class ArticleDocument {

    @Id
    private Long id;

    @Field(type = FieldType.Keyword, normalizer = "lowercase_normalizer")
    private String numeroArticle;

    @MultiField(
            mainField = @Field(type = FieldType.Text, analyzer = "french_analyzer", searchAnalyzer = "french_search"),
            otherFields = {
                    @InnerField(suffix = "raw", type = FieldType.Keyword),
                    @InnerField(suffix = "autocomplete", type = FieldType.Text, analyzer = "ngram_analyzer", searchAnalyzer = "standard")
            }
    )
    private String titreArticle;

    @Field(type = FieldType.Text, analyzer = "french_analyzer", searchAnalyzer = "french_search", termVector = TermVector.with_positions_offsets)
    private String contenuArticle;

    @Field(type = FieldType.Integer)
    private Integer positionOrdre;

    @Field(type = FieldType.Integer)
    private Integer niveauHierarchie;

    @Field(type = FieldType.Long)
    private Long parentArticleId;

    @Field(type = FieldType.Date, format = DateFormat.date_time)
    private Instant dateCreation;

    // Champs enrichis pour la recherche
    @Field(type = FieldType.Text, analyzer = "french_analyzer")
    private String contenuComplet; // Contenu + titre pour recherche globale

    @Field(type = FieldType.Keyword)
    private List<String> motsCles;

    @Field(type = FieldType.Text, analyzer = "path_hierarchy")
    private String hierarchiePath;

}
