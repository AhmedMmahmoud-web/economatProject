package com.snim.economat.service;

import com.snim.economat.domain.*; // for static metamodels
import com.snim.economat.domain.JourOuvrable;
import com.snim.economat.repository.JourOuvrableRepository;
import com.snim.economat.repository.search.JourOuvrableSearchRepository;
import com.snim.economat.service.criteria.JourOuvrableCriteria;
import com.snim.economat.service.dto.JourOuvrableDTO;
import com.snim.economat.service.mapper.JourOuvrableMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link JourOuvrable} entities in the database.
 * The main input is a {@link JourOuvrableCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link JourOuvrableDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class JourOuvrableQueryService extends QueryService<JourOuvrable> {

    private static final Logger LOG = LoggerFactory.getLogger(JourOuvrableQueryService.class);

    private final JourOuvrableRepository jourOuvrableRepository;

    private final JourOuvrableMapper jourOuvrableMapper;

    private final JourOuvrableSearchRepository jourOuvrableSearchRepository;

    public JourOuvrableQueryService(
        JourOuvrableRepository jourOuvrableRepository,
        JourOuvrableMapper jourOuvrableMapper,
        JourOuvrableSearchRepository jourOuvrableSearchRepository
    ) {
        this.jourOuvrableRepository = jourOuvrableRepository;
        this.jourOuvrableMapper = jourOuvrableMapper;
        this.jourOuvrableSearchRepository = jourOuvrableSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link JourOuvrableDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<JourOuvrableDTO> findByCriteria(JourOuvrableCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<JourOuvrable> specification = createSpecification(criteria);
        return jourOuvrableRepository.findAll(specification, page).map(jourOuvrableMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(JourOuvrableCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<JourOuvrable> specification = createSpecification(criteria);
        return jourOuvrableRepository.count(specification);
    }

    /**
     * Function to convert {@link JourOuvrableCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<JourOuvrable> createSpecification(JourOuvrableCriteria criteria) {
        Specification<JourOuvrable> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), JourOuvrable_.id),
                buildRangeSpecification(criteria.getMois(), JourOuvrable_.mois),
                buildRangeSpecification(criteria.getAnnee(), JourOuvrable_.annee),
                buildStringSpecification(criteria.getJoursOuvrables(), JourOuvrable_.joursOuvrables),
                buildRangeSpecification(criteria.getDate(), JourOuvrable_.date)
            );
        }
        return specification;
    }
}
