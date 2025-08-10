package com.snim.economat.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.snim.economat.domain.Population;
import com.snim.economat.repository.PopulationRepository;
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
 * Spring Data Elasticsearch repository for the {@link Population} entity.
 */
public interface PopulationSearchRepository extends ElasticsearchRepository<Population, Long>, PopulationSearchRepositoryInternal {}

interface PopulationSearchRepositoryInternal {
    Page<Population> search(String query, Pageable pageable);

    Page<Population> search(Query query);

    @Async
    void index(Population entity);

    @Async
    void deleteFromIndexById(Long id);
}

class PopulationSearchRepositoryInternalImpl implements PopulationSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final PopulationRepository repository;

    PopulationSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, PopulationRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Population> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Population> search(Query query) {
        SearchHits<Population> searchHits = elasticsearchTemplate.search(query, Population.class);
        List<Population> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Population entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Population.class);
    }
}
