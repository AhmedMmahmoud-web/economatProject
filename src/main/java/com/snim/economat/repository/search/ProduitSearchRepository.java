package com.snim.economat.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.snim.economat.domain.Produit;
import com.snim.economat.repository.ProduitRepository;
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
 * Spring Data Elasticsearch repository for the {@link Produit} entity.
 */
public interface ProduitSearchRepository extends ElasticsearchRepository<Produit, Long>, ProduitSearchRepositoryInternal {}

interface ProduitSearchRepositoryInternal {
    Page<Produit> search(String query, Pageable pageable);

    Page<Produit> search(Query query);

    @Async
    void index(Produit entity);

    @Async
    void deleteFromIndexById(Long id);
}

class ProduitSearchRepositoryInternalImpl implements ProduitSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final ProduitRepository repository;

    ProduitSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, ProduitRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Produit> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Produit> search(Query query) {
        SearchHits<Produit> searchHits = elasticsearchTemplate.search(query, Produit.class);
        List<Produit> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Produit entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Produit.class);
    }
}
