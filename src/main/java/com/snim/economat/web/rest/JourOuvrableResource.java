package com.snim.economat.web.rest;

import com.snim.economat.repository.JourOuvrableRepository;
import com.snim.economat.service.JourOuvrableQueryService;
import com.snim.economat.service.JourOuvrableService;
import com.snim.economat.service.criteria.JourOuvrableCriteria;
import com.snim.economat.service.dto.JourOuvrableDTO;
import com.snim.economat.web.rest.errors.BadRequestAlertException;
import com.snim.economat.web.rest.errors.ElasticsearchExceptionMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.snim.economat.domain.JourOuvrable}.
 */
@RestController
@RequestMapping("/api/jour-ouvrables")
public class JourOuvrableResource {

    private static final Logger LOG = LoggerFactory.getLogger(JourOuvrableResource.class);

    private static final String ENTITY_NAME = "jourOuvrable";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final JourOuvrableService jourOuvrableService;

    private final JourOuvrableRepository jourOuvrableRepository;

    private final JourOuvrableQueryService jourOuvrableQueryService;

    public JourOuvrableResource(
        JourOuvrableService jourOuvrableService,
        JourOuvrableRepository jourOuvrableRepository,
        JourOuvrableQueryService jourOuvrableQueryService
    ) {
        this.jourOuvrableService = jourOuvrableService;
        this.jourOuvrableRepository = jourOuvrableRepository;
        this.jourOuvrableQueryService = jourOuvrableQueryService;
    }

    /**
     * {@code POST  /jour-ouvrables} : Create a new jourOuvrable.
     *
     * @param jourOuvrableDTO the jourOuvrableDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new jourOuvrableDTO, or with status {@code 400 (Bad Request)} if the jourOuvrable has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<JourOuvrableDTO> createJourOuvrable(@Valid @RequestBody JourOuvrableDTO jourOuvrableDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save JourOuvrable : {}", jourOuvrableDTO);
        if (jourOuvrableDTO.getId() != null) {
            throw new BadRequestAlertException("A new jourOuvrable cannot already have an ID", ENTITY_NAME, "idexists");
        }
        jourOuvrableDTO = jourOuvrableService.save(jourOuvrableDTO);
        return ResponseEntity.created(new URI("/api/jour-ouvrables/" + jourOuvrableDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, jourOuvrableDTO.getId().toString()))
            .body(jourOuvrableDTO);
    }

    /**
     * {@code PUT  /jour-ouvrables/:id} : Updates an existing jourOuvrable.
     *
     * @param id the id of the jourOuvrableDTO to save.
     * @param jourOuvrableDTO the jourOuvrableDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated jourOuvrableDTO,
     * or with status {@code 400 (Bad Request)} if the jourOuvrableDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the jourOuvrableDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<JourOuvrableDTO> updateJourOuvrable(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody JourOuvrableDTO jourOuvrableDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update JourOuvrable : {}, {}", id, jourOuvrableDTO);
        if (jourOuvrableDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, jourOuvrableDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!jourOuvrableRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        jourOuvrableDTO = jourOuvrableService.update(jourOuvrableDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, jourOuvrableDTO.getId().toString()))
            .body(jourOuvrableDTO);
    }

    /**
     * {@code PATCH  /jour-ouvrables/:id} : Partial updates given fields of an existing jourOuvrable, field will ignore if it is null
     *
     * @param id the id of the jourOuvrableDTO to save.
     * @param jourOuvrableDTO the jourOuvrableDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated jourOuvrableDTO,
     * or with status {@code 400 (Bad Request)} if the jourOuvrableDTO is not valid,
     * or with status {@code 404 (Not Found)} if the jourOuvrableDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the jourOuvrableDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<JourOuvrableDTO> partialUpdateJourOuvrable(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody JourOuvrableDTO jourOuvrableDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update JourOuvrable partially : {}, {}", id, jourOuvrableDTO);
        if (jourOuvrableDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, jourOuvrableDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!jourOuvrableRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<JourOuvrableDTO> result = jourOuvrableService.partialUpdate(jourOuvrableDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, jourOuvrableDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /jour-ouvrables} : get all the jourOuvrables.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of jourOuvrables in body.
     */
    @GetMapping("")
    public ResponseEntity<List<JourOuvrableDTO>> getAllJourOuvrables(
        JourOuvrableCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get JourOuvrables by criteria: {}", criteria);

        Page<JourOuvrableDTO> page = jourOuvrableQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /jour-ouvrables/count} : count all the jourOuvrables.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countJourOuvrables(JourOuvrableCriteria criteria) {
        LOG.debug("REST request to count JourOuvrables by criteria: {}", criteria);
        return ResponseEntity.ok().body(jourOuvrableQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /jour-ouvrables/:id} : get the "id" jourOuvrable.
     *
     * @param id the id of the jourOuvrableDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the jourOuvrableDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<JourOuvrableDTO> getJourOuvrable(@PathVariable("id") Long id) {
        LOG.debug("REST request to get JourOuvrable : {}", id);
        Optional<JourOuvrableDTO> jourOuvrableDTO = jourOuvrableService.findOne(id);
        return ResponseUtil.wrapOrNotFound(jourOuvrableDTO);
    }

    /**
     * {@code DELETE  /jour-ouvrables/:id} : delete the "id" jourOuvrable.
     *
     * @param id the id of the jourOuvrableDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJourOuvrable(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete JourOuvrable : {}", id);
        jourOuvrableService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /jour-ouvrables/_search?query=:query} : search for the jourOuvrable corresponding
     * to the query.
     *
     * @param query the query of the jourOuvrable search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<JourOuvrableDTO>> searchJourOuvrables(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of JourOuvrables for query {}", query);
        try {
            Page<JourOuvrableDTO> page = jourOuvrableService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}
