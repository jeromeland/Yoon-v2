



package sn.edu.isepat.Yoon.elasticsearch.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "domaines_juridiques")
@Setting(settingPath = "/elasticsearch/settings/domaine-settings.json")
public class DomaineJuridiqueDocument {

    @Id
    private Integer id;

    @Field(type = FieldType.Text, analyzer = "french_analyzer", searchAnalyzer = "french_search")
    private String nom;

    @Field(type = FieldType.Text, analyzer = "french_analyzer", searchAnalyzer = "french_search")
    private String description;

    @Field(type = FieldType.Integer)
    private Integer parentId;

    @Field(type = FieldType.Keyword)
    private String codeDomaine;

    @Field(type = FieldType.Keyword)
    private String icone;

    @Field(type = FieldType.Integer)
    private Integer ordreAffichage;

    @Field(type = FieldType.Date, format = DateFormat.date_time)
    private Instant dateCreation;

    // Champs supplémentaires pour la recherche
    @Field(type = FieldType.Text, analyzer = "ngram_analyzer", searchAnalyzer = "standard")
    private String nomAutocomplete;

    @Field(type = FieldType.Text, analyzer = "path_hierarchy")
    private String hierarchiePath;

//    @Field(type = FieldType.Completion)
    private String suggest;
}
