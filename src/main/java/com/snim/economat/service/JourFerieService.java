package com.snim.economat.service;

import com.snim.economat.service.dto.JourFerieDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

/**
 * Service Interface for managing {@link com.snim.economat.domain.JourFerie}.
 */
public interface JourFerieService {
    /**
     * Save a jourFerie.
     *
     * @param jourFerieDTO the entity to save.
     * @return the persisted entity.
     */
    JourFerieDTO save(JourFerieDTO jourFerieDTO);

    /**
     * Updates a jourFerie.
     *
     * @param jourFerieDTO the entity to update.
     * @return the persisted entity.
     */
    JourFerieDTO update(JourFerieDTO jourFerieDTO);

    /**
     * Partially updates a jourFerie.
     *
     * @param jourFerieDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<JourFerieDTO> partialUpdate(JourFerieDTO jourFerieDTO);

    /**
     * Get the "id" jourFerie.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<JourFerieDTO> findOne(Long id);

    /**
     * Delete the "id" jourFerie.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
    
    /**
     * Vérifie si une date donnée est un jour férié.
     *
     * @param date la date à vérifier
     * @return true si la date est un jour férié, false sinon
     */
    boolean isDateHoliday(LocalDate date);

    /**
     * Search for the jourFerie corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<JourFerieDTO> search(String query, Pageable pageable);
}
