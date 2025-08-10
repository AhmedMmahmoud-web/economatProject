package com.snim.economat.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.snim.economat.domain.LigneCommande;
import com.snim.economat.repository.LigneCommandeRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link LigneCommande} entity.
 */
public interface LigneCommandeSearchRepository
    extends ElasticsearchRepository<LigneCommande, Long>, LigneCommandeSearchRepositoryInternal {}

interface LigneCommandeSearchRepositoryInternal {
    Page<LigneCommande> search(String query, Pageable pageable);

    Page<LigneCommande> search(Query query);

    @Async
    void index(LigneCommande entity);

    @Async
    void deleteFromIndexById(Long id);
}

class LigneCommandeSearchRepositoryInternalImpl implements LigneCommandeSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final LigneCommandeRepository repository;

    LigneCommandeSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, LigneCommandeRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<LigneCommande> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<LigneCommande> search(Query query) {
        SearchHits<LigneCommande> searchHits = elasticsearchTemplate.search(query, LigneCommande.class);
        List<LigneCommande> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(LigneCommande entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), LigneCommande.class);
    }
}
