package com.snim.economat.service;

import com.snim.economat.domain.*; // for static metamodels
import com.snim.economat.domain.Population;
import com.snim.economat.repository.PopulationRepository;
import com.snim.economat.repository.search.PopulationSearchRepository;
import com.snim.economat.service.criteria.PopulationCriteria;
import com.snim.economat.service.dto.PopulationDTO;
import com.snim.economat.service.mapper.PopulationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Population} entities in the database.
 * The main input is a {@link PopulationCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link PopulationDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PopulationQueryService extends QueryService<Population> {

    private static final Logger LOG = LoggerFactory.getLogger(PopulationQueryService.class);

    private final PopulationRepository populationRepository;

    private final PopulationMapper populationMapper;

    private final PopulationSearchRepository populationSearchRepository;

    public PopulationQueryService(
        PopulationRepository populationRepository,
        PopulationMapper populationMapper,
        PopulationSearchRepository populationSearchRepository
    ) {
        this.populationRepository = populationRepository;
        this.populationMapper = populationMapper;
        this.populationSearchRepository = populationSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link PopulationDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<PopulationDTO> findByCriteria(PopulationCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Population> specification = createSpecification(criteria);
        return populationRepository.findAll(specification, page).map(populationMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PopulationCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Population> specification = createSpecification(criteria);
        return populationRepository.count(specification);
    }

    /**
     * Function to convert {@link PopulationCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Population> createSpecification(PopulationCriteria criteria) {
        Specification<Population> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Population_.id),
                buildStringSpecification(criteria.getNom(), Population_.nom),
                buildStringSpecification(criteria.getDescription(), Population_.description),
                buildRangeSpecification(criteria.getQuotaMensuel(), Population_.quotaMensuel)
            );
        }
        return specification;
    }
}
