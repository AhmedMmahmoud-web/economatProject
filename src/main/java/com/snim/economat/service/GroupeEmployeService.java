package com.snim.economat.service;

import com.snim.economat.service.dto.GroupeEmployeDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.snim.economat.domain.GroupeEmploye}.
 */
public interface GroupeEmployeService {
    /**
     * Save a groupeEmploye.
     *
     * @param groupeEmployeDTO the entity to save.
     * @return the persisted entity.
     */
    GroupeEmployeDTO save(GroupeEmployeDTO groupeEmployeDTO);

    /**
     * Updates a groupeEmploye.
     *
     * @param groupeEmployeDTO the entity to update.
     * @return the persisted entity.
     */
    GroupeEmployeDTO update(GroupeEmployeDTO groupeEmployeDTO);

    /**
     * Partially updates a groupeEmploye.
     *
     * @param groupeEmployeDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<GroupeEmployeDTO> partialUpdate(GroupeEmployeDTO groupeEmployeDTO);

    /**
     * Get the "id" groupeEmploye.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<GroupeEmployeDTO> findOne(Long id);

    /**
     * Delete the "id" groupeEmploye.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the groupeEmploye corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<GroupeEmployeDTO> search(String query, Pageable pageable);
}
