package com.snim.economat.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.snim.economat.domain.JourFerie;
import com.snim.economat.repository.JourFerieRepository;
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
 * Spring Data Elasticsearch repository for the {@link JourFerie} entity.
 */
public interface JourFerieSearchRepository extends ElasticsearchRepository<JourFerie, Long>, JourFerieSearchRepositoryInternal {}

interface JourFerieSearchRepositoryInternal {
    Page<JourFerie> search(String query, Pageable pageable);

    Page<JourFerie> search(Query query);

    @Async
    void index(JourFerie entity);

    @Async
    void deleteFromIndexById(Long id);
}

class JourFerieSearchRepositoryInternalImpl implements JourFerieSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final JourFerieRepository repository;

    JourFerieSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, JourFerieRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<JourFerie> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<JourFerie> search(Query query) {
        SearchHits<JourFerie> searchHits = elasticsearchTemplate.search(query, JourFerie.class);
        List<JourFerie> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(JourFerie entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), JourFerie.class);
    }
}
