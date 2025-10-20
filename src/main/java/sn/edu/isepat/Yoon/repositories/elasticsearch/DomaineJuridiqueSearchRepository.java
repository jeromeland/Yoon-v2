package sn.edu.isepat.Yoon.repositories.elasticsearch;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.elasticsearch.document.DomaineJuridiqueDocument;

import java.util.List;

@Repository
public interface DomaineJuridiqueSearchRepository extends ElasticsearchRepository<DomaineJuridiqueDocument, Integer> {

    // Recherche par nom avec autocomplétion
    List<DomaineJuridiqueDocument> findByNomAutocompleteContaining(String nom);

    // Recherche par code domaine
    DomaineJuridiqueDocument findByCodeDomaine(String codeDomaine);

    // Recherche par parent
    List<DomaineJuridiqueDocument> findByParentIdOrderByOrdreAffichage(Integer parentId);

    // Recherche textuelle avec query personnalisée
    @Query("{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"nom^3\", \"description\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}")
    Page<DomaineJuridiqueDocument> searchByText(String text, Pageable pageable);

    // Recherche avec filtre sur parent et texte
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"nom\", \"description\"]}}], \"filter\": [{\"term\": {\"parentId\": \"?1\"}}]}}")
    Page<DomaineJuridiqueDocument> searchByTextAndParent(String text, Integer parentId, Pageable pageable);
}



