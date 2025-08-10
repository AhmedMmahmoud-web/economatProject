package com.snim.economat.service;

import com.snim.economat.service.dto.LigneCommandeDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.snim.economat.domain.LigneCommande}.
 */
public interface LigneCommandeService {
    /**
     * Save a ligneCommande.
     *
     * @param ligneCommandeDTO the entity to save.
     * @return the persisted entity.
     */
    LigneCommandeDTO save(LigneCommandeDTO ligneCommandeDTO);

    /**
     * Updates a ligneCommande.
     *
     * @param ligneCommandeDTO the entity to update.
     * @return the persisted entity.
     */
    LigneCommandeDTO update(LigneCommandeDTO ligneCommandeDTO);

    /**
     * Partially updates a ligneCommande.
     *
     * @param ligneCommandeDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<LigneCommandeDTO> partialUpdate(LigneCommandeDTO ligneCommandeDTO);

    /**
     * Get all the ligneCommandes with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<LigneCommandeDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" ligneCommande.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<LigneCommandeDTO> findOne(Long id);

    /**
     * Delete the "id" ligneCommande.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the ligneCommande corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<LigneCommandeDTO> search(String query, Pageable pageable);
}
