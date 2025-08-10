package com.snim.economat.service;

import com.snim.economat.service.dto.JourOuvrableDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.snim.economat.domain.JourOuvrable}.
 */
public interface JourOuvrableService {
    /**
     * Save a jourOuvrable.
     *
     * @param jourOuvrableDTO the entity to save.
     * @return the persisted entity.
     */
    JourOuvrableDTO save(JourOuvrableDTO jourOuvrableDTO);

    /**
     * Updates a jourOuvrable.
     *
     * @param jourOuvrableDTO the entity to update.
     * @return the persisted entity.
     */
    JourOuvrableDTO update(JourOuvrableDTO jourOuvrableDTO);

    /**
     * Partially updates a jourOuvrable.
     *
     * @param jourOuvrableDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<JourOuvrableDTO> partialUpdate(JourOuvrableDTO jourOuvrableDTO);

    /**
     * Get the "id" jourOuvrable.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<JourOuvrableDTO> findOne(Long id);

    /**
     * Delete the "id" jourOuvrable.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the jourOuvrable corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<JourOuvrableDTO> search(String query, Pageable pageable);
}
