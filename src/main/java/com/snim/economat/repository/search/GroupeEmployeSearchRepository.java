package com.snim.economat.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.snim.economat.domain.GroupeEmploye;
import com.snim.economat.repository.GroupeEmployeRepository;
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
 * Spring Data Elasticsearch repository for the {@link GroupeEmploye} entity.
 */
public interface GroupeEmployeSearchRepository
    extends ElasticsearchRepository<GroupeEmploye, Long>, GroupeEmployeSearchRepositoryInternal {}

interface GroupeEmployeSearchRepositoryInternal {
    Page<GroupeEmploye> search(String query, Pageable pageable);

    Page<GroupeEmploye> search(Query query);

    @Async
    void index(GroupeEmploye entity);

    @Async
    void deleteFromIndexById(Long id);
}

class GroupeEmployeSearchRepositoryInternalImpl implements GroupeEmployeSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final GroupeEmployeRepository repository;

    GroupeEmployeSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, GroupeEmployeRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<GroupeEmploye> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<GroupeEmploye> search(Query query) {
        SearchHits<GroupeEmploye> searchHits = elasticsearchTemplate.search(query, GroupeEmploye.class);
        List<GroupeEmploye> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(GroupeEmploye entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), GroupeEmploye.class);
    }
}
