package com.snim.economat.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.snim.economat.domain.JourOuvrable;
import com.snim.economat.repository.JourOuvrableRepository;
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
 * Spring Data Elasticsearch repository for the {@link JourOuvrable} entity.
 */
public interface JourOuvrableSearchRepository extends ElasticsearchRepository<JourOuvrable, Long>, JourOuvrableSearchRepositoryInternal {}

interface JourOuvrableSearchRepositoryInternal {
    Page<JourOuvrable> search(String query, Pageable pageable);

    Page<JourOuvrable> search(Query query);

    @Async
    void index(JourOuvrable entity);

    @Async
    void deleteFromIndexById(Long id);
}

class JourOuvrableSearchRepositoryInternalImpl implements JourOuvrableSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final JourOuvrableRepository repository;

    JourOuvrableSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, JourOuvrableRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<JourOuvrable> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<JourOuvrable> search(Query query) {
        SearchHits<JourOuvrable> searchHits = elasticsearchTemplate.search(query, JourOuvrable.class);
        List<JourOuvrable> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(JourOuvrable entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), JourOuvrable.class);
    }
}
