package com.snim.economat.service;

import com.snim.economat.domain.*; // for static metamodels
import com.snim.economat.domain.LigneCommande;
import com.snim.economat.repository.LigneCommandeRepository;
import com.snim.economat.repository.search.LigneCommandeSearchRepository;
import com.snim.economat.service.criteria.LigneCommandeCriteria;
import com.snim.economat.service.dto.LigneCommandeDTO;
import com.snim.economat.service.mapper.LigneCommandeMapper;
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
 * Service for executing complex queries for {@link LigneCommande} entities in the database.
 * The main input is a {@link LigneCommandeCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link LigneCommandeDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class LigneCommandeQueryService extends QueryService<LigneCommande> {

    private static final Logger LOG = LoggerFactory.getLogger(LigneCommandeQueryService.class);

    private final LigneCommandeRepository ligneCommandeRepository;

    private final LigneCommandeMapper ligneCommandeMapper;

    private final LigneCommandeSearchRepository ligneCommandeSearchRepository;

    public LigneCommandeQueryService(
        LigneCommandeRepository ligneCommandeRepository,
        LigneCommandeMapper ligneCommandeMapper,
        LigneCommandeSearchRepository ligneCommandeSearchRepository
    ) {
        this.ligneCommandeRepository = ligneCommandeRepository;
        this.ligneCommandeMapper = ligneCommandeMapper;
        this.ligneCommandeSearchRepository = ligneCommandeSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link LigneCommandeDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<LigneCommandeDTO> findByCriteria(LigneCommandeCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<LigneCommande> specification = createSpecification(criteria);
        return ligneCommandeRepository.findAll(specification, page).map(ligneCommandeMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(LigneCommandeCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<LigneCommande> specification = createSpecification(criteria);
        return ligneCommandeRepository.count(specification);
    }

    /**
     * Function to convert {@link LigneCommandeCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<LigneCommande> createSpecification(LigneCommandeCriteria criteria) {
        Specification<LigneCommande> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), LigneCommande_.id),
                buildRangeSpecification(criteria.getQuantite(), LigneCommande_.quantite),
                buildRangeSpecification(criteria.getPrixUnitaire(), LigneCommande_.prixUnitaire),
                buildRangeSpecification(criteria.getMontantLigne(), LigneCommande_.montantLigne),
                buildSpecification(criteria.getCommandeId(), root -> root.join(LigneCommande_.commande, JoinType.LEFT).get(Commande_.id)),
                buildSpecification(criteria.getProduitId(), root -> root.join(LigneCommande_.produit, JoinType.LEFT).get(Produit_.id))
            );
        }
        return specification;
    }
}
