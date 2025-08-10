package com.snim.economat.service;

import com.snim.economat.domain.*; // for static metamodels
import com.snim.economat.domain.Facture;
import com.snim.economat.repository.FactureRepository;
import com.snim.economat.repository.search.FactureSearchRepository;
import com.snim.economat.service.criteria.FactureCriteria;
import com.snim.economat.service.dto.FactureDTO;
import com.snim.economat.service.mapper.FactureMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Facture} entities in the database.
 * The main input is a {@link FactureCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link FactureDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class FactureQueryService extends QueryService<Facture> {

    private static final Logger LOG = LoggerFactory.getLogger(FactureQueryService.class);

    private final FactureRepository factureRepository;

    private final FactureMapper factureMapper;

    private final FactureSearchRepository factureSearchRepository;

    public FactureQueryService(
        FactureRepository factureRepository,
        FactureMapper factureMapper,
        FactureSearchRepository factureSearchRepository
    ) {
        this.factureRepository = factureRepository;
        this.factureMapper = factureMapper;
        this.factureSearchRepository = factureSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link FactureDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<FactureDTO> findByCriteria(FactureCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Facture> specification = createSpecification(criteria);
        return factureRepository.findAll(specification, page).map(factureMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(FactureCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Facture> specification = createSpecification(criteria);
        return factureRepository.count(specification);
    }

    /**
     * Function to convert {@link FactureCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Facture> createSpecification(FactureCriteria criteria) {
        Specification<Facture> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Facture_.id),
                buildStringSpecification(criteria.getNumeroFacture(), Facture_.numeroFacture),
                buildRangeSpecification(criteria.getDateFacture(), Facture_.dateFacture),
                buildRangeSpecification(criteria.getMontantHT(), Facture_.montantHT),
                buildRangeSpecification(criteria.getMontantTTC(), Facture_.montantTTC),
                buildRangeSpecification(criteria.getTauxTVA(), Facture_.tauxTVA),
                buildSpecification(criteria.getCommandeId(), root -> root.join(Facture_.commande, JoinType.LEFT).get(Commande_.id))
            );
        }
        return specification;
    }
}
