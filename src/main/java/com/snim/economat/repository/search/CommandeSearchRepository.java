package com.snim.economat.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.snim.economat.domain.Commande;
import com.snim.economat.repository.CommandeRepository;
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
 * Spring Data Elasticsearch repository for the {@link Commande} entity.
 */
public interface CommandeSearchRepository extends ElasticsearchRepository<Commande, Long>, CommandeSearchRepositoryInternal {}

interface CommandeSearchRepositoryInternal {
    Page<Commande> search(String query, Pageable pageable);

    Page<Commande> search(Query query);

    @Async
    void index(Commande entity);

    @Async
    void deleteFromIndexById(Long id);
}

class CommandeSearchRepositoryInternalImpl implements CommandeSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final CommandeRepository repository;

    CommandeSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, CommandeRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Commande> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Commande> search(Query query) {
        SearchHits<Commande> searchHits = elasticsearchTemplate.search(query, Commande.class);
        List<Commande> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Commande entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Commande.class);
    }
}
