package com.snim.economat.service;

import com.snim.economat.domain.*; // for static metamodels
import com.snim.economat.domain.GroupeEmploye;
import com.snim.economat.repository.GroupeEmployeRepository;
import com.snim.economat.repository.search.GroupeEmployeSearchRepository;
import com.snim.economat.service.criteria.GroupeEmployeCriteria;
import com.snim.economat.service.dto.GroupeEmployeDTO;
import com.snim.economat.service.mapper.GroupeEmployeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link GroupeEmploye} entities in the database.
 * The main input is a {@link GroupeEmployeCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link GroupeEmployeDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class GroupeEmployeQueryService extends QueryService<GroupeEmploye> {

    private static final Logger LOG = LoggerFactory.getLogger(GroupeEmployeQueryService.class);

    private final GroupeEmployeRepository groupeEmployeRepository;

    private final GroupeEmployeMapper groupeEmployeMapper;

    private final GroupeEmployeSearchRepository groupeEmployeSearchRepository;

    public GroupeEmployeQueryService(
        GroupeEmployeRepository groupeEmployeRepository,
        GroupeEmployeMapper groupeEmployeMapper,
        GroupeEmployeSearchRepository groupeEmployeSearchRepository
    ) {
        this.groupeEmployeRepository = groupeEmployeRepository;
        this.groupeEmployeMapper = groupeEmployeMapper;
        this.groupeEmployeSearchRepository = groupeEmployeSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link GroupeEmployeDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<GroupeEmployeDTO> findByCriteria(GroupeEmployeCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<GroupeEmploye> specification = createSpecification(criteria);
        return groupeEmployeRepository.findAll(specification, page).map(groupeEmployeMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(GroupeEmployeCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<GroupeEmploye> specification = createSpecification(criteria);
        return groupeEmployeRepository.count(specification);
    }

    /**
     * Function to convert {@link GroupeEmployeCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<GroupeEmploye> createSpecification(GroupeEmployeCriteria criteria) {
        Specification<GroupeEmploye> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), GroupeEmploye_.id),
                buildStringSpecification(criteria.getNom(), GroupeEmploye_.nom),
                buildStringSpecification(criteria.getDescription(), GroupeEmploye_.description),
                buildRangeSpecification(criteria.getOrdreDistribution(), GroupeEmploye_.ordreDistribution)
            );
        }
        return specification;
    }
}
